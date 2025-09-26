package com.example.demo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限验证注解
 * 用于标记需要特定权限才能访问的方法
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    
    /**
     * 需要的权限编码
     * 支持多个权限，默认为OR关系（有任意一个权限即可）
     */
    String[] value() default {};
    
    /**
     * 权限关系类型
     * AND: 需要所有权限
     * OR: 需要任意一个权限
     */
    LogicalType logical() default LogicalType.OR;
    
    /**
     * 权限验证失败时的错误消息
     */
    String message() default "权限不足，无法访问";
    
    /**
     * 逻辑关系枚举
     */
    enum LogicalType {
        AND, OR
    }
}
