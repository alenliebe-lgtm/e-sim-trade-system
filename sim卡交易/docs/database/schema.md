# 数据库 Schema

## 概述

数据库: PostgreSQL 16, 数据库名: `sim_trading`

## ER 概览

```
users ──< orders ──< order_items >── products
 │                                    │
 │                              inventory (1:1)
 │
 └── categories ──< products

orders ──< payments
```

## 表结构

### users (用户表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 用户ID |
| phone | VARCHAR(20) | UNIQUE, NOT NULL | 手机号 |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt密码哈希 |
| real_name | VARCHAR(50) | | 真实姓名 |
| id_card_number | VARCHAR(18) | | 身份证号 |
| kyc_status | VARCHAR(20) | NOT NULL, DEFAULT 'UNVERIFIED' | UNVERIFIED/PENDING/VERIFIED/REJECTED |
| role | VARCHAR(20) | NOT NULL, DEFAULT 'ROLE_USER' | ROLE_USER/ROLE_ADMIN |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'ACTIVE' | ACTIVE/DISABLED/DELETED |
| avatar_url | VARCHAR(500) | | 头像URL |
| last_login_at | TIMESTAMPTZ | | 最后登录时间 |
| created_at | TIMESTAMPTZ | NOT NULL | 创建时间 |
| updated_at | TIMESTAMPTZ | NOT NULL | 更新时间 |

### categories (分类表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 分类ID |
| name | VARCHAR(100) | NOT NULL | 分类名称 |
| parent_id | BIGINT | FK categories(id) | 父分类ID |
| sort_order | INT | NOT NULL, DEFAULT 0 | 排序 |
| icon | VARCHAR(255) | | 图标 |

### products (商品表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 商品ID |
| name | VARCHAR(200) | NOT NULL | 商品名称 |
| description | TEXT | | 描述 |
| category_id | BIGINT | FK categories(id) | 分类ID |
| operator | VARCHAR(20) | NOT NULL | CHINA_MOBILE/CHINA_UNICOM/CHINA_TELECOM/BROADCAST |
| price | DECIMAL(10,2) | NOT NULL, >= 0 | 售价 |
| face_value | DECIMAL(10,2) | NOT NULL, >= 0 | 面值 |
| data_plan | VARCHAR(100) | | 流量套餐 |
| voice_plan | VARCHAR(100) | | 语音套餐 |
| sms_plan | VARCHAR(100) | | 短信套餐 |
| validity_days | INT | NOT NULL, DEFAULT 30 | 有效期(天) |
| activation_mode | VARCHAR(50) | | 激活方式 |
| image_urls | JSONB | DEFAULT '[]' | 图片URL列表 |
| tags | VARCHAR(50)[] | | 标签 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'DRAFT' | DRAFT/ON_SALE/OFF_SALE/DELETED |

### inventory (库存表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 库存ID |
| product_id | BIGINT | FK products(id), UNIQUE | 商品ID |
| total_stock | INT | NOT NULL, >= 0 | 总库存 |
| available_stock | INT | NOT NULL, >= 0 | 可用库存 |
| reserved_stock | INT | NOT NULL, >= 0 | 预留库存 |
| version | INT | NOT NULL, DEFAULT 0 | 乐观锁版本号 |

### orders (订单表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 订单ID |
| order_no | VARCHAR(32) | UNIQUE, NOT NULL | 订单号 |
| user_id | BIGINT | FK users(id) | 用户ID |
| total_amount | DECIMAL(10,2) | NOT NULL, >= 0 | 订单总额 |
| status | VARCHAR(20) | NOT NULL | 订单状态 |

### order_items (订单明细表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 明细ID |
| order_id | BIGINT | FK orders(id) ON DELETE CASCADE | 订单ID |
| product_id | BIGINT | FK products(id) | 商品ID |
| product_name | VARCHAR(200) | NOT NULL | 商品名称快照 |
| product_price | DECIMAL(10,2) | NOT NULL | 商品价格快照 |
| quantity | INT | NOT NULL, > 0 | 数量 |
| subtotal | DECIMAL(10,2) | NOT NULL, >= 0 | 小计 |

### payments (支付记录表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGSERIAL | PK | 支付ID |
| payment_no | VARCHAR(32) | UNIQUE, NOT NULL | 支付单号 |
| order_id | BIGINT | FK orders(id) | 订单ID |
| amount | DECIMAL(10,2) | NOT NULL, >= 0 | 支付金额 |
| method | VARCHAR(20) | NOT NULL | 支付方式 |
| status | VARCHAR(20) | NOT NULL | 支付状态 |
| transaction_id | VARCHAR(100) | | 第三方交易ID |
