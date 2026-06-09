-- ============================================================
-- V3: Remove legacy RBAC tables and simplify schema
-- ============================================================

-- 1. Drop join tables first (FK dependencies)
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS user_roles;

-- 2. Drop standalone reference tables
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;

-- 3. Drop feature tables that are no longer used
DROP TABLE IF EXISTS inventory_check_items;
DROP TABLE IF EXISTS inventory_checks;

DROP TABLE IF EXISTS product_barcodes;
DROP TABLE IF EXISTS warehouse_zones;

-- 4. Flatten categories — remove self-referencing hierarchy
ALTER TABLE categories DROP FOREIGN KEY fk_category_parent;
ALTER TABLE categories DROP COLUMN parent_id;

-- 5. Seed minimal reference data (categories and brands are required by FK constraints)
INSERT INTO categories (name, sort_order) VALUES
('食品饮料', 1), ('日用百货', 2), ('电子数码', 3), ('办公用品', 4), ('五金建材', 5), ('医疗器材', 6);

INSERT INTO brands (name, description) VALUES
('康师傅', '知名食品饮料品牌'), ('农夫山泉', '矿泉水龙头企业'), ('小米', '智能设备品牌'), ('华为', '通讯科技品牌'),
('得力', '办公用品领导品牌'), ('晨光', '文具品牌'), ('公牛', '电器配件品牌'), ('3M', '多元化科技品牌');
