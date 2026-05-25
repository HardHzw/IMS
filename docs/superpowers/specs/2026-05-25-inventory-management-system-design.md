# Inventory Management System — Design Specification

> Date: 2026-05-25
> Status: Approved
> Scope: Warehouse logistics center, medium scale (3-10 warehouses, 10-50 users)

## 1. Overview

A multi-warehouse inventory management system covering end-to-end warehouse operations: product management, inbound/outbound, stock transfers, purchase orders, supplier management, inventory checks, stock alerts, approval workflows, barcode scanning, reports, and full audit logging.

### 1.1 Tech Stack

| Layer | Technology | Notes |
|-------|-----------|-------|
| Frontend framework | Vue 3 (Composition API, `<script setup>`) | TypeScript |
| Build tool | Vite 5 | HMR |
| UI library | Element Plus 2.x | Tables, forms, dialogs, date pickers |
| Router | Vue Router 4 | Route guards + dynamic routes (RBAC) |
| State | Pinia | Auth state, app state, notifications |
| HTTP | Axios | Interceptors for 401/cookie handling |
| Backend framework | Spring Boot 3.x | Java 17 |
| Security | Spring Security + JWT | httpOnly Cookie + BCrypt |
| ORM | Spring Data JPA | Hibernate |
| Database | MySQL 8.0 | InnoDB |
| Migrations | Flyway | Versioned SQL migrations |
| Build | Maven | pom.xml |

### 1.2 Architecture Diagram

```
Nginx (reverse proxy, static serve, TLS termination)
  ├── / → Vue 3 static files
  └── /api/v1/* → Spring Boot 8080

Vue 3 SPA (Port 5173 dev / Nginx prod)
  ├── Route guards (login + permission)
  ├── Axios interceptors (Cookie auto-send)
  └── Pinia stores (auth, app, notifications)

Spring Boot 3.x (Port 8080)
  ├── Security Filter Chain (JWT cookie → SecurityContext → RBAC)
  ├── Controller → Service → Repository (JPA)
  └── Flyway migrations

MySQL 8.0 (Port 3306, DB: inventory_db)
```

## 2. Database Design

### 2.1 ER Overview

```
Users & Permissions:
  users ── user_roles ── roles ── role_permissions ── permissions

Products:
  categories ── products ── brands
                  │
                  └── product_barcodes (one product, multiple barcodes)

Warehouses & Stock:
  warehouses ── stock (warehouse_id, sku_id, quantity, location_code)

Business Documents:
  suppliers ── purchase_orders ── purchase_order_items
  stock_in_records    (inbound: linked to purchase_order or manual)
  stock_out_records   (outbound: sales / requisition / scrap / return)
  stock_transfers     (source warehouse → target warehouse)
  inventory_checks ── inventory_check_items (physical count vs system qty)

Workflow:
  approvals           (polymorphic: any document type, multi-node approval)

Monitoring & Audit:
  operation_logs      (who, when, what, IP, user-agent — immutable)
  stock_alerts        (warehouse + SKU min/max thresholds)
```

### 2.2 Key Table Highlights

**products:**
- SKU-id is the inventory unit; product-code is the business key
- Supports variant specs (color, size, etc.) via a specs JSON column

**product_barcodes:**
- Separate table: one product can have multiple barcodes
- `barcode` column is unique

**stock:**
- `(warehouse_id, sku_id)` composite unique
- `quantity` is derived from inbound/outbound records + maintained as a redundant cache
- `location_code` for rack/bin identification

**stock_in_records / stock_out_records:**
- Batch/lot tracking: `batch_no`, `production_date`, `expiry_date`
- `stock_out_records.out_type`: SALE / REQUISITION / SCRAP / RETURN_OUT

**approvals:**
- Polymorphic via `target_type` + `target_id`
- Workflow: submit → supervisor → (amount > threshold → manager) → approve/reject
- Thresholds configurable per document type

**operation_logs:**
- Append-only, never deleted, periodically archived

### 2.3 Table List (all)

