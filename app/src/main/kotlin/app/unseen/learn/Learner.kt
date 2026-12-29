package app.unseen.learn

import app.unseen.data.Concept
import app.unseen.data.Content
import app.unseen.data.ProblemInfo
import kotlin.math.roundToInt

/** Evidence about one concept. [good] and [bad] are weighted, fading counts of successes and failures. */
data class Knowledge(val done: Boolean = false, val placed: Boolean = false, val good: Double = 0.0, val bad: Double = 0.0, val unaided: Int = 0, val at: Long = 0) {
    /** 0 to 1. Stays low until there is both success and enough evidence. */
    val mastery get() = good / (good + bad + 1.2)
    fun add(outcome: Double, weight: Double, now: Long, alone: Boolean = false) =
        copy(good = good * KEEP + weight * outcome, bad = bad * KEEP + weight * (1 - outcome), unaided = unaided + if (alone) 1 else 0, at = now)
    companion object { private const val KEEP = 0.93 }
}

/** One submission or judged exercise. */
data class Attempt(val problem: String, val at: Long, val verdict: String, val seconds: Int, val hints: Int, val sawSolution: Boolean, val habit: String, val tag: String)

data class Solved(val at: Long, val hints: Int, val sawSolution: Boolean, val seconds: Int, val attempts: Int) {
    /** Solved on the learner's own reasoning. This is the number the whole app is about. */
    val unseen get() = hints == 0 && !sawSolution
}

enum class Vertex { UNSEEN, FRONTIER, SETTLED, FADING }

data class Snapshot(
    val knowledge: Map<String, Knowledge>, val recall: Map<String, Recall>, val attempts: List<Attempt>,
    val solved: Map<String, Solved>, val goal: Goal, val answers: List<Answer> = emptyList(),
)

data class Answer(val concept: String, val ok: Boolean, val sure: Int, val at: Long)

enum class Goal(val label: String, val about: String) {
    ZERO("Start from nothing", "I have never programmed, or not for long."),
    INTERVIEW("Get ready for interviews", "I can write Python. Take me through what interviews ask."),
    DEEP("Learn all of it", "Interviews, general computer science and contest algorithms."),
}

sealed class Step(val title: String, val why: String, val minutes: Int) {
    class Learn(val concept: Concept, why: String) : Step(concept.title, why, concept.minutes)
    class Solve(val problem: ProblemInfo, why: String, val blind: Boolean) : Step(problem.title, why, problem.minutes)
    class Review(val count: Int, why: String) : Step(if (count == 1) "One idea is fading" else "$count ideas are fading", why, (count * 0.4).roundToInt().coerceIn(1, 12))
    class Repair(val weakness: Weakness, val problem: ProblemInfo?, why: String) : Step(weakness.habit.title, why, 10)
}

/** A recurring kind of mistake, with the evidence for it. */
class Weakness(val habit: Habit, val count: Int, val outOf: Int, val concept: String?)

class Habit(val key: String, val title: String, val advice: String, val concept: String, val lab: String?, val bugTags: List<String>)

/**
 * The learner model: deterministic, local and explainable. It walks the concept graph the way a graph
 * search does. Every suggestion carries the reason it was made.
 */
class Learner(private val content: Content, private val s: Snapshot, private val now: Long = System.currentTimeMillis()) {
    private val today = now / DAY

    fun knowledge(id: String) = s.knowledge[id] ?: Knowledge()
    private fun known(id: String) = knowledge(id).let { it.done || it.placed }

    /** Average predicted recall over a concept's reviewed cards, or null before any review. */
    fun retention(id: String): Double? {
        val r = content.cardsOf[id].orEmpty().mapNotNull { s.recall[it.id] }
        return if (r.isEmpty()) null else r.sumOf { Memory.chance(it, today) } / r.size
    }

    fun vertex(c: Concept): Vertex {
        val k = knowledge(c.id)
        // Lesson exercises are scaffolded. Where a fitting problem exists, one unaided solve is required too.
        val used = k.unaided > 0 || c.id !in content.practised
        if (k.placed || k.done && used && k.mastery >= SETTLED) return if ((retention(c.id) ?: 1.0) < FADING) Vertex.FADING else Vertex.SETTLED
        return if (k.done || c.needs.all { it !in content.concept || known(it) }) Vertex.FRONTIER else Vertex.UNSEEN
    }

    fun inScope(c: Concept) = when (s.goal) {
        Goal.DEEP -> true
        else -> c.tier == "core" || c.tier == "interview"
    }

