package com.mahmoud.dir3.engine

/**
 * بيحلل رسايل SMS وواتساب والإيميلات ويدور على أساليب النصب المنتشرة في مصر والوطن العربي.
 * الفحص كله بيتم على الموبايل، مفيش أي نص بيتبعت لأي سيرفر.
 */
object MessageAnalyzer {

    private enum class Signal { CODE_REQUEST, CODE_WORD, PRIZE, URGENCY, CREDENTIALS, WRONG_TRANSFER, IMPERSONATION,
        INVESTMENT, DELIVERY, REMOTE_ACCESS, RELATIVE, LOAN, SEND_MONEY }

    private val patterns: Map<Signal, List<Keyword>> = mapOf(
        Signal.CODE_REQUEST to keywords(
            "ابعتلي الكود", "ابعت الكود", "ابعتلنا الكود", "قولي الكود", "قولي الرقم اللي جالك", "الكود اللي وصلك",
            "الكود اللي جالك", "الرساله اللي جاتلك", "ابعتلي الرساله", "ارسل الرمز", "ارسل الكود", "زودنا بالرمز",
            "اكتب الكود", "share the code", "send the code", "send me the code", "send otp", "share otp", "ab3atly el code",
            "ابعتلي رقم التفعيل",
        ),
        Signal.CODE_WORD to keywords(
            "كود التحقق", "رمز التحقق", "كود التفعيل", "رمز التفعيل", "رمز الدخول", "كلمه المرور لمره واحده",
            "otp", "verification code", "one time password", "one-time password", "رقم سري مؤقت",
        ),
        Signal.PRIZE to keywords(
            "مبروك", "كسبت", "فزت", "ربحت", "جائزه", "جايزه", "الفائز", "الكسبان", "تم اختيارك", "تم اختيار رقمك",
            "دخلت السحب", "السحب الشهري", "في السحب علي", "هديه مجانيه", "هديتك", "congratulations", "you won", "you have won", "winner", "prize", "free gift",
            "مليون جنيه", "الف جنيه هديه", "رصيد مجاني", "ميجا مجانا", "جيجا مجانا",
        ),
        Signal.URGENCY to keywords(
            "خلال 24 ساعه", "خلال 48 ساعه", "خلال ساعه", "فورا", "حالا", "في اسرع وقت", "اخر فرصه", "اخر يوم",
            "سيتم ايقاف", "سيتم اغلاق", "سيتم تعليق", "هيتقفل", "هيتوقف", "هيتلغي", "تم ايقاف", "تم تعليق", "تم تجميد",
            "تم حظر", "متوقف مؤقتا", "urgent", "immediately", "suspended", "blocked", "will be closed", "last chance",
            "expire today", "act now",
        ),
        Signal.CREDENTIALS to keywords(
            "الرقم السري", "رقمك السري", "كلمه السر", "كلمه المرور", "الباسورد", "باسوردك", "رقم البطاقه", "رقم الكارت",
            "بيانات البطاقه", "بيانات الكارت", "تاريخ الانتهاء", "cvv", "pin", "password", "card number", "الرقم القومي",
            "صوره البطاقه", "حدث بياناتك", "تحديث بياناتك", "تحديث البيانات", "تأكيد بياناتك", "update your information",
            "verify your account", "confirm your identity",
        ),
        Signal.WRONG_TRANSFER to keywords(
            "حولتلك بالغلط", "حولت لك بالغلط", "اتحولك بالغلط", "اتبعتلك بالغلط", "بعتلك فلوس بالغلط", "تحويل بالغلط",
            "تحويل بالخطا", "تم التحويل بالخطا", "رجعلي الفلوس", "رجعلي المبلغ", "رجع الفلوس", "ارجعلي الرصيد",
            "شحنتلك رصيد بالغلط", "حولت على رقمك بالغلط",
        ),
        Signal.IMPERSONATION to keywords(
            "خدمه العملاء", "فودافون كاش", "اورنج كاش", "اتصالات كاش", "وي باي", "انستاباي", "انستا باي", "فوري",
            "البنك الاهلي", "بنك مصر", "البنك المركزي", "cib", "الادراه", "اداره الامن", "مصلحه الضرائب", "البريد المصري",
            "مباحث", "النيابه", "الجمارك", "customer service", "your bank", "bank account", "حسابك البنكي", "محفظتك",
            "حساب المحفظه", "فيزتك", "بطاقتك", "الكارت بتاعك", "حسابك", "account",
        ),
        Signal.INVESTMENT to keywords(
            "ربح يومي", "ارباح يوميه", "دخل يومي", "استثمار مضمون", "ربح مضمون", "عائد مضمون", "ضاعف فلوسك",
            "فلوسك هتتضاعف", "اشتغل من البيت", "شغل اونلاين", "شغل من الموبايل", "لايك واكسب", "تقييم واكسب",
            "مهام بسيطه", "عملات رقميه", "بيتكوين", "تداول", "فوركس", "usdt", "crypto", "forex", "guaranteed profit",
            "daily profit", "work from home", "earn money", "invest now", "ساعه في اليوم", "بدون راس مال",
        ),
        Signal.DELIVERY to keywords(
            "شحنتك", "طردك", "الطرد", "رسوم توصيل", "رسوم الشحن", "رسوم جمارك", "رسوم جمركيه", "تعذر التوصيل",
            "اعاده جدوله التوصيل", "your package", "your parcel", "delivery fee", "customs fee", "shipment",
        ),
        Signal.REMOTE_ACCESS to keywords(
            "anydesk", "any desk", "teamviewer", "team viewer", "rustdesk", "quicksupport", "نزل برنامج", "نزل تطبيق",
            "حمل التطبيق", "حمل البرنامج", "ثبت التطبيق", "apk", "شارك الشاشه", "مشاركه الشاشه", "screen share",
            "install this app",
        ),
        Signal.RELATIVE to keywords(
            "ده رقمي الجديد", "دا رقمي الجديد", "رقمي الجديد", "غيرت رقمي", "موبايلي اتسرق", "موبايلي وقع",
            "انا في مشكله", "انا في ورطه", "متقولش لحد", "محتاج فلوس ضروري", "محتاجه فلوس ضروري", "this is my new number",
            "i'm in trouble",
        ),
        Signal.LOAN to keywords(
            "قرض فوري", "قرض بدون ضمانات", "تمويل فوري", "سلفه فوريه", "قرض بدون فوايد", "بدون استعلام", "instant loan",
        ),
        Signal.SEND_MONEY to keywords(
            "حول", "حولي", "ابعت فلوس", "ابعتلي فلوس", "ادفع", "اشحن", "رسوم", "مبلغ", "تحويل", "transfer", "pay now",
            "send money",
        ),
    )

