package app.unseen.data

import android.content.res.AssetManager
import org.json.JSONArray
import org.json.JSONObject

/** The bundled curriculum. The index is small and always in memory; lessons and problems load on demand. */
class Stage(val title: String, val about: String)

data class Concept(
    val id: String, val title: String, val claim: String, val stage: Int, val order: Int,
    val tier: String, val minutes: Int, val needs: List<String>, val cards: Int,
)

data class ProblemInfo(
    val id: String, val title: String, val level: Int, val tier: String, val minutes: Int, val concepts: List<String>,
    val lookalikes: List<String>, val tell: String, val transfer: Boolean, val stage: Int, val hasBug: Boolean, val bugTag: String,
)

class Option(val text: String, val ok: Boolean, val why: String)

class Block(
    val kind: String, val title: String, val text: String, val code: String, val options: List<Option>, val answer: String,
    val lines: List<String>, val extra: List<String>, val check: String, val tests: String, val solution: String,
    val hints: List<String>, val stdin: String,
)

class Lesson(val id: String, val blocks: List<Block>)
class Card(val id: String, val concept: String, val q: String, val a: String)
class Approach(val code: String, val text: String, val time: String, val space: String, val tag: String, val fails: String)
class Example(val input: String, val output: String, val why: String)
class CoachStep(val q: String, val text: String, val options: List<Option>)

class Problem(
    val info: ProblemInfo, val kind: String, val args: List<String>, val starter: String, val statement: String,
    val constraints: List<String>, val examples: List<Example>, val hints: List<String>, val coach: List<CoachStep>,
    val brute: Approach, val optimal: Approach, val idiomatic: Approach?, val correctness: String, val wrong: List<String>,
    val followups: List<Pair<String, String>>, val edges: List<String>, val bug: Approach?, val tests: String, val related: List<String>,
)

class Pattern(
    val id: String, val title: String, val group: String, val whenText: String, val concepts: List<String>, val tier: String,
    val time: String, val space: String, val signals: List<String>, val reasoning: String, val invariant: String,
    val python: String, val java: String, val cpp: String, val variations: List<String>, val mistakes: List<String>,
    val edges: List<String>, val fails: List<String>,
)

class Hit(val kind: String, val id: String, val title: String)

fun JSONArray.strings() = List(length()) { getString(it) }
fun <T> JSONArray.objects(f: (JSONObject) -> T) = List(length()) { f(getJSONObject(it)) }
fun JSONObject.text(k: String) = if (isNull(k)) "" else optString(k)
private fun JSONObject.list(k: String) = optJSONArray(k)?.strings() ?: emptyList()
private fun JSONObject.options() = optJSONArray("options")?.objects { Option(it.getString("text"), it.getBoolean("ok"), it.text("why")) } ?: emptyList()

private fun approach(o: JSONObject) = Approach(o.getString("code"), o.text("text"), o.text("time"), o.text("space"), o.text("tag"), o.text("fails"))

class Content(private val open: (String) -> String) {
    val stages: List<Stage>
    val concepts: List<Concept>
    val problems: List<ProblemInfo>
    val concept: Map<String, Concept>
    val problem: Map<String, ProblemInfo>
    /** Which concepts become reachable once this one is known. */
    val unlocks: Map<String, List<String>>

    init {
        val index = JSONObject(open("index.json"))
        stages = index.getJSONArray("stages").objects { Stage(it.getString("title"), it.getString("about")) }
        concepts = index.getJSONArray("concepts").objects {
            Concept(it.getString("id"), it.getString("title"), it.text("claim"), it.getInt("stage"), it.getInt("order"),
                it.getString("tier"), it.optInt("minutes", 15), it.list("needs"), it.optInt("cards"))
        }.filter { it.claim.isNotEmpty() }
        problems = index.getJSONArray("problems").objects {
            ProblemInfo(it.getString("id"), it.getString("title"), it.getInt("level"), it.getString("tier"), it.getInt("minutes"), it.list("concepts"),
                it.list("lookalikes"), it.text("tell"), it.getBoolean("transfer"), it.getInt("stage"), it.getBoolean("bug"), it.text("bugtag"))
        }
        concept = concepts.associateBy { it.id }
        problem = problems.associateBy { it.id }
        unlocks = concepts.flatMap { c -> c.needs.map { it to c.id } }.groupBy({ it.first }, { it.second })
    }

