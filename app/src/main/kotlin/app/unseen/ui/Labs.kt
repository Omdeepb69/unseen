package app.unseen.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unseen.labs.*
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

class LabInfo(val id: String, val title: String, val ask: String)
val LabList = listOf(
    LabInfo("growth", "Growth", "How long until n breaks it?"),
    LabInfo("sorting", "Sorting", "Which order of work wastes least?"),
    LabInfo("binary-search", "Binary search", "Can you write rules that never miss?"),
    LabInfo("recursion", "Recursion", "Who is waiting for whom?"),
    LabInfo("dp", "Dynamic programming", "Which questions are asked twice?"),
    LabInfo("graph", "Graphs", "What does each search reach next?"),
    LabInfo("window", "Window", "Why does the left end never go back?"),
    LabInfo("stack", "Monotonic stack", "Who can still be an answer?"),
    LabInfo("tree", "Trees and heaps", "What does one operation touch?"),
    LabInfo("hash", "Hash table", "What happens when two keys want one slot?"),
    LabInfo("memory", "Memory", "How many names, how many objects?"),
)
private val pad = Modifier.padding(horizontal = 20.dp)

@Composable
fun LabScreen(id: String) {
    val nav = LocalNav.current
    val info = LabList.firstOrNull { it.id == id }
    Page(info?.title ?: "Lab", nav::back) { if (info == null) Empty("No such lab", "", "Go back", nav::back) else { Txt(info.ask, Type.title, modifier = pad.padding(top = 8.dp, bottom = 16.dp)); LabBody(id); Gap(40.dp) } }
}

@Composable
fun LabBody(id: String) = when (id) {
    "sorting" -> SortingLab(); "binary-search" -> SearchLab(); "recursion" -> RecursionLab(); "dp" -> DpLab(); "graph" -> GraphLab(); "window" -> WindowLab()
    "stack" -> StackLab(); "tree" -> TreeLab(); "hash" -> HashLabView(); "memory" -> MemoryLab(); else -> GrowthLab()
}

/** Shared time control: scrub, step, play. */
@Composable
private fun <T> Player(shots: List<T>, speed: Long = 500, body: @Composable (T) -> Unit) {
    var at by remember(shots) { mutableIntStateOf(0) }
    var playing by remember(shots) { mutableStateOf(false) }
    LaunchedEffect(playing, shots) { while (playing) { delay(speed); if (at < shots.lastIndex) at++ else playing = false } }
    Column { body(shots[at.coerceIn(shots.indices)]); Scrubber(at, shots.size, playing, { at = it; playing = false }) { playing = !playing; if (playing && at == shots.lastIndex) at = 0 } }
}

@Composable private fun Say(text: String) = Box(pad.fillMaxWidth().defaultMinSize(minHeight = 58.dp).padding(vertical = 8.dp)) { Txt(text, Type.body) }
@Composable private fun Fact(name: String, value: String, modifier: Modifier = Modifier) = Column(modifier.background(Ui.c.raised).padding(12.dp, 8.dp)) { Txt(value, Type.head); Label(name) }

class DrawNode(val x: Float, val depth: Int, val label: String, val fill: Color, val ink: Color)

/** Draws any tree whose nodes know their column and depth. Scrolls sideways when wide. */
@Composable
fun NodeCanvas(nodes: List<DrawNode>, edges: List<Pair<Int, Int>>, onTap: ((Int) -> Unit)? = null, cell: Int = 44) {
    if (nodes.isEmpty()) return
    val c = Ui.c; val tm = rememberTextMeasurer(); val wide = nodes.maxOf { it.x } + 1; val deep = nodes.maxOf { it.depth } + 1
    val style = Type.code.copy(fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight(600))
    Box(Modifier.horizontalScroll(rememberScrollState())) {
        Canvas(Modifier.padding(horizontal = 20.dp).width((wide * cell).dp).height((deep * 46).dp).semantics { contentDescription = "Tree: " + nodes.joinToString(", ") { it.label } }
            .then(if (onTap == null) Modifier else Modifier.pointerInput(nodes) { detectTapGestures { o -> nodes.indices.minByOrNull { hypot((nodes[it].x + 0.5f) * cell.dp.toPx() - o.x, nodes[it].depth * 46.dp.toPx() + 17.dp.toPx() - o.y) }?.let(onTap) } })) {
            fun mid(n: DrawNode) = Offset((n.x + 0.5f) * cell.dp.toPx(), n.depth * 46.dp.toPx() + 17.dp.toPx())
            edges.forEach { (a, b) -> drawLine(c.line, mid(nodes[a]), mid(nodes[b]), 2.dp.toPx()) }
            nodes.forEach { n -> val t = tm.measure(n.label, style.copy(color = n.ink)); val w = max(t.size.width + 12.dp.toPx(), 30.dp.toPx()); val o = mid(n)
                drawRect(n.fill, Offset(o.x - w / 2, o.y - 14.dp.toPx()), Size(w, 28.dp.toPx())); drawText(t, topLeft = Offset(o.x - t.size.width / 2, o.y - t.size.height / 2)) }
        }
    }
}

/** A row of labelled boxes, the plain way to show an array. */
@Composable
private fun Boxes(items: List<String>, fill: (Int) -> Color, under: (Int) -> String = { "$it" }, onTap: ((Int) -> Unit)? = null) {
    val c = Ui.c
    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        items.forEachIndexed { i, s ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val f = fill(i)
                Box(Modifier.padding(end = 2.dp).defaultMinSize(36.dp, 40.dp).background(f).then(if (f == c.ground) Modifier.border(1.dp, c.line) else Modifier).then(if (onTap != null) Modifier.clickable(role = Role.Button) { onTap(i) } else Modifier).padding(horizontal = 6.dp), Alignment.Center) {
                    Txt(s, Type.code.copy(fontWeight = FontWeight(600)), if (f == c.ground) c.soft else if (f == c.raised || f == c.line) c.ink else c.on)
                }
                Txt(under(i), Type.code.copy(fontSize = 11.sp, lineHeight = 14.sp), c.soft)
            }
        }
    }
}

