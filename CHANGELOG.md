<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# JsonToDartPlus Changelog

## [Unreleased]

## [1.1.3] - 2026-08-26

### 🚀 Compatibility

- Added compatibility support for IntelliJ Platform build `261.*` (IDE 2026.1 / Android Studio latest preview).

## [1.1.2] - 2026-08-24

### 🐛 Bug Fixes

- Added `com.intellij.modules.lang` module dependency to ensure full binary compatibility across all IntelliJ-based IDEs (2024.1+).

## [1.1.1] - 2026-08-21

### 🐛 Bug Fixes

- Fixed binary compatibility issue on IntelliJ IDEA 2024.1+ (IU-241) by eliminating unnecessary `PsiFile` module dependency.

## [1.1.0] - 2026-08-19

### ✨ Added

- **Right-Click New Action** - Added `JsonToDartPlus` directly in the Project View right-click `New` menu.
- **Auto PascalCase Class Name** - File name automatically converts to UpperCamelCase (PascalCase) class name in real time.
- **Auto Dart File Generation** - Directly creates and opens the generated `.dart` entity file in the selected directory.
- **JSON Formatting & Clear Tools** - Added one-click JSON formatting and clearing tools in the dialog.

### 🐛 Bug Fixes

- Fixed empty `generated` directory creation when opening the input dialog.
- Fixed VFS synchronization to ensure generated Dart files and validator files appear immediately in IDE project tree.
- Fixed modal dialog invocation inside WriteAction.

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

[Unreleased]: https://github.com/zhazhazsy/JsonToDartPlus/compare/1.1.2...HEAD
[1.1.2]: https://github.com/zhazhazsy/JsonToDartPlus/compare/1.1.1...1.1.2
[1.1.1]: https://github.com/zhazhazsy/JsonToDartPlus/compare/1.1.0...1.1.1
[1.1.0]: https://github.com/zhazhazsy/JsonToDartPlus/compare/1.0.0...1.1.0
[1.0.0]: https://github.com/zhazhazsy/JsonToDartPlus/commits/1.0.0
