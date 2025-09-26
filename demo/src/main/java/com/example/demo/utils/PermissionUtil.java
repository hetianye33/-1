package com.example.demo.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 权限工具类
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@Component
public class PermissionUtil {

    private static final Logger logger = LoggerFactory.getLogger(PermissionUtil.class);

    /**
     * 检查用户是否有指定权限
     * 
     * @param userPermissions 用户权限列表
     * @param requiredPermission 需要的权限
     * @return 是否有权限
     */
    public boolean hasPermission(Set<String> userPermissions, String requiredPermission) {
        if (userPermissions == null || userPermissions.isEmpty()) {
            return false;
        }
        
        if (requiredPermission == null || requiredPermission.trim().isEmpty()) {
            return true;
        }
        
        // 检查是否有超级管理员权限
        if (userPermissions.contains("*") || userPermissions.contains("admin:*")) {
            return true;
        }
        
        // 检查具体权限
        return userPermissions.contains(requiredPermission);
    }

    /**
     * 检查用户是否有任意一个权限
     * 
     * @param userPermissions 用户权限列表
     * @param requiredPermissions 需要的权限列表
     * @return 是否有权限
     */
    public boolean hasAnyPermission(Set<String> userPermissions, String... requiredPermissions) {
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            return true;
        }
        
        for (String permission : requiredPermissions) {
            if (hasPermission(userPermissions, permission)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 检查用户是否有所有权限
     * 
     * @param userPermissions 用户权限列表
     * @param requiredPermissions 需要的权限列表
     * @return 是否有权限
     */
    public boolean hasAllPermissions(Set<String> userPermissions, String... requiredPermissions) {
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            return true;
        }
        
        for (String permission : requiredPermissions) {
            if (!hasPermission(userPermissions, permission)) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 模拟获取用户权限（实际项目中应该从数据库获取）
     * 
     * @param userId 用户ID
     * @return 用户权限集合
     */
    public Set<String> getUserPermissions(Integer userId) {
        logger.info("获取用户权限，用户ID: {}", userId);
        
        // 模拟权限数据
        Set<String> permissions = new HashSet<>();
        
        if (userId == 1) {
            // 超级管理员
            permissions.add("*");
        } else if (userId == 2) {
            // 仓库管理员
            permissions.add("user:view");
            permissions.add("product:view");
            permissions.add("product:create");
            permissions.add("product:update");
            permissions.add("inventory:view");
            permissions.add("inventory:adjust");
            permissions.add("inbound:view");
            permissions.add("inbound:create");
            permissions.add("outbound:view");
            permissions.add("outbound:create");
        } else if (userId == 3) {
            // 普通操作员
            permissions.add("product:view");
            permissions.add("inventory:view");
            permissions.add("inbound:view");
            permissions.add("outbound:view");
        } else {
            // 查看员
            permissions.add("user:view");
            permissions.add("product:view");
            permissions.add("inventory:view");
        }
        
        logger.info("用户权限: {}", permissions);
        return permissions;
    }

    /**
     * 模拟获取用户角色
     * 
     * @param userId 用户ID
     * @return 用户角色集合
     */
    public Set<String> getUserRoles(Integer userId) {
        logger.info("获取用户角色，用户ID: {}", userId);
        
        Set<String> roles = new HashSet<>();
        
        if (userId == 1) {
            roles.add("SUPER_ADMIN");
        } else if (userId == 2) {
            roles.add("WAREHOUSE_ADMIN");
        } else if (userId == 3) {
            roles.add("OPERATOR");
        } else {
            roles.add("VIEWER");
        }
        
        logger.info("用户角色: {}", roles);
        return roles;
    }

    /**
     * 检查用户是否有指定角色
     * 
     * @param userRoles 用户角色列表
     * @param requiredRole 需要的角色
     * @return 是否有角色
     */
    public boolean hasRole(Set<String> userRoles, String requiredRole) {
        if (userRoles == null || userRoles.isEmpty()) {
            return false;
        }
        
        if (requiredRole == null || requiredRole.trim().isEmpty()) {
            return true;
        }
        
        // 检查是否有超级管理员角色
        if (userRoles.contains("SUPER_ADMIN")) {
            return true;
        }
        
        return userRoles.contains(requiredRole);
    }

    /**
     * 构建用户权限信息
     * 
     * @param userId 用户ID
     * @return 权限信息Map
     */
    public Map<String, Object> buildUserAuthInfo(Integer userId) {
        Map<String, Object> authInfo = new HashMap<>();
        
        Set<String> permissions = getUserPermissions(userId);
        Set<String> roles = getUserRoles(userId);
        
        authInfo.put("userId", userId);
        authInfo.put("permissions", permissions);
        authInfo.put("roles", roles);
        authInfo.put("timestamp", System.currentTimeMillis());
        
        return authInfo;
    }
}
