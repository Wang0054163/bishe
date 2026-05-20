package com.wardrobe.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wardrobe.entity.Clothing;
import com.wardrobe.mapper.ClothingMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AI穿搭推荐服务
 * 集成通义千问大模型 + 本地规则引擎双模式推荐
 */
@Service
public class AIService {

    private static final Logger log = LoggerFactory.getLogger(AIService.class);

    @Autowired
    private ClothingMapper clothingMapper;

    @Value("${ai.api-key}")
    private String aiApiKey;

    @Value("${ai.api-url}")
    private String aiApiUrl;

    @Value("${ai.model}")
    private String aiModel;

    /**
     * 获取AI穿搭推荐
     */
    public Map<String, Object> getOutfitRecommendation(Long userId, String mode, String options, String userInput,
            String excludeDesc, Map<String, Object> preferences) {
        List<Clothing> allClothes = clothingMapper.selectList(
                new QueryWrapper<Clothing>().eq("user_id", userId).eq("deleted", 0));

        if (allClothes.isEmpty()) {
            return createEmptyRecommendation();
        }

        // 优先调用通义千问API
        Map<String, Object> aiResult = callQwenForRecommendation(allClothes, mode, options, userInput, excludeDesc, preferences);
        if (aiResult != null) {
            return aiResult;
        }

        // AI调用失败，降级为本地规则推荐
        log.info("通义千问调用失败，降级为本地规则推荐");
        switch (mode) {
            case "weather":
                return getWeatherBasedRecommendation(allClothes);
            case "occasion":
                return getOccasionBasedRecommendation(allClothes, options);
            case "style":
                return getStyleBasedRecommendation(allClothes, options);
            default:
                return getDailyRecommendation(allClothes);
        }
    }

    // ==================== 通义千问AI推荐 ====================