| # | Table | Domain | Purpose |
|---|-------|--------|---------|
| 1 | `users` | Auth | User accounts |
| 2 | `roles` | Auth | Role definitions (ADMIN, MANAGER, SUPERVISOR, OPERATOR, VIEWER) |
| 3 | `permissions` | Auth | Fine-grained permissions |
| 4 | `user_roles` | Auth | Many-to-many join |
| 5 | `role_permissions` | Auth | Many-to-many join |
| 6 | `categories` | Product | Product category tree |
| 7 | `brands` | Product | Brand catalog |
| 8 | `products` | Product | Product master (code, name, specs) |
| 9 | `product_barcodes` | Product | Barcodes per product |
| 10 | `warehouses` | Warehouse | Warehouse definitions |
| 11 | `warehouse_zones` | Warehouse | Zones within a warehouse |
| 12 | `stock` | Inventory | Current stock per warehouse+SKU |
| 13 | `suppliers` | Supplier | Supplier profiles |
| 14 | `purchase_orders` | Purchase | Purchase order header |
| 15 | `purchase_order_items` | Purchase | Purchase order line items |
| 16 | `stock_in_records` | Inbound | Inbound receipts |
| 17 | `stock_in_items` | Inbound | Inbound line items |
| 18 | `stock_out_records` | Outbound | Outbound shipments |
| 19 | `stock_out_items` | Outbound | Outbound line items |
| 20 | `stock_transfers` | Transfer | Transfer between warehouses |
| 21 | `stock_transfer_items` | Transfer | Transfer line items |
| 22 | `inventory_checks` | Check | Physical inventory check tasks |
| 23 | `inventory_check_items` | Check | Check line items (expected vs actual) |
| 24 | `approvals` | Workflow | Approval records |
| 25 | `approval_nodes` | Workflow | Individual approval steps |
| 26 | `stock_alerts` | Alert | Min/max threshold alerts |
| 27 | `operation_logs` | Audit | Immutable audit trail |

## 3. API Design

### 3.1 Response Format

All endpoints under `/api/v1`.

```json
// Success
{ "code": 200, "data": {...}, "message": null }

// Success (paginated)
{ "code": 200, "data": { "items": [...], "total": 100, "page": 1, "pageSize": 20 }, "message": null }

// Error
{ "code": 400, "data": null, "message": "Human-readable error message" }
```

### 3.2 API Modules & Permission Matrix

| Module | Prefix | View | Operate | Approve |
|--------|--------|------|---------|---------|
| Auth | `/api/v1/auth` | None | - | - |
| Users | `/api/v1/users` | ADMIN | ADMIN | - |
| Products | `/api/v1/products` | All | SUPERVISOR+ | - |
| Warehouses | `/api/v1/warehouses` | All | ADMIN | - |
| Stock | `/api/v1/stock` | All | - | - |
| Stock-In | `/api/v1/stock-in` | All | OPERATOR+ | SUPERVISOR+ |
| Stock-Out | `/api/v1/stock-out` | All | OPERATOR+ | SUPERVISOR+ |
| Transfers | `/api/v1/transfers` | All | SUPERVISOR+ | SUPERVISOR+ |
| Purchase Orders | `/api/v1/purchase-orders` | All | SUPERVISOR+ | SUPERVISOR+ |
| Suppliers | `/api/v1/suppliers` | All | SUPERVISOR+ | - |
| Inventory Checks | `/api/v1/inventory-checks` | All | SUPERVISOR+ | SUPERVISOR+ |
| Alerts | `/api/v1/alerts` | All | - | - |
| Approvals | `/api/v1/approvals` | All | - | SUPERVISOR+ / MANAGER |
| Reports | `/api/v1/reports` | SUPERVISOR+ | - | - |
| Operation Logs | `/api/v1/logs` | ADMIN | - | - |

### 3.3 RBAC Roles

| Role | Scope | Typical User |
|------|-------|--------------|
| ADMIN | Full access + user management + system config | System administrator |
| MANAGER | All business ops + unlimited approval + reports | Warehouse manager |
| SUPERVISOR | Business ops + capped-amount approval + view reports | Supervisor |
| OPERATOR | Inbound / outbound / check execution | Warehouse operator |
| VIEWER | Read-only stock/product view | Finance / other depts |

