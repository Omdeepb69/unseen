package app.unseen.labs

import kotlin.math.max
import kotlin.math.min

/** The mechanics behind the labs, free of any UI so they can be tested. */

// ---------------------------------------------------------------- sorting
class SortShot(val a: IntArray, val touch: Set<Int>, val done: Set<Int>, val compares: Int, val writes: Int, val say: String)
class SortRun(val shots: List<SortShot>, val compares: Int, val writes: Int, val memory: String, val result: IntArray)

enum class Sort(val label: String, val memory: String) { INSERTION("Insertion", "O(1)"), SELECTION("Selection", "O(1)"), BUBBLE("Bubble", "O(1)"), MERGE("Merge", "O(n)"), QUICK("Quick", "O(log n)"), HEAP("Heap", "O(1)") }

fun sortRun(kind: Sort, input: IntArray, record: Boolean = true): SortRun {
    val a = input.copyOf(); val n = a.size
    val shots = ArrayList<SortShot>(); var cmp = 0; var wr = 0; val done = HashSet<Int>()
    fun shot(say: String, vararg t: Int) { if (record) shots += SortShot(a.copyOf(), t.toSet(), done.toSet(), cmp, wr, say) }
    fun less(i: Int, j: Int): Boolean { cmp++; shot("Is ${a[i]} less than ${a[j]}?", i, j); return a[i] < a[j] }
    fun swap(i: Int, j: Int) { if (i == j) return; val t = a[i]; a[i] = a[j]; a[j] = t; wr += 2; shot("Swap ${a[j]} and ${a[i]}", i, j) }
    shot("Start")
    when (kind) {
        Sort.INSERTION -> for (i in 1 until n) { var j = i; while (j > 0 && less(j, j - 1)) { swap(j, j - 1); j-- } }
        Sort.SELECTION -> for (i in 0 until n) { var m = i; for (j in i + 1 until n) if (less(j, m)) m = j; swap(i, m); done += i }
        Sort.BUBBLE -> { var end = n; while (end > 1) { var last = 0; for (j in 1 until end) if (less(j, j - 1)) { swap(j, j - 1); last = j }; for (k in last until end) done += k; end = last } }
        Sort.MERGE -> {
            fun sort(lo: Int, hi: Int) {
                if (hi - lo < 2) return
                val mid = (lo + hi) / 2; sort(lo, mid); sort(mid, hi)
                val out = IntArray(hi - lo); var i = lo; var j = mid
                for (k in out.indices) out[k] = if (j >= hi || i < mid && !less(j, i)) a[i++] else a[j++]
                for (k in out.indices) { a[lo + k] = out[k]; wr++ }
                shot("Merged positions $lo to ${hi - 1}", *(lo until hi).toList().toIntArray())
            }
            sort(0, n)
        }
        Sort.QUICK -> {
            fun sort(lo: Int, hi: Int) {
                if (hi - lo < 2) { if (hi > lo) done += lo; return }
                swap((lo + hi) / 2, hi - 1); var s = lo
                for (i in lo until hi - 1) if (less(i, hi - 1)) swap(i, s++)
                swap(s, hi - 1); done += s; shot("${a[s]} is in its final place", s); sort(lo, s); sort(s + 1, hi)
            }
            sort(0, n)
        }
        Sort.HEAP -> {
            fun sink(from: Int, end: Int) { var i = from; while (true) { var c = 2 * i + 1; if (c >= end) return; if (c + 1 < end && less(c, c + 1)) c++; if (!less(i, c)) return; swap(i, c); i = c } }
            for (i in n / 2 - 1 downTo 0) sink(i, n)
            for (e in n - 1 downTo 1) { swap(0, e); done += e; sink(0, e) }
        }
    }
    done += a.indices; shot("Sorted")
    return SortRun(shots, cmp, wr, kind.memory, a)
}

// ---------------------------------------------------------------- binary search under the learner's own rules
data class SearchRules(val halfOpen: Boolean = true, val strict: Boolean = true, val hiMid: Boolean = true, val loPlus: Boolean = true)
class SearchShot(val lo: Int, val hi: Int, val mid: Int?, val say: String)
class SearchRun(val shots: List<SearchShot>, val answer: Int?, val problem: String)

