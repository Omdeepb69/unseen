package app.unseen.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.unseen.BuildConfig
import app.unseen.ThemeChoice
import app.unseen.learn.Goal
import app.unseen.learn.Learner
import app.unseen.learn.Vertex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val pad = Modifier.padding(horizontal = 20.dp)

@Composable
fun Solve() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    var level by rememberSaveable { mutableIntStateOf(0) }
    var state by rememberSaveable { mutableStateOf("All") }
    var stage by rememberSaveable { mutableIntStateOf(-1) }
    val shown = remember(level, state, stage, app.snapshot) { app.content.problems.filter { p -> val s = app.snapshot.solved[p.id]; (level == 0 || p.level == level) && (stage < 0 || p.stage == stage) && when (state) { "Open" -> s == null; "Unseen" -> s?.unseen == true; "Assisted" -> s != null && !s.unseen; "Saved" -> "problem:${p.id}" in app.bookmarks; else -> true } } }
    LazyColumn(Modifier.fillMaxSize().background(c.ground).windowInsetsPadding(WindowInsets.safeDrawing)) {
        item { Gap(20.dp); Txt("Solve", Type.poster, modifier = pad); Gap(16.dp)
            Press("Pick one that fits me", pad.fillMaxWidth()) { app.learner().problemFor()?.let { nav.go("problem/${it.id}?blind") } ?: nav.tab("now") }; Gap(8.dp)
            Press("Interview practice", pad.fillMaxWidth(), c.ink, c.ground) { nav.go("interview") }; Gap(24.dp)
            Choose(listOf(0, 1, 2, 3, 4, 5), level, { if (it == 0) "Any level" else levelName(it) }, pad) { level = it }; Gap(8.dp)
            Choose(listOf("All", "Open", "Unseen", "Assisted", "Saved"), state, { when (it) { "Unseen" -> "Solved unseen"; "Assisted" -> "Solved with help"; else -> it } }, pad) { state = it }; Gap(8.dp)
            if (app.prefs.showPatterns) { Choose(listOf(-1) + app.content.stages.indices.filter { s -> app.content.problems.any { it.stage == s } }, stage, { if (it < 0) "Any stage" else app.content.stages[it].title }, pad) { stage = it }; Gap(8.dp) }
            Row(pad.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Label("${shown.size} problems" + if (app.prefs.showPatterns) "" else ". Pattern names are hidden, as in an interview.", modifier = Modifier.weight(1f)); Quiet(if (app.prefs.showPatterns) "Hide names" else "Show names") { app.update(app.prefs.copy(showPatterns = !app.prefs.showPatterns)); stage = -1 } } }
        if (shown.isEmpty()) item { Empty("None here", "No problem matches these filters.") }
        items(shown, { it.id }) { p -> val s = app.snapshot.solved[p.id]
            Line(p.title, levelName(p.level) + ", ${p.minutes} min" + if (app.prefs.showPatterns) ". " + p.concepts.mapNotNull { app.content.concept[it]?.title }.joinToString(", ") else "", if (s == null) c.ground else if (s.unseen) c.settled else c.fading) { nav.go("problem/${p.id}") } }
        item { Gap(24.dp) }
    }
}

@Composable
fun Bench() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    var projects by remember { mutableStateOf(app.store.projects()) }
    Column(Modifier.fillMaxSize().background(c.ground).windowInsetsPadding(WindowInsets.safeDrawing).verticalScroll(rememberScrollState())) {
        Gap(20.dp); Txt("Bench", Type.poster, modifier = pad); Gap(8.dp); Prose("Real Python 3.14, running on this phone, and machines you can take apart.", pad); Gap(16.dp)
        Press("New program", pad.fillMaxWidth()) { val name = generateSequence(1) { it + 1 }.map { "Program $it" }.first { it !in projects }; app.store.file(name, "main.py", ""); nav.go("code/$name") }
        if (projects.isNotEmpty()) { Section("Your programs"); projects.forEach { p -> val files = app.store.files(p); Line(p, files.values.firstOrNull()?.lines()?.firstOrNull { it.isNotBlank() }.orEmpty().ifEmpty { "empty" }, right = if (files.size > 1) "${files.size} files" else "") { nav.go("code/$p") } } }
        Section("Laboratories"); LabList.forEach { l -> Line(l.title, l.ask) { nav.go("lab/${l.id}") } }; Gap(24.dp)
    }
}

