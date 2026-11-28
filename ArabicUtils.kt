package com.shafii.encyclopedia.data

object ArabicUtils {

    private val DIACRITICS_REGEX = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
    private val PUNCTUATION_REGEX = Regex("[^\\p{L}\\p{N}\\s]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    /**
     * Normalizes Arabic text identically to how `normalized_title` and `search_index`
     * are indexed in `shafii_encyclopedia_master.db`.
     */
    fun normalizeArabic(input: String): String {
        if (input.isBlank()) return ""
        val sb = StringBuilder(input.length)
        val stripped = DIACRITICS_REGEX.replace(input, "")
        for (ch in stripped) {
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> sb.append(ch)
            }
        }
        return WHITESPACE_REGEX.replace(
            PUNCTUATION_REGEX.replace(sb.toString(), " "),
            " "
        ).trim()
    }

    /**
     * Converts a normalized user query into a safe SQLite FTS4 MATCH expression
     * supporting prefix matching on each token (e.g. "ماء مستعمل" -> "ماء* مستعمل*").
     */
    fun toFts4Query(rawQuery: String): String {
        val normalized = normalizeArabic(rawQuery)
        if (normalized.isBlank()) return ""
        val tokens = normalized.split(" ").filter { it.isNotBlank() }
        return tokens.joinToString(" ") { token ->
            val safe = token.replace("\"", "").replace("*", "")
            if (safe.length >= 2) "$safe*" else safe
        }
    }

    fun formatEvidenceType(raw: String): String = when (raw.trim().lowercase()) {
        "quran" -> "قرآن كريم"
        "sunnah" -> "سنة نبوية"
        "ijma" -> "إجماع"
        "qiyas" -> "قياس"
        "istidlal" -> "استدلال وتعليل"
        "athar" -> "أثر"
        "urf" -> "عرف"
        "lughah" -> "تأصيل لغوي"
        else -> raw.trim()
    }

    fun formatOpinionCategory(raw: String): String = when (raw.trim().lowercase()) {
        "relied_upon" -> "المعتمد في المذهب"
        "jadid", "imam_new" -> "القول الجديد"
        "qadim" -> "القول القديم"
        "mutaqaddimin", "early_ashab" -> "طبقة المتقدمين"
        "ashab", "companion_choice" -> "اختيار الأصحاب"
        "awjuh_turuq" -> "الأوجه والطرق"
        "mutaakhkhirin" -> "طبقة المتأخرين"
        "muhaqqiqin" -> "تحقيق المحققين"
        "contemporary" -> "اجتهاد معاصر"
        else -> raw
    }

    fun formatQuotationType(raw: String): String = when (raw.trim().lowercase()) {
        "direct_quote" -> "نص منقول حرفياً"
        "paraphrase" -> "نقل بالمعنى"
        "scholarly_attribution" -> "نسبة علمية"
        "editorial_conclusion" -> "تحرير وتلخيص"
        else -> raw
    }

    fun formatCitationType(raw: String): String = when (raw.trim().lowercase()) {
        "primary" -> "مصدر أصلي"
        "secondary" -> "مصدر ناقل"
        "comparative" -> "مصدر مقارن"
        else -> raw
    }

    fun formatEntityType(raw: String): String = when (raw.trim().lowercase()) {
        "issue" -> "مسألة فقهية"
        "scholar" -> "عالم وفقيه"
        "reference" -> "مرجع وكتاب"
        "terminology" -> "مصطلح شافعي"
        else -> raw
    }

    fun toArabicDigits(value: Int): String = toArabicDigits(value.toString())

    fun toArabicDigits(text: String): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') sb.append(arabicDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }
}
