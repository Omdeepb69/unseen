package app.unseen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.unseen.AppState
import app.unseen.data.Option
import app.unseen.data.Problem
import app.unseen.data.ProblemInfo
import app.unseen.data.Round
import kotlinx.coroutines.delay
import kotlin.random.Random

private val pad = Modifier.padding(horizontal = 20.dp)

/** Interview shapes, described by what they ask. No company is imitated or named. */
class Style(val id: String, val title: String, val about: String, val minutes: Int, val levels: List<Int>, val stages: Set<Int>, val lean: Set<String> = emptySet())
val Styles = listOf(
    Style("general", "Large generalist company", "Two medium problems in 45 minutes. Broad patterns, steady talking, clean code.", 45, listOf(2, 3), setOf(2, 3, 4, 5)),
    Style("startup", "Product startup", "One practical problem in 40 minutes. Working code, sensible structure, then changes to the requirements.", 40, listOf(3), setOf(0, 2, 3), setOf("dicts-sets", "sort-keys", "queues", "hash-tables", "heap-patterns", "intervals", "linked-lists")),
    Style("systems", "Systems and infrastructure", "One harder problem in 45 minutes. Memory, data structures and exact costs.", 45, listOf(4), setOf(1, 2, 3, 5), setOf("heaps", "union-find", "bits", "topological", "linked-lists", "monotonic-queue")),
    Style("trading", "Trading and quantitative", "Two problems in 50 minutes. Mathematics, dynamic programming, and proof when asked.", 50, listOf(3, 4), setOf(1, 3, 4, 6), setOf("number-theory", "combinatorics", "bits", "modular", "game-theory")),
    Style("campus", "Campus online assessment", "Three problems in 75 minutes, no interviewer. Hidden tests and strict limits decide.", 75, listOf(2, 3, 3), setOf(0, 2, 3, 4, 5)),
)
private class Mode(val id: String, val title: String, val about: String)
private val Modes = listOf(
    Mode("recognise", "Name the idea", "Ten statements, no code. Which idea fits, and which only looks like it does?"),
    Mode("complexity", "Name the cost", "Eight pieces of real code. How does the time grow?"),
    Mode("debug", "Fix it", "A plausible solution that fails. Find the flaw and repair it."),
    Mode("break", "Break it", "The code is wrong. Find an input that proves it."),
    Mode("review", "Review it", "Someone sends you code. Approve it, or send it back?"),
    Mode("explain", "Explain it", "Three minutes to explain a solution aloud, then check yourself."),
)
fun roundName(id: String) = Modes.firstOrNull { it.id == id }?.title ?: Styles.firstOrNull { "mock-${it.id}" == id }?.let { "Mock: ${it.title}" } ?: id

@Composable
fun InterviewScreen() {
    val app = LocalApp.current
    val nav = LocalNav.current
    Page("Interview practice", nav::back) {
        Gap(8.dp); Txt("The same ideas, on a clock and out loud.", Type.title, modifier = pad)
        Section("One skill at a time"); Modes.forEach { m -> Line(m.title, m.about) { nav.go("round/${m.id}") } }
        Section("Full mock interviews"); Prose("Pick the shape of interview you expect. Problems are chosen from topics that shape tends to ask, at your reach. No hints.", pad, color = Ui.c.soft); Gap(6.dp)
        Styles.forEach { s -> Line(s.title, s.about, right = "${s.minutes} min") { nav.go("round/mock-${s.id}") } }
        Section("Read first"); app.content.concepts.filter { it.stage == 7 }.forEach { k -> Line(k.title, k.claim, if (app.learner().knowledge(k.id).done) Ui.c.settled else Ui.c.ground) { nav.go("lesson/${k.id}") } }; Gap(32.dp)
    }
}

@Composable
fun RoundScreen(id: String) {
    val nav = LocalNav.current
    when {
        id == "recognise" -> Recognise(); id == "complexity" -> Complexity(); id.startsWith("debug") -> Debug(id.substringAfter(':', "")); id == "break" -> Break(); id == "review" -> Review(); id == "explain" -> Explain()
        id.startsWith("mock-") && Styles.any { "mock-${it.id}" == id } -> Mock(Styles.first { "mock-${it.id}" == id })
        else -> Page("Round", nav::back) { Empty("No such round", "", "Go back", nav::back) }
    }
}

