package app.unseen.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.unseen.data.Approach
import app.unseen.data.Problem
import app.unseen.data.objects
import app.unseen.learn.Learner
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.math.ln
import kotlin.math.max

/** What the learner has done on one problem. Saved continuously. */
class Work(private val app: app.unseen.AppState, private val id: String, starter: String) {
    private val data: JSONObject = app.work(id)
    val editor = EditorState(data.optString("code").ifEmpty { starter })
    var hints by mutableIntStateOf(data.optInt("hints")); private set
    var saw by mutableStateOf(data.optBoolean("saw")); private set
    var seconds by mutableIntStateOf(data.optInt("seconds"))
    var plan by mutableStateOf(data.optString("plan"))
    var affordable by mutableStateOf(data.optString("examples"))
    var coach by mutableStateOf((0 until (data.optJSONArray("coach")?.length() ?: 0)).map { data.getJSONArray("coach").getInt(it) }.toSet())
    fun hint() { hints++; save() }
    fun reveal() { saw = true; save() }
    fun save() { app.store.work(id, data.put("code", editor.text).put("hints", hints).put("saw", saw).put("seconds", seconds).put("plan", plan).put("examples", affordable).put("coach", org.json.JSONArray(coach.toList()))) }
}

private val Tabs = listOf("Read", "Think", "Code", "Learn")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProblemScreen(id: String, blind: Boolean) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val info = app.content.problem[id]
    if (info == null) { Page("Problem", nav::back) { Empty("Not in this version", "This problem does not exist.", "Go back", nav::back) }; return }
    val p = remember(id) { app.content.problem(id) }
    val work = remember(id) { Work(app, id, p.starter) }
    var tab by rememberSaveable(id) { mutableIntStateOf(0) }
    val runner = rememberRunner()
    // Counts only the time the problem is on screen.
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(id) { app.warmPython(); while (true) { delay(1000); if (owner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) work.seconds++ } }
    LaunchedEffect(work.editor.text, work.plan, work.affordable) { delay(600); work.save() }
    DisposableEffect(id) { onDispose { work.save() } }
    val c = Ui.c
    val typing = WindowInsets.isImeVisible
    Column(Modifier.fillMaxSize().background(c.ground).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
        if (!typing) TopLine(p.info.title, nav::back) {
            val mark = "problem:$id"
            Quiet(if (mark in app.bookmarks) "Saved" else "Save", if (mark in app.bookmarks) "Remove bookmark" else "Bookmark") { app.bookmark(mark) }
        }
        Row(Modifier.fillMaxWidth()) {
            Tabs.forEachIndexed { i, t ->
                Box(Modifier.weight(1f).heightIn(min = 48.dp).background(if (tab == i) c.ink else c.raised).clickable(role = Role.Tab) { tab = i }.semantics { selected = tab == i }, Alignment.Center) {
                    Txt(t, Type.small.copy(fontWeight = FontWeight(if (tab == i) 800 else 500)), if (tab == i) c.ground else c.ink)
                }
            }
        }
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> ReadTab(p, blind, work) { tab = it }
                1 -> ThinkTab(p, work) { tab = 2 }
                2 -> CodeTab(p, work, runner) { tab = 3 }
                else -> LearnTab(p, work)
            }
        }
    }
}

@Composable
fun StatementView(p: Problem, pad: Modifier = Modifier.padding(horizontal = Gutter)) {
    val c = Ui.c
    Column {
        Prose(p.statement, pad)
        p.examples.forEachIndexed { i, e ->
            Gap(18.dp); Label("Example ${i + 1}", modifier = pad); Gap(4.dp)
            Column(Modifier.fillMaxWidth().background(c.code).padding(Gutter, 12.dp)) {
                Txt(e.input, Type.code); Gap(6.dp)
                Row { Txt("→ ", Type.code, c.settledInk); Txt(e.output, Type.code.copy(fontWeight = FontWeight(700)), c.settledInk) }
            }
            if (e.why.isNotEmpty()) Prose(e.why, pad.padding(top = 6.dp), Type.small, c.soft)
        }
        Section("Constraints"); p.constraints.forEach { Prose("- $it", pad.padding(bottom = 4.dp)) }
    }
}

