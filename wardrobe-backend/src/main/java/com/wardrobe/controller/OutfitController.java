package com.wardrobe.controller;

import com.wardrobe.common.Result;
import com.wardrobe.entity.Outfit;
import com.wardrobe.mapper.OutfitMapper;
import com.wardrobe.service.AIService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 穿搭方案控制器
 */
@RestController
@RequestMapping("/api/outfit")
public class OutfitController {

    @Autowired
    private OutfitMapper outfitMapper;

    @Autowired
    private AIService aiService;

    /**
     * 获取AI搭配推荐
     */
    @PostMapping("/recommend")
    public Result getRecommend(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        try {
            String mode = (String) data.get("mode");
            String options = (String) data.get("options");
            String userInput = (String) data.get("userInput");
            String excludeDesc = (String) data.get("excludeDesc");
            @SuppressWarnings("unchecked")
            Map<String, Object> preferences = (Map<String, Object>) data.get("preferences");

            if (mode == null || mode.isEmpty()) mode = "weather";

            Map<String, Object> recommendation = aiService.getOutfitRecommendation(userId, mode, options, userInput, excludeDesc, preferences);
            return Result.success("获取推荐成功", recommendation);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取推荐失败：" + e.getMessage());
        }
    }

    /**
     * 获取天气穿搭建议
     */
    @GetMapping("/weather-recommend")
    public Result getWeatherRecommend(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        try {
            Map<String, Object> recommendation = aiService.getOutfitRecommendation(userId, "weather", null, null, null, null);
            return Result.success("获取天气推荐成功", recommendation);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取推荐失败：" + e.getMessage());
        }
    }

    /**
     * 获取穿搭历史
     */
    @GetMapping("/history")
    public Result getHistory(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        LambdaQueryWrapper<Outfit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Outfit::getUserId, userId);
        wrapper.eq(Outfit::getDeleted, 0);
        wrapper.orderByDesc(Outfit::getCreateTime);
        List<Outfit> history = outfitMapper.selectList(wrapper);

        return Result.success(history);
    }

    /**
     * 获取收藏的穿搭方案
     */
    @GetMapping("/favorites")
    public Result getFavorites(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        LambdaQueryWrapper<Outfit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Outfit::getUserId, userId);
        wrapper.eq(Outfit::getFavorite, 1);
        wrapper.orderByDesc(Outfit::getCreateTime);
        List<Outfit> favorites = outfitMapper.selectList(wrapper);

        return Result.success(favorites);
    }

    /**
     * 获取搭配方案数量
     */
    @GetMapping("/count")
    public Result getOutfitCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        LambdaQueryWrapper<Outfit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Outfit::getUserId, userId);
        wrapper.eq(Outfit::getDeleted, 0);
        int count = Math.toIntExact(outfitMapper.selectCount(wrapper));

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    /**
     * 保存穿搭方案
     */
    @PostMapping("/save")
    public Result saveOutfit(@RequestBody Outfit outfit, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        outfit.setUserId(userId);
        if (outfit.getDeleted() == null) outfit.setDeleted(0);
        if (outfit.getFavorite() == null) outfit.setFavorite(0);
        int result = outfitMapper.insert(outfit);

        return result > 0 ? Result.success("保存成功", outfit) : Result.error("保存失败");
    }

    /**
     * 更新穿搭方案（编辑名称等）
     */
    @PutMapping("/update")
    public Result updateOutfit(@RequestBody Outfit outfit, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        // 确保只能更新自己的方案
        UpdateWrapper<Outfit> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", outfit.getId()).eq("user_id", userId);
        if (outfit.getName() != null) wrapper.set("name", outfit.getName());
        if (outfit.getDescription() != null) wrapper.set("description", outfit.getDescription());

        int result = outfitMapper.update(null, wrapper);
        return result > 0 ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 收藏/取消收藏穿搭方案
     */
    @PutMapping("/favorite/{id}")
    public Result toggleFavorite(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        // 先查当前状态
        Outfit outfit = outfitMapper.selectById(id);
        if (outfit == null || !outfit.getUserId().equals(userId)) {
            return Result.error("方案不存在");
        }

        int newFav = (outfit.getFavorite() != null && outfit.getFavorite() == 1) ? 0 : 1;
        UpdateWrapper<Outfit> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id).eq("user_id", userId).set("favorite", newFav);
        outfitMapper.update(null, wrapper);

        return Result.success(newFav == 1 ? "已收藏" : "已取消收藏",
                new HashMap<String, Object>() {{ put("favorite", newFav); }});
    }

    /**
     * 删除穿搭方案
     */
    @DeleteMapping("/{id}")
    public Result deleteOutfit(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        try {
            // 先检查是否是自己的方案
            Outfit outfit = outfitMapper.selectById(id);
            if (outfit == null || !outfit.getUserId().equals(userId)) {
                return Result.error("记录不存在");
            }
            // @TableLogic 会自动把 deleteById 转为 UPDATE SET deleted=1
            int result = outfitMapper.deleteById(id);
            return result > 0 ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
