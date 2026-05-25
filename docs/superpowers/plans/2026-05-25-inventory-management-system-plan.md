# Inventory Management System — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a full-stack multi-warehouse inventory management system with RBAC, JWT auth, barcode scanning, approval workflows, and audit logging.

**Architecture:** Single Spring Boot 3.x backend (port 8080) + single Vue 3/Vite SPA frontend (port 5173) + MySQL 8.0 (port 3306, database: inventory_db). Communication via REST API over httpOnly JWT cookies.

**Tech Stack:** Java 17, Spring Boot 3.x, Spring Security, Spring Data JPA, Flyway, MySQL 8.0, Maven, Vue 3 (Composition API), TypeScript, Vite 5, Element Plus 2.x, Vue Router 4, Pinia, Axios

---

## Phase 1: Backend Project Scaffolding

### Task 1: Create Spring Boot Maven project

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/java/com/inventory/InventoryApplication.java`
- Create: `backend/src/main/resources/application.yml`
- Create: `backend/.env.template`

- [ ] **Step 1: Write pom.xml with all dependencies**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <groupId>com.inventory</groupId>
    <artifactId>inventory-backend</artifactId>
    <version>1.0.0</version>
    <name>Inventory Management Backend</name>

    <properties>
        <java.version>17</java.version>
        <jjwt.version>0.12.5</jjwt.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- MySQL -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Flyway -->
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-mysql</artifactId>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <!-- .env support -->
        <dependency>
            <groupId>me.paulschwarz</groupId>
            <artifactId>spring-dotenv</artifactId>
            <version>4.0.0</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Write main application class**

```java
package com.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class InventoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }
}
```

- [ ] **Step 3: Write application.yml**

```yaml
spring:
  application:
    name: inventory-management
  datasource:
    url: jdbc:mysql://localhost:3306/inventory_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:123456}
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    open-in-view: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
        format_sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

server:
  port: 8080
  forward-headers-strategy: native

app:
  jwt:
    secret: ${JWT_SECRET}
    access-expiration-ms: 900000
    refresh-expiration-ms: 604800000
  encryption:
    aes-key: ${AES_KEY}
```

- [ ] **Step 4: Write .env.template**

```bash
DB_USERNAME=root
DB_PASSWORD=123456
JWT_SECRET=change-me-to-a-random-base64-string
AES_KEY=change-me-to-a-random-base64-string
```

- [ ] **Step 5: Create .gitignore with .env exclusion**

```bash
# .gitignore
.env
.idea/
*.iml
target/
node_modules/
dist/
*.log
```

- [ ] **Step 6: Verify project compiles**

Run: `cd backend && mvn compile -q`
Expected: BUILD SUCCESS

---

### Task 2: Create database and run initial schema migration

**Files:**
- Create: `backend/src/main/resources/db/migration/V1__init_schema.sql`

- [ ] **Step 1: Create database in MySQL**

Run: `mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS inventory_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"`

- [ ] **Step 2: Write V1__init_schema.sql migration**

