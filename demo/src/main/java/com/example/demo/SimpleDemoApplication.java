package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 简化的启动类 - 用于验证码功能测试
 * 排除所有数据库相关配置
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
    org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
    com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration.class,
    org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration.class
}, scanBasePackages = {
    "com.example.demo.controller",
    "com.example.demo.config",
    "com.example.demo.common"
})
public class SimpleDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimpleDemoApplication.class, args);
        System.out.println("===========================================");
        System.out.println("简化版仓库管理系统启动成功！");
        System.out.println("后端服务地址: http://localhost:8080/api/");
        System.out.println("测试接口: http://localhost:8080/api/test/ping");
        System.out.println("验证码接口: http://localhost:8080/api/pure-captcha/generate");
        System.out.println("===========================================");
    }
}
