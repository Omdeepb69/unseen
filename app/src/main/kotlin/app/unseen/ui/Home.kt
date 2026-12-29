package app.unseen.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.unseen.data.Concept
import app.unseen.learn.Goal
import app.unseen.learn.Grade
import app.unseen.learn.Memory
import app.unseen.learn.Learner
import app.unseen.learn.Step
import app.unseen.learn.Vertex

@Composable
fun vertexColor(v: Vertex) = when (v) { Vertex.SETTLED -> Ui.c.settled; Vertex.FADING -> Ui.c.fading; Vertex.FRONTIER -> Ui.c.frontier; Vertex.UNSEEN -> Ui.c.ground }

private fun open(nav: Nav, s: Step) = when (s) {
    is Step.Learn -> nav.go("lesson/${s.concept.id}")
    is Step.Solve -> nav.go("problem/${s.problem.id}" + if (s.blind) "?blind" else "")
    is Step.Review -> nav.go("review")
    is Step.Repair -> nav.go(s.problem?.let { "round/debug:${it.id}" } ?: s.weakness.habit.lab?.let { "lab/$it" } ?: "concept/${s.weakness.habit.concept}")
}
private fun kindOf(s: Step) = when (s) { is Step.Learn -> "Learn"; is Step.Solve -> "Solve"; is Step.Review -> "Remember"; is Step.Repair -> "Repair" }

/** Answers one question: what should I do now, and why that. */
@Composable
fun Now() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val learner = remember(app.snapshot) { app.learner() }
    val plan = remember(app.snapshot) { learner.plan() }
    Column(Modifier.fillMaxSize().background(c.ground).verticalScroll(rememberScrollState())) {
        val first = plan.firstOrNull()
        val fill = when (first) { is Step.Review -> c.fading; is Step.Repair -> c.wrong; else -> c.frontier }
        val on = if (first is Step.Review && c.dark) c.ink else c.on
        Column(Modifier.fillMaxWidth().background(fill).windowInsetsPadding(WindowInsets.statusBars).padding(Gutter)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Txt("Unseen", Type.strong, on, Modifier.weight(1f))
                Box(Modifier.clickable(role = Role.Button) { nav.go("search") }.padding(vertical = 12.dp)) { Txt("Search", Type.strong, on) }
            }
            Gap(36.dp)
            if (first == null) { Txt("Everything in your path is settled.", Type.poster, on); Gap(14.dp); Txt("Widen your goal in Settings, or keep it alive with mixed practice.", Type.body, on); Gap(24.dp); Press("Open settings", Modifier.fillMaxWidth(), c.on, fill) { nav.go("settings") } }
            else {
                Txt(kindOf(first) + ", about ${first.minutes} min", Type.strong, on); Gap(8.dp)
                Txt(first.title, Type.poster, on); Gap(14.dp)
                Txt(first.why, Type.body, on)
                if (first is Step.Repair) { Gap(8.dp); Txt(first.weakness.habit.advice, Type.strong, on) }
                Gap(28.dp)
                Press(when (first) { is Step.Learn -> if (app.work("lesson:${first.concept.id}").optInt("at") > 0) "Continue the lesson" else "Begin"; is Step.Solve -> "Read the problem"; is Step.Review -> "Recall them"; is Step.Repair -> if (first.problem != null) "Fix a program with this flaw" else "Work on it" }, Modifier.fillMaxWidth(), c.on, if (first is Step.Review) c.ink.takeIf { c.dark } ?: Color.White else fill) { open(nav, first) }
            }
        }
        if (plan.size > 1) { Gap(8.dp); plan.drop(1).forEach { s -> Line(s.title, "${kindOf(s)}, ${s.minutes} min. ${s.why}") { open(nav, s) } } }
        val drafts = remember(app.snapshot) { app.store.openWork().filter { it in app.content.problem && it !in app.snapshot.solved && app.work(it).optInt("seconds") > 60 }.take(2) }
        if (drafts.isNotEmpty()) { Section("Left open"); drafts.forEach { d -> Line(app.content.problem.getValue(d).title, "${clock(app.work(d).optInt("seconds"))} spent so far") { nav.go("problem/$d") } } }
        val unseen = app.snapshot.solved.values.count { it.unseen }
        Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { nav.go("progress") }.padding(Gutter, 28.dp)) {
            Row(verticalAlignment = Alignment.Bottom) { Txt("$unseen", Type.poster, c.settledInk); GapW(10.dp); Txt(if (unseen == 1) "problem solved unseen" else "problems solved unseen", Type.strong, modifier = Modifier.padding(bottom = 7.dp)) }
            Label("On first contact, with no hint and no solution. It is the only score here.")
        }
        Section("The whole field", pad = PaddingValues(Gutter, 4.dp, Gutter, 8.dp))
        Field(app.content.concepts.filter { it.stage < 7 && learner.inScope(it) }, learner) { nav.go("map") }
        Legend(); Gap(8.dp)
        Press("Open the map", Modifier.padding(horizontal = Gutter), null, small = true) { nav.go("map") }
        Gap(36.dp)
    }
}

