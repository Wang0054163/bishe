# 智能衣柜管理系统 - 项目总览

## 📦 项目结构

```
wardrobe-app/                    # 前端项目（uni-app）
├── api/                         # API接口定义
├── pages/                       # 页面文件
│   ├── index/                   # 首页
│   ├── wardrobe/                # 我的衣橱
│   ├── outfit/                  # AI穿搭
│   ├── my/                      # 个人中心
│   ├── login/                   # 登录页
│   ├── register/                # 注册页
│   ├── clothing-detail/         # 衣物详情
│   ├── add-clothing/            # 添加衣物
│   └── weather/                 # 天气穿搭
├── utils/                       # 工具类
├── common/                      # 公共资源
└── manifest.json                # 应用配置

wardrobe-backend/                # 后端项目（Spring Boot）
├── src/main/java/com/wardrobe/
│   ├���─ WardrobeApplication.java # 启动类
│   ├── config/                  # 配置类
│   │   ├── WebConfig.java       # Web配置（CORS、拦截器）
│   │   └── MyBatisPlusConfig.java # MyBatis-Plus配置
│   ├── controller/              # 控制器层
│   │   ├── UserController.java  # 用户控制器
│   │   └── ClothingController.java # 衣物控制器
│   ├── service/                 # 业务层
│   │   ├── UserService.java
│   │   └── ClothingService.java
│   ├── mapper/                  # 数据访问层
│   │   ├── UserMapper.java
│   │   └── ClothingMapper.java
│   ├── entity/                  # 实体类
│   │   ├── User.java
│   │   ├── Clothing.java
│   │   └── Outfit.java
│   ├── common/                  # 公共类
│   │   └── Result.java          # 统一返回结果
│   ├── utils/                   # 工具类
│   │   └── JwtUtil.java         # JWT工具
│   └── interceptor/             # 拦截器
│       └── JwtInterceptor.java  # JWT拦截器
├── src/main/resources/
│   ├── application.yml          # 配置文件
│   └── mapper/                  # MyBatis映射文件
├── upload/                      # 文件上传目录
├── pom.xml                      # Maven配置
├── wardrobe_db.sql              # 数据库脚本
├── README.md                    # 项目文档
└── QUICKSTART.md                # 快速启动指南
```

## 🎯 核心功能

### 1. 用户管理模块
- ✅ 用户注册（手机号/邮箱）
- ✅ 用户登录（JWT认证）
- ✅ 获取用户信息
- ✅ 更新用户信息
- ✅ 修改密码

### 2. 衣物管理模块
- ✅ 添加衣物
- ✅ 查看衣物列表（分页）
- ✅ 查看衣物详情
- ✅ 更新衣物信息
- ✅ 删除衣物
- ✅ 上传衣物图片
- ✅ 衣橱统计
- 🔲 AI自动识别分类（开发中）

### 3. AI穿搭推荐模块
- 🔲 天气穿搭建议
- 🔲 AI搭配推荐
- 🔲 穿搭历史记录

## 🔄 前后端交互流程

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│             │         │             │         │             │
│  前端uni-app│ ───────>│  后端API    │ ───────>│  MySQL数据库 │
│             │ <───────│  (8081端口) │ <───────│             │
└─────────────┘         └─────────────┘         └─────────────┘

1. 前端发送请求 → 后端Controller
2. Controller → Service处理业务逻辑
3. Service → Mapper访问数据库
4. 数据库返回数据 → Service → Controller
5. Controller返回JSON → 前端
```

## 📡 API接口列表

### 用户相关

| 功能 | 方法 | 路径 | 是否需要token |
|------|------|------|--------------|
| 注册 | POST | /api/user/register | ❌ |
| 登录 | POST | /api/user/login | ❌ |
| 获取用户信息 | GET | /api/user/info | ✅ |
| 更新用户信息 | PUT | /api/user/info | ✅ |
| 修改密码 | PUT | /api/user/password | ✅ |

### 衣物相关

| 功能 | 方法 | 路径 | 是否需要token |
|------|------|------|--------------|
| 获取衣物列表 | GET | /api/clothing/list | ✅ |
| 获取衣物详情 | GET | /api/clothing/{id} | ✅ |
| 添加衣物 | POST | /api/clothing/add | ✅ |
| 更新衣物 | PUT | /api/clothing/update | ✅ |
| 删除衣物 | DELETE | /api/clothing/{id} | ✅ |
| 上传图片 | POST | /api/clothing/upload | ✅ |
| 衣橱统计 | GET | /api/clothing/stats | ✅ |
| 最近添加 | GET | /api/clothing/recent | ✅ |

## 🔐 认证机制

使用JWT（JSON Web Token）进行身份认证：

1. **登录流程**
   ```
   用户登录 → 验证用户名密码 → 生成JWT Token → 返回给前端
   ```

2. **Token使用**
   ```
   前端请求 → 携带Token → 后端拦截器验证 → 放行/拒绝
   ```

3. **Token格式**
   ```
   Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
   ```

## 📊 数据库设计

### user表（用户表）
- id: 用户ID（主键）
- username: 用户名（唯一）
- password: 密码（MD5加密）
- nickname: 昵称
- phone: 手机号
- avatar: 头像URL
- create_time: 创建时间
- update_time: 更新时间
- deleted: 逻辑删除标记

### clothing表（衣物表）
- id: 衣物ID（主键）
- user_id: 所属用户ID
- name: 衣物名称
- type: 类型（上衣、裤子、鞋子等）
- image_url: 图片URL
- color: 颜色
- season: 季节
- brand: 品牌
- price: 价格
- tags: 标签（JSON）
- description: 描述
- create_time: 创建时间
- update_time: 更新时间
- deleted: 逻辑删除标记

### outfit表（穿搭方案表）
- id: 穿搭ID（主键）
- user_id: 所属用户ID
- name: 穿搭名称
- description: 描述
- occasion: 场合
- items: 衣物ID列表（JSON）
- reason: AI推荐理由
- create_time: 创建时间
- update_time: 更新时间
- deleted: 逻辑删除标记

## 🚀 部署说明

### 开发环境
- 前端：HBuilderX → 运行到浏览器
- 后端：IDE中运行 `WardrobeApplication`

### 生产环境
- 前端：打包成小程序/H5
- 后端：打包成JAR部署到服务器

```bash
# 后端打包
mvn clean package

# 运行JAR
java -jar wardrobe-backend-1.0.0.jar
```

## 🛠️ 技术栈

### 前端
- **框架**: uni-app
- **UI**: 自定义组件
- **HTTP**: uni.request封装

### 后端
- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis-Plus 3.5.3
- **数据库**: MySQL 8.0
- **认证**: JWT
- **工具**: Hutool

## 📝 待开发功能

1. **AI识别功能**
   - 集成图像识别API
   - 自动识别衣物类型、颜色、材质

2. **天气穿搭**
   - 接入和风天气API
   - 根据天气推荐穿搭

3. **智能推荐**
   - 基于用户偏好推荐
   - 场景化穿搭推荐

4. **社交功能**
   - 分享穿搭方案
   - 评论和点赞

## 📞 联系方式

- 项目地址：`d:\IDeaProject\wardrobe-app`
- 后端地址：`d:\IDeaProject\wardrobe-backend`
- API文档：见后端README.md

---

**祝您开发愉快！** 🎉
