package com.tarimmeteoroloji.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarimmeteoroloji.ai.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ProducePriceRow(
    val name: String,
    val district: String,
    val minPrice: Double,
    val maxPrice: Double,
    val unit: String
)

private data class ProducePriceState(
    val rows: List<ProducePriceRow>,
    val updatedAt: String,
    val fromCache: Boolean
)

@Composable
fun ProducePricesPanel() {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<ProducePriceState?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf("İl geneli") }
    var vegetables by remember { mutableStateOf(true) }

    fun loadPrices() {
        if (loading) return
        loading = true
        error = null
        scope.launch {
            try {
                val fresh = withContext(Dispatchers.IO) { fetchAdiyamanProducePrices(context) }
                state = fresh
            } catch (e: Exception) {
                state = withContext(Dispatchers.IO) { readProducePriceCache(context) }
                error = if (state != null) "Canlı kaynağa erişilemedi; son kayıt gösteriliyor."
                    else "Fiyat kaynağına şu anda ulaşılamadı. İnternet bağlantısını kontrol edin."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadPrices() }

    val normalized = query.trim().lowercase(Locale("tr", "TR"))
    val filtered = remember(state, normalized, vegetables) {
        state?.rows.orEmpty().filter { row ->
            val isVegetable = row.name.contains(
                Regex("DOMATES|BİBER|BIBER|PATATES|PATLICAN|SALATALIK|SOĞAN|SOGAN|LAHANA|KABAK|HAVUÇ|HAVUC|FASULYE|ISPANAK|MARUL|BROKOLI|BAMYA|BEZELYE|PIRASA|SARIMSAK|MAYDANOZ|ROKA|TURP|KARNABAHAR|PAZI|PANCAR|KEREVIZ|ENGINAR|MANTAR|DEREOTU|TERE|SEMIZOTU|REYHAN|NANE|KUZU KULAĞI", RegexOption.IGNORE_CASE)
            )
            val isFruit = row.name.contains(
                Regex("ELMA|ARMUT|AYVA|DUT|KAYISI|KIRAZ|ERIK|ÜZÜM|UZUM|NAR|PORTAKAL|MANDALINA|LIMON|MUZ|ÇILEK|KARPUZ|KAVUN|ŞEFTALI|SEFTALI|NEKTARIN|INCIR|HURMA|KIVI|AVAKADO|AVOKADO|ANANAS|MANGO|BÖĞÜRTLEN|BOGURTLEN|KIZILCIK|YENI DÜNYA|ÇAĞLA", RegexOption.IGNORE_CASE)
            )
            (if (vegetables) isVegetable else isFruit) &&
                (normalized.isEmpty() || row.name.lowercase(Locale("tr", "TR")).contains(normalized))
        }.take(100)
    }

    val districts = listOf("İl geneli", "Merkez", "Besni", "Çelikhan", "Gerger", "Gölbaşı", "Kahta", "Samsat", "Sincik", "Tut")

    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(AppColors.Surface).border(1.dp, AppColors.Divider, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🍎 ADIYAMAN MEYVE & SEBZE FİYATLARI", color = AppColors.Primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    state?.let { "Kaynak güncellemesi: ${it.updatedAt}${if (it.fromCache) " • Önbellek" else " • Canlı"}" } ?: "Günlük hal fiyatları yükleniyor…",
                    color = AppColors.TextSecondary, fontSize = 10.sp
                )
            }
            Button(onClick = { loadPrices() }, enabled = !loading, colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)) {
                if (loading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                else Text("Yenile", color = Color.White, fontSize = 11.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(true to "🥬 Sebze", false to "🍑 Meyve").forEach { (isVeg, label) ->
                val selected = vegetables == isVeg
                Text(label, color = if (selected) Color.White else AppColors.TextPrimary,
                    modifier = Modifier.clip(RoundedCornerShape(20.dp))
                        .background(if (selected) AppColors.Primary else AppColors.PrimaryLight)
                        .clickable { vegetables = isVeg }.padding(horizontal = 14.dp, vertical = 8.dp),
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            districts.forEach { area ->
                val selected = selectedArea == area
                Text(area, color = if (selected) Color.White else AppColors.TextPrimary,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(if (selected) AppColors.Primary else AppColors.PrimaryLight)
                        .clickable { selectedArea = area }.padding(horizontal = 8.dp, vertical = 6.dp),
                    fontSize = 9.sp, maxLines = 1)
            }
        }

        if (selectedArea != "İl geneli") {
            Text(
                "$selectedArea için kaynakta ayrı ve doğrulanmış hal fiyatı bulunmuyor. Aşağıdaki liste Adıyaman il geneli hal referansıdır; ilçe perakende fiyatı olarak değerlendirmeyin.",
                color = AppColors.WarnText, fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(AppColors.WarnBg).padding(9.dp)
            )
        } else {
            Text("Fiyatlar toptancı hal referansıdır; market/manav perakende satış fiyatı değildir.", color = AppColors.TextSecondary, fontSize = 10.sp)
        }

        OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Ürün ara: domates, elma, kayısı…", fontSize = 11.sp) })

        if (error != null) Text(error!!, color = AppColors.WarnText, fontSize = 10.sp)
        if (filtered.isEmpty() && !loading) {
            Text("Bu filtrede fiyat kaydı bulunamadı.", color = AppColors.TextSecondary, fontSize = 11.sp)
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("ÜRÜN", color = AppColors.TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("MİN – MAKS", color = AppColors.TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            filtered.take(36).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(row.name, color = AppColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("${row.district} • ${row.unit}", color = AppColors.TextSecondary, fontSize = 9.sp)
                    }
                    Text("${formatProducePrice(row.minPrice)} – ${formatProducePrice(row.maxPrice)} ₺",
                        color = AppColors.Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                androidx.compose.material3.HorizontalDivider(color = AppColors.Divider)
            }
            if (filtered.size > 36) Text("İlk 36 kayıt gösteriliyor. Arama ile diğer ürünleri bulun.", color = AppColors.TextSecondary, fontSize = 9.sp)
        }

        Text("Kaynak: Tarım Piyasa – Adıyaman Toptancı Hal", color = AppColors.TextSecondary, fontSize = 9.sp)
        Text("Kaynağı aç ↗", color = AppColors.Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { uriHandler.openUri(SOURCE_URL) })
    }
}

private const val SOURCE_URL = "https://tarimpiyasa.com/hal/adiyaman"
private const val PRODUCE_CACHE = "adiyaman_produce_prices"
private const val PRODUCE_CACHE_KEY = "rows"

private fun fetchAdiyamanProducePrices(context: android.content.Context): ProducePriceState {
    val connection = (URL(SOURCE_URL).openConnection() as HttpURLConnection).apply {
        connectTimeout = 6500
        readTimeout = 6500
        requestMethod = "GET"
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126 Mobile Safari/537.36")
        setRequestProperty("Accept-Language", "tr-TR,tr;q=0.9")
    }
    val html = try {
        if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
        BufferedReader(InputStreamReader(connection.inputStream, StandardCharsets.UTF_8)).use { it.readText() }
    } finally { connection.disconnect() }

    val rows = parseProduceRows(html)
    if (rows.isEmpty()) error("Fiyat tablosu okunamadı; kaynak sayfa yapısı değişmiş olabilir.")
    val stamp = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date())
    val result = ProducePriceState(rows, stamp, false)
    context.getSharedPreferences(PRODUCE_CACHE, 0).edit().putString(PRODUCE_CACHE_KEY, serializeProduceState(result)).apply()
    return result
}

private fun parseProduceRows(html: String): List<ProducePriceRow> {
    val result = mutableListOf<ProducePriceRow>()
    val rowRegex = Regex("<tr\\b[^>]*>(.*?)</tr>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    val cellRegex = Regex("<t[dh]\\b[^>]*>(.*?)</t[dh]>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    for (match in rowRegex.findAll(html)) {
        val cells = cellRegex.findAll(match.groupValues[1]).map { cleanProduceCell(it.groupValues[1]) }.toList()
        if (cells.size < 5) continue
        val min = parseProduceNumber(cells[2]) ?: continue
        val max = parseProduceNumber(cells[3]) ?: continue
        val name = cells[0].trim()
        if (name.isBlank() || name.equals("Ürün", true)) continue
        result += ProducePriceRow(name, cells[1], min, max, cells[4].ifBlank { "KG" })
    }
    return result.distinctBy { "${it.name.lowercase(Locale.ROOT)}|${it.district}|${it.unit}" }
}

private fun cleanProduceCell(raw: String): String = raw
    .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), " ")
    .replace(Regex("<[^>]+>"), " ")
    .replace("&nbsp;", " ", true).replace("&#39;", "'").replace("&amp;", "&")
    .replace("&uuml;", "ü", true).replace("&Uuml;", "Ü")
    .replace("&ccedil;", "ç", true).replace("&Ccedil;", "Ç")
    .replace("&ouml;", "ö", true).replace("&Ouml;", "Ö")
    .replace("&scedil;", "ş", true).replace("&Scedil;", "Ş")
    .replace("&inodot;", "ı", true).replace("&Iacute;", "İ")
    .replace(Regex("\\s+"), " ").trim()

private fun parseProduceNumber(raw: String): Double? {
    val value = raw.replace("₺", "").replace("TL", "", true).replace(" ", "").trim()
    if (value.isBlank()) return null
    return value.replace(".", "").replace(",", ".").toDoubleOrNull()
}

private fun formatProducePrice(value: Double): String =
    String.format(Locale("tr", "TR"), "%,.2f", value)

private fun serializeProduceState(state: ProducePriceState): String {
    val array = JSONArray()
    state.rows.forEach { row ->
        array.put(JSONObject().put("name", row.name).put("district", row.district)
            .put("min", row.minPrice).put("max", row.maxPrice).put("unit", row.unit))
    }
    return JSONObject().put("updatedAt", state.updatedAt).put("rows", array).toString()
}

private fun readProducePriceCache(context: android.content.Context): ProducePriceState? = runCatching {
    val raw = context.getSharedPreferences(PRODUCE_CACHE, 0).getString(PRODUCE_CACHE_KEY, null) ?: return null
    val root = JSONObject(raw)
    val rowsJson = root.getJSONArray("rows")
    val rows = (0 until rowsJson.length()).map { i ->
        val item = rowsJson.getJSONObject(i)
        ProducePriceRow(item.getString("name"), item.getString("district"), item.getDouble("min"),
            item.getDouble("max"), item.getString("unit"))
    }
    ProducePriceState(rows, root.optString("updatedAt", "Önceki kayıt"), true)
}.getOrNull()
