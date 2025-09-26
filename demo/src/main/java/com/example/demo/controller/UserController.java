package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
// 临时禁用 - 依赖数据库
// @RestController
// @RequestMapping("/user")
@CrossOrigin
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户登录接口")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String userName = loginData.get("userName");
        String password = loginData.get("password");
        String captchaId = loginData.get("captchaId");
        String captchaCode = loginData.get("captchaCode");

        // 验证验证码
        if (captchaId == null || captchaCode == null) {
            return Result.error("请输入验证码");
        }
        
        if (!verifyCaptcha(captchaId, captchaCode)) {
            return Result.error("验证码错误或已过期");
        }

        User user = userService.login(userName, password);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        // 生成JWT token
        String token = jwtUtil.generateToken(user.getUserId(), user.getUserName());

        // 返回用户信息和token（不包含密码）
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId());
        result.put("userName", user.getUserName());
        result.put("realName", user.getRealName());
        result.put("userType", user.getUserType());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());

        return Result.success("登录成功", result);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        boolean success = userService.register(user);
        if (success) {
            return Result.success("注册成功，请等待管理员审核");
        } else {
            return Result.error("注册失败，用户名可能已存在");
        }
    }

    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String realName) {

        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        if (userName != null && !userName.trim().isEmpty()) {
            queryWrapper.like("user_name", userName);
        }
        if (realName != null && !realName.trim().isEmpty()) {
            queryWrapper.like("real_name", realName);
        }
        
        queryWrapper.eq("is_delete", "0");
        queryWrapper.orderByDesc("create_time");

        Page<User> result = userService.page(page, queryWrapper);
        
        // 清除密码信息
        result.getRecords().forEach(user -> {
            user.setUserPwd(null);
            user.setPasswordSalt(null);
        });

        return Result.success(result);
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Integer id) {
        User user = userService.getById(id);
        if (user != null) {
            // 清除密码信息
            user.setUserPwd(null);
            user.setPasswordSalt(null);
            return Result.success(user);
        } else {
            return Result.error("用户不存在");
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public Result<String> updateUser(@PathVariable Integer id, @RequestBody User user) {
        user.setUserId(id);
        // 不允许通过此接口修改密码
        user.setUserPwd(null);
        user.setPasswordSalt(null);
        
        boolean success = userService.updateById(user);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 删除用户（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Integer id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public Result<String> changePassword(@RequestBody Map<String, Object> data) {
        Integer userId = (Integer) data.get("userId");
        String oldPassword = (String) data.get("oldPassword");
        String newPassword = (String) data.get("newPassword");

        boolean success = userService.changePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        } else {
            return Result.error("密码修改失败，请检查原密码是否正确");
        }
    }

    /**
     * 验证验证码（简化版，实际应该调用CaptchaController的验证方法）
     */
    private boolean verifyCaptcha(String captchaId, String captchaCode) {
        // 这里简化处理，实际应该调用验证码服务
        // 可以通过HTTP请求调用CaptchaController的verify接口
        // 或者将验证码逻辑抽取为Service
        try {
            // 模拟验证码验证逻辑
            return captchaCode != null && captchaCode.length() == 4;
        } catch (Exception e) {
            return false;
        }
    }
}
