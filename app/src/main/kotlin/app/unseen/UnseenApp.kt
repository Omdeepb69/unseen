package app.unseen

import android.app.Application
import android.content.ComponentCallbacks2
import app.unseen.data.Content
import app.unseen.data.Store
import app.unseen.runtime.PythonEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class UnseenApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val python by lazy { PythonEngine(this) }
    val state by lazy { AppState(Content.from(assets), Store(this), python, scope) }

    /** The interpreter holds about 40 MB. Give it back when the app is out of sight; it restarts in a moment. */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN && python.idle) scope.launch { if (python.idle) python.shutDown() }
    }
}
