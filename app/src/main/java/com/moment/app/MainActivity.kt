package com.moment.app

import android.app.Activity
import androidx.core.view.WindowCompat
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.abs

private val Red = Color(0xFFD93629)
private val Mono = FontFamily.Monospace

data class Event(val id: String, val title: String, val at: Long, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MomentApp() }
    }
}

private fun loadEvents(raw: String?): List<Event> {
    if (raw == null) {
        val now = System.currentTimeMillis()
        return listOf(
            Event(UUID.randomUUID().toString(), "Sample · A new beginning", now + 12 * 86400000L, "LIFE"),
            Event(UUID.randomUUID().toString(), "Sample · Out of office", now + 35 * 86400000L, "TRAVEL"),
            Event(UUID.randomUUID().toString(), "Sample · The first day", now - 120 * 86400000L, "LIFE")
        )
    }
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            Event(item.getString("id"), item.getString("title"), item.getLong("at"), item.getString("category"))
        }
    }.getOrDefault(emptyList())
}

@Composable
private fun MomentApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("moment", 0) }
    var events by remember { mutableStateOf(loadEvents(prefs.getString("events", null))) }
    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(prefs.getBoolean("dark", systemDark)) }
    SideEffect {
        val window = (context as Activity).window
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var editor by remember { mutableStateOf<Event?>(null) }
    var creating by rememberSaveable { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Event?>(null) }
    var saveError by remember { mutableStateOf(false) }
    fun save(next: List<Event>) {
        val array = JSONArray()
        next.forEach { array.put(JSONObject().put("id", it.id).put("title", it.title).put("at", it.at).put("category", it.category)) }
        if (prefs.edit().putString("events", array.toString()).commit()) events = next else saveError = true
    }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val colors = if (dark) darkColorScheme(primary = Red, background = Color(0xFF101010), surface = Color(0xFF1C1C1C), onSurface = Color(0xFFF0EDE7), onBackground = Color(0xFFF0EDE7))
    else lightColorScheme(primary = Red, background = Color(0xFFF0EDE7), surface = Color(0xFFFAF9F6), onSurface = Color(0xFF191919), onBackground = Color(0xFF191919))
    MaterialTheme(colorScheme = colors) {
        val shown = events.filter { filter == 0 || (filter == 1 && it.at > now) || (filter == 2 && it.at <= now) }
            .sortedWith(compareBy<Event> { it.at <= now }.thenBy { abs(it.at - now) })
        Scaffold(containerColor = colors.background, floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { creating = true }, containerColor = Red, contentColor = Color.White, shape = RoundedCornerShape(28.dp)) {
                Text("+", fontSize = 26.sp); Spacer(Modifier.width(12.dp)); Text("NEW MOMENT", fontFamily = Mono, fontSize = 12.sp)
            }
        }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 108.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(Red, CircleShape)); Spacer(Modifier.width(8.dp)); Label("TIME UNTIL / TIME, KEPT.")
                        }
                        TextButton(onClick = { dark = !dark; prefs.edit().putBoolean("dark", dark).apply() }) { Text(if (dark) "LIGHT ◐" else "DARK ◑", fontFamily = Mono, fontSize = 11.sp, color = colors.onBackground) }
                    }
                    Spacer(Modifier.height(26.dp))
                    DotTitle()
                    Spacer(Modifier.height(12.dp))
                    Text("Something to look forward to.\nSomething to look back on.", fontSize = 15.sp, lineHeight = 23.sp, color = colors.onBackground.copy(alpha = .55f))
                    Spacer(Modifier.height(26.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL", "UPCOMING", "PAST").forEachIndexed { index, title ->
                            FilterChip(selected = filter == index, onClick = { filter = index }, label = { Text(title, fontFamily = Mono, fontSize = 11.sp) }, shape = CircleShape)
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Label(if (filter == 2) "THE MEMORY BANK" else "YOUR TIMELINE")
                        Label("%02d MOMENTS".format(shown.size))
                    }
                }
                if (shown.isEmpty()) item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("( + )", fontFamily = Mono, fontSize = 42.sp, color = Red)
                        Spacer(Modifier.height(20.dp))
                        Text("Make time for something.", fontSize = 20.sp)
                        Text("Add a moment to start your timeline.", fontSize = 13.sp, color = colors.onBackground.copy(alpha = .5f))
                    }
                }
                items(shown, key = { it.id }) { event -> EventCard(event, now, onClick = { editor = event }) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Label("EVERY SECOND HAS A STORY.", Modifier.padding(top = 8.dp))
                        Text("by @InukaWijerathna", fontFamily = Mono, fontSize = 12.sp,
                            color = colors.onBackground.copy(alpha = .5f))
                    }
                }
            }
        }
        if (creating || editor != null) EventEditor(editor, onDismiss = { creating = false; editor = null }, onSave = { event ->
            save(events.filterNot { it.id == event.id } + event)
            creating = false; editor = null
        }, onDelete = { deleting = editor; editor = null })
        deleting?.let { event ->
            AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Delete this moment?") }, text = { Text(event.title) }, confirmButton = {
                TextButton(onClick = { save(events.filterNot { it.id == event.id }); deleting = null }) { Text("DELETE", color = Red) }
            }, dismissButton = { TextButton(onClick = { deleting = null }) { Text("KEEP") } })
        }
        if (saveError) AlertDialog(onDismissRequest = { saveError = false }, title = { Text("Couldn't save") }, text = { Text("Your changes could not be stored. Free up device storage and try again.") }, confirmButton = { TextButton(onClick = { saveError = false }) { Text("OK") } })
    }
}

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = 10.sp, fontFamily = Mono, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .5f))
}

