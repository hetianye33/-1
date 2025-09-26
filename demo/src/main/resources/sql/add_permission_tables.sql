-- =============================================
-- 权限管理系统扩展表
-- 在现有warehouse_management数据库基础上添加权限管理功能
-- 创建时间: 2025-09-26
-- =============================================

USE warehouse_management;

-- =============================================
-- 1. 权限表
-- =============================================
CREATE TABLE IF NOT EXISTS permissions (
    permission_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码',
    resource_type VARCHAR(50) NOT NULL COMMENT '资源类型：menu,button,api',
    action_type VARCHAR(50) NOT NULL COMMENT '操作类型：view,create,update,delete,export',
    description TEXT COMMENT '权限描述',
    parent_id INT DEFAULT 0 COMMENT '父权限ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status CHAR(1) DEFAULT '1' COMMENT '状态：1-启用，0-禁用',
    is_delete CHAR(1) DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by INT COMMENT '创建人ID',
    update_by INT COMMENT '更新人ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- =============================================
-- 2. 角色权限关联表
-- =============================================
CREATE TABLE IF NOT EXISTS role_permissions (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id INT NOT NULL COMMENT '角色ID',
    permission_id INT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by INT COMMENT '创建人ID',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(permission_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- =============================================
-- 3. 菜单权限表
-- =============================================
CREATE TABLE IF NOT EXISTS menu_permissions (
    menu_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    menu_path VARCHAR(200) COMMENT '菜单路径',
    menu_icon VARCHAR(100) COMMENT '菜单图标',
    component VARCHAR(200) COMMENT '组件路径',
    parent_id INT DEFAULT 0 COMMENT '父菜单ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型：1-菜单，2-按钮',
    permission_code VARCHAR(100) COMMENT '权限编码',
    visible CHAR(1) DEFAULT '1' COMMENT '是否可见：1-显示，0-隐藏',
    status CHAR(1) DEFAULT '1' COMMENT '状态：1-启用，0-禁用',
    is_delete CHAR(1) DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by INT COMMENT '创建人ID',
    update_by INT COMMENT '更新人ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- =============================================
-- 4. 创建索引
-- =============================================
-- 权限表索引
CREATE INDEX idx_permissions_code ON permissions(permission_code);
CREATE INDEX idx_permissions_type ON permissions(resource_type);
CREATE INDEX idx_permissions_parent ON permissions(parent_id);
CREATE INDEX idx_permissions_status ON permissions(status, is_delete);

-- 菜单表索引
CREATE INDEX idx_menu_parent ON menu_permissions(parent_id);
CREATE INDEX idx_menu_permission ON menu_permissions(permission_code);
CREATE INDEX idx_menu_status ON menu_permissions(status, is_delete);

-- =============================================
-- 5. 更新现有角色表，添加预设角色
-- =============================================
INSERT INTO roles (role_code, role_name, role_desc, create_by) VALUES
('SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1),
('WAREHOUSE_ADMIN', '仓库管理员', '仓库管理员，负责仓库日常管理', 1),
('OPERATOR', '操作员', '普通操作员，负责基础操作', 1),
('VIEWER', '查看员', '只读用户，只能查看数据', 1)
ON DUPLICATE KEY UPDATE 
role_name = VALUES(role_name),
role_desc = VALUES(role_desc);

-- =============================================
-- 6. 插入预设权限数据
-- =============================================
-- 用户管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('用户管理', 'user', 'menu', 'view', '用户管理模块', 0, 1),
('查看用户', 'user:view', 'api', 'view', '查看用户列表', 1, 1),
('创建用户', 'user:create', 'api', 'create', '创建新用户', 1, 2),
('编辑用户', 'user:update', 'api', 'update', '编辑用户信息', 1, 3),
('删除用户', 'user:delete', 'api', 'delete', '删除用户', 1, 4),
('重置密码', 'user:reset', 'api', 'update', '重置用户密码', 1, 5);

-- 角色管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('角色管理', 'role', 'menu', 'view', '角色管理模块', 0, 2),
('查看角色', 'role:view', 'api', 'view', '查看角色列表', 7, 1),
('创建角色', 'role:create', 'api', 'create', '创建新角色', 7, 2),
('编辑角色', 'role:update', 'api', 'update', '编辑角色信息', 7, 3),
('删除角色', 'role:delete', 'api', 'delete', '删除角色', 7, 4),
('分配权限', 'role:assign', 'api', 'update', '为角色分配权限', 7, 5);

-- 商品管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('商品管理', 'product', 'menu', 'view', '商品管理模块', 0, 3),
('查看商品', 'product:view', 'api', 'view', '查看商品列表', 13, 1),
('创建商品', 'product:create', 'api', 'create', '创建新商品', 13, 2),
('编辑商品', 'product:update', 'api', 'update', '编辑商品信息', 13, 3),
('删除商品', 'product:delete', 'api', 'delete', '删除商品', 13, 4),
('导入商品', 'product:import', 'api', 'create', '批量导入商品', 13, 5),
('导出商品', 'product:export', 'api', 'export', '导出商品数据', 13, 6);

-- 库存管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('库存管理', 'inventory', 'menu', 'view', '库存管理模块', 0, 4),
('查看库存', 'inventory:view', 'api', 'view', '查看库存信息', 20, 1),
('库存调整', 'inventory:adjust', 'api', 'update', '调整库存数量', 20, 2),
('库存盘点', 'inventory:check', 'api', 'create', '库存盘点操作', 20, 3),
('库存报表', 'inventory:report', 'api', 'view', '查看库存报表', 20, 4);

-- 入库管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('入库管理', 'inbound', 'menu', 'view', '入库管理模块', 0, 5),
('查看入库', 'inbound:view', 'api', 'view', '查看入库记录', 25, 1),
('创建入库', 'inbound:create', 'api', 'create', '创建入库单', 25, 2),
('审核入库', 'inbound:audit', 'api', 'update', '审核入库单', 25, 3),
('删除入库', 'inbound:delete', 'api', 'delete', '删除入库单', 25, 4);

-- 出库管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('出库管理', 'outbound', 'menu', 'view', '出库管理模块', 0, 6),
('查看出库', 'outbound:view', 'api', 'view', '查看出库记录', 30, 1),
('创建出库', 'outbound:create', 'api', 'create', '创建出库单', 30, 2),
('审核出库', 'outbound:audit', 'api', 'update', '审核出库单', 30, 3),
('删除出库', 'outbound:delete', 'api', 'delete', '删除出库单', 30, 4);

-- 供应商管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('供应商管理', 'supplier', 'menu', 'view', '供应商管理模块', 0, 7),
('查看供应商', 'supplier:view', 'api', 'view', '查看供应商列表', 35, 1),
('创建供应商', 'supplier:create', 'api', 'create', '创建新供应商', 35, 2),
('编辑供应商', 'supplier:update', 'api', 'update', '编辑供应商信息', 35, 3),
('删除供应商', 'supplier:delete', 'api', 'delete', '删除供应商', 35, 4);

-- 客户管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('客户管理', 'customer', 'menu', 'view', '客户管理模块', 0, 8),
('查看客户', 'customer:view', 'api', 'view', '查看客户列表', 40, 1),
('创建客户', 'customer:create', 'api', 'create', '创建新客户', 40, 2),
('编辑客户', 'customer:update', 'api', 'update', '编辑客户信息', 40, 3),
('删除客户', 'customer:delete', 'api', 'delete', '删除客户', 40, 4);

-- 报表管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, action_type, description, parent_id, sort_order) VALUES
('报表管理', 'report', 'menu', 'view', '报表管理模块', 0, 9),
('库存报表', 'report:inventory', 'api', 'view', '查看库存报表', 45, 1),
('入库报表', 'report:inbound', 'api', 'view', '查看入库报表', 45, 2),
('出库报表', 'report:outbound', 'api', 'view', '查看出库报表', 45, 3),
('财务报表', 'report:finance', 'api', 'view', '查看财务报表', 45, 4);

-- =============================================
-- 7. 插入菜单数据
-- =============================================
INSERT INTO menu_permissions (menu_name, menu_path, menu_icon, component, parent_id, sort_order, menu_type, permission_code) VALUES
-- 主菜单
('系统管理', '/system', 'Setting', '', 0, 1, 1, ''),
('业务管理', '/business', 'Management', '', 0, 2, 1, ''),
('报表中心', '/report', 'DataAnalysis', '', 0, 3, 1, ''),

-- 系统管理子菜单
('用户管理', '/system/user', 'User', 'UserManagement', 1, 1, 1, 'user:view'),
('角色管理', '/system/role', 'UserFilled', 'RoleManagement', 1, 2, 1, 'role:view'),
('权限管理', '/system/permission', 'Lock', 'PermissionManagement', 1, 3, 1, 'permission:view'),

-- 业务管理子菜单
('商品管理', '/business/product', 'Goods', 'ProductManagement', 2, 1, 1, 'product:view'),
('库存管理', '/business/inventory', 'Box', 'InventoryManagement', 2, 2, 1, 'inventory:view'),
('入库管理', '/business/inbound', 'Download', 'InboundManagement', 2, 3, 1, 'inbound:view'),
('出库管理', '/business/outbound', 'Upload', 'OutboundManagement', 2, 4, 1, 'outbound:view'),
('供应商管理', '/business/supplier', 'OfficeBuilding', 'SupplierManagement', 2, 5, 1, 'supplier:view'),
('客户管理', '/business/customer', 'Avatar', 'CustomerManagement', 2, 6, 1, 'customer:view'),

-- 报表中心子菜单
('库存报表', '/report/inventory', 'PieChart', 'InventoryReport', 3, 1, 1, 'report:inventory'),
('入库报表', '/report/inbound', 'TrendCharts', 'InboundReport', 3, 2, 1, 'report:inbound'),
('出库报表', '/report/outbound', 'DataLine', 'OutboundReport', 3, 3, 1, 'report:outbound'),
('财务报表', '/report/finance', 'Money', 'FinanceReport', 3, 4, 1, 'report:finance');

-- =============================================
-- 8. 为超级管理员分配所有权限
-- =============================================
INSERT INTO role_permissions (role_id, permission_id, create_by)
SELECT 
    (SELECT role_id FROM roles WHERE role_code = 'SUPER_ADMIN'),
    permission_id,
    1
FROM permissions
WHERE status = '1' AND is_delete = '0';

-- =============================================
-- 9. 为默认管理员用户分配超级管理员角色
-- =============================================
INSERT INTO user_roles (user_id, role_id)
SELECT 1, role_id FROM roles WHERE role_code = 'SUPER_ADMIN'
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- =============================================
-- 10. 创建权限查询视图
-- =============================================
CREATE OR REPLACE VIEW user_permissions_view AS
SELECT DISTINCT
    u.user_id,
    u.user_name,
    u.real_name,
    r.role_id,
    r.role_code,
    r.role_name,
    p.permission_id,
    p.permission_code,
    p.permission_name,
    p.resource_type,
    p.action_type
FROM users u
LEFT JOIN user_roles ur ON u.user_id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.role_id
LEFT JOIN role_permissions rp ON r.role_id = rp.role_id
LEFT JOIN permissions p ON rp.permission_id = p.permission_id
WHERE u.is_delete = '0' 
  AND u.user_state = '1'
  AND (r.is_delete = '0' OR r.is_delete IS NULL)
  AND (p.status = '1' OR p.status IS NULL)
  AND (p.is_delete = '0' OR p.is_delete IS NULL);

COMMIT;
