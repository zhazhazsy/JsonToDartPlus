package com.github.zhazhazsy.jsontodartplus.generator

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class DartClassGenerator {

    fun generate(jsonInput: String, className: String, validatorPath: String, useNumType: Boolean = false): String {
        val jsonElement = parseJson(jsonInput)
        val generatedClasses = mutableSetOf<String>()
        val nestedClasses = mutableListOf<String>()
        
        // Generate import path for JsonTypeValidator
        val importStatement = generateImportStatement(validatorPath)
        
        when (jsonElement) {
            is JSONObject -> {
                val fields = mutableMapOf<String, String>()
                
                for (key in jsonElement.keys()) {
                    val value = jsonElement.get(key)
                    val dartType = determineType(key, value, nestedClasses, generatedClasses, useNumType)
                    fields[key] = dartType
                }
                
                val mainClass = generateSingleClass(className, fields)
                val allClasses = listOf(importStatement) + listOf(mainClass) + nestedClasses
                
                return allClasses.joinToString("\n\n")
            }
            is JSONArray -> {
                if (jsonElement.length() == 0) {
                    return importStatement + "\n\n" + generateSingleClass(className, emptyMap(), "List<dynamic>")
                }
                val firstElement = jsonElement.get(0)
                return processArray(firstElement, className, generatedClasses, nestedClasses, importStatement, useNumType)
            }
            else -> {
                return importStatement + "\n\n" + generateSingleClass(className, emptyMap())
            }
        }
    }
    
    /**
     * Generate the import statement for JsonTypeValidator based on the validator file path.
     * Format: import 'package:projectName/generator/json_type_validator.dart';
     * Project name is extracted from the directory name before 'lib'
     */
    private fun generateImportStatement(validatorPath: String): String {
        val validatorFile = File(validatorPath, "json_type_validator.dart")
        
        // Get project name from the directory before 'lib'
        val projectName = extractProjectNameFromPath(validatorFile.absolutePath)
        
        // Build package import path - extract path starting from lib/
        val pathParts = validatorFile.absolutePath.replace("\\", "/").split("/")
        val libIndex = pathParts.indexOfFirst { it == "lib" }
        
        return if (libIndex != -1 && libIndex < pathParts.size - 1) {
            // Skip 'lib' itself since package paths are relative to lib/
            val relativePath = pathParts.subList(libIndex + 1, pathParts.size).joinToString("/")
            "import 'package:$projectName/$relativePath';"
        } else {
            // Fallback
            "import 'package:$projectName/generator/json_type_validator.dart';"
        }
    }
    
    /**
     * Extract project name from the directory name before 'lib'
     * Example: D:/projects/MyProject/lib/generator -> MyProject
     */
    private fun extractProjectNameFromPath(absolutePath: String): String {
        val pathParts = absolutePath.replace("\\", "/").split("/")
        val libIndex = pathParts.indexOfFirst { it == "lib" }
        
        return if (libIndex > 0) {
            // Get the directory name before 'lib'
            pathParts[libIndex - 1]
        } else {
            // Fallback to myapp if lib not found
            "myapp"
        }
    }
    
    private fun processArray(
        element: Any, 
        className: String, 
        generatedClasses: MutableSet<String>,
        nestedClasses: MutableList<String>,
        importStatement: String,
        useNumType: Boolean = false
    ): String {
        return when (element) {
            is JSONObject -> {
                val fields = mutableMapOf<String, String>()
                for (key in element.keys()) {
                    val value = element.get(key)
                    val dartType = determineType(key, value, nestedClasses, generatedClasses, useNumType)
                    fields[key] = dartType
                }
                val mainClass = generateSingleClass(className, fields)
                val allClasses = listOf(importStatement) + listOf(mainClass) + nestedClasses
                allClasses.joinToString("\n\n")
            }
            else -> {
                importStatement + "\n\n" + generateSingleClass(className, emptyMap())
            }
        }
    }

    private fun parseJson(json: String): Any {
        return try {
            JSONObject(json)
        } catch (e: Exception) {
            JSONArray(json)
        }
    }

    private fun determineType(
        key: String, 
        value: Any?, 
        nestedClasses: MutableList<String>,
        generatedClasses: MutableSet<String>,
        useNumType: Boolean = false
    ): String {
        when (value) {
            null -> return "dynamic"  // dynamic doesn't need ?
            is String -> return "String?"
            is Int, is Long -> {
                return if (useNumType) "num?" else "int?"
            }
            is Double -> {
                return if (useNumType) "num?" else "double?"
            }
            is Boolean -> return "bool?"
            is JSONObject -> {
                val nestedClassName = key.capitalize() + "Nested"
                if (!generatedClasses.contains(nestedClassName)) {
                    generatedClasses.add(nestedClassName)
                    val nestedClass = processNestedObject(value, nestedClassName, generatedClasses, nestedClasses, useNumType)
                    nestedClasses.add(nestedClass)
                }
                return "$nestedClassName?"
            }
            is JSONArray -> {
                if (value.length() == 0) {
                    return "List<dynamic>?"
                }
                val firstElement = value.get(0)
                val itemType = when (firstElement) {
                    is String -> "String"
                    is Int, is Long -> if (useNumType) "num" else "int"
                    is Double -> if (useNumType) "num" else "double"
                    is Boolean -> "bool"
                    is JSONObject -> {
                        val nestedClassName = key.capitalize() + "Item"
                        if (!generatedClasses.contains(nestedClassName)) {
                            generatedClasses.add(nestedClassName)
                            val nestedClass = processNestedObject(firstElement, nestedClassName, generatedClasses, nestedClasses, useNumType)
                            nestedClasses.add(nestedClass)
                        }
                        nestedClassName
                    }
                    else -> "dynamic"
                }
                return "List<$itemType>?"
            }
            else -> return "dynamic"  // dynamic doesn't need ?
        }
    }
    
    private fun processNestedObject(
        jsonObject: JSONObject,
        className: String,
        generatedClasses: MutableSet<String>,
        nestedClasses: MutableList<String>,
        useNumType: Boolean = false
    ): String {
        val fields = mutableMapOf<String, String>()
        for (key in jsonObject.keys()) {
            val value = jsonObject.get(key)
            val dartType = determineType(key, value, nestedClasses, generatedClasses, useNumType)
            fields[key] = dartType
        }
        return generateSingleClass(className, fields)
    }

    private fun generateSingleClass(
        className: String, 
        fields: Map<String, String>,
        listType: String? = null
    ): String {
        val sb = StringBuilder()
        
        sb.append("class $className {\n")
        
        // Fields
        for ((name, type) in fields) {
            sb.append("  $type $name;\n")
        }
        if (listType != null) {
            sb.append("  $listType items;\n")
        }
        
        sb.append("\n")
        
        // Constructor
        sb.append("  $className({")
        for ((name, type) in fields) {
            sb.append("this.$name,")
        }
        if (listType != null) {
            sb.append("this.items,")
        }
        sb.append("});\n")
        
        sb.append("\n")
        
        // fromJson factory with JsonTypeValidator
        sb.append("  $className.fromJson(dynamic json) {\n")
        for ((name, type) in fields) {
            val validatorCall = generateValidatorCall(name, type)
            sb.append("    $name = $validatorCall")
        }
        if (listType != null) {
            sb.append("    items = json['items'] as List<dynamic>;\n")
        }
        sb.append("  }\n")
        
        sb.append("\n")
        
        // toJson method
        sb.append("  Map<String, dynamic> toJson() {\n")
        sb.append("    final map = <String, dynamic>{};\n")
        for ((name, type) in fields) {
            val toJson = generateToJsonValue(name, type)
            sb.append("    map['$name'] = $toJson;\n")
        }
        if (listType != null) {
            sb.append("    map['items'] = items;\n")
        }
        sb.append("    return map;\n")
        sb.append("  }\n")
        
        sb.append("}\n")
        
        return sb.toString()
    }

    private fun generateValidatorCall(jsonKey: String, dartType: String): String {
        return when {
            // String type
            dartType == "String?" -> 
                "JsonTypeValidator.validateString(json['$jsonKey'], '$jsonKey');\n"
            // int type  
            dartType == "int?" -> 
                "JsonTypeValidator.validateInt(json['$jsonKey'], '$jsonKey');\n"
            // double type
            dartType == "double?" -> 
                "JsonTypeValidator.validateDouble(json['$jsonKey'], '$jsonKey');\n"
            // num type
            dartType == "num?" -> 
                "JsonTypeValidator.validateNum(json['$jsonKey'], '$jsonKey');\n"
            // bool type
            dartType == "bool?" -> 
                "JsonTypeValidator.validateBool(json['$jsonKey'], '$jsonKey');\n"
            // List types - check these BEFORE checking endsWith("?")
            dartType == "List<String>?" -> 
                "JsonTypeValidator.validateStringList(json['$jsonKey'], '$jsonKey');\n"
            dartType == "List<int>?" -> 
                "JsonTypeValidator.validateIntList(json['$jsonKey'], '$jsonKey');\n"
            dartType == "List<double>?" -> 
                "JsonTypeValidator.validateDoubleList(json['$jsonKey'], '$jsonKey');\n"
            dartType == "List<num>?" -> 
                "JsonTypeValidator.validateNumList(json['$jsonKey'], '$jsonKey');\n"
            dartType == "List<bool>?" -> 
                "JsonTypeValidator.validateBoolList(json['$jsonKey'], '$jsonKey');\n"
            // Generic List with objects - must check before endsWith("?")
            dartType.startsWith("List<") -> {
                val itemType = dartType.substringAfter("<").substringBefore(">")
                "JsonTypeValidator.validateObjectList<$itemType>(json['$jsonKey'], '$jsonKey', (e) => $itemType.fromJson(e));\n"
            }
            // Nested object (nullable non-primitive types)
            dartType.endsWith("?") -> {
                val nullableType = dartType.trimEnd('?')
                "JsonTypeValidator.validateObject<$nullableType>(json['$jsonKey'], '$jsonKey', (e) => $nullableType.fromJson(e));\n"
            }
            // dynamic type - no validation needed
            else -> "json['$jsonKey'];\n"
        }
    }

    private fun generateToJsonValue(fieldName: String, dartType: String): String {
        return when {
            // dynamic type - just return the value directly
            dartType == "dynamic" -> fieldName
            
            // List types - need null check before calling .map()
            dartType.startsWith("List<") -> {
                val itemType = dartType.substringAfter("<").substringBefore(">")
                if (itemType != "String" && itemType != "int" && itemType != "double" && itemType != "num" && itemType != "bool") {
                    // Object list - use full null check format: field != null ? field?.map()... : null
                    "$fieldName != null ? $fieldName?.map((e) => e.toJson()).toList() : null"
                } else {
                    // Primitive list - just return the field
                    fieldName
                }
            }
            
            // Nullable object types with toJson() - but not primitives
            dartType.endsWith("?") -> {
                val baseType = dartType.trimEnd('?')
                if (baseType == "String" || baseType == "int" || baseType == "double" || baseType == "num" || baseType == "bool") {
                    fieldName  // Primitives don't need toJson()
                } else {
                    "$fieldName != null ? $fieldName?.toJson() : null"  // Objects with full null check
                }
            }
            
            // Non-nullable object types with toJson()
            dartType != "String" && dartType != "int" && dartType != "double" && dartType != "num" && dartType != "bool" -> {
                "$fieldName.toJson()"
            }
            
            // Primitive types (String, int, double, num, bool)
            else -> fieldName
        }
    }
}

private fun String.capitalize(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