/** Finds the first index whose value is at least [target], using whatever rules were chosen, right or wrong. */
fun searchRun(a: List<Int>, target: Int, r: SearchRules): SearchRun {
    var lo = 0; var hi = if (r.halfOpen) a.size else a.size - 1
    val shots = arrayListOf(SearchShot(lo, hi, null, "Start with every position possible."))
    val seen = HashSet<Pair<Int, Int>>()
    while (if (r.strict) lo < hi else lo <= hi) {
        if (!seen.add(lo to hi)) return SearchRun(shots, null, "lo and hi stopped changing. This loop never ends.")
        val mid = (lo + hi) / 2
        if (mid >= a.size) { shots += SearchShot(lo, hi, null, "mid is $mid, past the end."); return SearchRun(shots, null, "IndexError: it reads position $mid, but the last one is ${a.size - 1}.") }
        val yes = a[mid] >= target
        shots += SearchShot(lo, hi, mid, "a[$mid] is ${a[mid]}. ${if (yes) "At least $target, so the answer is here or to the left." else "Less than $target, so the answer is to the right."}")
        if (yes) hi = if (r.hiMid) mid else mid - 1 else lo = if (r.loPlus) mid + 1 else mid
        shots += SearchShot(lo, hi, null, if (yes) "hi moves to $hi." else "lo moves to $lo.")
    }
    val right = a.indexOfFirst { it >= target }.let { if (it < 0) a.size else it }
    return SearchRun(shots, lo, if (lo == right) "" else "It returns $lo. The first value of at least $target is at $right.")
}

// ---------------------------------------------------------------- recursion trees
class Call(val id: Int, val label: String, val parent: Call?, val depth: Int, val key: String) { var x = 0f; var result = ""; val kids = ArrayList<Call>() }
class CallShot(val on: List<Int>, val done: Set<Int>, val say: String)
class CallRun(val calls: List<Call>, val shots: List<CallShot>)

class CallRecorder(private val limit: Int = 90) {
    private val calls = ArrayList<Call>(); private val shots = ArrayList<CallShot>(); private val stack = ArrayList<Call>(); private val done = HashSet<Int>()
    fun <T> call(label: String, key: String = label, show: (T) -> String, body: () -> T): T {
        val c = Call(calls.size, label, stack.lastOrNull(), stack.size, key); if (calls.size >= limit) error("too large"); calls += c; c.parent?.kids?.add(c); stack += c
        shots += CallShot(stack.map { it.id }, done.toSet(), "Call $label"); val r = body(); c.result = show(r); shots += CallShot(stack.map { it.id }, done.toSet(), "$label returns ${c.result}"); stack.removeAt(stack.lastIndex); done += c.id; return r
    }
    fun finish(): CallRun { var leaf = 0f; fun place(c: Call) { if (c.kids.isEmpty()) c.x = leaf++ else { c.kids.forEach(::place); c.x = (c.kids.first().x + c.kids.last().x) / 2 } }; calls.filter { it.parent == null }.forEach(::place); return CallRun(calls, shots) }
}

fun recursionRun(kind: String, n: Int): CallRun {
    val r = CallRecorder(); val num = { v: Int -> "$v" }
    when (kind) {
        "Factorial" -> { fun f(k: Int): Int = r.call("f($k)", show = num) { if (k <= 1) 1 else k * f(k - 1) }
            f(n) }
        "Fibonacci" -> { fun f(k: Int): Int = r.call("f($k)", show = num) { if (k < 2) k else f(k - 1) + f(k - 2) }
            f(n) }
        "Subsets" -> { val s = ('a' until 'a' + n).toList(); fun f(i: Int, c: String): Int = r.call(if (c.isEmpty()) "{}" else c, "$i$c", num) { if (i == s.size) 1 else f(i + 1, c + s[i]) + f(i + 1, c) }
            f(0, "") }
        "Permutations" -> { fun f(c: String, left: String): Int = r.call(c.ifEmpty { "·" }, c, num) { if (left.isEmpty()) 1 else left.sumOf { ch -> f(c + ch, left.replace("$ch", "")) } }
            f("", "abcd".take(n)) }
        else -> { fun f(lo: Int, hi: Int): Int = r.call("$lo:$hi", show = { "sorted" }) { if (hi - lo > 1) { val m = (lo + hi) / 2; f(lo, m); f(m, hi) }; 0 }
            f(0, n) }
    }
    return r.finish()
}