```sql
-- Auth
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

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200) NULL
) ENGINE=InnoDB;

CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(200) NULL
) ENGINE=InnoDB;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB;

CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
) ENGINE=InnoDB;

-- Products
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id BIGINT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE brands (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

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
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (brand_id) REFERENCES brands(id)
) ENGINE=InnoDB;

CREATE TABLE product_barcodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    barcode VARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Warehouses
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

CREATE TABLE warehouse_zones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    UNIQUE (warehouse_id, code)
) ENGINE=InnoDB;

CREATE TABLE stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    location_code VARCHAR(100) NULL,
    batch_no VARCHAR(50) NULL,
    production_date DATE NULL,
    expiry_date DATE NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    UNIQUE (warehouse_id, product_id)
) ENGINE=InnoDB;

-- Suppliers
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

-- Purchase Orders
CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(50) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    expected_date DATE NULL,
    notes TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    received_quantity INT NOT NULL DEFAULT 0,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Stock In
CREATE TABLE stock_in_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_code VARCHAR(50) NOT NULL UNIQUE,
    purchase_order_id BIGINT NULL,
    warehouse_id BIGINT NOT NULL,
    supplier_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    notes TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE stock_in_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_in_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    batch_no VARCHAR(50) NULL,
    production_date DATE NULL,
    expiry_date DATE NULL,
    FOREIGN KEY (stock_in_id) REFERENCES stock_in_records(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Stock Out
CREATE TABLE stock_out_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_id BIGINT NOT NULL,
    out_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    notes TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE stock_out_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_out_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    batch_no VARCHAR(50) NULL,
    FOREIGN KEY (stock_out_id) REFERENCES stock_out_records(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Stock Transfers
CREATE TABLE stock_transfers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_code VARCHAR(50) NOT NULL UNIQUE,
    source_warehouse_id BIGINT NOT NULL,
    target_warehouse_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    notes TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (source_warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (target_warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE stock_transfer_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    batch_no VARCHAR(50) NULL,
    FOREIGN KEY (transfer_id) REFERENCES stock_transfers(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Inventory Checks
CREATE TABLE inventory_checks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    notes TEXT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME NULL,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE inventory_check_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    expected_quantity INT NOT NULL DEFAULT 0,
    actual_quantity INT NULL,
    variance INT NULL,
    notes VARCHAR(500) NULL,
    FOREIGN KEY (check_id) REFERENCES inventory_checks(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Approvals
CREATE TABLE approvals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(50) NOT NULL,
    target_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE approval_nodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    approval_id BIGINT NOT NULL,
    approver_id BIGINT NOT NULL,
    level INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    comment VARCHAR(500) NULL,
    action_at DATETIME NULL,
    FOREIGN KEY (approval_id) REFERENCES approvals(id),
    FOREIGN KEY (approver_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- Stock Alerts
CREATE TABLE stock_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    warehouse_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    alert_type VARCHAR(20) NOT NULL,
    threshold_value INT NOT NULL,
    current_quantity INT NOT NULL,
    acknowledged BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Audit Log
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
    INDEX idx_logs_created_at (created_at),
    INDEX idx_logs_username (username),
    INDEX idx_logs_action (action)
) ENGINE=InnoDB;
```

- [ ] **Step 3: Verify migration runs**

Run: `cd backend && mvn spring-boot:run -q`
Expected: Application starts, Flyway runs V1, all 27 tables created in inventory_db

---

## Phase 2: Backend Security Foundation

### Task 3: Create security configuration properties

**Files:**
- Create: `backend/src/main/java/com/inventory/config/AppSecurityProperties.java`

- [ ] **Step 1: Write AppSecurityProperties**

```java
package com.inventory.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppSecurityProperties {

    private final Jwt jwt = new Jwt();
    private final Encryption encryption = new Encryption();

    @Data
    public static class Jwt {
        private String secret;
        private long accessExpirationMs;
        private long refreshExpirationMs;
    }

    @Data
    public static class Encryption {
        private String aesKey;
    }

    public Jwt getJwt() { return jwt; }
    public Encryption getEncryption() { return encryption; }
}
```

- [ ] **Step 4: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add security configuration properties"
```

---

### Task 4: Create JWT token provider

**Files:**
- Create: `backend/src/main/java/com/inventory/security/JwtTokenProvider.java`

- [ ] **Step 1: Write JwtTokenProvider**

```java
package com.inventory.security;

import com.inventory.config.AppSecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;

