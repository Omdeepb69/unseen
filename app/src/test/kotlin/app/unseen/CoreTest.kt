package app.unseen

import app.unseen.data.Content
import app.unseen.learn.*
import org.junit.Assert.*
import org.junit.Test

class CoreTest {
    private val index = """{"stages":[{"title":"S0","about":""},{"title":"S1","about":""}],"concepts":[
        {"id":"a","title":"A","claim":"x","stage":0,"order":0,"tier":"core","needs":[]},
        {"id":"b","title":"B","claim":"x","stage":0,"order":1,"tier":"core","needs":["a"]},
        {"id":"c","title":"C","claim":"x","stage":1,"order":0,"tier":"contest","needs":["a","b"]}],
        "problems":[${listOf("p1" to "a", "p2" to "a", "p3" to "b", "p4" to "b").joinToString { (p, c) ->
        """{"id":"$p","title":"$p","level":${if (p == "p4") 3 else 1},"tier":"core","minutes":10,"concepts":["$c"],"lookalikes":[],"tell":"","transfer":false,"stage":0,"bug":true,"bugtag":"off-by-one"}""" }}]}"""
    private val content = Content { when (it) { "index.json" -> index
        "cards.json" -> """[{"id":"a#0","c":"a","q":"q","a":"a"},{"id":"a#1","c":"a","q":"q","a":"a"},{"id":"b#0","c":"b","q":"q","a":"a"}]"""
        "search.json" -> """[{"k":"concept","id":"a","t":"Binary search","x":"half boundary"},{"k":"problem","id":"p1","t":"Lost keys","x":"binary tree"}]"""
        else -> "[]" } }
    private val day = Learner.DAY.toLong()
    private val now = 20_000 * day
    private val empty = Snapshot(emptyMap(), emptyMap(), emptyList(), emptyMap(), Goal.INTERVIEW)
    private fun learner(s: Snapshot) = Learner(content, s, now)

    // Reference values computed with the published FSRS-6 formulas (py-fsrs), see tools/fsrs_reference.py
    @Test fun fsrsMatchesReference() {
        val first = Memory.review(null, Grade.GOOD, 0.0)
        assertEquals(2.3065, first.stability, 1e-6); assertEquals(2.118103970459016, first.difficulty, 1e-6); assertEquals(2.0, first.due, 0.0)
        assertEquals(0.9, Memory.chance(first, 2.3065), 1e-9)
        val second = Memory.review(first, Grade.GOOD, 2.0)
        assertEquals(REF_GOOD, second.stability, 1e-6)
        val lapse = Memory.review(second, Grade.MISSED, 12.0)
        assertEquals(REF_LAPSE, lapse.stability, 1e-6); assertEquals(1, lapse.lapses); assertEquals(12.0, lapse.due, 0.0)
    }

    @Test fun recallFallsAndIntervalsGrow() {
        var r = Memory.review(null, Grade.GOOD, 0.0); var gap = 0.0
        repeat(5) { val next = Memory.review(r, Grade.GOOD, r.due); assertTrue(next.due - next.last > gap); gap = next.due - next.last; r = next }
        assertTrue(Memory.chance(r, r.last + 1) > Memory.chance(r, r.last + 30))
    }

    @Test fun frontierFollowsPrerequisites() {
        val l = learner(empty)
        assertEquals(listOf(Vertex.FRONTIER, Vertex.UNSEEN, Vertex.UNSEEN), content.concepts.map(l::vertex))
        assertEquals(listOf("a", "b"), l.missing("c").map { it.id })
        val placed = learner(empty.copy(knowledge = mapOf("a" to Knowledge(placed = true))))
        assertEquals(Vertex.SETTLED, placed.vertex(content.concept.getValue("a"))); assertEquals("b", placed.nextLessons().first().id)
    }

    @Test fun aLessonAloneDoesNotSettleAConcept() {
        val read = Knowledge().add(1.0, 0.6, now).copy(done = true)
        assertEquals(Vertex.FRONTIER, learner(empty.copy(knowledge = mapOf("a" to read))).vertex(content.concept.getValue("a")))
        val drilled = Knowledge(done = true, good = 8.0)
        assertEquals("exercises alone must not settle it", Vertex.FRONTIER, learner(empty.copy(knowledge = mapOf("a" to drilled))).vertex(content.concept.getValue("a")))
        val used = read.add(1.0, 1.7, now, alone = true)
        assertEquals(Vertex.SETTLED, learner(empty.copy(knowledge = mapOf("a" to used))).vertex(content.concept.getValue("a")))
        val old = Memory.review(null, Grade.HARD, 19_000.0)
        assertEquals(Vertex.FADING, learner(empty.copy(knowledge = mapOf("a" to used), recall = mapOf("a#0" to old))).vertex(content.concept.getValue("a")))
    }