@Composable
private fun SortingLab() {
    val c = Ui.c
    val kinds = listOf("Shuffled", "Nearly sorted", "Reversed", "Few values")
    var sort by remember { mutableStateOf(Sort.INSERTION) }; var kind by remember { mutableStateOf(kinds[0]) }; var n by remember { mutableIntStateOf(16) }; var seed by remember { mutableIntStateOf(1) }
    val input = remember(kind, n, seed) { val r = Random(seed); when (kind) { "Reversed" -> IntArray(n) { n - it }; "Few values" -> IntArray(n) { (1 + r.nextInt(4)) * n / 4 }; "Nearly sorted" -> IntArray(n) { it + 1 }.also { a -> repeat(max(1, n / 12)) { val i = r.nextInt(n - 1); val t = a[i]; a[i] = a[i + 1]; a[i + 1] = t } }; else -> (1..n).shuffled(r).toIntArray() } }
    val run = remember(input, sort) { sortRun(sort, input) }
    Choose(Sort.entries, sort, { it.label }, pad) { sort = it }; Gap(12.dp)
    Player(run.shots, if (n > 20) 60 else 220) { s ->
        Canvas(pad.fillMaxWidth().height(170.dp).semantics { contentDescription = "Bars: " + s.a.joinToString(" ") }) { val w = size.width / s.a.size; val top = s.a.max().toFloat(); s.a.forEachIndexed { i, v -> val h = v / top * size.height; drawRect(if (i in s.touch) c.frontier else if (i in s.done) c.settled else c.line, Offset(i * w, size.height - h), Size(w - 2.dp.toPx(), h)) } }
        Say(s.say)
        Row(pad.fillMaxWidth(), Arrangement.spacedBy(2.dp)) { Fact("comparisons", "${s.compares}", Modifier.weight(1f)); Fact("writes", "${s.writes}", Modifier.weight(1f)); Fact("extra memory", run.memory, Modifier.weight(1f)) }
    }
    Label("Input", modifier = pad); Gap(6.dp); Choose(kinds, kind, { it }, pad) { kind = it }; Gap(6.dp)
    Row(pad, Arrangement.spacedBy(6.dp)) { Choose(listOf(8, 16, 32), n, { "$it items" }) { n = it }; }; Gap(6.dp); Press("New numbers", pad, c.raised, c.ink, small = true) { seed++ }
    Section("Same input, all six", pad = PaddingValues(20.dp, 28.dp, 20.dp, 4.dp)); Prose("Before looking: which one does the fewest comparisons on “$kind”?", pad, color = c.soft); Gap(10.dp)
    var show by remember(input) { mutableStateOf(false) }
    if (!show) Press("Compare", pad, small = true) { show = true } else {
        val all = remember(input) { Sort.entries.map { it to sortRun(it, input, false) }.sortedBy { it.second.compares } }; val most = all.maxOf { it.second.compares }.toFloat()
        all.forEach { (k, r) -> Row(pad.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) { Txt(k.label, Type.small, modifier = Modifier.width(86.dp)); Box(Modifier.weight(1f)) { Box(Modifier.fillMaxWidth(r.compares / most).height(26.dp).background(if (r.compares == all[0].second.compares) c.settled else c.line)) }; Txt("  ${r.compares}", Type.code, modifier = Modifier.width(56.dp)) } }
    }
}

@Composable
private fun SearchLab() {
    val c = Ui.c
    val a = remember { listOf(2, 3, 3, 5, 8, 9, 9, 12, 15, 15, 18, 21) }
    var target by remember { mutableIntStateOf(9) }; var r by remember { mutableStateOf(SearchRules()) }
    Prose("Find the **first position whose value is at least the target**. Four choices make the loop. Some combinations miss, some never stop.", pad); Gap(14.dp)
    val run = remember(target, r) { searchRun(a, target, r) }
    Label("Target", modifier = pad); Choose(listOf(1, 3, 9, 10, 21, 30), target, { "$it" }, pad) { target = it }; Gap(12.dp)
    CodeView("lo, hi = 0, ${if (r.halfOpen) "len(a)" else "len(a) - 1"}\nwhile lo ${if (r.strict) "<" else "<="} hi:\n    mid = (lo + hi) // 2\n    if a[mid] >= target:\n        hi = ${if (r.hiMid) "mid" else "mid - 1"}\n    else:\n        lo = ${if (r.loPlus) "mid + 1" else "mid"}\nreturn lo"); Gap(8.dp)
    Column(pad, Arrangement.spacedBy(6.dp)) {
        Choose(listOf(true, false), r.halfOpen, { if (it) "hi = len(a)" else "hi = len(a) − 1" }) { r = r.copy(halfOpen = it) }; Choose(listOf(true, false), r.strict, { if (it) "lo < hi" else "lo <= hi" }) { r = r.copy(strict = it) }
        Choose(listOf(true, false), r.hiMid, { if (it) "hi = mid" else "hi = mid − 1" }) { r = r.copy(hiMid = it) }; Choose(listOf(true, false), r.loPlus, { if (it) "lo = mid + 1" else "lo = mid" }) { r = r.copy(loPlus = it) }
    }; Gap(16.dp)
    Player(run.shots, 900) { s ->
        Boxes(a.map { "$it" } + if (r.halfOpen || s.lo >= a.size) listOf("end") else emptyList(), { i -> if (i == a.size) c.ground else if (i == s.mid) c.frontier else if (i < s.lo) c.ground else if (i >= s.hi && (r.halfOpen || i > s.hi)) (if (a[i] >= target) c.settled else c.wrong) else c.raised }, { i -> buildString { if (i == s.lo) append("lo "); if (i == s.hi) append("hi "); if (i == s.mid) append("mid") }.ifBlank { "$i" } }); Say(s.say)
    }
    Column(pad.fillMaxWidth().background(if (run.problem.isEmpty()) c.settled else c.wrong).padding(14.dp)) { Txt(if (run.problem.isEmpty()) "Right for target $target: position ${run.answer}." else run.problem, Type.strong, c.on) }
    val all = remember(r) { (0..30).count { searchRun(a, it, r).problem.isEmpty() } }
    Gap(6.dp); Txt("These rules are right for $all of 31 possible targets.", Type.strong, if (all == 31) c.settledInk else c.wrongInk, pad)
    if (all == 31) Prose(if (r.halfOpen) "Invariant: everything before lo is too small, everything from hi on is large enough." else "Invariant: everything before lo is too small, everything after hi is large enough.", pad.padding(top = 6.dp)) else Label("There are two sound combinations. Find both.", modifier = pad)
}

