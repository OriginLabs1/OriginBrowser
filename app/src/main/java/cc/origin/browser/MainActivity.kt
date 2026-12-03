package cc.origin.browser

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cc.origin.browser.ui.OriginApp

class MainActivity : ComponentActivity() {

    private lateinit var model: AppModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        model = AppModel(this) { finish() }
        setContent { OriginApp(model) }

        intent?.dataString?.let(model::open)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.dataString?.let(model::open)
    }

    override fun onPause() {
        model.ledger.flush()
        super.onPause()
    }

    override fun onDestroy() {
        model.close()
        super.onDestroy()
    }
}
