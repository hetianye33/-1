package com.example.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 纯净验证码控制器
 * 不依赖任何自定义类，直接返回Map
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
@RestController
@RequestMapping("/pure-captcha")
@CrossOrigin
public class PureCaptchaController {

    private static final Logger logger = LoggerFactory.getLogger(PureCaptchaController.class);
    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    /**
     * 生成纯净验证码 - 直接返回Map，不使用Result类
     */
    @GetMapping(value = "/generate", produces = "application/json")
    public Map<String, Object> generatePureCaptcha() {
        logger.info("=== 开始生成纯净验证码 ===");
        
        Map<String, Object> response = new HashMap<>();
        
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
            
            // 生成SVG验证码图片
            String svgImage = generateSvgCaptcha(captchaCode);
            
            Map<String, Object> data = new HashMap<>();
            data.put("captchaId", captchaId);
            data.put("captchaCode", captchaCode);
            data.put("captchaImage", svgImage);
            
            response.put("code", 200);
            response.put("message", "验证码生成成功");
            response.put("data", data);
            response.put("timestamp", System.currentTimeMillis());
            
            logger.info("=== 纯净验证码生成完成 ===");
            return response;
            
        } catch (Exception e) {
            logger.error("=== 纯净验证码生成失败 ===", e);
            
            response.put("code", 500);
            response.put("message", "验证码生成失败: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
        }
    }
    
    /**
     * 最简单的测试接口
     */
    @GetMapping(value = "/test", produces = "application/json")
    public Map<String, Object> test() {
        logger.info("纯净验证码测试接口被调用");
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("message", "纯净验证码控制器正常工作");
        result.put("timestamp", System.currentTimeMillis());
        result.put("java_version", System.getProperty("java.version"));
        result.put("spring_profiles", System.getProperty("spring.profiles.active"));
        
        return result;
    }
    
    /**
     * 超级简单的Hello接口
     */
    @GetMapping(value = "/hello", produces = "text/plain")
    public String hello() {
        logger.info("Hello接口被调用");
        return "Hello World! Time: " + System.currentTimeMillis();
    }
    
    /**
     * 简单的用户注册接口（模拟）
     */
    @PostMapping(value = "/register", produces = "application/json", consumes = "application/json")
    public Map<String, Object> register(@RequestBody Map<String, Object> userData) {
        logger.info("=== 用户注册接口被调用 ===");
        logger.info("注册数据: {}", userData);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 简单的参数验证
            String userName = (String) userData.get("userName");
            String userPwd = (String) userData.get("userPwd");
            
            if (userName == null || userName.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "用户名不能为空");
                return response;
            }
            
