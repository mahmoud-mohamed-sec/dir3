package com.mahmoud.dir3.data

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import androidx.core.app.NotificationManagerCompat
import com.mahmoud.dir3.engine.Finding
import com.mahmoud.dir3.engine.RiskLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppRisk(
    val packageName: String,
    val label: String,
    val level: RiskLevel,
    val findings: List<Finding>,
    val sideloaded: Boolean,
    val hasAccessibility: Boolean,
)

data class AuditSummary(
    val risky: List<AppRisk>,
    val scannedCount: Int,
    val sideloadedCount: Int,
)

/**
 * بيراجع التطبيقات المتثبتة ويدور على علامات تطبيقات التجسس وسرقة البنوك:
 * خدمة "إمكانية الوصول" شغالة، مشرف جهاز، قراءة الرسايل والإشعارات، وتطبيقات من برا المتجر.
 */
object AppAuditor {

    private val trustedInstallers = setOf(
        "com.android.vending", "com.google.android.feedback", "com.amazon.venezia", "com.huawei.appmarket",
        "com.sec.android.app.samsungapps", "com.xiaomi.market", "com.xiaomi.mipicks", "com.heytap.market",
        "com.oppo.market", "com.vivo.appstore", "com.transsion.phoenix",
    )

    private val sensitive = mapOf(
        "android.permission.READ_CALL_LOG" to "سجل المكالمات",
        "android.permission.RECORD_AUDIO" to "الميكروفون",
        "android.permission.CAMERA" to "الكاميرا",
        "android.permission.ACCESS_FINE_LOCATION" to "مكانك بالظبط",
        "android.permission.READ_CONTACTS" to "جهات الاتصال",
        "android.permission.CALL_PHONE" to "الاتصال بدون إذنك",
    )

    suspend fun audit(context: Context): AuditSummary = withContext(Dispatchers.Default) {
        val pm = context.packageManager
        val packages: List<PackageInfo> = if (Build.VERSION.SDK_INT >= 33) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }

        val accessibility = enabledAccessibilityPackages(context)
        val admins = runCatching {
            (context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager)
                .activeAdmins.orEmpty().map { it.packageName }.toSet()
        }.getOrDefault(emptySet())
        val listeners = runCatching { NotificationManagerCompat.getEnabledListenerPackages(context) }.getOrDefault(emptySet())
        val defaultSms = runCatching { Telephony.Sms.getDefaultSmsPackage(context) }.getOrNull()

        var scanned = 0
        var sideloadedCount = 0
        val risky = mutableListOf<AppRisk>()

        for (pkg in packages) {
            val app = pkg.applicationInfo ?: continue
            val isSystem = app.flags and ApplicationInfo.FLAG_SYSTEM != 0 && app.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP == 0
            if (isSystem || pkg.packageName == context.packageName) continue
            scanned++

            val installer = installerOf(pm, pkg.packageName)
            val sideloaded = installer == null || installer !in trustedInstallers
            if (sideloaded) sideloadedCount++

            val granted = grantedPermissions(pkg)
            val findings = mutableListOf<Finding>()
            val hasAcc = pkg.packageName in accessibility

            if (hasAcc) {
                findings += Finding(
                    "خدمة \"إمكانية الوصول\" شغالة",
                    "التطبيق يقدر يقرا كل اللي على شاشتك ويضغط بدالك، حتى جوه تطبيق البنك. ده أخطر صلاحية وأشهر حاجة بتستخدمها فيروسات سرقة البنوك.",
                    if (sideloaded) RiskLevel.CRITICAL else RiskLevel.MEDIUM,
                )
            }
            if (pkg.packageName in admins) {
                findings += Finding(
                    "مشرف على الجهاز (Device Admin)",
                    "يقدر يقفل الموبايل أو يمسحه أو يمنعك تمسحه.",
                    if (sideloaded) RiskLevel.HIGH else RiskLevel.LOW,
                )
            }
            if (pkg.packageName != defaultSms &&
                ("android.permission.READ_SMS" in granted || "android.permission.RECEIVE_SMS" in granted)
            ) {
                findings += Finding(
                    "بيقرا رسايلك",
                    "يقدر يشوف أكواد التحقق (OTP) اللي بتوصلك من البنك والمحافظ.",
                    if (sideloaded) RiskLevel.HIGH else RiskLevel.LOW,
                )
            }
            if (pkg.packageName in listeners) {
                findings += Finding(
                    "بيقرا إشعاراتك",
                    "يقدر يشوف كل الإشعارات، ومنها أكواد التحقق ورسايل واتساب.",
                    if (sideloaded) RiskLevel.MEDIUM else RiskLevel.LOW,
                )
            }
            if (sideloaded) {
                val sens = granted.mapNotNull { sensitive[it] }
                findings += Finding(
                    "متنزّل من برا المتجر",
                    "التطبيق ده مااتنزلش من جوجل بلاي أو متجر رسمي، فمحدش راجعه." +
                        if (sens.isNotEmpty()) " وواخد صلاحيات: ${sens.joinToString("، ")}." else "",
                    if (sens.size >= 3) RiskLevel.MEDIUM else RiskLevel.LOW,
                )
                if ("android.permission.REQUEST_INSTALL_PACKAGES" in pkg.requestedPermissions.orEmpty()) {
                    findings += Finding("يقدر يثبّت تطبيقات تانية", "ممكن ينزّل برامج تانية من غير ما تاخد بالك.", RiskLevel.LOW)
                }
            }

            if (findings.isEmpty()) continue
            val worst = findings.maxOf { it.severity.ordinal }
            val total = findings.sumOf { it.severity.points }
            val level = RiskLevel.max(RiskLevel.entries[worst], RiskLevel.fromScore(total))

            risky += AppRisk(
                packageName = pkg.packageName,
                label = runCatching { pm.getApplicationLabel(app).toString() }.getOrDefault(pkg.packageName),
                level = level,
                findings = findings.sortedByDescending { it.severity.ordinal },
                sideloaded = sideloaded,
                hasAccessibility = hasAcc,
            )
        }

        AuditSummary(
            risky = risky.sortedWith(compareByDescending<AppRisk> { it.level.ordinal }.thenBy { it.label }),
            scannedCount = scanned,
            sideloadedCount = sideloadedCount,
        )
    }

    private fun installerOf(pm: PackageManager, pkg: String): String? = runCatching {
        if (Build.VERSION.SDK_INT >= 30) {
            val info = pm.getInstallSourceInfo(pkg)
            info.initiatingPackageName ?: info.installingPackageName
        } else {
            @Suppress("DEPRECATION")
            pm.getInstallerPackageName(pkg)
        }
    }.getOrNull()

    private fun grantedPermissions(pkg: PackageInfo): Set<String> {
        val perms = pkg.requestedPermissions ?: return emptySet()
        val flags = pkg.requestedPermissionsFlags ?: return emptySet()
        return perms.indices
            .filter { it < flags.size && flags[it] and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0 }
            .map { perms[it] }
            .toSet()
    }

    private fun enabledAccessibilityPackages(context: Context): Set<String> {
        val raw = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return emptySet()
        return raw.split(':').mapNotNull { it.substringBefore('/').takeIf { p -> p.isNotBlank() } }.toSet()
    }
}
