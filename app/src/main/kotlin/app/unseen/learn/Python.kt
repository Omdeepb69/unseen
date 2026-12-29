package app.unseen.learn

enum class Token { PLAIN, KEYWORD, BUILTIN, STRING, NUMBER, COMMENT, NAME_DEF, OPERATOR, DECORATOR }
class Span(val start: Int, val end: Int, val token: Token)

/** A small, fast Python scanner. It never fails: broken code still gets coloured as you type. */
object PythonSyntax {
    val keywords = setOf("False", "None", "True", "and", "as", "assert", "async", "await", "break", "class", "continue", "def", "del", "elif", "else", "except",
        "finally", "for", "from", "global", "if", "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try", "while", "with", "yield", "match", "case")
    private val builtins = setOf("abs", "all", "any", "bin", "bool", "chr", "dict", "divmod", "enumerate", "filter", "float", "frozenset", "hash", "id", "input", "int",
        "isinstance", "iter", "len", "list", "map", "max", "min", "next", "ord", "pow", "print", "range", "repr", "reversed", "round", "set", "slice", "sorted", "str",
        "sum", "tuple", "type", "zip", "self", "deque", "defaultdict", "Counter", "heappush", "heappop", "heapify", "bisect_left", "bisect_right", "cache", "lru_cache")
    private val other = setOf("static", "int", "return", "new", "for", "while", "if", "else", "class", "public", "private", "void", "boolean", "bool", "long", "auto", "const",
        "vector", "string", "struct", "null", "nullptr", "true", "false", "final", "var", "char", "double", "break", "continue", "using", "this", "template", "typename", "import", "extends", "implements")

    fun scan(s: String, python: Boolean = true): List<Span> {
        val out = ArrayList<Span>()
        var i = 0
        var afterDef = false
        val n = s.length
        while (i < n) {
            val c = s[i]
            val start = i
            when {
                python && c == '#' || !python && c == '/' && i + 1 < n && s[i + 1] == '/' -> { while (i < n && s[i] != '\n') i++; out += Span(start, i, Token.COMMENT) }
                c == '"' || c == '\'' -> { i = string(s, i, python); out += Span(start, i, Token.STRING) }
                c.isDigit() -> { while (i < n && (s[i].isLetterOrDigit() || s[i] == '.' || s[i] == '_')) i++; out += Span(start, i, Token.NUMBER) }
                c.isLetter() || c == '_' -> {
                    while (i < n && (s[i].isLetterOrDigit() || s[i] == '_')) i++
                    val word = s.substring(start, i)
                    if (python && i < n && (s[i] == '"' || s[i] == '\'') && word.length <= 2 && word.all { it in "rbfuRBFU" }) {
                        i = string(s, i, true); out += Span(start, i, Token.STRING)
                    } else {
                        val t = when {
                            afterDef -> Token.NAME_DEF
                            python && word in keywords || !python && word in other -> Token.KEYWORD
                            python && word in builtins && (start == 0 || s[start - 1] != '.') -> Token.BUILTIN
                            else -> Token.PLAIN
                        }
                        if (t != Token.PLAIN) out += Span(start, i, t)
                        afterDef = python && (word == "def" || word == "class")
                    }
                }
                python && c == '@' && s.lastIndexOf('\n', i).let { s.substring(it + 1, i).isBlank() } -> { i++; while (i < n && (s[i].isLetterOrDigit() || s[i] in "._")) i++; out += Span(start, i, Token.DECORATOR) }
                c in "+-*/%=<>!&|^~" -> { i++; out += Span(start, i, Token.OPERATOR) }
                else -> i++
            }
        }
        return out
    }

    private fun string(s: String, from: Int, python: Boolean): Int {
        val q = s[from]
        val triple = python && s.startsWith("$q$q$q", from)
        var i = from + if (triple) 3 else 1
        while (i < s.length) {
            if (s[i] == '\\') { i += 2; continue }
            if (triple) { if (s.startsWith("$q$q$q", i)) return i + 3 } else { if (s[i] == q) return i + 1; if (s[i] == '\n') return i }
            i++
        }
        return s.length
    }

    private const val OPEN = "([{"
    private const val CLOSE = ")]}"

    /** The pair of offsets for the bracket at or just before the cursor, or null. */
    fun bracketPair(s: String, cursor: Int): Pair<Int, Int>? {
        val at = listOf(cursor - 1, cursor).firstOrNull { it in s.indices && (s[it] in OPEN || s[it] in CLOSE) } ?: return null
        val skip = BooleanArray(s.length)
        scan(s).filter { it.token == Token.STRING || it.token == Token.COMMENT }.forEach { for (k in it.start until minOf(it.end, s.length)) skip[k] = true }
        if (skip[at]) return null
        val forward = s[at] in OPEN
        val mine = s[at]
        val mate = if (forward) CLOSE[OPEN.indexOf(mine)] else OPEN[CLOSE.indexOf(mine)]
        var depth = 0
        var i = at
        while (i in s.indices) {
            if (!skip[i]) { if (s[i] == mine) depth++ else if (s[i] == mate) depth--; if (depth == 0) return at to i }
            i += if (forward) 1 else -1
        }
        return null
    }

    /** Text to insert when Enter is pressed at [cursor]: keeps the indent, deepens after a colon, steps out after return. */
    fun newline(s: String, cursor: Int): String {
        val start = s.lastIndexOf('\n', cursor - 1) + 1
        val line = s.substring(start, cursor)
        val indent = line.takeWhile { it == ' ' }
        val code = line.substringBefore('#').trim()
        val extra = when {
            code.endsWith(":") || code.endsWith("(") || code.endsWith("[") || code.endsWith("{") -> indent + "    "
            code == "pass" || code == "break" || code == "continue" || code.startsWith("return") || code.startsWith("raise ") -> indent.dropLast(4)
            else -> indent
        }
        return "\n" + extra
    }

    /** Backspace inside leading spaces removes one indent level. Returns how many characters to delete. */
    fun backspace(s: String, cursor: Int): Int {
        val start = s.lastIndexOf('\n', cursor - 1) + 1
        val before = s.substring(start, cursor)
        return if (before.isNotEmpty() && before.all { it == ' ' }) ((before.length - 1) % 4 + 1) else 1
    }
}