/** A small workspace: several files, input, output, and the time-travel debugger. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Playground(name: String) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    var files by remember(name) { mutableStateOf(app.store.files(name).ifEmpty { mapOf("main.py" to "") }) }
    var open by rememberSaveable(name) { mutableStateOf("main.py") }
    val editors = remember(name) { HashMap<String, EditorState>() }
    val editor = editors.getOrPut(open) { EditorState(files[open].orEmpty()) }
    var stdin by rememberSaveable(name) { mutableStateOf("") }
    var tracing by remember { mutableStateOf<Map<String, String>?>(null) }
    var adding by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf(false) }
    var gone by remember { mutableStateOf(false) }
    val r = rememberRunner()
    fun all() = files.keys.associateWith { editors[it]?.text ?: files.getValue(it) }
    fun save() { if (!gone) all().forEach { (n, t) -> app.store.file(name, n, t) } }
    LaunchedEffect(editor.text) { delay(500); save() }
    LaunchedEffect(Unit) { app.warmPython() }
    DisposableEffect(name) { onDispose { save() } }
    val typing = WindowInsets.isImeVisible
    Column(Modifier.fillMaxSize().background(c.ground).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
        TopLine(name, nav::back) { Quiet("Delete") { confirm = !confirm } }
        if (confirm) Row(pad.padding(bottom = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) { Txt(if (open == "main.py") "Delete the whole program?" else "Delete $open?", Type.small, modifier = Modifier.weight(1f)); Press("Delete", fill = c.wrong, small = true) { confirm = false; if (open == "main.py") { gone = true; app.store.deleteFile(name); nav.back() } else { app.store.deleteFile(name, open); editors.remove(open); files = files - open; open = "main.py" } }; Press("Keep", fill = null, small = true) { confirm = false } }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            files.keys.forEach { f -> Box(Modifier.heightIn(min = 48.dp).background(if (f == open) c.code else c.raised).clickable(role = Role.Tab) { open = f; tracing = null }.semantics { selected = f == open }.padding(horizontal = 16.dp), Alignment.Center) { Txt(f, Type.code.copy(fontWeight = FontWeight(if (f == open) 700 else 400))) } }
            Quiet("+", "Add a file") { adding = "" }
        }
        adding?.let { a -> val file = a.trim().removeSuffix(".py") + ".py"; val ok = Regex("[a-z_][a-z0-9_]*\\.py").matches(file) && file !in files
            Column(pad.padding(vertical = 8.dp)) { Field(a, { adding = it }, "File name, such as helper", single = true, mono = true); Gap(6.dp); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { Press("Add", small = true, enabled = ok) { files = files + (file to ""); app.store.file(name, file, ""); open = file; adding = null }; Press("Cancel", fill = null, small = true) { adding = null } } } }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            CodeEditor(editor, errorLine = r.failure?.let { if (tracing == null) it.line else null }, minLines = 12, scroll = false) { save(); tracing = null; r.run(all(), stdin) }
            val t = r.trace
            if (tracing != null && t != null) { Gap(8.dp); Arrive(t) { TraceView(t, tracing!!.getValue("main.py"), failure = r.failure, files = tracing!!) } }
            else if (r.running == "trace") Label("Recording every step", modifier = Modifier.padding(Gutter))
            else { Gap(8.dp); Arrive(r.status.ifEmpty { null }) { Output(r) }; if (!typing || stdin.isNotEmpty()) { Gap(12.dp); Label("Input, one line for each input() call", modifier = pad); Gap(6.dp); Field(stdin, { stdin = it }, "Nothing", pad, mono = true) }
                if (editor.text.isBlank() && !typing) { Gap(16.dp); Label("Start from", modifier = pad); Gap(6.dp); Row(pad, Arrangement.spacedBy(6.dp)) { Starters.forEach { (n, s) -> Press(n, fill = c.raised, ink = c.ink, small = true) { editor.replaceAll(s) } } } } }
            Gap(24.dp)
        }
        if (typing) KeyStrip(editor)
        Row(Modifier.fillMaxWidth().padding(Gutter, 8.dp), Arrangement.spacedBy(8.dp)) {
            if (r.running.isNotEmpty()) Press("Stop", Modifier.weight(1f), c.wrong) { r.stop() } else { Press("Step through", Modifier.weight(1f), c.raised, c.ink) { save(); tracing = all(); r.trace(all(), stdin) }; Press("Run", Modifier.weight(1f)) { save(); tracing = null; r.run(all(), stdin) } }
        }
    }
}
private val Starters = listOf("Blank test" to "def solve(nums):\n    return max(nums)\n\nassert solve([3, 9, 2]) == 9\nprint(\"passed\")\n", "Compare with brute force" to "import random\n\ndef fast(nums):\n    return sum(nums)\n\ndef slow(nums):\n    total = 0\n    for x in nums:\n        total += x\n    return total\n\nfor _ in range(500):\n    nums = [random.randint(-9, 9) for _ in range(random.randint(0, 8))]\n    if fast(nums) != slow(nums):\n        print(nums, fast(nums), slow(nums))\n        break\nelse:\n    print(\"500 random cases agree\")\n")

@Composable
fun Book() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val groups = remember { app.content.patterns.groupBy { it.group } }
    LazyColumn(Modifier.fillMaxSize().background(Ui.c.ground).windowInsetsPadding(WindowInsets.safeDrawing)) {
        item { Gap(20.dp); Txt("Book", Type.poster, modifier = pad); Gap(8.dp); Prose("Every pattern on one page: when to reach for it, what stays true, and when it fails. Python first, with Java and C++ beside it.", pad); Gap(16.dp); Press("Search everything", pad.fillMaxWidth(), Ui.c.raised, Ui.c.ink) { nav.go("search") }
            Section("The questions to ask first"); listOf("Contiguous piece, one-way condition?" to "sliding-window", "Sorted, or sortable without loss?" to "two-pointers", "Yes from some point on?" to "binary-search-answer", "Many sums over ranges?" to "prefix-sums", "Next larger or smaller?" to "monotonic-stack", "Fewest steps between states?" to "bfs", "Same situation met twice?" to "dp-linear", "Best k so far?" to "heap-top-k").filter { q -> app.content.patterns.any { it.id == q.second } }.forEach { (q, id) -> Line(q, app.content.patterns.first { it.id == id }.title) { nav.go("pattern/$id") } } }
        groups.forEach { (g, list) -> item { Section(g) }; items(list, { it.id }) { p -> Line(p.title, p.whenText, right = p.time) { nav.go("pattern/${p.id}") } } }
        item { Section("Interview Intelligence"); Prose("How to perform what you know.", pad, color = Ui.c.soft) }
        items(app.content.concepts.filter { it.stage == 7 }, { it.id }) { k -> Line(k.title, k.claim) { nav.go("lesson/${k.id}") } }
        item { Gap(24.dp) }
    }
}

@Composable
fun PatternScreen(id: String) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val p = app.content.patterns.firstOrNull { it.id == id }
    if (p == null) { Page("Pattern", nav::back) { Empty("Not in this version", "This pattern does not exist.", "Go back", nav::back) }; return }
    var lang by rememberSaveable { mutableStateOf("Python") }
    val target = "pattern:$id"
    Page(p.group, nav::back, { Quiet(if (target in app.bookmarks) "Saved" else "Save", if (target in app.bookmarks) "Remove bookmark" else "Bookmark") { app.bookmark(target) } }) {
        Gap(8.dp); Txt(p.title, Type.poster, modifier = pad); Gap(12.dp); Prose(p.whenText, pad, Type.head); Gap(14.dp); Label("Time ${p.time}. Space ${p.space}. ${tierName(p.tier)}.", modifier = pad)
        Section("Signals"); p.signals.forEach { Prose("- $it", pad.padding(bottom = 6.dp)) }
        Gap(20.dp); Column(Modifier.fillMaxWidth().background(c.settled).padding(Gutter, 18.dp)) { Txt("What stays true", Type.small, c.on); Gap(4.dp); Prose(p.invariant, style = Type.head, color = c.on) }
        Section("Template"); Choose(listOf("Python", "Java", "C++"), lang, { it }, pad) { lang = it }; Gap(10.dp); CodeView(when (lang) { "Java" -> p.java; "C++" -> p.cpp; else -> p.python }, python = lang == "Python")
        if (lang == "Python") { Gap(8.dp); Press("Open it in the bench", pad, c.raised, c.ink, small = true) { val n = p.title; app.store.file(n, "main.py", p.python + "\n"); nav.go("code/$n") } }
        Section("Why it works"); Prose(p.reasoning, pad)
        Section("When it fails"); p.fails.forEach { Prose("- $it", pad.padding(bottom = 6.dp)) }
        Section("Variations"); p.variations.forEach { Prose("- $it", pad.padding(bottom = 6.dp)) }
        Section("Common mistakes"); p.mistakes.forEach { Prose("- $it", pad.padding(bottom = 6.dp)) }
        Section("Edge cases"); p.edges.forEach { Prose("- $it", pad.padding(bottom = 6.dp)) }
        Section("Learn it properly"); p.concepts.mapNotNull { app.content.concept[it] }.forEach { k -> Line(k.title, k.claim) { nav.go("concept/${k.id}") } }
        val uses = app.content.problems.filter { q -> q.concepts.firstOrNull() in p.concepts }.sortedBy { it.level }
        if (uses.isNotEmpty()) { Section("Representative problems"); uses.take(8).forEach { q -> Line(q.title, levelName(q.level)) { nav.go("problem/${q.id}") } } }
        NoteBox(target); Gap(40.dp)
    }
}

@Composable
fun SearchScreen() {
    val app = LocalApp.current
    val nav = LocalNav.current
    var q by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf(emptyList<app.unseen.data.Hit>()) }
    LaunchedEffect(q) { delay(120); hits = withContext(Dispatchers.Default) { app.content.search(q) } }
    Page("Search", nav::back) {
        Field(q, { q = it }, "A pattern, a word from a problem, an idea", pad, single = true); Gap(12.dp)
        hits.forEach { h -> Line(h.title, when (h.kind) { "concept" -> "Concept"; "pattern" -> "Handbook"; else -> "Problem" }) { nav.go("${h.kind}/${h.id}") } }
        if (q.isNotBlank() && hits.isEmpty()) Empty("No match", "Try fewer or shorter words. Search looks through every lesson, problem and pattern on this phone.")
    }
}

@Composable
fun You() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val l = remember(app.snapshot) { app.learner() }
    val level = l.workingLevel()
    Column(Modifier.fillMaxSize().background(Ui.c.ground).windowInsetsPadding(WindowInsets.safeDrawing).verticalScroll(rememberScrollState())) {
        Gap(20.dp); Txt("You", Type.poster, modifier = pad); Gap(16.dp)
        Column(Modifier.fillMaxWidth().background(Ui.c.settled).padding(Gutter, 22.dp)) { Txt("Working level", Type.small, Ui.c.on); Txt(levelName(level), Type.title, Ui.c.on); Gap(6.dp); Txt(if (level == 0) "Solve three problems, most of them without help, and this will say something true." else "The highest level where you solve most problems alone.", Type.body, Ui.c.on) }
        Line("Progress and evidence", "What you know, what is fading, how well you judge yourself") { nav.go("progress") }
        Line("Map", "All ${app.content.concepts.size} ideas and how they connect") { nav.go("map") }
        Line("Saved", "Bookmarks and every solution you submitted") { nav.go("saved") }
        Line("Notes", "What you wrote, in one place") { nav.go("notes") }
        Line("Settings and backup", "Goal, theme, editor, your data") { nav.go("settings") }
        Line("About Unseen", "How it teaches, and what it cannot do") { nav.go("about") }; Gap(24.dp)
    }
}

@Composable
fun ProgressScreen() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val s = app.snapshot
    val l = remember(s) { app.learner() }
    Page("Progress", nav::back) {
        val unseen = s.solved.values.count { it.unseen }
        Gap(8.dp); Row(pad, verticalAlignment = Alignment.Bottom) { Txt("$unseen", Type.poster, c.settledInk); GapW(10.dp); Txt("solved unseen, ${s.solved.size - unseen} with help", Type.strong, modifier = Modifier.padding(bottom = 7.dp)) }
        val transfer = app.content.problems.filter { it.transfer }; Prose("Of those, **${transfer.count { s.solved[it.id]?.unseen == true }}** were disguised problems. They are the best sign that an idea has become yours.", pad)
        Section("By level"); (1..5).forEach { lv -> val all = app.content.problems.filter { it.level == lv }; if (all.isEmpty()) return@forEach; val alone = all.count { s.solved[it.id]?.unseen == true }; val helped = all.count { s.solved[it.id]?.unseen == false }
            Column(pad.padding(bottom = 10.dp)) { Row(Modifier.fillMaxWidth()) { Txt(levelName(lv), Type.small, modifier = Modifier.weight(1f)); Label("$alone alone, $helped helped, of ${all.size}") }; Row(Modifier.fillMaxWidth().height(12.dp).background(c.raised)) { if (alone > 0) Box(Modifier.weight(alone.toFloat()).fillMaxSize().background(c.settled)); if (helped > 0) Box(Modifier.weight(helped.toFloat()).fillMaxSize().background(c.fading)); if (all.size - alone - helped > 0) Box(Modifier.weight((all.size - alone - helped).toFloat())) } } }
        Section("Mistakes that repeat"); val weak = l.weaknesses(); if (weak.isEmpty()) Prose("None yet. A mistake is listed once it has appeared on two different problems.", pad, color = c.soft)
        weak.take(5).forEach { w -> Line(w.habit.title, w.habit.advice + (w.concept?.let { app.content.concept[it] }?.let { " Mostly in ${it.title.lowercase()}." } ?: ""), c.wrong, "${w.count} of ${w.outOf}") { nav.go(w.habit.lab?.let { "lab/$it" } ?: "concept/${w.habit.concept}") } }
        Section("Does your confidence match?"); val cal = l.calibration()
        if (cal.sumOf { it.third } < 10) Prose("After ten answers this shows how often you are right when you say you are certain.", pad, color = c.soft) else listOf("Guessing", "Fairly sure", "Certain").forEachIndexed { i, n -> val (_, ok, all) = cal[i]; Column(pad.padding(bottom = 10.dp)) { Row(Modifier.fillMaxWidth()) { Txt(n, Type.small, modifier = Modifier.weight(1f)); Label(if (all == 0) "no answers" else "${ok * 100 / all}% right of $all") }; Box(Modifier.fillMaxWidth().height(12.dp).background(c.raised)) { if (all > 0 && ok > 0) Box(Modifier.fillMaxWidth(ok.toFloat() / all).fillMaxSize().background(if (i == 2 && ok * 10 < all * 8) c.wrong else c.settled)) } } }
        Section("Fading soonest"); val fade = app.content.concepts.mapNotNull { k -> l.retention(k.id)?.let { k to it } }.sortedBy { it.second }.take(6)
        if (fade.isEmpty()) Prose("Finish a lesson and its memory will be tracked here.", pad, color = c.soft) else { fade.forEach { (k, r) -> Line(k.title, "Predicted recall ${(r * 100).toInt()}%", vertexColor(l.vertex(k))) { nav.go("concept/${k.id}") } }; if (l.due().isNotEmpty()) { Gap(10.dp); Press("Recall ${l.due().size} now", pad) { nav.go("review") } } }
        val hinted = s.solved.values.filter { it.hints > 0 }; if (s.solved.size >= 5) { Section("How much help you use"); Prose("You used hints on **${hinted.size * 100 / s.solved.size}%** of solved problems. Among your last five it was **${s.solved.values.sortedByDescending { it.at }.take(5).count { it.hints > 0 } * 20}%**.", pad) }
        val rounds = remember { app.store.rounds() }; if (rounds.isNotEmpty()) { Section("Interview rounds"); rounds.take(8).forEach { r -> Line(roundName(r.mode), "${ago(r.at)}, ${clock(r.seconds)}", right = "${r.right} of ${r.total}") } }
        Section("By stage"); app.content.stages.forEachIndexed { i, st -> val all = app.content.concepts.filter { it.stage == i }; if (all.isNotEmpty()) Column(pad.padding(bottom = 12.dp)) { Row(Modifier.fillMaxWidth()) { Txt(st.title, Type.small, modifier = Modifier.weight(1f)); Label("${all.count { l.vertex(it) == Vertex.SETTLED }} of ${all.size}") }; Gap(4.dp); Row(Modifier.fillMaxWidth().height(14.dp), Arrangement.spacedBy(1.dp)) { all.forEach { Box(Modifier.weight(1f).fillMaxSize().background(l.vertex(it).let { v -> if (v == Vertex.UNSEEN) c.line else vertexColor(v) })) } } } }
        Gap(32.dp)
    }
}

private fun titleOf(app: app.unseen.AppState, target: String): String { val (k, id) = target.split(":", limit = 2); return when (k) { "concept" -> app.content.concept[id]?.title; "problem" -> app.content.problem[id]?.title; else -> app.content.patterns.firstOrNull { it.id == id }?.title } ?: id }

@Composable
fun NotesScreen() { val app = LocalApp.current; val nav = LocalNav.current; val notes = remember { app.store.notes() }
    Page("Notes", nav::back) { if (notes.isEmpty()) Empty("No notes yet", "Every concept, problem and pattern has a place for notes at the end of its page. They all gather here."); notes.forEach { n -> Line(titleOf(app, n.target), n.text) { nav.go(n.target.replaceFirst(":", "/")) } } } }

@Composable
fun SavedScreen() { val app = LocalApp.current; val nav = LocalNav.current; val subs = remember { app.store.submissions() }; var open by remember { mutableStateOf(-1L) }
    Page("Saved", nav::back) {
        Section("Bookmarks"); if (app.bookmarks.isEmpty()) Prose("Tap Save on any page to keep it here.", pad, color = Ui.c.soft); app.bookmarks.forEach { b -> Line(titleOf(app, b), b.substringBefore(":").replaceFirstChar(Char::uppercase)) { nav.go(b.replaceFirst(":", "/")) } }
        Section("Submissions"); if (subs.isEmpty()) Prose("Everything you submit is kept here, including what failed.", pad, color = Ui.c.soft)
        subs.take(80).forEach { x -> Line(titleOf(app, "problem:${x.problem}"), "${when (x.verdict) { "accepted" -> "Accepted"; "slow" -> "Too slow"; "wrong" -> "Wrong answer"; else -> x.verdict.replaceFirstChar(Char::uppercase) }}, ${ago(x.at)}", if (x.verdict == "accepted") Ui.c.settled else Ui.c.wrong) { open = if (open == x.id) -1 else x.id }; if (open == x.id) { CodeView(x.code); Press("Open the problem", pad.padding(vertical = 10.dp), null, small = true) { nav.go("problem/${x.problem}") } } }; Gap(32.dp)
    } }

@Composable
fun SettingsScreen() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<String?>(null) }
    var erase by remember { mutableStateOf(false) }
    val p = app.prefs
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? -> if (uri != null) scope.launch { message = runCatching { withContext(Dispatchers.IO) { val text = app.store.export(); ctx.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter().use { it.write(text) }; "Backup saved, ${text.length / 1024 + 1} KB." } }.getOrElse { "The backup could not be written: ${it.message}" } } }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? -> if (uri != null) scope.launch { runCatching { withContext(Dispatchers.IO) { ctx.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() } } }.onSuccess { pending = it }.onFailure { message = "The file could not be read: ${it.message}" } } }
    Page("Settings", nav::back) {
        Section("Goal"); Goal.entries.forEach { g -> Line(g.label, g.about, if (g == app.goal) c.frontier else c.ground) { app.choose(g) } }
        Section("Look"); Choose(ThemeChoice.entries, p.theme, { it.label }, pad) { app.update(p.copy(theme = it)) }; Gap(10.dp); Choose(listOf(false, true), p.calm, { if (it) "No motion" else "Motion on" }, pad) { app.update(p.copy(calm = it)) }
        Section("Editor"); CodeView("def first_true(lo, hi, ok):\n    while lo < hi:   # answer in [lo, hi]\n        mid = (lo + hi) // 2\n        if ok(mid): hi = mid\n        else: lo = mid + 1\n    return lo"); Gap(10.dp)
        Choose(listOf(12, 13, 14, 16, 18, 20), p.codeSize, { "$it" }, pad) { app.update(p.copy(codeSize = it)) }; Gap(8.dp); Choose(CodeThemes.indices.toList(), p.codeTheme, { CodeThemes[it].name }, pad) { app.update(p.copy(codeTheme = it)) }; Gap(8.dp); Choose(listOf(false, true), p.wrap, { if (it) "Wrap long lines" else "Scroll sideways" }, pad) { app.update(p.copy(wrap = it)) }
        Section("Practice"); Choose(listOf(false, true), p.showPatterns, { if (it) "Show pattern names" else "Hide pattern names" }, pad) { app.update(p.copy(showPatterns = it)) }; Gap(6.dp); Label("Hidden is better practice. An interviewer will not tell you either.", modifier = pad)
        Section("Your data"); Prose("Everything stays on this phone. A backup is one readable file with your progress, code and notes. Save it wherever you like.", pad); Gap(12.dp)
        Press("Save a backup", pad.fillMaxWidth(), c.raised, c.ink) { export.launch("unseen-${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}.json") }; Gap(6.dp); Press("Restore a backup", pad.fillMaxWidth(), c.raised, c.ink) { import.launch(arrayOf("*/*")) }
        pending?.let { text -> Gap(10.dp); Column(pad.fillMaxWidth().background(c.wrong).padding(16.dp)) { Txt("Replace everything on this phone with the backup?", Type.strong, c.on); Gap(10.dp); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Press("Replace", fill = c.on, ink = c.wrong, small = true) { message = runCatching { app.store.import(text); app.reload(); "Backup restored." }.getOrElse { "Nothing was changed. ${it.message}" }; pending = null }; Press("Cancel", fill = c.wrong, small = true) { pending = null } } } }
        if (message.isNotEmpty()) { Gap(10.dp); Txt(message, Type.strong, modifier = pad) }
        Section("Storage"); val db = remember(app.snapshot) { ctx.getDatabasePath("unseen.db").length() / 1024 }; Prose("Your data: **$db KB**. Lessons, problems and Python are part of the app and need no download.", pad); Gap(10.dp)
        if (!erase) Press("Erase my progress", pad, null, small = true) { erase = true } else Column(pad.fillMaxWidth().background(c.wrong).padding(16.dp)) { Txt("This removes all progress, code and notes. It cannot be undone.", Type.strong, c.on); Gap(10.dp); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Press("Erase all of it", fill = c.on, ink = c.wrong, small = true) { app.store.erase(); app.reload() }; Press("Cancel", fill = c.wrong, small = true) { erase = false } } }
        Gap(40.dp)
    }
}

