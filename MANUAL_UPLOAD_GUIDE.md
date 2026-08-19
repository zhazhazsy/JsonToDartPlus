# 📤 手动上传插件到 JetBrains Marketplace

当 Gradle 发布失败时（如令牌无效），可以使用网页手动上传。

## ✅ 准备工作

1. **插件包已生成**
   ```
   D:\projects\JsonToDartPlus\build\distributions\JsonToDartPlus-1.0.0.zip
   ```

2. **JetBrains Marketplace 账号**
   - 访问 https://plugins.jetbrains.com/
   - 登录账号

---

## 🚀 上传步骤

### 第 1 步：创建新插件

访问：https://plugins.jetbrains.com/plugin/createPlugin

### 第 2 步：填写基本信息

```
Plugin Name: JsonToDartPlus
Category: Programming Languages
Summary: 强大的 JSON 转 Dart 实体类生成工具，支持类型验证和空安全
License: MIT
Vendor: zhazhazsy
Website: https://github.com/zhazhazsy/JsonToDartPlus
Bug Tracker URL: https://github.com/zhazhazsy/JsonToDartPlus/issues
Email: 你的联系邮箱
```

### 第 3 步：上传插件包

1. 在 **Upload** 部分
2. 拖拽文件到上传区域，或点击选择文件：
   ```
   build/distributions/JsonToDartPlus-1.0.0.zip
   ```

### 第 4 步：填写版本信息

点击刚上传的版本，填写：

```
Version: 1.0.0
Change notes: 
✨ Added
- JSON to Dart Class Generation
- fromJson and toJson Methods
- JsonTypeValidator
- Regenerate FromJson Action
- num Type Support
- User Preference Memory

🔧 Features
- Null safety support
- Preserves original JSON field names
- Automatic nested object detection
- Full List type support
- Batch processing for multi-class files
- Configurable JsonTypeValidator path

🐛 Bug Fixes
- Fixed fromJson parsing errors in multi-class files
- Fixed incorrect validator method calls for List types
- Fixed field parsing that incorrectly matched method body code

Release Channel: default
```

### 第 5 步：设置兼容性

```
Minimum Version: 233 (IntelliJ IDEA / Android Studio 2023.3+)
Maximum Version: 253.* (IntelliJ IDEA / Android Studio 2025.3.*)
```

### 第 6 步：提交审核

点击 **Submit for Review** 按钮

---

## ⏳ 审核流程

1. **提交成功**: 看到 "Submitted for review" 状态
2. **审核中**: 通常 1-3 个工作日
3. **审核结果**: 邮件通知
   - ✅ 通过：插件上架
   - ⚠️ 需要修改：根据反馈修改后重新提交

---

## 📝 查看进度

访问：https://plugins.jetbrains.com/account/me/plugins

可以看到：
- 插件状态（Draft / In Review / Published）
- 下载统计
- 用户评价

---

## 🔧 后续更新

发布新版本时：

1. 更新 `gradle.properties` 中的版本号
   ```properties
   pluginVersion = 1.0.1
   ```

2. 更新 `CHANGELOG.md`

3. 重新构建
   ```bash
   .\build-only.bat
   ```

4. 在网页上点击插件 → **Upload New Version**

---

## 💡 提示

### 插件描述内容

从 README.md 中复制以下部分作为插件描述：

```markdown
<!-- Plugin description -->
一个强大的 IntelliJ IDEA / Android Studio 插件，用于从 JSON 数据生成 Dart 实体类。支持类型验证、空安全、以及灵活的数值类型选择。

## 主要功能

### ✨ 核心功能

- **JSON 转 Dart 类** - 根据 JSON 数据自动生成 Dart 实体类
- **空安全支持** - 所有字段默认支持 null 安全（使用 `?` 标记）
- **类型验证** - 内置 JsonTypeValidator，提供运行时类型检查和友好的错误信息
- **无命名转换** - 保持 JSON 字段原始名称，不进行 snake_case 到 camelCase 的转换
- **嵌套对象支持** - 自动识别并生成嵌套的 JSON 对象
- **List 类型支持** - 正确处理各种 List 类型（包括对象列表）
- **num 类型选项** - 可选择使用 `num` 类型代替 `int` 和 `double`

### 🔄 重新生成 fromJson

- **Regenerate FromJson** - 为现有的 Dart 类重新生成 fromJson 方法
- **多类支持** - 支持一个文件中包含多个类时批量重新生成
- **智能类型识别** - 正确识别复杂类型如 `List<T>?` 并使用对应的验证器

### ⚙️ 可配置选项

- **自定义 JsonTypeValidator 路径** - 可配置验证器文件的存放位置
- **数值类型选择** - 可选择使用 `int/double` 或统一的 `num` 类型
- **偏好记忆** - 记住用户的选择，下次打开对话框时自动恢复
<!-- Plugin description end -->
```

### 截图建议

虽然不是必须的，但添加截图可以提高下载量：
1. Generate 菜单截图
2. 输入对话框截图
3. 生成的代码示例截图

---

## ❓ 常见问题

### Q: 提交后多久能审核通过？
A: 通常 1-3 个工作日，周末和节假日顺延。

### Q: 审核被拒绝了怎么办？
A: 根据邮件中的反馈修改后重新提交。常见原因：
- 功能与描述不符
- 存在严重 Bug
- 违反政策

### Q: 如何撤回提交？
A: 在插件页面点击 **Cancel Submission**。

### Q: 可以设置付费吗？
A: 可以，在插件设置中选择价格策略。

---

## 🔗 有用链接

- [Marketplace 政策](https://plugins.jetbrains.com/docs/marketplace/legal-agreements.html)
- [插件审核标准](https://plugins.jetbrains.com/docs/marketplace/plugin-review.html)
- [开发者论坛](https://plugins.jetbrains.com/discuss)
- [官方文档](https://plugins.jetbrains.com/docs/intellij/welcome.html)

---

**祝上传顺利！** 🎉

如有问题，可以联系 marketplace@jetbrains.com
