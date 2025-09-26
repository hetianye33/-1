package com.example.demo.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户服务实现类
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
// 临时禁用 - 依赖数据库
// @Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User findByUserName(String userName) {
        if (StrUtil.isBlank(userName)) {
            return null;
        }
        return baseMapper.findByUserName(userName);
    }

    @Override
    public User findByUserCode(String userCode) {
        if (StrUtil.isBlank(userCode)) {
            return null;
        }
        return baseMapper.findByUserCode(userCode);
    }

    @Override
    public User login(String userName, String password) {
        if (StrUtil.isBlank(userName) || StrUtil.isBlank(password)) {
            return null;
        }

        User user = findByUserName(userName);
        if (user == null) {
            return null;
        }

        // 验证密码
        String computedHash = DigestUtil.sha256Hex(password + user.getPasswordSalt());
        if (!computedHash.equals(user.getUserPwd())) {
            return null;
        }

        // 检查用户状态
        if (!"1".equals(user.getUserState())) {
            return null;
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        user.setLoginFailCount(0);
        updateById(user);

        return user;
    }

    @Override
    public boolean register(User user) {
        if (user == null || StrUtil.isBlank(user.getUserName()) || StrUtil.isBlank(user.getUserPwd())) {
            return false;
        }

        // 检查用户名是否已存在
        if (findByUserName(user.getUserName()) != null) {
            return false;
        }

        // 生成盐值和密码哈希
        String salt = "salt_" + System.currentTimeMillis();
        String passwordHash = DigestUtil.sha256Hex(user.getUserPwd() + salt);

        user.setPasswordSalt(salt);
        user.setUserPwd(passwordHash);
        user.setHashAlgorithm("SHA256");
        user.setUserType("3"); // 默认普通用户
        user.setUserState("0"); // 默认未审核
        user.setIsDelete("0");
        user.setLoginFailCount(0);
        user.setPasswordExpireDate(LocalDate.now().plusDays(90));

        return save(user);
    }

    @Override
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        if (userId == null || StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            return false;
        }

        User user = getById(userId);
        if (user == null) {
            return false;
        }

        // 验证旧密码
        String oldHash = DigestUtil.sha256Hex(oldPassword + user.getPasswordSalt());
        if (!oldHash.equals(user.getUserPwd())) {
            return false;
        }

        // 生成新密码
        String newSalt = "salt_" + userId + "_" + System.currentTimeMillis();
        String newHash = DigestUtil.sha256Hex(newPassword + newSalt);

        user.setUserPwd(newHash);
        user.setPasswordSalt(newSalt);
        user.setPasswordExpireDate(LocalDate.now().plusDays(90));

        return updateById(user);
    }
}