/** Every concept as one cell, coloured by state. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Field(all: List<Concept>, l: Learner, onClick: () -> Unit) {
    val c = Ui.c
    val states = all.map { l.vertex(it) }
    FlowRow(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = Gutter).semantics { contentDescription = "${states.count { it == Vertex.SETTLED }} settled, ${states.count { it == Vertex.FRONTIER }} on the frontier, ${states.count { it == Vertex.FADING }} fading, ${states.count { it == Vertex.UNSEEN }} unseen" },
        horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        states.forEach { s -> Box(Modifier.size(18.dp).background(vertexColor(s)).then(if (s == Vertex.UNSEEN) Modifier.border(1.dp, c.line) else Modifier)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Legend() = FlowRow(Modifier.padding(Gutter, 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
    listOf(Vertex.FRONTIER to "Frontier: open now", Vertex.SETTLED to "Settled", Vertex.FADING to "Fading", Vertex.UNSEEN to "Unseen").forEach { (v, s) ->
        Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(12.dp).background(vertexColor(v)).then(if (v == Vertex.UNSEEN) Modifier.border(1.dp, Ui.c.line) else Modifier)); GapW(6.dp); Label(s) }
    }
}

/** The dependency graph. Selecting a concept lights up what it rests on and what it opens. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MapScreen() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val l = remember(app.snapshot) { app.learner() }
    var pick by rememberSaveable { mutableStateOf<String?>(null) }
    val needs = remember(pick) { val out = HashSet<String>(); fun go(x: String) { app.content.concept[x]?.needs?.forEach { if (out.add(it)) go(it) } }; pick?.let(::go); out }
    val opens = pick?.let { app.content.unlocks[it] }.orEmpty().toSet()
    Column(Modifier.fillMaxSize().background(c.ground).windowInsetsPadding(WindowInsets.safeDrawing)) {
        TopLine("Map", nav::back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Legend()
            app.content.stages.forEachIndexed { i, s ->
                val all = app.content.concepts.filter { it.stage == i }
                if (all.isEmpty()) return@forEachIndexed
                Column(Modifier.padding(Gutter, 14.dp)) {
                    Txt(s.title, Type.head); Label(s.about + ". ${all.count { l.vertex(it) == Vertex.SETTLED }} of ${all.size} settled."); Gap(10.dp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        all.forEach { k ->
                            val v = l.vertex(k); val f = vertexColor(v); val dim = pick != null && k.id != pick && k.id !in needs && k.id !in opens
                            Box(Modifier.background(if (dim) c.ground else f).border(if (k.id == pick) 3.dp else 1.dp, if (k.id == pick) c.ink else if (dim || v == Vertex.UNSEEN) c.line else f).clickable(role = Role.Button) { pick = if (pick == k.id) null else k.id }.heightIn(min = 44.dp).padding(11.dp, 9.dp), Alignment.Center) {
                                Txt((if (k.id in opens) "→ " else "") + k.title, Type.small, if (dim) c.soft else if (v == Vertex.UNSEEN || v == Vertex.FADING && c.dark) c.ink else c.on)
                            }
                        }
                    }
                }
            }
            Gap(24.dp)
        }
        pick?.let { id -> val k = app.content.concept.getValue(id)
            Column(Modifier.fillMaxWidth().background(c.raised).padding(Gutter, 14.dp)) {
                Txt(k.title, Type.head); Label("Rests on ${needs.size} ${if (needs.size == 1) "idea" else "ideas"}. Opens ${opens.size}. ${tierName(k.tier)}."); Gap(10.dp)
                Press("Open", Modifier.fillMaxWidth()) { nav.go("concept/$id") }
            }
        }
    }
}

@Composable
fun ConceptScreen(id: String) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val k = app.content.concept[id]
    if (k == null) { Page("Concept", nav::back) { Empty("Not in this version", "This concept does not exist.", "Go back", nav::back) }; return }
    val l = remember(app.snapshot) { app.learner() }
    val v = l.vertex(k); val know = l.knowledge(id); val kept = l.retention(id); val missing = l.missing(id)
    val target = "concept:$id"
    Page(app.content.stages[k.stage].title, nav::back, { Quiet(if (target in app.bookmarks) "Saved" else "Save", if (target in app.bookmarks) "Remove bookmark" else "Bookmark") { app.bookmark(target) } }) {
        val f = vertexColor(v); val ink = if (v == Vertex.UNSEEN || v == Vertex.FADING && c.dark) c.ink else c.on
        Column(Modifier.fillMaxWidth().background(f).padding(Gutter, 24.dp)) {
            Txt(k.title, Type.poster, ink); Gap(14.dp); Txt(k.claim, Type.head, ink); Gap(16.dp)
            Txt(when (v) { Vertex.UNSEEN -> "Unseen. ${missing.size} ${if (missing.size == 1) "idea comes" else "ideas come"} first."; Vertex.FRONTIER -> if (know.done) "On the frontier. Lesson finished, not yet used alone." else "On the frontier. You have what you need to start."; Vertex.SETTLED -> if (know.placed && !know.done) "Settled by your placement test." else "Settled."; Vertex.FADING -> "Fading. Recall it before it goes." }, Type.small, ink)
        }
        Gap(16.dp)
        if (k.stage == 7) Press(if (know.done) "Read again" else "Read", Modifier.padding(horizontal = Gutter).fillMaxWidth()) { nav.go("lesson/$id") }
        else Press(if (know.done) "Go through the lesson again" else if (app.work("lesson:$id").optInt("at") > 0) "Continue the lesson" else "Start the lesson, ${k.minutes} min", Modifier.padding(horizontal = Gutter).fillMaxWidth()) { nav.go("lesson/$id") }
        if (missing.isNotEmpty()) { Section("Before this"); missing.take(6).forEach { m -> Line(m.title, mark = vertexColor(l.vertex(m))) { nav.go("concept/${m.id}") } }; if (missing.size > 6) Label("and ${missing.size - 6} more on the map", modifier = Modifier.padding(Gutter, 8.dp)) }
        if (know.good + know.bad > 0) { Section("What the evidence says")
            Prose("Mastery **${(know.mastery * 100).toInt()}%**, from quizzes, exercises and problems. Solved alone: **${know.unaided}**." + (kept?.let { " Predicted recall today: **${(it * 100).toInt()}%**." } ?: ""), Modifier.padding(horizontal = Gutter)) }
        val problems = app.content.problems.filter { id in it.concepts }
        if (problems.isNotEmpty()) { Section("Problems that use it"); problems.sortedBy { it.level }.forEach { p -> val s = app.snapshot.solved[p.id]; Line(p.title, levelName(p.level), if (s == null) c.ground else if (s.unseen) c.settled else c.fading) { nav.go("problem/${p.id}") } } }
        val patterns = app.content.patterns.filter { id in it.concepts }
        if (patterns.isNotEmpty()) { Section("In the handbook"); patterns.forEach { p -> Line(p.title, p.whenText) { nav.go("pattern/${p.id}") } } }
        val next = app.content.unlocks[id].orEmpty().mapNotNull { app.content.concept[it] }
        if (next.isNotEmpty()) { Section("This leads to"); next.forEach { n -> Line(n.title, mark = vertexColor(l.vertex(n))) { nav.go("concept/${n.id}") } } }
        NoteBox(target); Gap(40.dp)
    }
}

/** Retrieval first, answer second. Cards from different concepts are mixed on purpose. */
@Composable
fun ReviewScreen() {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Ui.c
    val queue = remember { androidx.compose.runtime.mutableStateListOf<String>().apply { val l = app.learner(); addAll(l.interleaved(l.due().take(30))) } }
    val total = remember { queue.size }
    var done by rememberSaveable { mutableIntStateOf(0) }
    var missed by rememberSaveable { mutableIntStateOf(0) }
    Page("Recall", nav::back, scroll = false) {
        if (queue.isEmpty()) {
            if (total == 0) Empty("Nothing is fading", "Recall questions appear here on the day you are about to forget them. Finish a lesson to add some.", "Go back", nav::back)
            else Empty("Done", "You recalled $done ${if (done == 1) "idea" else "ideas"}" + (if (missed > 0) ", $missed after a second look" else "") + ". Each one now has a longer gap before it returns.", "Finish", nav::back)
            return@Page
        }
        val card = app.content.cardById.getValue(queue.first())
        Cells(total.coerceAtLeast(1), done, done.coerceAtMost(total - 1), Modifier.padding(horizontal = Gutter), label = "$done of $total recalled")
        key(card.id, queue.size, missed) {
            var open by remember { mutableStateOf(false) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Gutter)) {
                Gap(20.dp); Prose(card.q, style = Type.title); Gap(24.dp)
                if (open) { Prose(card.a, style = Type.head.copy(fontWeight = androidx.compose.ui.text.font.FontWeight(500))); Gap(16.dp); Label(app.content.concept[card.concept]?.title.orEmpty()) }
                else Label("Say the answer aloud or in your head before you look. The effort is what works.")
            }
            Column(Modifier.padding(Gutter, 12.dp)) {
                if (!open) Press("Show the answer", Modifier.fillMaxWidth()) { open = true }
                else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Label("How did it go?")
                    Grade.entries.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp)) { row.forEach { g ->
                        val days = remember(card.id, g) { Memory.review(app.snapshot.recall[card.id], g, System.currentTimeMillis() / Learner.DAY).let { (it.due - it.last).toInt() } }
                        Press("${g.label}, ${if (days == 0) "again now" else if (days == 1) "1 day" else "$days days"}", Modifier.weight(1f), if (g == Grade.MISSED) c.raised else c.settled, if (g == Grade.MISSED) c.ink else c.on, small = true) {
                            app.recalled(card.id, g); val id = queue.removeAt(0); if (g == Grade.MISSED) { missed++; queue.add(minOf(3, queue.size), id) } else done++ } } } }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ first launch

