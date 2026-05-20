# ✅ 启动检查清单

## 启动前检查

### 1. 环境检查
- [ ] JDK 17+ 已安装
  ```bash
  java -version
  ```
- [ ] Maven 3.6+ 已安装
  ```bash
  mvn -version
  ```
- [ ] MySQL 8.0+ 已安装并启动
  ```bash
  mysql --version
  ```

### 2. 数据库配置
- [ ] 已导入数据库脚本
  ```bash
  cd /d/IDeaProject/wardrobe-backend
  mysql -u root -p < wardrobe_db.sql
  ```
- [ ] 数据库连接配置已修改
  - 文件: `src/main/resources/application.yml`
  - 检查: 第28行 `password: 你的密码`

### 3. 目录检查
- [ ] 文件上传目录已创建
  ```bash
  mkdir -p /d/IDeaProject/wardrobe-backend/upload
  ```

## 启动步骤

### 方式1: Maven命令启动
```bash
cd /d/IDeaProject/wardrobe-backend
mvn spring-boot:run
```

### 方式2: IDE启动
1. 用IDE（IntelliJ IDEA / Eclipse）打开项目
2. 找到 `src/main/java/com/wardrobe/WardrobeApplication.java`
3. 右键 → Run 'WardrobeApplication'

## 启动成功标志

看到以下输出表示启动成功：

```
====================================
  智能衣柜管理系统启动成功！
  接口地址：http://localhost:8081/api
====================================
```

## 验证服务是否正常

### 1. 测试登录接口
```bash
curl -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'
```

**期望响应：**
```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userInfo": {...}
  }
}
```

### 2. 测试获取用户信息
```bash
# 先获取token
TOKEN=$(curl -s -X POST http://localhost:8081/api/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}' \
  | grep -o '"token":"[^"]*"' \
  | cut -d'"' -f4)

# 测试接口
curl -X GET http://localhost:8081/api/user/info \
  -H "Authorization: Bearer $TOKEN"
```

### 3. 测试获取衣物列表
```bash
curl -X GET "http://localhost:8081/api/clothing/list?page=1&pageSize=10" \
  -H "Authorization: Bearer $TOKEN"
```

## 常见问题排查

### 问题1: 端口被占用
**错误信息：** `Web server failed to start. Port 8081 was already in use.`

**解决方案：**
```bash
# Windows
netstat -ano | findstr :8081
taskkill /F /PID {进程ID}

# 或修改端口为8082
# 编辑 application.yml
server:
  port: 8082
```

### 问题2: 数据库连接失败
**错误信息：** `Communications link failure`

**解决方案：**
1. 检查MySQL是否启动
   ```bash
   # Windows
   net start MySQL80
   ```
2. 检查数据库是否创建
   ```bash
   mysql -u root -p
   SHOW DATABASES;
   # 应该能看到 wardrobe_db
   ```
3. 检查用户名密码是否正确
   ```yaml
   # application.yml
   spring:
     datasource:
       username: root
       password: 你的实际密码
   ```

### 问题3: Maven依赖下载慢
**解决方案：**
配置阿里云Maven镜像，编辑 `~/.m2/settings.xml`：

```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <name>Aliyun Maven</name>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

### 问题4: Java版本不匹配
**错误信息：** `Unsupported class file major version 61`

**解决方案：**
- 确保使用 JDK 17+
- 修改 `JAVA_HOME` 环境变量
- 或在IDE中配置Project SDK为JDK 17

## 前后端联调

### 1. 确认后端已启动
访问: `http://localhost:8081/api/user/login`
应该能看到405错误（Method Not Allowed），说明服务已启动

### 2. 前端配置检查
文件: `d:\IDeaProject\wardrobe-app\utils\request.js`
```javascript
const BASE_URL = 'http://localhost:8081'  // 确认端口一致
```

### 3. 测试前后端联调
1. 启动后端服务（8081端口）
2. 启动前端项目（HBuilderX）
3. 前端登录页面输入:
   - 用户名: `test`
   - 密码: `123456`
4. 观察浏览器控制台，应该能看到登录成功

## 下一步

启动成功后，可以：
1. ✅ 使用Postman测试所有API（参考 `API_TEST.md`）
2. ✅ 启动前端项目进行联调
3. ✅ 实现图片上传功能
4. ✅ 接入AI识别API
5. ✅ 接入天气API

## 需要帮助？

如果遇到问题，请提供：
1. 完整的错误信息
2. `application.yml` 配置（隐藏密码）
3. 启动日志的最后20行

---

**祝启动顺利！** 🚀
