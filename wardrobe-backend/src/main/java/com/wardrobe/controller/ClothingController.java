package com.wardrobe.controller;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wardrobe.common.Result;
import com.wardrobe.entity.Clothing;
import com.wardrobe.service.ClothingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 衣物控制器
 */
@RestController
@RequestMapping("/api/clothing")
public class ClothingController {

    @Autowired
    private ClothingService clothingService;

    /**
     * 获取衣物列表
     */
    @GetMapping("/list")
    public Result getClothingList(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.getClothingList(userId, type, page, pageSize);
    }

    /**
     * 获取衣物详情
     */
    @GetMapping("/{id}")
    public Result getClothingDetail(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.getClothingDetail(id, userId);
    }

    /**
     * 添加衣物
     */
    @PostMapping("/add")
    public Result addClothing(
            @RequestBody Clothing clothing,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        clothing.setUserId(userId);
        return clothingService.addClothing(clothing);
    }

    /**
     * 更新衣物
     */
    @PutMapping("/update")
    public Result updateClothing(
            @RequestBody Clothing clothing,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.updateClothing(clothing, userId);
    }

    /**
     * 删除衣物
     */
    @DeleteMapping("/{id}")
    public Result deleteClothing(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.deleteClothing(id, userId);
    }

    /**
     * 上传衣物图片
     */
    @PostMapping("/upload")
    public Result uploadImage(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.uploadImage(file, userId);
    }

