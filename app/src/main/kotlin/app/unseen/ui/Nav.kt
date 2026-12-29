package app.unseen.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.unseen.AppState

val LocalApp = compositionLocalOf<AppState> { error("no app") }
val LocalNav = compositionLocalOf<Nav> { error("no nav") }

/** Lets tests and debug builds open a screen by path. Release builds never set it. */
object Door { val route = androidx.compose.runtime.mutableStateOf<String?>(null) }

/** A plain back stack of paths such as "problem/calm-stretch". */
class Nav(initial: List<String>) {
    val stack = mutableStateListOf<String>().apply { addAll(initial) }
    val top get() = stack.last()
    fun go(path: String) { if (path != top) stack += path }
    fun swap(path: String) { stack[stack.lastIndex] = path }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun tab(path: String) { stack.clear(); if (path != "now") stack += "now"; stack += path }
}

private val Tabs = listOf("now" to "Now", "solve" to "Solve", "bench" to "Bench", "book" to "Book", "you" to "You")

@Composable
fun Root(app: AppState) {
    val nav = rememberSaveable(saver = listSaver({ it.stack.toList() }, { Nav(it) })) { Nav(listOf("now")) }
    CompositionLocalProvider(LocalApp provides app, LocalNav provides nav) {
        if (!app.onboarded) { Onboarding(); return@CompositionLocalProvider }
        BackHandler(nav.stack.size > 1) { nav.back() }
        androidx.compose.runtime.LaunchedEffect(Door.route.value) { Door.route.value?.let { nav.tab("now"); if (it != "now") nav.go(it); Door.route.value = null } }
        val holder = rememberSaveableStateHolder()
        Column(Modifier.fillMaxSize().background(Ui.c.ground)) {
            Box(Modifier.weight(1f)) { holder.SaveableStateProvider("${nav.stack.size}/${nav.top}") { Screen(nav.top) } }
            if (Tabs.any { it.first == nav.top }) TabBar(nav)
        }
    }
}

/** Words, not icons. The current place is a solid block. */
@Composable
private fun TabBar(nav: Nav) {
    val c = Ui.c
    Column(Modifier.background(c.ground).windowInsetsPadding(WindowInsets.navigationBars)) {
        Rule()
        Row(Modifier.fillMaxWidth().height(58.dp), Arrangement.Start) {
            Tabs.forEach { (path, name) ->
                val on = nav.top == path
                Box(Modifier.weight(1f).fillMaxHeight().background(if (on) c.ink else c.ground).clickable(role = Role.Tab) { if (!on) nav.tab(path) }.semantics { selected = on }, Alignment.Center) {
                    Txt(name, Type.small.copy(fontWeight = FontWeight(if (on) 800 else 500)), if (on) c.ground else c.ink)
                }
            }
        }
    }
}

@Composable
private fun Screen(path: String) {
    val kind = path.substringBefore('/')
    val id = path.substringAfter('/', "")
    val nav = LocalNav.current
    when (kind) {
        "now" -> Now()
        "map" -> MapScreen()
        "solve" -> Solve()
        "bench" -> Bench()
        "book" -> Book()
        "you" -> You()
        "concept" -> ConceptScreen(id)
        "lesson" -> LessonScreen(id)
        "review" -> ReviewScreen()
        "problem" -> ProblemScreen(id.substringBefore('?'), blind = path.endsWith("?blind"))
        "pattern" -> PatternScreen(id)
        "search" -> SearchScreen()
        "code" -> Playground(id)
        "lab" -> LabScreen(id)
        "round" -> RoundScreen(id)
        "interview" -> InterviewScreen()
        "progress" -> ProgressScreen()
        "notes" -> NotesScreen()
        "saved" -> SavedScreen()
        "settings" -> SettingsScreen()
        "about" -> AboutScreen()
        else -> Page("Not found", nav::back) { Empty("Nothing here", "This link points to something that is not in this version.", "Go back", nav::back) }
    }
}