// ---------------------------------------------------------------- dynamic programming
/** A problem as a table: how each cell depends on others, and which choice won. */
class DpModel(val name: String, val question: String, val state: String, val rows: List<String>, val cols: List<String>, val formula: String, val why: String,
    val cell: (Int, Int, (Int, Int) -> Int) -> Pair<Int, Pair<Int, Int>?>, val start: Pair<Int, Int>, val answer: String, val choice: (Pair<Int, Int>, Pair<Int, Int>) -> String?)
class DpShot(val at: Pair<Int, Int>, val from: List<Pair<Int, Int>>, val value: Int)
class DpRun(val table: Map<Pair<Int, Int>, Int>, val shots: List<DpShot>, val path: List<Pair<Int, Int>>, val picks: List<String>, val naive: Int, val tree: CallRun?)
const val BIG = 1_000_000

val DpModels = listOf(
    DpModel("Stairs", "How many ways to climb 6 stairs, taking 1 or 2 at a time?", "ways(i): ways to stand on stair i", listOf("ways"), (0..6).map { "$it" }, "ways(i) = ways(i−1) + ways(i−2)", "Only the current stair matters. How you got there does not change what you can do next.",
        { _, j, f -> if (j < 2) 1 to null else (f(0, j - 1) + f(0, j - 2)) to (0 to j - 1) }, 0 to 6, "ways", { a, b -> "from ${b.second} to ${a.second}" }),
    DpModel("Coins", "Fewest coins from 1, 3 and 4 that make 6?", "best(a): fewest coins that make amount a", listOf("coins"), (0..6).map { "$it" }, "best(a) = 1 + min of best(a − c) over each coin c", "The amount still to pay is all that matters. Which coins you already used does not. Greedy takes 4, 1, 1 and loses.",
        { _, j, f -> if (j == 0) 0 to null else listOf(1, 3, 4).filter { it <= j }.map { 1 + f(0, j - it) to (0 to j - it) }.minBy { it.first } }, 0 to 6, "coins", { a, b -> "coin ${a.second - b.second}" }),
    run { val w = listOf(1, 3, 4, 5); val v = listOf(1, 4, 5, 7)
        DpModel("Knapsack", "Items weigh 1, 3, 4, 5 and are worth 1, 4, 5, 7. Best value within weight 7?", "best(i, w): best value from the first i items within weight w", listOf("none") + w.indices.map { "${w[it]}kg·${v[it]}" }, (0..7).map { "$it" }, "best(i, w) = max(skip: best(i−1, w), take: value + best(i−1, w − weight))",
            "Two things decide the future: which items are left and how much room is left. Remove either and two different situations would share one cell.",
            { i, j, f -> if (i == 0) 0 to null else { val skip = f(i - 1, j); val take = if (w[i - 1] <= j) v[i - 1] + f(i - 1, j - w[i - 1]) else -1; if (take > skip) take to (i - 1 to j - w[i - 1]) else skip to (i - 1 to j) } }, 4 to 7, "value", { a, b -> if (a.second != b.second) "take ${w[a.first - 1]}kg" else null }) },
    run { val a = "GATTA"; val b = "TAGATA"
        DpModel("Common subsequence", "Longest sequence of letters in both $a and $b, in order?", "best(i, j): answer for the first i letters and the first j letters", listOf("·") + a.map { "$it" }, listOf("·") + b.map { "$it" }, "equal: 1 + best(i−1, j−1), else max(best(i−1, j), best(i, j−1))",
            "Look only at the last letters. If they match, using both is never worse. If not, one of them is useless.",
            { i, j, f -> if (i == 0 || j == 0) 0 to null else if (a[i - 1] == b[j - 1]) 1 + f(i - 1, j - 1) to (i - 1 to j - 1) else { val u = f(i - 1, j); val l = f(i, j - 1); if (u >= l) u to (i - 1 to j) else l to (i to j - 1) } }, 5 to 6, "letters", { x, y -> if (x.first != y.first && x.second != y.second) "${a[x.first - 1]}" else null }) },
    run { val a = "CART"; val b = "TRACE"
        DpModel("Edit distance", "Fewest edits to turn $a into $b?", "cost(i, j): edits turning the first i letters into the first j letters", listOf("·") + a.map { "$it" }, listOf("·") + b.map { "$it" }, "equal: cost(i−1, j−1), else 1 + min(delete, insert, replace)", "Whatever happened earlier in the words is finished. Only the two lengths still to match matter.",
            { i, j, f -> if (i == 0) j to (if (j > 0) 0 to j - 1 else null) else if (j == 0) i to (i - 1 to 0) else if (a[i - 1] == b[j - 1]) f(i - 1, j - 1) to (i - 1 to j - 1) else listOf(1 + f(i - 1, j - 1) to (i - 1 to j - 1), 1 + f(i - 1, j) to (i - 1 to j), 1 + f(i, j - 1) to (i to j - 1)).minBy { it.first } }, 4 to 5, "edits",
            { x, y -> if (x.first != y.first && x.second != y.second) (if (a[x.first - 1] == b[x.second - 1]) null else "${a[x.first - 1]} becomes ${b[x.second - 1]}") else if (x.first != y.first) "delete ${a[x.first - 1]}" else "insert ${b[x.second - 1]}" }) },
    run { val g = listOf(listOf(1, 3, 1, 2), listOf(1, 5, 1, 1), listOf(4, 2, 1, 3))
        DpModel("Grid path", "Cheapest way from top left to bottom right, moving right or down?", "cost(r, c): cheapest way to reach row r, column c", g.map { it.joinToString(" ") }, (0..3).map { "$it" }, "cost(r, c) = grid(r, c) + min(cost above, cost left)", "Where you stand is all that matters. The route behind you is already paid for.",
            { r, c, f -> if (r == 0 && c == 0) g[0][0] to null else { val u = if (r > 0) f(r - 1, c) else BIG; val l = if (c > 0) f(r, c - 1) else BIG; g[r][c] + min(u, l) to (if (u <= l) r - 1 to c else r to c - 1) } }, 2 to 3, "cost", { a, b -> if (a.first != b.first) "down" else "right" }) },
)

