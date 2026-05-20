# 🚀 快速启动指南

## 第一步：导入数据库

### 方式1：使用命令行
```bash
mysql -u root -p < wardrobe_db.sql
```

### 方式2：使用MySQL客户端
1. 打开MySQL客户端（如Navicat、MySQL Workbench）
2. 执行 `wardrobe_db.sql` 文件中的SQL语句

## 第二步：修改配置

打开 `src/main/resources/application.yml`，修改数据库密码：

```yaml
spring:
  datasource:
    username: root
    password: 你的MySQL密码  # 修改这里
```

## 第三步：启动项目

### 方式1：使用Maven命令
```bash
mvn spring-boot:run
```

### 方式2：使用IDE
1. 在IDE中打开项目
2. 找到 `WardrobeApplication.java`
3. 右键 → Run 'WardrobeApplication'

## 第四步：测试接口

### 1. 测试注册接口
```bash
curl -X POST http://localhost:8081/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test2",
    "password": "123456",
    "nickname": "测试用户2"
  }'
```

### 2. 测试登录接口
```bash
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "password": "123456"
  }'
```

### 3. 测试获取用户信息（需要token）
```bash
curl -X GET http://localhost:8081/api/user/info \
  -H "Authorization: Bearer {你的token}"
```

## ✅ 启动成功标志

看到以下信息表示启动成功：

```
====================================
  智能衣柜管理系统启动成功！
  接口地址：http://localhost:8081/api
====================================
```

## 🔍 常见问题

### Q1: 端口8081被占用
修改 `application.yml` 中的端口号：
```yaml
server:
  port: 8082  # 改成其他端口
```

### Q2: 数据库连接失败
检查：
1. MySQL是否启动
2. 数据库名称是否正确（wardrobe_db）
3. 用户名密码是否正确
4. MySQL版本是否为8.0+

### Q3: Maven依赖下载慢
在 `pom.xml` 中添加阿里云镜像：
```xml
<repositories>
    <repository>
        <id>aliyun</id>
        <url>https://maven.aliyun.com/repository/public</url>
    </repository>
</repositories>
```

## 📱 前端配置

前端的 `utils/request.js` 已配置后端地址：
```javascript
const BASE_URL = 'http://localhost:8081'
```

确保后端服务启动后，前端即可正常调用接口。
