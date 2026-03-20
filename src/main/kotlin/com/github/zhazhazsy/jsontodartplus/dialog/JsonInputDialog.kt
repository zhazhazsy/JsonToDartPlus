package com.github.zhazhazsy.jsontodartplus.dialog

import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import java.awt.BorderLayout
import java.io.File
import javax.swing.Action
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.border.EmptyBorder

class JsonInputDialog(private val project: com.intellij.openapi.project.Project) : DialogWrapper(project) {

    private val classNameField = JBTextField()
    private val jsonTextArea = JBTextArea(15, 50)
    private val validatorPathField = JBTextField()
    private val useNumCheckBox = JCheckBox("Use 'num' type instead of 'int' and 'double'", false)
    
    var className: String = ""
        private set
    
    var jsonText: String = ""
        private set
    
    var validatorPath: String = ""
        private set
    
    var useNumType: Boolean = false
        private set

    init {
        title = "JSON to Dart Plus"
        setSize(700, 500)
        init()
        
        // Load saved preference for useNumType
        val savedUseNumType = com.intellij.ide.util.PropertiesComponent.getInstance().getBoolean("jsontodartplus.useNumType", false)
        useNumCheckBox.isSelected = savedUseNumType
        useNumType = savedUseNumType
        
        // Set default validator path
        val defaultPath = getValidatorDefaultPath()
        validatorPathField.text = defaultPath
        validatorPath = defaultPath
    }

    private fun getValidatorDefaultPath(): String {
        val projectBasePath = project.basePath ?: return "lib/generated"
        val defaultDir = File(projectBasePath, "lib/generated")
        
        // Create directory if it doesn't exist
        if (!defaultDir.exists()) {
            defaultDir.mkdirs()
        }
        
        return defaultDir.absolutePath.replace("\\", "/")
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout())
        panel.border = EmptyBorder(10, 10, 10, 10)

        // Top panel with class name and validator path
        val topPanel = JPanel(BorderLayout())
        
        // Class name input
        val classNamePanel = JPanel(BorderLayout())
        classNamePanel.add(JLabel("Class Name:"), BorderLayout.WEST)
        classNameField.text = "MyClass"
        classNamePanel.add(classNameField, BorderLayout.CENTER)
        
        // Validator path input with browse button
        val validatorPanel = JPanel(BorderLayout())
        validatorPanel.add(JLabel("JsonTypeValidator Path:"), BorderLayout.WEST)
        
        val pathInputPanel = JPanel(BorderLayout())
        pathInputPanel.add(validatorPathField, BorderLayout.CENTER)
        
        val browseButton = JButton("Browse...")
        browseButton.addActionListener {
            val selectedPath = showFolderChooser()
            if (selectedPath != null) {
                validatorPathField.text = selectedPath
                validatorPath = selectedPath
            }
        }
        pathInputPanel.add(browseButton, BorderLayout.EAST)
        
        validatorPanel.add(pathInputPanel, BorderLayout.CENTER)
        
        topPanel.add(classNamePanel, BorderLayout.NORTH)
        topPanel.add(validatorPanel, BorderLayout.CENTER)

        // JSON input
        val jsonPanel = JPanel(BorderLayout())
        jsonPanel.add(JLabel("JSON Input:"), BorderLayout.NORTH)
        jsonPanel.add(JBScrollPane(jsonTextArea), BorderLayout.CENTER)
        
        panel.add(topPanel, BorderLayout.NORTH)
        panel.add(jsonPanel, BorderLayout.CENTER)
        
        // Bottom panel with options
        val bottomPanel = JPanel()
        bottomPanel.add(useNumCheckBox)
        panel.add(bottomPanel, BorderLayout.SOUTH)

        return panel
    }
    
    private fun showFolderChooser(): String? {
        val descriptor = FileChooserDescriptor(true, false, false, false, false, false)
            .withTitle("Select JsonTypeValidator Folder")
            .withHideIgnored(false)
        
        val currentPath = validatorPathField.text
        var initialFile: VirtualFile? = null
        
        if (currentPath.isNotEmpty()) {
            initialFile = LocalFileSystem.getInstance().findFileByPath(currentPath)
        }
        
        val chosenFile = FileChooser.chooseFile(descriptor, project, initialFile)
        return chosenFile?.path
    }

    override fun doValidate(): ValidationInfo? {
        val className = classNameField.text.trim()
        val jsonText = jsonTextArea.text.trim()
        
        if (className.isEmpty()) {
            return ValidationInfo("Class name cannot be empty", classNameField)
        }
        
        if (jsonText.isNotEmpty()) {
            try {
                org.json.JSONObject(jsonText)
            } catch (e: Exception) {
                return ValidationInfo("Invalid JSON format: ${e.message}", jsonTextArea)
            }
        }
        
        // Validate validator path
        val validatorPath = validatorPathField.text.trim()
        if (validatorPath.isEmpty()) {
            return ValidationInfo("Validator path cannot be empty", validatorPathField)
        }
        
        val validatorDir = File(validatorPath)
        if (!validatorDir.exists()) {
            // Try to create the directory
            if (!validatorDir.mkdirs()) {
                return ValidationInfo("Cannot create validator directory: $validatorPath", validatorPathField)
            }
        } else if (!validatorDir.isDirectory) {
            return ValidationInfo("Validator path must be a directory", validatorPathField)
        }
        
        this.validatorPath = validatorPath
        
        return null
    }

    override fun doOKAction() {
        this.className = classNameField.text.trim()
        this.jsonText = jsonTextArea.text.trim()
        this.validatorPath = validatorPathField.text.trim()
        this.useNumType = useNumCheckBox.isSelected
        
        // Save preference for next time
        com.intellij.ide.util.PropertiesComponent.getInstance().setValue("jsontodartplus.useNumType", useNumType.toString())
        
        super.doOKAction()
    }

    override fun getPreferredFocusedComponent() = classNameField
}