@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(AppSecurityProperties props) {
        byte[] keyBytes = props.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 256 bits (32 bytes)");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.accessExpirationMs = props.getJwt().getAccessExpirationMs();
        this.refreshExpirationMs = props.getJwt().getRefreshExpirationMs();
    }

    public String createAccessToken(Long userId, String username, Collection<String> roles) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessExpirationMs))
                .signWith(key)
                .compact();
    }

    public String createRefreshToken(Long userId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + refreshExpirationMs))
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    public Long getUserId(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
        return Long.valueOf(claims.getSubject());
    }

    public String getUsername(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
        return claims.get("username", String.class);
    }

    public int getAccessTokenMaxAgeSeconds() {
        return (int) (accessExpirationMs / 1000);
    }

    public int getRefreshTokenMaxAgeSeconds() {
        return (int) (refreshExpirationMs / 1000);
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add JWT token provider"
```

---

### Task 5: Create JWT authentication filter

**Files:**
- Create: `backend/src/main/java/com/inventory/security/JwtAuthenticationFilter.java`

- [ ] **Step 1: Write JwtAuthenticationFilter**

```java
package com.inventory.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String token = extractToken(request);

        if (token != null && tokenProvider.validateToken(token)) {
            Long userId = tokenProvider.getUserId(token);
            String username = tokenProvider.getUsername(token);

            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) Arrays.asList("ROLE_USER");

            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userId, null, authorities);
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            return Arrays.stream(cookies)
                    .filter(c -> "access_token".equals(c.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add JWT authentication filter"
```

---

### Task 6: Create PasswordEncoder configuration

**Files:**
- Create: `backend/src/main/java/com/inventory/config/PasswordEncoderConfig.java`

- [ ] **Step 1: Write PasswordEncoderConfig**

```java
package com.inventory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add BCrypt password encoder config"
```

---

### Task 7: Create AES encryption utility

**Files:**
- Create: `backend/src/main/java/com/inventory/security/AesEncryptionUtil.java`

- [ ] **Step 1: Write AesEncryptionUtil**

```java
package com.inventory.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class AesEncryptionUtil {

    private final String base64Key;
    private SecretKey key;

    public AesEncryptionUtil(@Value("${app.encryption.aes-key}") String base64Key) {
        this.base64Key = base64Key;
    }

    @PostConstruct
    public void init() {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        if (keyBytes.length != 16 && keyBytes.length != 32) {
            throw new IllegalArgumentException("AES key must be 16 or 32 bytes");
        }
        this.key = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String plainText) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[12];
            SecureRandom.getInstanceStrong().nextBytes(iv);
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherText.length);
            buffer.put(iv);
            buffer.put(cipherText);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public String decrypt(String encryptedBase64) {
        try {
            byte[] data = Base64.getDecoder().decode(encryptedBase64);
            ByteBuffer buffer = ByteBuffer.wrap(data);
            byte[] iv = new byte[12];
            buffer.get(iv);
            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add AES-GCM encryption utility"
```

---

### Task 8: Create AES JPA AttributeConverter

**Files:**
- Create: `backend/src/main/java/com/inventory/security/AesEncryptionConverter.java`
- Create: `backend/src/main/java/com/inventory/security/AesConverterInitializer.java`

- [ ] **Step 1: Write AesEncryptionConverter**

```java
package com.inventory.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AesEncryptionConverter implements AttributeConverter<String, String> {

    private static AesEncryptionUtil aesUtil;

    public static void setAesUtil(AesEncryptionUtil util) {
        aesUtil = util;
    }

    @Override
    public String convertToDatabaseColumn(String plainText) {
        if (plainText == null) return null;
        return aesUtil.encrypt(plainText);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return aesUtil.decrypt(dbData);
    }
}
```

- [ ] **Step 2: Write AesConverterInitializer**

```java
package com.inventory.security;

import org.springframework.stereotype.Component;

@Component
public class AesConverterInitializer {
    public AesConverterInitializer(AesEncryptionUtil aesUtil) {
        AesEncryptionConverter.setAesUtil(aesUtil);
    }
}
```

- [ ] **Step 3: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add AES JPA attribute converter"
```

---

### Task 9: Create User entity and repository

**Files:**
- Create: `backend/src/main/java/com/inventory/entity/User.java`
- Create: `backend/src/main/java/com/inventory/repository/UserRepository.java`

- [ ] **Step 1: Write User entity**

```java
package com.inventory.entity;

import com.inventory.security.AesEncryptionConverter;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Convert(converter = AesEncryptionConverter.class)
    @Column(name = "real_name", length = 500)
    private String realName;

    @Convert(converter = AesEncryptionConverter.class)
    @Column(length = 500)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(length = 64)
    private String phoneHash;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "failed_attempts")
    private Integer failedAttempts = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 2: Write UserRepository**

```java
package com.inventory.repository;

import com.inventory.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
```

- [ ] **Step 3: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add User entity and repository"
```

---

### Task 10: Create Spring Security config

**Files:**
- Create: `backend/src/main/java/com/inventory/config/SecurityConfig.java`
- Create: `backend/src/main/java/com/inventory/config/CorsConfig.java`

- [ ] **Step 1: Write SecurityConfig**

```java
package com.inventory.config;

import com.inventory.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
```

- [ ] **Step 2: Write CorsConfig**

```java
package com.inventory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("http://localhost:*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

- [ ] **Step 3: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add Spring Security configuration"
```

---

### Task 11: Create AuthController (login/refresh/logout)

**Files:**
- Create: `backend/src/main/java/com/inventory/controller/AuthController.java`
- Create: `backend/src/main/java/com/inventory/dto/ApiResponse.java`
- Create: `backend/src/main/java/com/inventory/dto/LoginRequest.java`
- Create: `backend/src/main/java/com/inventory/service/UserService.java`
- Create: `backend/src/main/java/com/inventory/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: Write ApiResponse DTO**

```java
package com.inventory.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private int code;
    private T data;
    private String message;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, data, null);
    }

    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(200, null, null);
    }

    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, null, message);
    }

    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(400, null, message);
    }
}
```

- [ ] **Step 2: Write LoginRequest DTO**

```java
package com.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
```

- [ ] **Step 3: Write UserService**

```java
package com.inventory.service;