/** Problems the learner could plausibly meet: known ideas first, others only to fill up. */
private fun pool(app: AppState, want: Int, ok: (ProblemInfo) -> Boolean): List<ProblemInfo> { val l = app.learner(); val all = app.content.problems.filter(ok).shuffled(); return all.sortedBy { p -> p.concepts.count { c -> l.knowledge(c).let { !it.done && !it.placed } } }.take(want).shuffled() }

@Composable
private fun rememberClock(running: Boolean): Int { var t by rememberSaveable { mutableIntStateOf(0) }; LaunchedEffect(running) { while (running) { delay(1000); t++ } }; return t }

@Composable
private fun Finish(mode: String, right: Int, total: Int, seconds: Int, text: String, onAgain: () -> Unit) {
    val app = LocalApp.current
    val nav = LocalNav.current
    LaunchedEffect(Unit) { app.finishedRound(Round(0, System.currentTimeMillis(), mode, right, total, seconds, "")) }
    Column(pad.padding(top = 24.dp)) { Txt("$right of $total", Type.poster, Ui.c.settledInk); Gap(8.dp); Label(clock(seconds)); Gap(16.dp); Prose(text); Gap(28.dp); Press("Another round", Modifier.fillMaxWidth(), onClick = onAgain); Gap(8.dp); Press("Done", Modifier.fillMaxWidth(), null, onClick = nav::back) }
}

@Composable
private fun Recognise() {
    val app = LocalApp.current
    val nav = LocalNav.current
    var game by rememberSaveable { mutableIntStateOf(0) }
    key(game) {
        val qs = remember { pool(app, 10) { it.lookalikes.size >= 3 && it.level > 1 } }
        var at by rememberSaveable { mutableIntStateOf(0) }; var right by rememberSaveable { mutableIntStateOf(0) }; var answered by remember(at) { mutableStateOf(false) }
        val t = rememberClock(at < qs.size)
        Page("Name the idea", nav::back, { Label(clock(t)) }) {
            if (at >= qs.size) { Finish("recognise", right, qs.size, t, "Recognition is the step practice sheets skip, because their headings give it away. Look again at the ones you missed: what in the statement would have told you?") { game++ }; return@Page }
            val p = remember(at) { app.content.problem(qs[at].id) }
            Cells(qs.size, at, at, pad); Gap(18.dp); StatementView(p); Section("Which idea carries the solution?")
            val main = p.info.concepts.first()
            val opts = remember(at) { (listOf(main) + p.info.lookalikes.filter { it !in p.info.concepts }.take(3)).mapNotNull { app.content.concept[it] }.map { k -> Option(k.title, k.id == main, if (k.id == main) p.info.tell else k.claim) } }
            Quiz(opts, pad) { ok, sure -> answered = true; if (ok) right++; app.answered(main, ok, sure, 0.6) }
            if (answered) { Gap(16.dp); Press(if (at == qs.lastIndex) "See the result" else "Next", pad.fillMaxWidth()) { at++ } }; Gap(32.dp)
        }
    }
}

private val Costs = listOf("O(1)", "O(log n)", "O(n)", "O(n log n)", "O(n²)", "O(n³)", "O(2ⁿ)", "O(n!)")

