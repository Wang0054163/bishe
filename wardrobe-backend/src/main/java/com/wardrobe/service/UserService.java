package com.wardrobe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wardrobe.common.Result;
import com.wardrobe.entity.User;
import com.wardrobe.mapper.UserMapper;
import com.wardrobe.utils.JwtUtil;
import cn.hutool.crypto.digest.DigestUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户业务层
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    public Result register(String username, String password, String nickname, String phone) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(username);
        // 使用MD5加密密码
        user.setPassword(DigestUtil.md5Hex(password));
        user.setNickname(nickname != null ? nickname : username);
        user.setPhone(phone);
        user.setAvatar("/static/images/default-avatar.png");

        int result = userMapper.insert(user);
        if (result > 0) {
            // 注册成功后自动登录，返回token和用户信息
            String token = jwtUtil.generateToken(user.getId(), user.getUsername());
            user.setPassword(null);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userInfo", user);
            return Result.success("注册成功", data);
        } else {
            return Result.error("注册失败");
        }
    }

    /**
     * 用户登录
     */
    public Result login(String username, String password) {
        // 先按用户名查询
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        // 用户名没找到，尝试按手机号查询
        if (user == null) {
            LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(User::getPhone, username);
            user = userMapper.selectOne(phoneWrapper);
        }

        if (user == null) {
            return Result.error("用户不存在");
        }

        // 验证密码
        String encryptedPassword = DigestUtil.md5Hex(password);
        if (!user.getPassword().equals(encryptedPassword)) {
            return Result.error("密码错误");
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 构建返回数据（清除密码）
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", user);

        return Result.success("登录成功", data);
    }

    /**
     * 获取用户信息
     */
    public Result getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 清除密码字段
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    public Result updateUserInfo(User user) {
        int result = userMapper.updateById(user);
        if (result > 0) {
            return Result.success("更新成功", user);
        } else {
            return Result.error("更新失败");
        }
    }
}
