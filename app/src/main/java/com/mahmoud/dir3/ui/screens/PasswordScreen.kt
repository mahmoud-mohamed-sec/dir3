package com.mahmoud.dir3.ui.screens

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mahmoud.dir3.data.BreachChecker
import com.mahmoud.dir3.engine.PasswordAnalyzer
import com.mahmoud.dir3.ui.BulletList
import com.mahmoud.dir3.ui.Dir3Colors
import com.mahmoud.dir3.ui.SectionCard
import kotlinx.coroutines.launch
import java.security.SecureRandom

private val strengthColors = listOf(Dir3Colors.Critical, Dir3Colors.High, Dir3Colors.Medium, Dir3Colors.Low, Dir3Colors.Safe)

private sealed interface BreachState {
    data object Idle : BreachState
    data object Loading : BreachState
    data class Done(val count: Int) : BreachState
    data object Offline : BreachState
}

@Composable
fun PasswordScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pw by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var breach by remember { mutableStateOf<BreachState>(BreachState.Idle) }
    val report = remember(pw) { PasswordAnalyzer.analyze(pw) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // الباسورد بيتكتب من الشمال لليمين
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = pw,
                onValueChange = { pw = it; breach = BreachState.Idle },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("اكتب باسورد عشان تختبره") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "إظهار")
                    }
                },
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }

        if (pw.isNotEmpty()) {
            val c = strengthColors[report.score]
            SectionCard {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(5) { i ->
                        Box(
                            Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp))
                                .background(if (i <= report.score) c else MaterialTheme.colorScheme.surfaceVariant),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(report.label, style = MaterialTheme.typography.titleLarge, color = c)
                Text("وقت الاختراق المتوقع: ${report.crackTime}", style = MaterialTheme.typography.bodyMedium)
                if (report.issues.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    BulletList(report.issues, Dir3Colors.Critical)
                }
                if (report.score < 4) {
                    Spacer(Modifier.height(8.dp))
                    Text("عشان تقوّيه:", style = MaterialTheme.typography.titleMedium)
                    BulletList(report.tips)
                }
            }

            SectionCard {
                Text("الباسورد ده اتسرب قبل كده؟", style = MaterialTheme.typography.titleMedium)
                Text(
                    "بنقارن ببصمة مشفرة مع قاعدة فيها مليارات الباسوردات المسربة. الباسورد نفسه عمره ما بيطلع من موبايلك.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                when (val b = breach) {
                    BreachState.Idle -> Button(onClick = {
                        breach = BreachState.Loading
                        scope.launch {
                            val n = BreachChecker.timesPwned(pw)
                            breach = if (n == null) BreachState.Offline else BreachState.Done(n)
                        }
                    }) { Text("افحص التسريب") }
                    BreachState.Loading -> CircularProgressIndicator()
                    BreachState.Offline -> Text("مفيش إنترنت أو الخدمة مش متاحة. جرب تاني.", color = Dir3Colors.Medium)
                    is BreachState.Done -> if (b.count > 0) {
                        Text(
                            "⚠️ الباسورد ده ظهر في تسريبات ${"%,d".format(b.count)} مرة! غيّره فورا في أي مكان بتستخدمه فيه.",
                            color = Dir3Colors.Critical, fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Text("✅ مالقيناهوش في أي تسريب معروف.", color = Dir3Colors.Safe, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        SectionCard {
            Text("اعمل باسورد قوي وسهل تفتكره", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { pw = generatePassphrase(); visible = true; breach = BreachState.Idle }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.AutoAwesome, null)
                    Spacer(Modifier.width(6.dp))
                    Text("ولّد واحد")
                }
                OutlinedButton(onClick = { copySensitive(context, pw) }, enabled = pw.isNotEmpty(), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.ContentCopy, null)
                    Spacer(Modifier.width(6.dp))
                    Text("انسخ")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private val words = listOf(
    "Shams", "Amar", "Bahr", "Nahr", "Gabal", "Ward", "Fol", "Ta3meya", "Koshary", "Kora", "Nile", "Haram", "Felucca",
    "Mango", "Asab", "Shai", "Ahwa", "Matar", "Reeh", "Negma", "Samaka", "Asad", "Nesr", "Gamal", "Otta", "Kalb",
    "Bab", "Shebbak", "Kitab", "Alam", "Saa3a", "Kahraba", "Sekka", "Atr", "Markeb", "Gazira", "Sahara", "Wadi",
    "Zeitoon", "Tamr", "Rumman", "Fanous", "Kanaba", "Korsy", "Tarabeza", "Laymoon", "Moz", "Batikh", "Kamoon",
)

private fun generatePassphrase(): String {
    val r = SecureRandom()
    val picked = List(4) { words[r.nextInt(words.size)] }
    val sep = listOf("-", ".", "_", "!", "#")[r.nextInt(5)]
    return picked.joinToString(sep) + r.nextInt(10) + r.nextInt(10)
}

private fun copySensitive(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("password", text)
    if (Build.VERSION.SDK_INT >= 24) {
        clip.description.extras = PersistableBundle().apply {
            putBoolean(if (Build.VERSION.SDK_INT >= 33) ClipDescription.EXTRA_IS_SENSITIVE else "android.content.extra.IS_SENSITIVE", true)
        }
    }
    cm.setPrimaryClip(clip)
    if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "اتنسخ", Toast.LENGTH_SHORT).show()
}
