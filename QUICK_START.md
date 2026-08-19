# 🚀 JsonToDartPlus 快速发布指南

## 最简单的发布方式（3 步）

### 第 1 步：获取发布令牌

1. 访问 https://plugins.jetbrains.com/account/me/tokens
2. 登录 JetBrains 账号
3. 点击 **Create New Token**
4. 勾选权限：`Plugin Upload` 和 `Plugin Management`
5. 点击 **Generate**
6. **立即复制令牌**（只显示一次！）

### 第 2 步：设置环境变量并运行发布脚本

**Windows PowerShell:**
```powershell
$env:PUBLISH_TOKEN="你的令牌"
.\quick-publish.bat
```

**Windows CMD:**
```cmd
set PUBLISH_TOKEN=你的令牌
quick-publish.bat
```

就这么简单！脚本会自动：
1. 清理旧构建
2. 构建新插件
3. 发布到 Marketplace

### 第 3 步：等待审核

- 提交后会在 [My Plugins](https://plugins.jetbrains.com/account/me/plugins) 看到插件
- 审核时间：1-3 个工作日
- 审核结果通过邮件通知

---

## 🔧 其他方式

### 只构建不发布

如果你想先测试插件包：

```bash
.\build-only.bat
```

生成的插件包位置：
```
build/distributions/JsonToDartPlus-1.0.0.zip
```

### 手动上传到网站

如果 Gradle 发布失败，可以手动上传：

1. 访问 https://plugins.jetbrains.com/plugin/createPlugin
2. 填写插件信息（见下方模板）
3. 上传 `build/distributions/JsonToDartPlus-1.0.0.zip`
4. 点击 **Upload**

#### 插件信息模板

```
Name: JsonToDartPlus
Category: Programming Languages
Summary: 强大的 JSON 转 Dart 实体类生成工具，支持类型验证和空安全

Description: (复制 README.md 中 <!-- Plugin description --> 部分的内容)

License: MIT
Vendor: zhazhazsy
Website: https://github.com/zhazhazsy/JsonToDartPlus
Bug Tracker: https://github.com/zhazhazsy/JsonToDartPlus/issues
Email: 你的联系邮箱

Version: 1.0.0
Change notes: (复制 CHANGELOG.md 中 1.0.0 版本的内容)
Release channel: default

Minimum version: 2023.3
Maximum version: 2025.3.*
```

---

## ⚠️ 常见问题

### Q: verifyPlugin 任务失败怎么办？

A: 这是正常的，通常是因为网络问题无法下载 IDE。使用以下命令跳过验证：

```bash
.\gradlew.bat clean buildPlugin -x verifyPlugin
```

或者直接手动上传到 Marketplace 网站。

### Q: 发布失败提示 "Invalid token"？

A: 检查：
1. 令牌是否正确复制（没有多余空格）
2. 令牌是否已过期
3. 是否有 `Plugin Upload` 权限

### Q: 如何取消发布？

A: 访问插件页面 → Settings → Unpublish

### Q: 发布后能修改吗？

A: 可以，修改代码后更新版本号，重新运行发布脚本即可。

---

## 📝 检查清单

发布前最后确认：

- [ ] 已设置 PUBLISH_TOKEN 环境变量
- [ ] 插件功能已测试
- [ ] README 文档完整
- [ ] CHANGELOG 已更新
- [ ] 插件包已生成在 `build/distributions/` 目录

---

## 🎯 下一步

发布成功后：

1. 分享插件链接给需要的人
2. 收集用户反馈
3. 持续改进功能
4. 定期更新版本

**祝发布顺利！** 🎉
