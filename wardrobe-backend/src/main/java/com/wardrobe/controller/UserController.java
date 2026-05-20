package com.wardrobe.controller;

import com.wardrobe.common.Result;
import com.wardrobe.entity.User;
import com.wardrobe.service.UserService;
import com.wardrobe.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> body) {
        String password = body.get("password");
        String nickname = body.get("nickname");
        String phone = body.get("phone");
        // nickname作为用户名（显示名），phone用于登录
        return userService.register(nickname, password, nickname, phone);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        return userService.login(username, password);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        return userService.getUserInfo(userId);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        user.setId(userId);
        return userService.updateUserInfo(user);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result updatePassword(
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.unauthorized();
        }
        // TODO: 实现修改密码逻辑
        return Result.success("密码修改成功", null);
    }

    @Autowired
    private com.wardrobe.mapper.UserMapper userMapper;

    @org.springframework.beans.factory.annotation.Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 上传/更换头像
     */
    @PostMapping("/avatar")
    public Result uploadAvatar(@RequestParam("file") org.springframework.web.multipart.MultipartFile file,
                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return Result.unauthorized();

        if (file.isEmpty()) return Result.error("请选择图片");

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = cn.hutool.core.io.FileUtil.extName(originalFilename);
            String newFileName = "avatar_" + userId + "_" + System.currentTimeMillis() + "." + extension;

            java.io.File uploadDir = new java.io.File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            java.io.File destFile = new java.io.File(uploadDir, newFileName);
            file.transferTo(destFile);

            String avatarUrl = "/upload/" + newFileName;

            // 更新用户头像
            User user = userMapper.selectById(userId);
            user.setAvatar(avatarUrl);
            userMapper.updateById(user);

            Map<String, String> data = new java.util.HashMap<>();
            data.put("avatar", avatarUrl);
            return Result.success("头像更新成功", data);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