@Composable
private fun ReadTab(p: Problem, blind: Boolean, work: Work, go: (Int) -> Unit) {
    val app = LocalApp.current
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    val solved = app.snapshot.solved[p.info.id]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Gap(20.dp)
        Txt(p.info.title, Type.title, modifier = pad); Gap(6.dp)
        Label("${levelName(p.info.level)}, about ${p.info.minutes} minutes" + when { solved == null -> ""; solved.unseen -> ". Solved unseen."; else -> ". Solved with help." }, modifier = pad)
        if (Ui.prefs.showPatterns && !blind) Label(p.info.concepts.mapNotNull { app.content.concept[it]?.title }.joinToString(", "), c.settledInk, pad)
        Gap(18.dp)
        StatementView(p)
        val gaps = remember { app.learner().let { l -> p.info.concepts.mapNotNull { app.content.concept[it] }.filter { l.knowledge(it.id).let { k -> !k.done && !k.placed } } } }
        if (gaps.isNotEmpty() && solved == null) { Gap(24.dp); Label("This uses ${if (gaps.size == 1) "an idea" else "${gaps.size} ideas"} you have not studied here yet. Trying first is still worth it.", modifier = pad) }
        Gap(28.dp)
        Press("Think it through", pad.fillMaxWidth()) { go(1) }; Gap(8.dp)
        Press("I have a plan, go to code", pad.fillMaxWidth(), null) { go(2) }
        NoteBox("problem:${p.info.id}")
        Gap(40.dp)
    }
}

/** The method, one decision at a time. Nothing here shows the solution. */
@Composable
private fun ThinkTab(p: Problem, w: Work, toCode: () -> Unit) {
    val app = LocalApp.current
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Section("1. Say it back"); Prose("In one sentence: what goes in, what comes out, and what counts as best? Then make your own small example, one that is not in the statement, and solve it by hand.", pad); Gap(10.dp)
        Field(w.affordable, { w.affordable = it }, "In my own words, and my example", pad, minHeight = 90.dp)
        Section("2. Read the constraints"); Budget(pad)
        Section("3. Find the lever"); Prose("Start from the slow, certain solution. Where does it repeat itself, or check things that cannot win?", pad); Gap(14.dp)
        p.coach.forEachIndexed { i, s ->
            if (i == 0 || i - 1 in w.coach || i in w.coach) {
                Heading(s.q, pad, Type.strong); if (s.text.isNotEmpty()) Prose(s.text, pad); Gap(8.dp)
                Quiz(s.options, pad) { ok, sure -> if (i !in w.coach) { app.answered(p.info.concepts.first(), ok, sure, 0.3); w.coach = w.coach + i; w.save() } }
                Gap(24.dp)
            }
        }
        if (w.coach.size < p.coach.size) Label("${p.coach.size - w.coach.size} more after this one.", modifier = pad)
        Section("4. Commit to a plan"); Prose("Write the approach, the thing that stays true at every step, and the cost. If you cannot name what stays true, the plan is not finished.", pad); Gap(10.dp)
        Field(w.plan, { w.plan = it }, "Approach. What stays true. Time and space.", pad, minHeight = 110.dp)
        Section("Questions worth asking")
        listOf("Is the input sorted, or could I sort it without losing anything?", "Is the answer a contiguous piece?", "Am I asked about many ranges of the same data?", "Does a yes at one value force a yes at every larger value?", "Do I meet the same situation twice?",
            "Are there things and connections between them, even if nobody says graph?", "Is there a choice I can prove is never worse?", "What is the least I must remember to decide the next step?").forEach { Prose("- $it", pad.padding(bottom = 6.dp), color = c.soft) }
        Section("Stuck?")
        p.hints.take(w.hints).forEachIndexed { i, h -> Column(pad.padding(bottom = 6.dp).fillMaxWidth().background(c.raised).padding(16.dp)) { Label("Hint ${i + 1} of ${p.hints.size}"); Prose(h) } }
        if (w.hints < p.hints.size) {
            Prose(if (w.hints == 0) "Give it ten honest minutes first. A hint makes this an assisted solve, which is fine, and the app will bring you a fresh problem on the same idea." else "Try to use this one before taking the next.", pad, color = c.soft); Gap(10.dp)
            Press(if (w.hints == 0) "Take a hint" else "Take another hint", pad, null, small = true) { w.hint() }
        }
        Gap(28.dp); Press("Write the code", pad.fillMaxWidth(), onClick = toCode); Gap(40.dp)
    }
}

