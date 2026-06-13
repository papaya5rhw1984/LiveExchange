package com.ryu.livefx

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ryu.livefx.ui.AppTheme
import com.ryu.livefx.ui.FX_THEMES
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("livefx", Context.MODE_PRIVATE)
        setContent {
            var themeIdx by remember { mutableIntStateOf(prefs.getInt("theme", 0)) }
            AppTheme(themeIdx) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    FxApp(themeIdx) { themeIdx = it; prefs.edit().putInt("theme", it).apply() }
                }
            }
        }
    }
}

private val CUR_NAMES = mapOf(
    "USD" to ("미국 달러" to "🇺🇸"), "KRW" to ("대한민국 원" to "🇰🇷"), "EUR" to ("유로" to "🇪🇺"),
    "JPY" to ("일본 엔" to "🇯🇵"), "CNY" to ("중국 위안" to "🇨🇳"), "GBP" to ("영국 파운드" to "🇬🇧"),
    "HKD" to ("홍콩 달러" to "🇭🇰"), "TWD" to ("대만 달러" to "🇹🇼"), "SGD" to ("싱가포르 달러" to "🇸🇬"),
    "THB" to ("태국 바트" to "🇹🇭"), "VND" to ("베트남 동" to "🇻🇳"), "AUD" to ("호주 달러" to "🇦🇺"),
    "CAD" to ("캐나다 달러" to "🇨🇦"), "CHF" to ("스위스 프랑" to "🇨🇭"), "INR" to ("인도 루피" to "🇮🇳"),
    "PHP" to ("필리핀 페소" to "🇵🇭"), "IDR" to ("인도네시아 루피아" to "🇮🇩"), "MYR" to ("말레이시아 링깃" to "🇲🇾"),
    "NZD" to ("뉴질랜드 달러" to "🇳🇿"), "RUB" to ("러시아 루블" to "🇷🇺"), "BRL" to ("브라질 헤알" to "🇧🇷"),
    "MXN" to ("멕시코 페소" to "🇲🇽"), "ZAR" to ("남아공 랜드" to "🇿🇦"), "TRY" to ("튀르키예 리라" to "🇹🇷"),
    "AED" to ("UAE 디르함" to "🇦🇪"), "SAR" to ("사우디 리얄" to "🇸🇦"), "EGP" to ("이집트 파운드" to "🇪🇬"),
    "NOK" to ("노르웨이 크로네" to "🇳🇴"), "SEK" to ("스웨덴 크로나" to "🇸🇪"), "DKK" to ("덴마크 크로네" to "🇩🇰"),
    "PLN" to ("폴란드 즐로티" to "🇵🇱"), "CZK" to ("체코 코루나" to "🇨🇿"), "HUF" to ("헝가리 포린트" to "🇭🇺"),
    "ILS" to ("이스라엘 셰켈" to "🇮🇱"), "QAR" to ("카타르 리얄" to "🇶🇦"), "KWD" to ("쿠웨이트 디나르" to "🇰🇼"),
    "BHD" to ("바레인 디나르" to "🇧🇭"), "OMR" to ("오만 리알" to "🇴🇲"), "PKR" to ("파키스탄 루피" to "🇵🇰"),
    "BDT" to ("방글라데시 타카" to "🇧🇩"), "LKR" to ("스리랑카 루피" to "🇱🇰"), "NPR" to ("네팔 루피" to "🇳🇵"),
    "MMK" to ("미얀마 차트" to "🇲🇲"), "KHR" to ("캄보디아 리엘" to "🇰🇭"), "LAK" to ("라오스 킵" to "🇱🇦"),
    "MOP" to ("마카오 파타카" to "🇲🇴"), "UAH" to ("우크라이나 흐리우냐" to "🇺🇦"), "CLP" to ("칠레 페소" to "🇨🇱"),
    "COP" to ("콜롬비아 페소" to "🇨🇴"), "ARS" to ("아르헨티나 페소" to "🇦🇷"), "PEN" to ("페루 솔" to "🇵🇪"),
    "NGN" to ("나이지리아 나이라" to "🇳🇬"), "KES" to ("케냐 실링" to "🇰🇪"), "MAD" to ("모로코 디르함" to "🇲🇦"),
    "GHS" to ("가나 세디" to "🇬🇭"), "MNT" to ("몽골 투그릭" to "🇲🇳"), "KZT" to ("카자흐스탄 텡게" to "🇰🇿"),
    "ISK" to ("아이슬란드 크로나" to "🇮🇸"), "RON" to ("루마니아 레우" to "🇷🇴")
)
private val POPULAR = listOf("USD","KRW","EUR","JPY","CNY","GBP","HKD","TWD","SGD","THB","VND","AUD","CAD","CHF","INR","PHP","IDR","MYR","NZD")
private fun curName(code: String) = CUR_NAMES[code]?.first ?: code
private fun curFlag(code: String) = CUR_NAMES[code]?.second ?: "🌐"
private fun orderedCodes(avail: Set<String>): List<String> {
    val pop = POPULAR.filter { it in avail }
    val rest = avail.filter { it !in POPULAR }.sorted()
    return pop + rest
}
private val FALLBACK = mapOf(
    "USD" to 1.0, "KRW" to 1350.0, "EUR" to 0.92, "JPY" to 157.0, "CNY" to 7.2,
    "GBP" to 0.79, "AUD" to 1.5, "CAD" to 1.37, "HKD" to 7.8, "THB" to 36.0,
    "VND" to 25000.0, "TWD" to 32.0, "SGD" to 1.35, "INR" to 83.0, "PHP" to 57.0,
    "CHF" to 0.88
)
private data class FxData(val rates: Map<String, Double>, val lastUnix: Long, val nextUnix: Long)
private fun fmt(v: Double): String =
    if (v >= 100) String.format(Locale.US, "%,.0f", v)
    else String.format(Locale.US, "%,.4f", v).trimEnd('0').trimEnd('.')