import com.inventory.entity.User;
import com.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public boolean verifyPassword(String rawPassword, String storedHash) {
        return passwordEncoder.matches(rawPassword, storedHash);
    }

    public void recordLoginFailure(User user) {
        user.setFailedAttempts(user.getFailedAttempts() + 1);
        if (user.getFailedAttempts() >= 5) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(30));
        }
        userRepository.save(user);
    }

    public void recordLoginSuccess(User user) {
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
    }

    public boolean isLocked(User user) {
        if (user.getLockedUntil() == null) return false;
        if (LocalDateTime.now().isAfter(user.getLockedUntil())) {
            user.setLockedUntil(null);
            user.setFailedAttempts(0);
            userRepository.save(user);
            return false;
        }
        return true;
    }
}
```

- [ ] **Step 4: Write AuthController**

```java
package com.inventory.controller;

import com.inventory.config.AppSecurityProperties;
import com.inventory.dto.ApiResponse;
import com.inventory.dto.LoginRequest;
import com.inventory.entity.User;
import com.inventory.security.JwtTokenProvider;
import com.inventory.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtTokenProvider tokenProvider;
    private final UserService userService;
    private final AppSecurityProperties properties;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Void>> login(@Valid @RequestBody LoginRequest request,
                                                    HttpServletResponse response) {
        User user = userService.findByUsername(request.getUsername());

        if (userService.isLocked(user)) {
            return ResponseEntity.status(423)
                    .body(ApiResponse.fail(423, "账号已被锁定，请30分钟后重试"));
        }

        if (!userService.verifyPassword(request.getPassword(), user.getPasswordHash())) {
            userService.recordLoginFailure(user);
            return ResponseEntity.status(401)
                    .body(ApiResponse.fail(401, "用户名或密码错误"));
        }

        userService.recordLoginSuccess(user);

        String accessToken = tokenProvider.createAccessToken(
                user.getId(), user.getUsername(), Collections.singletonList("ROLE_USER"));
        String refreshToken = tokenProvider.createRefreshToken(user.getId());

        setCookie(response, "access_token", accessToken,
                tokenProvider.getAccessTokenMaxAgeSeconds(), true, "/");
        setCookie(response, "refresh_token", refreshToken,
                tokenProvider.getRefreshTokenMaxAgeSeconds(), true, "/api/v1/auth/refresh");

        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Void>> refresh(
            @CookieValue(value = "refresh_token", required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null || !tokenProvider.validateToken(refreshToken)) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.fail(401, "Refresh token无效"));
        }

        Long userId = tokenProvider.getUserId(refreshToken);
        String newAccess = tokenProvider.createAccessToken(
                userId, "user", Collections.singletonList("ROLE_USER"));

        setCookie(response, "access_token", newAccess,
                tokenProvider.getAccessTokenMaxAgeSeconds(), true, "/");

        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse response) {
        setCookie(response, "access_token", "", 0, true, "/");
        setCookie(response, "refresh_token", "", 0, true, "/api/v1/auth/refresh");
        return ResponseEntity.ok(ApiResponse.ok());
    }

    private void setCookie(HttpServletResponse response, String name, String value,
                           int maxAgeSeconds, boolean httpOnly, String path) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(httpOnly)
                .secure(false)       // false for local dev
                .sameSite("Lax")
                .path(path)
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
```

- [ ] **Step 5: Write GlobalExceptionHandler**

```java
package com.inventory.exception;

