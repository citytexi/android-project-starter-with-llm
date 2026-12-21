package com.example.starter.konsist

/**
 * The text with comments and string literals blanked out, so a word like `toggleable (` in a KDoc or a
 * `"Color(0x..."` string does not count as code.
 */
internal fun String.codeOnly(): String = blank(keepStrings = false)

/**
 * The text with comments blanked out and string literals kept, for checks that read a literal such as a
 * catalog title. A `//` inside a string is not a comment.
 */
internal fun String.withoutCommentsKeepingStrings(): String = blank(keepStrings = true)

private fun String.blank(keepStrings: Boolean): String {
    val out = StringBuilder(length)
    var i = 0
    while (i < length) {
        val end = skippedEnd(i)
        when {
            end < 0 -> {
                out.append(this[i])
                i++
            }
            keepStrings && !isCommentAt(i) -> {
                out.append(this, i, end)
                i = end
            }
            else -> {
                out.append(" ")
                i = end
            }
        }
    }
    return out.toString()
}

private fun String.isCommentAt(i: Int): Boolean = startsWith("//", i) || startsWith("/*", i)

/** End of the comment or literal that starts at [i], or -1 when [i] is code. */
private fun String.skippedEnd(i: Int): Int =
    when {
        startsWith("//", i) -> endAt(indexOf('\n', i), 0)
        startsWith("/*", i) -> blockCommentEnd(i)
        startsWith("\"\"\"", i) -> endAt(indexOf("\"\"\"", i + 3), 3)
        this[i] == '"' -> stringEnd(i)
        // A char literal such as '"' must not open a string.
        this[i] == '\'' -> endAt(indexOf('\'', i + if (getOrNull(i + 1) == '\\') 3 else 2), 1)
        else -> -1
    }

private fun String.endAt(
    found: Int,
    tokenLength: Int,
): Int = if (found < 0) length else found + tokenLength

/** Index just past the block comment that opens at [start]. Kotlin block comments nest. */
private fun String.blockCommentEnd(start: Int): Int {
    var depth = 0
    var i = start
    while (i < length) {
        when {
            startsWith("/*", i) -> {
                depth++
                i += 2
            }
            startsWith("*/", i) -> {
                depth--
                i += 2
                if (depth == 0) return i
            }
            else -> i++
        }
    }
    return length
}

/** Index just past the `"` string literal that opens at [start], honoring backslash escapes. */
private fun String.stringEnd(start: Int): Int {
    var i = start + 1
    while (i < length && this[i] != '"' && this[i] != '\n') {
        i += if (this[i] == '\\') 2 else 1
    }
    return minOf(i + 1, length)
}
