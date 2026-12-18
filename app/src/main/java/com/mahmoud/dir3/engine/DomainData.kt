package com.mahmoud.dir3.engine

/** جهة معروفة: اسمها بالعربي، دوميناتها الرسمية، والكلمات اللي النصابين بيستخدموها لتقليدها */
internal data class Brand(
    val nameAr: String,
    val officialDomains: List<String>,
    /** كلمات طويلة بتتدور جوه الدومين كجزء منه */
    val looseTokens: List<String> = emptyList(),
    /** كلمات قصيرة بتتطابق بس لو كانت جزء كامل من الدومين (بين نقط أو شرط) */
    val strictTokens: List<String> = emptyList(),
)

internal object DomainData {

    val brands: List<Brand> = listOf(
        // محافظ وخدمات دفع مصرية
        Brand("فودافون / فودافون كاش", listOf("vodafone.com.eg", "vodafone.eg", "vodafone.com"),
            looseTokens = listOf("vodafone", "vodafon", "vfcash", "vf-cash", "vodafonecash"), strictTokens = listOf("vf")),
        Brand("أورنج", listOf("orange.eg", "orange.com"), looseTokens = listOf("orangecash", "orange-cash"), strictTokens = listOf("orange")),
        Brand("اتصالات / e&", listOf("etisalat.eg", "eand.com.eg", "etisalat.com"), looseTokens = listOf("etisalat", "etisalatcash")),
        Brand("WE المصرية للاتصالات", listOf("te.eg"), looseTokens = listOf("telecomegypt", "wepay")),
        Brand("إنستاباي", listOf("ipn.eg", "instapay.eg"), looseTokens = listOf("instapay", "insta-pay", "instapy")),
        Brand("فوري", listOf("fawry.com", "myfawry.com"), looseTokens = listOf("fawry", "fawri", "myfawry")),
        Brand("فاليو", listOf("valu.com.eg"), strictTokens = listOf("valu")),
        Brand("تيلدا", listOf("telda.app", "telda.com"), looseTokens = listOf("telda")),
        Brand("ميزة", listOf("meeza.digital"), looseTokens = listOf("meeza")),

        // بنوك
        Brand("البنك التجاري الدولي CIB", listOf("cibeg.com"), looseTokens = listOf("cibeg", "cib-eg", "cibbank"), strictTokens = listOf("cib")),
        Brand("بنك مصر", listOf("banquemisr.com"), looseTokens = listOf("banquemisr", "banque-misr", "bankmisr", "bank-misr", "bmisr")),
        Brand("البنك الأهلي المصري", listOf("nbe.com.eg"), looseTokens = listOf("alahly", "al-ahly", "ahlybank", "nbebank"), strictTokens = listOf("nbe", "ahly")),
        Brand("بنك QNB", listOf("qnb.com.eg", "qnbalahli.com", "qnb.com"), looseTokens = listOf("qnbalahli"), strictTokens = listOf("qnb")),
        Brand("بنك القاهرة", listOf("bdc.com.eg"), looseTokens = listOf("banqueducaire", "bankofcairo")),
        Brand("HSBC", listOf("hsbc.com.eg", "hsbc.com"), looseTokens = listOf("hsbc")),
        Brand("البنك العربي الأفريقي", listOf("aaib.com"), strictTokens = listOf("aaib")),
        Brand("البنك المركزي المصري", listOf("cbe.org.eg"), looseTokens = listOf("centralbank"), strictTokens = listOf("cbe")),
        Brand("البريد المصري", listOf("egyptpost.gov.eg", "egyptpost.org"), looseTokens = listOf("egyptpost", "egypt-post")),

        // منصات عالمية
        Brand("واتساب", listOf("whatsapp.com", "whatsapp.net", "wa.me"), looseTokens = listOf("whatsapp", "whatsap", "watsapp")),
        Brand("فيسبوك / ميتا", listOf("facebook.com", "fb.com", "fb.me", "meta.com", "messenger.com"), looseTokens = listOf("facebook", "faceb00k"), strictTokens = listOf("fb")),
        Brand("إنستجرام", listOf("instagram.com"), looseTokens = listOf("instagram", "instagrarn")),
        Brand("جوجل", listOf("google.com", "google.com.eg", "youtube.com", "youtu.be", "gmail.com", "goo.gl", "g.co", "android.com"), looseTokens = listOf("google", "gmail")),
        Brand("آبل", listOf("apple.com", "icloud.com"), looseTokens = listOf("icloud", "appleid", "apple-id"), strictTokens = listOf("apple")),
        Brand("مايكروسوفت", listOf("microsoft.com", "live.com", "outlook.com", "office.com", "microsoftonline.com"), looseTokens = listOf("microsoft", "outlook", "office365")),
        Brand("باي بال", listOf("paypal.com", "paypal.me"), looseTokens = listOf("paypal", "paypa1")),
        Brand("أمازون", listOf("amazon.eg", "amazon.com", "amazon.sa", "amazon.ae"), looseTokens = listOf("amazon", "amaz0n")),
        Brand("نون", listOf("noon.com"), strictTokens = listOf("noon")),
        Brand("جوميا", listOf("jumia.com.eg", "jumia.com"), looseTokens = listOf("jumia")),
        Brand("نتفليكس", listOf("netflix.com"), looseTokens = listOf("netflix", "netf1ix")),
        Brand("تيك توك", listOf("tiktok.com"), looseTokens = listOf("tiktok")),
        Brand("تيليجرام", listOf("telegram.org", "t.me", "telegram.me"), looseTokens = listOf("telegram")),
        Brand("بينانس", listOf("binance.com"), looseTokens = listOf("binance")),
        Brand("إكس / تويتر", listOf("x.com", "twitter.com", "t.co")),
        Brand("لينكدإن", listOf("linkedin.com", "lnkd.in"), looseTokens = listOf("linkedin")),
    )