/** Probes, easiest first. Passing one settles everything it rests on; failing one rules out what builds on it. */
private val Probes = listOf("loops", "lists", "functions", "dicts-sets", "recursion", "big-o", "stacks", "hash-tables", "two-pointers", "binary-search", "sliding-window", "trees", "heaps", "bfs", "greedy", "dp-recognise", "dijkstra")

@Composable
fun Onboarding() {
    val app = LocalApp.current
    val c = Ui.c
    var page by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(if (page == 0) c.frontier else c.ground).windowInsetsPadding(WindowInsets.safeDrawing)) {
        when (page) {
            0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Gutter)) {
                Gap(28.dp); Halving(); Gap(36.dp)
                Txt("Unseen", Type.poster.copy(fontSize = androidx.compose.ui.unit.TextUnit(64f, androidx.compose.ui.unit.TextUnitType.Sp), lineHeight = androidx.compose.ui.unit.TextUnit(64f, androidx.compose.ui.unit.TextUnitType.Sp)), c.on); Gap(14.dp)
                Txt("In a graph search, a vertex you have not reached yet is called unseen. So is a problem you have never met.", Type.head, c.on); Gap(14.dp)
                Txt("This app teaches you to solve the second kind. You will predict, write real Python, and find out why it works. Everything runs on this phone, with no account and no connection.", Type.body, c.on); Gap(32.dp)
                Press("Start", Modifier.fillMaxWidth(), c.on, c.frontier) { page = 1 }
            }
            1 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Gap(28.dp); Txt("Where do you want to get to?", Type.title, modifier = Modifier.padding(horizontal = Gutter)); Gap(8.dp); Label("You can change this at any time.", modifier = Modifier.padding(horizontal = Gutter)); Gap(16.dp)
                Goal.entries.forEach { g -> Line(g.label, g.about, titleStyle = Type.head) { app.choose(g); page = if (g == Goal.ZERO) 3 else 2 } }
            }
            2 -> Column(Modifier.fillMaxSize().padding(Gutter)) {
                Gap(28.dp); Txt("Shall we find your frontier?", Type.title); Gap(12.dp)
                Prose("Up to seventeen short topics, two questions each. It stops early once it finds where you are. Topics you know are marked settled, so you do not sit through them."); Gap(8.dp)
                Prose("Choose “Guessing” when you are. A lucky answer would skip a lesson you need.", color = c.soft); Gap(28.dp)
                Press("Find it", Modifier.fillMaxWidth()) { page = 4 }; Gap(8.dp); Press("Start from the beginning", Modifier.fillMaxWidth(), null) { page = 3 }
            }
            4 -> Placement { page = 3 }
            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Gutter)) {
                val l = app.learner(); val known = app.content.concepts.count { l.knowledge(it.id).placed }
                Gap(28.dp); Txt(if (known > 0) "$known ideas are already settled." else "Three things to know.", Type.title); Gap(18.dp)
                Prose("**It asks before it tells.** Guessing wrong and then seeing why teaches more than reading the right answer."); Gap(12.dp)
                Prose("**It hides the pattern name.** Practice is mixed and unlabelled, because interviews are. It feels harder, and that is the part that lasts."); Gap(12.dp)
                Prose("**Nothing here counts days.** There are no streaks and no points. Come when you want to. What is fading will be waiting."); Gap(32.dp)
                Press("Show me my first step", Modifier.fillMaxWidth()) { app.finishOnboarding() }
            }
        }
    }
}