    /** Everything a concept rests on that the learner has not met, nearest prerequisite last. */
    fun missing(id: String): List<Concept> {
        val out = LinkedHashSet<String>()
        fun visit(x: String) { for (n in content.concept[x]?.needs.orEmpty()) if (!known(n) && n in content.concept && n !in out) { visit(n); out += n } }
        visit(id)
        return out.mapNotNull { content.concept[it] }
    }

    fun due(): List<String> = s.recall.filter { it.value.due <= today }.entries
        .sortedBy { Memory.chance(it.value, today) }.map { it.key }.filter { it in content.cardById }

    /** Mixed order: neighbours come from different concepts whenever possible. */
    fun interleaved(ids: List<String>): List<String> {
        val queues = ids.groupBy { content.cardById[it]?.concept }.values.map { ArrayDeque(it) }.toMutableList()
        val out = ArrayList<String>()
        while (queues.isNotEmpty()) {
            queues.forEach { out += it.removeFirst() }
            queues.removeAll { it.isEmpty() }
        }
        return out
    }

    fun nextLessons(): List<Concept> = content.concepts.filter { inScope(it) && it.stage < 7 && !known(it.id) && it.needs.all { n -> n !in content.concept || known(n) } }
        .sortedWith(compareBy({ it.stage }, { it.order }))

    /** The highest level at which the learner has solved most of at least three problems alone. */
    fun workingLevel(): Int = (1..5).lastOrNull { level ->
        val done = s.solved.filter { (content.problem[it.key]?.level ?: 0) >= level }.values
        done.size >= 3 && done.count { it.unseen } >= done.size * 0.6
    } ?: 0

    /** A problem that fits: concepts met, level near the edge of ability, weakest concept first. */
    /** With a [concept], that concept counts as met: this is asked at the very end of its lesson. */
    fun problemFor(concept: String? = null, transferOnly: Boolean = false, exclude: Set<String> = emptySet()): ProblemInfo? {
        val edge = (workingLevel() + 1).coerceIn(1, 5)
        val recent = s.attempts.takeLast(3).map { it.problem }.toSet()
        return content.problems.filter { p ->
            p.id !in s.solved && p.id !in exclude && p.concepts.all { known(it) || it == concept || it !in content.concept } &&
                (concept == null || concept in p.concepts) && (!transferOnly || p.transfer)
        }.minByOrNull { p ->
            val gap = p.level - edge
            val fit = if (gap > 0) gap * 1.6 else -gap * 0.7
            val weak = p.concepts.minOf { knowledge(it).mastery }
            fit + weak * 1.5 + (if (p.id in recent) 1.0 else 0.0) + p.concepts.size * 0.05
        }
    }

    fun weaknesses(): List<Weakness> {
        val failures = s.attempts.filter { it.verdict != "accepted" }.takeLast(24)
        if (failures.isEmpty()) return emptyList()
        return failures.flatMap { f -> setOf(f.habit, f.tag, if (f.verdict == "slow" || f.verdict == "timeout") "slow" else "").mapNotNull { HABITS[it] }.map { it to f } }
            .groupBy({ it.first }, { it.second })
            // Repeated on different problems, not the same bug submitted five times.
            .filter { (_, fs) -> fs.map { it.problem }.distinct().size >= 2 }
            .map { (h, fs) ->
                val where = fs.flatMap { content.problem[it.problem]?.concepts.orEmpty().take(1) }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
                Weakness(h, fs.map { it.problem }.distinct().size, failures.map { it.problem }.distinct().size, where)
            }.sortedByDescending { it.count }
    }