/** Turns n into the running times that fit in about a second of Python. */
@Composable
private fun Budget(pad: Modifier) {
    val c = Ui.c
    var power by rememberSaveable { mutableIntStateOf(4) }
    val sizes = listOf(20, 300, 2_000, 10_000, 100_000, 1_000_000)
    Column(pad) {
        Label("Largest n in this problem"); Gap(6.dp)
        Choose(sizes, sizes[power.coerceIn(sizes.indices)], { "%,d".format(it) }) { power = sizes.indexOf(it) }; Gap(12.dp)
        val n = sizes[power.coerceIn(sizes.indices)].toDouble(); val lg = ln(n) / ln(2.0)
        listOf("O(log n)" to lg, "O(n)" to n, "O(n log n)" to n * lg, "O(n²)" to n * n, "O(n³)" to n * n * n, "O(2ⁿ)" to if (n > 60) Double.MAX_VALUE else Math.pow(2.0, n)).forEach { (name, ops) ->
            val seconds = ops / 1e7
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Txt(name, Type.code, modifier = Modifier.weight(0.34f))
                Box(Modifier.weight(0.66f).background(if (seconds <= 1) c.settled else if (seconds <= 5) c.frontier else c.wrong).padding(10.dp, 5.dp)) {
                    Txt(when { seconds < 0.001 -> "instant"; seconds < 1 -> "%.0f ms".format(seconds * 1000); seconds < 100 -> "%.0f s".format(seconds); seconds < 7200 -> "%.0f minutes".format(seconds / 60); seconds < 172_800 -> "%.0f hours".format(seconds / 3600); seconds < 1e9 -> "%,.0f days".format(seconds / 86400); else -> "longer than you have" }, Type.small, c.on)
                }
            }
        }
        Label("Assumes ten million simple Python steps a second.")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodeTab(p: Problem, w: Work, r: Runner, toLearn: () -> Unit) {
    val app = LocalApp.current
    val c = Ui.c
    var panel by rememberSaveable { mutableStateOf("tests") }
    var custom by rememberSaveable { mutableStateOf("") }
    var traced by remember { mutableStateOf("") }
    var firstSolve by remember { mutableStateOf(false) }
    val typing = WindowInsets.isImeVisible
    fun submit() = r.judge(w.editor.text, p.tests, p.optimal.code, "submit", p.args) { v ->
        val f = v.error
        firstSolve = app.submitted(p.info, v.v, w.seconds, w.hints, w.saw, f?.habit.orEmpty(), v.tag, w.editor.text, r.cases.maxOfOrNull { it.ms } ?: 0.0)
        w.save()
    }
    fun trace(call: String) { traced = w.editor.text; panel = "trace"; r.trace(mapOf("main.py" to w.editor.text), tests = p.tests, call = call) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            CodeEditor(w.editor, errorLine = if (panel != "trace") r.failure?.line else null, minLines = 12, scroll = false) { r.judge(w.editor.text, p.tests, p.optimal.code, "samples", p.args) }
            if (!typing) {
                if (r.running == "trace" ) Label("Recording every step", modifier = Modifier.padding(Gutter))
                val t = r.trace
                if (panel == "trace" && t != null) { Gap(8.dp); Arrive(t) { TraceView(t, traced, failure = r.failure) }; return@Column }
                Column(Modifier.padding(Gutter, 14.dp)) {
                    if (r.running in setOf("samples", "submit", "custom")) Label(if (r.scale.isNotEmpty()) "Correct so far. Now measuring with ${"%,d".format(r.scale.last().n)} items" else "Testing")
                    r.verdict?.let { v ->
                        Arrive(v) { VerdictView(v, r, r.cases.lastOrNull { !it.ok }?.call.orEmpty()) { trace(it) } }
                        if (v.v == "accepted" && r.status == "accepted" && r.cases.isNotEmpty() && v.total > p.examples.size) { Gap(12.dp); Solved(firstSolve, w, toLearn) }
                    } ?: if (r.running.isEmpty()) Column {
                        Label("Run checks the examples. Submit adds hidden cases and measures speed against a reference on this device.")
                        if (p.kind != "program") { Gap(16.dp); Label("Your own input, as Python values separated by commas" + if (p.args.isNotEmpty()) " (${p.args.joinToString(", ")})" else ""); Gap(6.dp)
                            Field(custom, { custom = it }, p.args.joinToString(", ").ifEmpty { "arguments" }, mono = true); Gap(8.dp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Press("Try it", small = true, fill = c.raised, ink = c.ink, enabled = custom.isNotBlank()) { r.judge(w.editor.text, p.tests, p.optimal.code, "custom", p.args, "($custom,)") }
                                Press("Step through it", small = true, fill = c.raised, ink = c.ink, enabled = custom.isNotBlank()) { trace("($custom,)") }
                            }
                        }
                    } else Unit
                }
            }
        }
        if (typing) KeyStrip(w.editor)
        Row(Modifier.fillMaxWidth().padding(Gutter, 8.dp), Arrangement.spacedBy(8.dp)) {
            if (r.running.isNotEmpty()) Press("Stop", Modifier.weight(1f), c.wrong) { r.stop() } else {
                if (r.verdict != null || r.trace != null) Press("Clear", fill = null) { r.clear(); panel = "tests" }
                Press("Run", Modifier.weight(1f), c.raised, c.ink) { panel = "tests"; r.judge(w.editor.text, p.tests, p.optimal.code, "samples", p.args) }
                Press("Submit", Modifier.weight(1f)) { panel = "tests"; submit() }
            }
        }
    }
}