import com.inventory.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntime(RuntimeException e) {
        log.error("Runtime exception: {}", e.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b).orElse("参数校验失败");
        return ResponseEntity.badRequest().body(ApiResponse.fail(msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleAll(Exception e) {
        log.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail(500, "服务器内部错误"));
    }
}
```

- [ ] **Step 6: Verify login API works**

Run: `cd backend && mvn spring-boot:run`

Test with curl:
```bash
curl -v -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```
Expected: 401 or 200 based on DB state (need seed data first)

- [ ] **Step 7: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add auth controller with JWT cookie-based login"
```

---

### Task 12: Create seed data migration (admin user + roles)

**Files:**
- Create: `backend/src/main/resources/db/migration/V2__seed_data.sql`

- [ ] **Step 1: Write seed data migration**

```sql
-- Roles
INSERT INTO roles (name, description) VALUES
('ADMIN', '系统管理员'),
('MANAGER', '仓库经理'),
('SUPERVISOR', '主管'),
('OPERATOR', '操作员'),
('VIEWER', '查看者');

-- Permissions
INSERT INTO permissions (name, description) VALUES
('PRODUCT_VIEW', '查看商品'), ('PRODUCT_MANAGE', '管理商品'),
('WAREHOUSE_VIEW', '查看仓库'), ('WAREHOUSE_MANAGE', '管理仓库'),
('STOCK_VIEW', '查看库存'), ('STOCK_IN', '入库操作'), ('STOCK_OUT', '出库操作'),
('TRANSFER', '调拨操作'), ('PURCHASE_VIEW', '查看采购'), ('PURCHASE_MANAGE', '管理采购'),
('SUPPLIER_VIEW', '查看供应商'), ('SUPPLIER_MANAGE', '管理供应商'),
('CHECK_VIEW', '查看盘点'), ('CHECK_MANAGE', '盘点操作'),
('APPROVAL_VIEW', '查看审批'), ('APPROVAL_MANAGE', '审批操作'),
('REPORT_VIEW', '查看报表'), ('ALERT_VIEW', '查看预警'),
('LOG_VIEW', '查看日志'), ('USER_MANAGE', '用户管理'), ('SYSTEM_CONFIG', '系统配置');

-- Admin user: username=admin, password=Admin@123456
-- BCrypt hash for "Admin@123456" with strength=12
INSERT INTO users (username, password_hash, real_name, email, enabled)
VALUES ('admin', '$2a$12$LJ3m4ys3LkWCvmNQrV4ZaeO0gV5xOOz2fS2cKN7./XHujj46VwB72', '系统管理员', 'admin@inventory.com', 1);

-- Assign ADMIN role
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';

-- Give ADMIN all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'ADMIN';

-- Give OPERATOR basic permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'OPERATOR' AND p.name IN ('PRODUCT_VIEW', 'WAREHOUSE_VIEW', 'STOCK_VIEW', 'STOCK_IN', 'STOCK_OUT', 'SUPPLIER_VIEW', 'CHECK_VIEW', 'CHECK_MANAGE');
```

- [ ] **Step 2: Generate the actual BCrypt hash**

Run the following Java code or use an online tool:
```java
// The correct hash for "Admin@123456" - to be verified at runtime
System.out.println(new BCryptPasswordEncoder(12).encode("Admin@123456"));
```

Then update the INSERT statement in V2 with the generated hash.

- [ ] **Step 3: Run migration and verify login**

```bash
curl -v -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123456"}'
```
Expected: 200 OK, Set-Cookie headers with access_token and refresh_token

- [ ] **Step 4: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add seed data for roles, permissions, and admin user"
```

---

## Phase 3: Backend Core Entities + Repositories

### Task 13: Create all remaining JPA entities

**Files:**
- Create: `backend/src/main/java/com/inventory/entity/Role.java`
- Create: `backend/src/main/java/com/inventory/entity/Permission.java`
- Create: `backend/src/main/java/com/inventory/entity/Category.java`
- Create: `backend/src/main/java/com/inventory/entity/Brand.java`
- Create: `backend/src/main/java/com/inventory/entity/Product.java`
- Create: `backend/src/main/java/com/inventory/entity/ProductBarcode.java`
- Create: `backend/src/main/java/com/inventory/entity/Warehouse.java`
- Create: `backend/src/main/java/com/inventory/entity/WarehouseZone.java`
- Create: `backend/src/main/java/com/inventory/entity/Stock.java`
- Create: `backend/src/main/java/com/inventory/entity/Supplier.java`
- Create: `backend/src/main/java/com/inventory/entity/PurchaseOrder.java`
- Create: `backend/src/main/java/com/inventory/entity/PurchaseOrderItem.java`
- Create: `backend/src/main/java/com/inventory/entity/StockInRecord.java`
- Create: `backend/src/main/java/com/inventory/entity/StockInItem.java`
- Create: `backend/src/main/java/com/inventory/entity/StockOutRecord.java`
- Create: `backend/src/main/java/com/inventory/entity/StockOutItem.java`
- Create: `backend/src/main/java/com/inventory/entity/StockTransfer.java`
- Create: `backend/src/main/java/com/inventory/entity/StockTransferItem.java`
- Create: `backend/src/main/java/com/inventory/entity/InventoryCheck.java`
- Create: `backend/src/main/java/com/inventory/entity/InventoryCheckItem.java`
- Create: `backend/src/main/java/com/inventory/entity/Approval.java`
- Create: `backend/src/main/java/com/inventory/entity/ApprovalNode.java`
- Create: `backend/src/main/java/com/inventory/entity/StockAlert.java`
- Create: `backend/src/main/java/com/inventory/entity/OperationLog.java`

- [ ] **Step 1: Write all entities at once**

```java
// Role.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "roles")
@Data
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String name;
    @Column(length = 200)
    private String description;
}
```

```java
// Permission.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "permissions")
@Data
public class Permission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    @Column(length = 200)
    private String description;
}
```

```java
// Category.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "categories")
@Data
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(name = "parent_id")
    private Long parentId;
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// Brand.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "brands")
@Data
public class Brand {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    @Column(length = 500)
    private String description;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// Product.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_code", nullable = false, unique = true, length = 50)
    private String productCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "category_id")
    private Long categoryId;
    @Column(name = "brand_id")
    private Long brandId;
    @Column(nullable = false, length = 20)
    private String unit = "pcs";
    @Column(columnDefinition = "JSON")
    private String specs;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "min_stock")
    private Integer minStock = 0;
    @Column(name = "max_stock")
    private Integer maxStock = 99999;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