## 4. Security Implementation

Architecture and code patterns follow `spring-security-practice.md`.

### 4.1 JWT via httpOnly Cookie

- **Access Token**: 15-minute TTL, httpOnly + Secure + SameSite=Strict Cookie
- **Refresh Token**: 7-day TTL, path-restricted to `/api/v1/auth/refresh`, same Cookie flags
- **Storage**: Cookies only, never localStorage; frontend has zero token awareness
- **Auto-refresh**: Axios response interceptor detects 401 → calls `/api/v1/auth/refresh` → retries request

### 4.2 Password & Encryption

- **Password hashing**: BCrypt, strength=12
- **Password policy**: Min 10 chars, upper + lower + digit + special char
- **Brute force protection**: 5 failed attempts → 30-minute account lock
- **Sensitive fields**: AES-256-GCM encryption via JPA `AttributeConverter` for real name, phone number
- **SQL queries on encrypted fields**: SHA-256 hash auxiliary column pattern from spring-security-practice.md

### 4.3 Spring Security Filter Chain

```
Request → JwtAuthFilter(Cookie→SecurityContext) → RBAC annotations (@PreAuthorize) → Controller
```

- CORS whitelist configured
- Global exception handler with sensitive data redaction
- `.env` file for all secrets (JWT secret, AES key, DB password), excluded from Git

## 5. Frontend Design

### 5.1 Route Map

```
/login
/forgot-password

/dashboard
  /                       Overview: stock summary, pending approvals, alert cards, quick actions

/products
  /list                   Product list (search, filter, paginated table)
  /:id                    Product detail + SKU list + stock per warehouse
  /categories             Category management (tree table)
  /brands                 Brand management

/warehouses
  /list                   Warehouse list + status
  /:id                    Warehouse detail + zone stock breakdown

/stock
  /overview               Stock overview (multi-dimension filter + export)
  /in                     Inbound receipt list
  /in/create              New inbound receipt
  /in/:id                 Inbound receipt detail
  /out                    Outbound shipment list
  /out/create             New outbound shipment
  /out/:id                Outbound shipment detail
  /transfers              Transfer list
  /transfers/create       New transfer
  /transfers/:id          Transfer detail

/purchase
  /orders                 Purchase order list
  /orders/create          New purchase order
  /orders/:id             Purchase order detail

/suppliers
  /list                   Supplier list
  /:id                    Supplier detail

/check
  /list                   Check task list
  /create                 Create check task
  /:id                    Execute check + variance comparison

/approvals
  /pending                Pending my approval
  /done                   Processed

/reports
  /stock-report           Stock report
  /in-out-report          In/Out transaction report
  /turnover-report        Turnover rate report

/alerts
  /list                   Alert record list

/logs                     (ADMIN only)
  /list                   Operation log search

/system                   (ADMIN only)
  /users                  User management
  /roles                  Role management
  /config                 System configuration
```

### 5.2 Project File Structure

```
src/
├── api/                    # Axios modules (split by domain)
│   ├── auth.ts
│   ├── products.ts
│   ├── stock.ts
│   ├── ...
│   └── request.ts          # Axios instance + interceptors
├── components/
│   ├── common/             # Shared components
│   │   ├── PageHeader.vue
│   │   ├── SearchBar.vue
│   │   ├── ConfirmDialog.vue
│   │   └── BarcodeInput.vue
│   ├── stock/              # Stock-specific components
│   │   ├── StockTable.vue
│   │   ├── StockInForm.vue
│   │   └── StockOutForm.vue
│   └── layout/
│       ├── AppLayout.vue    # Main shell (sidebar + topbar + content)
│       ├── Sidebar.vue      # Collapsible sidebar
│       └── Topbar.vue       # User info, notifications
├── composables/
│   ├── useAuth.ts
│   ├── usePermission.ts
│   ├── usePagination.ts
│   └── useBarcodeScanner.ts # Barcode scanner listener
├── router/
│   ├── index.ts
│   └── guards.ts           # Auth + permission guards
├── stores/                 # Pinia
│   ├── auth.ts
│   ├── app.ts              # Sidebar collapse, breadcrumbs
│   └── notification.ts
├── views/                  # Page components (organized by route)
│   ├── login/
│   ├── dashboard/
│   ├── products/
│   ├── warehouse/
│   ├── stock/
│   ├── purchase/
│   ├── suppliers/
│   ├── check/
│   ├── approvals/
│   ├── reports/
│   ├── alerts/
│   ├── logs/
│   └── system/
├── utils/
│   ├── format.ts           # Date/amount/quantity formatters
│   ├── permission.ts       # Permission check utilities
│   └── excel.ts            # Excel export
└── styles/
    ├── global.scss
    ├── variables.scss      # Element Plus theme overrides
    └── transitions.scss
```