            if (userPwd == null || userPwd.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "密码不能为空");
                return response;
            }
            
            // 模拟注册成功
            logger.info("用户注册成功: {}", userName);
            
            response.put("code", 200);
            response.put("message", "注册成功");
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("userId", System.currentTimeMillis() % 10000);
            responseData.put("userName", userName);
            responseData.put("registerTime", System.currentTimeMillis());
            
            response.put("data", responseData);
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            logger.error("用户注册失败", e);
            response.put("code", 500);
            response.put("message", "注册失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 简单的用户登录接口（模拟）
     */
    @PostMapping(value = "/login", produces = "application/json", consumes = "application/json")
    public Map<String, Object> login(@RequestBody Map<String, Object> loginData) {
        logger.info("=== 用户登录接口被调用 ===");
        logger.info("登录数据: {}", loginData);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String userName = (String) loginData.get("userName");
            String password = (String) loginData.get("password");
            String captchaId = (String) loginData.get("captchaId");
            String captchaCode = (String) loginData.get("captchaCode");
            
            // 简单验证
            if (userName == null || userName.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "用户名不能为空");
                return response;
            }
            
            if (password == null || password.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "密码不能为空");
                return response;
            }
            
            // 模拟登录成功
            logger.info("用户登录成功: {}", userName);
            
            response.put("code", 200);
            response.put("message", "登录成功");
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", "mock-jwt-token-" + System.currentTimeMillis());
            responseData.put("userId", 1001);
            responseData.put("userName", userName);
            responseData.put("userEmail", userName + "@example.com");
            responseData.put("loginTime", System.currentTimeMillis());
            
            response.put("data", responseData);
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            logger.error("用户登录失败", e);
            response.put("code", 500);
            response.put("message", "登录失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 简单的用户列表接口（模拟）
     */
    @GetMapping(value = "/user-list", produces = "application/json")
    public Map<String, Object> getUserList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "") String userName,
            @RequestParam(defaultValue = "") String realName) {
        
        logger.info("=== 用户列表接口被调用 ===");
        logger.info("分页参数: pageNum={}, pageSize={}, userName={}, realName={}", 
                   pageNum, pageSize, userName, realName);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 模拟用户数据
            java.util.List<Map<String, Object>> users = new java.util.ArrayList<>();
            
            // 创建几个模拟用户
            for (int i = 1; i <= Math.min(pageSize, 5); i++) {
                Map<String, Object> user = new HashMap<>();
                user.put("userId", 1000 + i);
                user.put("userName", "user" + i);
                user.put("realName", "用户" + i);
                user.put("userEmail", "user" + i + "@example.com");
                user.put("userPhone", "1380000000" + i);
                user.put("userStatus", 1);
                user.put("createTime", System.currentTimeMillis() - i * 86400000L); // i天前
                user.put("updateTime", System.currentTimeMillis());
                users.add(user);
            }
            
            // 如果有搜索条件，过滤数据
            if (!userName.isEmpty()) {
                users = users.stream()
                    .filter(user -> user.get("userName").toString().contains(userName))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            if (!realName.isEmpty()) {
                users = users.stream()
                    .filter(user -> user.get("realName").toString().contains(realName))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            // 构建分页数据
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("records", users);
            pageData.put("total", 15); // 模拟总数
            pageData.put("size", pageSize);
            pageData.put("current", pageNum);
            pageData.put("pages", 2); // 模拟总页数
            
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", pageData);
            response.put("timestamp", System.currentTimeMillis());
            
            logger.info("用户列表查询成功，返回{}条数据", users.size());
            return response;
            
        } catch (Exception e) {
            logger.error("用户列表查询失败", e);
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 简单的用户详情接口（模拟）
     */
    @GetMapping(value = "/user/{id}", produces = "application/json")
    public Map<String, Object> getUserById(@PathVariable int id) {
        logger.info("=== 用户详情接口被调用 ===");
        logger.info("用户ID: {}", id);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> user = new HashMap<>();
            user.put("userId", id);
            user.put("userName", "user" + id);
            user.put("realName", "用户" + id);
            user.put("userEmail", "user" + id + "@example.com");
            user.put("userPhone", "1380000000" + id);
            user.put("userStatus", 1);
            user.put("createTime", System.currentTimeMillis() - 86400000L);
            user.put("updateTime", System.currentTimeMillis());
            
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", user);
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            logger.error("用户详情查询失败", e);
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 简单的用户更新接口（模拟）
     */
    @PutMapping(value = "/user/{id}", produces = "application/json", consumes = "application/json")
    public Map<String, Object> updateUser(@PathVariable int id, @RequestBody Map<String, Object> userData) {
        logger.info("=== 用户更新接口被调用 ===");
        logger.info("用户ID: {}, 更新数据: {}", id, userData);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            response.put("code", 200);
            response.put("message", "更新成功");
            
            Map<String, Object> updateData = new HashMap<>();
            updateData.put("userId", id);
            updateData.put("updated", true);
            
            response.put("data", updateData);
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            logger.error("用户更新失败", e);
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 简单的用户删除接口（模拟）
     */
    @DeleteMapping(value = "/user/{id}", produces = "application/json")
    public Map<String, Object> deleteUser(@PathVariable int id) {
        logger.info("=== 用户删除接口被调用 ===");
        logger.info("用户ID: {}", id);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            response.put("code", 200);
            response.put("message", "删除成功");
            
            Map<String, Object> deleteData = new HashMap<>();
            deleteData.put("userId", id);
            deleteData.put("deleted", true);
            
            response.put("data", deleteData);
            response.put("timestamp", System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            logger.error("用户删除失败", e);
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 获取用户权限菜单接口（模拟）
     */
    @GetMapping(value = "/user-menus", produces = "application/json")
    public Map<String, Object> getUserMenus(@RequestParam(defaultValue = "1") int userId) {
        logger.info("=== 获取用户权限菜单接口被调用 ===");
        logger.info("用户ID: {}", userId);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 模拟菜单数据
            java.util.List<Map<String, Object>> menus = new java.util.ArrayList<>();
            
            // 系统管理菜单
            Map<String, Object> systemMenu = new HashMap<>();
            systemMenu.put("menuId", 1);
            systemMenu.put("menuName", "系统管理");
            systemMenu.put("menuPath", "/system");
            systemMenu.put("menuIcon", "Setting");
            systemMenu.put("parentId", 0);
            systemMenu.put("sortOrder", 1);
            
            java.util.List<Map<String, Object>> systemChildren = new java.util.ArrayList<>();
            
            Map<String, Object> userMgmt = new HashMap<>();
            userMgmt.put("menuId", 4);
            userMgmt.put("menuName", "用户管理");
            userMgmt.put("menuPath", "/system/user");
            userMgmt.put("menuIcon", "User");
            userMgmt.put("component", "UserManagement");
            userMgmt.put("parentId", 1);
            userMgmt.put("sortOrder", 1);
            systemChildren.add(userMgmt);
            
            Map<String, Object> roleMgmt = new HashMap<>();
            roleMgmt.put("menuId", 5);
            roleMgmt.put("menuName", "角色管理");
            roleMgmt.put("menuPath", "/system/role");
            roleMgmt.put("menuIcon", "UserFilled");
            roleMgmt.put("component", "RoleManagement");
            roleMgmt.put("parentId", 1);
            roleMgmt.put("sortOrder", 2);
            systemChildren.add(roleMgmt);
            
            systemMenu.put("children", systemChildren);
            menus.add(systemMenu);
            
            // 业务管理菜单
            Map<String, Object> businessMenu = new HashMap<>();
            businessMenu.put("menuId", 2);
            businessMenu.put("menuName", "业务管理");
            businessMenu.put("menuPath", "/business");
            businessMenu.put("menuIcon", "Management");
            businessMenu.put("parentId", 0);
            businessMenu.put("sortOrder", 2);
            
            java.util.List<Map<String, Object>> businessChildren = new java.util.ArrayList<>();
            
            Map<String, Object> productMgmt = new HashMap<>();
            productMgmt.put("menuId", 7);
            productMgmt.put("menuName", "商品管理");
            productMgmt.put("menuPath", "/business/product");
            productMgmt.put("menuIcon", "Goods");
            productMgmt.put("component", "ProductManagement");
            productMgmt.put("parentId", 2);
            productMgmt.put("sortOrder", 1);
            businessChildren.add(productMgmt);
            
            Map<String, Object> inventoryMgmt = new HashMap<>();
            inventoryMgmt.put("menuId", 8);
            inventoryMgmt.put("menuName", "库存管理");
            inventoryMgmt.put("menuPath", "/business/inventory");
            inventoryMgmt.put("menuIcon", "Box");
            inventoryMgmt.put("component", "InventoryManagement");
            inventoryMgmt.put("parentId", 2);
            inventoryMgmt.put("sortOrder", 2);
            businessChildren.add(inventoryMgmt);
            
            businessMenu.put("children", businessChildren);
            menus.add(businessMenu);
            
            response.put("code", 200);
            response.put("message", "获取菜单成功");
            response.put("data", menus);
            response.put("timestamp", System.currentTimeMillis());
            
            logger.info("用户权限菜单获取成功，返回{}个主菜单", menus.size());
            return response;
            
        } catch (Exception e) {
            logger.error("获取用户权限菜单失败", e);
            response.put("code", 500);
            response.put("message", "获取菜单失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 获取权限列表接口（模拟）
     */
    @GetMapping(value = "/permissions", produces = "application/json")
    public Map<String, Object> getPermissions() {
        logger.info("=== 获取权限列表接口被调用 ===");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 模拟权限数据
            java.util.List<Map<String, Object>> permissions = new java.util.ArrayList<>();
            
            // 用户管理权限
            Map<String, Object> userPerm = new HashMap<>();
            userPerm.put("permissionId", 1);
            userPerm.put("permissionName", "用户管理");
            userPerm.put("permissionCode", "user");
            userPerm.put("resourceType", "menu");
            userPerm.put("actionType", "view");
            userPerm.put("parentId", 0);
            permissions.add(userPerm);
            
            Map<String, Object> userView = new HashMap<>();
            userView.put("permissionId", 2);
            userView.put("permissionName", "查看用户");
            userView.put("permissionCode", "user:view");
            userView.put("resourceType", "api");
            userView.put("actionType", "view");
            userView.put("parentId", 1);
            permissions.add(userView);
            
            Map<String, Object> userCreate = new HashMap<>();
            userCreate.put("permissionId", 3);
            userCreate.put("permissionName", "创建用户");
            userCreate.put("permissionCode", "user:create");
            userCreate.put("resourceType", "api");
            userCreate.put("actionType", "create");
            userCreate.put("parentId", 1);
            permissions.add(userCreate);
            
            // 角色管理权限
            Map<String, Object> rolePerm = new HashMap<>();
            rolePerm.put("permissionId", 7);
            rolePerm.put("permissionName", "角色管理");
            rolePerm.put("permissionCode", "role");
            rolePerm.put("resourceType", "menu");
            rolePerm.put("actionType", "view");
            rolePerm.put("parentId", 0);
            permissions.add(rolePerm);
            
            response.put("code", 200);
            response.put("message", "获取权限列表成功");
            response.put("data", permissions);
            response.put("timestamp", System.currentTimeMillis());
            
            logger.info("权限列表获取成功，返回{}个权限", permissions.size());
            return response;
            
        } catch (Exception e) {
            logger.error("获取权限列表失败", e);
            response.put("code", 500);
            response.put("message", "获取权限列表失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 获取角色列表接口（模拟）
     */
    @GetMapping(value = "/roles", produces = "application/json")
    public Map<String, Object> getRoles() {
        logger.info("=== 获取角色列表接口被调用 ===");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 模拟角色数据
            java.util.List<Map<String, Object>> roles = new java.util.ArrayList<>();
            
            Map<String, Object> superAdmin = new HashMap<>();
            superAdmin.put("roleId", 1);
            superAdmin.put("roleCode", "SUPER_ADMIN");
            superAdmin.put("roleName", "超级管理员");
            superAdmin.put("roleDesc", "系统超级管理员，拥有所有权限");
            superAdmin.put("status", "1");
            roles.add(superAdmin);
            
            Map<String, Object> warehouseAdmin = new HashMap<>();
            warehouseAdmin.put("roleId", 2);
            warehouseAdmin.put("roleCode", "WAREHOUSE_ADMIN");
            warehouseAdmin.put("roleName", "仓库管理员");
            warehouseAdmin.put("roleDesc", "仓库管理员，负责仓库日常管理");
            warehouseAdmin.put("status", "1");
            roles.add(warehouseAdmin);
            
            Map<String, Object> operator = new HashMap<>();
            operator.put("roleId", 3);
            operator.put("roleCode", "OPERATOR");
            operator.put("roleName", "操作员");
            operator.put("roleDesc", "普通操作员，负责基础操作");
            operator.put("status", "1");
            roles.add(operator);
            
            Map<String, Object> viewer = new HashMap<>();
            viewer.put("roleId", 4);
            viewer.put("roleCode", "VIEWER");
            viewer.put("roleName", "查看员");
            viewer.put("roleDesc", "只读用户，只能查看数据");
            viewer.put("status", "1");
            roles.add(viewer);
            
            response.put("code", 200);
            response.put("message", "获取角色列表成功");
            response.put("data", roles);
            response.put("timestamp", System.currentTimeMillis());
            
            logger.info("角色列表获取成功，返回{}个角色", roles.size());
            return response;
            
        } catch (Exception e) {
            logger.error("获取角色列表失败", e);
            response.put("code", 500);
            response.put("message", "获取角色列表失败: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return response;
        }
    }
    
    /**
     * 生成SVG验证码图片
     */
    private String generateSvgCaptcha(String code) {
        try {
            logger.info("开始生成SVG验证码图片，代码: {}", code);
            
            Random random = new Random();
            StringBuilder svg = new StringBuilder();
            
            // SVG头部
            svg.append("<svg width=\"120\" height=\"40\" xmlns=\"http://www.w3.org/2000/svg\">");
            
            // 背景
            svg.append("<rect width=\"120\" height=\"40\" fill=\"#f8f9fa\" stroke=\"#dee2e6\" stroke-width=\"1\"/>");
            
            // 添加验证码文字
            for (int i = 0; i < code.length(); i++) {
                char ch = code.charAt(i);
                int x = 20 + i * 25;
                int y = 25 + random.nextInt(6) - 3; // 随机Y偏移
                int fontSize = 16 + random.nextInt(4); // 随机字体大小
                
                // 随机颜色
                String color = String.format("#%02x%02x%02x", 
                    30 + random.nextInt(100), 
                    30 + random.nextInt(100), 
                    30 + random.nextInt(100));
                
                svg.append(String.format(
                    "<text x=\"%d\" y=\"%d\" font-family=\"Arial, sans-serif\" font-size=\"%d\" font-weight=\"bold\" fill=\"%s\">%c</text>",
                    x, y, fontSize, color, ch
                ));
            }
            
            // 添加干扰线
            for (int i = 0; i < 3; i++) {
                int x1 = random.nextInt(120);
                int y1 = random.nextInt(40);
                int x2 = random.nextInt(120);
                int y2 = random.nextInt(40);
                String color = String.format("#%02x%02x%02x", 
                    100 + random.nextInt(100), 
                    100 + random.nextInt(100), 
                    100 + random.nextInt(100));
                
                svg.append(String.format(
                    "<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"%s\" stroke-width=\"1\" opacity=\"0.5\"/>",
                    x1, y1, x2, y2, color
                ));
            }
            
            // 添加噪点
            for (int i = 0; i < 20; i++) {
                int x = random.nextInt(120);
                int y = random.nextInt(40);
                String color = String.format("#%02x%02x%02x", 
                    50 + random.nextInt(150), 
                    50 + random.nextInt(150), 
                    50 + random.nextInt(150));
                
                svg.append(String.format(
                    "<circle cx=\"%d\" cy=\"%d\" r=\"1\" fill=\"%s\" opacity=\"0.6\"/>",
                    x, y, color
                ));
            }
            
            svg.append("</svg>");
            
            // 转换为data URL
            String svgData = java.util.Base64.getEncoder().encodeToString(svg.toString().getBytes("UTF-8"));
            String result = "data:image/svg+xml;base64," + svgData;
            
            logger.info("SVG验证码生成完成，长度: {}", result.length());
            return result;
            
        } catch (Exception e) {
            logger.error("生成SVG验证码失败", e);
            // 返回一个简单的文本替代
            return "data:text/plain;charset=utf-8," + code;
        }
    }
}