fun dpRun(m: DpModel): DpRun {
    val table = LinkedHashMap<Pair<Int, Int>, Int>(); val from = HashMap<Pair<Int, Int>, Pair<Int, Int>?>(); val shots = ArrayList<DpShot>()
    for (i in m.rows.indices) for (j in m.cols.indices) { val used = ArrayList<Pair<Int, Int>>(); val (v, p) = m.cell(i, j) { a, b -> used += a to b; table.getValue(a to b) }; table[i to j] = v; from[i to j] = p; shots += DpShot(i to j, used, v) }
    val path = generateSequence(m.start) { from[it] }.toList()
    var naive = 0; val one = m.rows.size == 1
    fun count(i: Int, j: Int): Int { naive++; return if (naive > 200_000) 0 else m.cell(i, j) { a, b -> count(a, b) }.first }
    count(m.start.first, m.start.second)
    val rec = CallRecorder(400)
    fun f(i: Int, j: Int): Int = rec.call(if (one) "$j" else "$i,$j", show = { v: Int -> "$v" }) { m.cell(i, j) { a, b -> f(a, b) }.first }
    val tree = if (naive <= 90) { f(m.start.first, m.start.second); rec.finish() } else null
    return DpRun(table, shots, path, path.zipWithNext().mapNotNull { (a, b) -> m.choice(a, b) }.reversed(), naive, tree)
}

// ---------------------------------------------------------------- graphs
class Edge(val a: Int, val b: Int, val w: Int)
class GraphShot(val at: Int?, val frontier: List<Int>, val settled: List<Int>, val dist: Map<Int, Int>, val tree: Set<Int>, val say: String)

