package ru.solarsolaroff.maxik.ai

/**
 * Masks phone numbers, bank card numbers and e-mail addresses before text is sent
 * to an AI endpoint. On by default, since chat excerpts can contain personal data.
 */
object AiRedactor {
    private val emailRegex = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
    private val cardRegex = Regex("""(?<!\d)\d(?:[ -]?\d){12,18}(?!\d)""")
    private val phoneRegex = Regex("""(?<!\d)(?:\+?7|8)?[\s\-()]*\d{3}[\s\-()]*\d{3}[\s\-]*\d{2}[\s\-]*\d{2}(?!\d)""")

    fun redact(text: String): String {
        var result = emailRegex.replace(text, "[email]")
        result =
            cardRegex.replace(result) { match ->
                val digits = match.value.count { it.isDigit() }
                if (digits in 13..19) "[номер]" else match.value
            }
        result =
            phoneRegex.replace(result) { match ->
                val digits = match.value.count { it.isDigit() }
                if (digits in 10..11) "[телефон]" else match.value
            }
        return result
    }
}
