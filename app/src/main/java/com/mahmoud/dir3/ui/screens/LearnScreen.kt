package com.mahmoud.dir3.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahmoud.dir3.ui.BulletList
import com.mahmoud.dir3.ui.Dir3Colors
import com.mahmoud.dir3.ui.SectionCard

private data class Scam(val emoji: String, val title: String, val how: String, val signs: List<String>, val todo: List<String>)

private val scams = listOf(
    Scam(
        "🔑", "\"ابعتلي الكود اللي جالك\"",
        "حد يكلمك أو يبعتلك على إنه من فودافون كاش أو البنك أو حتى صاحبك، ويقولك هيبعتلك كود ومحتاجه. الكود ده بيخليه يدخل على محفظتك أو واتسابك.",
        listOf("بيطلب الكود اللي وصلك في رسالة", "بيستعجلك", "بيقول إن حسابك هيتقفل"),
        listOf("متديش الكود لأي حد مهما كان", "اقفل المكالمة واتصل بالشركة بنفسك", "فعّل التحقق بخطوتين على واتساب"),
    ),
    Scam(
        "💸", "\"حولتلك فلوس بالغلط\"",
        "توصلك رسالة شكلها رسالة تحويل حقيقية، وبعدها حد يتصل يعيط ويقول إنه حولك بالغلط. لو رجعتله، تكون بعتله فلوسك إنت.",
        listOf("رسالة التحويل جاية من رقم عادي مش من اسم الشركة", "رصيدك الحقيقي مازادش", "بيضغط عليك ترجّع بسرعة"),
        listOf("اتأكد من رصيدك من التطبيق أو بالكود الرسمي", "لو فيه تحويل حقيقي بالغلط، قوله يكلم الشركة هي اللي ترجعه"),
    ),
    Scam(
        "🎁", "الجوايز والسحوبات",
        "\"مبروك رقمك كسب عربية/مليون جنيه\". عشان تستلم لازم تدفع رسوم أو تبعت بياناتك.",
        listOf("سحب إنت مدخلتهوش", "رسوم استلام", "رابط غريب"),
        listOf("تجاهل الرسالة واعمل بلوك", "مفيش جايزة حقيقية بتطلب فلوس"),
    ),
    Scam(
        "🏦", "انتحال صفة البنك",
        "رسالة أو مكالمة إن الكارت اتوقف أو فيه عملية مشبوهة، وتطلب منك تحدّث بياناتك من رابط أو تقول الرقم السري.",
        listOf("رابط مش من الموقع الرسمي", "طلب الرقم السري أو CVV", "تهديد بإيقاف الحساب"),
        listOf("البنك عمره ما بيطلب الرقم السري", "كلّم البنك من الرقم اللي على ضهر الكارت"),
    ),
    Scam(
        "📦", "الشحنة المتعطلة",
        "\"شحنتك متعطلة في الجمارك، ادفع 25 جنيه رسوم\". الرابط بيسرق بيانات الكارت بتاعك.",
        listOf("مستنيش شحنة أصلا", "مبلغ صغير جدا عشان متشكش", "رابط مختصر أو غريب"),
        listOf("تابع الشحنة من التطبيق اللي اشتريت منه", "متكتبش بيانات الكارت في رابط جالك"),
    ),
    Scam(
        "📈", "الاستثمار و\"اعمل لايك واكسب\"",
        "شغل سهل من البيت أو استثمار بأرباح يومية. في الأول بيدّوك مكسب صغير عشان تثق، وبعدين يطلبوا مبالغ أكبر ويختفوا.",
        listOf("ربح مضمون أو يومي", "جروب تيليجرام", "لازم تدفع عشان تسحب أرباحك"),
        listOf("مفيش ربح مضمون", "متحولش فلوس لأفراد عشان تستثمر"),
    ),
    Scam(
        "📱", "\"ده رقمي الجديد\"",
        "حد يقول إنه ابنك أو أخوك، موبايله اتسرق وده رقمه الجديد، وفي مشكلة ومحتاج فلوس حالا.",
        listOf("رقم جديد", "طلب فلوس عاجل", "\"متقولش لحد\""),
        listOf("اتصل بالشخص على رقمه القديم", "اسأله سؤال محدش يعرفه غيركم"),
    ),
    Scam(
        "🖥️", "AnyDesk والتطبيقات من برا",
        "يقولك إنه من الدعم الفني وعشان يحل المشكلة لازم تنزّل برنامج. البرنامج بيديله تحكم كامل في موبايلك وتطبيق البنك.",
        listOf("طلب تنزيل برنامج أو APK", "طلب مشاركة الشاشة", "طلب تفعيل \"إمكانية الوصول\""),
        listOf("متنزّلش برامج بطلب من حد", "افحص تطبيقاتك من شاشة التطبيقات في درع"),
    ),
    Scam(
        "💳", "القروض الفورية",
        "قرض من غير ضمانات ولا استعلام، بس لازم تدفع \"رسوم فتح ملف\" الأول.",
        listOf("بدون ضمانات", "رسوم مقدمة", "صفحة فيسبوك مش رسمية"),
        listOf("القروض الحقيقية من البنوك والشركات المرخصة بس", "متدفعش أي رسوم مقدمة"),
    ),
)

@Composable
fun LearnScreen() {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SectionCard(border = Dir3Colors.Critical) {
                Text("🚨 لو اتنصب عليك", style = MaterialTheme.typography.titleLarge, color = Dir3Colors.Critical)
                Spacer(Modifier.height(8.dp))
                BulletList(
                    listOf(
                        "كلّم البنك أو شركة المحفظة فورا من الرقم الرسمي واطلب تقفل الكارت أو المحفظة.",
                        "غيّر الرقم السري والباسوردات اللي ممكن تكون اتعرفت.",
                        "امسح أي تطبيق نزّلته بطلب من النصاب.",
                        "احتفظ بصور للرسايل وأرقام النصابين.",
                        "قدّم بلاغ في قسم الشرطة أو مباحث الإنترنت.",
                    ),
                    Dir3Colors.Critical,
                )
            }
        }
        items(scams) { ScamCard(it) }
    }
}

@Composable
private fun ScamCard(s: Scam) {
    var open by remember { mutableStateOf(false) }
    SectionCard(modifier = Modifier.animateContentSize(), onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(12.dp))
            Text(s.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
        }
        if (open) {
            Spacer(Modifier.height(8.dp))
            Text(s.how, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            Text("العلامات", style = MaterialTheme.typography.titleMedium, color = Dir3Colors.Medium)
            BulletList(s.signs, Dir3Colors.Medium)
            Spacer(Modifier.height(10.dp))
            Text("تعمل إيه", style = MaterialTheme.typography.titleMedium, color = Dir3Colors.Safe)
            BulletList(s.todo, Dir3Colors.Safe)
        }
    }
}
