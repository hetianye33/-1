package com.example.demo.controller;

import com.example.demo.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于测试基本API功能
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@RestController
@RequestMapping("/test")
@CrossOrigin
@Tag(name = "测试接口", description = "用于测试基本功能的接口")
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(TestController.class);

    /**
     * 健康检查接口
     */
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    @GetMapping(value = "/health", produces = "application/json")
    public Result<Map<String, Object>> health() {
        try {
            logger.info("健康检查接口被调用");
            
            Map<String, Object> result = new HashMap<>();
            result.put("status", "UP");
            result.put("timestamp", System.currentTimeMillis());
            result.put("message", "服务运行正常");
            
            return Result.success("健康检查成功", result);
        } catch (Exception e) {
            logger.error("健康检查失败", e);
            return Result.error("健康检查失败: " + e.getMessage());
        }
    }

    /**
     * 简单测试接口
     */
    @Operation(summary = "简单测试", description = "返回简单的测试数据")
    @GetMapping(value = "/simple", produces = "application/json")
    public Result<String> simple() {
        try {
            logger.info("简单测试接口被调用");
            return Result.success("测试成功", "Hello, World!");
        } catch (Exception e) {
            logger.error("简单测试失败", e);
            return Result.error("测试失败: " + e.getMessage());
        }
    }

    /**
     * 最简单的测试接口
     */
    @GetMapping(value = "/ping", produces = "application/json")
    public Map<String, Object> ping() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("timestamp", System.currentTimeMillis());
        result.put("message", "pong");
        return result;
    }
}
