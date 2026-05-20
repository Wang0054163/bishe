# 📱 微信小程序启动指南

## 前置条件

### ✅ 1. 后端服务已启动
```bash
# 确认后端正在运行
curl http://localhost:8081/api/user/login
```

### ✅ 2. 微信开发者工具已安装
- 下载地址：https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html
- 安装后登录微信账号

## 启动步骤

### 1️⃣ 打开项目
1. 启动微信开发者工具
2. 点击 "+" 或 "导入项目"
3. 填写项目信息：
   - **项目目录**：`d:\IDeaProject\wardrobe-app`
   - **AppID**：使用测试号或填入你的小程序AppID
   - **项目名称**：智能衣橱
   - **开发模式**：小程序
4. 点击"导入"

### 2️⃣ 配置项目设置（重要！）

**关闭域名校验**（开发阶段必须关闭）：
1. 点击右上角 "详情"
2. 找到 "本地设置"
3. ✅ 勾选 **"不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书"**

### 3️⃣ 真机调试（可选）

如果在真机上测试：
1. 确保手机和电脑在**同一个WiFi网络**
2. 点击工具栏的 "真机调试"
3. 用微信扫描二维码
4. 允许小程序调试权限

**注意**：真机调试会使用局域网IP访问后端

### 4️⃣ 编译运行

1. 点击工具栏的 "编译" 按钮
2. 等待编译完成
3. 模拟器中会显示小程序界面

## 测试登录功能

### 在开发者工具中测试：

1. **进入登录页面**
   - 编译后会自动进入登录页
   - 或手动点击左侧页面 "pages/login/login"

2. **输入测试账号**
   - 手机号/邮箱：`test`
   - 密码：`123456`

3. **点击登录按钮**
   - 查看控制台输出（Console标签）
   - 应该看到 "登录成功" 提示

### 预期结果：

✅ **成功**：
```
登录成功
// 控制台显示：
{code: 200, msg: "登录成功", data: {...}}
// 自动跳转到首页
```

❌ **失败 - 常见错误**：

**错误1：request:fail**
```
解决方案：
1. 检查后端是否启动（http://localhost:8081）
2. 确认关闭了域名校验
3. 查看Console中的完整错误信息
```

**错误2：密码错误**
```
解决方案：
1. 确认账号是 test（不是其他）
2. 确认密码是 123456（不是其他）
3. 检查数据库中是否有测试数据
```

**错误3：网络连接失败（真机）**
```
解决方案：
1. 确认手机和电脑在同一WiFi
2. 修改 utils/config.js 中的IP地址
3. 查看IP命令：ipconfig (Windows) 或 ifconfig (Mac)
```

## 查看调试信息

### 1. Console控制台
- 查看所有console.log输出
- 查看网络请求结果
- 查看错误信息

### 2. Network网络面板
- 查看所有API请求
- 查看请求参数
- 查看响应数据
- 查看请求状态（200/401/500等）

### 3. Storage存储
- 查看本地存储的数据
- 登录后应该有：
  - `token`: JWT令牌
  - `userInfo`: 用户信息

## 修改后端地址（如果需要）

如果你的后端不是运行在 `localhost:8081`，修改配置：

**文件**：`utils/config.js`

```javascript
// 开发者工具环境
if (systemInfo.platform === 'devtools') {
	return 'http://localhost:8081'  // 或你的实际地址
}

// 真机环境
return 'http://10.63.29.10:8081'  // 修改为你的电脑IP
```

## 项目结构说明

```
wardrobe-app/
├── pages/
│   ├── login/           # 登录页面 ✅
│   ├── register/        # 注册页面
│   ├── index/           # 首页
│   └── wardrobe/        # 衣橱管理
├── api/
│   └── index.js         # API接口定义
├── utils/
│   ├── request.js       # HTTP请求封装
│   └── config.js        # 环境配置 🆕
├── manifest.json        # 应用配置
└── pages.json           # 页面路由
```

## 常见问题

### Q1: 提示"不校验合法域名"要关闭吗？
**A**: 开发阶段**必须关闭**（不勾选），否则无法请求本地接口。

### Q2: 真机调试能访问localhost吗？
**A**: 不能！真机必须使用局域网IP，已自动配置为 `10.63.29.10:8081`

### Q3: 登录后没跳转？
**A**:
1. 检查 `pages.json` 中是否配置了首页路径
2. 检查控制台是否有错误
3. 检查 token 是否正确保存

### Q4: 显示"登录已过期"？
**A**:
1. Token有效期7天，测试阶段应该不会过期
2. 清除Storage重新登录
3. 检查后端JWT配置

### Q5: 怎么查看完整的错误信息？
**A**:
1. 点击开发者工具的 "调试器"
2. 点击 "Console" 标签
3. 查看红色的错误信息
4. 点击 "Network" 标签，找到失败的请求，查看详细信息

## 调试技巧

### 添加调试日志
```javascript
// 在 login.vue 中
console.log('登录参数：', this.form)
console.log('响应结果：', res)
```

### 查看网络请求
```
1. Network → 点击登录请求
2. 查看 Headers：
   - Request URL: http://localhost:8081/api/user/login
   - Request Method: POST
   - Request Payload: {username: "test", password: "123456"}
3. 查看 Response：
   - 应该返回: {code: 200, msg: "登录成功", data: {...}}
```

### 测试接口是否正常
```bash
# 在命令行测试后端接口
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'
```

## 下一步

登录成功后：
1. ✅ 测试衣物列表功能
2. ✅ 测试添加衣物
3. ✅ 测试AI穿搭建议
4. ✅ 测试天气穿搭

## 需要帮助？

如果还有问题：
1. 截图错误信息（Console和Network）
2. 说明是在开发者工具还是真机
3. 说明你做了什么操作
4. 提供后端服务的启动状态

---

**祝调试顺利！** 🚀
