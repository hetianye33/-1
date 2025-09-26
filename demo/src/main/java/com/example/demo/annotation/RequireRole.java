package com.example.demo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色验证注解
 * 用于标记需要特定角色才能访问的方法
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    
    /**
     * 需要的角色编码
     * 支持多个角色，默认为OR关系（有任意一个角色即可）
     */
    String[] value() default {};
    
    /**
     * 角色关系类型
     * AND: 需要所有角色
     * OR: 需要任意一个角色
     */
    LogicalType logical() default LogicalType.OR;
    
    /**
     * 角色验证失败时的错误消息
     */
    String message() default "角色权限不足，无法访问";
    
    /**
     * 逻辑关系枚举
     */
    enum LogicalType {
        AND, OR
    }
}