@Composable
private fun RecursionLab() {
    val c = Ui.c
    val kinds = listOf("Fibonacci" to 2..6, "Factorial" to 1..8, "Subsets" to 1..4, "Permutations" to 1..3, "Halving" to 2..12)
    var kind by remember { mutableStateOf(kinds[0]) }; var n by remember { mutableIntStateOf(4) }
    Choose(kinds, kind, { it.first }, pad) { kind = it; n = n.coerceIn(it.second) }; Gap(8.dp)
    Row(pad, Arrangement.spacedBy(6.dp), Alignment.CenterVertically) { Press("−", fill = c.raised, ink = c.ink, small = true, enabled = n > kind.second.first) { n-- }; Txt("n = $n", Type.strong); Press("+", fill = c.raised, ink = c.ink, small = true, enabled = n < kind.second.last) { n++ } }; Gap(14.dp)
    val run = remember(kind, n) { recursionRun(kind.first, n) }
    Player(run.shots) { s ->
        val seen = s.on.toSet() + s.done; val top = s.on.lastOrNull()
        NodeCanvas(run.calls.map { k -> val f = if (k.id == top) c.frontier else if (k.id in s.on) c.fading else if (k.id in s.done) c.settled else c.ground; DrawNode(k.x, k.depth, if (k.id in seen) k.label else "", f, if (k.id in s.on && k.id != top && c.dark) c.ink else c.on) }, run.calls.mapNotNull { k -> k.parent?.takeIf { k.id in seen }?.let { k.id to it.id } }, cell = 52)
        Say(s.say); Label("Call stack: ${s.on.size} deep. Newest at the top.", modifier = pad); Gap(4.dp)
        Column(pad) { s.on.asReversed().forEachIndexed { i, id -> Box(Modifier.fillMaxWidth().padding(bottom = 2.dp).background(if (i == 0) c.frontier else c.raised).padding(10.dp, 6.dp)) { Txt(run.calls[id].label + if (i == 0) "" else "   waiting", Type.code, if (i == 0) c.on else c.ink) } } }; Gap(8.dp)
    }
    val distinct = run.calls.map { it.key }.distinct().size
    Say("${run.calls.size} calls in total, ${if (distinct == run.calls.size) "every one different." else "but only $distinct different questions. The rest is repeated work, which is what memoization removes."}")
}

@Composable
private fun DpLab() {
    val c = Ui.c
    var m by remember { mutableStateOf(DpModels[0]) }; var view by remember { mutableStateOf("State") }
    val run = remember(m) { dpRun(m) }
    Choose(DpModels, m, { it.name }, pad) { m = it }; Gap(16.dp); Txt(m.question, Type.head, modifier = pad); Gap(14.dp)
    Choose(listOf("State", "Call tree", "Cache", "Table", "Choices"), view, { it }, pad) { view = it }; Gap(16.dp)
    when (view) {
        "State" -> {
            Prose("What must you remember so that the rest can be decided without looking back? Decide before you read on.", pad); Gap(12.dp)
            var open by remember(m) { mutableStateOf(false) }
            if (!open) Press("I have an answer", pad, small = true) { open = true } else { CodeView(m.state + "\n" + m.formula, python = false); Gap(12.dp); Prose(m.why, pad); Gap(12.dp); Prose("There are **${m.rows.size * m.cols.size}** states. Plain recursion makes **${"%,d".format(run.naive)}** calls to answer them.", pad) }
        }
        "Call tree" -> { val t = run.tree
            if (t == null) Prose("Plain recursion needs **${"%,d".format(run.naive)}** calls here, too many to draw, to answer at most **${m.rows.size * m.cols.size}** different questions. See “Cache”.", pad)
            else { val counts = t.calls.groupingBy { it.key }.eachCount(); var pick by remember(m) { mutableStateOf<String?>(null) }
                Prose("${t.calls.size} calls, ${counts.size} different questions. Tap a call to find every copy of it.", pad); Gap(12.dp)
                NodeCanvas(t.calls.map { DrawNode(it.x, it.depth, it.label, if (it.key == pick) c.frontier else if (counts.getValue(it.key) > 1) c.line else c.settled, if (it.key == pick || counts.getValue(it.key) == 1) c.on else c.ink) }, t.calls.mapNotNull { k -> k.parent?.let { k.id to it.id } }, { pick = t.calls[it].key })
                Say(pick?.let { "Question “$it” is asked ${counts[it]} ${if (counts[it] == 1) "time" else "times"}." } ?: "Blue questions are asked once. Grey ones repeat.") } }
        "Cache" -> { // the order in which memoized recursion fills its dictionary
            val order = remember(m) { val out = ArrayList<Pair<Int, Int>>(); val seen = HashMap<Pair<Int, Int>, Int>(); var hits = 0; val log = ArrayList<Pair<List<Pair<Int, Int>>, String>>()
                fun f(i: Int, j: Int): Int { seen[i to j]?.let { hits++; log += out.toList() to "(${name(m, i, j)}) is already in the cache: $it. No work."; return it }; val v = m.cell(i, j) { a, b -> f(a, b) }.first; seen[i to j] = v; out += i to j; log += out.toList() to "Store (${name(m, i, j)}) = $v"; return v }; f(m.start.first, m.start.second); log to hits }
            Player(order.first) { (cells, say) -> Table(m) { i, j -> val k = i to j; if (k == cells.lastOrNull()) c.frontier to "${run.table[k]}" else if (k in cells) c.settled to "${run.table[k]}" else c.ground to "" }; Say(say) }
            Prose("Recursion with a cache computed **${order.first.last().first.size}** states and answered **${order.second}** more from memory. States left blank were never needed.", pad) }
        "Table" -> Player(run.shots) { s -> val i = run.shots.indexOf(s); val done = remember(m, i) { run.shots.take(i).map { it.at }.toSet() }
            Table(m) { a, b -> val k = a to b; if (k == s.at) c.frontier to "${s.value}" else if (k in s.from) c.settled to "${run.table[k]}" else if (k in done) c.raised to "${run.table[k]}" else c.ground to "" }
            Say(if (s.from.isEmpty()) "Base case (${name(m, s.at.first, s.at.second)}) = ${s.value}. It needs nothing else." else "(${name(m, s.at.first, s.at.second)}) = ${s.value}, from ${s.from.size} earlier ${if (s.from.size == 1) "cell" else "cells"}, shown in blue. They were ready because of the order we fill in.") }
        else -> { Prose("The table holds the value. To recover the choices, walk back from the answer and ask each cell which neighbour it came from.", pad); Gap(12.dp)
            Player(run.path.indices.toList()) { i -> val walked = run.path.take(i + 1); Table(m) { a, b -> val k = a to b; if (k == walked.last()) c.frontier to "${run.table[k]}" else if (k in walked) c.settled to "${run.table[k]}" else c.raised to "${run.table[k]}" }; Say(if (i == run.path.lastIndex) "Choices, in order: ${run.picks.joinToString(", ").ifEmpty { "none" }}." else "At (${name(m, walked.last().first, walked.last().second)}). Next, step to the cell it came from.") } }
    }
}
private fun name(m: DpModel, i: Int, j: Int) = if (m.rows.size == 1) "$j" else "$i, $j"

@Composable
private fun Table(m: DpModel, cell: (Int, Int) -> Pair<Color, String>) {
    val c = Ui.c
    Column(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Row { Box(Modifier.width(84.dp)); m.cols.forEach { Box(Modifier.width(40.dp), Alignment.Center) { Txt(it, Type.code, c.soft) } } }
        m.rows.forEachIndexed { i, r -> Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.width(84.dp).padding(end = 8.dp)) { Txt(r, Type.code.copy(fontSize = 12.sp), c.soft, max = 1) }
            m.cols.indices.forEach { j -> val (f, t) = cell(i, j); Box(Modifier.padding(1.dp).width(38.dp).height(38.dp).background(f).then(if (f == c.ground) Modifier.border(1.dp, c.line) else Modifier), Alignment.Center) { Txt(t, Type.code.copy(fontWeight = FontWeight(700)), if (f == c.raised) c.ink else c.on) } } } }
    }
}

