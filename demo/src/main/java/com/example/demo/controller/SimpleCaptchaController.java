package com.example.demo.controller;

import com.example.demo.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单验证码控制器
 * 不依赖任何外部资源，纯内存实现
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@RestController
@RequestMapping("/simple-captcha")
@CrossOrigin
@Tag(name = "简单验证码管理", description = "简单验证码相关接口")
public class SimpleCaptchaController {

    private static final Logger logger = LoggerFactory.getLogger(SimpleCaptchaController.class);
    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 4;
    
    // 使用线程安全的Map存储验证码
    private static final Map<String, String> CAPTCHA_STORE = new ConcurrentHashMap<>();
    private static final Map<String, Long> CAPTCHA_TIME = new ConcurrentHashMap<>();
    private static final long CAPTCHA_EXPIRE_TIME = 5 * 60 * 1000; // 5分钟过期

    /**
     * 生成简单验证码
     */
    @Operation(summary = "生成简单验证码", description = "生成纯文本验证码")
    @GetMapping(value = "/generate", produces = "application/json")
    public Result<Map<String, Object>> generateSimpleCaptcha() {
        logger.info("=== 开始生成简单验证码 ===");
        
        try {
            // 生成验证码
            logger.info("步骤1: 生成随机代码");
            String captchaCode = generateRandomCode();
            logger.info("步骤1完成: 代码 = {}", captchaCode);
            
            // 生成图片
            logger.info("步骤2: 生成图片");
            String captchaImage = generateTextImage(captchaCode);
            logger.info("步骤2完成: 图片长度 = {}", captchaImage.length());
            
            // 生成唯一标识
            logger.info("步骤3: 生成ID");
            String captchaId = UUID.randomUUID().toString();
            logger.info("步骤3完成: ID = {}", captchaId);
            
            // 存储验证码
            logger.info("步骤4: 存储验证码");
            CAPTCHA_STORE.put(captchaId, captchaCode.toLowerCase());
            CAPTCHA_TIME.put(captchaId, System.currentTimeMillis());
            logger.info("步骤4完成: 存储完成");
            
            // 清理过期验证码
            logger.info("步骤5: 清理过期验证码");
            cleanExpiredCaptcha();
            logger.info("步骤5完成: 清理完成");
            
            // 构建结果
            logger.info("步骤6: 构建结果");
            Map<String, Object> result = new HashMap<>();
            result.put("captchaId", captchaId);
            result.put("captchaImage", captchaImage);
            result.put("captchaCode", captchaCode); // 临时显示，生产环境应删除
            logger.info("步骤6完成: 结果构建完成");
            
            logger.info("=== 简单验证码生成完成 ===");
            return Result.success("验证码生成成功", result);
        } catch (Exception e) {
            logger.error("=== 简单验证码生成失败 ===", e);
            logger.error("错误类型: {}", e.getClass().getName());
            logger.error("错误消息: {}", e.getMessage());
            if (e.getCause() != null) {
                logger.error("根本原因: {}", e.getCause().getMessage());
            }
            return Result.error("验证码生成失败: " + e.getMessage());
        }
    }

    /**
     * 验证验证码
     */
    @Operation(summary = "验证验证码", description = "验证用户输入的验证码")
    @PostMapping(value = "/verify", produces = "application/json", consumes = "application/json")
    public Result<String> verifyCaptcha(@RequestBody Map<String, String> params) {
        try {
            String captchaId = params.get("captchaId");
            String userInput = params.get("captchaCode");
            
            logger.info("验证验证码，ID: {}, 用户输入: {}", captchaId, userInput);
            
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
        } catch (Exception e) {
            logger.error("验证码验证失败", e);
            return Result.error("验证码验证失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成随机验证码
     */
    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        
        return code.toString();
    }
    
    /**
     * 生成简单的SVG验证码图片
     */
    private String generateTextImage(String code) {
        try {
            logger.info("开始生成SVG图片，代码: {}", code);
            
            // 生成简单的SVG验证码
            StringBuilder svg = new StringBuilder();
            svg.append("<svg width=\"120\" height=\"40\" xmlns=\"http://www.w3.org/2000/svg\">");
            svg.append("<rect width=\"120\" height=\"40\" fill=\"#f8f9fa\" stroke=\"#dee2e6\" stroke-width=\"1\"/>");
            
            // 添加验证码文字
            svg.append("<text x=\"60\" y=\"25\" font-family=\"Arial, sans-serif\" font-size=\"18\" font-weight=\"bold\" ");
            svg.append("text-anchor=\"middle\" dominant-baseline=\"middle\" fill=\"#495057\">");
            svg.append(code);
            svg.append("</text>");
            
            svg.append("</svg>");
            
            logger.info("SVG生成完成，长度: {}", svg.length());
            
            // 转换为data URL
            byte[] svgBytes = svg.toString().getBytes("UTF-8");
            String svgData = java.util.Base64.getEncoder().encodeToString(svgBytes);
            String result = "data:image/svg+xml;base64," + svgData;
            
            logger.info("Base64编码完成，最终长度: {}", result.length());
            return result;
        } catch (Exception e) {
            logger.error("生成SVG图片失败", e);
            // 返回一个简单的文本替代
            return "data:text/plain;charset=utf-8," + code;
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
