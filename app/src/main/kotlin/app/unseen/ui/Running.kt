package app.unseen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.unseen.AppState
import app.unseen.data.text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class Failure(val type: String, val msg: String, val line: Int?, val why: String, val habit: String, val trace: List<String>) {
    companion object {
        fun of(o: JSONObject?): Failure? = o?.let {
            val t = it.optJSONArray("trace")
            Failure(it.text("type"), it.text("msg"), if (it.isNull("line") || !it.has("line")) null else it.getInt("line"), it.text("why"), it.text("habit"),
                if (t == null) emptyList() else List(t.length()) { i -> t.getJSONObject(i).let { f -> "line ${f.optInt("line")} in ${f.text("fn")}: ${f.text("src")}" } })
        }
    }
}

class CaseResult(val ok: Boolean, val tag: String, val args: String, val want: String, val got: String?, val ms: Double, val error: Failure?, val visible: Boolean, val printed: String, val call: String)
class ScalePoint(val n: Int, val mine: Double, val ref: Double, val over: Boolean)
class Verdict(val v: String, val passed: Int, val total: Int, val tag: String, val slope: Double?, val refSlope: Double?, val limitN: Int?, val error: Failure?)

/** Runs one thing at a time for a screen and holds what came back. Leaving the screen stops the program. */
class Runner(private val app: AppState, private val scope: CoroutineScope) {
    var running by mutableStateOf(""); private set
    var output by mutableStateOf("")
    var status by mutableStateOf(""); private set
    var failure by mutableStateOf<Failure?>(null); private set
    var millis by mutableStateOf(0.0); private set
    val cases = mutableStateListOf<CaseResult>()
    val scale = mutableStateListOf<ScalePoint>()
    var verdict by mutableStateOf<Verdict?>(null); private set
    var trace by mutableStateOf<Trace?>(null)
    private var job: Job? = null

    fun clear() { output = ""; status = ""; failure = null; cases.clear(); scale.clear(); verdict = null; trace = null }
    fun stop() { job?.cancel(); if (running.isNotEmpty()) { running = ""; status = "stopped" } }

    private fun launch(what: String, request: JSONObject, silence: Long, done: () -> Unit = {}) {
        job?.cancel()
        clear(); running = what
        job = scope.launch {
            try {
                val buffer = StringBuilder()
                app.python.send(request, silence) { e -> withContext(Dispatchers.Main) { event(e, buffer) } }
                running = ""; done()
            } catch (e: CancellationException) { throw e } catch (e: Exception) {
                running = ""; status = "error"; failure = Failure("Python did not start", e.message ?: "", null, "Close other apps to free memory, then try again.", "", emptyList())
            }
        }
    }

    private fun event(e: JSONObject, buffer: StringBuilder) {
        when (e.getString("t")) {
            "out", "err" -> { buffer.append(e.getString("s")); output = if (buffer.length > 40_000) buffer.takeLast(40_000).toString() else buffer.toString() }
            "done" -> { status = e.text("status"); millis = e.optDouble("ms", 0.0); failure = Failure.of(e.optJSONObject("error")) }
            "case" -> cases += CaseResult(e.getBoolean("ok"), e.text("tag"), e.text("args"), e.text("want"), if (e.isNull("got")) null else e.text("got"), e.optDouble("ms", 0.0), Failure.of(e.optJSONObject("error")), e.optBoolean("visible"), e.text("printed"), e.text("call"))
            "scale" -> scale += ScalePoint(e.getInt("n"), e.getDouble("mine"), e.getDouble("ref"), e.getBoolean("over"))
            "verdict" -> { verdict = Verdict(e.getString("v"), e.optInt("passed"), e.optInt("total"), e.text("tag"), e.num("slope"), e.num("ref_slope"), if (e.isNull("limit_n") || !e.has("limit_n")) null else e.getInt("limit_n"), Failure.of(e.optJSONObject("error"))); status = e.getString("v"); failure = verdict?.error }
            "trace" -> { trace = Trace.of(e); failure = Failure.of(e.optJSONObject("error")); output = e.text("out"); status = e.text("status") }
            "fatal" -> { status = "error"; failure = Failure("Runner error", e.text("msg"), null, "This is a fault in the app, not in your code.", "", emptyList()) }
        }
    }

    private fun JSONObject.num(k: String) = if (isNull(k) || !has(k)) null else getDouble(k)

    fun run(files: Map<String, String>, stdin: String = "", limit: Int = 10_000, done: () -> Unit = {}) =
        launch("run", JSONObject().put("op", "run").put("files", JSONObject(files as Map<*, *>)).put("stdin", stdin).put("timeout_ms", limit), limit + 3000L, done)
    fun judge(src: String, tests: String, reference: String, mode: String, args: List<String> = emptyList(), custom: String = "", done: (Verdict) -> Unit = {}) =
        launch(mode, JSONObject().put("op", "judge").put("src", src).put("tests", tests).put("reference", reference).put("mode", mode).put("custom", custom)
            .put("arg_names", org.json.JSONArray(args)).put("timeout_ms", 4000), 20_000) { verdict?.let(done) }
    fun trace(files: Map<String, String>, stdin: String = "", tests: String = "", call: String = "", done: () -> Unit = {}) =
        launch("trace", JSONObject().put("op", "trace").put("files", JSONObject(files as Map<*, *>)).put("stdin", stdin).apply { if (call.isNotEmpty()) { put("tests", tests); put("call", call) } }, 14_000, done)
}

@Composable
fun rememberRunner(): Runner { val app = LocalApp.current; val scope = rememberCoroutineScope(); return remember { Runner(app, scope) } }

@Composable
fun FailureView(f: Failure, modifier: Modifier = Modifier) {
    val c = Ui.c
    Column(modifier.fillMaxWidth().background(c.wrong).padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
        Txt(f.type + (f.line?.let { " on line $it" } ?: ""), Type.strong, c.on)
        if (f.msg.isNotEmpty()) Txt(f.msg, Type.code, c.on)
        if (f.why.isNotEmpty()) { Gap(8.dp); Txt(f.why, Type.body, c.on) }
        if (f.trace.size > 1) { Gap(10.dp); Txt("How it got there", Type.small, c.on); f.trace.forEach { Txt(it, Type.code.copy(fontSize = Type.small.fontSize), c.on, max = 2) } }
    }
}

@Composable
fun Output(r: Runner, modifier: Modifier = Modifier) {
    val c = Ui.c
    Column(modifier.fillMaxWidth()) {
        if (r.output.isNotEmpty()) SelectionContainer {
            BasicText(r.output.trimEnd('\n'), Modifier.fillMaxWidth().background(c.raised).horizontalScroll(rememberScrollState()).padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }, Type.code.copy(color = c.ink))
        }
        r.failure?.let { FailureView(it) }
        if (r.running == "run") Label("Running", modifier = Modifier.padding(16.dp))
        else if (r.status == "ok" && r.output.isEmpty()) Label("Finished. The program printed nothing.", modifier = Modifier.padding(16.dp))
        if (r.status == "ok") Label("Finished in %.1f ms".format(r.millis), modifier = Modifier.padding(16.dp, 8.dp))
        if (r.status == "stopped") Label("Stopped.", modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun RunRow(content: @Composable () -> Unit) = Row(Modifier.fillMaxWidth()) { content() }