@Composable
private fun GraphLab() {
    val c = Ui.c; val tm = rememberTextMeasurer()
    val spots = remember { mutableStateListOf(Offset(.15f, .2f), Offset(.5f, .1f), Offset(.85f, .25f), Offset(.2f, .7f), Offset(.55f, .52f), Offset(.85f, .85f)) }
    val edges = remember { mutableStateListOf(Edge(0, 1, 4), Edge(0, 3, 2), Edge(1, 4, 1), Edge(3, 4, 7), Edge(1, 2, 5), Edge(4, 5, 3), Edge(2, 5, 1)) }
    var kind by remember { mutableStateOf("BFS") }; var tool by remember { mutableStateOf("Move") }; var from by remember { mutableStateOf<Int?>(null) }; var start by remember { mutableIntStateOf(0) }; var version by remember { mutableIntStateOf(0) }
    var arrows by remember { mutableStateOf(false) }; val directed = kind == "Order" || arrows && kind !in setOf("Prim", "Kruskal"); val weighted = kind in setOf("Dijkstra", "Prim", "Kruskal")
    val shots = remember(kind, start, version, spots.size, directed) { graphRun(kind, spots.size, edges.toList(), start, directed) }
    Choose(listOf("BFS", "DFS", "Dijkstra", "Prim", "Kruskal", "Order"), kind, { if (it == "Order") "Topological" else it }, pad) { kind = it }; Gap(12.dp)
    Player(shots, 900) { s ->
        Canvas(pad.fillMaxWidth().height(290.dp).background(c.code).semantics { contentDescription = "Graph. Settled: ${s.settled.joinToString { "${'A' + it}" }}. Frontier: ${s.frontier.joinToString { "${'A' + it}" }}" }
            .pointerInput(tool, spots.size, edges.size) { detectTapGestures { o -> val hit = spots.indices.minByOrNull { hypot(spots[it].x * size.width - o.x, spots[it].y * size.height - o.y) }?.takeIf { hypot(spots[it].x * size.width - o.x, spots[it].y * size.height - o.y) < 34.dp.toPx() }
                when (tool) {
                    "Weight" -> edges.indices.minByOrNull { val e = edges[it]; hypot((spots[e.a].x + spots[e.b].x) / 2 * size.width - o.x, (spots[e.a].y + spots[e.b].y) / 2 * size.height - o.y) }?.let { val e = edges[it]; edges[it] = Edge(e.a, e.b, if (e.w >= 9) -4 else if (e.w < 0) 1 else e.w + 1); version++ }
                    "Add" -> if (hit == null && spots.size < 12) { spots += Offset(o.x / size.width, o.y / size.height); version++ }
                    "Connect" -> if (hit != null) { val f = from; if (f == null) from = hit else { if (f != hit) { val old = edges.indexOfFirst { it.a == f && it.b == hit || it.a == hit && it.b == f }; if (old >= 0) edges.removeAt(old) else edges += Edge(f, hit, 1 + (f * 3 + hit * 5) % 9) ; version++ }; from = null } }
                    else -> if (hit != null) { start = hit; version++ } } } }
            .pointerInput(tool, spots.size) { if (tool == "Move") { var held = -1; detectDragGestures({ o -> held = spots.indices.minByOrNull { hypot(spots[it].x * size.width - o.x, spots[it].y * size.height - o.y) } ?: -1 }) { ch, d -> if (held >= 0) { ch.consume(); val p = spots[held]; spots[held] = Offset((p.x + d.x / size.width).coerceIn(.06f, .94f), (p.y + d.y / size.height).coerceIn(.07f, .93f)) } } } }) {
            fun at(i: Int) = Offset(spots[i].x * size.width, spots[i].y * size.height)
            edges.forEachIndexed { i, e -> val on = i in s.tree; val p = at(e.a); val q = at(e.b); drawLine(if (on) c.settled else c.line, p, q, (if (on) 5 else 2).dp.toPx())
                val mid = Offset((p.x + q.x) / 2, (p.y + q.y) / 2)
                if (directed) { val d = hypot(q.x - p.x, q.y - p.y).coerceAtLeast(1f); val u = Offset((q.x - p.x) / d, (q.y - p.y) / d); val tip = Offset(q.x - u.x * 20.dp.toPx(), q.y - u.y * 20.dp.toPx()); val k = 10.dp.toPx(); for (sgn in listOf(-1, 1)) drawLine(c.ink, tip, Offset(tip.x - u.x * k + sgn * u.y * k * .6f, tip.y - u.y * k - sgn * u.x * k * .6f), 2.dp.toPx()) }
                if (weighted) label(tm, "${e.w}", mid, c.ink, c.code) }
            spots.indices.forEach { i -> val f = if (i == s.at) c.frontier else if (i in s.settled) c.settled else if (i in s.frontier) androidx.compose.ui.graphics.lerp(c.code, c.frontier, .6f) else c.raised; val r = 18.dp.toPx(); drawRect(f, Offset(at(i).x - r, at(i).y - r), Size(2 * r, 2 * r)); if (i == from) drawRect(c.ink, Offset(at(i).x - r, at(i).y - r), Size(2 * r, 2 * r), style = Stroke(3.dp.toPx()))
                label(tm, "${'A' + i}", at(i), if (f == c.raised) c.ink else c.on, null); s.dist[i]?.let { label(tm, "$it", Offset(at(i).x + r + 8.dp.toPx(), at(i).y - r), c.settledInk, null) } }
        }
        Say(s.say); Txt("Frontier  " + s.frontier.joinToString(" ") { "${'A' + it}" }.ifEmpty { "empty" }, Type.code, c.frontierInk, pad); Txt("Settled   " + s.settled.joinToString(" ") { "${'A' + it}" }.ifEmpty { "none" }, Type.code, c.settledInk, pad)
    }
    Label("Edit the graph. " + when (tool) { "Move" -> "Drag a vertex. Tap one to start from it."; "Add" -> "Tap an empty place."; "Weight" -> "Tap near the middle of an edge to change its weight: up to 9, then −4, then 1."; else -> "Tap two vertices to connect or disconnect them. With arrows, the first points to the second." }, modifier = pad); Gap(6.dp)
    Choose(listOf("Move", "Add", "Connect", "Weight"), tool, { it }, pad) { tool = it; from = null }; Gap(6.dp)
    if (kind !in setOf("Prim", "Kruskal", "Order")) { Choose(listOf(false, true), arrows, { if (it) "Arrows" else "Two-way edges" }, pad) { arrows = it }; Gap(6.dp) }
    Press("Clear all edges", pad, c.raised, c.ink, small = true) { edges.clear(); version++ }
}

