package app.unseen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import app.unseen.ui.LocalAnswer
import app.unseen.ui.Root
import app.unseen.ui.UnseenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = (application as UnseenApp).state
        open(intent)
        LocalAnswer.record = { concept, ok, sure -> state.answered(concept, ok, sure) }
        setContent {
            val dark = when (state.prefs.theme) { ThemeChoice.SYSTEM -> isSystemInDarkTheme(); ThemeChoice.DARK -> true; ThemeChoice.LIGHT -> false }
            SideEffect {
                val clear = android.graphics.Color.TRANSPARENT
                val style = if (dark) SystemBarStyle.dark(clear) else SystemBarStyle.light(clear, clear)
                enableEdgeToEdge(style, style)
            }
            UnseenTheme(state.prefs) { Root(state) }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) { super.onNewIntent(intent); open(intent) }

    private fun open(intent: android.content.Intent?) {
        if (!BuildConfig.DEBUG) return
        val route = intent?.getStringExtra("route") ?: return
        (application as UnseenApp).state.let { if (!it.onboarded) it.finishOnboarding() }
        app.unseen.ui.Door.route.value = route
    }
}