@Composable
private fun Solved(first: Boolean, w: Work, toLearn: () -> Unit) {
    val c = Ui.c
    val unseen = w.hints == 0 && !w.saw
    Column(Modifier.fillMaxWidth().background(c.settled).padding(18.dp)) {
        Txt(if (unseen) "Solved unseen." else "Solved.", Type.title, c.on); Gap(6.dp)
        Txt(when { !first -> "You have solved this before. Compare this version with your earlier one."; unseen -> "No hints, no solution, ${clock(w.seconds)} on the clock. This one was yours."
            w.saw -> "You had read the solution. A fresh problem on the same idea will come up later, to see if it stayed."; else -> "With ${w.hints} ${if (w.hints == 1) "hint" else "hints"}. The next problem on this idea is the real test." }, Type.body, c.on)
        Gap(12.dp); Press("Compare solutions", Modifier.fillMaxWidth(), c.on, c.settled, onClick = toLearn)
    }
}

/** The judge's answer: right, wrong with the smallest story of why, or right but too slow. */
@Composable
fun VerdictView(v: Verdict, r: Runner, call: String = "", onTrace: ((String) -> Unit)? = null) {
    val c = Ui.c
    val good = v.v == "accepted"
    val slow = v.v == "slow"
    Column(Modifier.fillMaxWidth()) {
        val title = when (v.v) { "accepted" -> if (v.total == 0) "Accepted" else "${v.passed} of ${v.total} passed"; "slow" -> if (v.error?.habit == "large") "Wrong at scale" else "Correct, but too slow"; "wrong" -> "Wrong answer"; "timeout" -> "Ran out of time"; "memory" -> "Ran out of memory"; "output" -> "Printed too much"; else -> "Stopped with an error" }
        Column(Modifier.fillMaxWidth().background(if (good) c.settled else if (slow) c.frontier else c.wrong).padding(16.dp)) {
            Txt(title, Type.head, c.on)
            if (!good && v.total > 0) Txt("${v.passed} of ${v.total} passed." + tagStory(v.tag), Type.small, c.on)
            if (slow && v.limitN != null && v.error == null) Txt("Every answer was right. At n = ${"%,d".format(v.limitN)} it needed far longer than the reference solution on this same device.", Type.body, c.on)
            val e = v.error
            if (e != null) { if (e.type != "WrongAnswer") Txt(e.type + (e.line?.let { " on line $it" } ?: "") + ": " + e.msg, Type.code, c.on); Gap(4.dp); Txt(e.why, Type.body, c.on) }
        }
        r.cases.lastOrNull { !it.ok }?.let { k ->
            Column(Modifier.fillMaxWidth().background(c.raised).padding(16.dp)) {
                Label("Input"); Txt(k.args, Type.code, max = 14); Gap(8.dp); Label("Expected"); Txt(k.want, Type.code, c.settledInk, max = 6)
                if (k.got != null) { Gap(8.dp); Label("Your result"); Txt(k.got.ifBlank { "nothing was printed" }, Type.code, c.wrongInk, max = 6) }
                if (k.printed.isNotBlank()) { Gap(8.dp); Label("You printed"); Txt(k.printed.trimEnd(), Type.code, max = 12) }
                if (call.isNotEmpty() && onTrace != null) { Gap(12.dp); Press("Step through this case", fill = c.frontier, small = true) { onTrace(call) } }
            }
        }
        if (r.scale.size > 1) { Gap(14.dp); Growth(listOf("Yours" to r.scale.map { it.n to it.mine }, "Reference" to r.scale.map { it.n to it.ref }), v.slope, v.refSlope) }
    }
}