    /**
     * 获取衣橱统计
     */
    @GetMapping("/stats")
    public Result getClothingStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.getClothingStats(userId);
    }

    /**
     * 获取最近添加的衣物
     */
    @GetMapping("/recent")
    public Result getRecentClothing(
            @RequestParam(defaultValue = "5") Integer limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return clothingService.getRecentClothing(userId, limit);
    }

    /**
     * AI识别衣物 - 调用通义千问视觉模型
     */
    @PostMapping("/ai-recognize")
    public Result aiRecognize(@RequestBody Map<String, Object> data) {
        String imageUrl = (String) data.get("imageUrl");
        if (imageUrl == null || imageUrl.isEmpty()) {
            return Result.error("图片地址不能为空");
        }

        try {
            // 读取图片文件并转为base64
            String imagePath = imageUrl;
            // 如果是相对路径，拼接上传目录
            if (!imagePath.startsWith("/") && !imagePath.contains(":")) {
                imagePath = uploadPath + imagePath;
            } else if (imagePath.startsWith("/upload/")) {
                imagePath = uploadPath + imagePath.substring("/upload/".length());
            }

            File imageFile = new File(imagePath);
            String base64Image = null;
            if (imageFile.exists()) {
                byte[] fileBytes = Files.readAllBytes(imageFile.toPath());
                base64Image = Base64.getEncoder().encodeToString(fileBytes);
            }

            // 调用通义千问视觉模型
            Map<String, Object> result = callQwenVisionForRecognition(base64Image, imageUrl);
            return Result.success("识别成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("AI识别失败：" + e.getMessage());
        }
    }

    @Value("${ai.api-key}")
    private String aiApiKey;

    @Value("${ai.api-url}")
    private String aiApiUrl;

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 调用通义千问视觉模型识别衣物
     */
    private Map<String, Object> callQwenVisionForRecognition(String base64Image, String imageUrl) {
        String prompt = "你是一个专业的服饰识别AI。请仔细观察图片中的服饰，返回以下JSON格式信息：\n" +
                "{\n" +
                "  \"name\": \"具体描述，如：黑色V领针织开衫\",\n" +
                "  \"type\": \"从以下类型中选最匹配的一个：" +
                "圆领T恤,V领T恤,Polo衫,落肩/Oversize T恤,短款露脐T恤,长袖T恤,短袖T恤," +
                "正装衬衫,休闲衬衫,格子衬衫,条纹衬衫,法式衬衫,雪纺衫,真丝衬衫,牛仔衬衫,泡泡袖衬衫," +
                "针织开衫,V领开衫,圆领毛衣,V领毛衣,高领毛衣,半高领毛衣,镂空针织衫,小香风针织衫,针织坎肩," +
                "连帽卫衣,圆领卫衣,拉链卫衣,半拉链卫衣,短款卫衣," +
                "吊带背心,宽肩背心,挂脖背心,抹胸,工字背心," +
                "直筒牛仔裤,微喇牛仔裤,阔腿牛仔裤,紧身牛仔裤,老爹牛仔裤," +
                "束脚运动裤,阔腿运动裤,工装裤,降落伞裤,棉麻裤," +
                "西装直筒裤,烟管裤,微喇西裤,打褶西裤," +
                "牛仔短裤,运动短裤,骑行裤,百慕大短裤,热裤,五分裤,七分裤," +
                "A字短裙,百褶短裙,包臀短裙,牛仔短裙,运动短裙,网球裙," +
                "A字裙,百褶裙,包臀裙,直筒裙,伞裙,鱼尾裙,蛋糕裙,雪纺裙,碎花裙,蕾丝裙,中长裙,长裙,皮裙," +
                "吊带裙,衬衫裙,茶歇裙,背心裙,针织裙,T恤裙,马面裙,旗袍,新中式连衣裙,汉服," +
                "晚礼服,敬酒服,伴娘服,小礼服,婚纱," +
                "西装套装,运动套装,小香风套装,工装连体裤,牛仔背带裤,背带裙,连体短裤," +
                "休闲西装,正装西装,短款西装,双排扣风衣,短款风衣,牛仔外套,机车皮衣,飞行员夹克,棒球服,小香风外套,工装夹克,冲锋衣,防晒服," +
                "羊毛大衣,羊绒大衣,长款羽绒服,短款面包服,轻薄羽绒服,派克大衣,羊羔毛外套,皮毛一体外套,泰迪熊大衣,环保皮草,棉袄,棉服," +
                "短袜,中筒袜,长筒袜,过膝袜,连裤袜,丝袜,光腿神器,加绒打底袜,运动袜,羊毛袜,蕾丝袜,船袜," +
                "皮鞋,休闲鞋,帆布鞋,运动鞋,凉鞋,高跟鞋,平底鞋,马丁靴,雪地靴,短靴,长靴,工装靴,拖鞋,乐福鞋,单鞋,穆勒鞋," +
                "手提包,单肩包,斜挎包,双肩背包,钱包,腰包,托特包,链条包," +
                "手表,项链,手链,耳环,戒指,发饰,围巾,丝巾,帽子,腰带,领带,墨镜,披肩\",\n" +
                "  \"color\": \"具体颜色，如：藏蓝色、酒红色、米白色\",\n" +
                "  \"season\": \"适合季节，用逗号分隔，从 春,夏,秋,冬 中选\",\n" +
                "  \"tags\": \"风格标签，用逗号分隔，如：通勤,约会,休闲,运动,度假,复古,甜美,酷帅\",\n" +
                "  \"material\": \"面料材质，如：纯棉,涤纶,真丝,雪纺,羊毛,牛仔,皮革,针织\"\n" +
                "}\n" +
                "只返回JSON，不要其他文字。";

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", "qwen-vl-plus");

            JSONArray messages = new JSONArray();

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");

            JSONArray content = new JSONArray();

            // 添加图片
            if (base64Image != null) {
                JSONObject imgContent = new JSONObject();
                imgContent.put("type", "image_url");
                JSONObject imgUrl = new JSONObject();
                imgUrl.put("url", "data:image/jpeg;base64," + base64Image);
                imgContent.put("image_url", imgUrl);
                content.add(imgContent);
            }

            // 添加文本prompt
            JSONObject textContent = new JSONObject();
            textContent.put("type", "text");
            textContent.put("text", prompt);
            content.add(textContent);

            userMsg.put("content", content);
            messages.add(userMsg);

            requestBody.put("messages", messages);
            requestBody.put("max_tokens", 500);

            HttpResponse response = HttpRequest.post(aiApiUrl)
                    .header("Authorization", "Bearer " + aiApiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toJSONString())
                    .timeout(60000)
                    .execute();

            if (response.isOk()) {
                JSONObject json = JSON.parseObject(response.body());
                JSONArray choices = json.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    String aiText = choices.getJSONObject(0).getJSONObject("message").getString("content");

                    // 提取JSON
                    String jsonStr = aiText;
                    if (aiText.contains("{") && aiText.contains("}")) {
                        jsonStr = aiText.substring(aiText.indexOf("{"), aiText.lastIndexOf("}") + 1);
                    }

                    try {
                        JSONObject parsed = JSON.parseObject(jsonStr);
                        Map<String, Object> result = new HashMap<>();
                        result.put("name", parsed.getString("name"));
                        result.put("type", parsed.getString("type"));
                        result.put("color", parsed.getString("color"));
                        result.put("season", parsed.getString("season"));
                        result.put("tags", parsed.getString("tags"));
                        result.put("material", parsed.getString("material"));
                        return result;
                    } catch (Exception e) {
                        Map<String, Object> result = new HashMap<>();
                        result.put("name", "未识别");
                        result.put("type", "其他");
                        result.put("color", "");
                        result.put("description", aiText);
                        return result;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 降级返回
        Map<String, Object> result = new HashMap<>();
        result.put("name", "未识别衣物");
        result.put("type", "其他");
        result.put("color", "");
        result.put("material", "");
        return result;
    }
}
