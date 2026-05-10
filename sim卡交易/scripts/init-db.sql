-- ============================================
-- SIM卡交易平台 - 数据库初始化脚本
-- ============================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================
-- 1. users 用户表
-- ============================================
CREATE TABLE users (
    id              BIGSERIAL       PRIMARY KEY,
    phone           VARCHAR(20)     NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    real_name       VARCHAR(50),
    id_card_number  VARCHAR(18),
    kyc_status      VARCHAR(20)     NOT NULL DEFAULT 'UNVERIFIED'
                    CHECK (kyc_status IN ('UNVERIFIED','PENDING','VERIFIED','REJECTED')),
    role            VARCHAR(20)     NOT NULL DEFAULT 'ROLE_USER'
                    CHECK (role IN ('ROLE_USER','ROLE_ADMIN')),
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE','DISABLED','DELETED')),
    avatar_url      VARCHAR(500),
    last_login_at   TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_kyc_status ON users(kyc_status);
CREATE INDEX idx_users_role ON users(role);

-- ============================================
-- 2. categories 分类表
-- ============================================
CREATE TABLE categories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    parent_id       BIGINT          REFERENCES categories(id),
    sort_order      INT             NOT NULL DEFAULT 0,
    icon            VARCHAR(255),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_categories_parent ON categories(parent_id);

-- ============================================
-- 3. products 商品表
-- ============================================
CREATE TABLE products (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(200)    NOT NULL,
    description     TEXT,
    category_id     BIGINT          NOT NULL REFERENCES categories(id),
    operator        VARCHAR(20)     NOT NULL
                    CHECK (operator IN ('CHINA_MOBILE','CHINA_UNICOM','CHINA_TELECOM','BROADCAST')),
    price           DECIMAL(10,2)   NOT NULL CHECK (price >= 0),
    face_value      DECIMAL(10,2)   NOT NULL CHECK (face_value >= 0),
    data_plan       VARCHAR(100),
    voice_plan      VARCHAR(100),
    sms_plan        VARCHAR(100),
    validity_days   INT             NOT NULL DEFAULT 30,
    activation_mode VARCHAR(50)     DEFAULT 'REAL_NAME',
    image_urls      JSONB           DEFAULT '[]',
    tags            VARCHAR(50)[]   DEFAULT '{}',
    status          VARCHAR(20)     NOT NULL DEFAULT 'DRAFT'
                    CHECK (status IN ('DRAFT','ON_SALE','OFF_SALE','DELETED')),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_operator ON products(operator);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_price ON products(price);
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE INDEX idx_products_name_trgm ON products USING gin(name gin_trgm_ops);

-- ============================================
-- 4. inventory 库存表
-- ============================================
CREATE TABLE inventory (
    id              BIGSERIAL       PRIMARY KEY,
    product_id      BIGINT          NOT NULL UNIQUE REFERENCES products(id),
    total_stock     INT             NOT NULL DEFAULT 0 CHECK (total_stock >= 0),
    available_stock INT             NOT NULL DEFAULT 0 CHECK (available_stock >= 0),
    reserved_stock  INT             NOT NULL DEFAULT 0 CHECK (reserved_stock >= 0),
    version         INT             NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

-- ============================================
-- 5. orders 订单表
-- ============================================
CREATE TABLE orders (
    id              BIGSERIAL       PRIMARY KEY,
    order_no        VARCHAR(32)     NOT NULL UNIQUE,
    user_id         BIGINT          NOT NULL REFERENCES users(id),
    total_amount    DECIMAL(10,2)   NOT NULL CHECK (total_amount >= 0),
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING_PAYMENT'
                    CHECK (status IN (
                        'PENDING_PAYMENT','PAID','PROCESSING',
                        'SHIPPED','COMPLETED','CANCELLED',
                        'REFUNDING','REFUNDED'
                    )),
    shipping_name   VARCHAR(50),
    shipping_phone  VARCHAR(20),
    shipping_address VARCHAR(500),
    remark          VARCHAR(500),
    paid_at         TIMESTAMPTZ,
    shipped_at      TIMESTAMPTZ,
    completed_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_order_no ON orders(order_no);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at);

-- ============================================
-- 6. order_items 订单明细表
-- ============================================
CREATE TABLE order_items (
    id              BIGSERIAL       PRIMARY KEY,
    order_id        BIGINT          NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id      BIGINT          NOT NULL REFERENCES products(id),
    product_name    VARCHAR(200)    NOT NULL,
    product_price   DECIMAL(10,2)   NOT NULL,
    quantity        INT             NOT NULL DEFAULT 1 CHECK (quantity > 0),
    subtotal        DECIMAL(10,2)   NOT NULL CHECK (subtotal >= 0),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_order_items_order ON order_items(order_id);

-- ============================================
-- 7. payments 支付记录表
-- ============================================
CREATE TABLE payments (
    id              BIGSERIAL       PRIMARY KEY,
    payment_no      VARCHAR(32)     NOT NULL UNIQUE,
    order_id        BIGINT          NOT NULL REFERENCES orders(id),
    amount          DECIMAL(10,2)   NOT NULL CHECK (amount >= 0),
    method          VARCHAR(20)     NOT NULL
                    CHECK (method IN ('WECHAT','ALIPAY','UNIONPAY','BALANCE')),
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING','SUCCESS','FAILED','REFUNDED')),
    transaction_id  VARCHAR(100),
    paid_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_payments_payment_no ON payments(payment_no);

-- ============================================
-- 8. refunds 退款记录表
-- ============================================
CREATE TABLE refunds (
    id              BIGSERIAL       PRIMARY KEY,
    refund_no       VARCHAR(32)     NOT NULL UNIQUE,
    payment_id      BIGINT          NOT NULL REFERENCES payments(id),
    order_id        BIGINT          NOT NULL REFERENCES orders(id),
    amount          DECIMAL(10,2)   NOT NULL,
    reason          VARCHAR(200),
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING','SUCCESS','FAILED')),
    provider_refund_id VARCHAR(100),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refunds_payment ON refunds(payment_id);

-- ============================================
-- 9. notifications 通知表
-- ============================================
CREATE TABLE notifications (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL REFERENCES users(id),
    type            VARCHAR(30)     NOT NULL
                    CHECK (type IN ('ORDER_CREATED','PAYMENT_SUCCESS','ORDER_SHIPPED','ORDER_COMPLETED','REFUND_SUCCESS')),
    title           VARCHAR(200)    NOT NULL,
    content         VARCHAR(500),
    is_read         BOOLEAN         NOT NULL DEFAULT FALSE,
    metadata        JSONB           DEFAULT '{}',
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user ON notifications(user_id, created_at DESC);
CREATE INDEX idx_notifications_unread ON notifications(user_id, is_read) WHERE NOT is_read;

-- ============================================
-- 种子数据
-- ============================================

-- 分类
INSERT INTO categories (id, name, parent_id, sort_order) VALUES
    (1, '数据套餐', NULL, 1),
    (2, '语音套餐', NULL, 2),
    (3, '综合套餐', NULL, 3),
    (4, '物联网卡', NULL, 4),
    (5, '4G/5G流量', 1, 1),
    (6, '全国通用', 1, 2),
    (7, '畅聊套餐', 2, 1),
    (8, '家庭套餐', 3, 1);

SELECT setval('categories_id_seq', 8);

-- 管理员账号 (password: admin123)
INSERT INTO users (phone, password_hash, real_name, kyc_status, role) VALUES
    ('13800000000', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', 'VERIFIED', 'ROLE_ADMIN');

-- 示例商品
INSERT INTO products (name, description, category_id, operator, price, face_value, data_plan, voice_plan, validity_days, image_urls, status) VALUES
    ('中国移动 5G畅享卡', '100GB全国高速流量 + 500分钟通话，首月免月租', 5, 'CHINA_MOBILE', 29.00, 59.00, '100GB/月', '500分钟/月', 30, '["https://placehold.co/400x300/1890ff/white?text=5G畅享卡"]', 'ON_SALE'),
    ('中国联通 冰激凌套餐', '无限流量(40GB高速) + 1000分钟通话，含来电显示', 3, 'CHINA_UNICOM', 39.00, 79.00, '无限流量(40GB高速)', '1000分钟/月', 30, '["https://placehold.co/400x300/e74c3c/white?text=冰激凌套餐"]', 'ON_SALE'),
    ('中国电信 天翼畅享', '60GB全国流量 + 300分钟通话，送视频会员', 3, 'CHINA_TELECOM', 19.00, 39.00, '60GB/月', '300分钟/月', 30, '["https://placehold.co/400x300/2ecc71/white?text=天翼畅享"]', 'ON_SALE'),
    ('中国移动 纯数据卡', '200GB纯流量卡，适合平板/热点使用', 5, 'CHINA_MOBILE', 49.00, 99.00, '200GB/月', '无', 90, '["https://placehold.co/400x300/f39c12/white?text=纯数据卡"]', 'ON_SALE'),
    ('广电 5G极速卡', '80GB全国流量 + 300分钟通话，广电5G网络', 6, 'BROADCAST', 25.00, 49.00, '80GB/月', '300分钟/月', 30, '["https://placehold.co/400x300/9b59b6/white?text=5G极速卡"]', 'ON_SALE'),
    ('中国电信 物联网卡', '500MB/月起，适合智能设备，长有效期', 4, 'CHINA_TELECOM', 9.90, 19.90, '500MB-5GB可选', '无', 365, '["https://placehold.co/400x300/34495e/white?text=物联网卡"]', 'ON_SALE');

-- 库存
INSERT INTO inventory (product_id, total_stock, available_stock) VALUES
    (1, 1000, 1000),
    (2, 800, 800),
    (3, 1500, 1500),
    (4, 500, 500),
    (5, 600, 600),
    (6, 2000, 2000);
