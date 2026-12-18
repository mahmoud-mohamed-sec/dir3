package com.mahmoud.dir3.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahmoud.dir3.Dir3App
import com.mahmoud.dir3.engine.MessageAnalyzer
import com.mahmoud.dir3.engine.RiskLevel
import com.mahmoud.dir3.engine.ScanResult
import com.mahmoud.dir3.engine.UrlReport
import com.mahmoud.dir3.ui.BulletList
import com.mahmoud.dir3.ui.Dir3Colors
import com.mahmoud.dir3.ui.FindingRow
import com.mahmoud.dir3.ui.LevelChip
import com.mahmoud.dir3.ui.SectionCard
import com.mahmoud.dir3.ui.color

@Composable
fun ScanScreen(app: Dir3App) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var text by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<ScanResult?>(null) }
    val pending by app.pendingScan.collectAsState()

    fun scan() {
        if (text.isBlank()) return
        focus.clearFocus()
        val r = MessageAnalyzer.analyze(text)
        result = r
        app.history.add(r)
    }

    // نص جاي من مشاركة أو من الحافظة: نحطه ونفحصه على طول
    LaunchedEffect(pending) {
        val p = pending ?: return@LaunchedEffect
        text = p
        app.pendingScan.value = null
        scan()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; result = null },
            modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
            placeholder = { Text("الصق هنا الرسالة أو الرابط اللي شاكك فيه...") },
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            trailingIcon = if (text.isNotEmpty()) {
                { IconButton(onClick = { text = ""; result = null }) { Icon(Icons.Filled.Close, "مسح") } }
            } else null,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = cm.primaryClip
                    if (clip != null && clip.itemCount > 0) {
                        text = clip.getItemAt(0).coerceToText(context).toString()
                        scan()
                    }
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.ContentPaste, null)
                Spacer(Modifier.width(6.dp))
                Text("الصق وافحص")
            }
            Button(
                onClick = { scan() },
                enabled = text.isNotBlank(),
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.Shield, null)
                Spacer(Modifier.width(6.dp))
                Text("افحص", fontWeight = FontWeight.Bold)
            }
        }

        if (result == null) {
            SectionCard {
                Text("إزاي تفحص بسرعة من أي تطبيق؟", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                BulletList(
                    listOf(
                        "في الرسايل أو واتساب: حدد النص ← اختار \"افحص في درع\".",
                        "أو دوس مشاركة ← اختار درع.",
                        "الفحص كله بيتم على موبايلك، ومفيش أي رسالة بتطلع برا.",
                    ),
                )
            }
        }

        AnimatedVisibility(visible = result != null, enter = fadeIn() + slideInVertically { it / 6 }) {
            result?.let { ResultView(it, context) }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ResultView(r: ScanResult, context: Context) {
    val c = r.level.color()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(border = c) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    when (r.level) {
                        RiskLevel.SAFE -> Icons.Filled.VerifiedUser
                        RiskLevel.LOW, RiskLevel.MEDIUM -> Icons.Filled.Warning
                        else -> Icons.Filled.GppBad
                    },
                    null, tint = c,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.headline, style = MaterialTheme.typography.titleLarge, color = c)
                }
                LevelChip(r.level)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("درجة الخطر", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(10.dp))
                LinearProgressIndicator(
                    progress = { r.score / 100f },
                    modifier = Modifier.weight(1f).height(8.dp),
                    color = c,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Spacer(Modifier.width(10.dp))
                Text("${r.score}/100", fontWeight = FontWeight.Bold, color = c)
            }
        }

        if (r.findings.isNotEmpty()) {
            SectionCard {
                Text("ليه؟", style = MaterialTheme.typography.titleMedium)
                r.findings.forEachIndexed { i, f ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    FindingRow(f)
                }
            }
        }

        if (r.urls.isNotEmpty()) {
            SectionCard {
                Text("الروابط اللي في الرسالة", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                r.urls.forEach { UrlRow(it) }
            }
        }

        if (r.positives.isNotEmpty()) {
            SectionCard(border = Dir3Colors.Safe) {
                r.positives.forEach {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Dir3Colors.Safe)
                        Spacer(Modifier.width(8.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        SectionCard {
            Text("تعمل إيه؟", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            BulletList(r.advice, color = c)
        }

        if (r.level.ordinal >= RiskLevel.MEDIUM.ordinal) {
            Button(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, r.shareText())
                    }
                    context.startActivity(Intent.createChooser(send, "حذّر أهلك وصحابك"))
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c, contentColor = Dir3Colors.Bg),
            ) {
                Icon(Icons.Filled.Share, null)
                Spacer(Modifier.width(8.dp))
                Text("حذّر أهلك وصحابك", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun UrlRow(u: UrlReport) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Link, null, tint = u.level.color())
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(u.host, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (u.isOfficial) "رسمي: ${u.officialBrand}" else u.findings.firstOrNull()?.title ?: "مفيش علامات خطر واضحة",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LevelChip(u.level)
    }
}