fun graphRun(kind: String, n: Int, edges: List<Edge>, start: Int, directed: Boolean): List<GraphShot> {
    val adj = List(n) { ArrayList<Triple<Int, Int, Int>>() }
    edges.forEachIndexed { i, e -> adj[e.a] += Triple(e.b, e.w, i); if (!directed) adj[e.b] += Triple(e.a, e.w, i) }
    adj.forEach { l -> l.sortBy { it.first } }
    val shots = ArrayList<GraphShot>(); val settled = ArrayList<Int>(); val dist = LinkedHashMap<Int, Int>(); val via = HashMap<Int, Int>()
    fun name(i: Int) = "${'A' + i}"
    fun shot(at: Int?, f: List<Int>, say: String) { shots += GraphShot(at, f.toList(), settled.toList(), dist.toMap(), via.values.toSet(), say) }
    when (kind) {
        "BFS" -> { val q = ArrayDeque(listOf(start)); dist[start] = 0; shot(null, q, "${name(start)} joins the queue.")
            while (q.isNotEmpty()) { val u = q.removeFirst(); settled += u; shot(u, q, "Take ${name(u)} from the front. Its distance, ${dist[u]}, is final."); for ((v, _, e) in adj[u]) if (v !in dist) { dist[v] = dist.getValue(u) + 1; via[v] = e; q += v; shot(u, q, "${name(v)} was unseen. It joins the back at distance ${dist[v]}.") } } }
        "DFS" -> { val s = arrayListOf(start to -1); shot(null, s.map { it.first }, "${name(start)} goes on the stack.")
            while (s.isNotEmpty()) { val (u, e) = s.removeAt(s.lastIndex); if (u in settled) { shot(u, s.map { it.first }, "${name(u)} was already visited by another route. Skip it."); continue }; settled += u; if (e >= 0) via[u] = e; dist[u] = settled.size; shot(u, s.map { it.first }, "Take ${name(u)} from the top, the newest entry."); for ((v, _, k) in adj[u].reversed()) if (v !in settled) s += v to k; shot(u, s.map { it.first }, "Push the neighbours of ${name(u)} that are not visited.") } }
        "Dijkstra" -> { val h = java.util.PriorityQueue<Pair<Int, Int>>(compareBy({ it.first }, { it.second })); h += 0 to start; dist[start] = 0
            fun open() = h.sortedBy { it.first }.map { it.second }.filter { it !in settled }.distinct()
            shot(null, open(), "${name(start)} costs 0 to reach.")
            while (h.isNotEmpty()) { val (d, u) = h.poll()!!; if (u in settled) continue; settled += u; shot(u, open(), "${name(u)} is the closest vertex on the frontier. Nothing can reach it for less than $d, so it is settled."); for ((v, w, e) in adj[u]) if (v !in settled && d + w < (dist[v] ?: Int.MAX_VALUE)) { val old = dist[v]; dist[v] = d + w; via[v] = e; h += d + w to v; shot(u, open(), if (old == null) "${name(v)} is reachable for ${d + w}." else "A cheaper way to ${name(v)}: ${d + w}, not $old.") } } }
        "Prim" -> { val h = java.util.PriorityQueue<Triple<Int, Int, Int>>(compareBy({ it.first }, { it.second })); h += Triple(0, start, -1); var total = 0
            while (h.isNotEmpty()) { val (w, u, e) = h.poll()!!; if (u in settled) continue; settled += u; total += w; dist[u] = w; if (e >= 0) via[u] = e; for ((v, c, k) in adj[u]) if (v !in settled) h += Triple(c, v, k); shot(u, h.map { it.second }.filter { it !in settled }.distinct(), if (e < 0) "Start from ${name(u)}." else "The cheapest edge leaving the tree costs $w and brings in ${name(u)}. Total $total.") } }
        "Kruskal" -> { val root = IntArray(n) { it }; fun find(x: Int): Int { var r = x; while (root[r] != r) r = root[r]; return r }; var total = 0; var k = 0
            for ((i, e) in edges.withIndex().sortedBy { it.value.w }) { val x = find(e.a); val y = find(e.b); if (x == y) { shot(null, emptyList(), "${name(e.a)}–${name(e.b)} costs ${e.w}, but both ends are already connected. It would close a cycle. Skip it."); continue }
                root[y] = x; total += e.w; via[1000 + k++] = i; for (v in listOf(e.a, e.b)) if (v !in settled) settled += v; shot(null, emptyList(), "${name(e.a)}–${name(e.b)} costs ${e.w} and joins two separate pieces. Take it. Total $total.") }
            shot(null, emptyList(), if (k < n - 1) "Finished with $k edges, total $total. The graph is not connected, so this is a forest." else "Finished. $k edges, total $total.") ; return shots }
        else -> { val deg = IntArray(n); edges.forEach { deg[it.b]++ }; val q = ArrayDeque((0 until n).filter { deg[it] == 0 }); shot(null, q, "These have nothing before them.")
            while (q.isNotEmpty()) { val u = q.removeFirst(); settled += u; dist[u] = settled.size; for ((v, _, e) in adj[u]) { via[1000 + e] = e; if (--deg[v] == 0) q += v }; shot(u, q, "Place ${name(u)} at position ${settled.size}. Remove its outgoing edges.") }
            if (settled.size < n) shot(null, emptyList(), "${n - settled.size} vertices still wait for each other. There is a cycle, so no order exists.") }
    }
    if (settled.size == n || kind != "Order") shot(null, emptyList(), if (settled.size < n) "Finished. ${n - settled.size} vertices were never reached." else "Finished.")
    return shots
}

