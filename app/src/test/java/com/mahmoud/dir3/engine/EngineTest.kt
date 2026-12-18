package com.mahmoud.dir3.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineTest {
    private fun level(t: String) = MessageAnalyzer.analyze(t).level

    @Test fun otpScamIsCritical() =
        assertEquals(RiskLevel.CRITICAL, level("عميل فودافون كاش العزيز، تم ايقاف محفظتك. ابعتلي الكود اللي وصلك"))

    @Test fun wrongTransferIsHigh() =
        assertTrue(level("انا حولتلك 500 جنيه بالغلط، ممكن ترجعلي الفلوس").ordinal >= RiskLevel.HIGH.ordinal)

    @Test fun legitOtpIsSafe() =
        assertEquals(RiskLevel.SAFE, level("Your OTP is 482913. Do not share this code with anyone."))

    @Test fun legitBankNoticeIsSafe() =
        assertEquals(RiskLevel.SAFE, level("تم خصم مبلغ 350 جنيه من بطاقتك المنتهية 4417 في كارفور"))

    @Test fun officialDomainsAreSafe() {
        listOf("https://www.cibeg.com/en", "google.com", "https://web.vodafone.com.eg/ar", "https://egypt.gov.eg").forEach {
            assertTrue(it, UrlAnalyzer.analyze(it).isOfficial)
        }
    }

    @Test fun phishingDomainsAreCritical() {
        listOf("https://vodafone-cash-gift.xyz/claim", "fawrry.com", "https://instapay-eg.web.app").forEach {
            assertEquals(it, RiskLevel.CRITICAL, UrlAnalyzer.analyze(it).level)
        }
    }

    @Test fun normalWordsAreNotTyposquats() {
        listOf("finance.com", "amazing.com", "apply.com").forEach {
            assertEquals(it, RiskLevel.SAFE, UrlAnalyzer.analyze(it).level)
        }
    }

    @Test fun commonPasswordsAreWeak() {
        listOf("123456", "mahmoud2007", "Ahly1907!", "01012345678").forEach {
            assertEquals(it, 0, PasswordAnalyzer.analyze(it).score)
        }
    }

    @Test fun passphraseIsStrong() = assertEquals(4, PasswordAnalyzer.analyze("Shams-Kora-Bahr-Moz").score)
}
