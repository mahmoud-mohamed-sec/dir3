package com.mahmoud.dir3.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmoud.dir3.Dir3App
import com.mahmoud.dir3.Routes
import com.mahmoud.dir3.data.DeviceChecker
import com.mahmoud.dir3.data.SecurityState
import com.mahmoud.dir3.ui.ActionTile
import com.mahmoud.dir3.ui.Dir3Colors
import com.mahmoud.dir3.ui.ScoreRing
import com.mahmoud.dir3.ui.SectionCard
import com.mahmoud.dir3.ui.scoreColor

private val tips = listOf(
    "مفيش بنك ولا شركة محمول بتطلب منك كود التحقق. اللي يطلبه نصّاب.",
    "لو حد قالك \"حولتلك بالغلط\"، اتأكد من رصيدك من التطبيق نفسه، مش من الرسالة.",
    "متنزّلش أي تطبيق من رابط في رسالة. جوجل بلاي بس.",
    "فعّل التحقق بخطوتين على واتساب من الإعدادات ← الحساب.",
    "حدد أي رسالة مشكوك فيها واختار \"افحص في درع\" من القائمة.",
    "الجوايز اللي محتاجة \"رسوم استلام\" كلها نصب.",
    "البنك مش هيكلمك يطلب تنزّل AnyDesk أو أي برنامج.",
)

@Composable
fun HomeScreen(app: Dir3App, onNavigate: (String) -> Unit, onTab: (String) -> Unit) {
    val context = LocalContext.current
    val checks by SecurityState.checks.collectAsState()
    val loading by SecurityState.loading.collectAsState()
    val history by app.history.items.collectAsState()
    val tip = remember { tips.random() }

    LaunchedEffect(Unit) { SecurityState.ensureLoaded(context) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // سكور الأمان
        SectionCard(onClick = { onNavigate(Routes.DEVICE) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (checks.isEmpty()) {
                    ScoreRing(0, Dir3Colors.Muted, label = if (loading) "بيفحص..." else "")
                } else {
                    val score = DeviceChecker.score(checks)
                    ScoreRing(score, scoreColor(score), label = "من 100")
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("أمان موبايلك", style = MaterialTheme.typography.titleLarge)
                    val problems = checks.count { !it.ok }
                    Text(
                        when {
                            checks.isEmpty() -> "بنفحص الجهاز والتطبيقات..."
                            problems == 0 -> "كله تمام! موبايلك في أمان."
                            else -> "فيه $problems حاجة محتاجة تصليح. دوس عشان تشوفها."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // الفحص السريع
        Button(
            onClick = { onTab(Routes.SCAN) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(Icons.Filled.Search, null)
            Spacer(Modifier.width(8.dp))
            Text("افحص رسالة أو رابط", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = {
                val text = readClipboard(context)
                if (text.isNullOrBlank()) {
                    Toast.makeText(context, "مفيش حاجة منسوخة", Toast.LENGTH_SHORT).show()
                } else {
                    app.pendingScan.value = text
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Icon(Icons.Filled.ContentPaste, null)
            Spacer(Modifier.width(8.dp))
            Text("افحص اللي إنت ناسخه")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile(Icons.Filled.Apps, "التطبيقات", "اكشف التطبيقات الجاسوسة", Dir3Colors.High, Modifier.weight(1f)) { onTab(Routes.APPS) }
            ActionTile(Icons.Filled.Key, "الباسورد", "قوته واتسرب ولا لأ", Dir3Colors.Blue, Modifier.weight(1f)) { onNavigate(Routes.PASSWORD) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile(Icons.Filled.PhoneAndroid, "إعدادات الأمان", "قفل الشاشة والتحديثات", Dir3Colors.Teal, Modifier.weight(1f)) { onNavigate(Routes.DEVICE) }
            ActionTile(Icons.Filled.School, "اتعلم", "أشهر أساليب النصب", Dir3Colors.Medium, Modifier.weight(1f)) { onTab(Routes.LEARN) }
        }

        // الإحصائيات
        SectionCard(onClick = { onNavigate(Routes.HISTORY) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("فحصت ${app.history.totalScans} رسالة ورابط", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "اكتشفنا ${app.history.threatsFound} محاولة نصب" + if (history.isNotEmpty()) " • شوف السجل" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // نصيحة اليوم
        SectionCard(border = Dir3Colors.Medium) {
            Row {
                Icon(Icons.Filled.Lightbulb, null, tint = Dir3Colors.Medium)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("نصيحة", style = MaterialTheme.typography.titleMedium, color = Dir3Colors.Medium)
                    Text(tip, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private fun readClipboard(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
