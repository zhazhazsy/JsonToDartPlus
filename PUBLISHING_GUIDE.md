# 发布插件到 JetBrains Marketplace 完整指南

## 📋 发布前准备清单

### 1. 创建 JetBrains Marketplace 账号

1. 访问 [JetBrains Marketplace](https://plugins.jetbrains.com/)
2. 点击右上角 **Log in** 登录
3. 可以使用以下账号登录：
   - JetBrains Account
   - GitHub
   - Google
   - Twitter

### 2. 获取发布令牌 (Deployment Token)

1. 登录后访问 [My Profile > Tokens](https://plugins.jetbrains.com/account/me/tokens)
2. 点击 **Create New Token**
3. 填写信息：
   - **Name**: `JsonToDartPlus Publish Token`（任意名称）
   - **Scopes**: 勾选 `Plugin Upload` 和 `Plugin Management`
4. 点击 **Generate**
5. **重要**: 立即复制生成的令牌，之后无法再次查看！

### 3. （可选）配置插件签名

插件签名是可选的，但推荐进行签名以增加用户信任。

#### 获取证书链和私钥：

1. 购买代码签名证书（如从 [SSL.com](https://www.ssl.com/)、[DigiCert](https://www.digicert.com/) 等）
2. 或者使用自签名证书（不推荐用于生产环境）

#### 将证书转换为 PEM 格式：

```bash
# 如果使用 PKCS#12 (.pfx/.p12) 格式
openssl pkcs12 -in certificate.pfx -out certificate.pem -nodes

# 提取证书链
openssl pkcs12 -in certificate.pfx -clcerts -nokeys -out cert.pem

# 提取私钥
openssl pkcs12 -in certificate.pfx -nocerts -nodes -out key.pem
```

---

## 🔧 配置项目

### 1. 更新版本信息

已在 `gradle.properties` 中配置：
```properties
pluginVersion = 1.0.0
pluginSinceBuild = 233
pluginUntilBuild = 253.*
```

### 2. 设置环境变量

有两种方式配置发布令牌：

#### 方式 A: 使用环境变量（推荐）

**Windows (PowerShell):**
```powershell
$env:PUBLISH_TOKEN="your_token_here"
$env:CERTIFICATE_CHAIN="-----BEGIN CERTIFICATE-----\n..."
$env:PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\n..."
$env:PRIVATE_KEY_PASSWORD="your_key_password"
```

**Windows (CMD):**
```cmd
set PUBLISH_TOKEN=your_token_here
set CERTIFICATE_CHAIN=-----BEGIN CERTIFICATE-----...
set PRIVATE_KEY=-----BEGIN PRIVATE KEY-----...
set PRIVATE_KEY_PASSWORD=your_key_password
```

**Linux/Mac:**
```bash
export PUBLISH_TOKEN="your_token_here"
export CERTIFICATE_CHAIN="-----BEGIN CERTIFICATE-----\n..."
export PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\n..."
export PRIVATE_KEY_PASSWORD="your_key_password"
```

#### 方式 B: 直接修改 build.gradle.kts（不推荐，有泄露风险）

在 `build.gradle.kts` 的 `publishing` 部分硬编码令牌（**切勿提交到 Git**）：

```kotlin
publishing {
    token = "your_token_here"  // ⚠️ 不要提交到版本控制
    channels = listOf("default")
}
```

### 3. 添加到 .gitignore

确保敏感信息不被提交：

```bash
# 在 .gitignore 中添加
*.pem
*.key
*.pfx
*.p12
local.properties
```

---

## 🚀 发布流程

### 步骤 1: 构建插件

**方式 A: 使用快速构建脚本（推荐）**

```bash
cd D:\projects\JsonToDartPlus
.\build-only.bat
```

**方式 B: 使用 Gradle 命令**

```bash
# 标准构建（会运行 verifyPlugin，耗时较长）
.\gradlew.bat clean buildPlugin

# 或者跳过验证直接构建（更快）
.\gradlew.bat clean buildPlugin --no-configuration-cache -x verifyPlugin
```

构建成功后，插件文件位于：
```
build/distributions/JsonToDartPlus-1.0.0.zip
```

### 关于 verifyPlugin 验证任务

`verifyPlugin` 任务会下载多个版本的 IDE 进行兼容性测试，这可能需要：
- 良好的网络连接
- 10-30 分钟时间
- 大量磁盘空间

**如果验证失败**（通常是因为网络问题无法下载 IDE），你可以：
1. 使用 `-x verifyPlugin` 参数跳过验证
2. 直接手动上传到 Marketplace 网站进行测试

> 💡 **提示**: Marketplace 网站在上传时也会进行基础验证，所以本地验证不是必须的。

### 步骤 2: 本地验证插件

```bash
# 运行插件验证
.\gradlew.bat verifyPlugin
```

检查输出是否有错误或警告。

### 步骤 3: 运行测试

```bash
# 运行所有测试
.\gradlew.bat test

# 运行插件验证测试
.\gradlew.bat runPluginVerification
```

### 步骤 4: 发布插件

#### 方式 A: 使用 Gradle 自动发布（推荐）

```bash
# 确保已设置环境变量
.\gradlew.bat publishPlugin
```

#### 方式 B: 手动上传到 Marketplace

1. 访问 [Create Plugin](https://plugins.jetbrains.com/plugin/createPlugin)
2. 填写插件信息：
   - **Name**: `JsonToDartPlus`
   - **Category**: `Programming Languages` 或 `Tools`
   - **Description**: 复制 README.md 中的插件描述
   - **Summary**: 简短描述（120 字符以内）
   - **License**: MIT
   - **Vendor**: `zhazhazsy`
   - **Website**: `https://github.com/zhazhazsy/JsonToDartPlus`
   - **Bug Tracker**: `https://github.com/zhazhazsy/JsonToDartPlus/issues`
   - **Email**: 你的联系邮箱

3. 上传插件包：
   - 拖拽 `build/distributions/JsonToDartPlus-1.0.0.zip` 到上传区域
   
4. 添加版本信息：
   - **Version**: `1.0.0`
   - **Change notes**: 复制 CHANGELOG.md 中的内容
   - **Release channel**: `default`

5. 选择兼容性：
   - **Minimum version**: IntelliJ IDEA / Android Studio 2023.3 (build 233)
   - **Maximum version**: 2025.3 (build 253.*)

6. 点击 **Upload** 提交审核

### 步骤 5: 等待审核

- JetBrains 团队会在 **1-3 个工作日** 内审核你的插件
- 审核结果会通过邮件通知
- 如果被打回，根据反馈修改后重新提交

### 步骤 6: 发布成功

审核通过后：
- 插件会出现在 JetBrains Marketplace
- 用户可以通过 IDE 的插件管理器搜索安装
- 你会收到发布确认邮件

---

## 📊 发布后管理

### 更新插件

1. 更新 `gradle.properties` 中的版本号（遵循 SemVer）：
   ```properties
   pluginVersion = 1.0.1  # Bug 修复
   # 或
   pluginVersion = 1.1.0  # 新功能
   # 或
   pluginVersion = 2.0.0  # 重大变更
   ```

2. 更新 `CHANGELOG.md`

3. 重新构建并发布：
   ```bash
   .\gradlew.bat clean buildPlugin publishPlugin
   ```

### 查看统计数据

访问 [My Plugins](https://plugins.jetbrains.com/account/me/plugins) 查看：
- 下载量统计
- 用户评价
- 安装数量

### 处理用户反馈

- 及时回复用户评论和问题
- 收集建议改进功能
- 修复报告的 Bug

---

## ⚠️ 常见问题

### Q1: 发布失败提示 "Invalid signature"
**解决方案**: 
- 检查证书链和私钥格式是否正确
- 确保证书未过期
- 验证私钥密码是否正确

### Q2: 插件审核被拒绝
**常见原因**:
- 包含恶意代码或侵犯版权
- 功能与描述不符
- 存在严重 Bug
- 违反 [Marketplace 政策](https://plugins.jetbrains.com/docs/marketplace/legal-agreements.html)

**解决方案**: 根据审核反馈修改后重新提交

### Q3: 如何撤回已发布的插件？
1. 访问插件页面
2. 点击 **Settings**
3. 选择 **Unpublish** 或 **Delete**

### Q4: 插件可以收费吗？
可以，JetBrains Marketplace 支持付费插件。需要在发布时选择价格策略。

---

## 🔗 有用链接

- [官方发布指南](https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html)
- [插件审核标准](https://plugins.jetbrains.com/docs/marketplace/plugin-review.html)
- [Marketplace 政策](https://plugins.jetbrains.com/docs/marketplace/legal-agreements.html)
- [插件统计 API](https://plugins.jetbrains.com/docs/marketplace/statistics.html)
- [开发者论坛](https://plugins.jetbrains.com/discuss)

---

## 📞 需要帮助？

如果在发布过程中遇到问题：
1. 查看 [官方文档](https://plugins.jetbrains.com/docs/intellij/welcome.html)
2. 在 [开发者论坛](https://plugins.jetbrains.com/discuss) 提问
3. 联系 [JetBrains 支持团队](https://plugins.jetbrains.com/support)

祝发布顺利！🎉