private fun fmtTime(unix: Long): String =
    if (unix <= 0) "—" else SimpleDateFormat("MM/dd HH:mm", Locale.KOREA).format(Date(unix * 1000))

@Composable
private fun FxApp(themeIdx: Int, onTheme: (Int) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("livefx", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()

    // 호출 제한: 60초 슬라이딩 윈도우 내 최대 2회 (새로고침/복귀/예약 갱신 모두 합산)
    val refreshTimes = remember { mutableListOf<Long>() }

    var rates by remember { mutableStateOf(FALLBACK) }
    var prevRates by remember { mutableStateOf<Map<String, Double>?>(null) }   // v1.2: 이전 공시(전일) 환율
    var live by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var lastUnix by remember { mutableStateOf(0L) }
    var nextUnix by remember { mutableStateOf(0L) }
    var note by remember { mutableStateOf("저장된 환율") }

    var tab by remember { mutableIntStateOf(0) }
    // v1.1: 변환 통화 선택 저장 (기존엔 재실행 시 USD→KRW로 리셋)
    var from by remember { mutableStateOf(prefs.getString("from", "USD") ?: "USD") }
    var to by remember { mutableStateOf(prefs.getString("to", "KRW") ?: "KRW") }
    var amount by remember { mutableStateOf("1") }
    var base by remember { mutableStateOf(prefs.getString("base", "KRW") ?: "KRW") }
    var baseAmount by remember { mutableStateOf("1000") }
    val favs = remember {
        mutableStateListOf<String>().also {
            val saved = (prefs.getString("favs", "USD,JPY,EUR,CNY") ?: "").split(",").filter { s -> s.isNotBlank() }
            it.addAll(saved)
        }
    }
    var picker by remember { mutableStateOf<String?>(null) }   // from/to/base/addfav

    fun saveFavs() { prefs.edit().putString("favs", favs.joinToString(",")).apply() }

    fun refresh(silent: Boolean = false) {
        if (loading) return
        val now = System.currentTimeMillis()
        refreshTimes.removeAll { now - it > 60_000 }   // 1분 지난 기록 제거
        if (refreshTimes.size >= 2) {
            if (!silent) {
                val waitSec = ((60_000 - (now - refreshTimes.first())) / 1000) + 1
                Toast.makeText(ctx, "잠시 후 다시 시도해주세요 (${waitSec}초)", Toast.LENGTH_SHORT).show()
            }
            return
        }
        refreshTimes.add(now)
        loading = true
        scope.launch {
            val raw = withContext(Dispatchers.IO) { fetchRaw() }
            val res = raw?.let { parseRates(it) }
            if (res != null) {
                // v1.2: 공시가 갱신됐으면 직전 공시를 보관 → 전일 대비 ▲▼ 계산용
                val oldRaw = prefs.getString("cache", null)
                val old = oldRaw?.let { parseRates(it) }
                if (old != null && old.lastUnix != res.lastUnix) {
                    prefs.edit().putString("cache_prev", oldRaw).apply()
                    prevRates = old.rates
                }
                rates = res.rates; live = true; lastUnix = res.lastUnix; nextUnix = res.nextUnix; note = "실시간"
                prefs.edit().putString("cache", raw).apply()   // v1.1: 성공 응답 캐시 — 진짜 '저장값' 오프라인 동작
            } else {
                live = false
                // v1.1: 캐시가 있으면 그 시각 기준임을 명시 (기존엔 하드코딩 고정값을 '저장값'으로 표시)
                note = if (lastUnix > 0) "오프라인 — ${fmtTime(lastUnix)} 저장 환율" else "오프라인(내장 기본값 · 부정확)"
            }
            loading = false
        }
    }
    LaunchedEffect(Unit) {
        // v1.1: 시작 시 캐시 즉시 표시 → 백그라운드 갱신 (오프라인에서도 마지막 실제 환율 유지)
        prefs.getString("cache", null)?.let { c ->
            parseRates(c)?.let { d -> rates = d.rates; lastUnix = d.lastUnix; nextUnix = d.nextUnix; note = "저장된 환율 (${fmtTime(d.lastUnix)})" }
        }
        prefs.getString("cache_prev", null)?.let { c -> prevRates = parseRates(c)?.rates }   // v1.2
        refresh(silent = true)
    }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                val now = System.currentTimeMillis() / 1000
                if (nextUnix in 1 until now && !loading) refresh(silent = true)
            }
        }
        owner.lifecycle.addObserver(obs); onDispose { owner.lifecycle.removeObserver(obs) }
    }
    LaunchedEffect(nextUnix) {
        if (nextUnix > 0) {
            val waitMs = (nextUnix - System.currentTimeMillis() / 1000) * 1000 + 60_000
            if (waitMs > 0) { delay(waitMs); refresh(silent = true) }
        }
    }

    val availCodes = (rates.keys + CUR_NAMES.keys).filter { it.length == 3 }.toSet()

    Column(Modifier.fillMaxSize()) {
        // 상단 바
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("💱 환율 라이브", Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground)
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
            else TextButton(onClick = { refresh() }) { Text("새로고침") }
        }
        Row(Modifier.padding(start = 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (live) Color(0xFF2EB872) else Color(0xFFE0A53C)))
            Spacer(Modifier.width(6.dp))
            Text(note + (if (live) " · ${availCodes.size}개 통화 · 갱신 ${fmtTime(lastUnix)}" else ""),
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.background) {
            listOf("변환", "관심목록", "설정").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
            }
        }
        when (tab) {
            0 -> ConverterTab(rates, from, to, amount, { amount = it },
                { picker = "from" }, { picker = "to" },
                { val t = from; from = to; to = t; prefs.edit().putString("from", from).putString("to", to).apply() })
            1 -> WatchlistTab(rates, prevRates, base, baseAmount, { baseAmount = it }, favs,
                onPickBase = { picker = "base" }, onAddFav = { picker = "addfav" },
                onRemoveFav = { code -> favs.remove(code); saveFavs() })
            else -> SettingsTab(themeIdx, onTheme, lastUnix, nextUnix, live, availCodes.size)
        }
    }

    if (picker != null) {
        val exclude = if (picker == "addfav") favs.toSet() else emptySet()
        CurrencyPicker(orderedCodes(availCodes).filter { it !in exclude },
            onDismiss = { picker = null }) { code ->
            when (picker) {
                "from" -> { from = code; prefs.edit().putString("from", code).apply() }
                "to" -> { to = code; prefs.edit().putString("to", code).apply() }
                "base" -> { base = code; prefs.edit().putString("base", code).apply() }
                "addfav" -> { if (code !in favs) { favs.add(code); saveFavs() } }
            }
            picker = null
        }
    }
}

