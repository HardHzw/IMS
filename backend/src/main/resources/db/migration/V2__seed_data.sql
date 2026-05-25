-- ============================================================
-- V2: Seed Data - Roles, Permissions, and Default Admin User
-- ============================================================

INSERT INTO roles (name, description) VALUES
('ADMIN', '系统管理员'),
('MANAGER', '仓库经理'),
('SUPERVISOR', '主管'),
('OPERATOR', '操作员'),
('VIEWER', '查看者');

INSERT INTO permissions (name, description) VALUES
('PRODUCT_VIEW', '查看商品'),
('PRODUCT_MANAGE', '管理商品'),
('WAREHOUSE_VIEW', '查看仓库'),
('WAREHOUSE_MANAGE', '管理仓库'),
('STOCK_VIEW', '查看库存'),
('STOCK_IN', '入库操作'),
('STOCK_OUT', '出库操作'),
('TRANSFER', '调拨操作'),
('PURCHASE_VIEW', '查看采购'),
('PURCHASE_MANAGE', '管理采购'),
('SUPPLIER_VIEW', '查看供应商'),
('SUPPLIER_MANAGE', '管理供应商'),
('CHECK_VIEW', '查看盘点'),
('CHECK_MANAGE', '盘点操作'),
('APPROVAL_VIEW', '查看审批'),
('APPROVAL_MANAGE', '审批操作'),
('REPORT_VIEW', '查看报表'),
('ALERT_VIEW', '查看预警'),
('LOG_VIEW', '查看日志'),
('USER_MANAGE', '用户管理'),
('SYSTEM_CONFIG', '系统配置');

-- Default admin user with password "Admin@123456"
-- IMPORTANT: If the hash below does not work, generate a new one via:
--   new BCryptPasswordEncoder(12).encode("Admin@123456")
-- The hash was generated using BCrypt strength 12.
INSERT INTO users (username, password_hash, real_name, email, enabled)
VALUES ('admin', '\$2a\$12\$sbDgtcDs14fiWNJA9IKQo.A3.SYhPPeHiUyEDeMpMtrSB1GYjdHne', '系统管理员', 'admin@inventory.com', 1);

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';

-- Grant all permissions to ADMIN role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'ADMIN';

-- Grant basic permissions to OPERATOR role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'OPERATOR' AND p.name IN (
    'PRODUCT_VIEW', 'WAREHOUSE_VIEW', 'STOCK_VIEW',
    'STOCK_IN', 'STOCK_OUT', 'SUPPLIER_VIEW',
    'CHECK_VIEW', 'CHECK_MANAGE'
);
