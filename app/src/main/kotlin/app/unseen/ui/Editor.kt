package app.unseen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unseen.learn.PythonSyntax
import app.unseen.learn.Token
import kotlinx.coroutines.delay
import org.json.JSONObject

/** Text, cursor and history of one open file. */
class EditorState(text: String) {
    var value by mutableStateOf(TextFieldValue(text, TextRange(text.length))); private set
    val text get() = value.text
    private val undo = ArrayDeque<TextFieldValue>()
    private val redo = ArrayDeque<TextFieldValue>()
    var canUndo by mutableStateOf(false); private set
    var canRedo by mutableStateOf(false); private set
    private var lastEdit = 0L

    private fun push(now: Long = System.currentTimeMillis(), always: Boolean = false) {
        if (always || now - lastEdit > 700 || undo.isEmpty()) { undo.addLast(value); if (undo.size > 200) undo.removeFirst() }
        lastEdit = now; redo.clear(); canUndo = true; canRedo = false
    }

    fun undo() { val v = undo.removeLastOrNull() ?: return; redo.addLast(value); value = v; lastEdit = 0; canUndo = undo.isNotEmpty(); canRedo = true }
    fun redo() { val v = redo.removeLastOrNull() ?: return; undo.addLast(value); value = v; canRedo = redo.isNotEmpty(); canUndo = true }
    fun replaceAll(text: String) { if (text != this.text) { push(always = true); value = TextFieldValue(text, TextRange(text.length)) } }

    /** Applies a keyboard edit, adding indentation, bracket closing and smart backspace. */
    fun edit(new: TextFieldValue) {
        val old = value
        if (new.text == old.text) { value = new; return }
        push(always = new.text.length - old.text.length !in -1..1)
        val at = new.selection.start
        val typed = if (new.text.length == old.text.length - (old.selection.max - old.selection.min) + 1 && at > 0 && new.selection.collapsed) new.text[at - 1] else null
        val erased = old.selection.collapsed && new.text.length == old.text.length - 1 && at == old.selection.start - 1
        value = when {
            typed == '\n' -> {
                val insert = PythonSyntax.newline(new.text.removeRange(at - 1, at), at - 1)
                splice(new.text, at - 1, at, insert)
            }
            typed != null && typed in ")]}\"'" && old.selection.collapsed && old.text.getOrNull(old.selection.start) == typed ->
                TextFieldValue(old.text, TextRange(old.selection.start + 1))
            typed != null && typed in "([{" && (new.text.getOrNull(at)?.let { it.isWhitespace() || it in ")]},:" } ?: true) ->
                TextFieldValue(new.text.substring(0, at) + ")]}"["([{".indexOf(typed)] + new.text.substring(at), TextRange(at))
            erased && old.text[at] in "([{" && old.text.getOrNull(at + 1) == ")]}"["([{".indexOf(old.text[at])] ->
                TextFieldValue(new.text.removeRange(at, at + 1), TextRange(at))
            erased && old.text[at] == ' ' -> { val n = PythonSyntax.backspace(old.text, old.selection.start); splice(old.text, old.selection.start - n, old.selection.start, "") }
            else -> new
        }
    }

    private fun splice(s: String, from: Int, to: Int, insert: String) = TextFieldValue(s.substring(0, from) + insert + s.substring(to), TextRange(from + insert.length))

    fun insert(s: String) { push(always = true); value = splice(text, value.selection.min, value.selection.max, s) }
    fun key(k: String) {
        when (k) {
            "(", "[", "{", ")", "]", "}", "\"" -> edit(splice(text, value.selection.min, value.selection.max, k))   // same rules as typing
            else -> insert(k)
        }
    }

    /** Indents or unindents every selected line. */
    fun indent(out: Boolean) {
        val s = text; val sel = value.selection
        if (!out && sel.collapsed) { val col = sel.start - (s.lastIndexOf('\n', sel.start - 1) + 1); insert(" ".repeat(4 - col % 4)); return }
        push(always = true)
        val from = s.lastIndexOf('\n', sel.min - 1) + 1
        val to = s.indexOf('\n', sel.max).let { if (it < 0) s.length else it }
        val block = s.substring(from, to).lines().joinToString("\n") { if (out) it.removePrefix(" ".repeat(it.takeWhile { c -> c == ' ' }.length.coerceAtMost(4))) else "    $it" }
        value = TextFieldValue(s.substring(0, from) + block + s.substring(to), if (sel.collapsed) TextRange((sel.start + block.length - (to - from)).coerceAtLeast(from)) else TextRange(from, from + block.length))
    }

    fun move(by: Int) { val p = ((if (by < 0) value.selection.min else value.selection.max) + by).coerceIn(0, text.length); value = value.copy(selection = TextRange(p)) }
    fun complete(prefix: String, name: String) { val at = value.selection.start; push(always = true); value = splice(text, at - prefix.length, at, name) }
    val before get() = text.substring(text.lastIndexOf('\n', value.selection.start - 1) + 1, value.selection.start)
}

