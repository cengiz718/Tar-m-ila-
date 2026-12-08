package com.tarimmeteoroloji.ai.ui.components

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarimmeteoroloji.ai.model.WeatherSnapshot
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private data class LocalProduceAd(val product:String,val quantity:String,val price:String,val district:String,val phone:String)

@Composable
fun FarmerToolsTab(locationName:String, weatherSnapshot:WeatherSnapshot?) {
    val context= LocalContext.current
    val ads= remember { mutableStateListOf<LocalProduceAd>() }
    var loaded by remember { mutableStateOf(false) }
    var product by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var district by remember { mutableStateOf(locationName) }
    var phone by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("10") }
    var dose by remember { mutableStateOf("20") }
    var waterDose by remember { mutableStateOf("30") }
    var fertilizerPrice by remember { mutableStateOf("25") }
    var seedCost by remember { mutableStateOf("0") }
    var pesticideCost by remember { mutableStateOf("0") }
    var otherCost by remember { mutableStateOf("0") }
    var yieldKg by remember { mutableStateOf("0") }
    var salePrice by remember { mutableStateOf("0") }
    var message by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { ads.addAll(loadLocalAds(context)); loaded=true }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("🚜 ÇİFTÇİ ARAÇLARI",fontSize=20.sp,fontWeight=FontWeight.Bold)
        Text("Hesaplamalar yaklaşık planlama içindir. Gerçek doz ve sulama miktarı ürün, toprak analizi ve etiket talimatına göre belirlenmelidir.",fontSize=12.sp)

        FarmerCard("🌦️ DON, YAĞIŞ VE RÜZGÂR UYARILARI") {
            Text("Konum: "+locationName,fontWeight=FontWeight.SemiBold)
            val days=weatherSnapshot?.daily.orEmpty()
            if(days.isEmpty()) Text("Uyarı oluşturmak için önce hava tahminini yenileyin.")
            else days.take(7).forEach { day ->
                val risks=buildList {
                    if(day.tempMin<=0.0) add("❄️ Don riski ("+day.tempMin.toInt()+"°C)")
                    else if(day.tempMin<=3.0) add("⚠️ Soğuk riski ("+day.tempMin.toInt()+"°C)")
                    if(day.precipitationProbMax>=65 || day.precipitationSum>=5.0) add("🌧️ Yağış ("+day.precipitationProbMax+"%)")
                    if(day.windSpeedMax>=25.0) add("💨 Kuvvetli rüzgâr ("+day.windSpeedMax.toInt()+" km/sa)")
                }
                Text(day.date+": "+if(risks.isEmpty()) "Belirgin eşik aşımı yok" else risks.joinToString(" • "),fontSize=12.sp)
            }
            Text("Not: Tahmine dayalı bilgilendirme eşikleridir; dolu için kesin tahmin/garanti değildir.",fontSize=11.sp)
        }

        FarmerCard("🧪 GÜBRE MİKTARI VE MALİYET HESABI") {
            OutlinedTextField(area,{area=it},label={Text("Arazi (dekar)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(dose,{dose=it},label={Text("Dekara gübre (kg)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(fertilizerPrice,{fertilizerPrice=it},label={Text("Gübre fiyatı (TL/kg)")},modifier=Modifier.fillMaxWidth())
            val kg=num(area)*num(dose)
            Text("Toplam gübre: "+fmt(kg)+" kg")
            Text("Tahmini maliyet: "+fmt(kg*num(fertilizerPrice))+" TL",fontWeight=FontWeight.Bold)
            Text("Girilen dozu çarpar; bitkiye özel doz tavsiyesi değildir.",fontSize=11.sp)
        }

        FarmerCard("💧 SULAMA SUYU HESABI") {
            OutlinedTextField(area,{area=it},label={Text("Arazi (dekar)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(waterDose,{waterDose=it},label={Text("Dekara su (m³) – kendi planınız")},modifier=Modifier.fillMaxWidth())
            Text("Toplam planlanan su: "+fmt(num(area)*num(waterDose))+" m³",fontWeight=FontWeight.Bold)
            Text("1 mm su = 1 m³/dekar. Yağış, toprak, bitki dönemi ve sulama verimini hesaba katmadan otomatik sulama talimatı olarak kullanmayın.",fontSize=11.sp)
        }

        FarmerCard("📊 ÜRETİM MALİYETİ VE KÂR HESABI") {
            OutlinedTextField(area,{area=it},label={Text("Arazi (dekar)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(seedCost,{seedCost=it},label={Text("Tohum/fide toplamı (TL)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(fertilizerPrice,{fertilizerPrice=it},label={Text("Gübre fiyatı (TL/kg)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(dose,{dose=it},label={Text("Dekara gübre (kg)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(pesticideCost,{pesticideCost=it},label={Text("İlaç toplamı (TL)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(otherCost,{otherCost=it},label={Text("Mazot + işçilik + diğer (TL)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(yieldKg,{yieldKg=it},label={Text("Beklenen ürün (kg)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(salePrice,{salePrice=it},label={Text("Satış fiyatı (TL/kg)")},modifier=Modifier.fillMaxWidth())
            val cost=num(seedCost)+num(area)*num(dose)*num(fertilizerPrice)+num(pesticideCost)+num(otherCost)
            val revenue=num(yieldKg)*num(salePrice)
            Text("Toplam maliyet: "+fmt(cost)+" TL")
            Text("Tahmini ciro: "+fmt(revenue)+" TL")
            Text("Tahmini net sonuç: "+fmt(revenue-cost)+" TL",fontWeight=FontWeight.Bold)
            Text("Nakliye, komisyon, fire, kira, finansman ve vergi gibi girilmeyen giderler sonucu değiştirir.",fontSize=11.sp)
        }

        FarmerCard("🧺 ÜRÜN İLANI OLUŞTUR") {
            OutlinedTextField(product,{product=it},label={Text("Ürün adı")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(quantity,{quantity=it},label={Text("Miktar (kg/ton/adet)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(price,{price=it},label={Text("İstenen fiyat (TL)")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(district,{district=it},label={Text("İlçe / mahalle")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(phone,{phone=it},label={Text("İletişim telefonu (isteğe bağlı)")},modifier=Modifier.fillMaxWidth())
            Button(onClick={
                if(product.isNotBlank() && quantity.isNotBlank() && price.isNotBlank()) {
                    ads.add(0,LocalProduceAd(product.trim(),quantity.trim(),price.trim(),district.trim(),phone.trim()))
                    saveLocalAds(context,ads)
                    product=""; quantity=""; price=""; phone=""
                    message="İlan bu telefona kaydedildi."
                } else message="Ürün, miktar ve fiyat alanlarını doldurun."
            },modifier=Modifier.fillMaxWidth()) { Text("İlanı telefona kaydet") }
            if(message.isNotBlank()) Text(message,fontWeight=FontWeight.SemiBold)
            Text("Bu sürümde ilanlar yalnızca bu cihazda saklanır; diğer çiftçilere yayınlanmaz.",fontSize=11.sp)
            if(!loaded) Text("Kayıtlar yükleniyor…")
            ads.forEach { ad ->
                Card(colors=CardDefaults.cardColors()) {
                    Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text(ad.product,fontWeight=FontWeight.Bold)
                        Text(ad.quantity+" • "+ad.price+" TL • "+ad.district)
                        if(ad.phone.isNotBlank()) Text("İletişim: "+ad.phone)
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmerCard(title:String,content:@Composable ()->Unit) {
    Card(colors=CardDefaults.cardColors()) {
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(title,fontWeight=FontWeight.Bold,fontSize=15.sp)
            content()
        }
    }
}
private fun num(v:String):Double=v.replace(",",".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
private fun fmt(v:Double):String=String.format(Locale("tr","TR"),"%.2f",v)
private fun loadLocalAds(context:Context):List<LocalProduceAd> = try {
    val raw=context.getSharedPreferences("farmer_market_local",Context.MODE_PRIVATE).getString("ads","[]") ?: "[]"
    val a=JSONArray(raw)
    (0 until a.length()).mapNotNull { i ->
        val o=a.optJSONObject(i) ?: return@mapNotNull null
        LocalProduceAd(o.optString("product"),o.optString("quantity"),o.optString("price"),o.optString("district"),o.optString("phone"))
    }
} catch(_:Exception) { emptyList() }
private fun saveLocalAds(context:Context,ads:List<LocalProduceAd>) {
    val a=JSONArray()
    ads.take(50).forEach { ad -> a.put(JSONObject().put("product",ad.product).put("quantity",ad.quantity).put("price",ad.price).put("district",ad.district).put("phone",ad.phone)) }
    context.getSharedPreferences("farmer_market_local",Context.MODE_PRIVATE).edit().putString("ads",a.toString()).apply()
}