// ---------------------------------------------------------------- windows and stacks
class WindowShot(val left: Int, val right: Int, val sum: Int, val best: IntRange?, val say: String)
fun windowRun(a: List<Int>, limit: Int): List<WindowShot> {
    val out = ArrayList<WindowShot>(); var l = 0; var s = 0; var best: IntRange? = null
    for (r in a.indices) { s += a[r]; out += WindowShot(l, r, s, best, "${a[r]} enters. The sum is $s."); while (s > limit && l <= r) { s -= a[l]; l++; out += WindowShot(l, r, s, best, "Over $limit. ${a[l - 1]} leaves for good. The sum is $s.") }
        if (r - l + 1 > (best?.count() ?: 0)) { best = l..r; out += WindowShot(l, r, s, best, "Longest legal stretch so far: ${r - l + 1}.") } }
    return out
}
fun bestWindow(a: List<Int>, limit: Int): IntRange? { var best: IntRange? = null; for (i in a.indices) { var s = 0; for (j in i until a.size) { s += a[j]; if (s <= limit && j - i + 1 > (best?.count() ?: 0)) best = i..j } }; return best }

class StackShot(val i: Int, val stack: List<Int>, val answer: Map<Int, Int>, val say: String)
fun stackRun(a: List<Int>): List<StackShot> {
    val out = ArrayList<StackShot>(); val s = ArrayList<Int>(); val ans = HashMap<Int, Int>()
    for (i in a.indices) { out += StackShot(i, s.toList(), ans.toMap(), "${a[i]} arrives. Who on the stack has been waiting for something larger?"); while (s.isNotEmpty() && a[s.last()] < a[i]) { val j = s.removeAt(s.lastIndex); ans[j] = a[i]; out += StackShot(i, s.toList(), ans.toMap(), "${a[j]} finds its answer: ${a[i]}. It leaves and never comes back.") }; s += i; out += StackShot(i, s.toList(), ans.toMap(), "${a[i]} waits. The stack stays in decreasing order.") }
    out += StackShot(a.size, s.toList(), ans.toMap(), "The end. Whoever still waits has no larger value to its right."); return out
}

// ---------------------------------------------------------------- hash table with linear probing
class HashLab(var size: Int = 8) {
    var slots = arrayOfNulls<Int>(size); var count = 0; var probes = emptyList<Int>(); var say = "Empty table with $size slots."
    fun insert(k: Int) { if (k in slots) { find(k); return }; if ((count + 1) * 3 > size * 2) grow(); place(k); say = "$k mod $size = ${Math.floorMod(k, size)}." + if (probes.size > 1) " That slot was taken, so it moved on ${probes.size - 1}. A collision." else " Free. One look." }
    private fun place(k: Int) { var i = Math.floorMod(k, size); val seen = arrayListOf(i); while (slots[i] != null) { i = (i + 1) % size; seen += i }; slots[i] = k; count++; probes = seen }
    fun find(k: Int) { var i = Math.floorMod(k, size); val seen = arrayListOf(i); while (slots[i] != null && slots[i] != k && seen.size < size) { i = (i + 1) % size; seen += i }; probes = seen; say = if (slots[i] == k) "Found $k after ${seen.size} ${if (seen.size == 1) "look" else "looks"}." else "An empty slot after ${seen.size} ${if (seen.size == 1) "look" else "looks"}. $k is not here." }
    private fun grow() { val old = slots.filterNotNull(); size *= 2; slots = arrayOfNulls(size); count = 0; old.forEach(::place) }
}

