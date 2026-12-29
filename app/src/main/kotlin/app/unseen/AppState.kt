package app.unseen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.unseen.data.Content
import app.unseen.data.ProblemInfo
import app.unseen.data.Round
import app.unseen.data.Store
import app.unseen.learn.Answer
import app.unseen.learn.Attempt
import app.unseen.learn.Goal
import app.unseen.learn.Grade
import app.unseen.learn.Learner
import app.unseen.learn.Memory
import app.unseen.learn.Snapshot
import app.unseen.learn.Solved
import app.unseen.runtime.PythonEngine
import kotlinx.coroutines.CoroutineScope
import org.json.JSONObject

enum class ThemeChoice(val label: String) { SYSTEM("Follow device"), DARK("Dark"), LIGHT("Light") }
data class Prefs(val theme: ThemeChoice, val codeSize: Int, val codeTheme: Int, val showPatterns: Boolean, val calm: Boolean, val wrap: Boolean)

/** The single source of truth the screens read. Every change goes to the store first, then to the snapshot. */
class AppState(val content: Content, val store: Store, val python: PythonEngine, private val scope: CoroutineScope) {
    fun warmPython() = python.warmUp(scope)

    var onboarded by mutableStateOf(store.setting("onboarded") == "1"); private set
    var goal by mutableStateOf(runCatching { Goal.valueOf(store.setting("goal") ?: "ZERO") }.getOrDefault(Goal.ZERO)); private set
    var snapshot: Snapshot by mutableStateOf(store.snapshot(goal)); private set
    var bookmarks by mutableStateOf(store.bookmarks()); private set
    var prefs by mutableStateOf(loadPrefs()); private set

    fun learner() = Learner(content, snapshot)

    private fun loadPrefs() = Prefs(
        runCatching { ThemeChoice.valueOf(store.setting("theme")!!) }.getOrDefault(ThemeChoice.SYSTEM), store.setting("codeSize")?.toIntOrNull() ?: 14,
        store.setting("codeTheme")?.toIntOrNull() ?: 0, store.setting("showPatterns") == "1", store.setting("calm") == "1", store.setting("wrap") == "1")

    fun update(p: Prefs) {
        store.set("theme", p.theme.name); store.set("codeSize", "${p.codeSize}"); store.set("codeTheme", "${p.codeTheme}")
        store.set("showPatterns", if (p.showPatterns) "1" else "0"); store.set("calm", if (p.calm) "1" else "0"); store.set("wrap", if (p.wrap) "1" else "0")
        prefs = p
    }

    fun choose(g: Goal) { store.set("goal", g.name); goal = g; snapshot = snapshot.copy(goal = g) }
    fun finishOnboarding() { store.set("onboarded", "1"); onboarded = true }

    private fun evidence(id: String, outcome: Double, weight: Double, alone: Boolean = false, done: Boolean = false) {
        if (id !in content.concept) return
        val k = (snapshot.knowledge[id] ?: app.unseen.learn.Knowledge()).add(outcome, weight, System.currentTimeMillis(), alone).let { if (done) it.copy(done = true) else it }
        store.save(id, k)
        snapshot = snapshot.copy(knowledge = snapshot.knowledge + (id to k))
    }

    /** A quiz, prediction or recognition answer. [sure]: 0 guessing, 1 fairly sure, 2 certain. */
    fun answered(concept: String, ok: Boolean, sure: Int, weight: Double = 0.5) {
        val a = Answer(concept, ok, sure, System.currentTimeMillis())
        store.answer(a)
        snapshot = snapshot.copy(answers = listOf(a) + snapshot.answers)
        evidence(concept, if (ok) (if (sure == 0) 0.6 else 1.0) else 0.0, weight)
    }

    fun exercised(concept: String, ok: Boolean, helped: Boolean, scaffolded: Boolean) =
        evidence(concept, if (!ok) 0.0 else if (helped) 0.5 else 1.0, if (ok) (if (scaffolded) 0.8 else 1.5) else 0.25)

    fun placed(ids: Collection<String>) = ids.forEach { id ->
        val k = (snapshot.knowledge[id] ?: app.unseen.learn.Knowledge()).copy(placed = true, at = System.currentTimeMillis())
        store.save(id, k); snapshot = snapshot.copy(knowledge = snapshot.knowledge + (id to k))
    }

    /** Finishing a lesson starts its recall cards. They first come due tomorrow. */
    fun finishedLesson(id: String) {
        evidence(id, 1.0, 0.6, done = true)
        val today = System.currentTimeMillis() / Learner.DAY
        val fresh = content.cardsOf[id].orEmpty().filter { it.id !in snapshot.recall }.associate { it.id to Memory.review(null, Grade.HARD, today) }
        fresh.forEach { (c, r) -> store.save(c, r) }
        snapshot = snapshot.copy(recall = snapshot.recall + fresh)
    }

    fun recalled(card: String, grade: Grade) {
        val r = Memory.review(snapshot.recall[card], grade, System.currentTimeMillis() / Learner.DAY)
        store.save(card, r)
        snapshot = snapshot.copy(recall = snapshot.recall + (card to r))
        content.cardById[card]?.let { evidence(it.concept, if (grade == Grade.MISSED) 0.0 else if (grade == Grade.HARD) 0.6 else 1.0, 0.4) }
    }

    /** Records a full submission. Returns true if this is the first time the problem was solved. */
    fun submitted(p: ProblemInfo, verdict: String, seconds: Int, hints: Int, saw: Boolean, habit: String, tag: String, code: String, ms: Double): Boolean {
        val now = System.currentTimeMillis()
        val a = Attempt(p.id, now, verdict, seconds, hints, saw, habit, tag)
        store.attempt(a, code, ms)
        val tries = snapshot.attempts.count { it.problem == p.id } + 1
        snapshot = snapshot.copy(attempts = (snapshot.attempts + a).takeLast(400))
        val first = verdict == "accepted" && p.id !in snapshot.solved
        if (first) {
            val s = Solved(now, hints, saw, seconds, tries)
            store.solved(p.id, s)
            snapshot = snapshot.copy(solved = snapshot.solved + (p.id to s))
            val outcome = if (saw) 0.3 else (1 - 0.18 * hints).coerceAtLeast(0.35)
            p.concepts.forEachIndexed { i, c -> evidence(c, outcome, (1.2 + 0.5 * p.level) * if (i == 0) 1.0 else 0.6, alone = s.unseen) }
        } else if (verdict != "accepted" && tries <= 4) {
            evidence(p.concepts.first(), if (verdict == "slow") 0.4 else 0.0, 0.35)
        }
        return first
    }

    fun bookmark(target: String) { store.bookmark(target, target !in bookmarks); bookmarks = store.bookmarks() }
    fun finishedRound(r: Round) = store.round(r)

    fun work(id: String): JSONObject = store.work(id)

    fun reload() {
        onboarded = store.setting("onboarded") == "1"
        goal = runCatching { Goal.valueOf(store.setting("goal") ?: "ZERO") }.getOrDefault(Goal.ZERO)
        snapshot = store.snapshot(goal); bookmarks = store.bookmarks(); prefs = loadPrefs()
    }
}
