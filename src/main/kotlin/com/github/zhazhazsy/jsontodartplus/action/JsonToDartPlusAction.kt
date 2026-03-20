package com.github.zhazhazsy.jsontodartplus.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.vfs.LocalFileSystem
import com.github.zhazhazsy.jsontodartplus.dialog.JsonInputDialog
import com.github.zhazhazsy.jsontodartplus.generator.DartClassGenerator
import com.github.zhazhazsy.jsontodartplus.generator.DartTypeValidatorGenerator
import java.io.File

class JsonToDartPlusAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        
        // Show the input dialog
        val dialog = JsonInputDialog(project)
        if (dialog.showAndGet()) {
            val jsonInput = dialog.jsonText
            val className = dialog.className
            val validatorPath = dialog.validatorPath
            val useNumType = dialog.useNumType
            
            // Generate or check JsonTypeValidator file
            val validatorFilePath = File(validatorPath, "json_type_validator.dart")
            val shouldGenerateValidator = !validatorFilePath.exists()
            
            if (shouldGenerateValidator) {
                generateValidatorFile(validatorFilePath)
            }
            
            // Generate Dart classes
            val generator = DartClassGenerator()
            val dartCode = generator.generate(jsonInput, className, validatorPath, useNumType)
            
            // Insert the generated code into the editor
            insertCode(editor, dartCode)
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)
        
        // Enable action only when there's a project and an active editor
        e.presentation.isEnabledAndVisible = project != null && editor != null
    }

    private fun generateValidatorFile(file: File) {
        val parentDir = file.parentFile
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs()
        }
        
        val validatorCode = DartTypeValidatorGenerator.generate()
        file.writeText(validatorCode)
        
        // Refresh VFS to make the file visible in IDE
        LocalFileSystem.getInstance().refresh(true)
    }

    private fun insertCode(editor: com.intellij.openapi.editor.Editor, code: String) {
        WriteCommandAction.runWriteCommandAction(editor.project) {
            val offset = editor.caretModel.offset
            editor.document.insertString(offset, code)
        }
    }
}