@Composable
private fun Complexity() {
    val app = LocalApp.current
    val nav = LocalNav.current
    var game by rememberSaveable { mutableIntStateOf(0) }
    key(game) {
        val qs = remember { pool(app, 24) { it.level > 1 }.mapNotNull { i -> val p = app.content.problem(i.id); val a = if (Random.nextBoolean()) p.brute else p.optimal; val cost = Regex("""^O\([^)]*(\([^)]*\))?[^)]*\)""").find(a.time)?.value ?: a.time; if (cost in Costs) Triple(p, a, cost) else null }.take(8) }
        var at by rememberSaveable { mutableIntStateOf(0) }; var right by rememberSaveable { mutableIntStateOf(0) }; var answered by remember(at) { mutableStateOf(false) }
        val t = rememberClock(at < qs.size)
        Page("Name the cost", nav::back, { Label(clock(t)) }) {
            if (at >= qs.size) { Finish("complexity", right, qs.size, t, "In an interview, say the cost together with its reason: “each index enters and leaves the deque once, so O(n)”.") { game++ }; return@Page }
            val (p, a, cost) = qs[at]
            Cells(qs.size, at, at, pad); Gap(16.dp); Txt("How does the time grow with the input size n?", Type.head, modifier = pad); Gap(12.dp); CodeView(a.code, numbers = true); Gap(16.dp)
            val opts = remember(at) { val i = Costs.indexOf(cost); (listOf(cost) + Costs.filter { it != cost }.sortedBy { kotlin.math.abs(Costs.indexOf(it) - i) }.take(3)).map { Option(it, it == cost, if (it == cost) a.text else "Count how often the innermost line runs, over the whole call.") } }
            Quiz(opts, pad, mono = true) { ok, sure -> answered = true; if (ok) right++; app.answered(if (p.info.stage == 1) p.info.concepts.first() else "big-o", ok, sure, 0.4) }
            if (answered) { Gap(16.dp); Label("From “${p.info.title}”", modifier = pad); Press(if (at == qs.lastIndex) "See the result" else "Next", pad.fillMaxWidth()) { at++ } }; Gap(32.dp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Debug(fixed: String) {
    val app = LocalApp.current
    val nav = LocalNav.current
    var game by rememberSaveable { mutableIntStateOf(0) }
    key(game) {
        val id = rememberSaveable { if (game == 0 && fixed in app.content.problem) fixed else pool(app, 1) { it.hasBug && it.id !in app.snapshot.solved }.firstOrNull()?.id ?: pool(app, 1) { it.hasBug }.first().id }
        val p = remember { app.content.problem(id) }; val bug = p.bug!!; val editor = remember { EditorState(bug.code) }; val r = rememberRunner(); var done by rememberSaveable { mutableStateOf(false) }; var gaveUp by rememberSaveable { mutableStateOf(false) }; val t = rememberClock(!done && !gaveUp); var trace by remember { mutableStateOf("") }
        Column(Modifier.fillMaxSize().background(Ui.c.ground).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            TopLine("Fix it", nav::back) { Label(clock(t)) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Gap(8.dp); Txt(p.info.title, Type.title, modifier = pad); Gap(10.dp); StatementView(p); Section("This version fails. Change as little as you can.")
                CodeEditor(editor, errorLine = if (r.trace == null) r.failure?.line else null, minLines = 6, scroll = false); Gap(12.dp)
                val tv = r.trace; if (tv != null) Arrive(tv) { TraceView(tv, trace, failure = r.failure) }
                Column(pad) { r.verdict?.let { v -> Arrive(v) { VerdictView(v, r, r.cases.lastOrNull { k -> !k.ok }?.call.orEmpty()) { call -> trace = editor.text; r.trace(mapOf("main.py" to editor.text), tests = p.tests, call = call) } } }
                    if (done || gaveUp) { Gap(14.dp); Txt(if (done) "Fixed in ${clock(t)}." else "What was wrong", Type.head); Gap(6.dp); Prose(bug.text); Gap(14.dp); Press("Another one", Modifier.fillMaxWidth()) { game++ } }
                    else { Gap(10.dp); Press("Tell me what is wrong", fill = null, small = true) { gaveUp = true; app.finishedRound(Round(0, System.currentTimeMillis(), "debug", 0, 1, t, id)) } }; Gap(24.dp) }
            }
            if (WindowInsets.isImeVisible) KeyStrip(editor)
            if (!done) Press(if (r.running.isEmpty()) "Test my fix" else "Testing", Modifier.fillMaxWidth().padding(Gutter, 8.dp), enabled = r.running.isEmpty()) { r.judge(editor.text, p.tests, p.optimal.code, "submit", p.args) { v -> if (v.v == "accepted" || v.v == "slow" && v.error == null) { done = true; if (!gaveUp) { app.exercised(p.info.concepts.first(), true, false, true); app.finishedRound(Round(0, System.currentTimeMillis(), "debug", 1, 1, t, id)) } } } }
        }
    }
}

@Composable
private fun Break() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    var game by rememberSaveable { mutableIntStateOf(0) }
    key(game) {
        val id = rememberSaveable { pool(app, 1) { it.hasBug && app.content.problem(it.id).kind == "function" }.first().id }; val p = remember { app.content.problem(id) }; val bug = p.bug!!; var input by rememberSaveable { mutableStateOf("") }; val r = rememberRunner(); var tries by rememberSaveable { mutableIntStateOf(0) }; var end by rememberSaveable { mutableStateOf("") }; val t = rememberClock(end.isEmpty())
        Page("Break it", nav::back, { Label(clock(t)) }) {
            Gap(8.dp); Txt(p.info.title, Type.title, modifier = pad); Gap(10.dp); StatementView(p); Section("The code"); CodeView(bug.code, numbers = true)
            Section("An input that makes it wrong"); Label("Python values separated by commas: ${p.args.joinToString(", ")}. Stay within the constraints.", modifier = pad); Gap(6.dp); Field(input, { input = it }, p.args.joinToString(", "), pad, mono = true); Gap(8.dp)
            if (end.isEmpty()) Row(pad, Arrangement.spacedBy(8.dp)) { Press("Try it", Modifier.weight(1f), enabled = input.isNotBlank() && r.running.isEmpty()) { tries++; r.judge(bug.code, p.tests, p.optimal.code, "custom", p.args, "($input,)") { v -> if (v.v != "accepted" && r.cases.isNotEmpty()) { end = "broken"; app.exercised(p.info.concepts.first(), true, false, true); app.finishedRound(Round(0, System.currentTimeMillis(), "break", 1, 1, t, id)) } } }; Press("Show me", fill = null) { end = "shown"; app.finishedRound(Round(0, System.currentTimeMillis(), "break", 0, 1, t, id)) } }
            Column(pad.padding(top = 12.dp)) {
                r.cases.lastOrNull()?.let { k -> Column(Modifier.fillMaxWidth().background(if (k.ok) c.raised else c.settled).padding(16.dp)) { Txt(if (k.ok) "It survives. Both give ${k.got}." else "Broken after $tries ${if (tries == 1) "try" else "tries"}.", Type.strong, if (k.ok) c.ink else c.on); if (!k.ok) { Txt("Correct: ${k.want}", Type.code, c.on); Txt(if (k.got != null) "This code: ${k.got}" else "This code: ${k.error?.type}", Type.code, c.on) } } } ?: r.failure?.let { FailureView(it) }
                if (end.isNotEmpty()) { Gap(12.dp); if (end == "shown") { Label("It fails on"); Txt(bug.fails, Type.code); Gap(8.dp) }; Prose(bug.text); Gap(16.dp); Press("Another one", Modifier.fillMaxWidth()) { game++ } }
            }; Gap(32.dp)
        }
    }
}

@Composable
private fun Review() {
    val app = LocalApp.current
    val nav = LocalNav.current
    var game by rememberSaveable { mutableIntStateOf(0) }
    key(game) {
        val qs = remember { pool(app, 5) { it.hasBug }.map { app.content.problem(it.id) to Random.nextBoolean() } }; var at by rememberSaveable { mutableIntStateOf(0) }; var right by rememberSaveable { mutableIntStateOf(0) }; var answered by remember(at) { mutableStateOf(false) }; var line by remember(at) { mutableStateOf("") }; val t = rememberClock(at < qs.size)
        Page("Review it", nav::back, { Label(clock(t)) }) {
            if (at >= qs.size) { Finish("review", right, qs.size, t, "Good reviewers trace one small case through the code before judging the style. If you approved something broken, check whether you traced it.") { game++ }; return@Page }
            val (p, sound) = qs[at]; Cells(qs.size, at, at, pad); Gap(14.dp); Txt(p.info.title, Type.title, modifier = pad); Gap(8.dp); StatementView(p); Section("The change"); CodeView(if (sound) p.optimal.code else p.bug!!.code, numbers = true); Gap(14.dp)
            Field(line, { line = it }, "Your review: name the line, and an input that proves it", pad, minHeight = 70.dp); Gap(12.dp)
            val opts = remember(at) { listOf(Option("Approve it", sound, if (sound) "It is correct. ${p.optimal.text}" else "It is broken. ${p.bug!!.text}"), Option("Send it back", !sound, if (sound) "This one is correct. ${p.optimal.text}" else p.bug!!.text)) }
            Quiz(opts, pad, shuffle = false) { ok, sure -> answered = true; if (ok) right++; app.answered(p.info.concepts.first(), ok, sure, 0.4) }
            if (answered) { Gap(16.dp); if (!sound) { Label("It fails on", modifier = pad); CodeView(p.bug!!.fails, python = false); Gap(12.dp) }; Press(if (at == qs.lastIndex) "See the result" else "Next", pad.fillMaxWidth()) { at++ } }; Gap(32.dp)
        }
    }
}

private val Rubric = listOf("I restated the problem before solving it", "I gave the brute force and its cost first", "I named the wasted work or the property that removes it", "I said what stays true at every step", "I gave time and space, each with a reason", "I named an edge case and what the code does with it")

@Composable
private fun Explain() {
    val app = LocalApp.current
    val nav = LocalNav.current
    var game by rememberSaveable { mutableIntStateOf(0) }
    key(game) {
        val id = rememberSaveable { (app.snapshot.solved.keys.filter { it in app.content.problem }.shuffled().firstOrNull()) ?: pool(app, 1) { it.level in 2..3 }.first().id }; val p = remember { app.content.problem(id) }; var on by rememberSaveable { mutableStateOf(false) }; var over by rememberSaveable { mutableStateOf(false) }; val t = rememberClock(on && !over); val ticks = remember { mutableStateListOf<Int>() }; var saved by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(t) { if (t >= 180) over = true }
        Page("Explain it", nav::back, { if (on) Label(clock((180 - t).coerceAtLeast(0))) }) {
            Gap(8.dp); Txt(p.info.title, Type.title, modifier = pad); Gap(10.dp); StatementView(p); Gap(20.dp)
            if (!on) { Prose("Read it, then explain your solution aloud as if to an interviewer who has not seen the code. You have three minutes. Speaking is part of the exercise. Nothing is recorded.", pad); Gap(14.dp); Press("Start talking", pad.fillMaxWidth()) { on = true } }
            else if (!over) { Txt("Talking. ${clock(180 - t)} left.", Type.title, Ui.c.frontierInk, pad); Gap(12.dp); listOf("What is asked", "The slow way, and its cost", "What it wastes", "The idea, and why it is right", "Time, space, edge cases").forEachIndexed { i, s -> Prose("${i + 1}. $s", pad.padding(bottom = 4.dp), color = if (t / 36 >= i) Ui.c.ink else Ui.c.soft) }; Gap(14.dp); Press("I have finished", pad.fillMaxWidth()) { over = true } }
            else { Section("Check yourself honestly"); Rubric.forEachIndexed { i, s -> Line(s, mark = if (i in ticks) Ui.c.settled else Ui.c.ground) { if (i in ticks) ticks -= i else ticks += i } }; Gap(14.dp)
                if (!saved) Press("Compare with a model answer", pad.fillMaxWidth()) { saved = true; app.finishedRound(Round(0, System.currentTimeMillis(), "explain", ticks.size, Rubric.size, t, id)) }
                else { Section("Brute force, ${p.brute.time}"); Prose(p.brute.text, pad); Section("Better, ${p.optimal.time}"); Prose(p.optimal.text, pad); Section("Why it is right"); Prose(p.correctness, pad); Section("They might continue"); p.followups.forEach { (q, a) -> Reveal(q, a) }; Gap(16.dp); Press("Another one", pad.fillMaxWidth()) { game++ } } }
            Gap(32.dp)
        }
    }
}

/** Problems for a mock: one per slot, from the style's topics, never repeated, unsolved if possible. */
private fun choose(app: AppState, s: Style): List<String> { val used = ArrayList<String>(); val l = app.learner()
    for (lv in s.levels) app.content.problems.filter { it.id !in used && it.stage in s.stages && it.minutes <= s.minutes }.shuffled().minByOrNull { p -> (if (p.id in app.snapshot.solved) 6 else 0) + kotlin.math.abs(p.level - lv) * 4 + p.concepts.count { c -> l.knowledge(c).let { !it.done && !it.placed } } + (if (s.lean.isNotEmpty() && p.concepts.none { it in s.lean }) 2 else 0) }?.let { used += it.id }; return used }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Mock(s: Style) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val ids = rememberSaveable { choose(app, s) }
    var phase by rememberSaveable { mutableStateOf("brief") }
    var ends by rememberSaveable { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var at by rememberSaveable { mutableIntStateOf(0) }
    val results = remember { mutableStateMapOf<Int, String>() }
    val left = ((ends - now) / 1000).toInt().coerceAtLeast(0)
    LaunchedEffect(phase) { while (phase == "live") { now = System.currentTimeMillis(); if (now >= ends) phase = "report"; delay(500) } }
    val problems = remember { ids.map { app.content.problem(it) } }
    val editors = remember { problems.map { p -> EditorState(app.work("mock:${p.info.id}").optString("code").ifEmpty { p.starter }) } }
    val notes = remember { problems.map { mutableStateOf("") } }
    val r = rememberRunner()
    when (phase) {
        "brief" -> Page("Mock interview", nav::back) { Gap(8.dp); Txt(s.title, Type.poster, modifier = pad); Gap(12.dp); Prose(s.about, pad, Type.head)
            Section(if (s.levels.size > 1) "How to use the time, for each problem" else "How to use the time"); val per = s.minutes / s.levels.size; listOf("Restate it and ask your questions" to .1, "Work an example by hand" to .1, "Brute force, then the better idea, aloud" to .25, "Write it" to .35, "Trace a case, test the edges, give the cost" to .2).forEach { (w, f) -> Line(w, right = "${(per * f).toInt().coerceAtLeast(1)} min") }
            Gap(16.dp); Prose("Talk the whole time, even alone. No hints and no solutions until the end. The clock keeps running if you leave the app.", pad); Gap(20.dp); Press("Start the clock", pad.fillMaxWidth()) { ends = System.currentTimeMillis() + s.minutes * 60_000L; now = System.currentTimeMillis(); phase = "live" }; Gap(24.dp) }
        "live" -> Column(Modifier.fillMaxSize().background(c.ground).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            var tab by rememberSaveable { mutableStateOf("Problem") }; val p = problems[at]; val typing = WindowInsets.isImeVisible
            Row(Modifier.fillMaxWidth().background(if (left < 300) c.frontier else c.raised).padding(start = Gutter), verticalAlignment = Alignment.CenterVertically) { Txt(clock(left), Type.head, if (left < 300) c.on else c.ink, Modifier.weight(1f)); problems.indices.forEach { i -> if (problems.size > 1) Box(Modifier.heightIn(min = 48.dp).background(if (i == at) c.ink else c.raised).clickable(role = Role.Tab) { at = i; r.clear() }.semantics { selected = i == at }.padding(16.dp, 12.dp), Alignment.Center) { Txt("${i + 1}" + if (results[i] == "accepted") " done" else "", Type.small, if (i == at) c.ground else c.ink) } }; Quiet("End") { phase = "report" } }
            if (!typing) { Txt(prompt(s, 1 - left / (s.minutes * 60f), results[at] == "accepted", p, at), Type.small, c.frontierInk, pad.padding(vertical = 10.dp)) ; Row(Modifier.fillMaxWidth()) { listOf("Problem", "Notes", "Code").forEach { x -> Box(Modifier.weight(1f).heightIn(min = 48.dp).background(if (x == tab) c.ink else c.raised).clickable(role = Role.Tab) { tab = x }.semantics { selected = x == tab }, Alignment.Center) { Txt(x, Type.small.copy(fontWeight = FontWeight(700)), if (x == tab) c.ground else c.ink) } } } }
            key(at) { Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (tab) {
                    "Problem" -> { Gap(16.dp); Txt(p.info.title, Type.title, modifier = pad); Gap(12.dp); StatementView(p) }
                    "Notes" -> { Gap(12.dp); Field(notes[at].value, { notes[at].value = it }, "Questions I would ask. My example. Approach and cost. Edge cases.", pad, minHeight = 240.dp) }
                    else -> { CodeEditor(editors[at], errorLine = r.failure?.line, minLines = 14, scroll = false); if (!typing) Column(Modifier.padding(Gutter)) { if (r.running.isNotEmpty()) Label("Testing"); r.verdict?.let { v -> Arrive(v) { VerdictView(v, r) } } } }
                }; Gap(24.dp) } }
            if (tab == "Code") { if (typing) KeyStrip(editors[at]); Row(Modifier.fillMaxWidth().padding(Gutter, 8.dp), Arrangement.spacedBy(8.dp)) { Press("Run", Modifier.weight(1f), c.raised, c.ink, r.running.isEmpty()) { r.judge(editors[at].text, p.tests, p.optimal.code, "samples", p.args) }; Press("Submit", Modifier.weight(1f), enabled = r.running.isEmpty()) { val i = at; r.judge(editors[i].text, p.tests, p.optimal.code, "submit", p.args) { v -> if (results[i] != "accepted") results[i] = v.v; app.submitted(p.info, v.v, s.minutes * 60 - left, 0, app.work(p.info.id).optBoolean("saw"), v.error?.habit.orEmpty(), v.tag, editors[i].text, 0.0) } } } }
        }
        else -> Page("Report", nav::back) {
            val solved = results.values.count { it == "accepted" }; val used = s.minutes * 60 - left; val ticks = remember { mutableStateListOf<Int>() }; var saved by rememberSaveable { mutableStateOf(false) }
            Gap(8.dp); Txt("$solved of ${ids.size} solved", Type.poster, modifier = pad); Gap(8.dp); Label("${s.title}, ${clock(used)} of ${s.minutes}:00", modifier = pad); Gap(12.dp)
            problems.forEachIndexed { i, p -> Line(p.info.title, "${levelName(p.info.level)}. " + when (results[i]) { "accepted" -> "Accepted"; "slow" -> "Correct, but too slow"; null -> "Not submitted"; else -> "Submitted, not accepted" } + ". The idea was ${app.content.concept[p.info.concepts.first()]?.title?.lowercase()}.", if (results[i] == "accepted") c.settled else c.wrong) { nav.go("problem/${p.info.id}") } }
            Section("The half no judge can see"); Prose("Interviewers also score how you worked. Mark what you really did.", pad, color = c.soft); Rubric.forEachIndexed { i, t -> Line(t, mark = if (i in ticks) c.settled else c.ground) { if (i in ticks) ticks -= i else ticks += i } }; Gap(14.dp)
            if (!saved) Press("Save the report", pad.fillMaxWidth()) { saved = true; app.finishedRound(Round(0, System.currentTimeMillis(), "mock-${s.id}", solved, ids.size, used, "${ticks.size} of ${Rubric.size} habits")) }
            else { Prose(Rubric.indices.firstOrNull { it !in ticks }?.let { "Next time, work on one thing: **${Rubric[it].replaceFirst("I ", "").replaceFirstChar(Char::uppercase)}.**" } ?: "All six habits. Next time, choose a harder shape.", pad) }
            Section("Follow-up questions"); problems.forEach { p -> p.followups.take(2).forEach { (q, a) -> Reveal(q, a) } }; Gap(16.dp); Press("Done", pad.fillMaxWidth(), null, onClick = nav::back); Gap(32.dp)
        }
    }
}

/** The interviewer's voice: a nudge that depends on how much of this problem's share of time is gone. */
private fun prompt(s: Style, used: Float, done: Boolean, p: Problem, at: Int): String { val share = (used * s.levels.size - at).coerceIn(0f, 1f)
    return when { s.id == "campus" && !done -> if (share < .5f) "No interviewer here. Read all the problems first and start with the one you are sure of." else "Submit something that works, even if slow. Partial results can count."
        done -> "“Good. ${p.followups.firstOrNull()?.first ?: "What would you change with more time?"}”"; share < .15f -> "“Take a moment. What would you like to clarify?”"; share < .3f -> "“Can you walk me through a small example?”"; share < .5f -> "“What is the simplest solution, and what does it cost?”"; share < .75f -> "“Go ahead and write it. Tell me what stays true in the loop.”"; else -> "“Let’s check it. Which input worries you?”" } }