/** The mark: sixteen candidates, halved until one is left. */
@Composable
fun Halving() { val c = Ui.c
    Canvas(Modifier.fillMaxWidth().height(110.dp).semantics { contentDescription = "Sixteen cells halved four times until one is left" }) {
        val cell = size.width / 16; val h = 16.dp.toPx(); var lo = 0; var n = 16
        for ((row, side) in listOf(0, 1, 0, 1, 1).withIndex()) { if (row > 0) { n /= 2; lo += side * n }; for (i in lo until lo + n) drawRect(c.on, Offset(i * cell, row * (h + 6.dp.toPx())), Size(cell - 3.dp.toPx(), h)) }
    } }

@Composable
private fun Placement(onDone: () -> Unit) {
    val app = LocalApp.current
    val known = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    val ruled = remember { HashSet<String>() }
    fun ancestors(id: String): Set<String> { val out = HashSet<String>(); fun go(x: String) { app.content.concept[x]?.needs?.forEach { if (out.add(it)) go(it) } }; go(id); return out }
    val probes = remember { Probes.filter { it in app.content.concept } }
    var at by remember { mutableIntStateOf(0) }; var q by remember { mutableIntStateOf(0) }; var good by remember { mutableStateOf(true) }; var answered by remember { mutableStateOf(false) }
    fun finish() { app.placed(known.toSet()); onDone() }
    fun advance() { answered = false
        val id = probes[at]; val questions = app.content.lesson(id).blocks.count { (it.kind == "quiz" || it.kind == "predict") && it.options.isNotEmpty() }.coerceAtMost(2)
        if (good && q + 1 < questions) { q++; return }
        if (good) { known += id; known += ancestors(id) } else ruled += id
        q = 0; good = true
        do at++ while (at < probes.size && (probes[at] in known || ancestors(probes[at]).any { it in ruled }))
        if (at >= probes.size || ruled.size >= 3) finish()
    }
    val id = probes.getOrNull(at) ?: return
    val b = remember(at, q) { app.content.lesson(id).blocks.filter { (it.kind == "quiz" || it.kind == "predict") && it.options.isNotEmpty() }.getOrNull(q) }
    LaunchedEffect(b) { if (b == null) { good = false; advance() } }
    if (b == null) return
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = Gutter, end = 8.dp), verticalAlignment = Alignment.CenterVertically) { Txt(app.content.concept.getValue(id).title, Type.strong, modifier = Modifier.weight(1f)); Quiet("Stop here") { finish() } }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) { key(at, q) {
            Txt(b.title, Type.title, modifier = Modifier.padding(horizontal = Gutter)); Gap(12.dp); if (b.text.isNotEmpty()) { Prose(b.text, Modifier.padding(horizontal = Gutter)); Gap(12.dp) }; if (b.code.isNotEmpty()) { CodeView(b.code); Gap(12.dp) }
            Quiz(b.options, Modifier.padding(horizontal = Gutter), mono = b.kind == "predict") { ok, sure -> good = ok && sure > 0; answered = true } } }
        if (answered) Press("Next", Modifier.fillMaxWidth().padding(Gutter, 10.dp)) { advance() }
        else Press("I do not know this", Modifier.fillMaxWidth().padding(Gutter, 10.dp), null) { good = false; advance() }
    }
}
