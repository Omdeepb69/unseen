package app.unseen.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unseen.learn.PythonSyntax

val Gutter = 20.dp

@Composable
fun Txt(text: String, style: TextStyle = Type.body, color: Color = Ui.c.ink, modifier: Modifier = Modifier, max: Int = Int.MAX_VALUE, align: TextAlign = TextAlign.Unspecified) =
    BasicText(text, modifier, style.copy(color = color, textAlign = align), maxLines = max, overflow = TextOverflow.Ellipsis)

@Composable
fun Heading(text: String, modifier: Modifier = Modifier, style: TextStyle = Type.head, color: Color = Ui.c.ink) = Txt(text, style, color, modifier.semantics { heading() })

@Composable fun Gap(h: Dp = 16.dp) = Spacer(Modifier.height(h))
@Composable fun GapW(w: Dp = 12.dp) = Spacer(Modifier.width(w))
@Composable fun Rule(modifier: Modifier = Modifier) = Box(modifier.fillMaxWidth().height(1.dp).background(Ui.c.line))

/** The one kind of button: a solid block of the state it leads to. Quiet ones are outlined. Pressing one closes the keyboard, so its result is visible. */
@Composable
fun Press(label: String, modifier: Modifier = Modifier, fill: Color? = Ui.c.frontier, ink: Color? = null, enabled: Boolean = true, small: Boolean = false, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val c = Ui.c
    val back by animateColorAsState(when { !enabled -> Color.Transparent; fill == null -> if (down) c.line else Color.Transparent; down -> fill.copy(alpha = 0.75f); else -> fill }, if (Ui.prefs.calm) snap() else tween(90), label = "press")
    Box(
        modifier.defaultMinSize(minHeight = if (small) 48.dp else 56.dp, minWidth = 48.dp).background(back)
            .then(if (fill == null || !enabled) Modifier.border(1.dp, c.line) else Modifier)
            .clickable(source, null, enabled, role = Role.Button) { focus.clearFocus(); onClick() }.padding(horizontal = if (small) 14.dp else 20.dp, vertical = 10.dp),
        Alignment.Center,
    ) { Txt(label, if (small) Type.small.copy(fontWeight = FontWeight(700)) else Type.strong, if (!enabled) c.soft else ink ?: if (fill == null) c.ink else c.on, align = TextAlign.Center) }
}

/** Scrolls its content into view when it first appears or [key] changes: results must never arrive off screen. */
@Composable
fun Arrive(key: Any?, content: @Composable () -> Unit) {
    val spot = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.runtime.LaunchedEffect(key) {
        if (key == null) return@LaunchedEffect
        kotlinx.coroutines.delay(120)   // the keyboard is closing and the layout growing
        spot.bringIntoView(with(density) { androidx.compose.ui.geometry.Rect(0f, 0f, 10f, 260.dp.toPx()) })
    }
    Column(Modifier.bringIntoViewRequester(spot)) { content() }
}

/** A text choice among few. Selected is filled, others are plain words. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Choose(options: List<T>, chosen: T, label: (T) -> String, modifier: Modifier = Modifier, onChoose: (T) -> Unit) {
    val c = Ui.c
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { o ->
            val on = o == chosen
            Box(Modifier.defaultMinSize(minHeight = 48.dp, minWidth = 48.dp).background(if (on) c.ink else c.raised).clickable(role = Role.RadioButton) { onChoose(o) }
                .semantics { selected = on }.padding(horizontal = 14.dp, vertical = 8.dp), Alignment.Center) {
                Txt(label(o), Type.small.copy(fontWeight = FontWeight(if (on) 700 else 500)), if (on) c.ground else c.ink)
            }
        }
    }
}

/** A row that leads somewhere. */
@Composable
fun Line(title: String, sub: String = "", mark: Color? = null, right: String = "", titleStyle: TextStyle = Type.strong, onClick: (() -> Unit)? = null) {
    Column(Modifier.then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = Gutter, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (mark != null) { Box(Modifier.width(10.dp).height(28.dp).background(mark).then(if (mark == Ui.c.ground) Modifier.border(1.dp, Ui.c.line) else Modifier)); GapW(14.dp) }
            Column(Modifier.weight(1f)) {
                Txt(title, titleStyle)
                if (sub.isNotEmpty()) Txt(sub, Type.small, Ui.c.soft)
            }
            if (right.isNotEmpty()) { GapW(); Txt(right, Type.small, Ui.c.soft) }
        }
        Rule(Modifier.padding(start = Gutter))
    }
}