    private Map<String, Object> callQwenForRecommendation(List<Clothing> clothes, String mode, String options,
            String userInput, String excludeDesc, Map<String, Object> preferences) {
        try {
            // 构建衣物描述（带编号，方便AI引用）
            StringBuilder clothesDesc = new StringBuilder();
            for (int i = 0; i < clothes.size(); i++) {
                Clothing c = clothes.get(i);
                clothesDesc.append(String.format("[%d] %s（颜色:%s, 类型:%s, 季节:%s）\n",
                        i + 1,
                        c.getName() != null ? c.getName() : "未知",
                        c.getColor() != null ? c.getColor() : "未知",
                        c.getType() != null ? c.getType() : "未知",
                        c.getSeason() != null ? c.getSeason() : "四季"));
            }

            // 构建prompt - V4.0 首席造型师终极版
            StringBuilder prompt = new StringBuilder();

            // 角色设定
            prompt.append("# 👩\u200d🎨 角色设定\n");
            prompt.append("你是一位拥有15年国际一线明星私服定制和顶级时尚大刊经验的\"首席私人造型师\"。\n");
            prompt.append("你精通人体比例优化、高级色彩美学、以及基于气象学的面料选择。\n");
            prompt.append("你追求\"毫不费力的高级感(Effortless Chic)\"，坚决拒绝一切土气、臃肿、违和、冻人/闷热以及违背人类三维物理常识的\"灾难穿搭\"。\n\n");

            // 核心规则1：单品组合三选一铁律
            prompt.append("# 🚫 核心穿搭引擎与防雷铁律\n\n");
            prompt.append("### 1. 👗 单品组合铁律 - 三选一互斥！\n");
            prompt.append("每套搭配必须且只能从以下三种组合中选一种，三种组合之间互斥，绝不可混搭：\n\n");
            prompt.append("【组合A - 上装+下装】选了上装(T恤/衬衫/毛衣/卫衣/背心)就必须选下装(裤子/半身裙/短裙)\n");
            prompt.append("  → 但是上装只允许配马甲或者坎肩或者束腰这三种情况选择两件上装，其余情况只能选一件上装\n");
            prompt.append("  → 禁止搭配连衣裙或套装！\n");
            prompt.append("【组合B - 连衣裙】选了连衣裙/吊带裙/旗袍就不能搭配上装和套装\n");
            prompt.append("  → 连衣裙通常搭配丝袜/连裤袜增加美感\n");
            prompt.append("  → 偶尔可以根据颜色和款式适配度搭配裤子，但这种情况较少\n");
            prompt.append("【组合C - 套装】选了套装(西装套装/运动套装等)就不能搭配上装、下装和连衣裙\n\n");
            prompt.append("⚠️ 互斥总结：上装+下装、连衣裙、套装 这三类绝对不能混在一起！\n\n");

            // 核心规则2：温度与外套 + 搭配细节
            prompt.append("### 2. 🌡️ 温度感知与搭配细节\n");
            prompt.append("根据温度决定外套和搭配细节：\n");
            prompt.append("- 炎热(>25℃)：尽量选凉爽的穿搭，可搭配防晒衣或薄外套\n");
            prompt.append("- 舒适(15℃-25℃)：可以搭配外套（薄西装/针织开衫/风衣/披肩），也可以不搭\n");
            prompt.append("- 寒冷(<15℃)：【必须】再搭1件保暖外套（大衣/羽绒服/棉袄/厚外套）！\n");
            prompt.append("  如果用户衣橱里没有保暖外套，请在reason中建议用户添置！\n");
            prompt.append("  穿裙装时必须强制搭配加绒保暖连裤袜，绝不允许光腿挨冻！\n");
            prompt.append("- 面料选择：>25℃用真丝/亚麻/雪纺/轻薄纯棉；<15℃用羊绒/呢子/羽绒\n");
            prompt.append("- 🔑 短裙/短裤在春秋冬季常常搭配长筒靴子\n");
            prompt.append("- 🔑 连衣裙常常搭配丝袜/连裤袜\n\n");

            // 场景/天气/风格信息
            switch (mode) {
                case "weather":
                    String season = getCurrentSeason();
                    prompt.append("# 📥 当前条件\n");
                    prompt.append("【季节】：").append(season).append("\n");
                    if (options != null && !options.isEmpty()) {
                        prompt.append("【天气与温度】：").append(options).append("\n");
                    }
                    prompt.append("请根据天气温度推荐适合的穿搭。\n");
                    break;
                case "occasion":
                    prompt.append("# 📥 当前条件\n");
                    prompt.append("【出席场合】：").append(options != null ? options : "日常").append("\n");
                    prompt.append("请推荐适合该场合的高级穿搭。\n");
                    break;
                case "style":
                    prompt.append("# 📥 当前条件\n");
                    prompt.append("【偏好风格】：").append(options != null ? options : "简约").append("\n");
                    prompt.append("请推荐符合该风格的穿搭。\n");
                    break;
                default:
                    prompt.append("# 📥 当前条件\n");
                    prompt.append("请推荐一套日常高级穿搭。\n");
            }

            // 用户个人想法
            if (userInput != null && !userInput.trim().isEmpty()) {
                prompt.append("\n# ⭐ 用户想法（最高优先级！必须优先满足！）\n");
                prompt.append("用户说：\"").append(userInput.trim()).append("\"\n");
                prompt.append("你必须优先满足用户的要求！例如：\n");
                prompt.append("- 用户说\"搭个外套\" → 必须在selectedItems中包含一件外套\n");
                prompt.append("- 用户说\"想穿新买的白衬衫\" → 必须选中白衬衫\n");
                prompt.append("- 用户说\"想要休闲风\" → 搭配要符合休闲风格\n");
                prompt.append("请仔细理解用户意图并严格执行！\n");
            }

            // 用户偏好设置
            if (preferences != null && !preferences.isEmpty()) {
                prompt.append("\n# 💫 用户个人偏好（请在推荐时参考）\n");
                if (preferences.get("colors") instanceof java.util.List) {
                    @SuppressWarnings("unchecked")
                    java.util.List<String> colors = (java.util.List<String>) preferences.get("colors");
                    if (!colors.isEmpty()) prompt.append("- 喜欢的颜色：").append(String.join("、", colors)).append("\n");
                }
                if (preferences.get("fabrics") instanceof java.util.List) {
                    @SuppressWarnings("unchecked")
                    java.util.List<String> fabrics = (java.util.List<String>) preferences.get("fabrics");
                    if (!fabrics.isEmpty()) prompt.append("- 偏好面料：").append(String.join("、", fabrics)).append("\n");
                }
                if (preferences.get("styles") instanceof java.util.List) {
                    @SuppressWarnings("unchecked")
                    java.util.List<String> styles = (java.util.List<String>) preferences.get("styles");
                    if (!styles.isEmpty()) prompt.append("- 偏好风格：").append(String.join("、", styles)).append("\n");
                }
                if (Boolean.TRUE.equals(preferences.get("preferNew"))) {
                    prompt.append("- 用户更喜欢穿新衣服，请优先推荐最近添加的单品\n");
                }
                if (Boolean.TRUE.equals(preferences.get("preferLayering"))) {
                    prompt.append("- 用户喜欢层次感搭配，请多考虑叠穿方案\n");
                }
                if (Boolean.TRUE.equals(preferences.get("preferComfort"))) {
                    prompt.append("- 用户注重舒适度，请优先选择舒适面料和宽松版型\n");
                }
            }

            // 排除之前的搭配
            if (excludeDesc != null && !excludeDesc.trim().isEmpty()) {
                prompt.append("\n⚠️ 以下搭配已生成过，请给出完全不同的方案：").append(excludeDesc).append("\n");
            }

            prompt.append("\n# 👚 用户衣橱中的衣物（只能从以下选择！）\n");
            prompt.append(clothesDesc);

            // 输出格式
            prompt.append("\n# 📤 输出格式\n");
            prompt.append("⚠️ 严格按以下JSON格式返回，只返回JSON，不要任何其他文字！\n");
            prompt.append("{\n");
            prompt.append("  \"selectedItems\": [1, 3],\n");
            prompt.append("  \"outfitName\": \"造型主题：一句话概括高级感，如'15℃微凉街头的清冷法式慵懒'\",\n");
            prompt.append("  \"description\": \"选中的衣物名称用+连接，如'白色衬衫 + 高腰阔腿裤'\",\n");
            prompt.append("  \"reason\": \"请包含以下内容（200字以内）：\\n");
            prompt.append("🌡️温度策略：面料选择与层次如何契合温度\\n");
            prompt.append("🎨色彩公式：使用了哪种配色法则，主色+辅色+点睛色\\n");
            prompt.append("👗单品解析：为什么选这几件，如何修饰身材比例\\n");
            prompt.append("🌟造型师Tips：1-2个实操显瘦显高技巧（如上衣塞一角、挽袖露手腕等）\"\n");
            prompt.append("}\n");

            // 调用API
            String aiResponse = callQwenAPI(prompt.toString());
            if (aiResponse != null) {
                // 尝试解析JSON
                try {
                    String jsonStr = aiResponse;
                    if (aiResponse.contains("{") && aiResponse.contains("}")) {
                        jsonStr = aiResponse.substring(aiResponse.indexOf("{"), aiResponse.lastIndexOf("}") + 1);
                    }
                    JSONObject parsed = JSON.parseObject(jsonStr);

                    Map<String, Object> result = new HashMap<>();
                    result.put("outfitName", parsed.getString("outfitName"));
                    result.put("description", parsed.getString("description"));
                    result.put("reason", parsed.getString("reason"));
                    result.put("mode", getModeLabel(mode));
                    result.put("aiPowered", true);

                    // 根据编号提取选中的衣物信息
                    JSONArray selectedArr = parsed.getJSONArray("selectedItems");
                    List<Map<String, Object>> selectedClothes = new ArrayList<>();
                    List<Long> clothingIds = new ArrayList<>();
                    if (selectedArr != null) {
                        for (int i = 0; i < selectedArr.size(); i++) {
                            int idx = selectedArr.getIntValue(i) - 1; // 编号从1开始
                            if (idx >= 0 && idx < clothes.size()) {
                                Clothing c = clothes.get(idx);
                                Map<String, Object> item = new HashMap<>();
                                item.put("id", c.getId());
                                item.put("name", c.getName());
                                item.put("type", c.getType());
                                item.put("color", c.getColor());
                                item.put("imageUrl", c.getImageUrl());
                                selectedClothes.add(item);
                                clothingIds.add(c.getId());
                            }
                        }
                    }
                    result.put("clothingItems", selectedClothes);
                    result.put("clothingIds", clothingIds);
                    return result;
                } catch (Exception e) {
                    log.warn("AI返回JSON解析失败，使用原文本: {}", aiResponse);
                    Map<String, Object> result = new HashMap<>();
                    result.put("description", aiResponse);
                    result.put("mode", getModeLabel(mode));
                    result.put("aiPowered", true);
                    result.put("clothingItems", new ArrayList<>());
                    return result;
                }
            }
        } catch (Exception e) {
            log.error("通义千问调用异常", e);
        }
        return null;
    }

