# 智能衣柜管理系统 (Smart Wardrobe Management System)

本项目是一套完整的**智能衣柜管理系统**，专为毕业设计开发。系统采用前后端分离架构，包含基于 **uni-app** 开发的微信小程序前端和基于 **Spring Boot + MyBatis-Plus** 开发的后端服务，并集成了**阿里通义千问 (Qwen) AI 大模型**进行智能穿搭推荐，以及**高德地图 API** 与**和风天气 API** 实现定位和实时天气穿搭建议。

---

## 📂 项目结构

```text
毕业设计/
├── wardrobe-app/                  # 前端项目（uni-app 微信小程序）
│   ├── api/                       # 封装的 API 接口定义
│   ├── common/                    # 公共静态资源与样式
│   ├── pages/                     # 小程序页面目录
│   │   ├── index/                 # 首页（天气指数、穿搭快捷入口、最近添加）
│   │   ├── wardrobe/              # 我的衣橱（衣物列表、分类筛选）
│   │   ├── outfit/                # AI 穿搭推荐（AI 生成个性化穿搭方案）
│   │   ├── my/                    # 个人中心（基本信息修改、密码修改）
│   │   ├── login/                 # 用户登录
│   │   ├── register/              # 用户注册
│   │   ├── clothing-detail/       # 衣物详情与编辑
│   │   ├── add-clothing/          # 添加衣物（支持拍照/相册上传）
│   │   └── weather/               # 详细天气穿搭指南
│   ├── utils/                     # 各种工具类（request封装、全局配置）
│   ├── manifest.json              # uni-app 应用配置（AppID、小程序设置）
│   └── pages.json                 # 页面路由与窗口样式配置
│
└── wardrobe-backend/              # 后端项目（Spring Boot 服务端）
    ├── src/main/java/com/wardrobe/
    │   ├── WardrobeApplication.java # Spring Boot 启动类
    │   ├── config/                # 全局配置类（跨域 CORS、MyBatis-Plus、Web拦截器）
    │   ├── controller/            # 控制器层（HTTP 接口入口）
    │   ├── entity/                # 数据实体类（User, Clothing, Outfit）
    │   ├── mapper/                # MyBatis 映射接口
    │   ├── service/               # 业务逻辑层接口及实现（UserService, ClothingService）
    │   └── interceptor/           # JWT 登录拦截校验
    ├── src/main/resources/
    │   ├── application.yml        # 主配置文件（开发/生产配置，包含 API Key 占位符）
    │   └── mapper/                # MyBatis XML 映射文件
    ├── wardrobe_db.sql            # 数据库结构与初始化数据脚本
    └── pom.xml                    # Maven 依赖配置文件
```

---

## 🛠️ 技术栈

### 前端 (Frontend)
- **开发框架**：[uni-app](https://uniapp.dcloud.net.cn/) (基于 Vue.js)
- **开发工具**：HBuilderX & 微信开发者工具
- **运行环境**：微信小程序环境 / H5 浏览器
- **接口请求**：基于 `uni.request` 封装的全局请求工具（带 JWT Token 拦截）

### 后端 (Backend)
- **核心框架**：Spring Boot 2.7.18
- **持久层框架**：MyBatis-Plus 3.5.3
- **数据库**：MySQL 8.0
- **数据库连接池**：HikariCP
- **安全认证**：JWT (JSON Web Token)
- **第三方集成**：
  - **AI 穿搭大模型**：阿里云百炼 (通义千问 `qwen-turbo`)
  - **定位服务**：高德地图 API
  - **天气服务**：和风天气 API
- **开发工具**：IntelliJ IDEA / VS Code + Maven

---

## 🎯 核心功能

1. **用户管理**
   - 注册与登录（密码采用 MD5 加密存储）。
   - 基于 JWT 的无状态身份认证（Token 有效期 7 天）。
   - 个人信息修改（昵称、手机号、头像等）与密码安全修改。

2. **智能衣橱管理**
   - **衣物录入**：支持上传衣物图片，填写名称、类型（上衣、下装、鞋子、配饰等）、颜色、适用季节、品牌、价格等信息。
   - **分类浏览与搜索**：支持按季节、类型等条件筛选衣物，支持分页加载。
   - **数据统计**：可视化展示衣橱内各类衣物的数量、总价值和季节分布。

3. **实时天气穿搭**
   - 获取用户当前地理位置，实时查询当地天气状况（温度、天气现象、风力等）。
   - 根据当前温度和天气，结合算法给出今日穿搭指数和出行建议。

4. **AI 智能穿搭推荐**
   - 结合用户的地理位置、实时天气以及衣橱中现有的衣物，通过通义千问 API 自动为用户生成今日最佳穿搭方案。
   - 提供专业的 AI 推荐理由，真正实现“因地制宜，因时制宜”的智能化生活体验。

---

## 🚀 快速启动指南

### 1. 数据库配置
1. 打开 MySQL 客户端，创建一个名为 `wardrobe_db` 的数据库：
   ```sql
   CREATE DATABASE wardrobe_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
   ```
2. 导入项目根目录 `wardrobe-backend/` 下的 [wardrobe_db.sql](file:///c:/Users/SGYJ/Desktop/毕业设计/毕业设计/wardrobe-backend/wardrobe_db.sql) 数据库脚本。

### 2. 后端服务配置与运行
1. 用 IDEA/Eclipse/VS Code 导入 `wardrobe-backend` 后端项目。
2. 复制 `src/main/resources/application.yml` 并在本地重命名为 `application-dev.yml`（已加入 `.gitignore`）。
3. 修改 `application-dev.yml` 中的配置项：
   - 数据库连接（`url`, `username`, `password`）。
   - 文件上传本地保存路径（`file.upload.path`）。
   - **配置三方 API Key**（若未配置，AI 推荐和天气功能可能会不可用）：
     - 通义千问 `ai.api-key`
     - 和风天气 `weather.api-key`
     - 高德地图 `amap.api-key`
4. 运行 `WardrobeApplication.java` 启动后端服务。默认端口为 `8081`。

### 3. 前端小程序配置与运行
1. 下载并安装 [HBuilderX](https://www.dcloud.io/hbuilderx.html) 以及 [微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)。
2. 在 HBuilderX 中导入 `wardrobe-app` 文件夹。
3. 打开 `wardrobe-app/utils/config.js` 配置后端接口 API 地址：
   - 模拟器开发：`http://localhost:8081`
   - 真机调试：修改为电脑在局域网中的 IP 地址（如 `http://192.168.1.X:8081`）。
4. 在 HBuilderX 中点击 `运行` -> `运行到小程序模拟器` -> `微信开发者工具`。
5. 在自动打开的微信开发者工具中：
   - **重要**：点击右上角 `详情` -> `本地设置` -> 勾选 **“不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书”**。
6. 开始使用和测试小程序！（测试账号：`test`，密码：`123456`）。

---

## 🔒 安全声明

- 本项目提交至 GitHub 仓库时，已将 `application.yml` 中包含的敏感 API 密钥替换为占位符。请勿将包含真实密钥的配置文件上传到公共版本控制系统。
- 本地开发建议使用 `application-dev.yml` 管理本地凭证。
