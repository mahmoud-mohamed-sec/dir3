package com.mahmoud.dir3.engine

import java.security.MessageDigest
import kotlin.math.log2
import kotlin.math.pow

data class PasswordReport(
    /** من 0 (ضعيفة جدا) لـ 4 (قوية جدا) */
    val score: Int,
    val label: String,
    val crackTime: String,
    val entropyBits: Double,
    val issues: List<String>,
    val tips: List<String>,
)

/** بيقيّم قوة الباسورد على الجهاز من غير ما يبعته لأي مكان */
object PasswordAnalyzer {

    private val common = setOf(
        "123456", "123456789", "12345678", "1234567", "12345", "1234567890", "111111", "000000", "123123", "654321",
        "password", "password1", "p@ssw0rd", "qwerty", "qwerty123", "abc123", "iloveyou", "admin", "welcome", "letmein",
        "monkey", "dragon", "football", "princess", "sunshine", "master", "login", "passw0rd", "1q2w3e4r", "zaq12wsx",
        "egypt", "egypt123", "masr", "cairo", "alahly", "ahly", "zamalek", "ahly1907", "zamalek1911", "mohamed", "mohammed",
        "ahmed", "mahmoud", "mostafa", "mido", "allah", "bismillah", "112233", "123321", "147258369", "asdasd", "asdfgh",
    )
    private val sequences = listOf("abcdefghijklmnopqrstuvwxyz", "0123456789", "qwertyuiop", "asdfghjkl", "zxcvbnm", "1qaz2wsx")
    private val egyptPhone = Regex("01[0125]\\d{8}")
    private val year = Regex("(19|20)\\d{2}")

    fun analyze(password: String): PasswordReport {
        if (password.isEmpty()) return PasswordReport(0, "اكتب باسورد", "-", 0.0, emptyList(), emptyList())
        val issues = mutableListOf<String>()
        val tips = mutableListOf<String>()
        val lower = password.lowercase()

        var pool = 0
        val hasLower = password.any { it in 'a'..'z' }
        val hasUpper = password.any { it in 'A'..'Z' }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() && it.code < 128 }
        val hasOther = password.any { it.code >= 128 }
        if (hasLower) pool += 26
        if (hasUpper) pool += 26
        if (hasDigit) pool += 10
        if (hasSymbol) pool += 33
        if (hasOther) pool += 40

        var bits = password.length * log2(pool.coerceAtLeast(2).toDouble())

        val deLeeted = lower.replace('@', 'a').replace('0', 'o').replace('1', 'i').replace('3', 'e').replace('$', 's').replace('4', 'a')
        val isCommon = lower in common || deLeeted in common || common.any { lower.length <= it.length + 4 && lower.startsWith(it) && it.length >= 5 }
        if (isCommon) {
            issues += "الباسورد ده من أشهر الباسوردات وأول حاجة بتتجرّب في الاختراق"
            bits = minOf(bits, 10.0)
        }

        val seqHits = sequences.sumOf { seq -> countSequenceChars(lower, seq) }
        if (seqHits >= 4) {
            issues += "فيه تسلسل سهل زي 1234 أو abcd أو qwerty"
            bits -= seqHits * 2.5
        }

        val repeats = password.length - password.toSet().size
        if (password.length >= 4 && password.toSet().size <= password.length / 3) {
            issues += "حروف متكررة كتير"
            bits -= repeats * 2.0
        }

        if (egyptPhone.containsMatchIn(password)) {
            issues += "فيه رقم موبايل، وده سهل حد يعرفه"
            bits -= 25
        } else if (year.containsMatchIn(password)) {
            issues += "فيه سنة (غالبا تاريخ ميلاد)، وده أول حاجة بتتجرب"
            bits -= 8
        }

        if (password.all { it.isDigit() }) {
            issues += "أرقام بس"
            bits -= 6
        }

        if (password.length < 8) issues += "قصير جدا (أقل من 8)"
        if (password.length < 12) tips += "خليه 12 حرف أو أكتر، الطول أهم من التعقيد"
        if (!hasUpper || !hasLower) tips += "اخلط حروف كابيتال وسمول"
        if (!hasSymbol) tips += "زوّد رمز زي ! أو # أو %"
        tips += "أسهل طريقة: 4 كلمات عشوائية ورا بعض، زي: Shams-Kora-Bahr-Moz"
        tips += "متستخدمش نفس الباسورد في أكتر من موقع"

        bits = bits.coerceAtLeast(0.0)
        val score = when {
            bits < 28 -> 0
            bits < 36 -> 1
            bits < 60 -> 2
            bits < 80 -> 3
            else -> 4
        }
        val label = listOf("ضعيف جدا", "ضعيف", "متوسط", "قوي", "قوي جدا")[score]
        return PasswordReport(score, label, crackTime(bits), bits, issues, tips.distinct())
    }

    private fun countSequenceChars(s: String, seq: String): Int {
        var count = 0
        var i = 0
        while (i < s.length - 2) {
            val tri = s.substring(i, i + 3)
            if (seq.contains(tri) || seq.reversed().contains(tri)) { count += 1; i += 1 } else i += 1
        }
        return if (count > 0) count + 2 else 0
    }

    /** الوقت المتوقع للتخمين بجهاز قوي بيجرّب 10 مليار باسورد في الثانية */
    internal fun crackTime(bits: Double): String {
        val seconds = 2.0.pow(bits - 1) / 1e10
        return when {
            seconds < 1 -> "أقل من ثانية"
            seconds < 60 -> "${seconds.toInt()} ثانية"
            seconds < 3600 -> "${(seconds / 60).toInt()} دقيقة"
            seconds < 86400 -> "${(seconds / 3600).toInt()} ساعة"
            seconds < 86400 * 365.0 -> "${(seconds / 86400).toInt()} يوم"
            seconds < 86400 * 365.0 * 1000 -> "${(seconds / (86400 * 365.0)).toInt()} سنة"
            else -> "آلاف السنين"
        }
    }

    /** SHA-1 بالحروف الكبيرة لاستخدامه مع خدمة Have I Been Pwned (بنبعت أول 5 حروف بس) */
    fun sha1Hex(password: String): String =
        MessageDigest.getInstance("SHA-1").digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02X".format(it) }
}
