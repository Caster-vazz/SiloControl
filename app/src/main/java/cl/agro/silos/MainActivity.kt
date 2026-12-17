package cl.agro.silos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import cl.agro.silos.notifications.Notifier
import cl.agro.silos.ui.SiloApp
import cl.agro.silos.ui.theme.SiloControlTheme

class MainActivity : ComponentActivity() {

    /** Silo que se debe abrir al tocar una notificación. */
    private val pendingSiloId = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingSiloId.value = readSiloId(intent)
        setContent {
            SiloControlTheme {
                SiloApp(
                    container = (application as AgroApp).container,
                    pendingSiloId = pendingSiloId.value,
                    onPendingConsumed = { pendingSiloId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingSiloId.value = readSiloId(intent)
    }

    private fun readSiloId(intent: Intent?): Long? =
        intent?.getLongExtra(Notifier.EXTRA_SILO_ID, -1L)?.takeIf { it > 0 }
}
