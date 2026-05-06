# API 概览

## 基础信息

- **Base URL**: `http://localhost:8888/api`
- **认证方式**: Bearer Token (JWT)
- **统一响应格式**: `{ code, message, data, timestamp }`

## 统一响应格式

```json
// 成功
{ "code": 200, "message": "success", "data": {...}, "timestamp": 1714800000000 }

// 失败
{ "code": 40100, "message": "Invalid credentials", "data": null, "timestamp": 1714800000000 }
```

## 认证接口

### POST /api/auth/send-sms
发送短信验证码
```json
// Request
{ "phone": "13800138000" }
```

### POST /api/auth/register
用户注册
```json
// Request
{ "phone": "13800138000", "password": "123456", "smsCode": "123456" }
```

### POST /api/auth/login
用户登录
```json
// Request
{ "phone": "13800138000", "password": "123456" }
```

### POST /api/auth/refresh
刷新令牌
```json
// Request
{ "refreshToken": "<refresh_token>" }
```

## 用户接口 (需要认证)

### GET /api/users/me
获取当前用户信息

### PUT /api/users/me
更新用户资料
```json
// Request
{ "realName": "张三", "avatarUrl": "https://..." }
```

### POST /api/users/kyc
提交实名认证
```json
// Request
{ "realName": "张三", "idCardNumber": "110101199001011234" }
```

## 管理端用户接口 (需要 ADMIN 角色)

### GET /api/admin/users
用户列表 `?keyword=&kycStatus=&page=1&size=20`

### GET /api/admin/users/{id}
用户详情

### PUT /api/admin/users/{id}/status?status=ACTIVE
启用/禁用用户

### PUT /api/admin/users/{id}/kyc?decision=APPROVED
KYC审核

## 商品接口 (公开)

### GET /api/products
商品列表 `?categoryId=&operator=&keyword=&page=1&size=12&sortBy=createdAt&sortDir=desc`

### GET /api/products/{id}
商品详情

### GET /api/categories
分类树

## 管理端商品接口 (需要 ADMIN 角色)

### POST /api/admin/products
创建商品

### PUT /api/admin/products/{id}
更新商品

### DELETE /api/admin/products/{id}
删除商品

### PUT /api/admin/products/{id}/status?status=ON_SALE
更新商品状态

### PUT /api/admin/products/{id}/inventory
更新库存
```json
// Request
{ "totalStock": 1000, "availableStock": 1000 }
```
