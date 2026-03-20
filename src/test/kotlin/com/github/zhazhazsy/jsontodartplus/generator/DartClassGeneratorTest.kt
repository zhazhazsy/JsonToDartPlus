package com.github.zhazhazsy.jsontodartplus.generator

import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals

class DartClassGeneratorTest {

    private val generator = DartClassGenerator()
    private val defaultValidatorPath = "lib/generator"

    @Test
    fun testSimpleJsonObject() {
        val json = """{"name": "John", "age": 30}"""
        val result = generator.generate(json, "Person", defaultValidatorPath)
        
        assertTrue(result.contains("import 'package:"))
        assertTrue(result.contains("generator/json_type_validator.dart'"))
        assertTrue(result.contains("class Person"))
        assertTrue(result.contains("String? name;"))
        assertTrue(result.contains("int? age;"))
        assertTrue(result.contains("fromJson(dynamic json)"))
        assertTrue(result.contains("JsonTypeValidator.validateString"))
        assertTrue(result.contains("JsonTypeValidator.validateInt"))
        assertTrue(result.contains("Map<String, dynamic> toJson"))
        assertTrue(result.contains("final map = <String, dynamic>{};"))
        assertTrue(result.contains("map['name'] = name;"))
        assertTrue(result.contains("map['age'] = age;"))
        assertTrue(result.contains("return map;"))
    }

    @Test
    fun testNestedObject() {
        val json = """{"name": "John", "address": {"city": "NYC", "zip": "10001"}}"""
        val result = generator.generate(json, "Person", defaultValidatorPath)
        
        assertTrue(result.contains("import 'package:"))
        assertTrue(result.contains("generator/json_type_validator.dart'"))
        assertTrue(result.contains("class Person"))
        assertTrue(result.contains("class AddressNested"))
        assertTrue(result.contains("AddressNested? address;"))
        assertTrue(result.contains("JsonTypeValidator.validateObject"))
        // Nullable object should use full null check
        assertTrue(result.contains("map['address'] = address != null ? address?.toJson() : null;"))
    }

    @Test
    fun testArray() {
        val json = """{"names": ["John", "Jane", "Bob"]}"""
        val result = generator.generate(json, "Data", defaultValidatorPath)
        
        assertTrue(result.contains("import 'package:"))
        assertTrue(result.contains("generator/json_type_validator.dart'"))
        assertTrue(result.contains("class Data"))
        assertTrue(result.contains("List<String>? names;"))
        assertTrue(result.contains("JsonTypeValidator.validateStringList"))
        // Primitive list should not call toJson()
        assertTrue(result.contains("map['names'] = names;"))
    }

    @Test
    fun testArrayOfObjects() {
        val json = """{"users": [{"name": "John"}, {"name": "Jane"}]}"""
        val result = generator.generate(json, "Response", defaultValidatorPath)
        
        assertTrue(result.contains("import 'package:"))
        assertTrue(result.contains("generator/json_type_validator.dart'"))
        assertTrue(result.contains("class Response"))
        // The nested class will be named UsersItem (based on the key "users")
        assertTrue(result.contains("UsersItem") || result.contains("UserItem"))
        assertTrue(result.contains("List<") && result.contains("? users;"))
        assertTrue(result.contains("JsonTypeValidator.validateObjectList"))
        // Object list should use full null check format
        assertTrue(result.contains("!= null ? ") && result.contains(".map((e) => e.toJson()).toList() : null"))
    }
    
    @Test
    fun testDynamicType() {
        val json = """{"data": null, "teamName": "Team A"}"""
        val result = generator.generate(json, "Model", defaultValidatorPath)
        
        // dynamic type should not have ?
        assertTrue(result.contains("dynamic data;"))
        // String should still have ?
        assertTrue(result.contains("String? teamName;"))
        // dynamic toJson should just return the value
        assertTrue(result.contains("map['data'] = data;"))
    }
}
