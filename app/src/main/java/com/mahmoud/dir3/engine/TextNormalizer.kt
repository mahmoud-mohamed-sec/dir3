package com.mahmoud.dir3.engine

/**
 * بيوحّد النص العربي عشان المطابقة تشتغل مهما كانت طريقة الكتابة:
 * أ/إ/آ ← ا ، ة ← ه ، ى ← ي ، الأرقام العربية ← إنجليزي ، شيل التشكيل والتطويل.
 */
object TextNormalizer {
    private val diacritics = Regex("[ً-ٰٟـ]")
    private val spaces = Regex("\\s+")

    fun normalize(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.lowercase()) {
            val c = when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ة' -> 'ه'
                'ى' -> 'ي'
                'ؤ' -> 'و'
                'ئ' -> 'ي'
                in '٠'..'٩' -> '0' + (ch - '٠')
                in '۰'..'۹' -> '0' + (ch - '۰')
                else -> ch
            }
            sb.append(c)
        }
        return sb.toString().replace(diacritics, "").replace(spaces, " ").trim()
    }
}

/** كلمة مفتاحية: العربي بيتطابق كجزء من الكلام، والإنجليزي ككلمة كاملة */
internal class Keyword(raw: String) {
    val text: String = TextNormalizer.normalize(raw)
    private val latinRegex: Regex? =
        if (text.all { it.code < 128 }) Regex("(?<![a-z0-9])" + Regex.escape(text) + "(?![a-z0-9])") else null

    fun matches(normalized: String): Boolean =
        latinRegex?.containsMatchIn(normalized) ?: normalized.contains(text)
}

internal fun keywords(vararg raw: String): List<Keyword> = raw.map { Keyword(it) }