    fun analyze(input: String): ScanResult {
        val text = input.trim()
        val normalized = TextNormalizer.normalize(text)
        val hits: Map<Signal, List<String>> = patterns.mapValues { (_, kws) ->
            kws.filter { it.matches(normalized) }.map { it.text }
        }.filterValues { it.isNotEmpty() }
        fun has(s: Signal) = s in hits

        val urls = UrlAnalyzer.extractUrls(text).map { UrlAnalyzer.analyze(it) }
        val findings = mutableListOf<Finding>()
        val advice = linkedSetOf<String>()

        val codeAsked = has(Signal.CODE_REQUEST) || (has(Signal.CODE_WORD) && (has(Signal.SEND_MONEY) || has(Signal.IMPERSONATION)) && normalized.contains("ابعت"))
        if (codeAsked) {
            findings += Finding(
                "بيطلب منك كود التحقق (OTP)",
                "مفيش بنك ولا شركة محمول ولا أي جهة رسمية بتطلب منك الكود اللي بيوصلك. اللي معاه الكود يقدر يدخل على حسابك أو محفظتك.",
                RiskLevel.CRITICAL,
            )
            advice += "متديش الكود لأي حد مهما قال إنه مين."
        } else if (has(Signal.CODE_WORD) && !has(Signal.URGENCY) && urls.isEmpty()) {
            // رسالة OTP عادية من خدمة حقيقية
        } else if (has(Signal.CODE_WORD)) {
            findings += Finding("الرسالة بتتكلم عن كود تحقق", "لو حد كلمك بعد الرسالة دي وطلب الكود، ده نصّاب.", RiskLevel.MEDIUM)
        }

        if (has(Signal.WRONG_TRANSFER)) {
            findings += Finding(
                "نصبة \"حولتلك بالغلط\"",
                "النصاب بيبعت رسالة تحويل مزيفة أو بيحوّل فعلا من حساب مسروق، وبعدين يطلب ترجّع الفلوس. ارجع لرصيدك الحقيقي من التطبيق أو بكود الشركة، ومترجعش أي فلوس بنفسك.",
                RiskLevel.HIGH,
            )
            advice += "اتأكد من رصيدك من تطبيق البنك أو المحفظة نفسه، مش من الرسالة."
            advice += "لو فيه تحويل حقيقي بالغلط، الشركة هي اللي ترجّعه، مش إنت."
        }

        val prizeOnlyCongrats = hits[Signal.PRIZE]?.all { it == "مبروك" } == true && !has(Signal.SEND_MONEY) && urls.isEmpty()
        if (has(Signal.PRIZE) && !prizeOnlyCongrats) {
            val severity = if (has(Signal.SEND_MONEY) || has(Signal.CREDENTIALS) || urls.isNotEmpty()) RiskLevel.HIGH else RiskLevel.MEDIUM
            findings += Finding(
                "وعد بجايزة أو مكسب",
                "إنك تكسب في سحب إنت مدخلتوش = نصب. الخطوة الجاية دايما بتبقى \"ادفع رسوم\" أو \"ابعت الكود\".",
                severity,
            )
            advice += "متدفعش أي رسوم عشان تستلم جايزة."
        }

        if (has(Signal.CREDENTIALS)) {
            findings += Finding(
                "بيطلب بيانات حساسة",
                "الرسالة بتطلب أو بتلمّح لبيانات زي: ${hits[Signal.CREDENTIALS]!!.take(2).joinToString("، ")}. البنوك عمرها ما بتطلب البيانات دي في رسالة أو مكالمة.",
                if (has(Signal.URGENCY) || urls.isNotEmpty() || has(Signal.IMPERSONATION)) RiskLevel.HIGH else RiskLevel.MEDIUM,
            )
            advice += "متكتبش الرقم السري أو بيانات الكارت في أي رابط جالك في رسالة."
        }

        if (has(Signal.URGENCY)) {
            findings += Finding(
                "ضغط وتهديد بالوقت",
                "\"حسابك هيتقفل\" و\"خلال 24 ساعة\" أسلوب عشان يخليك تتصرف بسرعة من غير ما تفكر.",
                if (has(Signal.IMPERSONATION) || urls.isNotEmpty()) RiskLevel.MEDIUM else RiskLevel.LOW,
            )
        }

        if (has(Signal.IMPERSONATION) && (has(Signal.URGENCY) || has(Signal.CREDENTIALS) || codeAsked || urls.any { !it.isOfficial })) {
            findings += Finding(
                "بينتحل صفة جهة رسمية",
                "الرسالة بتدّعي إنها من (${hits[Signal.IMPERSONATION]!!.first()}). اتصل بالجهة بنفسك من الرقم الرسمي، متردش على الرسالة.",
                RiskLevel.MEDIUM,
            )
            advice += "كلّم البنك أو الشركة من الرقم المكتوب على الكارت أو في التطبيق الرسمي."
        }

        if (has(Signal.INVESTMENT)) {
            findings += Finding(
                "استثمار أو شغل بأرباح مضمونة",
                "مفيش ربح مضمون. شغل \"اعمل لايك واكسب\" والاستثمار بأرباح يومية بيبدأ بمكسب صغير وبعدين يطلب منك تدفع مبالغ أكبر وتختفي.",
                if (has(Signal.SEND_MONEY) || urls.isNotEmpty()) RiskLevel.HIGH else RiskLevel.MEDIUM,
            )
            advice += "متحولش فلوس لأي حد عشان \"تفتح حساب\" أو \"تسحب أرباحك\"."
        }

        if (has(Signal.DELIVERY) && (urls.isNotEmpty() || has(Signal.SEND_MONEY))) {
            findings += Finding(
                "رسالة شحنة مزيفة",
                "رسايل \"طردك متعطل، ادفع رسوم بسيطة\" هدفها تسرق بيانات الكارت بتاعك.",
                RiskLevel.HIGH,
            )
            advice += "تابع شحنتك من تطبيق أو موقع الشركة اللي اشتريت منها، مش من رابط في رسالة."
        }

        if (has(Signal.REMOTE_ACCESS)) {
            findings += Finding(
                "بيطلب تنزّل برنامج أو تشارك شاشتك",
                "برامج زي AnyDesk وTeamViewer والتطبيقات من برا جوجل بلاي بتدي النصاب تحكم كامل في موبايلك وتطبيق البنك.",
                if (has(Signal.IMPERSONATION) || has(Signal.SEND_MONEY)) RiskLevel.CRITICAL else RiskLevel.HIGH,
            )
            advice += "متنزّلش أي برنامج حد طلبه منك في مكالمة أو رسالة."
        }

        if (has(Signal.RELATIVE)) {
            findings += Finding(
                "حد بيقول إنه قريبك من رقم جديد",
                "كلّم قريبك على رقمه القديم أو اسأله سؤال محدش يعرفه غيركم قبل ما تبعت أي فلوس.",
                if (has(Signal.SEND_MONEY)) RiskLevel.HIGH else RiskLevel.MEDIUM,
            )
            advice += "اتصل بالشخص على رقمه المعروف قبل ما تحوّل أي حاجة."
        }

        if (has(Signal.LOAN)) {
            findings += Finding(
                "قرض فوري من غير ضمانات",
                "عروض القروض السريعة اللي بتطلب \"رسوم فتح ملف\" الأول نصب منتشر جدا.",
                if (has(Signal.SEND_MONEY)) RiskLevel.HIGH else RiskLevel.MEDIUM,
            )
        }

        // دمج نتايج الروابط
        urls.filter { it.level.ordinal >= RiskLevel.MEDIUM.ordinal }.forEach { r ->
            findings += Finding(
                "رابط ${r.level.label}: ${r.host}",
                r.findings.maxByOrNull { it.severity.ordinal }?.detail ?: "",
                r.level,
            )
        }
        urls.filter { it.level == RiskLevel.LOW }.takeIf { it.isNotEmpty() && findings.isNotEmpty() }?.forEach { r ->
            findings += Finding("رابط محتاج حذر: ${r.host}", r.findings.first().detail, RiskLevel.LOW)
        }
        if (urls.any { !it.isOfficial } && findings.any { it.severity.ordinal >= RiskLevel.MEDIUM.ordinal }) {
            advice += "متفتحش الرابط. لو عايز تتأكد ادخل على التطبيق الرسمي بنفسك."
        }

        val positives = urls.filter { it.isOfficial && it.level == RiskLevel.SAFE }
            .map { "الرابط ${it.host} من الموقع الرسمي لـ ${it.officialBrand}" }

        var level = levelOf(findings)
        // لو الرسالة عبارة عن رابط واحد بس، النتيجة هي نتيجة الرابط
        if (findings.isEmpty() && urls.size == 1 && text.length <= urls[0].url.length + 3) {
            findings += urls[0].findings
            level = urls[0].level
        }

        when {
            level == RiskLevel.SAFE -> advice += "مفيش علامات نصب واضحة، بس برضه متديش أي كود أو رقم سري لأي حد."
            level.ordinal >= RiskLevel.HIGH.ordinal -> {
                advice += "اعمل بلوك للرقم ومترُدّش عليه."
                advice += "لو اديت أي بيانات خلاص، كلّم البنك فورا واقفل الكارت أو غيّر الرقم السري."
            }
        }

        return ScanResult(
            input = text,
            level = level,
            score = scoreOf(findings).let { if (level == RiskLevel.SAFE) it.coerceAtMost(9) else it.coerceAtLeast(level.points) },
            findings = findings.sortedByDescending { it.severity.ordinal },
            advice = advice.toList(),
            urls = urls,
            positives = positives,
        )
    }
}