/** The code surface: gutter with error marks, highlighting, bracket pairs. Scrolls both ways. */
@Composable
fun CodeEditor(state: EditorState, modifier: Modifier = Modifier, errorLine: Int? = null, minLines: Int = 10, scroll: Boolean = true, onRun: (() -> Unit)? = null) {
    val c = Ui.c
    val size = Ui.prefs.codeSize
    val style = Type.code.copy(color = c.ink, fontSize = size.sp, lineHeight = (size * 1.55f).sp)
    val theme = CodeThemes[Ui.prefs.codeTheme.coerceIn(CodeThemes.indices)].let { if (c.dark) it.dark else it.light }
    val lines = state.text.count { it == '\n' } + 1
    val cursorLine = state.text.substring(0, state.value.selection.start.coerceAtMost(state.text.length)).count { it == '\n' } + 1
    Row((if (scroll) modifier.verticalScroll(rememberScrollState()) else modifier).fillMaxWidth().background(c.code).padding(vertical = 12.dp)) {
        BasicText(remember(lines, errorLine, cursorLine, c) {
            androidx.compose.ui.text.buildAnnotatedString {
                for (i in 1..maxOf(lines, minLines)) {
                    if (i > 1) append("\n")
                    if (i > lines) continue
                    val span = when (i) { errorLine -> SpanStyle(color = c.on, background = c.wrong, fontWeight = FontWeight(700)); cursorLine -> SpanStyle(color = c.ink); else -> SpanStyle(color = c.soft) }
                    pushStyle(span); append("$i"); pop()
                }
            }
        }, Modifier.width((14 + 9 * maxOf(2, "$lines".length) * size / 14).dp).padding(end = 6.dp), style.copy(textAlign = TextAlign.End))
        val selection = state.value.selection
        BasicTextField(
            state.value, state::edit,
            Modifier.weight(1f).then(if (Ui.prefs.wrap) Modifier else Modifier.horizontalScroll(rememberScrollState())).padding(start = 8.dp, end = 40.dp)
                .semantics { contentDescription = "Code editor" }
                .onPreviewKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when {
                        e.key == Key.Tab -> { state.indent(e.isShiftPressed); true }
                        e.isCtrlPressed && e.key == Key.Enter && onRun != null -> { onRun(); true }
                        e.isCtrlPressed && e.key == Key.Z -> { if (e.isShiftPressed) state.redo() else state.undo(); true }
                        e.isCtrlPressed && e.key == Key.Y -> { state.redo(); true }
                        else -> false
                    }
                },
            textStyle = style, cursorBrush = SolidColor(c.frontierInk), minLines = minLines,
            // The password layout is the only one every keyboard keeps its hands off: no autocorrect, no
            // suggestions, nothing learned from your code, and often a row of digits.
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.None, autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
            visualTransformation = { source ->
                val s = source.text
                val spans = PythonSyntax.scan(s).mapNotNull { t -> theme[t.token]?.let { AnnotatedString.Range(SpanStyle(color = it, fontWeight = if (t.token == Token.KEYWORD) FontWeight(600) else null), t.start, t.end) } }.toMutableList()
                if (selection.collapsed) PythonSyntax.bracketPair(s, selection.start)?.let { (a, b) -> for (x in listOf(a, b)) if (x < s.length) spans += AnnotatedString.Range(SpanStyle(background = c.line, color = c.frontierInk, fontWeight = FontWeight(700)), x, x + 1) }
                TransformedText(AnnotatedString(s, spans), OffsetMapping.Identity)
            },
        )
    }
}

private val Keys = listOf("⇥", "⇤", "(", ")", ":", "[", "]", "=", "_", "\"", "{", "}", "+", "-", "*", "/", "<", ">", ",", ".", "%", "#", "|", "&", "!")

/** Symbols a phone keyboard hides, plus names that fit what is being typed. */
@Composable
fun KeyStrip(state: EditorState) {
    val c = Ui.c
    val app = LocalApp.current
    var names by remember { mutableStateOf(emptyList<String>()) }
    var prefix by remember { mutableStateOf("") }
    LaunchedEffect(state.value.text, state.value.selection) {
        val before = state.before
        val wanted = Regex("""(?:[A-Za-z_]\w*\.\w*|[A-Za-z_]\w+)$""").find(before)?.value
        if (wanted == null || before.contains('#')) { names = emptyList(); return@LaunchedEffect }
        delay(180)
        if (!app.python.idle) return@LaunchedEffect
        runCatching {
            val r = app.python.collect(JSONObject().put("op", "complete").put("src", state.text).put("before", before), 3000).firstOrNull { it.optString("t") == "names" } ?: return@runCatching
            prefix = r.getString("prefix"); val a = r.getJSONArray("names"); names = List(a.length()) { a.getString(it) }
        }
    }
    Column(Modifier.background(c.raised)) {
        if (names.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            names.forEach { n -> Box(Modifier.defaultMinSize(48.dp, 44.dp).clickable(role = Role.Button) { state.complete(prefix, n) }.padding(horizontal = 12.dp), Alignment.Center) { Txt(n, Type.code, c.settledInk) } }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            StripKey("↶", "Undo", state.canUndo) { state.undo() }
            StripKey("↷", "Redo", state.canRedo) { state.redo() }
            StripKey("←", "Cursor left") { state.move(-1) }
            StripKey("→", "Cursor right") { state.move(1) }
            Keys.forEach { k -> StripKey(k, when (k) { "⇥" -> "Indent"; "⇤" -> "Unindent"; else -> k }) { when (k) { "⇥" -> state.indent(false); "⇤" -> state.indent(true); else -> state.key(k) } } }
        }
    }
}

@Composable
private fun StripKey(k: String, say: String, enabled: Boolean = true, onClick: () -> Unit) = Box(
    Modifier.defaultMinSize(44.dp, 48.dp).clickable(enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = say }, Alignment.Center,
) { Txt(k, Type.code.copy(fontSize = 18.sp), if (enabled) Ui.c.ink else Ui.c.soft) }
