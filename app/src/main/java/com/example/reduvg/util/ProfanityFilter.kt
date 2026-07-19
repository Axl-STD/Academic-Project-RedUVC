package com.example.reduvg.util

object ProfanityFilter {
    private val forbiddenWords = listOf(
        "mierda", "puto", "puta", "pendejo", "pendeja", "estupido", "estupida",
        "idiota", "imbecil", "cabron", "cabrona", "culero", "culera", "maricon",
        "joto", "verga", "chingar", "chinga", "chingado", "chingada", "pinche"
    )

    fun hasProfanity(text: String): Boolean {
        val lowerText = text.lowercase()
        return forbiddenWords.any { lowerText.contains(it) }
    }
}