### 5.3 Key Interaction Flows

**Barcode Scanning (Inbound / Outbound / Check):**
1. Cursor auto-focuses barcode input on page load
2. Scan → search product by barcode → auto-fill form → quantity defaults to 1
3. Scanning same barcode again increments quantity
4. Manual barcode entry as fallback

**Stock Alerts:**
- Configure min/max thresholds per SKU per warehouse
- Dashboard shows red (below min) / yellow (approaching min) alert cards
- In-app notification support (email in future version)

**Approval Flow:**
- Inbound > ¥5,000 → supervisor approval required
- Outbound > ¥10,000 → manager approval required
- Approve / Reject actions; rejection requires reason

**Barcode Tech:**
- Primary: HID keyboard-mode barcode scanner (input event + Enter suffix detection)
- Fallback: Browser camera via `html5-qrcode` library for 1D/2D barcode
```

### 5.4 UI Style Direction

- **Style**: Clean, functional enterprise dashboard — high information density without visual clutter
- **Typography**: System font stack (Chinese-optimized)
- **Color**: Blue accent (#409EFF) on neutral light background, with red/yellow/green semantic status colors
- **Layout**: Classic admin shell — collapsible sidebar navigation + top bar + content area
- **Theme**: Light mode primary, dark mode optional (future)
- **Components**: Element Plus with modest customization (border-radius, spacing, shadow)

## 6. Scope Boundaries

### 6.1 In Scope (First Version)

All features described in Sections 2-5 above, specifically:
- Multi-warehouse CRUD
- Product management with categories, brands, barcodes, specs
- Inbound (manual + purchase-order-linked), outbound, transfers
- Supplier management
- Purchase orders
- Inventory checks with variance comparison
- Stock alerts (threshold-based)
- Approval workflow (with configurable thresholds)
- RBAC with 5 roles
- Barcode scanner support (HID keyboard mode + camera fallback)
- Reports: stock report, in/out report, turnover report
- Full operation audit log
- JWT httpOnly Cookie auth, BCrypt, AES field encryption, brute-force protection

### 6.2 Out of Scope (Future Versions)

- Mobile app / dedicated mobile layout
- Email/sms notifications
- PDF label/barcode printing
- Integration with external ERP/WMS systems
- Multi-tenancy
- Real-time WebSocket updates
- Internationalization (i18n)

## 7. Testing Strategy

- **Backend unit tests**: Service layer, JUnit 5 + Mockito, target 80%+ coverage
- **Backend integration tests**: Repository layer with `@DataJpaTest`, Controller layer with `@WebMvcTest`
- **Frontend unit tests**: Vitest + Vue Test Utils for composables and utilities
- **E2E tests**: Playwright for critical flows (login → inbound → stock query → outbound)
- **Security tests**: JWT validation, RBAC enforcement, password policy, AES round-trip

## 8. Self-Review Notes

- No TBDs or TODOs in this spec
- Architecture consistent: single backend, single frontend, one MySQL database
- Scope is focused: covers all D-option features requested; out-of-scope items explicitly listed
- No ambiguous requirements: each feature has a defined API module and UI route
- Security patterns reference spring-security-practice.md for concrete implementation