private fun DrawScope.label(tm: TextMeasurer, s: String, at: Offset, ink: Color, back: Color?) { val t = tm.measure(s, Type.code.copy(color = ink, fontWeight = FontWeight(700), fontSize = 13.sp, lineHeight = 15.sp)); val o = Offset(at.x - t.size.width / 2, at.y - t.size.height / 2); if (back != null) drawRect(back, o - Offset(4f, 0f), Size(t.size.width + 8f, t.size.height.toFloat())); drawText(t, topLeft = o) }

@Composable
private fun WindowLab() {
    val c = Ui.c
    val a = remember { mutableStateListOf(3, 4, 2, 5, 1, 1, 1, 6) }; var limit by remember { mutableIntStateOf(8) }; var version by remember { mutableIntStateOf(0) }
    val shots = remember(limit, version) { windowRun(a.toList(), limit) }; val truth = remember(limit, version) { bestWindow(a.toList(), limit) }
    Prose("Longest stretch whose sum is at most **$limit**. Tap a bar to change it. Try a negative value.", pad); Gap(10.dp)
    Choose(listOf(5, 8, 10, 14), limit, { "limit $it" }, pad) { limit = it }; Gap(14.dp)
    Player(shots, 800) { s ->
        Row(pad.fillMaxWidth().height(150.dp), Arrangement.spacedBy(2.dp), Alignment.Bottom) { a.forEachIndexed { i, v -> val inside = i in s.left..s.right
            Column(Modifier.weight(1f).clickable(role = Role.Button) { a[i] = if (v >= 7) -8 else if (v < 0) 1 else v + 1; version++ }.semantics { contentDescription = "Value $v, tap to change" }, horizontalAlignment = Alignment.CenterHorizontally) { Txt("$v", Type.code, if (v < 0) c.wrongInk else c.ink); Box(Modifier.fillMaxWidth().height((max(4, kotlin.math.abs(v) * 13)).dp).background(if (v < 0) c.wrong else if (inside) c.frontier else if (s.best?.contains(i) == true) c.settled else c.line)); Txt(if (i == s.left && i == s.right) "L R" else if (i == s.left) "L" else if (i == s.right) "R" else " ", Type.code, c.frontierInk) } } }
        Say(s.say)
    }
    val found = shots.last().best?.count() ?: 0; val real = truth?.count() ?: 0
    Column(pad.fillMaxWidth().background(if (found == real) c.settled else c.wrong).padding(14.dp)) { Txt(if (found == real) "The window finds $found. Checking every stretch agrees." else "The window finds $found, but a stretch of $real exists (positions ${truth!!.first} to ${truth.last}). A negative value made a wider window lighter, so a discarded left end was still needed.", Type.strong, c.on) }
}

@Composable
private fun StackLab() {
    var hand by remember { mutableStateOf(false) }
    Choose(listOf(false, true), hand, { if (it) "Push and pop by hand" else "Next larger value" }, pad) { hand = it }; Gap(14.dp)
    if (hand) StackByHand() else NextLarger()
}

@Composable
private fun StackByHand() {
    val c = Ui.c; val stack = remember { mutableStateListOf<Int>() }; val out = remember { mutableStateListOf<Int>() }; var next by remember { mutableIntStateOf(1) }
    val goals = listOf(listOf(3, 2, 4, 1), listOf(2, 1, 4, 3), listOf(4, 3, 2, 1), listOf(3, 1, 2, 4)); var goal by remember { mutableIntStateOf(0) }
    Prose("The numbers 1 to 4 arrive in order. Push each when it arrives, pop whenever you like. Make them come out in the order below. One of these four orders is impossible.", pad); Gap(12.dp)
    Choose(goals.indices.toList(), goal, { goals[it].joinToString(" ") }, pad) { goal = it; stack.clear(); out.clear(); next = 1 }; Gap(16.dp)
    Label("Stack, top on the right", modifier = pad); Gap(4.dp); if (stack.isEmpty()) Label("empty", modifier = pad) else Boxes(stack.map { "$it" }, { if (it == stack.lastIndex) c.frontier else c.raised }, { " " })
    Gap(8.dp); Label("Came out", modifier = pad); Gap(4.dp); if (out.isEmpty()) Label("nothing yet", modifier = pad) else Boxes(out.map { "$it" }, { if (out[it] == goals[goal][it]) c.settled else c.wrong }, { " " })
    val wrong = out.indices.any { out[it] != goals[goal][it] }
    Say(when { wrong -> "That order is lost: ${out.last()} came out too early. Was it the only thing you could pop? Then ask why."; out.size == 4 -> "Done. Every number waited exactly as long as the ones pushed after it."; else -> "Next out should be ${goals[goal][out.size]}." })
    Row(pad, Arrangement.spacedBy(6.dp)) { Press(if (next <= 4) "Push $next" else "Push", small = true, enabled = next <= 4 && !wrong) { stack += next++ }; Press("Pop", fill = c.raised, ink = c.ink, small = true, enabled = stack.isNotEmpty() && !wrong) { out += stack.removeAt(stack.lastIndex) }; Press("Start again", fill = null, small = true) { stack.clear(); out.clear(); next = 1 } }
}

@Composable
private fun NextLarger() {
    val c = Ui.c; var typed by remember { mutableStateOf("") }
    var a by remember { mutableStateOf(listOf(4, 2, 1, 5, 3, 6, 2)) }
    val shots = remember(a) { stackRun(a) }
    Prose("For each value, find the next larger value to its right. A value waits on the stack until its answer walks in.", pad); Gap(14.dp)
    Player(shots, 900) { s ->
        Row(pad.fillMaxWidth().height(120.dp), Arrangement.spacedBy(2.dp), Alignment.Bottom) { a.forEachIndexed { i, v -> Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Txt("$v", Type.code); Box(Modifier.fillMaxWidth().height((v * 12).dp).background(if (i == s.i) c.frontier else if (i in s.answer) c.settled else if (i in s.stack) c.fading else c.line)); Txt(s.answer[i]?.let { "→$it" } ?: " ", Type.code.copy(fontSize = 12.sp), c.settledInk) } } }
        Say(s.say); Label("Stack, top on the right", modifier = pad); Gap(4.dp); if (s.stack.isEmpty()) Label("empty", modifier = pad) else Boxes(s.stack.map { "${a[it]}" }, { if (it == s.stack.lastIndex) c.frontier else c.raised }, { "i=${s.stack[it]}" })
    }
    Field(typed, { typed = it.filter { ch -> ch in '1'..'9' }.take(9) }, "Your own digits, such as 54321", pad, single = true); Gap(6.dp)
    Press(if (typed.length > 1) "Use these" else "New values", pad, c.raised, c.ink, small = true) { a = if (typed.length > 1) typed.map { it - '0' } else List(8) { Random.nextInt(1, 9) }; typed = "" }; Gap(12.dp)
    Prose("Each value is pushed once and popped at most once, so the whole scan is O(n), even though one arrival may pop many.", pad)
}

