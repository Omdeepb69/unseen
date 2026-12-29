package app.unseen.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unseen.data.text
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

/** A recorded run. Values are stored once and shared between steps. */
class Trace(val steps: List<StepShot>, val values: List<JSONObject>, val out: String, val truncated: Boolean) {
    class Frame(val name: String, val line: Int, val vars: Map<String, Int>, val file: String)
    class StepShot(val line: Int, val event: String, val depth: Int, val frames: List<Frame>, val out: Int, val result: Int?)
    companion object {
        fun of(o: JSONObject): Trace {
            val s = o.getJSONArray("steps"); val v = o.getJSONArray("values")
            return Trace(List(s.length()) { i -> s.getJSONObject(i).let { x ->
                val f = x.getJSONArray("f")
                StepShot(x.getInt("l"), x.getString("e"), x.getInt("d"), List(f.length()) { k -> f.getJSONObject(k).let { y -> val vars = y.getJSONObject("v")
                    Frame(y.getString("n"), y.getInt("l"), vars.keys().asSequence().associateWith { n -> vars.getInt(n) }, y.getString("f")) } }, x.optInt("o"), if (x.has("r")) x.getInt("r") else null)
            } }, List(v.length()) { v.getJSONObject(it) }, o.text("out"), o.optBoolean("truncated"))
        }
    }
}

/**
 * Which variables index which sequences, read from the source. In a[right - k] only `right` is a
 * position and k is a distance, so compound expressions count a name only if it leads or is also used alone.
 */
fun indexNames(source: String): Map<String, Set<String>> {
    val out = HashMap<String, MutableSet<String>>()
    val uses = Regex("""([A-Za-z_]\w*)\[([^\[\]:]+)]""").findAll(source).map { it.groupValues[1] to Regex("""[A-Za-z_]\w*""").findAll(it.groupValues[2]).map { m -> m.value }.toList() }.filter { it.second.isNotEmpty() }.toList()
    val alone = uses.filter { it.second.size == 1 }.map { it.second[0] }.toSet()
    for ((list, names) in uses) names.forEachIndexed { i, n -> if (i == 0 || n in alone) out.getOrPut(list) { HashSet() } += n }
    return out
}
private val pointerNames = setOf("i", "j", "k", "l", "r", "lo", "hi", "mid", "left", "right", "start", "end", "slow", "fast", "read", "write", "low", "high", "pos", "top")

