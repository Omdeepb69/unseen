package app.unseen

import app.unseen.labs.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** The labs teach by showing, so what they show must be right. */
class LabTest {
    private val rnd = Random(4)

    @Test fun everySortSorts() { repeat(60) { val a = IntArray(rnd.nextInt(0, 20)) { rnd.nextInt(0, 30) }; for (s in Sort.entries) { val r = sortRun(s, a); assertArrayEquals("$s", a.sortedArray(), r.result); assertEquals(r.compares, r.shots.last().compares) } } }
    @Test fun insertionIsLinearOnSortedInput() = assertEquals(31, sortRun(Sort.INSERTION, IntArray(32) { it }, false).compares)
    @Test fun mergeStaysUnderNLogN() = assertTrue(sortRun(Sort.MERGE, IntArray(64) { 63 - it }, false).compares <= 64 * 6)

    @Test fun onlySoundSearchRulesPassEveryTarget() {
        val a = listOf(2, 3, 3, 5, 8, 9, 9, 12)
        fun good(r: SearchRules) = (0..14).all { searchRun(a, it, r).problem.isEmpty() }
        assertTrue(good(SearchRules())) ; assertTrue(good(SearchRules(halfOpen = false, strict = false, hiMid = false)))
        assertFalse(good(SearchRules(loPlus = false))); assertFalse(good(SearchRules(strict = false))); assertFalse(good(SearchRules(hiMid = false))); assertFalse(good(SearchRules(halfOpen = false)))
    }

    @Test fun recursionCounts() {
        assertEquals(25, recursionRun("Fibonacci", 6).calls.size); assertEquals("8", recursionRun("Fibonacci", 6).calls[0].result)
        assertEquals("8", recursionRun("Subsets", 3).calls[0].result); assertEquals("24", recursionRun("Permutations", 4).calls[0].result); assertEquals("120", recursionRun("Factorial", 5).calls[0].result)
    }

    @Test fun dpAnswers() {
        val want = mapOf("Stairs" to 13, "Coins" to 2, "Knapsack" to 9, "Common subsequence" to 4, "Edit distance" to 4, "Grid path" to 10)
        for (m in DpModels) { val r = dpRun(m); assertEquals(m.name, want[m.name], r.table[m.start]); assertTrue(m.name, r.naive >= r.path.size) }
        assertEquals(listOf("coin 3", "coin 3"), dpRun(DpModels[1]).picks); assertEquals(setOf("take 3kg", "take 4kg"), dpRun(DpModels[2]).picks.toSet())
        assertEquals(4, dpRun(DpModels[3]).picks.size)
    }

    private fun brute(n: Int, e: List<Edge>, s: Int): Map<Int, Int> { val d = HashMap<Int, Int>(); d[s] = 0; repeat(n) { for (x in e) for ((a, b) in listOf(x.a to x.b, x.b to x.a)) d[a]?.let { if (it + x.w < (d[b] ?: Int.MAX_VALUE)) d[b] = it + x.w } }; return d }
    @Test fun graphAlgorithmsAgreeWithBellmanFord() = repeat(40) {
        val n = 7; val e = (0 until n).flatMap { a -> (a + 1 until n).map { a to it } }.shuffled(rnd).take(9).map { Edge(it.first, it.second, rnd.nextInt(1, 9)) }
        assertEquals(brute(n, e, 0), graphRun("Dijkstra", n, e, 0, false).last().dist)
        assertEquals(brute(n, e.map { Edge(it.a, it.b, 1) }, 0), graphRun("BFS", n, e, 0, false).last().dist)
        assertEquals(brute(n, e, 0).keys, graphRun("DFS", n, e, 0, false).last().settled.toSet())
        val order = graphRun("Order", n, e, 0, true).last().settled; assertEquals(n, order.size); assertTrue(e.all { order.indexOf(it.a) < order.indexOf(it.b) })
    }
    @Test fun kruskalAndPrimAgree() = repeat(40) {
        val n = 7; val chain = (1 until n).map { Edge(rnd.nextInt(it), it, rnd.nextInt(1, 9)) }; val extra = (0 until n).flatMap { a -> (a + 1 until n).map { a to it } }.filter { (a, b) -> chain.none { it.a == a && it.b == b } }.shuffled(rnd).take(5).map { Edge(it.first, it.second, rnd.nextInt(1, 9)) }; val e = chain + extra
        fun total(k: String) = graphRun(k, n, e, 0, false).last().tree.also { assertEquals(n - 1, it.size) }.sumOf { e[it].w }
        assertEquals(total("Prim"), total("Kruskal"))
    }
    @Test fun negativeEdgeBreaksDijkstra() { val e = listOf(Edge(0, 1, 2), Edge(0, 2, 4), Edge(2, 1, -4)); assertEquals(2, graphRun("Dijkstra", 3, e, 0, true).last().dist[1]) }
    @Test fun cycleHasNoOrder() = assertTrue(graphRun("Order", 3, listOf(Edge(0, 1, 1), Edge(1, 2, 1), Edge(2, 0, 1)), 0, true).last().say.contains("cycle"))

    @Test fun windowIsRightOnlyWithoutNegatives() {
        repeat(80) { val a = List(9) { rnd.nextInt(0, 7) }; assertEquals(bestWindow(a, 10)?.count() ?: 0, windowRun(a, 10).last().best?.count() ?: 0) }
        val bad = listOf(5, 4, -8, 6); assertTrue((bestWindow(bad, 7)?.count() ?: 0) > (windowRun(bad, 7).last().best?.count() ?: 0))
    }
    @Test fun stackFindsNextGreater() = repeat(40) { val a = List(10) { rnd.nextInt(0, 9) }; val ans = stackRun(a).last().answer; a.indices.forEach { i -> assertEquals(a.drop(i + 1).firstOrNull { it > a[i] }, ans[i]) } }

    @Test fun structures() {
        val h = HeapLab(); val xs = List(40) { rnd.nextInt(100) }; xs.forEach(h::push); assertEquals(xs.sorted(), List(40) { h.pop() })
        val b = BstLab(); (1..7).forEach { b.insert(it) }; assertEquals(7, b.height()); assertTrue(b.find(5)); assertFalse(b.find(9)); assertFalse(b.insert(3))
        val u = UnionLab(6); assertTrue(u.union(0, 1)); assertTrue(u.union(1, 2)); assertFalse(u.union(0, 2)); assertNotEquals(u.find(0), u.find(4))
        val t = HashLab(); xs.distinct().forEach(t::insert); assertEquals(xs.distinct().toSet(), t.slots.filterNotNull().toSet()); assertTrue(t.count * 3 <= t.size * 2)
        assertEquals(listOf(7, 6, 4), fenwickQuery(7)); assertEquals(listOf(3, 4, 8), fenwickUpdate(3, 8)); assertEquals((1..6).toList(), segmentCover(1, 6, 8).flatMap { it.second..it.third }.sorted())
    }
}