    /** What to do now: the first item is the recommendation, the rest are honest alternatives. */
    fun plan(): List<Step> {
        val out = ArrayList<Step>()
        val due = due()
        val lesson = nextLessons().firstOrNull()
        val review = if (due.isEmpty()) null else Step.Review(due.size, due.mapNotNull { content.concept[content.cardById[it]?.concept]?.title }.distinct().let { t ->
            val lowest = Memory.chance(s.recall.getValue(due[0]), today)
            "${t.take(2).joinToString(" and ")}${if (t.size > 2) " and ${t.size - 2} more" else ""}. Your chance of recalling the weakest is about ${(lowest * 100).roundToInt()}%."
        })
        val repair = weaknesses().firstOrNull()?.takeIf { it.count >= 2 && it.habit.key !in recentlyRepaired() }?.let { w ->
            val drill = content.problems.filter { it.hasBug && it.id !in s.solved && it.concepts.all { c -> known(c) || c !in content.concept } }
                .sortedBy { p -> (if (p.bugTag in w.habit.bugTags) 0 else 3) + (if (w.concept in p.concepts) 0 else 2) + p.level }.firstOrNull()
            Step.Repair(w, drill, "This was behind failures on ${w.count} of your last ${w.outOf} unsolved attempts.")
        }
        // A finished lesson without independent practice is not knowledge yet.
        val owed = content.concepts.filter { knowledge(it.id).done && knowledge(it.id).unaided == 0 }.mapNotNull { c -> problemFor(c.id)?.let { c to it } }
        val practice = owed.minByOrNull { knowledge(it.first.id).at }?.let { (_, p) ->
            Step.Solve(p, "You finished a lesson this depends on and have not yet used it alone. The app will not say which one.", true)
        } ?: problemFor()?.let { Step.Solve(it, "Level ${it.level}, at the edge of what you solve unaided.", true) }
        val solves = s.solved.size
        val transfer = if (solves >= 4 && solves % 5 == 4) problemFor(transferOnly = true)?.let {
            Step.Solve(it, "A disguised one. It uses an idea you know in a setting you have not met.", true)
        } else null
        val new = lesson?.let { c ->
            val n = content.unlocks[c.id].orEmpty().size
            Step.Learn(c, if (c.needs.isEmpty()) "The first step. Nothing is assumed." else
                "Builds on ${c.needs.mapNotNull { content.concept[it]?.title }.take(2).joinToString(" and ")}." + if (n > 1) " Opens $n more." else "")
        }
        if (review != null && due.size >= 6) out += review
        if (repair != null) out += repair
        if (transfer != null) out += transfer
        // Alternate: at most two lessons may wait for practice before practice comes first.
        if (owed.size >= 2 && practice != null) { out += practice; new?.let { out += it } } else { new?.let { out += it }; practice?.let { out += it } }
        if (review != null && review !in out) out += review
        return out.take(4)
    }

    private fun recentlyRepaired() = s.attempts.takeLast(3).filter { it.verdict == "accepted" }.map { it.habit }.toSet()

    /** Confidence against results: how often "sure" was right. */
    fun calibration(): List<Triple<Int, Int, Int>> = (0..2).map { level ->
        val a = s.answers.filter { it.sure == level }
        Triple(level, a.count { it.ok }, a.size)
    }

    companion object {
        const val DAY = 86_400_000.0
        const val SETTLED = 0.55
        const val FADING = 0.8

        val HABITS: Map<String, Habit> = listOf(
            Habit("bounds", "Stepping past the end", "Before you index, say the largest value the index can take and compare it with len − 1.", "lists", "binary-search", listOf("off-by-one")),
            Habit("empty", "Forgetting empty input", "Make the empty case the first test you run by hand, before any code.", "words-to-steps", null, listOf("empty-input")),
            Habit("single", "Missing the one-element case", "Try your loop on a single item. Does the body run at all, and is the starting answer right?", "words-to-steps", null, listOf("wrong-init", "empty-input")),
            Habit("duplicates", "Assuming values are distinct", "Ask whether values can repeat. Then check every < for whether it should be ≤.", "frequency", null, listOf("overcounting", "off-by-one")),
            Habit("all-equal", "Assuming values differ", "Run the case where every value is the same.", "sort-patterns", null, listOf("overcounting", "off-by-one")),
            Habit("negatives", "Assuming values are positive", "A best answer that starts at 0 is wrong when everything is negative. Start from the first item or −∞.", "dp-1d", null, listOf("wrong-init")),
            Habit("boundary", "Off by one at a boundary", "Write down what lo and hi mean in words, including whether each end is included. Then check each update keeps that meaning.", "binary-search", "binary-search", listOf("off-by-one")),
            Habit("slow", "Correct, but too slow", "Read the largest n first. Decide the running time you can afford before choosing an approach.", "constraints", "growth", listOf("slow")),
            Habit("termination", "Loops that never end", "Name the quantity that shrinks on every pass. If you cannot, the loop may not stop.", "invariants", "binary-search", listOf("off-by-one")),
            Habit("base-case", "Recursion without a floor", "Write the base case first, then check every recursive call moves closer to it.", "recursion", "recursion", listOf("wrong-init", "missing-base-case")),
            Habit("null-node", "Following a missing node", "Before .next or .left, ask which line guarantees that the node exists.", "linked-lists", "memory", listOf("wrong-order", "null-node")),
            Habit("missing-key", "Reading a key that is not there", "Use get, a Counter or a defaultdict when a key may be absent.", "dicts-sets", "hash", listOf("wrong-init")),
            Habit("large", "Right on small inputs only", "Compare with a brute force on medium inputs and find the first size where they part.", "constraints", "growth", listOf("overflow")),
            Habit("random", "Passing the examples, failing elsewhere", "Do not stop at the given examples. Write a brute force and compare the two on small random inputs.", "debugging", null, listOf("stale-state", "wrong-order")),
        ).associateBy { it.key }
    }
}