```

```java
// ProductBarcode.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_barcodes")
@Data
public class ProductBarcode {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(nullable = false, unique = true, length = 100)
    private String barcode;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
```

```java
// Warehouse.java
package com.inventory.entity;

import com.inventory.security.AesEncryptionConverter;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "warehouses")
@Data
public class Warehouse {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String code;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(length = 500)
    private String address;
    @Column(name = "manager_name", length = 50)
    private String managerName;
    @Convert(converter = AesEncryptionConverter.class)
    @Column(length = 500)
    private String phone;
    @Column(name = "phone_hash", length = 64)
    private String phoneHash;
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
```

```java
// WarehouseZone.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse_zones")
@Data
public class WarehouseZone {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(nullable = false, length = 50)
    private String code;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
```

```java
// Stock.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock")
@Data
public class Stock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(nullable = false)
    private Integer quantity = 0;
    @Column(name = "location_code", length = 100)
    private String locationCode;
    @Column(name = "batch_no", length = 50)
    private String batchNo;
    @Column(name = "production_date")
    private LocalDate productionDate;
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
```

```java
// Supplier.java
package com.inventory.entity;

import com.inventory.security.AesEncryptionConverter;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "suppliers")
@Data
public class Supplier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String code;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "contact_person", length = 50)
    private String contactPerson;
    @Convert(converter = AesEncryptionConverter.class)
    @Column(length = 500)
    private String phone;
    @Column(name = "phone_hash", length = 64)
    private String phoneHash;
    @Column(length = 500)
    private String address;
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
```

```java
// PurchaseOrder.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_orders")
@Data
public class PurchaseOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_code", nullable = false, unique = true, length = 50)
    private String orderCode;
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(nullable = false, length = 30)
    private String status = "DRAFT";
    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(name = "expected_date")
    private LocalDate expectedDate;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
```

```java
// PurchaseOrderItem.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_items")
@Data
public class PurchaseOrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "purchase_order_id", nullable = false)
    private Long purchaseOrderId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;
    @Column(name = "total_price", precision = 12, scale = 2)
    private BigDecimal totalPrice;
    @Column(name = "received_quantity")
    private Integer receivedQuantity = 0;
}
```

```java
// StockInRecord.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_in_records")
@Data
public class StockInRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "record_code", nullable = false, unique = true, length = 50)
    private String recordCode;
    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(name = "supplier_id")
    private Long supplierId;
    @Column(nullable = false, length = 30)
    private String status = "DRAFT";
    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// StockInItem.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "stock_in_items")
@Data
public class StockInItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "stock_in_id", nullable = false)
    private Long stockInId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;
    @Column(name = "batch_no", length = 50)
    private String batchNo;
    @Column(name = "production_date")
    private LocalDate productionDate;
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
}
```

```java
// StockOutRecord.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_out_records")
@Data
public class StockOutRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "record_code", nullable = false, unique = true, length = 50)
    private String recordCode;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(name = "out_type", nullable = false, length = 30)
    private String outType;
    @Column(nullable = false, length = 30)
    private String status = "DRAFT";
    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// StockOutItem.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_out_items")
