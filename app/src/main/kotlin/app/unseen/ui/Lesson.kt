package app.unseen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.unseen.data.Block
import app.unseen.data.Option

/** One idea per screen. The learner moves on when they have done something, not when they have scrolled. */
@Composable
fun LessonScreen(id: String) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val concept = app.content.concept[id]
    if (concept == null) { Page("Lesson", nav::back) { Empty("Not in this version", "This lesson does not exist.", "Go back", nav::back) }; return }
    val lesson = remember(id) { app.content.lesson(id) }
    val total = lesson.blocks.size + 1
    val saved = remember(id) { app.work("lesson:$id") }
    var at by rememberSaveable(id) { mutableIntStateOf(saved.optInt("at").coerceIn(0, total - 1).let { if (it == total - 1) 0 else it }) }
    LaunchedEffect(at) { app.store.work("lesson:$id", saved.put("at", at)) }
    var ready by remember(at) { mutableStateOf(false) }
    val block = lesson.blocks.getOrNull(at)
    val key = block?.kind == "key"
    val back = if (key) c.settled else c.ground
    Column(Modifier.fillMaxSize().background(back).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(end = Gutter), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clickable(role = Role.Button) { nav.back() }.semantics { contentDescription = "Close lesson" }.padding(18.dp, 12.dp)) { Txt("×", Type.head, if (key) c.on else c.ink) }
            if (key) Cells(total, at, at, Modifier.weight(1f), done = c.on, rest = c.on.copy(alpha = 0.22f)) else Cells(total, at, at, Modifier.weight(1f))
        }
        if (block == null) { LessonEnd(id); return@Column }
        Column(Modifier.weight(1f).verticalScroll(key(at) { rememberScrollState() })) {
            key(at) { BlockView(id, block, at) { ready = true } }
        }
        val free = block.kind in setOf("say", "key", "run", "watch", "lab")
        Row(Modifier.fillMaxWidth().padding(Gutter, 10.dp), Arrangement.spacedBy(8.dp)) {
            if (at > 0) Press("Back", fill = null, ink = if (key) c.on else c.ink) { at-- }
            if (free || ready) Press("Continue", Modifier.weight(1f), if (key) c.on else c.frontier, if (key) c.settled else c.on) { at++ }
            else Press("Skip for now", Modifier.weight(1f), null) { at++ }
        }
    }
}

@Composable
private fun LessonEnd(id: String) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val concept = app.content.concept.getValue(id)
    val first = remember { !app.learner().knowledge(id).done }
    LaunchedEffect(id) { if (first) app.finishedLesson(id) }
    val opens = app.content.unlocks[id].orEmpty().mapNotNull { app.content.concept[it] }
    val problem = remember(id) { app.learner().problemFor(id) }
    val waiting = remember(id) { app.content.problems.count { id in it.concepts && it.id !in app.snapshot.solved } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Gutter)) {
        Gap(12.dp)
        Txt(concept.claim, Type.title)
        Gap(20.dp)
        Prose(if (first) "${concept.cards} recall questions from this lesson will come back, the first ones tomorrow. Answering from memory after a gap is what makes it stay." else "You have finished this lesson before. Its recall questions keep their schedule.")
        Gap(12.dp)
        Txt(if (problem != null) "Reading does not settle an idea. Using it alone does." else if (waiting > 0) "It has $waiting ${if (waiting == 1) "problem" else "problems"}, but they also rest on ideas you have not studied here yet. They will be suggested once you have." else "No problem is about this idea alone. Later topics keep using it.", Type.body, c.soft)
        Gap(24.dp)
        if (problem != null) { Press("Solve one now", Modifier.fillMaxWidth()) { nav.swap("problem/${problem.id}") }; Gap(8.dp) }
        Press("Done", Modifier.fillMaxWidth(), null) { nav.back() }
        if (opens.isNotEmpty()) {
            Section("This leads to", pad = androidx.compose.foundation.layout.PaddingValues(top = 32.dp, bottom = 6.dp))
            opens.forEach { o -> Line(o.title, mark = vertexColor(app.learner().vertex(o))) { nav.go("concept/${o.id}") } }
        }
    }
}

