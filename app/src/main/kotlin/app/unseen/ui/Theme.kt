package app.unseen.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.unseen.Prefs
import app.unseen.R
import app.unseen.ThemeChoice
import app.unseen.learn.Token

/**
 * Colour means state, the same state everywhere: a concept on the map, a bar in the sorting lab, a
 * vertex in the graph lab, a cell of a binary search.
 *
 *   ground     unseen, or ruled out
 *   frontier   being worked on now
 *   settled    known for certain
 *   wrong      contradicts the claim
 *
 * The dark ground is eigengrau, the grey people report seeing in complete darkness.
 */
class Palette(
    val dark: Boolean, val ground: Color, val raised: Color, val line: Color, val ink: Color, val soft: Color,
    val frontier: Color, val frontierInk: Color, val settled: Color, val settledInk: Color, val wrong: Color, val wrongInk: Color,
    val fading: Color, val code: Color, val on: Color = Color(0xFF16161D),
)

val Dark = Palette(true, Color(0xFF16161D), Color(0xFF22222D), Color(0xFF3B3B50), Color(0xFFF2F1F8), Color(0xFFAFAEC2),
    Color(0xFFFFB627), Color(0xFFFFB627), Color(0xFF9ED8E6), Color(0xFF9ED8E6), Color(0xFFFF7A66), Color(0xFFFF8A78), Color(0xFF567581), Color(0xFF0F0F15))
val Light = Palette(false, Color(0xFFE6E6EE), Color(0xFFF5F5FA), Color(0xFFBFBFD0), Color(0xFF16161D), Color(0xFF52526A),
    Color(0xFFFFB627), Color(0xFF7A4E00), Color(0xFF8FD0E0), Color(0xFF0E5B70), Color(0xFFFF8A78), Color(0xFFA82413), Color(0xFFB9CCD3), Color(0xFFF9F9FD))

private val LocalPalette = staticCompositionLocalOf { Dark }
private val LocalPrefs = staticCompositionLocalOf<Prefs> { error("no prefs") }

@OptIn(ExperimentalTextApi::class)
private fun family(res: Int) = FontFamily(listOf(400, 500, 600, 700, 800).map {
    Font(res, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it)))
})

/** Atkinson Hyperlegible, drawn by the Braille Institute so that 1, l and I or 0 and O cannot be confused. That matters in code too. */
val Hyper = family(R.font.hyper)
val Mono = family(R.font.hyper_mono)

object Type {
    val poster = TextStyle(fontFamily = Hyper, fontWeight = FontWeight(800), fontSize = 44.sp, lineHeight = 44.sp, letterSpacing = (-0.03).em)
    val title = TextStyle(fontFamily = Hyper, fontWeight = FontWeight(800), fontSize = 30.sp, lineHeight = 32.sp, letterSpacing = (-0.02).em)
    val head = TextStyle(fontFamily = Hyper, fontWeight = FontWeight(700), fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.01).em)
    val body = TextStyle(fontFamily = Hyper, fontWeight = FontWeight(400), fontSize = 17.sp, lineHeight = 25.sp)
    val strong = body.copy(fontWeight = FontWeight(700))
    val small = TextStyle(fontFamily = Hyper, fontWeight = FontWeight(500), fontSize = 14.sp, lineHeight = 19.sp)
    val code = TextStyle(fontFamily = Mono, fontWeight = FontWeight(400), fontSize = 14.sp, lineHeight = 21.sp)
}

object Ui {
    val c: Palette @Composable @ReadOnlyComposable get() = LocalPalette.current
    val prefs: Prefs @Composable @ReadOnlyComposable get() = LocalPrefs.current
}

@Composable
fun UnseenTheme(prefs: Prefs, content: @Composable () -> Unit) {
    val dark = when (prefs.theme) { ThemeChoice.SYSTEM -> isSystemInDarkTheme(); ThemeChoice.DARK -> true; ThemeChoice.LIGHT -> false }
    CompositionLocalProvider(LocalPalette provides if (dark) Dark else Light, LocalPrefs provides prefs, content = content)
}

class CodeTheme(val name: String, val dark: Map<Token, Color>, val light: Map<Token, Color>)

private fun colours(k: Long, b: Long, s: Long, n: Long, c: Long, d: Long, o: Long) = mapOf(Token.KEYWORD to Color(k), Token.BUILTIN to Color(b), Token.STRING to Color(s),
    Token.NUMBER to Color(n), Token.COMMENT to Color(c), Token.NAME_DEF to Color(d), Token.OPERATOR to Color(o), Token.DECORATOR to Color(b))

val CodeThemes = listOf(
    CodeTheme("Dusk", colours(0xFFFFB627, 0xFF9ED8E6, 0xFFB8E0A0, 0xFFF3A6C8, 0xFF8B8AA3, 0xFFFFFFFF, 0xFFC9C7E0), colours(0xFF8A4B00, 0xFF0E5B70, 0xFF2F6B1E, 0xFF9B2360, 0xFF6A6A82, 0xFF16161D, 0xFF45455C)),
    CodeTheme("Quiet", colours(0xFFFFFFFF, 0xFFD6D5E6, 0xFF9ED8E6, 0xFF9ED8E6, 0xFF7E7D95, 0xFFFFFFFF, 0xFFAFAEC2), colours(0xFF000000, 0xFF33334A, 0xFF0E5B70, 0xFF0E5B70, 0xFF6A6A82, 0xFF000000, 0xFF52526A)),
    CodeTheme("Contrast", colours(0xFFFFD166, 0xFF7FE7FF, 0xFFA8FF9E, 0xFFFFB3D9, 0xFFB9B8CC, 0xFFFFFFFF, 0xFFFFFFFF), colours(0xFF6B2C00, 0xFF003F54, 0xFF0F4A00, 0xFF780040, 0xFF45455C, 0xFF000000, 0xFF000000)),
)