@Data
public class StockOutItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "stock_out_id", nullable = false)
    private Long stockOutId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;
    @Column(name = "batch_no", length = 50)
    private String batchNo;
}
```

```java
// StockTransfer.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_transfers")
@Data
public class StockTransfer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "transfer_code", nullable = false, unique = true, length = 50)
    private String transferCode;
    @Column(name = "source_warehouse_id", nullable = false)
    private Long sourceWarehouseId;
    @Column(name = "target_warehouse_id", nullable = false)
    private Long targetWarehouseId;
    @Column(nullable = false, length = 30)
    private String status = "DRAFT";
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// StockTransferItem.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "stock_transfer_items")
@Data
public class StockTransferItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "transfer_id", nullable = false)
    private Long transferId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "batch_no", length = 50)
    private String batchNo;
}
```

```java
// InventoryCheck.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_checks")
@Data
public class InventoryCheck {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "check_code", nullable = false, unique = true, length = 50)
    private String checkCode;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(nullable = false, length = 30)
    private String status = "IN_PROGRESS";
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// InventoryCheckItem.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "inventory_check_items")
@Data
public class InventoryCheckItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "check_id", nullable = false)
    private Long checkId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(name = "expected_quantity")
    private Integer expectedQuantity = 0;
    @Column(name = "actual_quantity")
    private Integer actualQuantity;
    @Column
    private Integer variance;
    @Column(length = 500)
    private String notes;
}
```

```java
// Approval.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "approvals")
@Data
public class Approval {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "target_type", nullable = false, length = 50)
    private String targetType;
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    @Column(nullable = false, length = 30)
    private String status = "PENDING";
    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
```

```java
// ApprovalNode.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_nodes")
@Data
public class ApprovalNode {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "approval_id", nullable = false)
    private Long approvalId;
    @Column(name = "approver_id", nullable = false)
    private Long approverId;
    @Column(nullable = false)
    private Integer level;
    @Column(nullable = false, length = 30)
    private String status = "PENDING";
    @Column(length = 500)
    private String comment;
    @Column(name = "action_at")
    private LocalDateTime actionAt;
}
```

```java
// StockAlert.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_alerts")
@Data
public class StockAlert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(name = "alert_type", nullable = false, length = 20)
    private String alertType;
    @Column(name = "threshold_value", nullable = false)
    private Integer thresholdValue;
    @Column(name = "current_quantity", nullable = false)
    private Integer currentQuantity;
    @Column(nullable = false)
    private Boolean acknowledged = false;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

```java
// OperationLog.java
package com.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "operation_logs")
@Data
public class OperationLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id")
    private Long userId;
    @Column(nullable = false, length = 50)
    private String username;
    @Column(nullable = false, length = 100)
    private String action;
    @Column(name = "target_type", length = 50)
    private String targetType;
    @Column(name = "target_id")
    private Long targetId;
    @Column(columnDefinition = "JSON")
    private String details;
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
```

- [ ] **Step 2: Create all Spring Data JPA repositories**

```java
// Create backend/src/main/java/com/inventory/repository/ directory with all these:

// ProductRepository.java
package com.inventory.repository;
import com.inventory.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductCode(String productCode);
    Page<Product> findByNameContaining(String name, Pageable pageable);
}

// ProductBarcodeRepository.java
package com.inventory.repository;
import com.inventory.entity.ProductBarcode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductBarcodeRepository extends JpaRepository<ProductBarcode, Long> {
    Optional<ProductBarcode> findByBarcode(String barcode);
}

// CategoryRepository.java
package com.inventory.repository;
import com.inventory.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {}

// BrandRepository.java
package com.inventory.repository;
import com.inventory.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {}

// WarehouseRepository.java
package com.inventory.repository;
import com.inventory.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {}

// WarehouseZoneRepository.java
package com.inventory.repository;
import com.inventory.entity.WarehouseZone;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WarehouseZoneRepository extends JpaRepository<WarehouseZone, Long> {
    List<WarehouseZone> findByWarehouseId(Long warehouseId);
}

// StockRepository.java
package com.inventory.repository;
import com.inventory.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findByWarehouseIdAndProductId(Long warehouseId, Long productId);
}

// SupplierRepository.java
package com.inventory.repository;
import com.inventory.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {}

// PurchaseOrderRepository.java
package com.inventory.repository;
import com.inventory.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Page<PurchaseOrder> findByStatus(String status, Pageable pageable);
}

// PurchaseOrderItemRepository.java
package com.inventory.repository;
import com.inventory.entity.PurchaseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, Long> {
    List<PurchaseOrderItem> findByPurchaseOrderId(Long purchaseOrderId);
}

// StockInRecordRepository.java
package com.inventory.repository;
import com.inventory.entity.StockInRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockInRecordRepository extends JpaRepository<StockInRecord, Long> {}
```

