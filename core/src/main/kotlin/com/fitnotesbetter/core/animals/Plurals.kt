package com.fitnotesbetter.core.animals

/** English plural for an animal name. Only the last word changes, and a parenthesised note is kept. */
internal object Plurals {

    private val unchanged = setOf("sheep", "moose", "bison", "reindeer", "deer", "salmon", "tuna")
    private val irregular = mapOf("wolf" to "wolves", "mouse" to "mice", "goose" to "geese")

    fun of(name: String): String {
        val note = name.indexOf(" (")
        if (note >= 0) return of(name.substring(0, note)) + name.substring(note)

        val words = name.split(" ")
        val last = words.last()
        val lower = last.lowercase()
        val plural = when {
            lower in unchanged -> last
            lower in irregular -> matchCase(irregular.getValue(lower), last)
            lower.endsWith("s") || lower.endsWith("x") || lower.endsWith("ch") || lower.endsWith("sh") -> last + "es"
            lower.length > 1 && lower.endsWith("y") && lower[lower.length - 2] !in "aeiou" -> last.dropLast(1) + "ies"
            else -> last + "s"
        }
        return (words.dropLast(1) + plural).joinToString(" ")
    }

    private fun matchCase(word: String, original: String): String =
        if (original.first().isUpperCase()) word.replaceFirstChar { it.uppercase() } else word
}