@Composable
private fun TreeLab() {
    var kind by remember { mutableStateOf("Heap") }
    Choose(listOf("Heap", "Search tree", "Union find", "Fenwick", "Segment tree"), kind, { it }, pad) { kind = it }; Gap(16.dp)
    key(kind) { when (kind) { "Heap" -> HeapView(); "Search tree" -> BstView(); "Union find" -> UnionView(); "Fenwick" -> FenwickView(); else -> SegmentView() } }
}

@Composable
private fun HeapView() {
    val c = Ui.c; val h = remember { HeapLab().apply { listOf(5, 9, 6, 12, 14, 7).forEach { push(it) }; log.clear() } }
    var shots by remember { mutableStateOf(listOf(h.a.toList() to emptySet<Int>())) }; var say by remember { mutableStateOf("Each parent is no larger than its children. Nothing else is promised.") }
    Player(shots, 700) { (a, hot) ->
        NodeCanvas(a.indices.map { i -> val d = 31 - Integer.numberOfLeadingZeros(i + 1); val w = 1 shl d; val span = 8f / w; DrawNode((i + 1 - w + .5f) * span - .5f, d, "${a[i]}", if (i in hot) c.frontier else c.settled, c.on) }, a.indices.drop(1).map { it to (it - 1) / 2 }); Gap(10.dp)
        if (a.isNotEmpty()) Boxes(a.map { "$it" }, { if (it in hot) c.frontier else c.raised }); Say(say)
    }
    var typed by remember { mutableStateOf("") }
    Field(typed, { typed = it.filter(Char::isDigit).take(2) }, "Value, or leave empty for a random one", pad, single = true); Gap(6.dp)
    Row(pad, Arrangement.spacedBy(6.dp)) { Press("Empty it", fill = null, small = true) { h.a.clear(); shots = listOf(emptyList<Int>() to emptySet()); say = "An empty heap." }; Press("Push", small = true, enabled = h.a.size < 15) { val x = typed.toIntOrNull() ?: Random.nextInt(1, 20); typed = ""; h.push(x); shots = h.log.toList(); say = "Pushed $x at the end. It climbs while smaller than its parent: ${shots.size - 1} ${if (shots.size == 2) "swap" else "swaps"}." }; Press("Pop smallest", fill = c.raised, ink = c.ink, small = true, enabled = h.a.isNotEmpty()) { val x = h.pop(); shots = h.log.toList(); say = "Removed $x. The last item moved to the root and sank below smaller children." } }
    Gap(10.dp); Prose("Children of position i are at 2i + 1 and 2i + 2, so a plain list holds the tree. `heapq` does exactly this.", pad)
}

@Composable
private fun BstView() {
    val c = Ui.c; val t = remember { BstLab().apply { listOf(8, 3, 11, 1, 6, 14).forEach { insert(it) }; path = emptyList() } }; var v by remember { mutableIntStateOf(0) }; var say by remember { mutableStateOf("Smaller goes left, larger goes right.") }
    key(v) { val nodes = ArrayList<DrawNode>(); val edges = ArrayList<Pair<Int, Int>>(); var x = 0f
        fun walk(n: BstNode?, d: Int): Int { if (n == null) return -1; val l = walk(n.l, d + 1); val me = nodes.size; val hot = n.v in t.path; nodes += DrawNode(x++, d, "${n.v}", if (n.v == t.path.lastOrNull()) c.frontier else if (hot) c.settled else c.raised, if (hot) c.on else c.ink); val r = walk(n.r, d + 1); if (l >= 0) edges += l to me; if (r >= 0) edges += r to me; return me }
        walk(t.root, 0); NodeCanvas(nodes, edges) }
    Say(say)
    var typed by remember { mutableStateOf("") }
    Field(typed, { typed = it.filter(Char::isDigit).take(2) }, "Value, or leave empty for a random one", pad, single = true); Gap(6.dp)
    Row(pad, Arrangement.spacedBy(6.dp)) { Press("Insert", small = true, enabled = t.size < 16) { val x = typed.toIntOrNull() ?: generateSequence { Random.nextInt(1, 31) }.first { !t.find(it) }; typed = ""; say = if (t.insert(x)) "Inserted $x after ${t.path.size - 1} comparisons. Height is ${t.height()}." else "$x is already here."; v++ }
        Press("Find", fill = c.raised, ink = c.ink, small = true) { val x = typed.toIntOrNull() ?: Random.nextInt(1, 31); typed = ""; say = if (t.find(x)) "Found $x in ${t.path.size} steps." else "$x is absent. ${t.path.size} steps proved it."; v++ }; Press("Empty it", fill = null, small = true) { t.root = null; t.size = 0; t.path = emptyList(); say = "An empty tree."; v++ } }; Gap(6.dp)
    Press("Insert 1, 2, 3, 4, 5, 6, 7 in order", pad, c.raised, c.ink, small = true) { t.root = null; t.size = 0; (1..7).forEach { t.insert(it) }; t.path = emptyList(); say = "Sorted input makes a chain. Height ${t.height()}, and search is O(n) again. Balanced trees exist to prevent this."; v++ }
}

@Composable
private fun UnionView() {
    val c = Ui.c; var compress by remember { mutableStateOf(true) }; var bySize by remember { mutableStateOf(true) }; val u = remember { UnionLab(8) }; var v by remember { mutableIntStateOf(0) }; var first by remember { mutableStateOf<Int?>(null) }; var say by remember { mutableStateOf("Tap two items to join their groups.") }
    key(v, first) { val kids = (0 until u.n).groupBy { u.parent[it] }; val pos = HashMap<Int, Pair<Float, Int>>(); var x = 0f
        fun place(r: Int, d: Int) { val k = kids[r].orEmpty().filter { it != r }; if (k.isEmpty()) pos[r] = x++ to d else { k.forEach { place(it, d + 1) }; pos[r] = (pos.getValue(k.first()).first + pos.getValue(k.last()).first) / 2 to d } }
        (0 until u.n).filter { u.parent[it] == it }.forEach { place(it, 0) }
        NodeCanvas((0 until u.n).map { i -> val f = if (i == first) c.frontier else if (i in u.path) c.settled else c.raised; DrawNode(pos.getValue(i).first, pos.getValue(i).second, "$i", f, if (f == c.raised) c.ink else c.on) }, (0 until u.n).filter { u.parent[it] != it }.map { it to u.parent[it] }, { i -> val f = first; if (f == null) { first = i; say = "$i, and?" } else { u.compress = compress; u.bySize = bySize; say = if (u.union(f, i)) "Two roots became one. Only one pointer changed for the union." else "$f and $i already share a root. In a graph this edge would close a cycle."; first = null; v++ } }) }
    Say(say); Boxes(u.parent.map { "$it" }, { if (u.parent[it] == it) c.settled else c.raised }); Label("parent[i]. Blue items are their own parent: the roots.", modifier = pad); Gap(10.dp)
    Choose(listOf(true, false), bySize, { if (it) "Small joins large" else "Any order" }, pad) { bySize = it }; Gap(6.dp); Choose(listOf(true, false), compress, { if (it) "Flatten on find" else "Leave paths" }, pad) { compress = it }; Gap(6.dp); Press("Start again", pad, null, small = true) { for (i in 0 until u.n) { u.parent[i] = i; u.size[i] = 1 }; u.path = emptyList(); v++ }
}

