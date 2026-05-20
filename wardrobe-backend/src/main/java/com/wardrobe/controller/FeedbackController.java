package com.wardrobe.controller;

import com.wardrobe.common.Result;
import com.wardrobe.entity.Feedback;
import com.wardrobe.mapper.FeedbackMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 反馈控制器
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackMapper feedbackMapper;

    /**
     * 提交意见反馈
     */
    @PostMapping("/submit")
    public Result submitFeedback(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        String content = (String) data.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("请输入反馈内容");
        }

        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setType((String) data.getOrDefault("type", "suggestion"));
        feedback.setContent(content.trim());
        feedback.setContact((String) data.get("contact"));
        feedback.setStatus(0);

        feedbackMapper.insert(feedback);
        return Result.success("反馈提交成功，感谢您的意见！", null);
    }

    /**
     * 获取所有反馈（管理员查看）
     */
    @GetMapping("/list")
    public Result getFeedbackList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Feedback::getCreateTime);
        List<Feedback> list = feedbackMapper.selectList(wrapper);
        return Result.success(list);
    }
}
