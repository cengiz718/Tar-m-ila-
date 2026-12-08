package com.tarimmeteoroloji.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarimmeteoroloji.ai.ui.theme.AppColors

private data class FarmQuizQuestion(
    val question: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String
)

private val farmQuiz = listOf(
    FarmQuizQuestion("Bitkilerde fotosentez için temel enerji kaynağı hangisidir?", listOf("Ay ışığı", "Güneş ışığı", "Toprak ısısı", "Rüzgâr"), 1, "Klorofil, ışık enerjisini kimyasal enerjiye dönüştürür."),
    FarmQuizQuestion("Toprak pH değeri 7 olduğunda genel olarak nasıl tanımlanır?", listOf("Asidik", "Nötr", "Alkali", "Tuzlu"), 1, "pH 7 nötr kabul edilir; bitkiye uygun aralık ürüne ve toprağa göre değişir."),
    FarmQuizQuestion("Damla sulamanın önemli avantajı hangisidir?", listOf("Yaprakları sürekli ıslatır", "Suyu kök bölgesine kontrollü verir", "Her hastalığı önler", "Gübre ihtiyacını sıfırlar"), 1, "Damla sulama suyu doğrudan kök bölgesine kontrollü ulaştırabilir."),
    FarmQuizQuestion("Arılara zarar riskini azaltmak için ilaçlama öncesi ne yapılmalıdır?", listOf("Etiketi ve arı uyarılarını kontrol etmek", "Dozu iki katına çıkarmak", "Rüzgârı artırmak", "Çiçeklenmede rastgele uygulamak"), 0, "Ruhsatlı ürün etiketi, arı uyarıları ve yerel mevzuat esas alınmalıdır."),
    FarmQuizQuestion("Meyve ağaçlarında budama zamanı neye göre belirlenmelidir?", listOf("Her bölgede aynı tarihe", "Tür, iklim ve amaçlara", "Sadece ay takvimine", "Hasat gününe"), 1, "Tür, çeşit, iklim, hastalık riski ve budama amacı birlikte değerlendirilir."),
    FarmQuizQuestion("Bitkide azot eksikliğinde sık görülen belirti hangisidir?", listOf("Yaşlı yapraklarda sararma", "Meyvede mavi renk", "Köklerin ışıldaması", "Yaprakta metalik ses"), 0, "Azot noksanlığında genellikle yaşlı yapraklarda kloroz görülebilir; analizle doğrulanmalıdır."),
    FarmQuizQuestion("Tarlada hastalık takibinde en yararlı yaklaşım hangisidir?", listOf("Belirtiyi tek fotoğrafla kesinleştirmek", "Düzenli gözlem ve doğru örnekleme", "Her belirtiye aynı ilacı atmak", "Takibi hasada bırakmak"), 1, "Düzenli gözlem, örnekleme ve gerektiğinde uzman teşhisi yanlış uygulamaları azaltır."),
    FarmQuizQuestion("Hasat öncesi bekleme süresi (PHI) neyi ifade eder?", listOf("Sulama aralığını", "Son ilaçlama ile hasat arasındaki süreyi", "Budama süresini", "Gübre çözünme süresini"), 1, "PHI, ürün etiketinde belirtilen son uygulama ile hasat arasındaki asgari süredir.")
)

@Composable
fun EntertainmentTab() {
    var questionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf<Int?>(null) }
    var jokeIndex by remember { mutableIntStateOf(0) }
    val jokes = listOf(
        "Çiftçi telefona sormuş: “Bugün yağmur yağacak mı?” Telefon cevap vermiş: “Önce şarjımı doldur, sonra bulutlara bakarız!”",
        "Domates neden kızarmış? Salatalığı soyunurken görmüş!",
        "Çiftçi traktörüne neden kitap okutmuş? Daha kültürlü bir tarlası olsun diye!",
        "Bahçıvanın en sevdiği müzik hangisi? Ekim ritmi!"
    )
    val q = farmQuiz[questionIndex]

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(AppColors.Primary).padding(16.dp)) {
            Text("🎉 TARIM EĞLENCE KÖŞESİ", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Bilgi yarışması, kısa molalar ve eğlenceli tarım içerikleri", color = Color.White, fontSize = 11.sp)
        }

        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("🧠 ÇİFTÇİ BİLGİ YARIŞMASI", color = AppColors.Primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Soru ${questionIndex + 1} / ${farmQuiz.size}   •   Puan: $score", color = AppColors.TextSecondary, fontSize = 11.sp)
            Text(q.question, color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            q.options.forEachIndexed { index, option ->
                val isSelected = answered == index
                val bg = when {
                    answered == null -> AppColors.PrimaryLight
                    index == q.answer -> Color(0xFFDDF2DF)
                    isSelected -> Color(0xFFFFE2E0)
                    else -> AppColors.DayCardBg
                }
                Text(option, color = AppColors.TextPrimary,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(bg)
                        .clickable(enabled = answered == null) {
                            answered = index
                            if (index == q.answer) score++
                        }.padding(12.dp),
                    fontSize = 12.sp)
            }
            if (answered != null) {
                Text(if (answered == q.answer) "✅ Doğru cevap!" else "❌ Doğru cevap: ${q.options[q.answer]}",
                    color = AppColors.Primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(q.explanation, color = AppColors.TextSecondary, fontSize = 11.sp)
                Button(onClick = {
                    if (questionIndex == farmQuiz.lastIndex) {
                        questionIndex = 0
                        score = 0
                    } else questionIndex++
                    answered = null
                }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)) {
                    Text(if (questionIndex == farmQuiz.lastIndex) "Yarışmayı yeniden başlat" else "Sonraki soru", color = Color.White)
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("😄 TARLADAN GÜLÜMSETENLER", color = AppColors.Primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(jokes[jokeIndex], color = AppColors.TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
            Button(onClick = { jokeIndex = (jokeIndex + 1) % jokes.size },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)) {
                Text("Başka bir tane anlat", color = Color.White)
            }
        }

        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🌱 KÜÇÜK TARIM NOTLARI", color = AppColors.Primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            listOf(
                "Sabah erken saatlerde yapılan tarla gözlemi, gece oluşan çiğ ve hastalık belirtilerini fark etmeyi kolaylaştırır.",
                "Toprak analizi olmadan yapılan gübreleme, gereksiz maliyete ve besin dengesizliğine yol açabilir.",
                "Sulama kararında yalnızca takvime değil; toprak nemine, bitki dönemine ve hava tahminine de bakın.",
                "İlaçlama öncesi rüzgâr, sıcaklık, yağış ve ürün etiketindeki kısıtlamaları mutlaka kontrol edin."
            ).forEach { note ->
                Text("• $note", color = AppColors.TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
                HorizontalDivider(color = AppColors.Divider)
            }
        }
        Text("Bilgi yarışması eğitim ve eğlence amaçlıdır; saha uygulamalarında ürün etiketi ve uzman görüşü esas alınır.",
            color = AppColors.TextSecondary, fontSize = 9.sp)
    }
}