/** Page frame. [top] stays fixed; the rest scrolls. */
@Composable
fun Page(title: String, onBack: (() -> Unit)?, trailing: @Composable () -> Unit = {}, scroll: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Ui.c.ground).windowInsetsPadding(WindowInsets.safeDrawing)) {
        TopLine(title, onBack, trailing)
        Column(Modifier.fillMaxWidth().weight(1f).then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier), content = content)
    }
}

@Composable
fun TopLine(title: String, onBack: (() -> Unit)?, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = if (onBack == null) Gutter else 4.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) Quiet("←", "Back", onBack)
        Txt(title, Type.strong, modifier = Modifier.weight(1f).semantics { heading() }, max = 1)
        trailing()
    }
}

/** A bare tappable word or arrow with a full-size target. */
@Composable
fun Quiet(label: String, say: String = label, onClick: () -> Unit) = Box(
    Modifier.defaultMinSize(48.dp, 48.dp).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = say }.padding(horizontal = 10.dp), Alignment.Center,
) { Txt(label, if (label.length <= 2) Type.head else Type.small.copy(fontWeight = FontWeight(700)), Ui.c.ink) }

@Composable
fun Field(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier, mono: Boolean = false, single: Boolean = false, minHeight: Dp = 52.dp) {
    val c = Ui.c
    BasicTextField(value, onChange, modifier.fillMaxWidth().semantics { contentDescription = hint }, textStyle = (if (mono) Type.code.copy(fontSize = 15.sp) else Type.body).copy(color = c.ink), singleLine = single, cursorBrush = SolidColor(c.frontierInk),
        decorationBox = { inner ->
            Box(Modifier.fillMaxWidth().background(c.raised).heightIn(min = minHeight).padding(14.dp)) { if (value.isEmpty()) Txt(hint, if (mono) Type.code.copy(fontSize = 15.sp) else Type.body, c.soft); inner() }
        })
}

// ------------------------------------------------------------------ prose

private val inline = Regex("""\*\*(.+?)\*\*|`([^`]+)`|\[\[([\w-]+)]]|(?<![\w*])\*([^*\n]+?)\*(?![\w*])""")

@Composable
fun rich(text: String, title: (String) -> String = { it }, onLink: ((String) -> Unit)? = null, base: Color = Ui.c.ink): AnnotatedString {
    val c = Ui.c
    return remember(text, c, base) {
        buildAnnotatedString {
            var at = 0
            for (m in inline.findAll(text)) {
                append(text.substring(at, m.range.first))
                val (bold, code, link, italic) = m.destructured
                when {
                    bold.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight(700))) { append(bold.replace("`", "")) }
                    code.isNotEmpty() -> withStyle(SpanStyle(fontFamily = Mono, fontSize = 0.94.em(), background = if (base == c.on) Color.Transparent else c.raised, fontWeight = FontWeight(if (base == c.on) 700 else 500))) { append(code) }
                    link.isNotEmpty() -> if (onLink != null) withLink(LinkAnnotation.Clickable(link, TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline, fontWeight = FontWeight(600)))) { onLink(link) }) { append(title(link)) }
                        else withStyle(SpanStyle(fontWeight = FontWeight(600))) { append(title(link)) }
                    else -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(italic) }
                }
                at = m.range.last + 1
            }
            append(text.substring(at))
        }
    }
}

private fun Double.em() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Em)

private sealed class Piece { class Para(val t: String) : Piece(); class Item(val mark: String, val t: String) : Piece(); class Code(val lang: String, val t: String) : Piece() }

private fun pieces(text: String): List<Piece> {
    val out = ArrayList<Piece>()
    val para = StringBuilder()
    fun flush() { if (para.isNotBlank()) out += Piece.Para(para.toString().trim()); para.clear() }
    val lines = text.lines()
    var i = 0
    while (i < lines.size) {
        val l = lines[i]
        val item = Regex("""^\s*([-*]|\d+\.) (.*)""").find(l)
        when {
            l.startsWith("```") -> { flush(); val b = StringBuilder(); val lang = l.drop(3).trim(); i++; while (i < lines.size && !lines[i].startsWith("```")) { b.append(lines[i]).append('\n'); i++ }; out += Piece.Code(lang, b.toString().trimEnd('\n')) }
            item != null -> { flush(); var t = item.groupValues[2]; while (i + 1 < lines.size && lines[i + 1].startsWith("  ") && !Regex("""^\s*([-*]|\d+\.) """).containsMatchIn(lines[i + 1])) { i++; t += " " + lines[i].trim() }; out += Piece.Item(item.groupValues[1].let { if (it == "-" || it == "*") "–" else it }, t) }
            l.isBlank() -> flush()
            else -> para.append(if (para.isEmpty()) "" else " ").append(l.trim())
        }
        i++
    }
    flush()
    return out
}

