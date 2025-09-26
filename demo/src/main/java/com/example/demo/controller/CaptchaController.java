package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.utils.CaptchaUtil;
import com.example.demo.utils.SimpleCaptchaUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 验证码控制器
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
@RestController
@RequestMapping("/captcha")
@CrossOrigin
@Tag(name = "验证码管理", description = "验证码相关接口")
public class CaptchaController {

    private static final Logger logger = LoggerFactory.getLogger(CaptchaController.class);

    // 使用内存存储验证码（生产环境建议使用Redis）
    private static final Map<String, String> CAPTCHA_STORE = new HashMap<>();
    private static final Map<String, Long> CAPTCHA_TIME = new HashMap<>();
    private static final long CAPTCHA_EXPIRE_TIME = 5 * 60 * 1000; // 5分钟过期

    /**
     * 生成验证码
     */
    @Operation(summary = "生成验证码", description = "生成图片验证码")
    @GetMapping(value = "/generate", produces = "application/json")
    public Result<Map<String, Object>> generateCaptcha() {
        try {
            logger.info("开始生成验证码");
            
            String captchaCode;
            String captchaImage;
            
            try {
                // 尝试生成复杂验证码
                CaptchaUtil.CaptchaResult captchaResult = CaptchaUtil.generateCaptcha();
                captchaCode = captchaResult.getCode();
                captchaImage = captchaResult.getImage();
                logger.info("复杂验证码生成成功");
            } catch (Exception e) {
                logger.warn("复杂验证码生成失败，使用简单验证码: {}", e.getMessage());
                // 如果复杂验证码生成失败，使用简单验证码
                SimpleCaptchaUtil.SimpleCaptchaResult simpleCaptcha = SimpleCaptchaUtil.generateSimpleCaptcha();
                captchaCode = simpleCaptcha.getCode();
                captchaImage = simpleCaptcha.getImage();
                logger.info("简单验证码生成成功");
            }
            
            // 生成唯一标识
            String captchaId = UUID.randomUUID().toString();
            
            // 存储验证码（忽略大小写）
            CAPTCHA_STORE.put(captchaId, captchaCode.toLowerCase());
            CAPTCHA_TIME.put(captchaId, System.currentTimeMillis());
            
            // 清理过期验证码
            cleanExpiredCaptcha();
            
            Map<String, Object> result = new HashMap<>();
            result.put("captchaId", captchaId);
            result.put("captchaImage", captchaImage);
            
            logger.info("验证码生成完成，ID: {}", captchaId);
            return Result.success("验证码生成成功", result);
        } catch (Exception e) {
            logger.error("验证码生成失败", e);
            return Result.error("验证码生成失败: " + e.getMessage());
        }
    }

    /**
     * 验证验证码
     */
    @Operation(summary = "验证验证码", description = "验证用户输入的验证码")
    @PostMapping(value = "/verify", produces = "application/json", consumes = "application/json")
    public Result<String> verifyCaptcha(@RequestBody Map<String, String> params) {
        String captchaId = params.get("captchaId");
        String userInput = params.get("captchaCode");
        
        if (captchaId == null || userInput == null) {
            return Result.error("参数不能为空");
        }
        
        // 检查验证码是否存在
        String storedCode = CAPTCHA_STORE.get(captchaId);
        if (storedCode == null) {
            return Result.error("验证码不存在或已过期");
        }
        
        // 检查是否过期
        Long createTime = CAPTCHA_TIME.get(captchaId);
        if (createTime == null || System.currentTimeMillis() - createTime > CAPTCHA_EXPIRE_TIME) {
            CAPTCHA_STORE.remove(captchaId);
            CAPTCHA_TIME.remove(captchaId);
            return Result.error("验证码已过期");
        }
        
        // 验证码验证（忽略大小写）
        if (storedCode.equals(userInput.toLowerCase())) {
            // 验证成功后删除验证码（一次性使用）
            CAPTCHA_STORE.remove(captchaId);
            CAPTCHA_TIME.remove(captchaId);
            return Result.success("验证码验证成功");
        } else {
            return Result.error("验证码错误");
        }
    }
    
    /**
     * 清理过期验证码
     */
    private void cleanExpiredCaptcha() {
        long currentTime = System.currentTimeMillis();
        CAPTCHA_TIME.entrySet().removeIf(entry -> {
            boolean expired = currentTime - entry.getValue() > CAPTCHA_EXPIRE_TIME;
            if (expired) {
                CAPTCHA_STORE.remove(entry.getKey());
            }
            return expired;
        });
    }
}
