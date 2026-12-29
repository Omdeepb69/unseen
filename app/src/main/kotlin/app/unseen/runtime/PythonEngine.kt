package app.unseen.runtime

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import android.os.Parcel
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.BufferedWriter
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

private val instance = AtomicInteger()

/**
 * Talks to the isolated interpreter. One request runs at a time. If the interpreter goes silent for
 * longer than the request allows, its process is killed and the next request gets a fresh one.
 */
class PythonEngine(private val context: Context, private val memoryMb: Int = 384) {
    private val gate = Mutex()
    /** False while a program is running, so that completion never queues behind it. */
    val idle get() = !gate.isLocked
    @Volatile private var link: Link? = null

    private class Link(val connection: ServiceConnection, val binder: IBinder, val writer: BufferedWriter, val events: Channel<JSONObject>)

    private suspend fun connect(): Link {
        link?.let { if (it.binder.isBinderAlive && !it.events.isClosedForReceiveCompat()) return it else drop() }
        repeat(2) {
            try { return open() } catch (e: CancellationException) { throw e } catch (_: Exception) { delay(150) }
        }
        return open()
    }

    /** Starts a fresh interpreter process. If this fails or is cancelled part-way, nothing is left running. */
    private suspend fun open(): Link {
        val bound = CompletableDeferred<IBinder>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder) { bound.complete(service) }
            override fun onServiceDisconnected(name: ComponentName?) { bound.completeExceptionally(IllegalStateException("runner died")) }
        }
        var fresh: Link? = null
        try {
            withContext(Dispatchers.Main) {
                val intent = Intent(context, RunnerService::class.java)
                // A named instance gets its own process, so a fresh start never meets a dying one.
                val ok = if (Build.VERSION.SDK_INT >= 29)
                    context.bindIsolatedService(intent, Context.BIND_AUTO_CREATE, "run${instance.incrementAndGet()}", context.mainExecutor, connection)
                else context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
                check(ok) { "Could not start the Python process" }
            }
            val binder = withTimeoutOrNull(20_000) { bound.await() } ?: error("The Python process did not start")
            val toPython = ParcelFileDescriptor.createPipe()
            val fromPython = ParcelFileDescriptor.createPipe()
            val data = Parcel.obtain()
            try {
                data.writePipe(toPython[0]); data.writePipe(fromPython[1]); data.writeInt(memoryMb)
                binder.transact(RunnerService.START, data, null, IBinder.FLAG_ONEWAY)
            } finally {
                data.recycle(); toPython[0].close(); fromPython[1].close()
            }
            val events = Channel<JSONObject>(Channel.UNLIMITED)
            thread(name = "python-events", isDaemon = true) {
                try {
                    ParcelFileDescriptor.AutoCloseInputStream(fromPython[0]).bufferedReader().useLines { lines ->
                        lines.forEach { events.trySend(JSONObject(it)) }
                    }
                } catch (_: Exception) {
                }
                events.close()
            }
            fresh = Link(connection, binder, ParcelFileDescriptor.AutoCloseOutputStream(toPython[1]).bufferedWriter(), events)
            val ready = withTimeoutOrNull(20_000) { events.receiveCatching().getOrNull() }
            check(ready?.optString("t") == "ready") { "Python did not start" }
            link = fresh
            return fresh
        } catch (e: Throwable) {
            close(connection, fresh)
            throw e
        }
    }

    private suspend fun close(connection: ServiceConnection, l: Link?) = withContext(NonCancellable) {
        if (l != null) {
            runCatching {
                val data = Parcel.obtain()
                l.binder.transact(RunnerService.KILL, data, null, IBinder.FLAG_ONEWAY)
                data.recycle()
            }
            runCatching { l.writer.close() }
        }
        withContext(Dispatchers.Main) { runCatching { context.unbindService(connection) } }
        Unit
    }

    private suspend fun drop() { val old = link ?: return; link = null; close(old.connection, old) }

    /**
     * Sends [request] and passes each event to [onEvent]. [silenceMs] is how long the interpreter may
     * go without any event. Cancelling the coroutine stops the program by killing the process.
     */
    suspend fun send(request: JSONObject, silenceMs: Long = 14_000, onEvent: suspend (JSONObject) -> Unit) = withContext(Dispatchers.IO) {
        gate.withLock {
            var finished = false
            try {
                val l = connect()
                l.writer.write(request.toString()); l.writer.write("\n"); l.writer.flush()
                while (true) {
                    val result = withTimeoutOrNull(silenceMs) { l.events.receiveCatching() }
                    val event = result?.getOrNull()
                    if (event == null) {
                        val reason = if (result == null) "timeout" else "memory"
                        onEvent(killed(request.optString("op"), reason))
                        return@withLock
                    }
                    if (event.optString("t") == "end") { finished = true; return@withLock }
                    onEvent(event)
                }
            } finally {
                if (!finished) drop()
            }
        }
    }

    suspend fun collect(request: JSONObject, silenceMs: Long = 14_000): List<JSONObject> =
        ArrayList<JSONObject>().also { all -> send(request, silenceMs) { all += it } }

    /** Starts Python ahead of need. Runs outside any screen, so leaving a screen never interrupts a start. */
    fun warmUp(scope: CoroutineScope) { if (idle && link == null) scope.launch { runCatching { collect(JSONObject().put("op", "ping")) } } }

    suspend fun shutDown() = gate.withLock { drop() }

    private fun killed(op: String, reason: String): JSONObject {
        val why = if (reason == "timeout") "The program ignored the time limit, so its process was closed. A single very long built-in call can cause this."
        else "The Python process was closed by the system, usually because it asked for too much memory."
        val error = JSONObject().put("type", if (reason == "timeout") "TimeLimit" else "MemoryError").put("msg", "Process stopped").put("why", why)
            .put("habit", if (reason == "timeout") "termination" else "space")
        return JSONObject().put("t", if (op == "judge") "verdict" else "done").put("v", reason).put("status", reason).put("ms", 0).put("error", error)
    }
}

@OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
private fun <T> Channel<T>.isClosedForReceiveCompat() = isClosedForReceive
