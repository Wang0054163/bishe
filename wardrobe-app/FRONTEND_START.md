# 🎨 前端启动指南

## 前置条件

### 1. 后端服务已启动
✅ 后端服务应运行在 `http://localhost:8081`

验证后端是否正常：
```bash
curl http://localhost:8081/api/user/login
# 应返回405错误（Method Not Allowed），说明服务正常
```

### 2. 安装HBuilderX
- 下载地址：https://www.dcloud.io/hbuilderx.html
- 建议下载"标准版"
- 安装后打开HBuilderX

## 启动步骤

### 方式1：HBuilderX运行到浏览器（推荐）

1. **打开项目**
   - HBuilderX → 文件 → 打开目录
   - 选择 `d:\IDeaProject\wardrobe-app`

2. **运行到浏览器**
   - 点击菜单：运行 → 运行到浏览器 → Chrome
   - 或者按快捷键：`Ctrl + R`

3. **查看应用**
   - 浏览器会自动打开 `http://localhost:8080`
   - 应用界面应该正常显示

### 方式2：HBuilderX运行到微信开发者工具

1. **打开项目**
   - 同上

2. **运行到小程序**
   - 点击菜单：运行 → 运行到小程序模拟器 → 微信开发者工具
   - 或按快捷键：`Ctrl + Shift + W`

3. **查看应用**
   - 微信开发者工具会自动打开
   - 可以在模拟器中测试

### 方式3：命令行启动（使用npm）

1. **安装依赖**
   ```bash
   cd /d/IDeaProject/wardrobe-app
   npm install
   ```

2. **启动开发服务器**
   ```bash
   npm run dev:h5
   ```

3. **访问应用**
   - 打开浏览器访问：`http://localhost:8080`

## 测试前后端联调

### 1. 测试登录功能

**操作步骤：**
1. 启动应用后，进入登录页面
2. 输入测试账号：
   - 用户名：`test`
   - 密码：`123456`
3. 点击"登录"按钮

**预期结果：**
- ✅ 登录成功提示
- ✅ 跳转到首页
- ✅ 显示用户信息

**如果不成功：**
- 检查后端服务是否启动（http://localhost:8081）
- 打开浏览器开发者工具（F12）查看Console和Network

### 2. 测试衣物列表

**操作步骤：**
1. 登录成功后，进入"我的衣橱"页面
2. 查看衣物列表

**预期结果：**
- ✅ 显示6件测试衣物
- ✅ 可以看到衣物名称、类型、颜色等信息

**测试数据：**
1. 白色T恤 - 上衣 - 白色 - 春夏
2. 蓝色牛仔裤 - 裤子 - 蓝色 - 四季
3. 黑色运动鞋 - 鞋子 - 黑色 - 四季
4. 灰色卫衣 - 上衣 - 灰色 - 秋冬
5. 卡其色休闲裤 - 裤子 - 卡其色 - 四季
6. 白色帆布鞋 - 鞋子 - 白色 - 春夏

### 3. 测试其他功能

**添加衣物：**
- 点击"添加衣物"按钮
- 填写衣物信息
- 保存后查看列表

**AI穿搭建议：**
- 进入"穿搭建议"页面
- 查看系统推荐的穿搭方案

**天气穿搭：**
- 进入"天气穿搭"页面
- 查看根据天气推荐的穿搭

## 常见问题排查

### 问题1：网络连接失败

**错误提示：** "网络连接失败" 或 "request:fail"

**解决方案：**

1. **检查后端服务**
   ```bash
   # 在Git Bash或命令行中执行
   curl http://localhost:8081/api/user/login
   ```
   - 如果无法连接，说明后端未启动，先启动后端

2. **检查BASE_URL配置**
   - 文件：`d:\IDeaProject\wardrobe-app\utils\request.js`
   - 确认第7行：`const BASE_URL = 'http://localhost:8081'`

3. **检查浏览器控制台**
   - 按F12打开开发者工具
   - 查看Console标签页的错误信息
   - 查看Network标签页的请求状态

### 问题2：CORS跨域错误

**错误提示：** "Access-Control-Allow-Origin"

**解决方案：**

1. **确认后端CORS配置已生效**
   - 后端 `WebConfig.java` 应该已经配置了CORS
   - 重启后端服务

2. **如果是H5端，可以配置代理**
   - 文件：`manifest.json`
   - 第63-75行已配置代理，应该能正常工作

### 问题3：登录失败

**错误提示：** "用户名或密码错误"

**解决方案：**

1. **确认测试账号存在**
   ```bash
   mysql -u root -p123456 -e "USE wardrobe_db; SELECT * FROM user WHERE username='test';"
   ```

2. **密码应该是：123456**
   - 数据库中存储的是MD5加密后的密码

### 问题4：401 Unauthorized

**错误提示：** "登录已过期，请重新登录"

**解决方案：**

1. **清除缓存重新登录**
   - 在浏览器控制台执行：
   ```javascript
   localStorage.clear()
   sessionStorage.clear()
   ```

2. **检查Token是否正常保存**
   - 登录后查看Storage中是否有token

## 开发调试技巧

### 1. 查看API请求

**浏览器（F12）：**
- Network标签页 → 查看所有API请求
- 点击具体请求 → 查看请求头、响应数据

**微信小程序：**
- 微信开发者工具 → Network标签页
- 可以查看完整的请求和响应

### 2. 查看错误日志

**前端错误：**
- 浏览器Console标签页
- 查看红色的错误信息

**后端错误：**
- 查看运行后端的终端窗口
- 应该能看到完整的错误堆栈

### 3. 调试API接口

**使用curl测试：**
```bash
# 登录
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'

# 获取衣物列表（需要先获取token）
curl -X GET "http://localhost:8081/api/clothing/list?page=1&pageSize=10" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**使用Postman测试：**
1. 导入API_TEST.md中的接口
2. 设置环境变量：`BASE_URL = http://localhost:8081`
3. 逐个测试接口

## 项目结构说明

```
wardrobe-app/
├── api/              # API接口定义
│   └── index.js      # 所有API接口
├── utils/            # 工具函数
│   └── request.js    # HTTP请求封装
├── pages/            # 页面
│   ├── login/        # 登录页
│   ├── index/        # 首页
│   └── wardrobe/     # 衣橱管理
├── static/           # 静态资源
├── App.vue           # 应用配置
├── main.js           # 入口文件
├── manifest.json     # 应用配置
└── pages.json        # 页面路由配置
```

## 下一步开发建议

1. ✅ **测试基础功能**
   - 登录、注册
   - 衣物CRUD
   - 穿搭推荐

2. 📸 **实现图片上传**
   - 衣物图片上传功能
   - 头像上传功能

3. 🤖 **接入AI识别**
   - 集成百度AI/腾讯云AI
   - 实现衣物自动识别

4. 🌤️ **接入天气API**
   - 和风天气API
   - 根据天气推荐穿搭

5. 💾 **数据持久化**
   - 优化数据库查询
   - 添加缓存机制

## 需要帮助？

如果遇到问题，请提供：
1. 完整的错误截图
2. 浏览器Console的错误信息
3. Network标签页的请求详情
4. 后端服务器的日志输出

---

**祝开发顺利！** 🚀
