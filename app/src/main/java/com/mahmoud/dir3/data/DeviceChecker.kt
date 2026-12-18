package com.mahmoud.dir3.data

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class DeviceCheck(
    val title: String,
    val detail: String,
    val ok: Boolean,
    /** النقط اللي بتتخصم من سكور الأمان لو الفحص فشل */
    val penalty: Int,
    val fixLabel: String? = null,
    val fixAction: String? = null,
)

/** فحص إعدادات الموبايل الأساسية اللي بتأثر على أمانك */
object DeviceChecker {

    fun run(context: Context, audit: AuditSummary?): List<DeviceCheck> {
        val checks = mutableListOf<DeviceCheck>()
        val cr = context.contentResolver

        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        checks += if (keyguard.isDeviceSecure) {
            DeviceCheck("قفل الشاشة مفعّل", "كويس، محدش يقدر يفتح موبايلك لو ضاع.", true, 0)
        } else {
            DeviceCheck(
                "مفيش قفل شاشة!", "أي حد يمسك موبايلك يقدر يفتح المحفظة والواتساب. حط PIN أو بصمة.", false, 25,
                "حط قفل", Settings.ACTION_SECURITY_SETTINGS,
            )
        }

        val adb = Settings.Global.getInt(cr, Settings.Global.ADB_ENABLED, 0) == 1
        checks += if (adb) {
            DeviceCheck(
                "تصحيح USB شغال", "ده بيسمح لأي كمبيوتر تتوصل بيه يتحكم في موبايلك. اقفله لو مش مطور.", false, 15,
                "اقفله", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            )
        } else {
            DeviceCheck("تصحيح USB مقفول", "تمام.", true, 0)
        }

        val dev = Settings.Global.getInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        if (dev && !adb) {
            checks += DeviceCheck(
                "خيارات المطور مفتوحة", "مش خطر في حد ذاته، بس اقفلها لو مش محتاجها.", false, 3,
                "افتح الإعدادات", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            )
        }

        val patch = runCatching { LocalDate.parse(Build.VERSION.SECURITY_PATCH) }.getOrNull()
        if (patch != null) {
            val days = ChronoUnit.DAYS.between(patch, LocalDate.now())
            checks += when {
                days <= 120 -> DeviceCheck("تحديثات الأمان حديثة", "آخر تحديث أمان: ${Build.VERSION.SECURITY_PATCH}", true, 0)
                days <= 365 -> DeviceCheck(
                    "تحديث الأمان قديم شوية", "آخر تحديث أمان من ${days / 30} شهر. شوف لو فيه تحديث للموبايل.", false, 8,
                    "دور على تحديث", Settings.ACTION_DEVICE_INFO_SETTINGS,
                )
                else -> DeviceCheck(
                    "تحديث الأمان قديم جدا", "آخر تحديث أمان من أكتر من سنة (${Build.VERSION.SECURITY_PATCH}). الموبايل معرّض لثغرات معروفة.", false, 15,
                    "دور على تحديث", Settings.ACTION_DEVICE_INFO_SETTINGS,
                )
            }
        }

        if (isRooted()) {
            checks += DeviceCheck("الموبايل متعمله روت", "الروت بيلغي حماية أندرويد وبيخلي أي تطبيق خبيث ياخد تحكم كامل.", false, 20)
        }

        if (audit != null) {
            val critical = audit.risky.count { it.level.ordinal >= com.mahmoud.dir3.engine.RiskLevel.HIGH.ordinal }
            checks += if (critical > 0) {
                DeviceCheck("$critical تطبيق خطير على موبايلك", "راجعهم من شاشة التطبيقات وامسح اللي مش عارفه.", false, minOf(40, critical * 20))
            } else {
                DeviceCheck("مفيش تطبيقات خطيرة", "فحصنا ${audit.scannedCount} تطبيق.", true, 0)
            }
        }
        return checks
    }

    fun score(checks: List<DeviceCheck>): Int = (100 - checks.filter { !it.ok }.sumOf { it.penalty }).coerceIn(0, 100)

    fun openFix(context: Context, action: String) {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    }

    private fun isRooted(): Boolean {
        if (Build.TAGS?.contains("test-keys") == true) return true
        val paths = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su", "/data/local/xbin/su", "/data/local/bin/su", "/system/app/Superuser.apk")
        return paths.any { runCatching { File(it).exists() }.getOrDefault(false) }
    }
}