@Composable
fun BlockView(concept: String, b: Block, at: Int = 0, onDone: () -> Unit) {
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        if (b.kind == "key") {
            Column(pad.padding(top = 32.dp)) { Txt(b.title, Type.poster, c.on); Gap(24.dp); Prose(b.text, style = Type.head.copy(fontWeight = androidx.compose.ui.text.font.FontWeight(500), lineHeight = androidx.compose.ui.unit.TextUnit(30f, androidx.compose.ui.unit.TextUnitType.Sp)), color = c.on) }
            return@Column
        }
        if (b.kind != "lab") { Heading(b.title, pad, Type.title); Gap(14.dp) }
        if (b.text.isNotEmpty()) { Prose(b.text, pad); Gap(16.dp) }
        when (b.kind) {
            "run" -> RunBlock(b)
            "watch" -> WatchBlock(b)
            "quiz" -> { if (b.code.isNotEmpty()) { CodeView(b.code, numbers = true); Gap(16.dp) }; Quiz(b.options, pad) { ok, sure -> LocalAnswer.record(concept, ok, sure); onDone() } }
            "predict" -> Predict(concept, b, onDone)
            "order" -> OrderBlock(concept, b, onDone)
            "fill", "fix", "write", "optimise" -> Exercise(concept, b, at, onDone)
            "lab" -> Column { LabBody(b.title) }
        }
    }
}

/** Set by the root so that small widgets can report answers without threading the app through. */
object LocalAnswer { var record: (String, Boolean, Int) -> Unit = { _, _, _ -> } }

/** Asks for the answer and for how sure you are, then explains every option. */
@Composable
fun Quiz(options: List<Option>, modifier: Modifier = Modifier, mono: Boolean = false, shuffle: Boolean = true, onAnswer: (Boolean, Int) -> Unit) {
    val c = Ui.c
    val order = remember(options) { if (shuffle) options.shuffled() else options }
    var picked by remember(options) { mutableStateOf<Option?>(null) }
    var sure by remember(options) { mutableStateOf<Int?>(null) }
    val done = picked != null && sure != null
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
        order.forEach { o ->
            val fill = when { done && o.ok -> c.settled; done && o == picked -> c.wrong; !done && o == picked -> c.frontier; else -> c.raised }
            val ink = if (fill == c.raised) c.ink else c.on
            Column(Modifier.fillMaxWidth().background(fill).clickable(!done, role = Role.RadioButton) { picked = o }.heightIn(min = 52.dp).padding(16.dp, 14.dp)) {
                // Program output is shown exactly as printed, never as Markdown.
                BasicText(if (mono) androidx.compose.ui.text.AnnotatedString(o.text.trim('`')) else rich(o.text, base = ink), style = (if (mono) Type.code else Type.strong).copy(color = ink))
                if (done) { Gap(6.dp); BasicText(rich((if (o.ok) "Right. " else "") + o.why, base = ink), style = Type.small.copy(color = ink)) }
            }
        }
        if (picked != null && !done) {
            Gap(8.dp); Label("How sure are you? Knowing this is a skill of its own.")
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp)) { listOf("Guessing", "Fairly", "Certain").forEachIndexed { i, s -> Press(s, Modifier.weight(1f), c.ink, c.ground, small = true) { sure = i; onAnswer(picked!!.ok, i) } } }
        }
        if (done && !picked!!.ok && sure == 2) Label("You were certain. Errors like this one stick best once corrected, so read the reason twice.", c.wrongInk)
    }
}

