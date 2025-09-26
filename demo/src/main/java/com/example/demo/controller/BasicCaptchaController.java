package com.example.demo.controller;

import com.example.demo.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 基础验证码控制器
 * 最简单的实现，用于调试
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@RestController
@RequestMapping("/basic-captcha")
@CrossOrigin
public class BasicCaptchaController {

    private static final Logger logger = LoggerFactory.getLogger(BasicCaptchaController.class);
    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    /**
     * 生成最基础的验证码
     */
    @GetMapping(value = "/generate", produces = "application/json")
    public Result<Map<String, Object>> generateBasicCaptcha() {
        logger.info("=== 开始生成基础验证码 ===");
        
        try {
            // 生成4位随机验证码
            Random random = new Random();
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                code.append(CHARS.charAt(random.nextInt(CHARS.length())));
            }
            
            String captchaCode = code.toString();
            String captchaId = UUID.randomUUID().toString();
            
            logger.info("验证码生成成功: ID={}, Code={}", captchaId, captchaCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("captchaId", captchaId);
            result.put("captchaCode", captchaCode);
            result.put("captchaImage", "data:text/plain;charset=utf-8," + captchaCode);
            
            logger.info("=== 基础验证码生成完成 ===");
            return Result.success("验证码生成成功", result);
            
        } catch (Exception e) {
            logger.error("=== 基础验证码生成失败 ===", e);
            return Result.error("验证码生成失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试接口
     */
    @GetMapping(value = "/test", produces = "application/json")
    public Map<String, Object> test() {
        logger.info("基础验证码测试接口被调用");
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("message", "基础验证码控制器正常工作");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
}