@Composable
private fun ConverterTab(rates: Map<String, Double>, from: String, to: String, amount: String,
                         onAmount: (String) -> Unit, onFrom: () -> Unit, onTo: () -> Unit, onSwap: () -> Unit) {
    val ctx = LocalContext.current
    val amt = amount.toDoubleOrNull() ?: 0.0
    val rf = rates[from] ?: 1.0; val rt = rates[to] ?: 1.0
    val converted = amt * (rt / rf)
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        OutlinedTextField(amount, { onAmount(it.filter { c -> c.isDigit() || c == '.' }) },
            label = { Text("금액") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        Text("보낼 통화 (From)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
        CurField(from, onFrom)
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            FilledTonalButton(onClick = onSwap) { Text("⇅  바꾸기") }
        }
        Text("받을 통화 (To)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 6.dp))
        CurField(to, onTo)
        Spacer(Modifier.height(20.dp))
        // v1.2: 결과 탭 → 클립보드 복사
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
            .clickable {
                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cb.setPrimaryClip(ClipData.newPlainText("환율", "${fmt(converted)} $to"))
                Toast.makeText(ctx, "복사됨: ${fmt(converted)} $to", Toast.LENGTH_SHORT).show()
            }
            .padding(20.dp)) {
            Column {
                Text("$amount $from =", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${fmt(converted)} $to", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("1 $from = ${fmt(rt / rf)} $to", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp))
                Text("탭하면 결과가 복사됩니다", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun WatchlistTab(rates: Map<String, Double>, prevRates: Map<String, Double>?, base: String, baseAmount: String, onBaseAmount: (String) -> Unit,
                         favs: SnapshotStateList<String>, onPickBase: () -> Unit, onAddFav: () -> Unit, onRemoveFav: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("기준 통화", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 6.dp))
        CurField(base, onPickBase)
        OutlinedTextField(baseAmount, { onBaseAmount(it.filter { c -> c.isDigit() || c == '.' }) },
            label = { Text("기준 금액 (${base})") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("관심 통화", Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            FilledTonalButton(onClick = onAddFav, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)) { Text("＋ 추가") }
        }
        val amt = baseAmount.toDoubleOrNull() ?: 0.0
        val rb = rates[base] ?: 1.0
        if (favs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("관심 통화가 없어요.\n‘＋ 추가’로 비교할 나라를 담아보세요.", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(favs.toList()) { code ->
                    val rc = rates[code] ?: 1.0
                    val conv = amt * (rc / rb)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(curFlag(code), fontSize = 26.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("$code  ${curName(code)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${fmt(conv)} $code", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("1 $code = ${fmt(rb / rc)} $base", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                // v1.2: 직전 공시 대비 변동 (1 code 가치 기준)
                                val pb = prevRates?.get(base); val pc = prevRates?.get(code)
                                if (pb != null && pc != null && pc != 0.0 && rc != 0.0) {
                                    val chg = ((rb / rc) / (pb / pc) - 1) * 100
                                    val (sym, col) = when {
                                        chg >= 0.005 -> "▲" to Color(0xFFE0574D)
                                        chg <= -0.005 -> "▼" to Color(0xFF3A7BD5)
                                        else -> "≈" to Color(0xFF8A8F98)
                                    }
                                    Text("  $sym${String.format(Locale.US, "%.2f", kotlin.math.abs(chg))}%",
                                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = col)
                                }
                            }
                        }
                        IconButton(onClick = { onRemoveFav(code) }) {
                            Text("✕", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(themeIdx: Int, onTheme: (Int) -> Unit, lastUnix: Long, nextUnix: Long, live: Boolean, count: Int) {
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("🎨 디자인 테마", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(10.dp))
        FX_THEMES.forEachIndexed { i, t ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .border(if (themeIdx == i) 2.dp else 1.dp,
                    if (themeIdx == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(14.dp))
                .clickable { onTheme(i) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(Color(t.accent)))
                Spacer(Modifier.width(12.dp))
                Text("${t.emoji} ${t.name}", Modifier.weight(1f), fontSize = 16.sp,
                    fontWeight = if (themeIdx == i) FontWeight.Bold else FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface)
                if (themeIdx == i) Text("✓", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("ℹ️ 환율 정보", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(
            (if (live) "상태: 실시간 · $count 개 통화\n마지막 갱신: ${fmtTime(lastUnix)}\n다음 갱신: ${fmtTime(nextUnix)}"
            else "상태: 오프라인(저장값)") +
            "\n\n환율은 open.er-api.com 무료 데이터(약 24시간마다 공시 갱신) 기준이며 참고용입니다. 본 앱은 개인정보를 수집하지 않고, 환율 조회 외 네트워크 통신을 하지 않습니다.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CurField(code: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
        .clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(curFlag(code), fontSize = 22.sp)
        Spacer(Modifier.width(10.dp))
        Text(code, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.width(8.dp))
        Text(curName(code), Modifier.weight(1f), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("▾", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CurrencyPicker(codes: List<String>, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    val filtered = remember(q, codes) {
        if (q.isBlank()) codes else codes.filter { it.contains(q, true) || curName(it).contains(q, true) }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f)) {
            Column(Modifier.padding(16.dp)) {
                Text("통화 선택", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(q, { q = it }, label = { Text("검색 (코드/국가)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                LazyColumn(Modifier.weight(1f)) {
                    items(filtered) { code ->
                        Row(Modifier.fillMaxWidth().clickable { onPick(code) }.padding(vertical = 12.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(curFlag(code), fontSize = 22.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(code, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(10.dp))
                            Text(curName(code), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("닫기") }
            }
        }
    }
}

// v1.1: 네트워크와 파싱 분리 — 성공 응답 원문을 캐시에 저장하기 위함
private fun fetchRaw(): String? {
    return try {
        val url = URL("https://open.er-api.com/v6/latest/USD")
        val con = url.openConnection() as HttpURLConnection
        con.connectTimeout = 7000; con.readTimeout = 7000; con.requestMethod = "GET"
        if (con.responseCode != 200) { con.disconnect(); return null }
        val text = con.inputStream.bufferedReader().use { it.readText() }
        con.disconnect()
        text
    } catch (e: Exception) { null }
}

private fun parseRates(text: String): FxData? {
    return try {
        val obj = JSONObject(text)
        if (obj.optString("result") != "success") return null
        val r = obj.getJSONObject("rates")
        val m = HashMap<String, Double>()
        val it = r.keys()
        while (it.hasNext()) { val k = it.next(); m[k] = r.getDouble(k) }
        FxData(m, obj.optLong("time_last_update_unix", 0L), obj.optLong("time_next_update_unix", 0L))
    } catch (e: Exception) { null }
}
