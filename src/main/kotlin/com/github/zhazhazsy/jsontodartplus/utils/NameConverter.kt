package com.github.zhazhazsy.jsontodartplus.utils

object NameConverter {

    /**
     * Convert file name or string to PascalCase (UpperCamelCase) class name.
     * Examples:
     * - "user_info" -> "UserInfo"
     * - "user_info.dart" -> "UserInfo"
     * - "user-profile-dto" -> "UserProfileDto"
     * - "userProfile" -> "UserProfile"
     * - "USER_INFO" -> "UserInfo"
     * - "user.info" -> "UserInfo"
     */
    fun toPascalCase(input: String): String {
        val cleanName = input.removeSuffix(".dart").trim()
        if (cleanName.isEmpty()) return ""

        val words = cleanName.split(Regex("(?<=[a-z])(?=[A-Z])|[^a-zA-Z0-9]+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) {
            return cleanName.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

        return words.joinToString("") { word ->
            if (word.all { it.isUpperCase() } && word.length > 1) {
                word.lowercase().replaceFirstChar { it.titlecase() }
            } else {
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        }
    }

    /**
     * Convert input string to standard Dart file name (snake_case with .dart suffix).
     * Examples:
     * - "UserInfo" -> "user_info.dart"
     * - "user_info" -> "user_info.dart"
     * - "user_info.dart" -> "user_info.dart"
     * - "UserProfileDTO" -> "user_profile_dto.dart"
     * - "user-profile" -> "user_profile.dart"
     */
    fun toDartFileName(input: String): String {
        var name = input.trim()
        if (name.endsWith(".dart", ignoreCase = true)) {
            name = name.substring(0, name.length - 5)
        }
        if (name.isEmpty()) return "entity.dart"

        val words = name.split(Regex("(?<=[a-z])(?=[A-Z])|[^a-zA-Z0-9]+")).filter { it.isNotEmpty() }
        val snake = words.joinToString("_") { it.lowercase() }
        return if (snake.isNotEmpty()) "$snake.dart" else "entity.dart"
    }
}