/** Renders the authoring subset of Markdown. */
@Composable
fun Prose(text: String, modifier: Modifier = Modifier, style: TextStyle = Type.body, color: Color = Ui.c.ink) {
    val nav = LocalNav.current
    val app = LocalApp.current
    val parts = remember(text) { pieces(text) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (p in parts) when (p) {
            is Piece.Para -> BasicText(rich(p.t, { app.content.concept[it]?.title ?: it }, { nav.go("concept/$it") }, color), style = style.copy(color = color))
            is Piece.Item -> Row {
                Txt(p.mark, style, if (color == Ui.c.ink) Ui.c.soft else color, Modifier.width(if (p.mark.length > 1) 28.dp else 20.dp))
                BasicText(rich(p.t, { app.content.concept[it]?.title ?: it }, { nav.go("concept/$it") }, color), style = style.copy(color = color))
            }
            is Piece.Code -> CodeView(p.t, python = p.lang == "python")
        }
    }
}

@Composable
fun highlighted(code: String, python: Boolean = true): AnnotatedString {
    val c = Ui.c
    val theme = CodeThemes[Ui.prefs.codeTheme.coerceIn(CodeThemes.indices)]
    return remember(code, python, c.dark, theme) {
        AnnotatedString(code, PythonSyntax.scan(code, python).mapNotNull { s ->
            (if (c.dark) theme.dark else theme.light)[s.token]?.let { AnnotatedString.Range(SpanStyle(color = it, fontWeight = if (s.token == app.unseen.learn.Token.KEYWORD || s.token == app.unseen.learn.Token.NAME_DEF) FontWeight(600) else null), s.start, s.end) }
        })
    }
}

/** Read-only code. Scrolls sideways rather than wrapping, unless the learner prefers wrapping. */
@Composable
fun CodeView(code: String, modifier: Modifier = Modifier, python: Boolean = true, size: Int = Ui.prefs.codeSize, numbers: Boolean = false) {
    val c = Ui.c
    Row(modifier.fillMaxWidth().background(c.code).padding(vertical = 12.dp)) {
        val style = Type.code.copy(color = c.ink, fontSize = size.sp, lineHeight = (size * 1.5f).sp)
        if (numbers) BasicText((1..code.lines().size).joinToString("\n"), Modifier.padding(start = 12.dp), style.copy(color = c.soft, textAlign = TextAlign.End))
        SelectionContainer(Modifier.weight(1f)) {
            BasicText(highlighted(code, python), (if (Ui.prefs.wrap) Modifier else Modifier.horizontalScroll(rememberScrollState())).padding(horizontal = 14.dp), style, softWrap = Ui.prefs.wrap)
        }
    }
}

/** The recurring figure of the app: a run of cells, each unseen, on the frontier, or settled. */
@Composable
fun Cells(total: Int, settled: Int, at: Int, modifier: Modifier = Modifier, height: Dp = 6.dp, done: Color = Ui.c.settled, rest: Color = Ui.c.line, now: Color = Ui.c.frontier, label: String = "Step ${at + 1} of $total") {
    Row(modifier.fillMaxWidth().height(height).semantics { contentDescription = label }, Arrangement.spacedBy(2.dp)) {
        repeat(total) { i -> Box(Modifier.weight(1f).fillMaxSize().background(when { i == at -> now; i < settled -> done; else -> rest })) }
    }
}

@Composable
fun Label(text: String, color: Color = Ui.c.soft, modifier: Modifier = Modifier) = Txt(text, Type.small, color, modifier)

@Composable
fun Section(title: String, modifier: Modifier = Modifier, pad: PaddingValues = PaddingValues(start = Gutter, end = Gutter, top = 28.dp, bottom = 10.dp)) = Heading(title, modifier.padding(pad))

@Composable
fun Empty(title: String, text: String, action: String? = null, onAction: () -> Unit = {}) = Column(Modifier.fillMaxWidth().padding(Gutter, 40.dp)) {
    Txt(title, Type.title); Gap(10.dp); Txt(text, Type.body, Ui.c.soft)
    if (action != null) { Gap(24.dp); Press(action, onClick = onAction) }
}

fun levelName(l: Int) = listOf("Not measured yet", "First steps", "Easy interview", "Medium interview", "Hard interview", "Expert").getOrElse(l) { "Level $l" }
fun tierName(t: String) = when (t) { "core" -> "Essential"; "interview" -> "Interview"; "cs" -> "General computer science"; else -> "Competitive programming" }
fun clock(seconds: Int) = "%d:%02d".format(seconds / 60, seconds % 60)
fun ago(t: Long): String { val d = ((System.currentTimeMillis() - t) / 86_400_000).toInt(); return if (d <= 0) "today" else if (d == 1) "yesterday" else if (d < 30) "$d days ago" else "${d / 30} months ago" }
