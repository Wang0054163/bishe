package com.wardrobe.controller;

import com.wardrobe.common.Result;
import com.wardrobe.entity.Notification;
import com.wardrobe.mapper.NotificationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 获取所有通知（按时间倒序）
     */
    @GetMapping("/list")
    public Result getNotifications(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notification::getCreateTime);
        List<Notification> list = notificationMapper.selectList(wrapper);
        return Result.success(list);
    }

    /**
     * 获取最新一条通知（用于首页弹窗检查）
     */
    @GetMapping("/latest")
    public Result getLatest(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notification::getCreateTime);
        wrapper.last("LIMIT 1");
        Notification latest = notificationMapper.selectOne(wrapper);
        return Result.success(latest);
    }
}
