-- ========================================
-- 仓库管理系统数据库创建脚本
-- 创建时间: 2025-09-25
-- ========================================

-- 创建数据库
DROP DATABASE IF EXISTS warehouse_management;
CREATE DATABASE warehouse_management 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE warehouse_management;

-- ========================================
-- 1. 用户和权限管理表
-- ========================================

-- 用户表
CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_code VARCHAR(50) NULL UNIQUE COMMENT '用户编码',
    user_name VARCHAR(50) NULL COMMENT '用户名',
    user_pwd VARCHAR(255) NULL COMMENT '密码哈希值',
    password_salt VARCHAR(32) NULL COMMENT '密码盐值',
    hash_algorithm VARCHAR(20) NULL DEFAULT 'SHA256' COMMENT '哈希算法',
    real_name VARCHAR(50) NULL COMMENT '真实姓名',
    phone VARCHAR(20) NULL COMMENT '手机号',
    email VARCHAR(100) NULL COMMENT '邮箱',
    user_type CHAR(1) NULL DEFAULT '3' COMMENT '1 超级管理员，2 管理员，3 普通用户',
    user_state CHAR(1) NULL DEFAULT '0' COMMENT '0 未审核，1 已审核',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    last_login_time DATETIME NULL COMMENT '最后登录时间',
    login_fail_count INT NULL DEFAULT 0 COMMENT '登录失败次数',
    account_locked_until DATETIME NULL COMMENT '账户锁定到期时间',
    password_expire_date DATE NULL COMMENT '密码过期日期',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 角色表
CREATE TABLE roles (
    role_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_desc VARCHAR(200) NULL COMMENT '角色描述',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '角色表';

-- 用户角色关联表
CREATE TABLE user_roles (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id)
) COMMENT '用户角色关联表';

-- ========================================
-- 2. 供应商和客户管理表
-- ========================================

