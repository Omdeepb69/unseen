package app.unseen

import androidx.test.platform.app.InstrumentationRegistry
import app.unseen.data.Content
import app.unseen.data.Store
import app.unseen.learn.Goal
import app.unseen.learn.Knowledge
import app.unseen.runtime.PythonEngine
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/** The host validated the content. This repeats the part that depends on the device: its Python, its sandbox, its speed. */
class ContentOnDeviceTest {
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val content = Content.from(ctx.assets)
    private val part = InstrumentationRegistry.getArguments().getString("part")?.toInt()
    private val parts = InstrumentationRegistry.getArguments().getString("parts")?.toInt() ?: 1

    private fun judge(e: PythonEngine, src: String, tests: String, ref: String, mode: String = "submit"): JSONObject = runBlocking {
        e.collect(JSONObject().put("op", "judge").put("src", src).put("tests", tests).put("reference", ref).put("mode", mode).put("arg_names", JSONArray()).put("random", 12), 30_000).last { it.getString("t") in setOf("verdict", "fatal") } }

    @Test fun referenceSolutionsAreAccepted() {
        val e = PythonEngine(ctx); val bad = ArrayList<String>(); var judged = 0; var cases = 0
        for ((i, info) in content.problems.withIndex()) { if (part != null && i % parts != part) continue
            val p = content.problem(info.id); val v = judge(e, p.optimal.code, p.tests, p.optimal.code); if (v.optString("v") != "accepted") bad += "${info.id}: $v"; judged++; cases += v.optInt("passed") }
        runBlocking { e.shutDown() }; android.util.Log.i("TestRunner", "note: judged $judged problems, $cases cases"); assertTrue(judged >= content.problems.size / parts && cases > judged * 10); assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** The two verdicts that teach most must hold on this hardware: brute force is slow, and a planted bug is wrong. */
    @Test fun bruteForceIsSlowAndBugsFail() {
        val e = PythonEngine(ctx); val bad = ArrayList<String>(); var slow = 0; var bugs = 0
        for ((i, info) in content.problems.withIndex()) { if (part != null && i % parts != part) continue
            val p = content.problem(info.id)
            if (JSONObject(ctx.assets.open("content/problems/${info.id}.json").bufferedReader().use { it.readText() }).getBoolean("slow_brute")) { slow++; val v = judge(e, p.brute.code, p.tests, p.optimal.code); if (v.optString("v") !in setOf("slow", "timeout")) bad += "brute ${info.id}: $v" }
            p.bug?.let { b -> bugs++; val v = runBlocking { e.collect(JSONObject().put("op", "judge").put("src", b.code).put("tests", p.tests).put("reference", p.optimal.code).put("mode", "submit").put("random", 150), 30_000).last { it.getString("t") in setOf("verdict", "fatal") } }; if (v.optString("v") in setOf("accepted", "slow")) bad += "bug ${info.id}: $v" } }
        runBlocking { e.shutDown() }; android.util.Log.i("TestRunner", "note: $slow brute forces, $bugs bugs"); assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun lessonSolutionsAreAccepted() {
        val e = PythonEngine(ctx); val bad = ArrayList<String>(); var count = 0
        for ((i, c) in content.concepts.withIndex()) { if (part != null && i % parts != part) continue
            for (b in content.lesson(c.id).blocks) if (b.solution.isNotEmpty()) { count++; val v = judge(e, b.solution, b.tests, b.solution); if (v.optString("v") != "accepted") bad += "${c.id}/${b.title}: $v" } }
        runBlocking { e.shutDown() }; android.util.Log.i("TestRunner", "note: $count exercises"); assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun backupRoundTrip() {
        val a = Store(ctx, null); a.save("heaps", Knowledge(done = true, good = 2.5, unaided = 1)); a.note("concept:heaps", "Größe ≤ n\n\"quoted\""); a.file("P", "main.py", "print('é')"); a.set("goal", "DEEP")
        val text = a.export(); val b = Store(ctx, null); b.note("concept:old", "gone after restore"); b.import(text)
        assertEquals("Größe ≤ n\n\"quoted\"", b.note("concept:heaps")); assertEquals("", b.note("concept:old")); assertEquals("print('é')", b.files("P")["main.py"]); assertEquals(2.5, b.snapshot(Goal.DEEP).knowledge.getValue("heaps").good, 0.0)
        for (junk in listOf("{}", "not json", """{"app":"unseen","version":99}""")) { assertThrows(Exception::class.java) { b.import(junk) }; assertEquals("DEEP", b.setting("goal")) }
    }

    @Test fun databaseUpgradesFromVersionOne() {
        ctx.deleteDatabase("up.db"); val path = ctx.getDatabasePath("up.db").apply { parentFile!!.mkdirs() }
        android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(path, null).use { d -> Store.MIGRATIONS[0].split(";").filter { it.isNotBlank() }.forEach(d::execSQL); d.version = 1; d.execSQL("INSERT INTO setting VALUES('goal','DEEP')") }
        Store(ctx, "up.db").let { assertEquals("DEEP", it.setting("goal")); assertTrue(it.rounds().isEmpty()); it.close() }; ctx.deleteDatabase("up.db")
    }
}
