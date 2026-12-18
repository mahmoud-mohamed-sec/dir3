package com.mahmoud.dir3.engine

import java.net.IDN

/** بيفحص الروابط على الجهاز بالكامل من غير ما يبعت حاجة للإنترنت */
object UrlAnalyzer {

    private val withScheme = Regex("""(?i)\b(?:https?://|www\.)[^\s<>"'،؛]+""")
    private val bareDomain = Regex(
        """(?i)(?<![@\w.-])(?:[a-z0-9¡-￿](?:[a-z0-9¡-￿-]{0,61}[a-z0-9¡-￿])?\.)+([a-z]{2,24})(?::\d{2,5})?(?:/[^\s<>"'،؛]*)?"""
    )
    private val ipv4 = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
    private val trailing = charArrayOf('.', ',', ')', '(', '!', '?', '؟', '»', '«', ']', '[', '}', '{', ';', ':', '"', '\'', '،')

    /** يطلّع كل الروابط من أي نص */
    fun extractUrls(text: String): List<String> {
        val found = LinkedHashSet<String>()
        val covered = mutableListOf<IntRange>()
        withScheme.findAll(text).forEach { m ->
            found += m.value.trimEnd(*trailing)
            covered += m.range
        }
        bareDomain.findAll(text).forEach { m ->
            if (covered.any { m.range.first in it }) return@forEach
            val tld = m.groupValues[1].lowercase()
            if (tld in DomainData.knownTlds) found += m.value.trimEnd(*trailing)
        }
        return found.filter { it.length >= 4 }.toList()
    }

    fun analyze(rawUrl: String): UrlReport {
        val url = rawUrl.trim()
        val findings = mutableListOf<Finding>()

        val lower = url.lowercase()
        val schemeEnd = lower.indexOf("://")
        val scheme = if (schemeEnd > 0) lower.substring(0, schemeEnd) else ""
        val rest = if (schemeEnd > 0) url.substring(schemeEnd + 3) else url
        val authorityEnd = rest.indexOfAny(charArrayOf('/', '?', '#')).let { if (it < 0) rest.length else it }
        var authority = rest.substring(0, authorityEnd)
        val pathAndQuery = rest.substring(authorityEnd)

        if (authority.contains('@')) {
            findings += Finding(
                "الرابط فيه علامة @ مخادعة",
                "أي حاجة قبل @ بيتم تجاهلها، والموقع الحقيقي هو اللي بعدها. النصابين بيستخدموا الحيلة دي عشان الرابط يبان رسمي.",
                RiskLevel.HIGH,
            )
            authority = authority.substringAfterLast('@')
        }

        var port: Int? = null
        val colon = authority.lastIndexOf(':')
        if (colon > 0 && authority.substring(colon + 1).all { it.isDigit() } && colon < authority.length - 1) {
            port = authority.substring(colon + 1).toIntOrNull()
            authority = authority.substring(0, colon)
        }

        var host = authority.lowercase().trimEnd('.').removePrefix("www.")
        val displayHost = host

        // حروف غير إنجليزية في الدومين = احتمال تقليد بحروف شبه بعض
        if (host.any { it.code > 127 }) {
            findings += Finding(
                "الدومين فيه حروف مش إنجليزي",
                "ممكن يكون بيقلد موقع معروف بحروف شكلها شبه بعض (زي а الروسي بدل a). ده أسلوب مشهور في التصيد.",
                RiskLevel.HIGH,
            )
            host = runCatching { IDN.toASCII(host, IDN.ALLOW_UNASSIGNED).lowercase() }.getOrDefault(host)
        } else if (host.split('.').any { it.startsWith("xn--") }) {
            val decoded = runCatching { IDN.toUnicode(host) }.getOrDefault(host)
            findings += Finding(
                "دومين مشفّر بطريقة Punycode",
                "الاسم الحقيقي للموقع هو: $decoded — وده غالبا بيستخدم لتقليد مواقع معروفة.",
                RiskLevel.HIGH,
            )
        }

        if (ipv4.matches(host)) {
            findings += Finding(
                "الرابط رقم IP مش اسم موقع",
                "المواقع الرسمية للبنوك والشركات عمرها ما بتبعتلك رابط عبارة عن أرقام بس.",
                RiskLevel.HIGH,
            )
        }

        val official = officialBrand(host)
        val registrable = registrableDomain(host)
        val labels = host.split('.', '-').filter { it.isNotEmpty() }

        if (official == null) {
            // تقليد اسم جهة معروفة
            val impersonated = impersonatedBrand(host, labels)
            if (impersonated != null) {
                val (brand, strong) = impersonated
                findings += Finding(
                    "بيقلد اسم ${brand.nameAr}",
                    "الرابط فيه اسم ${brand.nameAr} بس مش من الموقع الرسمي (${brand.officialDomains.first()}). ده أشهر أسلوب نصب.",
                    if (strong) RiskLevel.CRITICAL else RiskLevel.HIGH,
                )
            } else {
                typosquat(registrable)?.let { (brand, official) ->
                    findings += Finding(
                        "اسم شبه ${brand.nameAr} بس مختلف",
                        "الموقع اسمه \"$registrable\" وده متعمّل يتلخبط مع الرسمي \"$official\". غالبا موقع مزيّف.",
                        RiskLevel.CRITICAL,
                    )
                }
            }

            if (DomainData.shorteners.contains(host)) {
                findings += Finding(
                    "رابط مختصر",
                    "الروابط المختصرة بتخبي الموقع الحقيقي. متفتحوش غير لو واثق في اللي بعته.",
                    RiskLevel.MEDIUM,
                )
            }

            val tld = host.substringAfterLast('.')
            if (tld in DomainData.suspiciousTlds) {
                findings += Finding(
                    "نهاية دومين مشبوهة (.$tld)",
                    "النهاية دي رخيصة جدا وبتستخدم كتير في مواقع النصب والإعلانات المزيفة.",
                    RiskLevel.MEDIUM,
                )
            }

            DomainData.freeHosting.firstOrNull { host == it || host.endsWith(".$it") }?.let {
                findings += Finding(
                    "موقع على استضافة مجانية",
                    "أي حد يقدر يعمل موقع على $it في دقيقة. الجهات الرسمية مش بتستخدم الاستضافات دي.",
                    RiskLevel.MEDIUM,
                )
            }

            if (host.count { it == '.' } >= 4) {
                findings += Finding(
                    "الدومين فيه أجزاء كتير",
                    "الأجزاء الكتير بتستخدم عشان اسم جهة معروفة يظهر في الأول والموقع الحقيقي يتخبى في الآخر.",
                    RiskLevel.MEDIUM,
                )
            }

            if (host.count { it == '-' } >= 3) {
                findings += Finding("الدومين فيه شرط كتير", "الأسماء اللي فيها شرط كتير زي secure-login-update غالبا مزيفة.", RiskLevel.LOW)
            }

            val words = (labels + pathAndQuery.lowercase().split('/', '?', '&', '=', '.', '-', '_'))
                .filter { it in DomainData.phishingPathWords }.distinct()
            if (words.isNotEmpty()) {
                findings += Finding(
                    "كلمات تصيد في الرابط",
                    "الرابط فيه كلمات زي (${words.take(3).joinToString("، ")}) بتستخدم عشان تطلب منك بياناتك.",
                    RiskLevel.MEDIUM,
                )
            }
        }

        if (pathAndQuery.lowercase().substringBefore('?').endsWith(".apk")) {
            findings += Finding(
                "الرابط بينزّل تطبيق من برا جوجل بلاي",
                "ملفات APK من روابط غريبة ممكن تكون فيروسات بتسرق رسايلك وأكواد البنك. نزّل التطبيقات من جوجل بلاي بس.",
                RiskLevel.HIGH,
            )
        }

        if (scheme == "http") {
            findings += Finding("الرابط مش مشفّر (http)", "أي بيانات هتكتبها في الموقع ده ممكن تتسرق في الطريق.", RiskLevel.LOW)
        }

        if (port != null && port != 80 && port != 443) {
            findings += Finding("الرابط بيستخدم بورت غريب ($port)", "المواقع العادية مش بتحتاج بورت خاص في الرابط.", RiskLevel.LOW)
        }

        if (url.length > 150 && official == null) {
            findings += Finding("رابط طويل جدا", "الروابط الطويلة بتستخدم عشان تخبي العنوان الحقيقي.", RiskLevel.LOW)
        }

        return UrlReport(
            url = url,
            host = displayHost,
            level = levelOf(findings),
            findings = findings,
            isOfficial = official != null && findings.none { it.severity.ordinal >= RiskLevel.HIGH.ordinal },
            officialBrand = official,
        )
    }