@Composable
private fun FenwickView() {
    val c = Ui.c; val n = 8; var i by remember { mutableIntStateOf(7) }; var query by remember { mutableStateOf(true) }
    val hit = if (query) fenwickQuery(i) else fenwickUpdate(i, n)
    Prose("Block i covers the last `i & -i` items up to i. Any prefix is a few whole blocks.", pad); Gap(12.dp); Choose(listOf(true, false), query, { if (it) "Sum of the first i" else "Change item i" }, pad) { query = it }; Gap(12.dp)
    Column(pad) { (1..n).forEach { b -> val low = b and -b; Row(Modifier.fillMaxWidth().padding(bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) { Txt("$b", Type.code, modifier = Modifier.width(26.dp)); Row(Modifier.weight(1f)) { (1..n).forEach { k -> Box(Modifier.weight(1f).height(26.dp).padding(end = 1.dp).background(if (k in b - low + 1..b) (if (b in hit) c.frontier else c.line) else c.ground)) } }; Txt("  " + b.toString(2).padStart(4, '0'), Type.code, c.soft) } } }; Gap(8.dp)
    Boxes((1..n).map { "$it" }, { if (it + 1 == i) c.frontier else c.raised }, { " " }) { i = it + 1 }
    Say(if (query) "Prefix $i = blocks ${hit.joinToString(" + ")}. Each step removes the lowest set bit." else "Item $i lives in blocks ${hit.joinToString(", ")}. Each step adds the lowest set bit.")
}

@Composable
private fun SegmentView() {
    val c = Ui.c; val v = remember { mutableStateListOf(5, 2, 7, 1, 8, 3, 6, 4) }; var change by remember { mutableStateOf(false) }; var touched by remember { mutableIntStateOf(-1) }; var lo by remember { mutableIntStateOf(1) }; var hi by remember { mutableIntStateOf(6) }; var next by remember { mutableStateOf(true) }
    val cover = segmentCover(lo, hi, 8); val nodes = ArrayList<DrawNode>(); val ids = HashMap<Int, Int>()
    fun build(k: Int, a: Int, b: Int, d: Int) { ids[k] = nodes.size; val on = if (change) touched in a..b else cover.any { it.first == k }; nodes += DrawNode((a + b) / 2f, d, "${v.subList(a, b + 1).min()}", if (on) c.frontier else c.raised, if (on) c.on else c.ink); if (a < b) { val m = (a + b) / 2; build(2 * k, a, m, d + 1); build(2 * k + 1, m + 1, b, d + 1) } }; build(1, 0, 7, 0)
    Prose("Each node holds the minimum of its block.", pad); Gap(10.dp); Choose(listOf(false, true), change, { if (it) "Change a value" else "Ask for a range" }, pad) { change = it; touched = -1 }; Gap(12.dp); NodeCanvas(nodes, ids.keys.filter { it > 1 }.map { ids.getValue(it) to ids.getValue(it / 2) }); Gap(8.dp)
    Boxes(v.map { "$it" }, { if (change) (if (it == touched) c.frontier else c.raised) else if (it in lo..hi) c.settled else c.raised }) { if (change) { touched = it; v[it] = if (v[it] >= 9) 0 else v[it] + 1 } else if (next) { lo = it; hi = it } else { hi = max(lo, it); lo = min(lo, it) }; next = !next }
    if (change) Say(if (touched < 0) "Tap a value to raise it by one." else "Position $touched is now ${v[touched]}. Only the 4 nodes on its path to the root were recomputed, one per level.") else Say("Tap two positions. Minimum of positions $lo to $hi is ${v.subList(lo, hi + 1).min()}, read from ${cover.size} ${if (cover.size == 1) "node" else "nodes"}: ${cover.joinToString { "${it.second}–${it.third}" }}. Never more than about 2 log n.")
}

@Composable
private fun HashLabView() {
    val c = Ui.c; val t = remember { HashLab() }; var v by remember { mutableIntStateOf(0) }; var text by remember { mutableStateOf("") }
    Prose("The slot is `key % size`. If it is taken, look at the next one. Python resizes when a table is about two thirds full.", pad); Gap(12.dp)
    key(v) { Column(pad) { t.slots.toList().chunked(8).forEachIndexed { r, row -> Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) { row.forEachIndexed { k, x -> val i = r * 8 + k; val order = t.probes.indexOf(i); Column(Modifier.weight(1f).padding(end = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) { Box(Modifier.fillMaxWidth().height(40.dp).background(if (order == t.probes.lastIndex && order >= 0) c.frontier else if (order >= 0) c.wrong else if (x != null) c.settled else c.raised), Alignment.Center) { Txt(x?.toString() ?: "", Type.code, c.on) }; Txt("$i", Type.code.copy(fontSize = 11.sp), c.soft) } } } } }; Say(t.say); Label("${t.count} of ${t.size} slots used, ${t.count * 100 / t.size}% full", modifier = pad) }
    Gap(10.dp); Field(text, { text = it.filter(Char::isDigit).take(4) }, "A whole number", pad, single = true); Gap(6.dp)
    Row(pad, Arrangement.spacedBy(6.dp)) { Press("Insert", small = true, enabled = text.isNotEmpty() && t.size <= 32) { t.insert(text.toInt()); v++ }; Press("Find", fill = c.raised, ink = c.ink, small = true, enabled = text.isNotEmpty()) { t.find(text.toInt()); v++ }; Press("Reset", fill = null, small = true) { t.size = 8; t.slots = arrayOfNulls(8); t.count = 0; t.probes = emptyList(); t.say = "Empty again."; v++ } }
    Gap(6.dp); Press("Insert 8, 16, 24, 32: all want slot 0", pad, c.raised, c.ink, small = true) { listOf(8, 16, 24, 32).forEach { t.insert(it) }; v++ }
}

private val MemoryScripts = listOf(
    "Two names" to "a = [1, 2, 3]\nb = a\nb.append(4)\nc = a[:]\nc.append(5)\na = a + [6]",
    "Grid trap" to "bad = [[0] * 3] * 2\nbad[0][1] = 7\ngood = [[0] * 3 for _ in range(2)]\ngood[0][1] = 7",
    "Linked nodes" to "class Node:\n    def __init__(self, val, next=None):\n        self.val = val\n        self.next = next\n\nc = Node(3)\nb = Node(2, c)\na = Node(1, b)\nspare = a.next\na.next = c",
    "Arguments" to "def grow(items):\n    items.append(9)\n    items = [0]\n    return items\n\nmine = [1]\nother = grow(mine)")

/** Runs real Python and draws names pointing at objects, using the identities the interpreter reports. */
@Composable
private fun MemoryLab() {
    val c = Ui.c; val r = rememberRunner(); var which by remember { mutableIntStateOf(0) }
    val editor = remember(which) { EditorState(MemoryScripts[which].second) }; var ran by remember { mutableStateOf("") }
    Prose("A name is a label tied to an object, never a box holding it. Predict which lists change, then run it. You can edit the code.", pad); Gap(10.dp)
    Choose(MemoryScripts.indices.toList(), which, { MemoryScripts[it].first }, pad) { which = it; r.clear() }; Gap(12.dp)
    CodeEditor(editor, errorLine = r.failure?.line, minLines = 3, scroll = false); Gap(8.dp); Press("Run and draw", pad, small = true) { ran = editor.text; r.trace(mapOf("main.py" to editor.text)) }; Gap(10.dp)
    val t = r.trace; r.failure?.let { FailureView(it) }
    if (t != null && t.steps.isNotEmpty()) Player(t.steps, 1100) { s ->
        val line = ran.lines().getOrElse(s.line - 1) { "" }.trim(); Say(if (s.event == "line") "Next: $line" else if (s.event == "return") "Finished ${s.frames.last().name.trim('<', '>')}." else line)
        val groups = LinkedHashMap<Int, Pair<JSONObject, MutableList<String>>>(); val plain = ArrayList<String>()
        s.frames.forEach { f -> val tag = if (s.frames.size > 1 && f.name != "<module>") "${f.name}." else ""; f.vars.forEach { (n, i) -> val v = t.values[i]; val id = v.optInt("id"); if (id == 0) plain += "$tag$n = ${brief(v)}" else groups.getOrPut(id) { v to ArrayList() }.second += "$tag$n" } }
        Column(pad) { groups.values.forEach { (v, names) -> Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(96.dp)) { names.forEach { Txt("$it →", Type.code.copy(fontWeight = FontWeight(700)), if (names.size > 1) c.frontierInk else c.ink, max = 1) } }
            Column(Modifier.weight(1f).border(if (names.size > 1) 2.dp else 1.dp, if (names.size > 1) c.frontier else c.line).padding(8.dp)) { ValueView(v); val inner = v.optJSONArray("v"); if (inner != null && inner.length() > 1) { val ids = (0 until inner.length()).mapNotNull { inner.getJSONObject(it).optInt("id").takeIf { x -> x > 0 } }; if (ids.size > 1) Label(if (ids.distinct().size == 1) "Every row is the same object." else "The rows are separate objects.", if (ids.distinct().size == 1) c.wrongInk else c.settledInk) } } } }
            plain.forEach { Txt(it, Type.code) } }
    }
}