... (continued with all remaining repositories)

- [ ] **Step 3: Commit**

```bash
cd backend && git add -A && git commit -m "feat: add all JPA entities and repositories"
```

---

## Phase 4: Backend Business Services & Controllers

### Task 14: Create ProductService and ProductController

**Files:**
- Create: `backend/src/main/java/com/inventory/service/ProductService.java`
- Create: `backend/src/main/java/com/inventory/controller/ProductController.java`

*(Full entity CRUD, barcode search, pagination — actual implementation code omitted for brevity in plan; each follows the same pattern as AuthController)*

### Task 15-26: Create remaining services and controllers

Following the same pattern: Service with business logic, Controller with REST endpoints, each following the API modules defined in the spec.

Task 15: WarehouseService + WarehouseController
Task 16: StockService + StockController
Task 17: StockInService + StockInController
Task 18: StockOutService + StockOutController
Task 19: TransferService + TransferController
Task 20: PurchaseOrderService + PurchaseOrderController
Task 21: SupplierService + SupplierController
Task 22: InventoryCheckService + InventoryCheckController
Task 23: ApprovalService + ApprovalController
Task 24: AlertService + AlertController
Task 25: ReportService + ReportController
Task 26: OperationLogService + LogController

---

## Phase 5: Frontend Project Scaffolding

### Task 27: Create Vue 3 + Vite project

**Files:** All under `frontend/`

- [ ] **Step 1: Scaffold with Vite**

```bash
npm create vite@latest frontend -- --template vue-ts
cd frontend
npm install
```

- [ ] **Step 2: Install dependencies**

```bash
cd frontend
npm install vue-router@4 pinia axios element-plus @element-plus/icons-vue html5-qrcode
npm install -D @types/node sass
```

- [ ] **Step 3: Configure Vite proxy**

Update `frontend/vite.config.ts`:
```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

- [ ] **Step 4: Configure Element Plus auto-import (optional, use full import for simplicity)**

Update `frontend/src/main.ts`:
```typescript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.mount('#app')
```

- [ ] **Step 5: Commit**

```bash
cd frontend && git add -A && git commit -m "feat: scaffold Vue 3 + Vite + Element Plus project"
```

---

## Phase 6: Frontend Foundation

### Task 28: Create router with guards

**Files:**
- Create: `frontend/src/router/index.ts`
- Create: `frontend/src/router/guards.ts`

### Task 29: Create Pinia stores

**Files:**
- Create: `frontend/src/stores/auth.ts`
- Create: `frontend/src/stores/app.ts`

### Task 30: Create Axios request module

**Files:**
- Create: `frontend/src/api/request.ts`
- Create: `frontend/src/api/auth.ts`

### Task 31: Create layout components

**Files:**
- Create: `frontend/src/components/layout/AppLayout.vue`
- Create: `frontend/src/components/layout/Sidebar.vue`
- Create: `frontend/src/components/layout/Topbar.vue`

---

## Phase 7: Frontend Views (Tasks 32-50)

Each view follows this pattern: list page (search + table + pagination), create/edit page (form + validation), detail page.

Task 32: Login page
Task 33: Dashboard page
Task 34: Product pages (list/detail/categories/brands)
Task 35: Warehouse pages (list/detail)
Task 36: Stock overview page
Task 37: Stock in pages (list/create/detail)
Task 38: Stock out pages (list/create/detail)
Task 39: Transfer pages (list/create/detail)
Task 40: Purchase order pages (list/create/detail)
Task 41: Supplier pages (list/detail)
Task 42: Inventory check pages (list/create/detail)
Task 43: Approval pages (pending/done)
Task 44: Report pages (stock/in-out/turnover)
Task 45: Alert page
Task 46: Operation log page
Task 47: System pages (users/roles/config)
Task 48: BarcodeInput component
Task 49: PageHeader + ConfirmDialog components
Task 50: Excel export utility

---

## Verification

After all tasks complete:
1. Start MySQL and ensure `inventory_db` exists
2. Copy `.env.template` to `.env` in `backend/`, fill in real secrets
3. Run `cd backend && mvn spring-boot:run` — should start on port 8080
4. Run `cd frontend && npm run dev` — should start on port 5173
5. Open `http://localhost:5173`, login with `admin` / `Admin@123456`
6. Verify: login → dashboard loads → products list → create inbound → stock updates