    /** لو الدومين رسمي يرجع اسم الجهة */
    internal fun officialBrand(host: String): String? {
        DomainData.brands.forEach { brand ->
            if (brand.officialDomains.any { host == it || host.endsWith(".$it") }) return brand.nameAr
        }
        if (DomainData.trustedSuffixes.any { host.endsWith(".$it") }) return "جهة حكومية مصرية"
        return null
    }

    internal fun registrableDomain(host: String): String {
        val parts = host.split('.')
        if (parts.size <= 2) return host
        val lastTwo = parts.takeLast(2).joinToString(".")
        return if (lastTwo in DomainData.secondLevelSuffixes) parts.takeLast(3).joinToString(".") else lastTwo
    }

    /** يرجع الجهة اللي الدومين بيقلدها + هل التقليد قوي (اسم طويل واضح) */
    private fun impersonatedBrand(host: String, labels: List<String>): Pair<Brand, Boolean>? {
        val compact = host.replace(".", "")
        for (brand in DomainData.brands) {
            if (brand.looseTokens.any { compact.contains(it) }) return brand to true
        }
        for (brand in DomainData.brands) {
            if (brand.strictTokens.any { it in labels.dropLast(1) }) return brand to false
        }
        return null
    }

    private fun deLeet(s: String) = s
        .replace('0', 'o').replace('1', 'l').replace('3', 'e').replace('4', 'a')
        .replace('5', 's').replace('7', 't').replace("rn", "m").replace("vv", "w")

    /** يكشف الأسماء اللي فيها غلطة مقصودة زي fawrry أو g00gle */
    private fun typosquat(registrable: String): Pair<Brand, String>? {
        val label = registrable.substringBefore('.')
        if (label.length < 4) return null
        for (brand in DomainData.brands) {
            for (domain in brand.officialDomains) {
                val official = domain.substringBefore('.')
                if (official.length < 5 || label == official) continue
                if (deLeet(label) == official) return brand to domain
                // نفس أول حرف عشان نتجنب كلمات عادية زي finance/binance
                if (label[0] != official[0]) continue
                val d = levenshtein(label, official)
                val suspicious = when {
                    d == 1 && official.length >= 6 -> true
                    d == 1 && official.length == 5 -> label.length > official.length
                    d == 2 && official.length >= 8 -> true
                    else -> false
                }
                if (suspicious) return brand to domain
            }
        }
        return null
    }

    internal fun levenshtein(a: String, b: String): Int {
        if (kotlin.math.abs(a.length - b.length) > 2) return 99
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(cur[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        return prev[b.length]
    }
}
