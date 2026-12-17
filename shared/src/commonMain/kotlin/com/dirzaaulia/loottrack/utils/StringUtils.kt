package com.dirzaaulia.loottrack.utils

/**
 * Utility functions for String manipulation.
 */
object StringUtils {

    /**
     * Masks an email address to protect privacy.
     * Example: "john.doe@example.com" -> "j******e@example.com"
     * Example: "ab@domain.com" -> "a*@domain.com"
     * Example: "a@domain.com" -> "*@domain.com"
     *
     * @param email The raw email address string.
     * @return Masked email address string, or original string if invalid format.
     */
    fun maskEmail(email: String): String {
        if (email.isBlank() || !email.contains('@')) {
            return email
        }

        val parts = email.split('@', limit = 2)
        if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            return email
        }

        val localPart = parts[0]
        val domain = parts[1]

        val maskedLocal = when {
            localPart.length <= 1 -> "*"
            localPart.length == 2 -> "${localPart.first()}*"
            else -> {
                val first = localPart.first()
                val last = localPart.last()
                val asterisks = "*".repeat(localPart.length - 2)
                "$first$asterisks$last"
            }
        }

        return "$maskedLocal@$domain"
    }
}

/**
 * Extension function for masking email strings.
 */
fun String.maskEmail(): String = StringUtils.maskEmail(this)