    @Test fun contestTopicsStayOutOfInterviewPlans() {
        val k = mapOf("a" to Knowledge(placed = true), "b" to Knowledge(placed = true))
        assertTrue(learner(empty.copy(knowledge = k)).nextLessons().isEmpty())
        assertEquals("c", learner(empty.copy(knowledge = k, goal = Goal.DEEP)).nextLessons().first().id)
    }

    private fun fail(p: String, habit: String, tag: String = "") = Attempt(p, now, "error", 60, 0, false, habit, tag)

    @Test fun weaknessNeedsDifferentProblems() {
        assertTrue(learner(empty.copy(attempts = List(5) { fail("p1", "bounds") })).weaknesses().isEmpty())
        val w = learner(empty.copy(attempts = listOf(fail("p1", "bounds"), fail("p3", "bounds")))).weaknesses().single()
        assertEquals("bounds", w.habit.key); assertEquals(2, w.count)
        val plan = learner(empty.copy(knowledge = mapOf("a" to Knowledge(placed = true), "b" to Knowledge(placed = true)), attempts = listOf(fail("p1", "bounds"), fail("p3", "bounds")))).plan()
        assertTrue(plan.first() is Step.Repair)
    }

    @Test fun planAlwaysExplainsItself() { val p = learner(empty).plan(); assertTrue(p.first() is Step.Learn); assertTrue(p.all { it.why.isNotBlank() }) }

    @Test fun workingLevelIgnoresAssistedSolves() {
        fun solved(h: Int) = Solved(now, h, false, 60, 1)
        assertEquals(0, learner(empty.copy(solved = mapOf("p1" to solved(3), "p2" to solved(2), "p3" to solved(1)))).workingLevel())
        assertEquals(1, learner(empty.copy(solved = mapOf("p1" to solved(0), "p2" to solved(0), "p3" to solved(1)))).workingLevel())
    }

    @Test fun aFinishedLessonOffersItsProblemAtOnce() { val l = learner(empty); assertNull(l.problemFor()); assertEquals("a", l.problemFor("a")!!.concepts.single()) }

    @Test fun reviewIsInterleaved() = assertEquals(listOf("a#0", "b#0", "a#1"), learner(empty).interleaved(listOf("a#0", "a#1", "b#0")))

    @Test fun searchRanksTitlesFirst() {
        assertEquals(listOf("a", "p1"), content.search("binary").map { it.id }); assertEquals(listOf("a"), content.search("bin bound").map { it.id }); assertTrue(content.search("  ").isEmpty())
    }

    @Test fun editorIndents() {
        assertEquals("\n    ", PythonSyntax.newline("def f():", 8)); assertEquals("\n", PythonSyntax.newline("def f():\n    return 1", 21)); assertEquals("\n        ", PythonSyntax.newline("    if x:  # why", 16))
        assertEquals(4, PythonSyntax.backspace("        ", 8)); assertEquals(2, PythonSyntax.backspace("      ", 6)); assertEquals(1, PythonSyntax.backspace("ab", 2))
    }

    @Test fun stripKeysFollowTypingRules() {
        val e = app.unseen.ui.EditorState("f"); e.key("("); assertEquals("f()", e.text); e.insert("x"); e.key(")"); assertEquals("f(x)", e.text); e.key(":"); e.insert("\n"); assertEquals("f(x):\n", e.text)
        e.undo(); assertEquals("f(x):", e.text); e.redo(); assertEquals("f(x):\n", e.text); e.key("\""); e.key("]"); assertEquals("f(x):\n\"]", e.text)
    }

    @Test fun bracketsIgnoreStrings() { assertEquals(1 to 6, PythonSyntax.bracketPair("f(\")\",x)".replace(",x", "a"), 2)); assertNull(PythonSyntax.bracketPair("(", 1)) }

    @Test fun debuggerTellsPositionsFromDistances() {
        assertEquals(mapOf("a" to setOf("right")), app.unseen.ui.indexNames("a[right]\na[right - k]"))
        assertEquals(setOf("mid"), app.unseen.ui.indexNames("a[mid - 1]")["a"]); assertEquals(setOf("i", "j"), app.unseen.ui.indexNames("g[i]\ng[j]\ng[i + j]")["g"])
    }

    @Test fun scannerSurvivesBrokenCode() {
        for (s in listOf("\"", "'''abc", "def", "x = '\\", "@", "f\"{a", "# only")) PythonSyntax.scan(s)
        val t = PythonSyntax.scan("def f(n): return 'if'  # x"); assertEquals(listOf(Token.KEYWORD, Token.NAME_DEF, Token.KEYWORD, Token.STRING, Token.COMMENT), t.map { it.token })
    }

    private companion object { const val REF_GOOD = 10.964332335820698; const val REF_LAPSE = 1.5221381549648938 }
}