@Composable
fun TraceView(trace: Trace, main: String, modifier: Modifier = Modifier, failure: Failure? = null, files: Map<String, String> = emptyMap()) {
    val c = Ui.c
    if (trace.steps.isEmpty()) { Column(modifier) { failure?.let { FailureView(it) } ?: Empty("Nothing to step through", "No line of your code ran.") }; return }
    var at by rememberSaveable(trace) { mutableIntStateOf(0) }
    var playing by remember(trace) { mutableStateOf(false) }
    LaunchedEffect(playing, trace) { while (playing) { delay(550); if (at < trace.steps.lastIndex) at++ else playing = false } }
    val step = trace.steps[at.coerceIn(trace.steps.indices)]
    val previous = trace.steps.getOrNull(at - 1)
    val source = files[step.frames.lastOrNull()?.file] ?: main
    val lines = remember(source) { source.lines() }
    val list = rememberLazyListState()
    val sideways = rememberScrollState()
    LaunchedEffect(step.line) {
        val seen = list.layoutInfo.visibleItemsInfo
        val i = step.line - 1
        if (seen.isEmpty() || i !in seen.first().index + 1 until seen.last().index) list.scrollToItem((i - 2).coerceAtLeast(0))
    }
    Column(modifier) {
        LazyColumn(Modifier.fillMaxWidth().background(c.code).heightIn(max = 230.dp).padding(vertical = 6.dp), list) {
            itemsIndexed(lines) { i, l ->
                val here = i + 1 == step.line
                Row(Modifier.fillMaxWidth().background(if (here) (if (step.event == "exception") c.wrong else c.frontier) else c.code).padding(horizontal = 12.dp, vertical = 2.dp)) {
                    Txt("${i + 1}", Type.code, if (here) c.on else c.soft, Modifier.width(34.dp))
                    Box(Modifier.weight(1f).horizontalScroll(sideways)) { if (here) BasicText(l, style = Type.code.copy(color = c.on, fontWeight = FontWeight(600)), softWrap = false) else BasicText(highlighted(l), style = Type.code.copy(color = c.ink), softWrap = false) }
                }
            }
        }
        Scrubber(at, trace.steps.size, playing, { at = it; playing = false }) { playing = !playing; if (playing && at == trace.steps.lastIndex) at = 0 }
        Column(Modifier.padding(horizontal = Gutter)) {
            val f = step.frames.last()
            when (step.event) {
                "call" -> Txt("Call ${f.name}. A new frame goes on the stack.", Type.small, c.frontierInk)
                "return" -> Txt("${if (f.name == "<module>") "The program" else f.name} ${if (f.name == "<module>") "ends." else "returns ${step.result?.let { brief(trace.values[it]) }} and its frame is removed."}", Type.small, c.settledInk)
                "exception" -> Txt("Raised ${step.result?.let { trace.values[it].text("s").trim('\'', '"') }}", Type.small, c.wrongInk)
                else -> Txt("Line ${step.line} is about to run.", Type.small, c.soft)
            }
            if (trace.truncated && at == trace.steps.lastIndex) Txt("The recording stops here after ${trace.steps.size} steps. Use a smaller input to see the end.", Type.small, c.wrongInk)
            val stack = step.frames.filter { it.name != "<module>" }
            if (stack.isNotEmpty() && (step.depth > 2 || stack.size > 1)) {
                Gap(12.dp); Label("Call stack, newest first")
                Column(Modifier.padding(top = 4.dp)) {
                    stack.asReversed().take(7).forEachIndexed { i, fr ->
                        val args = fr.vars.entries.take(3).joinToString(", ") { "${it.key}=${brief(trace.values[it.value], 14)}" }
                        Box(Modifier.fillMaxWidth().padding(top = 2.dp).background(if (i == 0) c.frontier else c.raised).padding(10.dp, 5.dp)) { Txt("${fr.name}($args)", Type.code, if (i == 0) c.on else c.ink, max = 1) }
                    }
                    if (stack.size > 7) Label("and ${stack.size - 7} more below")
                }
            }
            Gap(12.dp)
            val names = remember(source) { indexNames(source) }
            val frame = if (f.vars.isEmpty() && step.frames.size > 1) step.frames.first() else f
            val old = previous?.frames?.lastOrNull { it.name == frame.name && it.vars.keys.any { k -> k in frame.vars } }
            val scalars = frame.vars.filter { trace.values[it.value].let { v -> v.has("s") && !v.has("v") } }
            val rest = frame.vars - scalars.keys
            Vars(scalars, trace, old)
            rest.forEach { (n, i) ->
                Gap(14.dp)
                Txt(n, Type.code.copy(fontWeight = FontWeight(700)), if (old != null && old.vars[n] != i) c.frontierInk else c.ink)
                val pointers = scalars.mapNotNull { (k, v) -> trace.values[v].let { x -> if (x.text("k") == "int") x.text("s").toIntOrNull()?.let { k to it } else null } }
                    .filter { (k, _) -> k in names[n].orEmpty() || (names[n] == null && k in pointerNames) }
                ValueView(trace.values[i], pointers, old?.vars?.get(n)?.let { trace.values[it] })
            }
            val shown = trace.out.take(step.out)
            if (shown.isNotBlank()) { Gap(16.dp); Label("Printed so far"); Box(Modifier.fillMaxWidth().background(c.raised).padding(12.dp)) { Txt(shown.trimEnd(), Type.code) } }
            if (failure != null && at == trace.steps.lastIndex) { Gap(16.dp); FailureView(failure) }
            Gap(24.dp)
        }
    }
}

@Composable
fun Scrubber(at: Int, total: Int, playing: Boolean, onMove: (Int) -> Unit, onPlay: () -> Unit) {
    val c = Ui.c
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(34.dp)
            .pointerInput(total) { detectTapGestures { onMove((it.x / size.width * total).toInt().coerceIn(0, total - 1)) } }
            .pointerInput(total) { detectHorizontalDragGestures { ch, _ -> onMove((ch.position.x / size.width * total).toInt().coerceIn(0, total - 1)) } }
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(at.toFloat(), 0f..(total - 1).coerceAtLeast(1).toFloat(), 0); setProgress { onMove(it.toInt()); true } }) {
            val y = size.height / 2 - 3.dp.toPx(); val h = 6.dp.toPx(); val x = if (total <= 1) size.width else size.width * at / (total - 1)
            drawRect(c.line, Offset(0f, y), Size(size.width, h)); drawRect(c.settled, Offset(0f, y), Size(x, h))
            drawRect(c.frontier, Offset((x - 5.dp.toPx()).coerceIn(0f, size.width - 10.dp.toPx()), y - 8.dp.toPx()), Size(10.dp.toPx(), h + 16.dp.toPx()))
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            Press("Back", Modifier.weight(1f), c.raised, c.ink, at > 0, true) { onMove(at - 1) }
            Press(if (playing) "Pause" else "Play", Modifier.weight(1f), c.raised, c.ink, total > 1, true, onPlay)
            Press("Step", Modifier.weight(1f), c.frontier, enabled = at < total - 1, small = true) { onMove(at + 1) }
        }
        Label("${at + 1} of $total", modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun Vars(vars: Map<String, Int>, trace: Trace, old: Trace.Frame?) {
    val c = Ui.c
    if (vars.isEmpty()) return
    Column {
        vars.entries.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), Arrangement.spacedBy(2.dp)) {
                pair.forEach { (n, i) ->
                    val changed = old != null && old.vars[n] != i
                    Row(Modifier.weight(1f).background(if (changed) c.frontier else c.raised).padding(10.dp, 7.dp)) {
                        Txt("$n  ", Type.code, if (changed) c.on else c.soft)
                        Txt(trace.values[i].text("s"), Type.code.copy(fontWeight = FontWeight(700)), if (changed) c.on else c.ink, max = 2)
                    }
                }
                if (pair.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

fun brief(v: JSONObject, max: Int = 40): String {
    val s = when {
        v.has("v") -> { val a = v.getJSONArray("v"); val body = (0 until minOf(a.length(), 8)).joinToString(", ") { brief(a.getJSONObject(it), 12) } + if (v.optInt("n") > 8) ", …" else ""
            when (v.text("k")) { "tuple" -> "($body)"; "set", "frozenset" -> "{$body}"; else -> "[$body]" } }
        v.has("e") -> { val a = v.getJSONArray("e"); "{" + (0 until minOf(a.length(), 4)).joinToString(", ") { a.getJSONArray(it).let { p -> brief(p.getJSONObject(0), 10) + ": " + brief(p.getJSONObject(1), 10) } } + "}" }
        v.has("a") -> { val a = v.getJSONObject("a"); if (a.has("val")) "${v.text("c")}(${brief(a.getJSONObject("val"), 10)})" else v.text("c") }
        v.text("k") == "ref" -> "↺"
        else -> v.text("s")
    }
    return if (s.length > max) s.take(max - 1) + "…" else s
}

private fun JSONArray.values() = List(length()) { getJSONObject(it) }

@Composable
fun ValueView(v: JSONObject, pointers: List<Pair<String, Int>> = emptyList(), old: JSONObject? = null) {
    val c = Ui.c
    when {
        v.has("v") -> {
            val items = v.getJSONArray("v").values()
            val before = old?.optJSONArray("v")?.values()
            val nested = items.isNotEmpty() && items.all { it.has("v") && it.text("k") != "tuple" }
            if (items.isEmpty()) Label("empty ${v.text("k")}")
            else if (nested) Column(Modifier.horizontalScroll(rememberScrollState())) {
                items.forEachIndexed { y, row -> Row(Modifier.padding(top = 2.dp)) { row.getJSONArray("v").values().forEachIndexed { x, cell -> Cell(brief(cell, 8), before?.getOrNull(y)?.optJSONArray("v")?.optJSONObject(x)?.let { brief(it, 8) != brief(cell, 8) } ?: false) } } }
            } else Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 4.dp)) {
                items.forEachIndexed { i, x ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val here = pointers.filter { it.second == i }
                        Cell(brief(x, 16), before != null && before.getOrNull(i)?.let { brief(it, 16) } != brief(x, 16), here.isNotEmpty())
                        if (v.text("k") !in setOf("set", "frozenset")) Txt("$i", Type.small.copy(fontSize = 11.sp), c.soft)
                        here.forEach { Txt(it.first, Type.code.copy(fontSize = 12.sp, fontWeight = FontWeight(700)), c.frontierInk) }
                    }
                }
                if (v.optInt("n") > items.size) Label("  and ${v.optInt("n") - items.size} more")
                pointers.filter { it.second == items.size }.forEach { Column(Modifier.padding(start = 6.dp)) { Txt(" ", Type.code); Txt("end", Type.small.copy(fontSize = 11.sp), c.soft); Txt(it.first, Type.code.copy(fontSize = 12.sp, fontWeight = FontWeight(700)), c.frontierInk) } }
            }
        }
        v.has("e") -> {
            val before = old?.optJSONArray("e")?.let { a -> List(a.length()) { a.getJSONArray(it).let { p -> brief(p.getJSONObject(0)) to brief(p.getJSONObject(1)) } }.toMap() }
            val e = v.getJSONArray("e")
            if (e.length() == 0) Label("empty dict")
            Column { for (i in 0 until e.length()) { val k = brief(e.getJSONArray(i).getJSONObject(0)); val x = brief(e.getJSONArray(i).getJSONObject(1))
                val changed = before != null && before[k] != x
                Row(Modifier.padding(top = 2.dp).background(if (changed) c.frontier else c.raised)) { Txt(k, Type.code, if (changed) c.on else c.ink, Modifier.padding(10.dp, 6.dp)); Txt("→ $x", Type.code, if (changed) c.on else c.soft, Modifier.padding(end = 10.dp, top = 6.dp, bottom = 6.dp)) } } }
        }
        v.has("a") -> ObjectView(v)
        else -> Txt(brief(v), Type.code)
    }
}

