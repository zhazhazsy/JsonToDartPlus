# Plugin Description (English)

## Short Summary (for plugin submission form)
```
A powerful IntelliJ IDEA / Android Studio plugin for generating Dart entity classes from JSON data. Supports type validation, null safety, and flexible numeric type options with JsonTypeValidator utility.
```

## Full Description (copy this to the Description field)

```markdown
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

## Usage

### Generate Dart Entity Classes

1. Right-click in Dart file → **Generate** (or press `Alt+Insert`)
2. Select **JSON to Dart Plus**
3. In the dialog:
   - Enter class name
   - Paste JSON data
   - Configure JsonTypeValidator path (default: `lib/generated`)
   - (Optional) Check "Use 'num' type instead of 'int' and 'double'"
4. Click **OK** to generate code

### Regenerate fromJson Methods

1. Open Dart entity class file
2. Right-click → **Generate** (or press `Alt+Insert`)
3. Select **Regenerate FromJson**
4. Plugin automatically regenerates fromJson methods for all classes in the file

## Generated Code Example

**Input JSON:**
```json
{
  "name": "John",
  "age": 30,
  "orders": [
    {"orderId": 1, "amount": 99.99}
  ]
}
```

**Generated Dart Class:**
```dart
import 'package:myapp/generated/json_type_validator.dart';

class MyClass {
  String? name;
  int? age;
  List<OrderNested>? orders;

  MyClass({this.name, this.age, this.orders});

  MyClass.fromJson(dynamic json) {
    name = JsonTypeValidator.validateString(json['name'], 'name');
    age = JsonTypeValidator.validateInt(json['age'], 'age');
    orders = JsonTypeValidator.validateObjectList<OrderNested>(
      json['orders'], 
      'orders', 
      (e) => OrderNested.fromJson(e)
    );
  }

  Map<String, dynamic> toJson() {
    final map = <String, dynamic>{};
    map['name'] = name;
    map['age'] = age;
    map['orders'] = orders != null 
        ? orders?.map((e) => e.toJson()).toList() 
        : null;
    return map;
  }
}
```

## JsonTypeValidator API

The plugin automatically generates a `json_type_validator.dart` file with validation methods:

### Primitive Types
- `validateString(value, fieldName)` → String?
- `validateInt(value, fieldName)` → int?
- `validateDouble(value, fieldName)` → double?
- `validateNum(value, fieldName)` → num?
- `validateBool(value, fieldName)` → bool?

### List Types
- `validateStringList(value, fieldName)` → List<String>?
- `validateIntList(value, fieldName)` → List<int>?
- `validateDoubleList(value, fieldName)` → List<double>?
- `validateNumList(value, fieldName)` → List<num>?
- `validateBoolList(value, fieldName)` → List<bool>?
- `validateObjectList<T>(value, fieldName, fromJson)` → List<T>?

### Object Types
- `validateObject<T>(value, fieldName, fromJson)` → T?

## Requirements

- IntelliJ IDEA 2023.1+ or Android Studio Hedgehog+
- Dart SDK
- Flutter project (optional)

## License

MIT License

## Support

- **Source Code**: https://github.com/zhazhazsy/JsonToDartPlus
- **Issues**: https://github.com/zhazhazsy/JsonToDartPlus/issues
- **Documentation**: See README.md in repository

---

**Author**: zhazhazsy  
If you find this plugin helpful, please give it a ⭐ Star on GitHub!
```

## Quick Copy Versions

### For "Summary" field (120 chars max):
```
Powerful JSON to Dart class generator with type validation, null safety, and num type support. Auto-generates fromJson/toJson methods.
```

### For "Description" field (full markdown above)

Copy the entire markdown content starting from "A powerful IntelliJ..." to the end.
