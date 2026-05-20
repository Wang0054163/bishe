# 📡 API接口测试文档

## 🔑 测试账号

- 用户名: `test`
- 密码: `123456`

## 📝 测试说明

1. 首先调用登录接口获取token
2. 后续接口需要在请求头中携带token
3. 使用Postman或curl进行测试

## 1️⃣ 用户模块

### 1.1 用户注册
```bash
curl -X POST http://localhost:8081/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "password": "123456",
    "nickname": "新用户"
  }'
```

**响应示例：**
```json
{
  "code": 200,
  "msg": "注册成功",
  "data": null,
  "timestamp": 1710508800000
}
```

### 1.2 用户登录 ⭐
```bash
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "password": "123456"
  }'
```

**响应示例：**
```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userInfo": {
      "id": 1,
      "username": "test",
      "nickname": "测试用户"
    }
  },
  "timestamp": 1710508800000
}
```

### 1.3 获取用户信息 🔒
```bash
curl -X GET http://localhost:8081/api/user/info \
  -H "Authorization: Bearer {你的token}"
```

### 1.4 更新用户信息 🔒
```bash
curl -X PUT http://localhost:8081/api/user/info \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {你的token}" \
  -d '{
    "nickname": "新昵称",
    "signature": "这是我的个性签名"
  }'
```

## 2️⃣ 衣物模块

### 2.1 获取衣物列表 🔒
```bash
curl -X GET "http://localhost:8081/api/clothing/list?page=1&pageSize=20" \
  -H "Authorization: Bearer {你的token}"
```

**响应示例：**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "list": [
      {
        "id": 1,
        "name": "白色T恤",
        "type": "上衣",
        "color": "白色",
        "season": "春夏"
      }
    ],
    "total": 6,
    "page": 1,
    "pageSize": 20
  }
}
```

### 2.2 获取衣物详情 🔒
```bash
curl -X GET http://localhost:8081/api/clothing/1 \
  -H "Authorization: Bearer {你的token}"
```

### 2.3 添加衣物 🔒
```bash
curl -X POST http://localhost:8081/api/clothing/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {你的token}" \
  -d '{
    "name": "黑色衬衫",
    "type": "上衣",
    "color": "黑色",
    "season": "秋冬",
    "brand": "Uniqlo"
  }'
```

### 2.4 更新衣物 🔒
```bash
curl -X PUT http://localhost:8081/api/clothing/update \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {你的token}" \
  -d '{
    "id": 1,
    "name": "白色T恤（已修改）",
    "color": "白色"
  }'
```

### 2.5 删除衣物 🔒
```bash
curl -X DELETE http://localhost:8081/api/clothing/1 \
  -H "Authorization: Bearer {你的token}"
```

### 2.6 上传衣物图片 🔒
```bash
curl -X POST http://localhost:8081/api/clothing/upload \
  -H "Authorization: Bearer {你的token}" \
  -F "file=@/path/to/image.jpg"
```

### 2.7 获取衣橱统计 🔒
```bash
curl -X GET http://localhost:8081/api/clothing/stats \
  -H "Authorization: Bearer {你的token}"
```

### 2.8 获取最近添加的衣物 🔒
```bash
curl -X GET "http://localhost:8081/api/clothing/recent?limit=5" \
  -H "Authorization: Bearer {你的token}"
```

## 3️⃣ 天气模块

### 3.1 获取当前天气
```bash
curl -X GET "http://localhost:8081/api/weather/current?location=北京"
```

### 3.2 获取天气预报
```bash
curl -X GET "http://localhost:8081/api/weather/forecast?location=北京"
```

## 4️⃣ AI穿搭模块

### 4.1 获取天气穿搭建议 🔒
```bash
curl -X GET "http://localhost:8081/api/outfit/weather-recommend?location=北京" \
  -H "Authorization: Bearer {你的token}"
```

### 4.2 获取AI搭配推荐 🔒
```bash
curl -X POST http://localhost:8081/api/outfit/recommend \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {你的token}" \
  -d '{
    "occasion": "daily",
    "style": "casual"
  }'
```

### 4.3 获取穿搭历史 🔒
```bash
curl -X GET http://localhost:8081/api/outfit/history \
  -H "Authorization: Bearer {你的token}"
```

### 4.4 保存穿搭方案 🔒
```bash
curl -X POST http://localhost:8081/api/outfit/save \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {你的token}" \
  -d '{
    "name": "休闲穿搭",
    "description": "舒适的日常穿搭",
    "occasion": "daily",
    "items": "[1,2,6]"
  }'
```

## 5️⃣ 反馈模块

### 5.1 提交意见反馈
```bash
curl -X POST http://localhost:8081/api/feedback/submit \
  -H "Content-Type: application/json" \
  -d '{
    "content": "建议添加XXX功能",
    "contact": "test@example.com"
  }'
```

## 📊 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 401 | 未授权（token无效或过期） |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

## 🔐 Token使用说明

除了注册、登录和部分天气接口外，所有接口都需要在请求头中携带JWT Token：

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoidGVzdCIsImV4cCI6MTcxMTExNDgwMH0.xxx
```

Token有效期：7天

## 🧪 快速测试脚本

保存为 `test-api.sh`：

```bash
#!/bin/bash

# 1. 登录获取token
TOKEN=$(curl -s -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}' \
  | jq -r '.data.token')

echo "Token: $TOKEN"
echo ""

# 2. 测试获取用户信息
echo "=== 测试获取用户信息 ==="
curl -X GET http://localhost:8081/api/user/info \
  -H "Authorization: Bearer $TOKEN"
echo ""

# 3. 测试获取衣物列表
echo "=== 测试获取衣物列表 ==="
curl -X GET "http://localhost:8081/api/clothing/list?page=1&pageSize=10" \
  -H "Authorization: Bearer $TOKEN"
echo ""

# 4. 测试获取衣橱统计
echo "=== 测试获取衣橱统计 ==="
curl -X GET http://localhost:8081/api/clothing/stats \
  -H "Authorization: Bearer $TOKEN"
```

运行测试：
```bash
chmod +x test-api.sh
./test-api.sh
```
