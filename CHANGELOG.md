<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# JsonToDartPlus Changelog

## [Unreleased]

## [1.0.0] - 2026-03-20

### ✨ Added

- **JSON to Dart Class Generation** - Automatically generate Dart entity classes from JSON data
- **fromJson and toJson Methods** - Complete serialization/deserialization code generation
- **JsonTypeValidator** - Built-in type validation utility with runtime type checking and friendly error messages
- **Regenerate FromJson Action** - Regenerate fromJson methods for existing Dart classes
- **num Type Support** - Option to use `num` type instead of `int` and `double`
- **User Preference Memory** - Remembers user configuration choices

### 🔧 Features

- Null safety support (all fields nullable with `?` by default)
- Preserves original JSON field names (no naming conversion)
- Automatic nested object detection
- Full List type support (including object lists)
- Batch processing for multi-class files
- Configurable JsonTypeValidator path

### 📝 Documentation

- Comprehensive README with usage examples
- API documentation for JsonTypeValidator
- Installation guide
- FAQ section

### 🐛 Bug Fixes

- Fixed fromJson parsing errors in multi-class files
- Fixed incorrect validator method calls for List types
- Fixed field parsing that incorrectly matched method body code

[Unreleased]: https://github.com/zhazhazsy/JsonToDartPlus/compare/1.0.0...HEAD
[1.0.0]: https://github.com/zhazhazsy/JsonToDartPlus/commits/1.0.0
