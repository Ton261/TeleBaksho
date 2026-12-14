package com.drdisagree.teledrive.core.files

object FileNameUtils {

    private val invalidChars = Regex("[\\\\/:*?\"<>|\\x00-\\x1F]")

    fun sanitize(name: String): String {
        val cleaned = invalidChars.replace(name.trim(), "_")
            .trimEnd('.', ' ')
            .take(255)
        return when {
            cleaned.isEmpty() -> "unnamed"
            cleaned == "." || cleaned == ".." || cleaned.all { it == '.' } -> "_"
            else -> cleaned
        }
    }

    /** Splits a relative folder path and removes any empty, ".", or ".." traversal segments. */
    fun sanitizePathSegments(folderPath: String?): List<String> =
        folderPath
            ?.split('/', '\\')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() && !it.all { ch -> ch == '.' } }
            ?.map(::sanitize)
            .orEmpty()

    fun extensionOf(name: String): String = name.substringAfterLast('.', "")

    fun baseNameOf(name: String): String = name.substringBeforeLast('.', name)

    /** Produces "name (1).ext", "name (2).ext", ... until [exists] returns false. */
    fun uniqueName(desired: String, exists: (String) -> Boolean): String {
        if (!exists(desired)) return desired
        val base = baseNameOf(desired)
        val ext = extensionOf(desired)
        var index = 1
        while (true) {
            val candidate = if (ext.isEmpty()) "$base ($index)" else "$base ($index).$ext"
            if (!exists(candidate)) return candidate
            index++
        }
    }
}