private fun tagStory(tag: String) = when { tag in setOf("", "example", "random", "edge", "custom") || !tag.matches(Regex("[a-z0-9-]{2,24}")) -> ""; else -> " The failing case tests: ${tag.replace('-', ' ')}." }

/** Measured time against input size, on log axes, where a power law is a straight line and its slope is the exponent. */
@Composable
fun Growth(series: List<Pair<String, List<Pair<Int, Double>>>>, slope: Double? = null, refSlope: Double? = null) {
    val c = Ui.c
    val inks = listOf(c.frontierInk, c.settledInk, c.wrongInk, c.soft)
    val points = series.flatMap { it.second }.filter { it.second > 0 }
    if (points.size < 2) return
    val x0 = ln(points.minOf { it.first }.toDouble()); val x1 = ln(points.maxOf { it.first }.toDouble())
    val y0 = ln(max(0.01, points.minOf { it.second })); val y1 = ln(max(0.02, points.maxOf { it.second }))
    val story = series.joinToString(". ") { (n, p) -> "$n: " + p.joinToString(", ") { "${it.second} ms at ${it.first}" } }
    Column(Modifier.fillMaxWidth()) {
        Label("Measured on this device. Steeper means it grows faster.")
        Canvas(Modifier.fillMaxWidth().height(150.dp).padding(vertical = 10.dp).semantics { contentDescription = story }) {
            fun at(n: Int, ms: Double) = Offset(((ln(n.toDouble()) - x0) / (x1 - x0).coerceAtLeast(1e-9) * size.width).toFloat(), (size.height - (ln(max(0.01, ms)) - y0) / (y1 - y0).coerceAtLeast(1e-9) * size.height).toFloat())
            drawLine(c.line, Offset(0f, size.height), Offset(size.width, size.height), 2f)
            series.forEachIndexed { i, (_, pts) ->
                val path = Path(); pts.forEachIndexed { k, (n, ms) -> at(n, ms).let { if (k == 0) path.moveTo(it.x, it.y) else path.lineTo(it.x, it.y) } }
                drawPath(path, inks[i % 4], style = Stroke(3.dp.toPx())); pts.forEach { (n, ms) -> drawCircle(inks[i % 4], 4.dp.toPx(), at(n, ms)) }
            }
        }
        series.forEachIndexed { i, (name, pts) -> pts.lastOrNull()?.let { Txt("$name: ${"%.1f".format(it.second)} ms at n = ${"%,d".format(it.first)}" + (when (i) { 0 -> slope; 1 -> refSlope; else -> null }?.let { s -> ", about n^%.1f".format(s) } ?: ""), Type.small, inks[i % 4]) } }
    }
}

