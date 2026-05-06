# SIM卡交易平台

安全、高效的线上SIM卡交易平台。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端核心 | Java 21 + Spring Boot 3 + Spring Cloud Gateway |
| 辅助服务 | Node.js + Express + TypeScript |
| 前端 | Vue 3 + TypeScript + Vite + Element Plus |
| 数据库 | PostgreSQL 16 |
| 缓存 | Redis 7.4 |
| 消息队列 | Apache Kafka 3.9 |

## 架构

```
Gateway (8888) ──► user-service (8080)
               ──► product-service (8081)
               ──► order-service (8082)
               ──► payment-service (3001)
               ──► notification-service (3002)
```

## 快速开始

### 环境要求
- Java 21
- Node.js 22
- Docker + Docker Compose

### 启动基础设施
```bash
docker compose -f docker-compose.dev.yml up -d
```

### 构建服务
```bash
mvn clean package -DskipTests
```

### 启动前端
```bash
cd frontend/user-web && npm install && npm run dev
cd frontend/admin-web && npm install && npm run dev
```

### 全栈容器化部署
```bash
docker compose up --build
```

## 项目结构

```
sim卡交易/
├── services/
│   ├── common/              # 共享Java库
│   ├── gateway/             # API网关 (8888)
│   ├── user-service/        # 用户服务 (8080)
│   ├── product-service/     # 商品服务 (8081)
│   ├── order-service/       # 订单服务 (8082)
│   ├── payment-service/     # 支付服务 (3001)
│   └── notification-service/ # 消息服务 (3002)
├── frontend/
│   ├── user-web/            # 用户端 (5173)
│   └── admin-web/           # 管理后台 (5174)
├── scripts/
│   └── init-db.sql          # 数据库初始化脚本
└── docs/                    # 文档
```
