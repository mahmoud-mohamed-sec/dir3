package com.mahmoud.dir3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mahmoud.dir3.data.DeviceChecker
import com.mahmoud.dir3.data.SecurityState
import com.mahmoud.dir3.ui.Dir3Colors
import com.mahmoud.dir3.ui.ScoreRing
import com.mahmoud.dir3.ui.SectionCard
import com.mahmoud.dir3.ui.scoreColor
import kotlinx.coroutines.launch

@Composable
fun DeviceScreen(onApps: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val checks by SecurityState.checks.collectAsState()

    LaunchedEffect(Unit) { SecurityState.ensureLoaded(context) }
    // لما يرجع من الإعدادات بعد ما يصلّح حاجة
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (SecurityState.audit.value != null) scope.launch { SecurityState.refresh(context) }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val score = DeviceChecker.score(checks)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ScoreRing(score, if (checks.isEmpty()) Dir3Colors.Muted else scoreColor(score), size = 160.dp, label = "سكور الأمان")
        }
        checks.sortedBy { it.ok }.forEach { c ->
            SectionCard(border = if (c.ok) null else Dir3Colors.Medium) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        if (c.ok) Icons.Filled.CheckCircle else Icons.Filled.Error, null,
                        tint = if (c.ok) Dir3Colors.Safe else Dir3Colors.Medium,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleMedium)
                        Text(c.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val label = c.fixLabel ?: if (!c.ok && c.title.contains("تطبيق")) "راجع التطبيقات" else null
                        if (label != null) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = {
                                if (c.fixAction != null) DeviceChecker.openFix(context, c.fixAction) else onApps()
                            }) { Text(label) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