/** After solving: compare, understand why it is right, then rehearse the conversation about it. */
@Composable
private fun LearnTab(p: Problem, w: Work) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    val solved = app.snapshot.solved[p.info.id]
    if (solved == null && !w.saw) {
        Empty("Not yet", "Solutions open once you have solved this. If you are truly stuck, a hint usually helps more than an answer. Reading the solution marks this problem as assisted, and the app will test the idea again with a different one.", "Show me the solution") { w.reveal() }; return
    }
    val options = remember(p) { buildList { add("Yours"); add("Brute force"); add("Optimal"); if (p.idiomatic != null) add("Idiomatic") } }
    var view by rememberSaveable { mutableStateOf("Optimal") }
    val mine = remember { app.store.submissions(p.info.id).firstOrNull { it.verdict == "accepted" }?.code }
    val r = remember { mutableStateOf<Map<String, List<Pair<Int, Double>>>>(emptyMap()) }
    var measuring by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Gap(16.dp); Choose(options, view, { it }, pad) { view = it }; Gap(14.dp)
        val a: Approach? = when (view) { "Brute force" -> p.brute; "Optimal" -> p.optimal; "Idiomatic" -> p.idiomatic; else -> null }
        if (a != null) { Txt("Time ${a.time}. Space ${a.space}.", Type.strong, modifier = pad); Gap(8.dp); Prose(a.text, pad); Gap(12.dp); CodeView(a.code) }
        else if (mine != null) CodeView(mine) else Label("You have not solved this one yet. Read, close this, and write it from memory.", modifier = pad)
        if (p.tests.contains("def big")) {
            Gap(16.dp)
            if (r.value.isEmpty()) {
                Press(if (measuring) "Measuring" else "Race them on this device", pad, c.raised, c.ink, !measuring, true) { measuring = true }
                if (measuring) LaunchedEffect(Unit) {
                    val impl = JSONObject().put("Optimal", p.optimal.code).put("Brute force", p.brute.code); p.idiomatic?.let { impl.put("Idiomatic", it.code) }; mine?.let { impl.put("Yours", it) }
                    val points = LinkedHashMap<String, MutableList<Pair<Int, Double>>>()
                    runCatching { app.python.send(JSONObject().put("op", "measure").put("tests", p.tests).put("impls", impl), 20_000) { e -> if (e.optString("t") == "point") points.getOrPut(e.getString("name")) { ArrayList() } += e.getInt("n") to e.getDouble("ms") } }
                    r.value = points; measuring = false
                }
            } else Column(pad) { Growth(r.value.toList()); if (r.value["Brute force"].orEmpty().size < r.value["Optimal"].orEmpty().size) Label("Brute force was stopped once it passed 0.6 seconds.") }
        }
        Section("Why it is correct"); Prose(p.correctness, pad)
        Section("What gave it away"); Prose(p.info.tell, pad); Gap(8.dp)
        p.info.concepts.mapNotNull { app.content.concept[it] }.forEach { k -> Line(k.title, k.claim, vertexColor(app.learner().vertex(k))) { nav.go("concept/${k.id}") } }
        Section("Ways it goes wrong"); p.wrong.forEach { Prose("- $it", pad.padding(bottom = 8.dp)) }
        Section("Edge cases"); p.edges.forEach { Prose("- $it", pad.padding(bottom = 6.dp)) }
        p.bug?.let { b ->
            Section("A version with a bug in it"); var open by rememberSaveable { mutableStateOf(false) }
            Prose("This looks right and fails. Find the input that breaks it before you open the explanation.", pad); Gap(10.dp); CodeView(b.code, numbers = true); Gap(10.dp)
            if (open) { if (b.fails.isNotEmpty()) { Label("It fails on", modifier = pad); CodeView(b.fails, python = false) ; Gap(8.dp) }; Prose(b.text, pad) } else Press("I have found it", pad, null, small = true) { open = true }
        }
        Section("The interviewer continues"); p.followups.forEach { (q, ans) -> Reveal(q, ans) }
        if (p.related.isNotEmpty()) { Section("Related"); p.related.mapNotNull { app.content.problem[it] }.forEach { q -> Line(q.title, levelName(q.level)) { nav.go("problem/${q.id}") } } }
        Gap(40.dp)
    }
}

@Composable
fun Reveal(q: String, a: String) {
    var open by rememberSaveable(q) { mutableStateOf(false) }
    val c = Ui.c
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { open = !open }.padding(Gutter, 14.dp)) {
        Prose(q, style = Type.strong)
        if (open) { Gap(6.dp); Prose(a) } else Label("Answer it aloud, then tap to compare")
    }
    Rule(Modifier.padding(start = Gutter))
}

@Composable
fun NoteBox(target: String) {
    val app = LocalApp.current
    var text by remember(target) { mutableStateOf(app.store.note(target)) }
    LaunchedEffect(text) { delay(500); app.store.note(target, text) }
    DisposableEffect(target) { onDispose { app.store.note(target, text) } }
    Section("Your notes"); Field(text, { text = it }, "What do you want to remember about this?", Modifier.padding(horizontal = Gutter), minHeight = 80.dp)
}