// ---------------------------------------------------------------- trees kept in arrays or nodes
class HeapLab { val a = ArrayList<Int>(); val log = ArrayList<Pair<List<Int>, Set<Int>>>()
    private fun mark(vararg i: Int) { log += a.toList() to i.toSet() }
    fun push(x: Int) { log.clear(); a += x; var i = a.lastIndex; mark(i); while (i > 0 && a[(i - 1) / 2] > a[i]) { val p = (i - 1) / 2; val t = a[p]; a[p] = a[i]; a[i] = t; i = p; mark(i) } }
    fun pop(): Int? { log.clear(); if (a.isEmpty()) return null; val top = a[0]; val x = a.removeAt(a.lastIndex); if (a.isNotEmpty()) { a[0] = x; var i = 0; mark(0); while (true) { var c = 2 * i + 1; if (c >= a.size) break; if (c + 1 < a.size && a[c + 1] < a[c]) c++; if (a[i] <= a[c]) break; val t = a[i]; a[i] = a[c]; a[c] = t; i = c; mark(i) } } else mark(); return top } }

class BstNode(val v: Int) { var l: BstNode? = null; var r: BstNode? = null }
class BstLab { var root: BstNode? = null; var path = emptyList<Int>(); var size = 0
    fun insert(v: Int): Boolean { val seen = ArrayList<Int>(); if (root == null) { root = BstNode(v); path = listOf(v); size = 1; return true }; var n = root!!; while (true) { seen += n.v; if (v == n.v) { path = seen; return false }; val next = if (v < n.v) n.l else n.r; if (next == null) { val x = BstNode(v); if (v < n.v) n.l = x else n.r = x; size++; path = seen + v; return true }; n = next } }
    fun find(v: Int): Boolean { val seen = ArrayList<Int>(); var n = root; while (n != null) { seen += n.v; if (n.v == v) { path = seen; return true }; n = if (v < n.v) n.l else n.r }; path = seen; return false }
    fun height(n: BstNode? = root): Int = if (n == null) 0 else 1 + max(height(n.l), height(n.r)) }

class UnionLab(val n: Int) { val parent = IntArray(n) { it }; val size = IntArray(n) { 1 }; var path = emptyList<Int>(); var compress = true; var bySize = true
    fun find(x: Int): Int { val seen = arrayListOf(x); var r = x; while (parent[r] != r) { r = parent[r]; seen += r }; if (compress) seen.forEach { parent[it] = r }; path = seen; return r }
    fun union(a: Int, b: Int): Boolean { var x = find(a); var y = find(b); if (x == y) return false; if (bySize && size[x] < size[y]) { val t = x; x = y; y = t }; parent[y] = x; size[x] += size[y]; return true }
    fun depth(x: Int): Int { var d = 0; var r = x; while (parent[r] != r) { r = parent[r]; d++ }; return d } }

/** Fenwick: which blocks a prefix query reads and an update writes (1-based). */
fun fenwickQuery(i: Int) = generateSequence(i) { it - (it and -it) }.takeWhile { it > 0 }.toList()
fun fenwickUpdate(i: Int, n: Int) = generateSequence(i) { it + (it and -it) }.takeWhile { it <= n }.toList()
/** Segment tree: the canonical nodes that cover [lo, hi], as (node, from, to). */
fun segmentCover(lo: Int, hi: Int, n: Int): List<Triple<Int, Int, Int>> { val out = ArrayList<Triple<Int, Int, Int>>(); fun go(k: Int, a: Int, b: Int) { if (hi < a || b < lo) return; if (lo <= a && b <= hi) { out += Triple(k, a, b); return }; val m = (a + b) / 2; go(2 * k, a, m); go(2 * k + 1, m + 1, b) }; go(1, 0, n - 1); return out }
