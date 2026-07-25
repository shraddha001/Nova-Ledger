package com.sm.blockchainlearning.util

object PhoneNumberUtils {

    fun toE164(countryCode: String, nationalNumber: String): String? {
        val code = countryCode.trim().let { if (it.startsWith("+")) it else "+$it" }
            .filter { it == '+' || it.isDigit() }
        val digits = nationalNumber.filter { it.isDigit() }
        if (code.length < 2 || digits.length < 8 || digits.length > 15) return null
        return "$code$digits"
    }

    fun formatDisplay(e164: String): String {
        if (e164.length < 6) return e164
        val codeEnd = when {
            e164.startsWith("+91") -> 3
            e164.startsWith("+1") -> 2
            else -> e164.indexOfFirst { it.isDigit() }.let { start ->
                // keep + and up to 3 digit country code heuristic
                (start + 2).coerceAtMost(e164.length)
            }
        }
        val code = e164.take(codeEnd + 1).trimEnd()
        val rest = e164.drop(code.length)
        return "$code ${rest.chunked(5).joinToString(" ")}"
    }
}