-- 供应商表
CREATE TABLE suppliers (
    supplier_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(50) NOT NULL UNIQUE COMMENT '供应商编码',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    contact_person VARCHAR(50) NULL COMMENT '联系人',
    phone VARCHAR(20) NULL COMMENT '联系电话',
    email VARCHAR(100) NULL COMMENT '邮箱',
    address VARCHAR(200) NULL COMMENT '地址',
    status CHAR(1) NULL DEFAULT '1' COMMENT '0 禁用，1 启用',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '供应商表';

-- 客户表
CREATE TABLE customers (
    customer_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(50) NOT NULL UNIQUE COMMENT '客户编码',
    customer_name VARCHAR(100) NOT NULL COMMENT '客户名称',
    contact_person VARCHAR(50) NULL COMMENT '联系人',
    phone VARCHAR(20) NULL COMMENT '联系电话',
    email VARCHAR(100) NULL COMMENT '邮箱',
    address VARCHAR(200) NULL COMMENT '地址',
    status CHAR(1) NULL DEFAULT '1' COMMENT '0 禁用，1 启用',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '客户表';

-- ========================================
-- 3. 仓库和货位管理表
-- ========================================

-- 仓库表
CREATE TABLE warehouses (
    warehouse_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    warehouse_code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
    warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    warehouse_type CHAR(1) NULL DEFAULT '1' COMMENT '1 普通仓库，2 冷藏仓库，3 危险品仓库',
    address VARCHAR(200) NULL COMMENT '仓库地址',
    manager_id INT NULL COMMENT '仓库管理员ID',
    area DECIMAL(10,2) NULL COMMENT '仓库面积(平方米)',
    status CHAR(1) NULL DEFAULT '1' COMMENT '0 禁用，1 启用',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '仓库表';

-- 货位表
CREATE TABLE locations (
    location_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    warehouse_id INT NOT NULL COMMENT '仓库ID',
    location_code VARCHAR(50) NOT NULL COMMENT '货位编码',
    zone_code VARCHAR(20) NULL COMMENT '区域编码',
    shelf_code VARCHAR(20) NULL COMMENT '货架编码',
    level_code VARCHAR(10) NULL COMMENT '层级编码',
    location_type CHAR(1) NULL DEFAULT '1' COMMENT '1 普通货位，2 冷藏货位，3 危险品货位',
    max_weight DECIMAL(10,2) NULL COMMENT '最大承重(kg)',
    max_volume DECIMAL(10,2) NULL COMMENT '最大体积(立方米)',
    status CHAR(1) NULL DEFAULT '1' COMMENT '0 禁用，1 启用，2 占用',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_warehouse_location (warehouse_id, location_code)
) COMMENT '货位表';

-- ========================================
-- 4. 商品管理表
-- ========================================

-- 商品分类表
CREATE TABLE product_categories (
    category_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_code VARCHAR(50) NOT NULL UNIQUE COMMENT '分类编码',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id INT NULL DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    level_num INT NULL DEFAULT 1 COMMENT '分类层级',
    sort_order INT NULL DEFAULT 0 COMMENT '排序',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '商品分类表';

-- 商品表
CREATE TABLE products (
    product_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category_id INT NULL COMMENT '分类ID',
    brand VARCHAR(50) NULL COMMENT '品牌',
    model VARCHAR(50) NULL COMMENT '型号',
    unit VARCHAR(10) NOT NULL DEFAULT '个' COMMENT '计量单位',
    spec VARCHAR(100) NULL COMMENT '规格',
    weight DECIMAL(10,3) NULL COMMENT '重量(kg)',
    volume DECIMAL(10,3) NULL COMMENT '体积(立方米)',
    cost_price DECIMAL(10,2) NULL COMMENT '成本价',
    sale_price DECIMAL(10,2) NULL COMMENT '销售价',
    min_stock INT NULL DEFAULT 0 COMMENT '最低库存',
    max_stock INT NULL DEFAULT 0 COMMENT '最高库存',
    shelf_life INT NULL COMMENT '保质期(天)',
    storage_condition VARCHAR(100) NULL COMMENT '存储条件',
    product_desc TEXT NULL COMMENT '商品描述',
    status CHAR(1) NULL DEFAULT '1' COMMENT '0 禁用，1 启用',
    is_delete CHAR(1) NULL DEFAULT '0' COMMENT '0 正常，1 已删除',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '商品表';

-- ========================================
-- 5. 库存管理表
-- ========================================

-- 库存表
CREATE TABLE inventory (
    inventory_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    warehouse_id INT NOT NULL COMMENT '仓库ID',
    location_id INT NULL COMMENT '货位ID',
    product_id INT NOT NULL COMMENT '商品ID',
    batch_no VARCHAR(50) NULL COMMENT '批次号',
    quantity INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    available_quantity INT NOT NULL DEFAULT 0 COMMENT '可用数量',
    locked_quantity INT NOT NULL DEFAULT 0 COMMENT '锁定数量',
    cost_price DECIMAL(10,2) NULL COMMENT '成本价',
    production_date DATE NULL COMMENT '生产日期',
    expire_date DATE NULL COMMENT '过期日期',
    last_update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_inventory (warehouse_id, location_id, product_id, batch_no)
) COMMENT '库存表';

-- 库存变动记录表
CREATE TABLE inventory_records (
    record_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    warehouse_id INT NOT NULL COMMENT '仓库ID',
    product_id INT NOT NULL COMMENT '商品ID',
    batch_no VARCHAR(50) NULL COMMENT '批次号',
    change_type CHAR(1) NOT NULL COMMENT '1 入库，2 出库，3 盘点，4 调拨，5 报损',
    change_quantity INT NOT NULL COMMENT '变动数量(正数为增加，负数为减少)',
    before_quantity INT NOT NULL COMMENT '变动前数量',
    after_quantity INT NOT NULL COMMENT '变动后数量',
    unit_price DECIMAL(10,2) NULL COMMENT '单价',
    business_no VARCHAR(50) NULL COMMENT '业务单号',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '库存变动记录表';

-- ========================================
-- 6. 入库管理表
-- ========================================

-- 入库单主表
CREATE TABLE inbound_orders (
    order_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    warehouse_id INT NOT NULL COMMENT '仓库ID',
    supplier_id INT NULL COMMENT '供应商ID',
    order_type CHAR(1) NOT NULL DEFAULT '1' COMMENT '1 采购入库，2 退货入库，3 调拨入库，4 其他入库',
    total_quantity INT NULL DEFAULT 0 COMMENT '总数量',
    total_amount DECIMAL(12,2) NULL DEFAULT 0 COMMENT '总金额',
    status CHAR(1) NULL DEFAULT '1' COMMENT '1 待入库，2 部分入库，3 已完成，4 已取消',
    plan_date DATE NULL COMMENT '计划入库日期',
    actual_date DATE NULL COMMENT '实际入库日期',
    operator_id INT NULL COMMENT '操作员ID',
    checker_id INT NULL COMMENT '验收员ID',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '入库单主表';

-- 入库单明细表
CREATE TABLE inbound_details (
    detail_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL COMMENT '入库单ID',
    product_id INT NOT NULL COMMENT '商品ID',
    location_id INT NULL COMMENT '货位ID',
    batch_no VARCHAR(50) NULL COMMENT '批次号',
    plan_quantity INT NOT NULL COMMENT '计划数量',
    actual_quantity INT NULL DEFAULT 0 COMMENT '实际数量',
    unit_price DECIMAL(10,2) NULL COMMENT '单价',
    amount DECIMAL(12,2) NULL COMMENT '金额',
    production_date DATE NULL COMMENT '生产日期',
    expire_date DATE NULL COMMENT '过期日期',
    quality_status CHAR(1) NULL DEFAULT '1' COMMENT '1 合格，2 不合格',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '入库单明细表';

-- ========================================
-- 7. 出库管理表
-- ========================================

-- 出库单主表
CREATE TABLE outbound_orders (
    order_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    warehouse_id INT NOT NULL COMMENT '仓库ID',
    customer_id INT NULL COMMENT '客户ID',
    order_type CHAR(1) NOT NULL DEFAULT '1' COMMENT '1 销售出库，2 调拨出库，3 报损出库，4 其他出库',
    total_quantity INT NULL DEFAULT 0 COMMENT '总数量',
    total_amount DECIMAL(12,2) NULL DEFAULT 0 COMMENT '总金额',
    status CHAR(1) NULL DEFAULT '1' COMMENT '1 待出库，2 部分出库，3 已完成，4 已取消',
    plan_date DATE NULL COMMENT '计划出库日期',
    actual_date DATE NULL COMMENT '实际出库日期',
    operator_id INT NULL COMMENT '操作员ID',
    picker_id INT NULL COMMENT '拣货员ID',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '出库单主表';

-- 出库单明细表
CREATE TABLE outbound_details (
    detail_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL COMMENT '出库单ID',
    product_id INT NOT NULL COMMENT '商品ID',
    location_id INT NULL COMMENT '货位ID',
    batch_no VARCHAR(50) NULL COMMENT '批次号',
    plan_quantity INT NOT NULL COMMENT '计划数量',
    actual_quantity INT NULL DEFAULT 0 COMMENT '实际数量',
    unit_price DECIMAL(10,2) NULL COMMENT '单价',
    amount DECIMAL(12,2) NULL COMMENT '金额',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '出库单明细表';

-- ========================================
-- 8. 盘点管理表
-- ========================================

-- 盘点单主表
CREATE TABLE stocktake_orders (
    order_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    warehouse_id INT NOT NULL COMMENT '仓库ID',
    stocktake_type CHAR(1) NOT NULL DEFAULT '1' COMMENT '1 全盘，2 抽盘，3 循环盘点',
    status CHAR(1) NULL DEFAULT '1' COMMENT '1 待盘点，2 盘点中，3 已完成，4 已取消',
    plan_date DATE NULL COMMENT '计划盘点日期',
    actual_date DATE NULL COMMENT '实际盘点日期',
    operator_id INT NULL COMMENT '盘点员ID',
    checker_id INT NULL COMMENT '复核员ID',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_by INT NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_by INT NULL,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '盘点单主表';

-- 盘点单明细表
CREATE TABLE stocktake_details (
    detail_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL COMMENT '盘点单ID',
    product_id INT NOT NULL COMMENT '商品ID',
    location_id INT NULL COMMENT '货位ID',
    batch_no VARCHAR(50) NULL COMMENT '批次号',
    book_quantity INT NOT NULL DEFAULT 0 COMMENT '账面数量',
    actual_quantity INT NULL DEFAULT 0 COMMENT '实盘数量',
    diff_quantity INT NULL DEFAULT 0 COMMENT '差异数量',
    unit_price DECIMAL(10,2) NULL COMMENT '单价',
    diff_amount DECIMAL(12,2) NULL DEFAULT 0 COMMENT '差异金额',
    remark VARCHAR(200) NULL COMMENT '备注',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '盘点单明细表';

-- ========================================
-- 9. 安全相关表
-- ========================================

-- 登录日志表
CREATE TABLE login_logs (
    log_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NULL COMMENT '用户名',
    login_ip VARCHAR(45) NULL COMMENT '登录IP地址',
    user_agent VARCHAR(500) NULL COMMENT '用户代理信息',
    login_status CHAR(1) NOT NULL COMMENT '1 成功，0 失败',
    fail_reason VARCHAR(200) NULL COMMENT '失败原因',
    login_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    session_id VARCHAR(128) NULL COMMENT '会话ID'
) COMMENT '登录日志表';

-- 密码修改记录表
CREATE TABLE password_history (
    history_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL COMMENT '用户ID',
    old_password_hash VARCHAR(255) NULL COMMENT '旧密码哈希值',
    new_password_hash VARCHAR(255) NULL COMMENT '新密码哈希值',
    change_reason VARCHAR(100) NULL COMMENT '修改原因',
    change_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    change_by INT NULL COMMENT '修改人ID'
) COMMENT '密码修改记录表';

-- ========================================
-- 10. 添加外键约束
-- ========================================

-- 用户角色关联表外键
ALTER TABLE user_roles ADD CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(user_id);
ALTER TABLE user_roles ADD CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(role_id);

-- 仓库表外键
ALTER TABLE warehouses ADD CONSTRAINT fk_warehouses_manager FOREIGN KEY (manager_id) REFERENCES users(user_id);

-- 货位表外键
ALTER TABLE locations ADD CONSTRAINT fk_locations_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id);

-- 商品表外键
ALTER TABLE products ADD CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES product_categories(category_id);

-- 库存表外键
ALTER TABLE inventory ADD CONSTRAINT fk_inventory_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id);
ALTER TABLE inventory ADD CONSTRAINT fk_inventory_location FOREIGN KEY (location_id) REFERENCES locations(location_id);
ALTER TABLE inventory ADD CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(product_id);

-- 入库单外键
ALTER TABLE inbound_orders ADD CONSTRAINT fk_inbound_orders_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id);
ALTER TABLE inbound_orders ADD CONSTRAINT fk_inbound_orders_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id);
ALTER TABLE inbound_details ADD CONSTRAINT fk_inbound_details_order FOREIGN KEY (order_id) REFERENCES inbound_orders(order_id);
ALTER TABLE inbound_details ADD CONSTRAINT fk_inbound_details_product FOREIGN KEY (product_id) REFERENCES products(product_id);
ALTER TABLE inbound_details ADD CONSTRAINT fk_inbound_details_location FOREIGN KEY (location_id) REFERENCES locations(location_id);

-- 出库单外键
ALTER TABLE outbound_orders ADD CONSTRAINT fk_outbound_orders_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id);
ALTER TABLE outbound_orders ADD CONSTRAINT fk_outbound_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id);
ALTER TABLE outbound_details ADD CONSTRAINT fk_outbound_details_order FOREIGN KEY (order_id) REFERENCES outbound_orders(order_id);
ALTER TABLE outbound_details ADD CONSTRAINT fk_outbound_details_product FOREIGN KEY (product_id) REFERENCES products(product_id);
ALTER TABLE outbound_details ADD CONSTRAINT fk_outbound_details_location FOREIGN KEY (location_id) REFERENCES locations(location_id);

-- 盘点单外键
ALTER TABLE stocktake_orders ADD CONSTRAINT fk_stocktake_orders_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id);
ALTER TABLE stocktake_details ADD CONSTRAINT fk_stocktake_details_order FOREIGN KEY (order_id) REFERENCES stocktake_orders(order_id);
ALTER TABLE stocktake_details ADD CONSTRAINT fk_stocktake_details_product FOREIGN KEY (product_id) REFERENCES products(product_id);
ALTER TABLE stocktake_details ADD CONSTRAINT fk_stocktake_details_location FOREIGN KEY (location_id) REFERENCES locations(location_id);

-- 安全相关表外键
ALTER TABLE login_logs ADD CONSTRAINT fk_login_logs_user FOREIGN KEY (user_id) REFERENCES users(user_id);
ALTER TABLE password_history ADD CONSTRAINT fk_password_history_user FOREIGN KEY (user_id) REFERENCES users(user_id);

-- ========================================
-- 11. 创建索引
-- ========================================

-- 用户表索引
CREATE INDEX idx_users_code ON users(user_code);
CREATE INDEX idx_users_name ON users(user_name);
CREATE INDEX idx_users_type ON users(user_type);

-- 商品表索引
CREATE INDEX idx_products_code ON products(product_code);
CREATE INDEX idx_products_name ON products(product_name);
CREATE INDEX idx_products_category ON products(category_id);

-- 库存表索引
CREATE INDEX idx_inventory_warehouse ON inventory(warehouse_id);
CREATE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_batch ON inventory(batch_no);
CREATE INDEX idx_inventory_expire ON inventory(expire_date);

-- 库存变动记录表索引
CREATE INDEX idx_inventory_records_warehouse ON inventory_records(warehouse_id);
CREATE INDEX idx_inventory_records_product ON inventory_records(product_id);
CREATE INDEX idx_inventory_records_type ON inventory_records(change_type);
CREATE INDEX idx_inventory_records_time ON inventory_records(create_time);

-- 入库单索引
CREATE INDEX idx_inbound_orders_no ON inbound_orders(order_no);
CREATE INDEX idx_inbound_orders_warehouse ON inbound_orders(warehouse_id);
CREATE INDEX idx_inbound_orders_supplier ON inbound_orders(supplier_id);
CREATE INDEX idx_inbound_orders_date ON inbound_orders(create_time);

-- 出库单索引
CREATE INDEX idx_outbound_orders_no ON outbound_orders(order_no);
CREATE INDEX idx_outbound_orders_warehouse ON outbound_orders(warehouse_id);
CREATE INDEX idx_outbound_orders_customer ON outbound_orders(customer_id);
CREATE INDEX idx_outbound_orders_date ON outbound_orders(create_time);

-- 安全相关表索引
CREATE INDEX idx_login_logs_user ON login_logs(user_id);
CREATE INDEX idx_login_logs_time ON login_logs(login_time);
CREATE INDEX idx_login_logs_ip ON login_logs(login_ip);
CREATE INDEX idx_login_logs_status ON login_logs(login_status);
CREATE INDEX idx_password_history_user ON password_history(user_id);
CREATE INDEX idx_password_history_time ON password_history(change_time);

-- ========================================
-- 12. 插入初始数据
-- ========================================

-- 插入默认超级管理员（使用SHA256哈希加密）
-- 密码: 123456, 盐值: admin_salt_2025
-- 实际应用中应该使用随机生成的盐值
INSERT INTO users (user_code, user_name, user_pwd, password_salt, hash_algorithm, real_name, user_type, user_state, password_expire_date) 
VALUES ('admin', 'admin', SHA2(CONCAT('123456', 'admin_salt_2025'), 256), 'admin_salt_2025', 'SHA256', '系统管理员', '1', '1', DATE_ADD(CURDATE(), INTERVAL 90 DAY));

-- 插入默认角色
INSERT INTO roles (role_code, role_name, role_desc) VALUES 
('SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限'),
('ADMIN', '管理员', '系统管理员，拥有大部分权限'),
('WAREHOUSE_MANAGER', '仓库管理员', '仓库管理员，负责仓库日常管理'),
('OPERATOR', '操作员', '普通操作员，负责入出库操作');

-- 插入用户角色关联
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);

-- 插入默认商品分类
INSERT INTO product_categories (category_code, category_name, parent_id, level_num) VALUES 
('ELEC', '电子产品', 0, 1),
('FOOD', '食品', 0, 1),
('CLOTH', '服装', 0, 1),
('BOOK', '图书', 0, 1);

-- 插入默认仓库
INSERT INTO warehouses (warehouse_code, warehouse_name, warehouse_type, address, manager_id) 
VALUES ('WH001', '主仓库', '1', '北京市朝阳区xxx路xxx号', 1);

-- 插入默认货位
INSERT INTO locations (warehouse_id, location_code, zone_code, shelf_code, level_code) VALUES 
(1, 'A01-01-01', 'A01', '01', '01'),
(1, 'A01-01-02', 'A01', '01', '02'),
(1, 'A01-02-01', 'A01', '02', '01'),
(1, 'A01-02-02', 'A01', '02', '02');

-- ========================================
-- 13. 创建安全相关的存储过程和函数
-- ========================================

DELIMITER //

-- 验证用户密码的存储过程
CREATE PROCEDURE ValidateUserPassword(
    IN p_user_name VARCHAR(50),
    IN p_password VARCHAR(100),
    OUT p_result INT,
    OUT p_user_id INT,
    OUT p_message VARCHAR(200)
)
BEGIN
    DECLARE v_stored_hash VARCHAR(255);
    DECLARE v_salt VARCHAR(32);
    DECLARE v_user_id INT;
    DECLARE v_user_state CHAR(1);
    DECLARE v_is_delete CHAR(1);
    DECLARE v_fail_count INT;
    DECLARE v_locked_until DATETIME;
    DECLARE v_computed_hash VARCHAR(255);
    
    -- 初始化返回值
    SET p_result = 0;
    SET p_user_id = 0;
    SET p_message = '';
    
    -- 查询用户信息
    SELECT user_id, user_pwd, password_salt, user_state, is_delete, login_fail_count, account_locked_until
    INTO v_user_id, v_stored_hash, v_salt, v_user_state, v_is_delete, v_fail_count, v_locked_until
    FROM users 
    WHERE user_name = p_user_name;
    
    -- 检查用户是否存在
    IF v_user_id IS NULL THEN
        SET p_result = -1;
        SET p_message = '用户不存在';
        -- 记录登录失败日志
        INSERT INTO login_logs (user_name, login_status, fail_reason) 
        VALUES (p_user_name, '0', '用户不存在');
        LEAVE proc;
    END IF;
    
    -- 检查用户状态
    IF v_is_delete = '1' THEN
        SET p_result = -2;
        SET p_message = '用户已被删除';
        INSERT INTO login_logs (user_id, user_name, login_status, fail_reason) 
        VALUES (v_user_id, p_user_name, '0', '用户已被删除');
        LEAVE proc;
    END IF;
    
    IF v_user_state = '0' THEN
        SET p_result = -3;
        SET p_message = '用户未审核';
        INSERT INTO login_logs (user_id, user_name, login_status, fail_reason) 
        VALUES (v_user_id, p_user_name, '0', '用户未审核');
        LEAVE proc;
    END IF;
    
    -- 检查账户是否被锁定
    IF v_locked_until IS NOT NULL AND v_locked_until > NOW() THEN
        SET p_result = -4;
        SET p_message = '账户已被锁定';
        INSERT INTO login_logs (user_id, user_name, login_status, fail_reason) 
        VALUES (v_user_id, p_user_name, '0', '账户已被锁定');
        LEAVE proc;
    END IF;
    
    -- 计算密码哈希值
    SET v_computed_hash = SHA2(CONCAT(p_password, v_salt), 256);
    
    -- 验证密码
    IF v_computed_hash = v_stored_hash THEN
        -- 密码正确
        SET p_result = 1;
        SET p_user_id = v_user_id;
        SET p_message = '登录成功';
        
        -- 更新最后登录时间，重置失败次数
        UPDATE users SET 
            last_login_time = NOW(),
            login_fail_count = 0,
            account_locked_until = NULL
        WHERE user_id = v_user_id;
        
        -- 记录成功登录日志
        INSERT INTO login_logs (user_id, user_name, login_status) 
        VALUES (v_user_id, p_user_name, '1');
    ELSE
        -- 密码错误
        SET p_result = 0;
        SET p_message = '密码错误';
        
        -- 增加失败次数
        SET v_fail_count = v_fail_count + 1;
        
        -- 如果失败次数达到5次，锁定账户30分钟
        IF v_fail_count >= 5 THEN
            UPDATE users SET 
                login_fail_count = v_fail_count,
                account_locked_until = DATE_ADD(NOW(), INTERVAL 30 MINUTE)
            WHERE user_id = v_user_id;
            SET p_message = '密码错误次数过多，账户已被锁定30分钟';
        ELSE
            UPDATE users SET login_fail_count = v_fail_count WHERE user_id = v_user_id;
        END IF;
        
        -- 记录失败登录日志
        INSERT INTO login_logs (user_id, user_name, login_status, fail_reason) 
        VALUES (v_user_id, p_user_name, '0', '密码错误');
    END IF;
    
    proc: BEGIN END;
END //

-- 修改用户密码的存储过程
CREATE PROCEDURE ChangeUserPassword(
    IN p_user_id INT,
    IN p_old_password VARCHAR(100),
    IN p_new_password VARCHAR(100),
    IN p_change_by INT,
    OUT p_result INT,
    OUT p_message VARCHAR(200)
)
BEGIN
    DECLARE v_stored_hash VARCHAR(255);
    DECLARE v_salt VARCHAR(32);
    DECLARE v_computed_hash VARCHAR(255);
    DECLARE v_new_salt VARCHAR(32);
    DECLARE v_new_hash VARCHAR(255);
    
    -- 初始化返回值
    SET p_result = 0;
    SET p_message = '';
    
    -- 查询当前密码信息
    SELECT user_pwd, password_salt INTO v_stored_hash, v_salt
    FROM users WHERE user_id = p_user_id;
    
    -- 验证旧密码
    SET v_computed_hash = SHA2(CONCAT(p_old_password, v_salt), 256);
    
    IF v_computed_hash != v_stored_hash THEN
        SET p_result = -1;
        SET p_message = '原密码错误';
        LEAVE change_proc;
    END IF;
    
    -- 生成新的盐值（简化版，实际应用中应使用更复杂的随机生成）
    SET v_new_salt = CONCAT('salt_', p_user_id, '_', UNIX_TIMESTAMP());
    
    -- 计算新密码哈希值
    SET v_new_hash = SHA2(CONCAT(p_new_password, v_new_salt), 256);
    
    -- 记录密码修改历史
    INSERT INTO password_history (user_id, old_password_hash, new_password_hash, change_reason, change_by)
    VALUES (p_user_id, v_stored_hash, v_new_hash, '用户主动修改', p_change_by);
    
    -- 更新用户密码
    UPDATE users SET 
        user_pwd = v_new_hash,
        password_salt = v_new_salt,
        password_expire_date = DATE_ADD(CURDATE(), INTERVAL 90 DAY),
        update_by = p_change_by,
        update_time = NOW()
    WHERE user_id = p_user_id;
    
    SET p_result = 1;
    SET p_message = '密码修改成功';
    
    change_proc: BEGIN END;
END //

DELIMITER ;

-- ========================================
-- 数据库创建完成
-- ========================================

SELECT 'Database warehouse_management with enhanced security created successfully!' AS message;
SELECT 'Default admin user: admin, password: 123456 (hashed with salt)' AS login_info;
