package pl.velvet.recipes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.Collator
import java.util.Locale

private val Bg = Color(0xFFFFF7E6)
private val CardBg = Color(0xFFFFFDF8)
private val Tx = Color(0xFF3D2A14)
private val Muted = Color(0xFF8A7355)
private val Border = Color(0xFFF3E1BD)
private val Accent = Color(0xFFC2570C)
private val AccentBg = Color(0xFFFFE9C7)
private val Sage = Color(0xFF946200)
private val SageBg = Color(0xFFFFF0B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Accent, background = Bg, surface = CardBg, onSurface = Tx, onBackground = Tx,
                )
            ) { AppRoot() }
        }
    }
}

@Composable
fun AppRoot() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    if (showSplash) {
        LaunchedEffect(Unit) {
            delay(4000) // czas wyświetlania splasha (jak w VelvetHome)
            showSplash = false
        }
    }
    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 1000, easing = SoftEasing),
        label = "splash_to_home"
    ) { splash -> if (splash) SplashScreen() else App() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun App() {
    val ctx = LocalContext.current
    var recipes by remember { mutableStateOf(Repo.cached(ctx)) }
    var status by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(reload) {
        status = "Odświeżam…"
        status = try {
            recipes = Repo.fetch(ctx)
            null
        } catch (e: Exception) {
            if (recipes.isEmpty()) "Brak połączenia i brak zapisanych przepisów." else "Brak połączenia – pokazuję zapisane przepisy."
        }
    }

    val collator = remember { Collator.getInstance(Locale("pl")) }
    val cats = recipes.mapNotNull { it.category }.distinct().sortedWith(collator)
    val tags = recipes.flatMap { it.tags }.distinct().sortedWith(collator)
    if (cat.isNotEmpty() && cat !in cats) cat = ""
    if (tag.isNotEmpty() && tag !in tags) tag = ""
    val q = query.trim().lowercase()
    val shown = recipes.filter {
        (cat.isEmpty() || it.category == cat) &&
            (tag.isEmpty() || tag in it.tags) &&
            (q.isEmpty() || (it.title + " " + it.ingredients.joinToString(" ")).lowercase().contains(q))
    }.sortedWith { a, b -> collator.compare(a.title, b.title) }

    Box(Modifier.fillMaxSize().background(AppBackground).statusBarsPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 40.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Velvet Recipes", color = Bg, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { reload++ }) { Text("Odśwież", color = Bg) }
                }
                val line = status ?: (recipes.size.toString() + " przepisów" +
                    if (shown.size != recipes.size) " · pokazano ${shown.size}" else "")
                Text(line, color = Bg.copy(alpha = 0.85f), fontSize = 14.sp, modifier = Modifier.padding(bottom = 10.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    placeholder = { Text("Szukaj przepisu lub składnika") },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardBg, unfocusedContainerColor = CardBg,
                        focusedBorderColor = Accent, unfocusedBorderColor = Border,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(
                    Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Chip("Wszystkie", cat.isEmpty()) { cat = "" }
                    cats.forEach { c -> Chip(c, cat == c) { cat = c } }
                    tags.forEach { t -> Chip("# $t", tag == t) { tag = if (tag == t) "" else t } }
                }
            }
            if (shown.isEmpty() && recipes.isNotEmpty()) {
                item { Text("Nic nie pasuje do wyszukiwania.", color = Bg, modifier = Modifier.padding(24.dp)) }
            }
            items(shown, key = { it.id }) { RecipeCard(it) }
        }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected, onClick = onClick, label = { Text(label, fontSize = 13.sp) },
        shape = RoundedCornerShape(999.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CardBg, labelColor = Tx,
            selectedContainerColor = Color(0xFF4E1D03), selectedLabelColor = Bg,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected, borderColor = Border, selectedBorderColor = Color(0xFF4E1D03),
        ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeCard(r: Recipe) {
    var open by rememberSaveable(r.id) { mutableStateOf(false) }
    val uri = LocalUriHandler.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Border),
        modifier = Modifier.fillMaxWidth().clickable { open = !open },
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    (r.num?.let { "#$it  " } ?: "") + r.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    color = Tx, modifier = Modifier.weight(1f, fill = false),
                )
                if (r.rating > 0) {
                    Text(
                        "★".repeat(r.rating) + "☆".repeat(3 - r.rating),
                        color = Accent, fontSize = 15.sp, modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }
            FlowRow(
                Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                r.category?.let { Pill(it, Accent, AccentBg) }
                r.tags.forEach { Pill(it, Accent, Color.Transparent, outlined = true) }
            }
            if (open) {
                r.image?.let {
                    AsyncImage(
                        model = it, contentDescription = r.title, contentScale = ContentScale.FillWidth,
                        modifier = Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(10.dp)),
                    )
                }
                val info = listOfNotNull(r.time?.let { "Czas: $it" }, r.servings?.let { "Porcje: $it" }).joinToString(" · ")
                if (info.isNotEmpty()) Text(info, color = Tx, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                if (r.ingredients.isNotEmpty()) {
                    Heading("Składniki")
                    r.ingredients.forEach { Text("•  $it", color = Tx, modifier = Modifier.padding(bottom = 4.dp)) }
                }
                if (r.steps.isNotEmpty()) {
                    Heading("Przygotowanie")
                    r.steps.forEachIndexed { i, s ->
                        Text("${i + 1}.  $s", color = Tx, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
                r.kcal?.let { KcalBox(it) }
                r.notes?.let {
                    Text(
                        it, color = Tx, fontSize = 14.sp,
                        modifier = Modifier.padding(top = 12.dp).fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)).background(SageBg).padding(12.dp),
                    )
                }
                r.remarks?.let { Heading("Uwagi"); Text(it, color = Tx) }
                r.source?.let { src ->
                    val host = src.removePrefix("https://").removePrefix("www.").substringBefore('/')
                    Text(
                        "Źródło: $host", color = Accent, fontSize = 13.sp, textDecoration = TextDecoration.Underline,
                        modifier = Modifier.padding(top = 12.dp).clickable { uri.openUri(src) },
                    )
                }
            }
        }
    }
}

@Composable
private fun KcalBox(k: Kcal) {
    @Composable
    fun Line(label: String, value: Int) {
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Tx, modifier = Modifier.weight(1f))
            Text("ok. $value kcal", color = Tx, fontWeight = FontWeight.Bold)
        }
    }
    Column(
        Modifier.padding(top = 14.dp).fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)).background(AccentBg).padding(12.dp),
    ) {
        Text("Kalorie", color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
        Line("Cała potrawa", k.total)
        k.per100?.let { Line("Na 100 ${k.unit}", it) }
        k.each?.let { Line("Na ${k.eachLabel ?: "sztukę"}", it) }
        val info = listOfNotNull(k.weight?.let { "Masa po przygotowaniu ok. $it ${k.unit}." }, k.note).joinToString(" ")
        if (info.isNotEmpty()) Text(info, color = Tx, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text, color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
    )
}

@Composable
private fun Pill(text: String, fg: Color, bg: Color, outlined: Boolean = false) {
    val shape = RoundedCornerShape(6.dp)
    Text(
        text, color = fg, fontSize = 12.sp,
        modifier = Modifier.clip(shape).background(bg)
            .then(if (outlined) Modifier.border(1.dp, fg, shape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
