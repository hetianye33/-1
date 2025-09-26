package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.User;

/**
 * 用户服务接口
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
public interface UserService extends IService<User> {

    /**
     * 根据用户名查询用户
     */
    User findByUserName(String userName);

    /**
     * 根据用户编码查询用户
     */
    User findByUserCode(String userCode);

    /**
     * 用户登录验证
     */
    User login(String userName, String password);

    /**
     * 用户注册
     */
    boolean register(User user);

    /**
     * 修改密码
     */
    boolean changePassword(Integer userId, String oldPassword, String newPassword);
}
