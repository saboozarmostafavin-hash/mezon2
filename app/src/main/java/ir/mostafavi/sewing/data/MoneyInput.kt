
package ir.mostafavi.sewing.data

/**
 * Safe parser for non-negative toman amounts.
 * Accepts Persian, Arabic and Latin digits.
 * Accepts /, comma and Arabic thousands separators.
 */
object MoneyInput {

    fun parseNonNegative(input: String): Long? {
        val normalized = input.trim().map { ch ->
            when (ch) {
                in '\u06f0'..'\u06f9' ->
                    ('0'.code + ch.code - '\u06f0'.code).toChar()

                in '\u0660'..'\u0669' ->
                    ('0'.code + ch.code - '\u0660'.code).toChar()

                '٬', ',', '/' -> ','
                else -> ch
            }
        }.joinToString("")

        if (normalized.isBlank()) return 0L

        // Accept either plain digits or correctly grouped thousands.
        if (
            !Regex("\\d+(?:,\\d{3})*").matches(normalized) &&
            !normalized.all { it.isDigit() }
        ) {
            return null
        }

        return normalized
            .replace(",", "")
            .toLongOrNull()
            ?.takeIf { it >= 0L }
    }
}