    /** نهايات مواقع حكومية ماحدش يقدر يسجلها غير الجهات الرسمية */
    val trustedSuffixes = listOf("gov.eg", "edu.eg", "eg.gov")

    val shorteners = setOf(
        "bit.ly", "tinyurl.com", "cutt.ly", "is.gd", "ow.ly", "rebrand.ly", "shorturl.at", "tiny.cc",
        "rb.gy", "s.id", "t.ly", "bit.do", "shrtco.de", "v.gd", "clck.ru", "qrco.de", "shorturl.asia",
        "u.to", "buff.ly", "tr.ee", "rebrandly.com", "short.gy", "urlz.fr", "x.gd", "surl.li",
    )

    val suspiciousTlds = setOf(
        "xyz", "top", "click", "live", "icu", "buzz", "rest", "monster", "cfd", "sbs", "cyou", "quest",
        "zip", "mov", "work", "loan", "win", "bid", "gq", "ml", "cf", "ga", "tk", "pw", "su", "kim",
        "country", "stream", "download", "racing", "review", "party", "date", "faith", "cam", "lol", "bond",
    )

    val freeHosting = listOf(
        "000webhostapp.com", "weebly.com", "wixsite.com", "blogspot.com", "firebaseapp.com", "web.app",
        "netlify.app", "vercel.app", "github.io", "pages.dev", "glitch.me", "ngrok.io", "ngrok-free.app",
        "herokuapp.com", "repl.co", "sites.google.com", "carrd.co", "webflow.io", "framer.website",
        "trycloudflare.com", "workers.dev", "surge.sh", "godaddysites.com", "square.site", "mystrikingly.com",
    )

    /** دومينات من مستويين زي com.eg عشان نعرف الجزء المسجّل الحقيقي */
    val secondLevelSuffixes = setOf(
        "com.eg", "gov.eg", "org.eg", "net.eg", "edu.eg", "sci.eg", "co.uk", "org.uk", "com.sa", "gov.sa",
        "com.ae", "co.ae", "com.kw", "com.qa", "com.tr", "com.br", "co.in", "com.au", "co.jp", "github.io",
        "blogspot.com", "firebaseapp.com", "web.app", "netlify.app", "vercel.app", "pages.dev", "herokuapp.com",
    )

    val phishingPathWords = setOf(
        "login", "signin", "sign-in", "verify", "verification", "update", "secure", "account", "wallet",
        "bonus", "gift", "prize", "claim", "otp", "confirm", "unlock", "suspend", "suspended", "reward",
        "refund", "kyc", "billing", "payment", "authenticate", "recover", "activation", "free-cash",
    )

    /** كلمات معروفة في الدومينات عشان نفرق بين اسم الجهة وكلمة عادية */
    val knownTlds = setOf(
        "com", "net", "org", "eg", "info", "io", "co", "me", "app", "dev", "biz", "us", "uk", "sa", "ae",
        "ly", "gl", "be", "ru", "de", "fr", "in", "tv", "cc", "gd", "to", "site", "online", "store", "shop",
        "link", "space", "tech", "website", "digital", "news", "pro", "fun", "art", "page", "fyi", "ws", "la",
    ) + suspiciousTlds
}