@Composable
private fun Predict(concept: String, b: Block, onDone: () -> Unit) {
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    var shown by remember { mutableStateOf(false) }
    var typed by rememberSaveable { mutableStateOf("") }
    CodeView(b.code, numbers = true); Gap(16.dp)
    if (b.options.isNotEmpty()) { Quiz(b.options, pad, mono = true) { ok, s -> LocalAnswer.record(concept, ok, s); shown = true; onDone() } }
    else {
        Field(typed, { if (!shown) typed = it }, "Type the exact output", pad, mono = true)
        Gap(10.dp)
        val ok = typed.trim().lines().joinToString("\n") { it.trimEnd() } == b.answer.trim()
        if (!shown) Press("Check my prediction", pad.fillMaxWidth(), enabled = typed.isNotBlank()) { shown = true; LocalAnswer.record(concept, ok, 1); onDone() }
        else Column(pad.fillMaxWidth().background(if (ok) c.settled else c.wrong).padding(16.dp)) { Txt(if (ok) "Exactly." else "It prints this instead:", Type.strong, c.on); if (!ok) Txt(b.answer, Type.code, c.on) }
    }
    if (shown) { Gap(12.dp); Label("Change it and run it to test your explanation.", modifier = pad); Gap(8.dp); RunBlock(b) }
}

@Composable
private fun RunBlock(b: Block) {
    val r = rememberRunner()
    val editor = remember(b) { EditorState(b.code) }
    CodeEditor(editor, errorLine = r.failure?.line, minLines = 1, scroll = false)
    Row(Modifier.padding(Gutter, 10.dp), Arrangement.spacedBy(8.dp)) {
        if (r.running.isEmpty()) Press("Run", small = true, fill = Ui.c.settled) { r.run(mapOf("main.py" to editor.text), b.stdin) } else Press("Stop", small = true, fill = Ui.c.wrong) { r.stop() }
        if (editor.text != b.code) Press("Reset", small = true, fill = null) { editor.replaceAll(b.code) }
    }
    Output(r)
}

@Composable
private fun WatchBlock(b: Block) {
    val r = rememberRunner()
    LaunchedEffect(b) { r.trace(mapOf("main.py" to b.code), b.stdin) }
    val t = r.trace
    if (t == null) { CodeView(b.code, numbers = true); if (r.failure != null) FailureView(r.failure!!) else Label("Recording every step", modifier = Modifier.padding(Gutter)) } else TraceView(t, b.code, failure = r.failure)
}

@Composable
private fun OrderBlock(concept: String, b: Block, onDone: () -> Unit) {
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    val all = remember(b) { (b.lines + b.extra).withIndex().shuffled().map { it.index to it.value } }
    var placed by remember(b) { mutableStateOf(listOf<Int>()) }
    val text = all.toMap()
    val r = rememberRunner()
    var solved by remember { mutableStateOf(false) }
    var tries by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf(false) }
    val program = placed.joinToString("\n") { text.getValue(it) }
    Label("Tap lines to add them in order. Tap a placed line to take it back." + if (b.extra.isNotEmpty()) " Not every line belongs." else "", modifier = pad); Gap(10.dp)
    Column(Modifier.fillMaxWidth().background(c.code).heightIn(min = 60.dp).padding(vertical = 6.dp)) {
        if (placed.isEmpty()) Txt("Your program appears here", Type.code, c.soft, Modifier.padding(14.dp))
        placed.forEach { i -> Box(Modifier.fillMaxWidth().clickable(!solved) { placed = placed - i; checked = false }.padding(14.dp, 9.dp)) { BasicText(highlighted(text.getValue(i)), style = Type.code.copy(color = c.ink)) } }
    }
    Gap(12.dp)
    Column(pad, Arrangement.spacedBy(4.dp)) {
        all.filter { it.first !in placed }.forEach { (i, l) -> if (!solved) Box(Modifier.fillMaxWidth().background(c.raised).clickable { placed = placed + i; checked = false }.heightIn(min = 48.dp).padding(14.dp, 12.dp)) { BasicText(highlighted(l), style = Type.code.copy(color = c.ink)) } }
    }
    Gap(12.dp)
    val exact = program == b.lines.joinToString("\n")
    fun finish(ok: Boolean) { checked = true; tries++; if (ok && !solved) { solved = true; LocalAnswer.record(concept, tries <= 2, 1); onDone() } else if (!ok && tries == 1) LocalAnswer.record(concept, false, 1) }
    if (!solved) Press(if (r.running.isEmpty()) "Check" else "Checking", pad.fillMaxWidth(), enabled = placed.size >= b.lines.size.coerceAtMost(placed.size.coerceAtLeast(2)) && placed.isNotEmpty() && r.running.isEmpty()) {
        // Another order can be right too, so the program itself is run.
        if (exact) finish(true) else r.run(mapOf("main.py" to program + "\n" + b.check), limit = 3000) { finish(r.status == "ok" && r.output.trimEnd() == b.answer.trimEnd() && placed.size == b.lines.size) }
    }
    if (checked) Column(pad.padding(top = 10.dp).fillMaxWidth().background(if (solved) c.settled else c.raised).padding(16.dp)) {
        if (solved) Txt("That works.", Type.strong, c.on)
        else {
            val good = placed.indices.takeWhile { text[placed[it]] == b.lines.getOrNull(it) }.size
            Txt("Not yet. The first $good ${if (good == 1) "line matches" else "lines match"} the intended program.", Type.strong)
            r.failure?.let { Txt("${it.type}: ${it.msg}", Type.code, c.wrongInk) }
        }
    }
    if (tries >= 3 && !solved) { Gap(10.dp); Press("Show the order", pad, null, small = true) { placed = b.lines.indices.toList(); solved = true; onDone() } }
}