@Composable
private fun GrowthLab() {
    val c = Ui.c; val app = LocalApp.current
    var power by remember { mutableIntStateOf(3) }; val n = 10.0.pow(power); val lg = ln(n) / ln(2.0)
    Prose("Pick an input size. The bars show the number of steps on a scale where each tenth of the width is **ten times** more work.", pad); Gap(12.dp)
    Choose((1..7).toList(), power, { "%,d".format(10.0.pow(it).toLong()) }, pad) { power = it }; Gap(14.dp)
    listOf("O(1)" to 1.0, "O(log n)" to lg, "O(√n)" to kotlin.math.sqrt(n), "O(n)" to n, "O(n log n)" to n * lg, "O(n²)" to n * n, "O(n³)" to n * n * n, "O(2ⁿ)" to 2.0.pow(min(n, 1000.0))).forEach { (name, ops) ->
        val sec = ops / 1e7; val f = (kotlin.math.log10(max(ops, 1.0)) / 14).coerceIn(0.02, 1.0).toFloat()
        Column(pad.padding(bottom = 6.dp)) { Row(Modifier.fillMaxWidth()) { Txt(name, Type.code, modifier = Modifier.weight(1f)); Label(if (sec < 1e-3) "under a millisecond" else if (sec < 1) "%.0f ms".format(sec * 1000) else if (sec < 120) "%.0f seconds".format(sec) else if (sec < 7200) "%.0f minutes".format(sec / 60) else if (sec < 172_800) "%.0f hours".format(sec / 3600) else if (sec < 3e9) "%,.0f days".format(sec / 86400) else "longer than a lifetime") }
            Box(Modifier.fillMaxWidth().height(12.dp).background(c.raised)) { Box(Modifier.fillMaxWidth(f).height(12.dp).background(if (sec <= 1) c.settled else if (sec <= 10) c.frontier else c.wrong)) } } }
    Label("Assumes ten million simple Python steps a second.", modifier = pad)
    Section("Check it on this device"); Prose("These are real loops, timed now by the bundled Python. When n doubles, what should happen to each line?", pad); Gap(10.dp)
    var data by remember { mutableStateOf<List<Pair<String, List<Pair<Int, Double>>>>>(emptyList()) }; var busy by remember { mutableStateOf(false) }
    Press(if (busy) "Measuring" else "Measure", pad, enabled = !busy, small = true) { busy = true }
    if (busy) LaunchedEffect(Unit) {
        val src = "import time\ndef lin(n):\n    s=0\n    for i in range(n): s+=i\ndef lgn(n):\n    a=list(range(n,0,-1))\n    a=[(x*7919)%n for x in a]\n    t=time.perf_counter()\n    a.sort()\n    return time.perf_counter()-t\ndef quad(n):\n    s=0\n    for i in range(n):\n        for j in range(n): s+=j\nfor n in (200,400,800,1600):\n    for name,f in (('O(n)',lin),('O(n log n) sort',lgn),('O(n²)',quad)):\n        t=time.perf_counter(); r=f(n); print(name,n,(r or time.perf_counter()-t)*1000,sep='|')"
        val out = runCatching { app.python.collect(JSONObject().put("op", "run").put("files", JSONObject().put("main.py", src)).put("timeout_ms", 9000)) }.getOrDefault(emptyList())
        data = out.filter { it.optString("t") == "out" }.joinToString("") { it.getString("s") }.lines().mapNotNull { l -> l.split("|").takeIf { it.size == 3 }?.let { Triple(it[0], it[1].toInt(), it[2].toDouble()) } }.groupBy({ it.first }, { it.second to it.third }).toList(); busy = false
    }
    if (data.isNotEmpty()) { Gap(14.dp); Column(pad) { Growth(data) } }
}
