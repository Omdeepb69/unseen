package app.unseen

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.unseen.runtime.PythonEngine
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The sandbox claims, checked on a real device: it runs, it is contained, and it recovers. */
@RunWith(AndroidJUnit4::class)
class PythonEngineTest {
    private val engine = PythonEngine(InstrumentationRegistry.getInstrumentation().targetContext)

    @org.junit.After fun close() = runBlocking { engine.shutDown() }

    private fun run(source: String, stdin: String = "", timeout: Int = 4000): Pair<String, JSONObject> = runBlocking {
        val events = engine.collect(
            JSONObject().put("op", "run").put("files", JSONObject().put("main.py", source)).put("stdin", stdin).put("timeout_ms", timeout),
            silenceMs = timeout + 2500L)
        events.filter { it.getString("t") == "out" }.joinToString("") { it.getString("s") } to events.last { it.getString("t") == "done" }
    }

    @Test fun runsRealPython() = assertEquals("[1, 1, 2, 3]\n3.14\n", run("import heapq, sys\nprint(heapq.nsmallest(4,[3,1,2,1]))\nprint('%d.%d' % sys.version_info[:2])").first)

    @Test fun importsTheWholeLearnerLibrary() = assertEquals("ok\n", run(
        "import math,cmath,random,decimal,fractions,statistics,datetime,json,re,string,itertools,functools,collections,bisect,heapq,typing,dataclasses,enum,copy,array,struct,hashlib,unicodedata,zlib,textwrap,time,operator,queue\nprint('ok')").first)

    @Test fun cannotReadAppData() {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.dataDir.path
        val (out, _) = run("import os\ntry:\n    print(os.listdir('$dir'))\nexcept OSError as e:\n    print(type(e).__name__)")
        assertTrue(out, out in setOf("PermissionError\n", "FileNotFoundError\n"))
    }

    @Test fun cannotOpenSockets() {
        val (out, _) = run("try:\n    import _socket\n    _socket.socket()\n    print('open')\nexcept Exception as e:\n    print('blocked')")
        assertEquals("blocked\n", out)
    }

    @Test fun stopsInfiniteLoop() {
        val (_, done) = run("n = 0\nwhile True:\n    n += 1", timeout = 800)
        assertEquals("timeout", done.getString("status"))
        assertTrue(done.getJSONObject("error").getInt("line") in 2..3)
    }

    @Test fun killsUninterruptibleCodeAndRecovers() {
        val (_, done) = run("x = 9 ** (9 ** 9)", timeout = 500)
        assertEquals("timeout", done.getString("status"))
        assertEquals("alive\n", run("print('alive')").first)
    }

    @Test fun survivesMemoryBomb() {
        val (_, done) = run("a = []\nwhile True:\n    a.append([0] * 1000000)", timeout = 8000)
        assertEquals("memory", done.getString("status"))
        assertEquals("alive\n", run("print('alive')").first)
    }

    @Test fun cancellingMidStartLeavesNoProcess() = runBlocking {
        fun alive() = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("ps -A -o NAME").let { android.os.ParcelFileDescriptor.AutoCloseInputStream(it).bufferedReader().readLines().count { l -> ":python" in l } }
        val before = alive()
        repeat(8) { i -> val e = PythonEngine(InstrumentationRegistry.getInstrumentation().targetContext); val job = launch(kotlinx.coroutines.Dispatchers.Default) { e.collect(JSONObject().put("op", "ping")) }; kotlinx.coroutines.delay(i * 40L); job.cancel(); job.join() }
        kotlinx.coroutines.delay(1500); assertTrue("leaked ${alive() - before}", alive() <= before)
    }

    @Test fun deepRecursionWorks() = assertEquals("50000\n", run("import sys\nsys.setrecursionlimit(200000)\ndef f(n): return 0 if n == 0 else 1 + f(n-1)\nprint(f(50000))").first)
}
