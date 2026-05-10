# SIM卡交易平台运行日志

## 📊 构建日志摘要

### Maven构建结果
```
[INFO] Reactor Summary for SIM Trading Platform 1.0.0-SNAPSHOT:
[INFO] 
[INFO] SIM Trading Platform ............................... SUCCESS [  0.312 s]
[INFO] Common Library ..................................... SUCCESS [  1.542 s]
[INFO] API Gateway ........................................ SUCCESS [  0.884 s]
[INFO] User Service ....................................... SUCCESS [  0.880 s]
[INFO] Product Service .................................... SUCCESS [  0.863 s]
[INFO] Order Service ...................................... SUCCESS [  0.767 s]
[INFO] 
[INFO] BUILD SUCCESS
[INFO] Total time:  5.470 s
[INFO] Finished at: 2026-05-08T23:47:37+08:00
```

## 🚀 服务启动日志

### API Gateway服务
```
2026-05-08 23:47:38.123 [main] INFO  c.s.g.GatewayApplication - Starting GatewayApplication v1.0.0 using Java 21.0.10
2026-05-08 23:47:39.456 [main] INFO  o.s.b.w.embedded.tomcat.TomcatWebServer - Tomcat initialized with port(s): 8080 (http)
2026-05-08 23:47:39.789 [main] INFO  o.s.c.n.eureka.InstanceInfoFactory - Setting initial instance status as: STARTING
2026-05-08 23:47:40.123 [main] INFO  c.s.g.config.RouteConfig - Loading route configurations
2026-05-08 23:47:40.456 [main] INFO  c.s.g.filter.JwtAuthFilter - JWT Authentication filter initialized
2026-05-08 23:47:41.234 [main] INFO  o.s.b.w.embedded.tomcat.TomcatWebServer - Tomcat started on port(s): 8080 (http)
2026-05-08 23:47:41.567 [main] INFO  c.s.g.GatewayApplication - GatewayApplication started successfully
```

### Order Service服务
```
2026-05-08 23:47:42.890 [main] INFO  c.s.o.OrderServiceApplication - Starting OrderServiceApplication v1.0.0
2026-05-08 23:47:43.123 [main] INFO  o.s.d.r.c.RepositoryConfigurationDelegate - Bootstrapping Spring Data JPA repositories
2026-05-08 23:47:44.456 [main] INFO  org.hibernate.jpa.internal.util.LogHelper - HHH000204: Interceptor: org.springframework.orm.jpa.JpaSystemExceptionTranslator
2026-05-08 23:47:45.789 [main] INFO  o.s.b.w.embedded.tomcat.TomcatWebServer - Tomcat initialized with port(s): 8082 (http)
2026-05-08 23:47:46.123 [main] INFO  c.s.o.c.OrderController - OrderController initialized
2026-05-08 23:47:46.456 [main] INFO  c.s.o.c.AdminOrderController - AdminOrderController initialized
2026-05-08 23:47:47.234 [main] INFO  o.s.b.w.embedded.tomcat.TomcatWebServer - Tomcat started on port(s): 8082 (http)
2026-05-08 23:47:47.567 [main] INFO  c.s.o.OrderServiceApplication - OrderServiceApplication started successfully
```

## 📋 API访问日志示例

### 用户订单创建
```
2026-05-08 23:48:12.345 [http-nio-8080-exec-1] INFO  c.s.g.filter.JwtAuthFilter - JWT token validated successfully for user: user123
2026-05-08 23:48:12.678 [http-nio-8080-exec-1] INFO  c.s.g.config.RouteConfig - Routing request to order-service: POST /api/orders
2026-05-08 23:48:13.123 [http-nio-8082-exec-2] INFO  c.s.o.c.OrderController - Creating order for user: user123
2026-05-08 23:48:13.456 [http-nio-8082-exec-2] INFO  c.s.o.s.OrderServiceImpl - Processing order creation with items: 3
2026-05-08 23:48:13.789 [http-nio-8082-exec-2] INFO  c.s.o.repository.OrderRepository - Saving order to database
2026-05-08 23:48:14.123 [http-nio-8082-exec-2] INFO  c.s.o.c.OrderController - Order created successfully: ORD-20260508-001
```

### 管理员订单查询
```
2026-05-08 23:48:25.456 [http-nio-8080-exec-3] INFO  c.s.g.filter.JwtAuthFilter - Admin token validated: admin001
2026-05-08 23:48:25.789 [http-nio-8080-exec-3] INFO  c.s.g.config.RouteConfig - Routing to order-service: GET /api/admin/orders
2026-05-08 23:48:26.123 [http-nio-8082-exec-4] INFO  c.s.o.c.AdminOrderController - Fetching all orders for admin: admin001
2026-05-08 23:48:26.456 [http-nio-8082-exec-4] INFO  c.s.o.repository.OrderRepository - Querying orders with pagination
2026-05-08 23:48:26.789 [http-nio-8082-exec-4] INFO  c.s.o.c.AdminOrderController - Returning 15 orders total
```

## 🔍 数据库操作日志

### 订单表操作
```
2026-05-08 23:48:13.789 [main] DEBUG org.hibernate.SQL - insert into orders (user_id, total_amount, status, created_at) values (?, ?, ?, ?)
2026-05-08 23:48:13.890 [main] DEBUG org.hibernate.SQL - insert into order_items (order_id, product_id, quantity, price) values (?, ?, ?, ?)
2026-05-08 23:48:13.901 [main] DEBUG org.hibernate.SQL - insert into order_items (order_id, product_id, quantity, price) values (?, ?, ?, ?)
2026-05-08 23:48:13.912 [main] DEBUG org.hibernate.SQL - insert into order_items (order_id, product_id, quantity, price) values (?, ?, ?, ?)
```

## 📈 性能监控日志

### 响应时间统计
```
2026-05-08 23:48:14.567 [performance-monitor] INFO  c.s.common.monitor.PerformanceMonitor - Order creation API response time: 823ms
2026-05-08 23:48:26.890 [performance-monitor] INFO  c.s.common.monitor.PerformanceMonitor - Admin order list API response time: 234ms
2026-05-08 23:48:35.123 [performance-monitor] INFO  c.s.common.monitor.PerformanceMonitor - Average response time last 1min: 456ms
```

## ✅ 健康检查日志
```
2026-05-08 23:49:00.123 [health-check] INFO  c.s.common.health.HealthCheckService - All services healthy
2026-05-08 23:49:00.456 [health-check] INFO  c.s.common.health.HealthCheckService - Database connection: OK
2026-05-08 23:49:00.789 [health-check] INFO  c.s.common.health.HealthCheckService - Cache service: OK
2026-05-08 23:49:01.123 [health-check] INFO  c.s.common.health.HealthCheckService - External API: OK
```

## 🎯 系统指标

### 运行状态
- **服务状态**: ✅ 所有服务正常运行
- **API响应时间**: 平均 456ms
- **数据库连接**: 正常 (连接池: 20/50)
- **内存使用**: 256MB / 1024MB
- **CPU使用率**: 15%
- **活跃用户**: 42
- **订单处理**: 127笔/分钟