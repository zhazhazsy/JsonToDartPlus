package com.github.zhazhazsy.jsontodartplus.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.PsiFile
import com.github.zhazhazsy.jsontodartplus.generator.DartTypeValidatorGenerator
import java.io.File

class RegenerateFromJsonAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val file = e.getData(CommonDataKeys.PSI_FILE) ?: return
        
        // Get the validator path (default to lib/generated)
        val validatorPath = getValidatorPath(project)
        
        // Check if JsonTypeValidator exists, if not create it
        checkAndCreateValidator(validatorPath, project)
        
        // Parse ALL classes in the Dart file
        val allClassInfos = parseAllDartClasses(file, editor.document.text)
        
        if (allClassInfos.isNotEmpty()) {
            // Generate and replace fromJson methods for ALL classes
            WriteCommandAction.runWriteCommandAction(file.project) {
                var modifiedContent = editor.document.text
                
                for (classInfo in allClassInfos) {
                    // Generate new fromJson method
                    val newFromJson = generateFromJsonMethod(classInfo)
                    
                    // Replace the old fromJson method for this class
                    modifiedContent = replaceFromJsonMethodInText(modifiedContent, newFromJson, classInfo.className)
                }
                
                // Update the document
                editor.document.setText(modifiedContent)
                
                // Add import if not exists
                addImportIfNotExists(editor, file, validatorPath)
            }
        }
    }
    
    private fun parseAllDartClasses(file: PsiFile, content: String): List<ClassInfo> {
        val result = mutableListOf<ClassInfo>()
        
        // Find all class definitions
        val classRegex = Regex("""class\s+(\w+)\s*\{""")
        val matches = classRegex.findAll(content).toList()
        
        for (match in matches) {
            val className = match.groupValues[1]
            val classStart = match.range.first
            
            // Find the end of this class
            var braceCount = 1
            var pos = content.indexOf("{", classStart) + 1
            val classBodyStart = pos
            while (pos < content.length && braceCount > 0) {
                when (content[pos]) {
                    '{' -> braceCount++
                    '}' -> braceCount--
                }
                pos++
            }
            val classBodyEnd = pos - 1
            
            // Extract only this class's body
            val classBody = content.substring(classBodyStart, classBodyEnd)
            
            // Remove method bodies to avoid parsing method-local code as fields
            val cleanedClassBody = removeMethodBodies(classBody)
            
            // Extract fields from cleaned class body
            val fields = mutableMapOf<String, String>()
            val fieldRegex = Regex("""^\s*(?:final\s+)?([\w<>]+\??)\s+(\w+)\s*;""", RegexOption.MULTILINE)
            
            for (fieldMatch in fieldRegex.findAll(cleanedClassBody)) {
                val type = fieldMatch.groupValues[1]
                val name = fieldMatch.groupValues[2]
                // Skip if it looks like a method or constructor
                if (name != className && !name.startsWith("fromJson") && !name.startsWith("toJson")) {
                    fields[name] = type
                }
            }
            
            result.add(ClassInfo(className, fields))
        }
        
        return result
    }
    
    /**
     * Remove method bodies from class body to avoid parsing method-local code as fields.
     * This preserves field declarations that can appear anywhere in the class.
     */
    private fun removeMethodBodies(classBody: String): String {
        val result = StringBuilder()
        var braceDepth = 0
        var skipUntilBraceDepth = -1
        
        for (i in classBody.indices) {
            val char = classBody[i]
            
            when (char) {
                '{' -> {
                    // Check if this looks like a method/constructor body start
                    if (skipUntilBraceDepth == -1) {
                        // Look back to see if there's a method signature before this brace
                        var lookBackPos = i - 1
                        while (lookBackPos >= 0 && classBody[lookBackPos].isWhitespace()) {
                            lookBackPos--
                        }
                        
                        // Method signatures typically end with ) or > (for generic return types)
                        val isMethodSignature = lookBackPos >= 0 && 
                            (classBody[lookBackPos] == ')' ||           // constructor/method params
                             classBody[lookBackPos] == '>' ||           // generic type or lambda
                             classBody[lookBackPos] == ']' ||           // annotation
                             classBody.substring(0, lookBackPos + 1).trimEnd().endsWith("=>")) // arrow function
                        
                        if (isMethodSignature) {
                            // This is a method body, skip it
                            skipUntilBraceDepth = braceDepth
                            braceDepth++
                            continue
                        }
                    }
                    
                    braceDepth++
                    if (skipUntilBraceDepth == -1) {
                        result.append(char)
                    }
                }
                '}' -> {
                    braceDepth--
                    if (braceDepth == skipUntilBraceDepth) {
                        // End of skipped method body
                        skipUntilBraceDepth = -1
                    } else if (skipUntilBraceDepth == -1) {
                        result.append(char)
                    }
                }
                else -> {
                    if (skipUntilBraceDepth == -1) {
                        result.append(char)
                    }
                }
            }
        }
        
        return result.toString()
    }
    
    private fun replaceFromJsonMethodInText(content: String, newFromJson: String, className: String): String {
        // Find the existing fromJson method for this class
        val fromJsonRegex = Regex("""${className}\.fromJson\(dynamic json\)\s*\{[^}]*\}""", RegexOption.DOT_MATCHES_ALL)
        val match = fromJsonRegex.find(content)
        
        return if (match != null) {
            // Replace existing method
            content.replaceRange(match.range.first, match.range.last + 1, newFromJson.trimEnd())
        } else {
            // Insert after constructor
            val constructorRegex = Regex("""$className\(\{[^}]*\}\);""", RegexOption.DOT_MATCHES_ALL)
            val constructorMatch = constructorRegex.find(content)
            
            if (constructorMatch != null) {
                val insertPos = constructorMatch.range.last + 1
                content.substring(0, insertPos) + "\n\n$newFromJson" + content.substring(insertPos)
            } else {
                content
            }
        }
    }
    
    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)
        
        // Enable for all files with an editor
        e.presentation.isEnabled = project != null && editor != null
    }
    
    private fun getValidatorPath(project: Project): String {
        val basePath = project.basePath ?: return "lib/generated"
        val defaultDir = File(basePath, "lib/generated")
        
        if (!defaultDir.exists()) {
            defaultDir.mkdirs()
        }
        
        return defaultDir.absolutePath.replace("\\", "/")
    }
    
    private fun checkAndCreateValidator(validatorPath: String, project: Project) {
        val validatorFile = File(validatorPath, "json_type_validator.dart")
        
        if (!validatorFile.exists()) {
            val parentDir = validatorFile.parentFile
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs()
            }
            
            val validatorCode = DartTypeValidatorGenerator.generate()
            validatorFile.writeText(validatorCode)
            
            // Refresh VFS
            LocalFileSystem.getInstance().refresh(true)
        }
    }
    
    private fun generateFromJsonMethod(classInfo: ClassInfo): String {
        val sb = StringBuilder()
        
        sb.append("${classInfo.className}.fromJson(dynamic json) {\n")
        
        for ((name, type) in classInfo.fields) {
            val validatorCall = generateValidatorCall(name, type)
            sb.append("    $name = $validatorCall")
        }
        
        sb.append("  }")
        
        return sb.toString()
    }
    
    /**
     * Generate validator call based on dart type - same logic as DartClassGenerator
     */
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
    
    private fun addImportIfNotExists(editor: Editor, file: PsiFile, validatorPath: String) {
        WriteCommandAction.runWriteCommandAction(file.project) {
            val document = editor.document
            val text = document.text
            
            // Check if import already exists
            if (!text.contains("json_type_validator.dart")) {
                // Extract project name from path
                val pathParts = validatorPath.replace("\\", "/").split("/")
                val libIndex = pathParts.indexOfFirst { it == "lib" }
                val projectName = if (libIndex > 0) pathParts[libIndex - 1] else "myapp"
                
                val importStatement = "import 'package:$projectName/generated/json_type_validator.dart';\n"
                
                // Find the position after the last import or at the beginning of the file
                val lastImportEnd = text.lastIndexOf("import '")
                if (lastImportEnd != -1) {
                    val nextNewline = text.indexOf("\n", lastImportEnd)
                    val insertPos = if (nextNewline != -1) nextNewline + 1 else lastImportEnd
                    document.insertString(insertPos, importStatement)
                } else {
                    // Insert at the beginning
                    document.insertString(0, importStatement)
                }
            }
        }
    }
    
    data class ClassInfo(
        val className: String,
        val fields: Map<String, String>
    )
}