    /** Concepts with at least one problem an ordinary learner can be asked to solve. */
    val practised: Set<String> = problems.filter { it.level <= 3 }.flatMap { it.concepts }.toSet()

    val cards: List<Card> by lazy {
        val a = JSONArray(open("cards.json"))
        a.objects { Card(it.getString("id"), it.getString("c"), it.getString("q"), it.getString("a")) }
    }
    val cardsOf: Map<String, List<Card>> by lazy { cards.groupBy { it.concept } }
    val cardById: Map<String, Card> by lazy { cards.associateBy { it.id } }

    val patterns: List<Pattern> by lazy {
        JSONArray(open("handbook.json")).objects {
            Pattern(it.getString("id"), it.getString("title"), it.getString("group"), it.getString("when"), it.list("concepts"), it.getString("tier"),
                it.getString("time"), it.getString("space"), it.list("signals"), it.getString("reasoning"), it.getString("invariant"),
                it.getString("python"), it.getString("java"), it.getString("cpp"), it.list("variations"), it.list("mistakes"), it.list("edges"), it.list("fails"))
        }
    }

    fun lesson(id: String): Lesson {
        val o = JSONObject(open("concepts/$id.json"))
        return Lesson(id, o.getJSONArray("blocks").objects {
            Block(it.getString("kind"), it.text("title"), it.text("text"), it.text("code"), it.options(), it.text("answer"), it.list("lines"),
                it.list("extra"), it.text("check"), it.text("tests"), it.text("solution"), it.list("hints"), it.text("stdin"))
        })
    }

    fun problem(id: String): Problem {
        val o = JSONObject(open("problems/$id.json"))
        return Problem(
            problem.getValue(id), o.getString("kind"), o.list("args"), o.getString("starter"), o.getString("statement"), o.list("constraints"),
            o.getJSONArray("examples").objects { Example(it.getString("in"), it.getString("out"), it.text("why")) }, o.list("hints"),
            o.getJSONArray("coach").objects { CoachStep(it.getString("q"), it.text("text"), it.options()) },
            approach(o.getJSONObject("brute")), approach(o.getJSONObject("optimal")), o.optJSONObject("idiomatic")?.let(::approach),
            o.getString("correctness"), o.list("wrong"), o.getJSONArray("followups").objects { it.getString("q") to it.getString("a") },
            o.list("edges"), o.optJSONObject("bug")?.let(::approach), o.getString("tests"), o.list("related"))
    }

    private class Entry(val kind: String, val id: String, val title: String, val words: List<String>)
    private val entries by lazy { JSONArray(open("search.json")).objects { Entry(it.getString("k"), it.getString("id"), it.getString("t"), it.getString("x").split(" ")) } }

    /** Every query word must match the start of some word; title matches rank first. */
    fun search(query: String): List<Hit> {
        val terms = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        return entries.mapNotNull { e ->
            val title = e.title.lowercase()
            var score = 0
            for (t in terms) {
                score += when {
                    title.startsWith(t) || title.contains(" $t") -> 12
                    t in e.words -> 4
                    e.words.any { it.startsWith(t) } -> 2
                    else -> return@mapNotNull null
                }
            }
            if (title == query.trim().lowercase()) score += 50
            if (e.kind == "pattern") score += 1
            Hit(e.kind, e.id, e.title) to score
        }.sortedByDescending { it.second }.take(40).map { it.first }
    }

    companion object {
        fun from(assets: AssetManager) = Content { path -> assets.open("content/$path").bufferedReader().use { it.readText() } }
    }
}
