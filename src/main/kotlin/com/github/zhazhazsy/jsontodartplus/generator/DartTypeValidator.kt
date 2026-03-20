package com.github.zhazhazsy.jsontodartplus.generator

/**
 * Generates a helper utility class for Dart that provides type validation methods.
 * This reduces code duplication in generated entity classes.
 */
object DartTypeValidatorGenerator {

    fun generate(): String {
        return """
/// Utility class for JSON type validation and conversion.
/// Provides type-safe methods for parsing JSON values with detailed error messages.
class JsonTypeValidator {
  
  /// Validates and converts a value to String?.
  /// Throws Exception if the value is not null and not a String.
  static String? validateString(dynamic value, String fieldName) {
    if (value != null && value is! String) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a String');
    }
    return value as String?;
  }

  /// Validates and converts a value to int?.
  /// Throws Exception if the value is not null and not an int.
  static int? validateInt(dynamic value, String fieldName) {
    if (value != null && value is! int) {
      throw Exception('Type error: Field "${'$'}fieldName" should be an int');
    }
    return value as int?;
  }

  /// Validates and converts a value to double?.
  /// Throws Exception if the value is not null and not a double.
  static double? validateDouble(dynamic value, String fieldName) {
    if (value != null && value is! double) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a double');
    }
    return value as double?;
  }

  /// Validates and converts a value to bool?.
  /// Throws Exception if the value is not null and not a bool.
  static bool? validateBool(dynamic value, String fieldName) {
    if (value != null && value is! bool) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a bool');
    }
    return value as bool?;
  }

  /// Validates and converts a value to num?.
  /// Throws Exception if the value is not null and not a num.
  static num? validateNum(dynamic value, String fieldName) {
    if (value != null && value is! num) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a num');
    }
    return value as num?;
  }

  /// Validates and converts a value to List<String>?.
  /// Throws Exception if the value is not null and not a List.
  static List<String>? validateStringList(dynamic value, String fieldName) {
    if (value != null && value is! List) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a List');
    }
    return (value as List<dynamic>?)?.cast<String>();
  }

  /// Validates and converts a value to List<int>?.
  /// Throws Exception if the value is not null and not a List.
  static List<int>? validateIntList(dynamic value, String fieldName) {
    if (value != null && value is! List) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a List');
    }
    return (value as List<dynamic>?)?.cast<int>();
  }

  /// Validates and converts a value to List<double>?.
  /// Throws Exception if the value is not null and not a List.
  static List<double>? validateDoubleList(dynamic value, String fieldName) {
    if (value != null && value is! List) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a List');
    }
    return (value as List<dynamic>?)?.cast<double>();
  }

  /// Validates and converts a value to List<bool>?.
  /// Throws Exception if the value is not null and not a List.
  static List<bool>? validateBoolList(dynamic value, String fieldName) {
    if (value != null && value is! List) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a List');
    }
    return (value as List<dynamic>?)?.cast<bool>();
  }

  /// Validates and converts a value to List<num>?.
  /// Throws Exception if the value is not null and not a List.
  static List<num>? validateNumList(dynamic value, String fieldName) {
    if (value != null && value is! List) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a List');
    }
    return (value as List<dynamic>?)?.cast<num>();
  }

  /// Validates and converts a value to List<T>?.
  /// Throws Exception if the value is not null and not a List.
  /// Uses fromJson factory method for complex objects.
  static List<T>? validateObjectList<T>(dynamic value, String fieldName, T Function(Map<String, dynamic>) fromJson) {
    if (value != null && value is! List) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a List');
    }
    return (value as List<dynamic>?)?.map((e) => fromJson(e as Map<String, dynamic>)).toList();
  }

  /// Validates and converts a value to Map<String, dynamic>?.
  /// Throws Exception if the value is not null and not a Map.
  static Map<String, dynamic>? validateMap(dynamic value, String fieldName) {
    if (value != null && value is! Map<String, dynamic>) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a Map<String, dynamic>');
    }
    return value as Map<String, dynamic>?;
  }

  /// Validates and converts a nested object.
  /// Throws Exception if the value is not null and not a Map.
  static T? validateObject<T>(dynamic value, String fieldName, T Function(Map<String, dynamic>) fromJson) {
    if (value != null && value is! Map<String, dynamic>) {
      throw Exception('Type error: Field "${'$'}fieldName" should be a ${'$'}T');
    }
    return value != null ? fromJson(value as Map<String, dynamic>) : null;
  }
}
""".trimIndent()
    }
}