@Composable
private fun DotTitle() {
    val color = MaterialTheme.colorScheme.onBackground
    val glyphs = listOf("11111/00100/00100/00100/00100/00100/00100", "11111/00100/00100/00100/00100/00100/11111", "10001/11011/10101/10101/10001/10001/10001", "11111/10000/10000/11110/10000/10000/11111", "00000/00000/00000/00000/00000/00000/00000", "10001/10001/10001/10001/10001/10001/01110", "10001/11001/10101/10011/10001/10001/10001", "11111/00100/00100/00100/00100/00100/00100", "11111/00100/00100/00100/00100/00100/11111", "10000/10000/10000/10000/10000/10000/11111")
    Canvas(Modifier.fillMaxWidth().height(46.dp).semantics { contentDescription = "Time Until" }) {
        val step = minOf(size.width / (glyphs.size * 6f), size.height / 7f)
        glyphs.forEachIndexed { letter, glyph -> glyph.split('/').forEachIndexed { y, row -> row.forEachIndexed { x, bit ->
            if (bit == '1') drawCircle(color, step * .31f, Offset((letter * 6 + x + .5f) * step, (y + .5f) * step))
        } } }
    }
}

@Composable
private fun EventCard(event: Event, now: Long, onClick: () -> Unit) {
    val past = event.at <= now
    val seconds = abs(event.at - now) / 1000
    val underOneDay = seconds < 86400
    val timer = "%02d:%02d:%02d".format(seconds / 3600 % 24, seconds / 60 % 60, seconds % 60)
    val dayLabel = "${seconds / 86400} " + if (past) "DAYS AGO" else "DAYS TO GO"
    val date = Instant.ofEpochMilli(event.at).atZone(ZoneId.systemDefault())
    Card(onClick = onClick, shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Label(event.category)
                Text(if (past) "↗  SINCE" else "●  UNTIL", fontSize = 10.sp, fontFamily = Mono, color = if (past) MaterialTheme.colorScheme.onSurface.copy(alpha = .45f) else Red)
            }
            Spacer(Modifier.height(18.dp))
            Text(event.title, fontSize = 22.sp, fontWeight = FontWeight.Medium, lineHeight = 28.sp)
            Spacer(Modifier.height(20.dp))
            if (underOneDay) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val timerSize = (maxWidth.value / 5.2f).coerceAtMost(66f).sp
                    Text(timer, fontSize = timerSize, fontFamily = Mono,
                        letterSpacing = (-2).sp, lineHeight = timerSize,
                        maxLines = 1, softWrap = false,
                        color = if (past) MaterialTheme.colorScheme.onSurface.copy(alpha = .6f) else MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(8.dp))
                Label(if (past) "HOURS : MINUTES : SECONDS AGO" else "HOURS : MINUTES : SECONDS TO GO")
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text((seconds / 86400).toString().padStart(2, '0'), fontSize = 66.sp, fontFamily = Mono, letterSpacing = (-4).sp, lineHeight = 70.sp, color = if (past) MaterialTheme.colorScheme.onSurface.copy(alpha = .6f) else MaterialTheme.colorScheme.onSurface)
                    Text(if (past) "  DAYS AGO" else "  DAYS TO GO", Modifier.padding(bottom = 11.dp), fontFamily = Mono, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .5f))
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .09f))
            Spacer(Modifier.height(15.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Label(date.format(DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm")).uppercase())
                Text(if (underOneDay) dayLabel else timer, fontFamily = Mono, fontSize = 12.sp, color = Red)
            }
        }
    }
}

@Composable
private fun EventEditor(event: Event?, onDismiss: () -> Unit, onSave: (Event) -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    var title by rememberSaveable(event?.id) { mutableStateOf(event?.title ?: "") }
    var stamp by rememberSaveable(event?.id) { mutableLongStateOf(event?.at ?: (System.currentTimeMillis() + 86400000L)) }
    var category by rememberSaveable(event?.id) { mutableStateOf(event?.category ?: "LIFE") }
    val date = Instant.ofEpochMilli(stamp).atZone(ZoneId.systemDefault())
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (event == null) "A new moment." else "Your moment.", fontFamily = Mono) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it.take(80) }, label = { Text("What are you counting?") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(onClick = {
                DatePickerDialog(context, { _, y, m, d -> stamp = date.withYear(y).withDayOfMonth(1).withMonth(m + 1).withDayOfMonth(d).toInstant().toEpochMilli() }, date.year, date.monthValue - 1, date.dayOfMonth).show()
            }, modifier = Modifier.fillMaxWidth()) { Text(date.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"))) }
            OutlinedButton(onClick = {
                TimePickerDialog(context, { _, h, m -> stamp = date.withHour(h).withMinute(m).withSecond(0).withNano(0).toInstant().toEpochMilli() }, date.hour, date.minute, true).show()
            }, modifier = Modifier.fillMaxWidth()) { Text(date.format(DateTimeFormatter.ofPattern("HH:mm"))) }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("LIFE", "TRAVEL", "WORK").forEach { label -> FilterChip(selected = category == label, onClick = { category = label }, label = { Text(label, fontSize = 10.sp, fontFamily = Mono) }) }
            }
            if (event != null) TextButton(onClick = onDelete) { Text("DELETE MOMENT", color = Red, fontFamily = Mono, fontSize = 11.sp) }
        }
    }, confirmButton = {
        TextButton(enabled = title.isNotBlank(), onClick = { onSave(Event(event?.id ?: UUID.randomUUID().toString(), title.trim(), stamp, category)) }) { Text("SAVE MOMENT") }
    }, dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } })
}
