# 智能衣柜管理系统 - 后端服务

基于 Spring Boot + MyBatis-Plus 开发的智能衣柜管理后端服务。

## 📋 项目简介

这是一个为智能衣柜管理应用提供的后端API服务，实现了用户管理、衣物管理、AI识别推荐等功能。

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 数据库配置

1. 创建数据库：
```bash
mysql -u root -p < wardrobe_db.sql
```

2. 修改 `src/main/resources/application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/wardrobe_db
    username: root
    password: 你的密码
```

### 启动项目

```bash
# 进入项目目录
cd wardrobe-backend

# 使用Maven编译运行
mvn spring-boot:run
```

或者在IDE中直接运行 `WardrobeApplication.java`

启动成功后，访问：`http://localhost:8081/api`

## 📡 API接口文档

### 用户模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户注册 | POST | /api/user/register | 注册新用户 |
| 用户登录 | POST | /api/user/login | 用户登录获取token |
| 获取用户信息 | GET | /api/user/info | 获取当前用户信息 |
| 更新用户信息 | PUT | /api/user/info | 更新用户信息 |
| 修改密码 | PUT | /api/user/password | 修改密码 |

### 衣物模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取衣物列表 | GET | /api/clothing/list | 分页获取衣物列表 |
| 获取衣物详情 | GET | /api/clothing/{id} | 获取单件衣物详情 |
| 添加衣物 | POST | /api/clothing/add | 添加新衣物 |
| 更新衣物 | PUT | /api/clothing/update | 更新衣物信息 |
| 删除衣物 | DELETE | /api/clothing/{id} | 删除衣物 |
| 上传图片 | POST | /api/clothing/upload | 上传衣物图片 |
| 衣橱统计 | GET | /api/clothing/stats | 获取衣橱统计数据 |
| 最近添加 | GET | /api/clothing/recent | 获取最近添加的衣物 |
| AI识别 | POST | /api/clothing/ai-recognize | AI识别衣物（开发中） |

## 🔐 认证说明

除登录和注册接口外，所有接口都需要在请求头中携带JWT Token：

```
Authorization: Bearer {token}
```

## 📁 项目结构

```
wardrobe-backend/
├── src/
│   ├── main/
│   │   ├── java/com/wardrobe/
│   │   │   ├── WardrobeApplication.java  # 启动类
│   │   │   ├── config/                   # 配置类
│   │   │   ├── controller/              # 控制器
│   │   │   ├── service/                 # 业务层
│   │   │   ├── mapper/                  # 数据访问层
│   │   │   ├── entity/                  # 实体类
│   │   │   ├── common/                  # 公共类
│   │   │   ├── utils/                   # 工具类
│   │   │   └── interceptor/             # 拦截器
│   │   └── resources/
│   │       ├── application.yml          # 配置文件
│   │       └── mapper/                  # MyBatis映射文件
│   └── upload/                          # 文件上传目录
├── pom.xml                              # Maven配置
└── wardrobe_db.sql                      # 数据库脚本
```

## ⚙️ 技术栈

- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis-Plus 3.5.3
- **数据库**: MySQL 8.0
- **JWT**: jjwt 0.11.5
- **工具**: Hutool 5.8.18
- **JSON**: FastJSON 2.0.25

## 📝 测试账号

- 用户名: `test`
- 密码: `123456`

## 🔧 配置说明

### JWT配置

```yaml
jwt:
  secret: wardrobeSecretKey2024VeryLongSecretKeyForJwtToken
  expiration: 604800000  # 7天
```

### 文件上传配置

```yaml
file:
  upload:
    path: D:/IDeaProject/wardrobe-backend/upload/
```

## 📄 License

MIT License
