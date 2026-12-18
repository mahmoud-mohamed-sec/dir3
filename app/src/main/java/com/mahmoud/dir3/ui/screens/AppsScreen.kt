package com.mahmoud.dir3.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mahmoud.dir3.data.AppRisk
import com.mahmoud.dir3.data.SecurityState
import com.mahmoud.dir3.engine.RiskLevel
import com.mahmoud.dir3.ui.Dir3Colors
import com.mahmoud.dir3.ui.FindingRow
import com.mahmoud.dir3.ui.LevelChip
import com.mahmoud.dir3.ui.SectionCard
import com.mahmoud.dir3.ui.color
import kotlinx.coroutines.launch

@Composable
fun AppsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audit by SecurityState.audit.collectAsState()
    val loading by SecurityState.loading.collectAsState()
    var showLow by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { SecurityState.ensureLoaded(context) }
    // لما يرجع من شاشة إلغاء التثبيت نعيد الفحص
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (SecurityState.audit.value != null) scope.launch { SecurityState.refresh(context) }
    }

    val a = audit
    if (a == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("بنفحص التطبيقات اللي على موبايلك...")
            }
        }
        return
    }

    val important = a.risky.filter { it.level.ordinal >= RiskLevel.MEDIUM.ordinal }
    val minor = a.risky.filter { it.level.ordinal < RiskLevel.MEDIUM.ordinal }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionCard(border = if (important.isEmpty()) Dir3Colors.Safe else Dir3Colors.Critical) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.VerifiedUser, null,
                        tint = if (important.isEmpty()) Dir3Colors.Safe else Dir3Colors.Critical,
                        modifier = Modifier.size(36.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (important.isEmpty()) "مفيش تطبيقات خطيرة" else "${important.size} تطبيق محتاج تراجعه",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            "فحصنا ${a.scannedCount} تطبيق • ${a.sideloadedCount} متنزّل من برا المتجر",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = { scope.launch { SecurityState.refresh(context) } }) {
                            Icon(Icons.Filled.Refresh, "إعادة الفحص")
                        }
                    }
                }
                if (important.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "لو فيه تطبيق مش فاكر إنك نزّلته، أو واخد \"إمكانية الوصول\" ومش محتاجها، امسحه على طول.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        items(important, key = { it.packageName }) { AppCard(it, context) }

        if (minor.isNotEmpty()) {
            item {
                OutlinedButton(onClick = { showLow = !showLow }, modifier = Modifier.fillMaxWidth()) {
                    Icon(if (showLow) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (showLow) "اخفي التطبيقات الأقل خطورة" else "اعرض ${minor.size} تطبيق للعلم بس")
                }
            }
            if (showLow) items(minor, key = { it.packageName }) { AppCard(it, context) }
        }
    }
}

@Composable
private fun AppCard(app: AppRisk, context: Context) {
    var expanded by remember { mutableStateOf(app.level.ordinal >= RiskLevel.HIGH.ordinal) }
    val icon = remember(app.packageName) {
        runCatching { context.packageManager.getApplicationIcon(app.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    SectionCard(onClick = { expanded = !expanded }, border = if (app.level.ordinal >= RiskLevel.HIGH.ordinal) app.level.color() else null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Image(icon, null, Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)))
            } else {
                Icon(Icons.Filled.Android, null, Modifier.size(42.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, style = MaterialTheme.typography.titleMedium)
                Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            LevelChip(app.level)
        }
        if (expanded) {
            Spacer(Modifier.height(4.dp))
            app.findings.forEach { FindingRow(it) }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val i = Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))
                        runCatching { context.startActivity(i) }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Dir3Colors.Critical, contentColor = Dir3Colors.Text),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) { Text("امسح التطبيق") }
                OutlinedButton(
                    onClick = {
                        val action = if (app.hasAccessibility) Settings.ACTION_ACCESSIBILITY_SETTINGS else Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                        val i = Intent(action)
                        if (!app.hasAccessibility) i.data = Uri.parse("package:${app.packageName}")
                        runCatching { context.startActivity(i) }
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) { Text(if (app.hasAccessibility) "اقفل إمكانية الوصول" else "الصلاحيات") }
            }
        }
    }
}