@Composable
fun AboutScreen() { val nav = LocalNav.current; val app = LocalApp.current
    Page("About", nav::back) { Gap(8.dp)
        Prose("**How it teaches.** Testing yourself and spacing it out are the two study methods with the strongest evidence, so lessons are built from predictions and exercises, and finished ideas come back as recall questions just before you would forget them. The timing uses FSRS-6 with its published default settings.\n\nMixed practice helps you choose a method, not only carry one out. In one school trial with 54 classes, it raised scores a month later from 38% to 61%. The students believed they had learned less.\n\nLabs ask you to decide something, because watching an animation does little by itself.", pad)
        Section("What it does not promise"); Prose("Finishing this does not guarantee a job or a pass at any company. Interviews also measure things no app can see. The working level shown here is an estimate from your own results.", pad)
        Section("Limits"); Prose("- Only Python runs here. Android does not allow apps to run newly compiled programs, so Java and C++ are for reading.\n- Programs use the standard library. No packages can be installed.\n- Programs get about 384 MB of memory and ten seconds, have no network and cannot open files on your phone.\n- Speed is judged against a reference solution on your own phone. Heat and battery saving can still blur close calls.", pad)
        Section("Built with"); Prose("CPython 3.14 (PSF licence). Atkinson Hyperlegible Next and Mono by the Braille Institute (SIL Open Font License). Jetpack Compose (Apache 2.0). FSRS by Open Spaced Repetition. Problem statements and explanations were written for this app. The ideas behind them are classic.", pad); Gap(12.dp)
        Label("Version ${BuildConfig.VERSION_NAME}. ${app.content.concepts.size} lessons, ${app.content.problems.size} problems, ${app.content.patterns.size} patterns.", modifier = pad); Gap(40.dp) } }
