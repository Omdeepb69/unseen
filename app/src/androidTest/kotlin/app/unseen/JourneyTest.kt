package app.unseen

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import app.unseen.data.Store
import app.unseen.learn.Vertex
import app.unseen.ui.Door
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** What a learner actually does, driven through the real interface, interpreter and database. */
@OptIn(ExperimentalTestApi::class)
class JourneyTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val state get() = (rule.activity.application as UnseenApp).state
    @Before fun fresh() { rule.runOnUiThread { state.store.erase(); state.reload() } }
    private fun go(route: String) { rule.runOnUiThread { if (!state.onboarded) state.finishOnboarding(); Door.route.value = route }; rule.waitForIdle() }
    private fun tap(text: String) = button(text).let { n -> runCatching { n.performScrollTo() }; n.performClick(); rule.waitForIdle() }
    private fun button(text: String): SemanticsNodeInteraction = rule.onNode(hasText(text) and hasClickAction())
    private fun await(text: String, ms: Long = 30_000) = rule.waitUntil(ms) { rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty() }

    @Test fun firstLaunchToFirstLesson() {
        tap("Start"); tap("Start from nothing"); tap("Show me my first step")
        assertTrue(state.onboarded); await("What an algorithm is"); tap("Begin"); await("Continue"); tap("Continue"); await("Back")
    }

    /** Works through the placement test. [right] answers correctly and with certainty; otherwise picks a wrong option. */
    private fun place(right: Boolean): Int {
        tap("Start"); tap("Get ready for interviews"); tap("Find it"); var asked = 0
        val plain = { t: String -> t.replace(Regex("""\*\*(.+?)\*\*|`([^`]+)`|(?<![\w*])\*([^*\n]+?)\*(?![\w*])""")) { m -> m.groupValues.drop(1).first { it.isNotEmpty() } }.trim() }
        val quizzes = state.content.concepts.flatMap { c -> state.content.lesson(c.id).blocks.filter { it.options.isNotEmpty() } }.groupBy { it.title }
        while (rule.onAllNodesWithText("I do not know this").fetchSemanticsNodes().isNotEmpty() && asked < 40) {
            fun texts(m: androidx.compose.ui.test.SemanticsMatcher) = rule.onAllNodes(m).fetchSemanticsNodes().flatMap { n -> n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.map { it.text } }
            val all = texts(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text)).toSet(); val buttons = texts(hasClickAction()).toSet()
            val block = quizzes.filterKeys { it in all }.values.flatten().first { b -> b.options.all { o -> plain(o.text) in buttons || o.text.trim('`') in buttons } }
            val option = block.options.first { it.ok == right }.let { o -> true to (if (plain(o.text) in buttons) plain(o.text) else o.text.trim('`')) }
            tap(option.second); tap("Certain"); tap("Next"); asked++
        }
        tap("Show me my first step"); return asked
    }

    @Test fun placementSkipsWhatYouKnow() {
        val asked = place(true); assertTrue("asked $asked", asked in 10..34)
        val l = state.learner(); for (c in listOf("loops", "binary-search", "heaps", "dijkstra")) assertEquals(c, Vertex.SETTLED, l.vertex(state.content.concept.getValue(c)))
        assertEquals("contest topics are never assumed", Vertex.SETTLED != Vertex.FRONTIER, l.vertex(state.content.concept.getValue("fft")) != Vertex.SETTLED); assertTrue(l.plan().isNotEmpty()); assertNotNull(l.problemFor())
    }

    @Test fun placementStopsEarlyAndAssumesNothingWhenYouMiss() {
        val asked = place(false); assertTrue("asked $asked", asked <= 6); assertTrue(state.snapshot.knowledge.none { it.value.placed }); assertEquals("algorithms", state.learner().nextLessons().first().id)
    }

    @Test fun reviewBringsMissedCardsBack() {
        rule.runOnUiThread { state.placed(listOf("lists")); val now = System.currentTimeMillis() / app.unseen.learn.Learner.DAY; for (c in state.content.cardsOf.getValue("lists").take(2)) state.store.save(c.id, app.unseen.learn.Recall(1.0, 5.0, now - 9, now - 8, 1, 0)); state.reload() }
        go("review"); tap("Show the answer"); rule.onNode(hasText("Missed it", substring = true) and hasClickAction()).performClick(); tap("Show the answer"); rule.onNode(hasText("Knew it", substring = true) and hasClickAction()).performClick()
        await("Show the answer"); tap("Show the answer"); rule.onNode(hasText("Knew it", substring = true) and hasClickAction()).performClick(); await("after a second look"); assertTrue(state.learner().due().isEmpty())
    }

    @Test fun solvingUnseenCountsEverywhere() {
        go("problem/calm-stretch"); tap("Code")
        val editor = rule.onNodeWithContentDescription("Code editor")
        editor.performTextReplacement("def calm_stretch(temps, limit):\n    return 1\n" + "# a long program\n".repeat(60)); tap("Submit"); await("Wrong answer")
        rule.waitUntil(4000) { runCatching { rule.onNode(hasText("Wrong answer")).assertIsDisplayed() }.isSuccess }   // not hidden by the keyboard or the fold
        assertEquals(1, state.snapshot.attempts.size); assertTrue(state.snapshot.solved.isEmpty())
        editor.performTextReplacement(state.content.problem("calm-stretch").brute.code); tap("Submit"); await("Correct, but too slow", 45_000)
        assertTrue("slow must not count as solved", state.snapshot.solved.isEmpty())
        editor.performTextReplacement(state.content.problem("calm-stretch").optimal.code); tap("Submit"); await("Solved unseen.", 45_000)
        val s = state.snapshot.solved.getValue("calm-stretch"); assertTrue(s.unseen); assertEquals(3, s.attempts)
        assertEquals(1, state.snapshot.knowledge.getValue("sliding-window").unaided)
        assertEquals(1, Store(rule.activity).let { d -> d.snapshot(state.goal).solved.size.also { d.close() } })
        tap("Compare solutions"); await("Why it is correct"); go("now"); await("problem solved unseen")
    }

    @Test fun hintsMakeItAssisted() {
        go("problem/calm-stretch"); tap("Think"); tap("Take a hint"); await("Hint 1 of"); tap("Code")
        rule.onNodeWithContentDescription("Code editor").performTextReplacement(state.content.problem("calm-stretch").optimal.code); tap("Submit"); await("Solved.", 45_000)
        assertFalse(state.snapshot.solved.getValue("calm-stretch").unseen)
    }

    @Test fun failingCaseOpensInTheDebugger() {
        go("problem/calm-stretch"); tap("Code"); rule.onNodeWithContentDescription("Code editor").performTextReplacement(state.content.problem("calm-stretch").bug!!.code)
        tap("Submit"); await("Wrong answer"); tap("Step through this case"); await("1 of ", 20_000); tap("Step"); await("2 of ")
    }

    @Test fun editorHelpsWhileTyping() {
        go("code/Typing"); val e = rule.onNodeWithContentDescription("Code editor")
        for (k in listOf("d", "e", "f", " ", "f", "(", "x", ")", ":", "\n", "r", "e", "t", "u", "r", "n", " ", "x", "\n", "p")) e.performTextInput(k)
        rule.waitForIdle(); e.assert(hasText("def f(x):\n    return x\np"))
    }

    @Test fun lessonFinishStartsMemoryButDoesNotSettle() {
        rule.runOnUiThread { state.placed(state.learner().missing("heaps").map { it.id }) }
        go("lesson/heaps"); val n = state.content.lesson("heaps").blocks.size
        repeat(n) { val skip = rule.onAllNodesWithText("Skip for now").fetchSemanticsNodes().isNotEmpty(); tap(if (skip) "Skip for now" else "Continue") }
        await("Solve one now", 5000); assertTrue(state.snapshot.knowledge.getValue("heaps").done)
        assertEquals(state.content.cardsOf.getValue("heaps").size, state.snapshot.recall.size); assertEquals(Vertex.FRONTIER, state.learner().vertex(state.content.concept.getValue("heaps")))
    }

    @Test fun jumpingAheadExplainsWhyNoProblemIsOffered() {
        go("lesson/fenwick"); repeat(state.content.lesson("fenwick").blocks.size) { tap(if (rule.onAllNodesWithText("Skip for now").fetchSemanticsNodes().isNotEmpty()) "Skip for now" else "Continue") }
        await("also rest on ideas", 5000)
    }

    @Test fun stopEndsAProgram() {
        go("code/Loop"); rule.onNodeWithContentDescription("Code editor").performTextReplacement("while True:\n    pass\n"); tap("Run"); await("Stop", 10_000); tap("Stop"); await("Stopped.")
        rule.onNodeWithContentDescription("Code editor").performTextReplacement("print('back')"); tap("Run"); await("back", 20_000)
    }
}
