# JsonToDartPlus

![Build](https://github.com/zhazhazsy/JsonToDartPlus/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)

<!-- Plugin description -->
A powerful IntelliJ IDEA / Android Studio plugin for generating Dart entity classes from JSON data with comprehensive type validation and null safety support.

## Key Features

### ✨ Core Functionality

- **JSON to Dart Class Generation** - Automatically generate Dart entity classes from JSON data
- **Null Safety Support** - All fields are nullable by default (using `?` marker)
- **Type Validation** - Built-in JsonTypeValidator provides runtime type checking with friendly error messages
- **No Naming Conversion** - Preserves original JSON field names without snake_case to camelCase conversion
- **Nested Object Support** - Automatically detects and generates nested JSON objects
- **List Type Support** - Properly handles various List types including object lists
- **num Type Option** - Optional use of `num` type instead of `int` and `double`

### 🔄 Regenerate fromJson

- **Regenerate FromJson Action** - Regenerate fromJson methods for existing Dart classes
- **Multi-Class Support** - Batch regenerate for files containing multiple classes
- **Smart Type Recognition** - Correctly identifies complex types like `List<T>?` and uses appropriate validators

### ⚙️ Configurable Options

- **Custom JsonTypeValidator Path** - Configure the validator file location
- **Numeric Type Selection** - Choose between `int/double` or unified `num` type
- **Preference Memory** - Remembers user choices for next session
<!-- Plugin description end -->

## 使用方法

### 1. 生成 Dart 实体类

1. 在 Dart 文件中右键点击，选择 **Generate**（或使用快捷键 `Alt+Insert`）
2. 选择 **JSON to Dart Plus**
3. 在弹出的对话框中：
   - 输入类名
   - 粘贴 JSON 数据
   - 配置 JsonTypeValidator 路径（默认为 `lib/generated`）
   - （可选）勾选 "Use 'num' type instead of 'int' and 'double'" 使用 num 类型
4. 点击 **OK** 生成代码

### 2. 重新生成 fromJson 方法

1. 打开包含 Dart 实体类的文件
2. 右键点击，选择 **Generate**（或使用快捷键 `Alt+Insert`）
3. 选择 **Regenerate FromJson**
4. 插件会自动为文件中所有类重新生成 fromJson 方法

## 生成的代码示例

### 基础示例

**输入 JSON:**
```json
{
  "name": "John",
  "age": 30,
  "email": "john@example.com"
}
```

**生成的 Dart 类:**
```dart
import 'package:myapp/generated/json_type_validator.dart';

class MyClass {
  String? name;
  int? age;
  String? email;

  MyClass({this.name, this.age, this.email});

  MyClass.fromJson(dynamic json) {
    name = JsonTypeValidator.validateString(json['name'], 'name');
    age = JsonTypeValidator.validateInt(json['age'], 'age');
    email = JsonTypeValidator.validateString(json['email'], 'email');
  }

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{};
    map['name'] = name;
    map['age'] = age;
    map['email'] = email;
    return map;
  }
}
```

### 嵌套对象和 List

**输入 JSON:**
```json
{
  "userId": 123,
  "userName": "Alice",
  "orders": [
    {
      "orderId": 1,
      "amount": 99.99
    }
  ]
}
```

**生成的 Dart 类:**
```dart
import 'package:myapp/generated/json_type_validator.dart';

class MyClass {
  int? userId;
  String? userName;
  List<OrderNested>? orders;

  MyClass({this.userId, this.userName, this.orders});

  MyClass.fromJson(dynamic json) {
    userId = JsonTypeValidator.validateInt(json['userId'], 'userId');
    userName = JsonTypeValidator.validateString(json['userName'], 'userName');
    orders = JsonTypeValidator.validateObjectList<OrderNested>(
      json['orders'], 
      'orders', 
      (e) => OrderNested.fromJson(e)
    );
  }

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{};
    map['userId'] = userId;
    map['userName'] = userName;
    map['orders'] = orders != null 
        ? orders?.map((e) => e.toJson()).toList() 
        : null;
    return map;
  }
}

class OrderNested {
  int? orderId;
  double? amount;

  OrderNested({this.orderId, this.amount});

  OrderNested.fromJson(dynamic json) {
    orderId = JsonTypeValidator.validateInt(json['orderId'], 'orderId');
    amount = JsonTypeValidator.validateDouble(json['amount'], 'amount');
  }

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{};
    map['orderId'] = orderId;
    map['amount'] = amount;
    return map;
  }
}
```

### 使用 num 类型

当勾选 "Use 'num' type instead of 'int' and 'double'" 时：

```dart
class Product {
  num? price;      // 而不是 double?
  num? quantity;   // 而不是 int?
  List<num>? prices; // 而不是 List<double>?

  Product.fromJson(dynamic json) {
    price = JsonTypeValidator.validateNum(json['price'], 'price');
    quantity = JsonTypeValidator.validateNum(json['quantity'], 'quantity');
    prices = JsonTypeValidator.validateNumList(json['prices'], 'prices');
  }
}
```

## JsonTypeValidator API

插件会自动生成 `json_type_validator.dart` 文件，包含以下验证方法：

### 基本类型验证
- `validateString(value, fieldName)` - String?
- `validateInt(value, fieldName)` - int?
- `validateDouble(value, fieldName)` - double?
- `validateNum(value, fieldName)` - num?
- `validateBool(value, fieldName)` - bool?

### List 类型验证
- `validateStringList(value, fieldName)` - List<String>?
- `validateIntList(value, fieldName)` - List<int>?
- `validateDoubleList(value, fieldName)` - List<double>?
- `validateNumList(value, fieldName)` - List<num>?
- `validateBoolList(value, fieldName)` - List<bool>?
- `validateObjectList<T>(value, fieldName, fromJson)` - List<T>?

### 对象类型验证
- `validateObject<T>(value, fieldName, fromJson)` - T?

## 安装

### 从 JetBrains Marketplace 安装（推荐）

1. 打开 IntelliJ IDEA / Android Studio
2. 进入 <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd>
3. 搜索 "**JsonToDartPlus**"
4. 点击 <kbd>Install</kbd>

### 手动安装

1. 从 [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID) 下载最新版本的插件
2. 打开 IntelliJ IDEA / Android Studio
3. 进入 <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>
4. 选择下载的插件文件并安装

### 从源码构建

```bash
git clone https://github.com/zhazhazsy/JsonToDartPlus.git
cd JsonToDartPlus
./gradlew buildPlugin
```

构建的插件位于 `build/distributions/` 目录

## 技术说明

### 项目结构

```
JsonToDartPlus/
├── src/main/kotlin/com/github/zhazhazsy/jsontodartplus/
│   ├── action/
│   │   ├── JsonToDartPlusAction.kt      # 主生成 Action
│   │   └── RegenerateFromJsonAction.kt  # 重新生成 Action
│   ├── dialog/
│   │   └── JsonInputDialog.kt           # 输入对话框
│   ├── generator/
│   │   ├── DartClassGenerator.kt        # Dart 类生成器
│   │   └── DartTypeValidator.kt         # 验证器生成器
│   └── toolWindow/                      # (已移除)
├── src/main/resources/
│   ├── META-INF/
│   │   └── plugin.xml                   # 插件配置
│   └── messages/
│       └── MyBundle.properties          # 国际化资源
└── build.gradle.kts                     # Gradle 构建配置
```

### 依赖

- Kotlin
- org.json (JSON 解析)
- IntelliJ Platform SDK

### 兼容性

- IntelliJ IDEA 2023.1+
- Android Studio Hedgehog+
- 其他基于 IntelliJ Platform 的 IDE

## 常见问题

### Q: 为什么生成的字段都有 `?`？
A: 为了支持空安全，所有字段默认都是可空的。你可以根据实际业务需求手动移除 `?`。

### Q: 可以自定义 JsonTypeValidator 的位置吗？
A: 可以，在生成对话框中可以配置验证器文件的存放路径。

### Q: 使用 num 类型有什么好处？
A: `num` 是 Dart 中数值的基类，可以同时表示整数和小数。如果你的 JSON 中数值类型不固定，使用 `num` 可以避免类型转换问题。

### Q: 如何更新已有的实体类？
A: 使用 **Regenerate FromJson** 功能，它会根据当前类的字段定义重新生成 fromJson 方法。

## 贡献

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License

---

**作者**: zhazhazsy  
**GitHub**: [https://github.com/zhazhazsy/JsonToDartPlus](https://github.com/zhazhazsy/JsonToDartPlus)

如果这个插件对你有帮助，请给个 ⭐ Star 支持一下！
