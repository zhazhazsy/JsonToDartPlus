package com.github.zhazhazsy.jsontodartplus.action

import com.github.zhazhazsy.jsontodartplus.dialog.JsonInputDialog
import com.github.zhazhazsy.jsontodartplus.generator.DartClassGenerator
import com.github.zhazhazsy.jsontodartplus.generator.DartTypeValidatorGenerator
import com.github.zhazhazsy.jsontodartplus.utils.NameConverter
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.util.Computable
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import java.io.File

class JsonToDartPlusAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // 1. Determine target directory
        val targetDirectory = getTargetDirectory(e, project)
        if (targetDirectory == null) {
            Messages.showErrorDialog(
                project,
                "Unable to determine the target directory. Please right-click a folder in the Project View.",
                "Target Directory Error"
            )
            return
        }

        // 2. Show the input dialog
        val dialog = JsonInputDialog(project)
        if (!dialog.showAndGet()) {
            return
        }

        val jsonInput = dialog.jsonText
        val rawFileName = dialog.fileName
        val className = dialog.className
        val validatorPath = dialog.validatorPath
        val useNumType = dialog.useNumType

        try {
            // 3. Ensure JsonTypeValidator file exists and is recognized by VFS
            ensureValidatorFile(project, validatorPath)

            // 4. Generate Dart class code
            val generator = DartClassGenerator()
            val dartCode = generator.generate(jsonInput, className, validatorPath, useNumType)

            // 5. Determine final Dart file name
            val dartFileName = NameConverter.toDartFileName(rawFileName)

            // 6. Check if file already exists BEFORE entering Write Action (avoid modal dialog in WriteAction)
            val existingFile = targetDirectory.findChild(dartFileName)
            if (existingFile != null) {
                val choice = Messages.showYesNoDialog(
                    project,
                    "File '$dartFileName' already exists in '${targetDirectory.path}'.\nDo you want to overwrite it?",
                    "File Already Exists",
                    Messages.getQuestionIcon()
                )
                if (choice != Messages.YES) {
                    return
                }
            }

            // 7. Write Dart entity file in Write Action
            val targetFile = WriteCommandAction.runWriteCommandAction(project, Computable<VirtualFile?> {
                val file = existingFile ?: targetDirectory.createChildData(this, dartFileName)
                VfsUtil.saveText(file, dartCode)
                file.refresh(false, false)
                file
            })

            // 8. Open the newly generated file in the editor
            if (targetFile != null && targetFile.isValid) {
                targetDirectory.refresh(false, false)
                ApplicationManager.getApplication().invokeLater {
                    FileEditorManager.getInstance(project).openFile(targetFile, true)
                }
            }
        } catch (ex: Throwable) {
            Messages.showErrorDialog(
                project,
                "Failed to generate Dart entity file:\n${ex.message ?: ex.toString()}",
                "JsonToDartPlus Error"
            )
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        // Enable action when project is available (allows right click in Project view or New menu)
        e.presentation.isEnabledAndVisible = project != null
    }

    private fun getTargetDirectory(e: AnActionEvent, project: Project): VirtualFile? {
        // 1. Try selected virtual file in project view
        val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
        if (virtualFile != null) {
            val dir = if (virtualFile.isDirectory) virtualFile else virtualFile.parent
            if (dir != null && dir.isValid) return dir
        }

        // 2. Try currently active editor's file directory
        val editorFile = FileEditorManager.getInstance(project).selectedFiles.firstOrNull()
        if (editorFile != null) {
            val dir = editorFile.parent
            if (dir != null && dir.isValid) return dir
        }

        // 3. Fallback to project base directory / lib
        val basePath = project.basePath ?: return null
        val baseDir = LocalFileSystem.getInstance().refreshAndFindFileByPath(basePath) ?: return null
        val libDir = baseDir.findChild("lib")
        if (libDir != null && libDir.isDirectory && libDir.isValid) {
            return libDir
        }
        return baseDir
    }

    private fun ensureValidatorFile(project: Project, validatorPath: String) {
        val validatorDir = File(validatorPath)
        val validatorFile = File(validatorDir, "json_type_validator.dart")

        if (!validatorFile.exists()) {
            if (!validatorDir.exists()) {
                validatorDir.mkdirs()
            }
            val validatorCode = DartTypeValidatorGenerator.generate()
            validatorFile.writeText(validatorCode)
        }

        // Synchronously refresh VFS so the file and directory are immediately visible in IDE
        WriteCommandAction.runWriteCommandAction(project) {
            val vfsDir = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(validatorDir)
            vfsDir?.refresh(false, true)
            val vfsFile = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(validatorFile)
            vfsFile?.refresh(false, false)
        }
    }
}