@Composable
private fun Cell(text: String, changed: Boolean, marked: Boolean = false) {
    val c = Ui.c
    Box(Modifier.padding(end = 2.dp).defaultMinSize(34.dp, 34.dp).background(if (changed) c.frontier else c.raised).then(if (marked) Modifier.border(2.dp, c.frontier) else Modifier).padding(horizontal = 7.dp), Alignment.Center) {
        Txt(text, Type.code, if (changed) c.on else c.ink)
    }
}

/** Linked nodes are drawn as a chain, binary trees by level, anything else as its fields. */
@Composable
private fun ObjectView(v: JSONObject) {
    val c = Ui.c
    val a = v.getJSONObject("a")
    when {
        a.has("next") -> Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            var n: JSONObject? = v
            while (n != null) {
                val f = n.optJSONObject("a")
                if (f == null) { Txt(if (n.text("k") == "ref") "back to an earlier node" else "None", Type.code, c.soft); break }
                Cell(brief(f.optJSONObject("val") ?: f.optJSONObject("key") ?: JSONObject().put("s", "node"), 8), false); Txt("→ ", Type.code, c.soft)
                n = f.optJSONObject("next")
            }
        }
        a.has("left") && a.has("right") -> TreeDraw(v)
        else -> Column { a.keys().asSequence().toList().forEach { k -> Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) { Txt(".$k  ", Type.code, c.soft); val x = a.getJSONObject(k); if (x.has("v") || x.has("e")) ValueView(x) else Txt(brief(x), Type.code) } } }
    }
}

@Composable
private fun TreeDraw(root: JSONObject) {
    class N(val label: String, val depth: Int, val parent: N?, var x: Float = 0f)
    val nodes = remember(root) {
        val out = ArrayList<N>(); var column = 0f
        fun walk(v: JSONObject?, d: Int, p: N?) { val a = v?.optJSONObject("a") ?: return; if (!a.has("left")) return
            val n = N(brief(a.optJSONObject("val") ?: a.optJSONObject("key") ?: JSONObject().put("s", "?"), 5), d, p); walk(a.optJSONObject("left"), d + 1, n); n.x = column++; out += n; walk(a.optJSONObject("right"), d + 1, n) }
        walk(root, 0, null); out
    }
    NodeCanvas(nodes.map { DrawNode(it.x, it.depth, it.label, Ui.c.raised, Ui.c.ink) }, nodes.mapNotNull { n -> n.parent?.let { nodes.indexOf(n) to nodes.indexOf(it) } })
}
