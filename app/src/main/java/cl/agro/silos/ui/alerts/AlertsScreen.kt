package cl.agro.silos.ui.alerts

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.data.Alert
import cl.agro.silos.notifications.Notifier
import cl.agro.silos.ui.asDateTime
import cl.agro.silos.ui.theme.StatusCritical

@Composable
fun AlertsScreen(vm: AlertsViewModel, onAlertClick: (Long) -> Unit) {
    val alerts by vm.alerts.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificationsOn = Notifier.canNotify(context)

    Column(Modifier.fillMaxSize()) {
        if (!notificationsOn) {
            Card(
                Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Text(
                        "Las notificaciones están desactivadas. No recibirás avisos fuera de la app.",
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }) { Text("Activar") }
                }
            }
        }

        if (alerts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Sin alertas por ahora", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(alerts, key = { it.id }) { alert ->
                    AlertCard(
                        alert = alert,
                        modifier = Modifier.animateItem(),
                        onClick = {
                            vm.markRead(alert.id)
                            onAlertClick(alert.siloId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertCard(alert: Alert, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // El color de fondo cambia con animación cuando la alerta se marca como leída.
    val container by animateColorAsState(
        if (alert.isRead) MaterialTheme.colorScheme.surfaceVariant
        else StatusCritical.copy(alpha = 0.12f),
        tween(400), label = "alertBg"
    )
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Warning, contentDescription = "Alerta",
                tint = if (alert.isRead) MaterialTheme.colorScheme.onSurfaceVariant else StatusCritical
            )
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    alert.message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (alert.isRead) FontWeight.Normal else FontWeight.SemiBold
                )
                Text(
                    alert.timestamp.asDateTime() + if (alert.isRead) " · leída" else " · nueva",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
