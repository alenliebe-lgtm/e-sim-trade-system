# Phase 1 架构概览

## 架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        Client (Browser)                      │
│              user-web:5173        admin-web:5174             │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP /api/*
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                  API Gateway (Spring Cloud Gateway)          │
│                         port 8888                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │ JwtAuthFilter│  │  RouteConfig │  │  CORS Config │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
└───┬───────────────┬──────────────────┬──────────────────────┘
    │               │                  │
    ▼               ▼                  ▼
┌────────┐   ┌──────────┐   ┌──────────┐   ┌──────────┐   ┌──────────┐
│  User  │   │ Product  │   │  Order   │   │ Payment  │   │  Notif   │
│Service │   │ Service  │   │ Service  │   │ Service  │   │ Service  │
│  8080  │   │   8081   │   │   8082   │   │   3001   │   │   3002   │
│  Java  │   │   Java   │   │   Java   │   │ Node.js  │   │ Node.js  │
└───┬────┘   └────┬─────┘   └────┬─────┘   └────┬─────┘   └────┬─────┘
    │             │              │              │              │
    └─────────────┴──────────────┴──────────────┴──────────────┘
                    │              │              │
                    ▼              ▼              ▼
              ┌──────────┐  ┌──────────┐  ┌──────────┐
              │PostgreSQL│  │  Redis   │  │  Kafka   │
              │   5432   │  │   6379   │  │   9092   │
              └──────────┘  └──────────┘  └──────────┘
```

## 核心设计决策

### 1. 边缘认证模式
- Gateway 统一验证 JWT，通过 HTTP Header (`X-User-Id`, `X-User-Role` 等) 传递用户身份
- 下游服务信任 Header，不直接处理 JWT
- 优点: 避免在每个服务中重复认证逻辑

### 2. 共享数据库
- Phase 1 所有服务共享一个 PostgreSQL 实例
- 各服务只操作自己的表（按服务边界隔离）
- 未来可独立拆分为每个服务一个数据库

### 3. BCrypt + HMAC-SHA256 JWT
- 密码使用 BCrypt 哈希
- JWT 使用 HMAC-SHA256 对称签名
- Access Token 1小时过期，Refresh Token 7天过期

### 4. 硬编码服务发现
- Gateway 使用直接 URL 路由到下游服务
- Phase 2+ 可替换为 Eureka/Nacos 服务发现

### 5. Mock 集成
- 短信验证码使用 Redis 存储 Mock 值（固定 `123456`）
- 支付、KYC 验证在 Phase 2 对接真实服务

## 技术版本

| 组件 | 版本 |
|------|------|
| Java | 21 |
| Spring Boot | 3.4.3 |
| Spring Cloud | 2024.0.1 |
| Node.js | 22 |
| Vue | 3.5 |
| Element Plus | 2.9 |
| PostgreSQL | 16 |
| Redis | 7.4 |
| Kafka | 3.9 |

## 开发工作流

### 本地开发
```bash
# 1. 启动基础设施
docker compose -f docker-compose.dev.yml up -d

# 2. 构建 common 库
mvn clean install -pl services/common

# 3. 启动所需服务 (IDE 中运行 main 方法)
# - GatewayApplication (8888)
# - UserServiceApplication (8080)
# - ProductServiceApplication (8081)

# 4. 启动前端
cd frontend/user-web && npm install && npm run dev
cd frontend/admin-web && npm install && npm run dev
```

### 全栈容器化
```bash
docker compose up --build
```