@Composable
private fun Exercise(concept: String, b: Block, at: Int, onDone: () -> Unit) {
    val app = LocalApp.current
    val c = Ui.c
    val pad = Modifier.padding(horizontal = Gutter)
    val slot = "exercise:$concept:$at"
    val editor = remember(b) { EditorState(app.work(slot).optString("code").ifEmpty { b.code }) }
    LaunchedEffect(editor.text) { kotlinx.coroutines.delay(500); app.store.work(slot, org.json.JSONObject().put("code", editor.text)) }
    val r = rememberRunner()
    var hints by rememberSaveable { mutableIntStateOf(0) }
    var solution by rememberSaveable { mutableStateOf(false) }
    var passed by rememberSaveable { mutableStateOf(false) }
    var tries by rememberSaveable { mutableIntStateOf(0) }
    CodeEditor(editor, errorLine = r.failure?.line, minLines = 5, scroll = false)
    KeyStrip(editor)
    Row(pad.padding(top = 10.dp), Arrangement.spacedBy(8.dp)) {
        if (r.running.isEmpty()) Press("Test it", Modifier.weight(1f)) {
            r.judge(editor.text, b.tests, b.solution, "submit") { v ->
                tries++
                val ok = v.v == "accepted"
                if (!passed && (ok || tries <= 3)) app.exercised(concept, ok, hints > 0 || solution, b.kind != "write")
                if (ok) { passed = true; onDone() }
            }
        } else Press("Stop", Modifier.weight(1f), c.wrong) { r.stop() }
        if (editor.text != b.code) Press("Reset", fill = null) { editor.replaceAll(b.code) }
    }
    Column(pad.padding(top = 12.dp)) {
        r.verdict?.let { v -> Arrive(v) { VerdictView(v, r) } }
        if (r.output.isNotEmpty()) Output(r)
        b.hints.take(hints).forEachIndexed { i, h -> Gap(8.dp); Column(Modifier.fillMaxWidth().background(c.raised).padding(14.dp)) { Label("Hint ${i + 1}"); Prose(h) } }
        if (!passed) {
            Gap(10.dp)
            if (hints < b.hints.size) Press("Give me a hint", Modifier, null, small = true) { hints++ }
            else if (!solution) Press("Show one solution", Modifier, null, small = true) { solution = true; onDone() }
        }
        if (solution || passed) { Gap(16.dp); Label(if (passed) "One way to write it" else "Read it, close it, then write it yourself."); Gap(6.dp); CodeView(b.solution) }
    }
}
