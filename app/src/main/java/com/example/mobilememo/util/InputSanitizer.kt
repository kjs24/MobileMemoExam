package com.example.mobilememo.util

object InputSanitizer {
    private const val MaxTitleLength = 60
    private const val MaxContentLength = 2_000

    fun cleanTitle(raw: String): String =
        raw.normalize().take(MaxTitleLength)

    fun cleanContent(raw: String): String =
        raw.normalize().take(MaxContentLength)

    fun isSavable(title: String, content: String): Boolean =
        title.isNotBlank() || content.isNotBlank()

    private fun String.normalize(): String =
        replace(Regex("[\\u0000-\\u001F\\u007F]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
