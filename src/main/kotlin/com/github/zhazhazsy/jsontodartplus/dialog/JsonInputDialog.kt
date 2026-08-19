package com.github.zhazhazsy.jsontodartplus.dialog

import com.github.zhazhazsy.jsontodartplus.utils.NameConverter
import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import org.json.JSONArray
import org.json.JSONObject
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import java.io.File
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.border.EmptyBorder
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener

class JsonInputDialog(
    private val project: Project,
    initialFileName: String = ""
) : DialogWrapper(project) {

    private val fileNameField = JBTextField(initialFileName)
    private val classNameField = JBTextField()
    private val jsonTextArea = JBTextArea(15, 60)
    private val validatorPathField = JBTextField()
    private val useNumCheckBox = JCheckBox("Use 'num' type instead of 'int' and 'double'", false)

    private var isUpdatingClassName = false
    private var isClassNameManuallyEdited = false

    var fileName: String = ""
        private set

    var className: String = ""
        private set

    var jsonText: String = ""
        private set

    var validatorPath: String = ""
        private set

    var useNumType: Boolean = false
        private set

    init {
        title = "JsonToDartPlus"
        setSize(750, 600)
        
        // Initial setup for file name and class name
        if (initialFileName.isNotEmpty()) {
            classNameField.text = NameConverter.toPascalCase(initialFileName)
        }
        
        setupListeners()
        
        // Load saved preference for useNumType
        val savedUseNumType = PropertiesComponent.getInstance().getBoolean("jsontodartplus.useNumType", false)
        useNumCheckBox.isSelected = savedUseNumType
        useNumType = savedUseNumType

        // Set default validator path (pure path calculation, no mkdirs)
        val defaultPath = getValidatorDefaultPath()
        validatorPathField.text = defaultPath
        validatorPath = defaultPath

        init()
    }

    private fun setupListeners() {
        // When fileName changes, automatically update className (PascalCase) if not manually edited
        fileNameField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = syncClassName()
            override fun removeUpdate(e: DocumentEvent?) = syncClassName()
            override fun changedUpdate(e: DocumentEvent?) = syncClassName()
        })

        // Track manual changes in classNameField
        classNameField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = onClassNameEdited()
            override fun removeUpdate(e: DocumentEvent?) = onClassNameEdited()
            override fun changedUpdate(e: DocumentEvent?) = onClassNameEdited()
        })
    }

    private fun syncClassName() {
        if (isUpdatingClassName) return
        if (!isClassNameManuallyEdited) {
            isUpdatingClassName = true
            try {
                val inputName = fileNameField.text.trim()
                classNameField.text = NameConverter.toPascalCase(inputName)
            } finally {
                isUpdatingClassName = false
            }
        }
    }

    private fun onClassNameEdited() {
        if (isUpdatingClassName) return
        val currentClassName = classNameField.text.trim()
        val expectedClassName = NameConverter.toPascalCase(fileNameField.text.trim())
        if (currentClassName.isEmpty()) {
            // If user cleared class name, re-enable auto-sync
            isClassNameManuallyEdited = false
            syncClassName()
        } else if (currentClassName != expectedClassName) {
            isClassNameManuallyEdited = true
        }
    }

    private fun getValidatorDefaultPath(): String {
        val projectBasePath = project.basePath ?: return "lib/generated"
        val defaultDir = File(projectBasePath, "lib/generated")
        return defaultDir.absolutePath.replace("\\", "/")
    }

    override fun createCenterPanel(): JComponent {
        val rootPanel = JPanel(BorderLayout(0, 10))
        rootPanel.border = EmptyBorder(10, 10, 10, 10)

        // Top form panel (File Name, Class Name, Validator Path)
        val formPanel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(4, 4, 4, 4)
        }

        // Row 0: File Name
        gbc.gridx = 0
        gbc.gridy = 0
        gbc.weightx = 0.0
        formPanel.add(JLabel("File Name:"), gbc)

        gbc.gridx = 1
        gbc.weightx = 1.0
        fileNameField.emptyText.text = "e.g. user_info or user_info.dart"
        formPanel.add(fileNameField, gbc)

        // Row 1: Class Name
        gbc.gridx = 0
        gbc.gridy = 1
        gbc.weightx = 0.0
        formPanel.add(JLabel("Class Name:"), gbc)

        gbc.gridx = 1
        gbc.weightx = 1.0
        classNameField.emptyText.text = "e.g. UserInfo (auto-converted from file name)"
        formPanel.add(classNameField, gbc)

        // Row 2: Validator Path
        gbc.gridx = 0
        gbc.gridy = 2
        gbc.weightx = 0.0
        formPanel.add(JLabel("JsonTypeValidator Path:"), gbc)

        gbc.gridx = 1
        gbc.weightx = 1.0
        val validatorPathPanel = JPanel(BorderLayout(6, 0))
        validatorPathPanel.add(validatorPathField, BorderLayout.CENTER)

        val browseButton = JButton("Browse...")
        browseButton.addActionListener {
            val selectedPath = showFolderChooser()
            if (selectedPath != null) {
                validatorPathField.text = selectedPath
                validatorPath = selectedPath
            }
        }
        validatorPathPanel.add(browseButton, BorderLayout.EAST)
        formPanel.add(validatorPathPanel, gbc)

        // JSON Input area with Toolbar
        val jsonPanel = JPanel(BorderLayout(0, 5))
        val jsonHeaderPanel = JPanel(BorderLayout())
        jsonHeaderPanel.add(JLabel("JSON Input:"), BorderLayout.WEST)

        val jsonToolbar = JPanel(FlowLayout(FlowLayout.RIGHT, 5, 0))
        val formatButton = JButton("Format JSON")
        formatButton.addActionListener { formatJson() }
        val clearButton = JButton("Clear")
        clearButton.addActionListener { jsonTextArea.text = "" }

        jsonToolbar.add(formatButton)
        jsonToolbar.add(clearButton)
        jsonHeaderPanel.add(jsonToolbar, BorderLayout.EAST)

        jsonTextArea.lineWrap = true
        jsonTextArea.wrapStyleWord = true
        val scrollPane = JBScrollPane(jsonTextArea).apply {
            preferredSize = Dimension(700, 320)
        }

        jsonPanel.add(jsonHeaderPanel, BorderLayout.NORTH)
        jsonPanel.add(scrollPane, BorderLayout.CENTER)

        // Bottom options
        val bottomPanel = JPanel(FlowLayout(FlowLayout.LEFT, 0, 0))
        bottomPanel.add(useNumCheckBox)

        rootPanel.add(formPanel, BorderLayout.NORTH)
        rootPanel.add(jsonPanel, BorderLayout.CENTER)
        rootPanel.add(bottomPanel, BorderLayout.SOUTH)

        return rootPanel
    }

    private fun formatJson() {
        val text = jsonTextArea.text.trim()
        if (text.isEmpty()) return
        try {
            val formatted = when {
                text.startsWith("{") -> JSONObject(text).toString(2)
                text.startsWith("[") -> JSONArray(text).toString(2)
                else -> {
                    try {
                        JSONObject(text).toString(2)
                    } catch (e: Exception) {
                        JSONArray(text).toString(2)
                    }
                }
            }
            jsonTextArea.text = formatted
        } catch (e: Exception) {
            Messages.showErrorDialog(project, "Invalid JSON format: ${e.message}", "Format JSON Error")
        }
    }

    private fun showFolderChooser(): String? {
        val descriptor = FileChooserDescriptor(false, true, false, false, false, false)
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
        val inputFileName = fileNameField.text.trim()
        if (inputFileName.isEmpty()) {
            return ValidationInfo("File name cannot be empty", fileNameField)
        }

        val inputClassName = classNameField.text.trim()
        if (inputClassName.isEmpty()) {
            return ValidationInfo("Class name cannot be empty", classNameField)
        }

        if (!inputClassName.matches(Regex("""^[a-zA-Z_$][a-zA-Z0-9_$]*$"""))) {
            return ValidationInfo("Class name contains invalid characters: $inputClassName", classNameField)
        }

        val inputJson = jsonTextArea.text.trim()
        if (inputJson.isEmpty()) {
            return ValidationInfo("JSON input cannot be empty", jsonTextArea)
        }

        try {
            if (inputJson.startsWith("[")) {
                JSONArray(inputJson)
            } else {
                JSONObject(inputJson)
            }
        } catch (e: Exception) {
            return ValidationInfo("Invalid JSON format: ${e.message}", jsonTextArea)
        }

        val validatorPath = validatorPathField.text.trim()
        if (validatorPath.isEmpty()) {
            return ValidationInfo("Validator path cannot be empty", validatorPathField)
        }

        this.validatorPath = validatorPath
        return null
    }

    override fun doOKAction() {
        this.fileName = fileNameField.text.trim()
        this.className = classNameField.text.trim()
        this.jsonText = jsonTextArea.text.trim()
        this.validatorPath = validatorPathField.text.trim()
        this.useNumType = useNumCheckBox.isSelected

        // Save preference for next time
        PropertiesComponent.getInstance().setValue("jsontodartplus.useNumType", useNumType.toString())

        super.doOKAction()
    }

    override fun getPreferredFocusedComponent() = fileNameField
}
