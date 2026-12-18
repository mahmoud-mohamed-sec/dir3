package com.mahmoud.dir3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mahmoud.dir3.ui.Dir3Colors

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).background(Dir3Colors.Teal.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Shield, null, tint = Dir3Colors.Teal, modifier = Modifier.size(56.dp)) }
        Spacer(Modifier.height(20.dp))
        Text("أهلا بيك في درع", style = MaterialTheme.typography.headlineMedium)
        Text(
            "حمايتك من النصب الإلكتروني، بالعربي وببساطة",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Feature(Icons.Filled.Search, "افحص أي رسالة أو رابط", "اعرف في ثانية لو الرسالة نصب: كود فودافون كاش، حولتلك بالغلط، جوايز، روابط مزيفة.")
            Feature(Icons.Filled.Apps, "اكشف التطبيقات الجاسوسة", "التطبيقات اللي بتقرا رسايلك أو بتتحكم في شاشتك وتسرق حساب البنك.")
            Feature(Icons.Filled.Key, "قوة الباسورد والتسريبات", "اعرف الباسورد بتاعك قوي ولا لأ، واتسرب قبل كده ولا لأ.")
            Feature(Icons.Filled.Lock, "خصوصيتك أولا", "كل الفحص بيتم على موبايلك. مفيش حساب، ولا إعلانات، ولا رسايلك بتطلع برا.")
        }
        Spacer(Modifier.height(32.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp)) {
            Text("يلا نبدأ", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Feature(icon: ImageVector, title: String, body: String) {
    Row {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