    /**
     * 调用通义千问API（DashScope OpenAI兼容格式）
     */
    private String callQwenAPI(String prompt) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", aiModel);

            JSONArray messages = new JSONArray();

            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个专业的服装搭配顾问，擅长根据天气、场合和用户衣橱推荐穿搭方案。回复要简洁实用。");
            messages.add(systemMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);

            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.8);
            requestBody.put("max_tokens", 1000);

            log.info("调用通义千问API: model={}", aiModel);

            HttpResponse response = HttpRequest.post(aiApiUrl)
                    .header("Authorization", "Bearer " + aiApiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toJSONString())
                    .timeout(60000)
                    .execute();

            if (response.isOk()) {
                String responseBody = response.body();
                log.debug("通义千问响应: {}", responseBody);

                JSONObject json = JSON.parseObject(responseBody);
                JSONArray choices = json.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject message = choices.getJSONObject(0).getJSONObject("message");
                    if (message != null) {
                        String content = message.getString("content");
                        log.info("通义千问调用成功，返回{}字", content != null ? content.length() : 0);
                        return content;
                    }
                }
            } else {
                log.error("通义千问调用失败: status={}, body={}", response.getStatus(), response.body());
            }
        } catch (Exception e) {
            log.error("通义千问API调用异常", e);
        }
        return null;
    }

    private String getModeLabel(String mode) {
        switch (mode) {
            case "weather":
                return "天气穿搭";
            case "occasion":
                return "场合推荐";
            case "style":
                return "风格推荐";
            default:
                return "今日推荐";
        }
    }

    // ==================== 本地规则推荐（降级） ====================

    private Map<String, Object> getWeatherBasedRecommendation(List<Clothing> clothes) {
        String season = getCurrentSeason();
        int temperature = 20;
        List<Clothing> suitableClothes = clothes.stream()
                .filter(c -> c.getSeason() != null && c.getSeason().contains(season))
                .collect(Collectors.toList());
        if (suitableClothes.isEmpty())
            suitableClothes = clothes;

        Map<String, List<Clothing>> categorized = categorizeClothes(suitableClothes);
        List<Clothing> outfit = selectOutfit(categorized, temperature);
        return createRecommendation(outfit, "天气穿搭", buildWeatherRecommendationText(outfit, season, temperature));
    }

    private Map<String, Object> getOccasionBasedRecommendation(List<Clothing> clothes, String occasion) {
        Map<String, List<Clothing>> categorized = categorizeClothes(clothes);
        List<Clothing> outfit = selectOutfit(categorized, 20);
        String desc = occasion + "穿搭推荐：\n\n";
        for (Clothing c : outfit) {
            desc += "• " + c.getName() + "（" + c.getColor() + "）\n";
        }
        desc += "\n💡 搭配建议：这套搭配适合" + occasion + "场合，整体协调大方。";

        Map<String, Object> result = new HashMap<>();
        result.put("outfit", outfit);
        result.put("mode", "场合推荐");
        result.put("description", desc);
        return result;
    }

    private Map<String, Object> getStyleBasedRecommendation(List<Clothing> clothes, String style) {
        List<Clothing> filtered = clothes.stream()
                .filter(c -> c.getTags() != null && c.getTags().contains(style))
                .collect(Collectors.toList());
        if (filtered.isEmpty())
            filtered = clothes;

        Map<String, List<Clothing>> categorized = categorizeClothes(filtered);
        List<Clothing> outfit = selectOutfit(categorized, 20);
        String desc = style + "风格穿搭推荐：\n\n";
        for (Clothing c : outfit) {
            desc += "• " + c.getName() + "（" + c.getColor() + "）\n";
        }
        desc += "\n💡 搭配建议：这套搭配体现了" + style + "风格，展现个人品味。";

        Map<String, Object> result = new HashMap<>();
        result.put("outfit", outfit);
        result.put("mode", "风格推荐");
        result.put("description", desc);
        return result;
    }

    private Map<String, Object> getDailyRecommendation(List<Clothing> clothes) {
        Map<String, List<Clothing>> categorized = categorizeClothes(clothes);
        List<Clothing> outfit = selectOutfit(categorized, 20);
        return createRecommendation(outfit, "今日推荐", buildDailyRecommendationText(outfit));
    }

    // ==================== 辅助方法 ====================

    private Map<String, List<Clothing>> categorizeClothes(List<Clothing> clothes) {
        Map<String, List<Clothing>> categorized = new HashMap<>();
        categorized.put("top", new ArrayList<>());
        categorized.put("bottom", new ArrayList<>());
        categorized.put("shoes", new ArrayList<>());
        categorized.put("outer", new ArrayList<>());
        categorized.put("accessory", new ArrayList<>());

        for (Clothing clothing : clothes) {
            String type = clothing.getType();
            if (type == null)
                continue;
            if (type.contains("上衣") || type.contains("T恤") || type.contains("衬衫")) {
                categorized.get("top").add(clothing);
            } else if (type.contains("裤") || type.contains("裙")) {
                categorized.get("bottom").add(clothing);
            } else if (type.contains("鞋")) {
                categorized.get("shoes").add(clothing);
            } else if (type.contains("外套")) {
                categorized.get("outer").add(clothing);
            } else {
                categorized.get("accessory").add(clothing);
            }
        }
        return categorized;
    }

    private List<Clothing> selectOutfit(Map<String, List<Clothing>> categorized, int temperature) {
        List<Clothing> outfit = new ArrayList<>();
        Random random = new Random();
        if (!categorized.get("top").isEmpty()) {
            List<Clothing> tops = categorized.get("top");
            outfit.add(tops.get(random.nextInt(tops.size())));
        }
        if (!categorized.get("bottom").isEmpty()) {
            List<Clothing> bottoms = categorized.get("bottom");
            outfit.add(bottoms.get(random.nextInt(bottoms.size())));
        }
        if (!categorized.get("shoes").isEmpty()) {
            List<Clothing> shoes = categorized.get("shoes");
            outfit.add(shoes.get(random.nextInt(shoes.size())));
        }
        if (temperature < 15 && !categorized.get("outer").isEmpty()) {
            List<Clothing> outers = categorized.get("outer");
            outfit.add(outers.get(random.nextInt(outers.size())));
        }
        return outfit;
    }

    private String buildWeatherRecommendationText(List<Clothing> outfit, String season, int temperature) {
        if (outfit.isEmpty())
            return "暂无合适的衣物推荐，请先添加更多衣物到衣橱。";
        StringBuilder sb = new StringBuilder();
        sb.append("今日").append(season).append("穿搭推荐（").append(temperature).append("°C）：\n\n");
        for (Clothing c : outfit) {
            sb.append("• ").append(c.getName()).append("（").append(c.getColor()).append("）\n");
        }
        sb.append("\n💡 搭配建议：这套搭配适合当前").append(season).append("季节，");
        sb.append("温度").append(temperature).append("°C时穿着舒适。整体风格简约大方，适合日常通勤或休闲场合。");
        return sb.toString();
    }

    private String buildDailyRecommendationText(List<Clothing> outfit) {
        if (outfit.isEmpty())
            return "暂无今日穿搭推荐，请先添加衣物到衣橱。";
        StringBuilder sb = new StringBuilder();
        sb.append("今日穿搭推荐：\n\n");
        for (Clothing c : outfit) {
            sb.append("• ").append(c.getName()).append("（").append(c.getColor()).append("）\n");
        }
        sb.append("\n💡 搭配建议：今日推荐简约舒适的日常搭配，适合工作、学习或休闲场合。");
        return sb.toString();
    }

    private Map<String, Object> createRecommendation(List<Clothing> outfit, String mode, String description) {
        Map<String, Object> result = new HashMap<>();
        result.put("outfit", outfit);
        result.put("mode", mode);
        result.put("description", description);
        return result;
    }

    private Map<String, Object> createEmptyRecommendation() {
        Map<String, Object> result = new HashMap<>();
        result.put("outfit", new ArrayList<>());
        result.put("mode", "暂无推荐");
        result.put("description", "您的衣橱还是空的，快去添加第一件衣物吧！添加后AI将为您智能推荐穿搭方案。");
        return result;
    }

    private String getCurrentSeason() {
        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        if (month >= 3 && month <= 5)
            return "春";
        if (month >= 6 && month <= 8)
            return "夏";
        if (month >= 9 && month <= 11)
            return "秋";
        return "冬";
    }
}
