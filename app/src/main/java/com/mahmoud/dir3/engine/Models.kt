package com.mahmoud.dir3.engine

/** مستويات الخطر من الأقل للأعلى */
enum class RiskLevel(val label: String, val points: Int) {
    SAFE("آمن", 0),
    LOW("انتبه", 10),
    MEDIUM("مشبوه", 25),
    HIGH("خطر عالي", 45),
    CRITICAL("نصب على الأغلب", 70);

    companion object {
        fun fromScore(score: Int): RiskLevel = when {
            score >= 80 -> CRITICAL
            score >= 55 -> HIGH
            score >= 30 -> MEDIUM
            score >= 10 -> LOW
            else -> SAFE
        }

        fun max(a: RiskLevel, b: RiskLevel): RiskLevel = if (a.ordinal >= b.ordinal) a else b
    }
}

/** علامة خطر واحدة اتلقت في المحتوى */
data class Finding(
    val title: String,
    val detail: String,
    val severity: RiskLevel,
)

/** نتيجة فحص رابط واحد */
data class UrlReport(
    val url: String,
    val host: String,
    val level: RiskLevel,
    val findings: List<Finding>,
    val isOfficial: Boolean,
    val officialBrand: String?,
)

/** النتيجة النهائية لفحص رسالة أو رابط */
data class ScanResult(
    val input: String,
    val level: RiskLevel,
    val score: Int,
    val findings: List<Finding>,
    val advice: List<String>,
    val urls: List<UrlReport>,
    val positives: List<String> = emptyList(),
) {
    val headline: String
        get() = when (level) {
            RiskLevel.SAFE -> "مفيش علامات نصب واضحة"
            RiskLevel.LOW -> "فيه حاجات بسيطة تستاهل انتباهك"
            RiskLevel.MEDIUM -> "المحتوى ده مشبوه، اتعامل بحذر"
            RiskLevel.HIGH -> "خطر عالي! متتعاملش مع المحتوى ده"
            RiskLevel.CRITICAL -> "ده نصب على الأغلب! متضغطش ومترُدّش"
        }

    /** نص جاهز للمشاركة عشان تحذّر أهلك وصحابك */
    fun shareText(): String = buildString {
        append("🛡️ تحذير من تطبيق درع\n")
        append("النتيجة: ${level.label} (${score}/100)\n")
        append(headline).append("\n\n")
        findings.take(4).forEach { append("• ${it.title}\n") }
        append("\nمتديش أي كود أو رقم سري لأي حد، حتى لو قال إنه من البنك أو شركة المحمول.")
    }
}

internal fun scoreOf(findings: List<Finding>): Int =
    findings.sumOf { it.severity.points }.coerceIn(0, 100)

internal fun levelOf(findings: List<Finding>): RiskLevel {
    val worst = findings.maxByOrNull { it.severity.ordinal }?.severity ?: RiskLevel.SAFE
    return RiskLevel.max(worst, RiskLevel.fromScore(scoreOf(findings)))
}
