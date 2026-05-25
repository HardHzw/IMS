-- ============================================================
-- V1: Initialize Inventory Management System Schema
-- All 27 tables for the inventory management system
-- ============================================================

-- 1. Users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    real_name VARCHAR(500) NULL,
    phone VARCHAR(500) NULL,
    email VARCHAR(100) NULL,
    phone_hash VARCHAR(64) NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    locked_until DATETIME NULL,
    failed_attempts INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Roles
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200) NULL
) ENGINE=InnoDB;

-- 3. Permissions
CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(200) NULL
) ENGINE=InnoDB;

-- 4. User Roles (many-to-many)
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB;

-- 5. Role Permissions (many-to-many)
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id)
) ENGINE=InnoDB;

-- 6. Categories (self-referencing for hierarchy)
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id BIGINT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories(id)
) ENGINE=InnoDB;

-- 7. Brands
CREATE TABLE brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 8. Products
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    category_id BIGINT NULL,
    brand_id BIGINT NULL,
    unit VARCHAR(20) NOT NULL DEFAULT 'pcs',
    specs JSON NULL,
    description TEXT NULL,
    min_stock INT NOT NULL DEFAULT 0,
    max_stock INT NOT NULL DEFAULT 99999,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_product_brand FOREIGN KEY (brand_id) REFERENCES brands(id)
) ENGINE=InnoDB;

-- 9. Product Barcodes
CREATE TABLE product_barcodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    barcode VARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_barcode_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 10. Warehouses
CREATE TABLE warehouses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    address VARCHAR(500) NULL,
    manager_name VARCHAR(50) NULL,
    phone VARCHAR(500) NULL,
    phone_hash VARCHAR(64) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 11. Warehouse Zones
CREATE TABLE warehouse_zones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_zone_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    UNIQUE KEY uk_warehouse_zone (warehouse_id, code)
) ENGINE=InnoDB;

-- 12. Stock
CREATE TABLE stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NULL,
    product_id BIGINT NULL,
    quantity INT NOT NULL DEFAULT 0,
    location_code VARCHAR(100) NULL,
    batch_no VARCHAR(50) NULL,
    production_date DATE NULL,
    expiry_date DATE NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_stock_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES products(id),
    UNIQUE KEY uk_warehouse_product (warehouse_id, product_id)
) ENGINE=InnoDB;

-- 13. Suppliers
CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(50) NULL,
    phone VARCHAR(500) NULL,
    phone_hash VARCHAR(64) NULL,
    address VARCHAR(500) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 14. Purchase Orders
CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(50) NOT NULL UNIQUE,
    supplier_id BIGINT NULL,
    warehouse_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    expected_date DATE NULL,
    notes TEXT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_po_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_po_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 15. Purchase Order Items
CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NULL,
    product_id BIGINT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    received_quantity INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_poi_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    CONSTRAINT fk_poi_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 16. Stock In Records
CREATE TABLE stock_in_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_code VARCHAR(50) NOT NULL UNIQUE,
    purchase_order_id BIGINT NULL,
    warehouse_id BIGINT NULL,
    supplier_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    notes TEXT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sir_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    CONSTRAINT fk_sir_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_sir_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_sir_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 17. Stock In Items
CREATE TABLE stock_in_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_in_id BIGINT NULL,
    product_id BIGINT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    batch_no VARCHAR(50) NULL,
    production_date DATE NULL,
    expiry_date DATE NULL,
    CONSTRAINT fk_sii_record FOREIGN KEY (stock_in_id) REFERENCES stock_in_records(id),
    CONSTRAINT fk_sii_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 18. Stock Out Records
CREATE TABLE stock_out_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_id BIGINT NULL,
    out_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    notes TEXT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sor_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_sor_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 19. Stock Out Items
CREATE TABLE stock_out_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_out_id BIGINT NULL,
    product_id BIGINT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    batch_no VARCHAR(50) NULL,
    CONSTRAINT fk_soi_record FOREIGN KEY (stock_out_id) REFERENCES stock_out_records(id),
    CONSTRAINT fk_soi_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 20. Stock Transfers
CREATE TABLE stock_transfers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_code VARCHAR(50) NOT NULL UNIQUE,
    source_warehouse_id BIGINT NULL,
    target_warehouse_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    notes TEXT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_st_source_warehouse FOREIGN KEY (source_warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_st_target_warehouse FOREIGN KEY (target_warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_st_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 21. Stock Transfer Items
CREATE TABLE stock_transfer_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_id BIGINT NULL,
    product_id BIGINT NULL,
    quantity INT NOT NULL,
    batch_no VARCHAR(50) NULL,
    CONSTRAINT fk_sti_transfer FOREIGN KEY (transfer_id) REFERENCES stock_transfers(id),
    CONSTRAINT fk_sti_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 22. Inventory Checks
CREATE TABLE inventory_checks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    notes TEXT NULL,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME NULL,
    CONSTRAINT fk_ic_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_ic_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 23. Inventory Check Items
CREATE TABLE inventory_check_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_id BIGINT NULL,
    product_id BIGINT NULL,
    expected_quantity INT NOT NULL DEFAULT 0,
    actual_quantity INT NULL,
    variance INT NULL,
    notes VARCHAR(500) NULL,
    CONSTRAINT fk_ici_check FOREIGN KEY (check_id) REFERENCES inventory_checks(id),
    CONSTRAINT fk_ici_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 24. Approvals
CREATE TABLE approvals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(50) NOT NULL,
    target_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_approval_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 25. Approval Nodes
CREATE TABLE approval_nodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    approval_id BIGINT NULL,
    approver_id BIGINT NULL,
    level INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    comment VARCHAR(500) NULL,
    action_at DATETIME NULL,
    CONSTRAINT fk_an_approval FOREIGN KEY (approval_id) REFERENCES approvals(id),
    CONSTRAINT fk_an_approver FOREIGN KEY (approver_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- 26. Stock Alerts
CREATE TABLE stock_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NULL,
    product_id BIGINT NULL,
    alert_type VARCHAR(20) NOT NULL,
    threshold_value INT NOT NULL,
    current_quantity INT NOT NULL,
    acknowledged BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sa_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT fk_sa_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- 27. Operation Logs
CREATE TABLE operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    username VARCHAR(50) NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(50) NULL,
    target_id BIGINT NULL,
    details JSON NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_ol_created_at (created_at),
    INDEX idx_ol_username (username),
    INDEX idx_ol_action (action)
) ENGINE=InnoDB;
