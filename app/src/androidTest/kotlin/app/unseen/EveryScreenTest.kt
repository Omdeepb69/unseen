package app.unseen

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import app.unseen.labs.DpModels
import app.unseen.ui.Door
import app.unseen.ui.LabList
import app.unseen.ui.Styles
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Opens every reachable screen with the real bundled content. A crash or a "Nothing here" page fails. */
class EveryScreenTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val state get() = (rule.activity.application as UnseenApp).state
    @Before fun ready() { rule.runOnUiThread { if (!state.onboarded) state.finishOnboarding() } }

    private fun visit(routes: List<String>) {
        rule.mainClock.autoAdvance = false
        for (r in routes) {
            rule.runOnUiThread { Door.route.value = r }
            repeat(4) { rule.mainClock.advanceTimeByFrame() }
            rule.onRoot().assertExists()
            for (bad in listOf("Nothing here", "Not in this version", "No such lab", "No such round")) assertTrue("$r shows '$bad'", rule.onAllNodesWithText(bad).fetchSemanticsNodes().isEmpty())
        }
    }

    @Test fun places() = visit(listOf("now", "map", "solve", "bench", "book", "you", "review", "search", "interview", "progress", "notes", "saved", "settings", "about", "code/Test") +
        LabList.map { "lab/${it.id}" } + listOf("recognise", "complexity", "debug", "break", "review", "explain").map { "round/$it" } + Styles.map { "round/mock-${it.id}" })
    @Test fun concepts() = visit(state.content.concepts.map { "concept/${it.id}" })
    @Test fun lessons() = visit(state.content.concepts.map { "lesson/${it.id}" })
    @Test fun problems() = visit(state.content.problems.map { "problem/${it.id}" })
    @Test fun patterns() = visit(state.content.patterns.map { "pattern/${it.id}" })

    /** Every block of every lesson parses and has what its kind needs. */
    @Test fun everyBlockIsComplete() { for (c in state.content.concepts) for (b in state.content.lesson(c.id).blocks) when (b.kind) {
        "quiz" -> assertTrue("${c.id}: ${b.title}", b.options.count { it.ok } == 1); "fill", "fix", "write", "optimise" -> assertTrue("${c.id}: ${b.title}", b.tests.isNotEmpty() && b.solution.isNotEmpty())
        "run", "watch", "predict" -> assertTrue(b.code.isNotEmpty()); "lab" -> assertTrue("${c.id}: ${b.title}", LabList.any { it.id == b.title }); else -> assertTrue(b.text.isNotEmpty() || b.lines.isNotEmpty()) } }
}
