package cl.agro.silos.ui.silos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.data.Movement
import cl.agro.silos.data.MovementType
import cl.agro.silos.data.percent
import cl.agro.silos.data.status
import cl.agro.silos.ui.asDateTime
import cl.agro.silos.ui.asKg
import cl.agro.silos.ui.asPercent
import cl.agro.silos.ui.components.LevelBar
import cl.agro.silos.ui.components.LevelChart
import cl.agro.silos.ui.components.PhotoThumb
import cl.agro.silos.ui.components.ErrorBanner
import cl.agro.silos.ui.components.StatusChip

@Composable
fun SiloDetailScreen(
    vm: SiloDetailViewModel,
    canRegister: Boolean,
    canEdit: Boolean,
    onRegister: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val silo = state.silo
    var confirmDelete by remember { mutableStateOf(false) }

    // Tras eliminar el silo en el servidor, se vuelve a la lista.
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted() }

    if (silo == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.loading) CircularProgressIndicator() else Text("Silo no encontrado")
        }
        return
    }

    val status = silo.status()

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eliminar silo ${silo.code}") },
            text = { Text("Se borrarán también sus movimientos y alertas. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.delete() }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Silo ${silo.code}", style = MaterialTheme.typography.titleLarge)
                        StatusChip(status)
                    }
                    Text(silo.percent().asPercent(), style = MaterialTheme.typography.headlineMedium)
                    LevelBar(silo.percent(), status)
                    Text(
                        "${silo.currentKg.asKg()} de ${silo.capacityKg.asKg()}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "Última actualización: ${silo.updatedAt.asDateTime()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (canRegister) {
                        Button(onClick = onRegister, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Registrar movimiento")
                        }
                    }
                    if (canEdit) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Editar")
                            }
                            OutlinedButton(
                                onClick = { confirmDelete = true },
                                enabled = !state.deleting,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    ErrorBanner(state.actionError)
                }
            }
        }

        item { WeatherCard(state.weather, state.farmName, onRetry = vm::loadWeather) }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Historial de nivel", style = MaterialTheme.typography.titleMedium)
                    LevelChart(state.chartPoints, silo.capacityKg)
                    Text(
                        "Líneas punteadas: 15 % (crítico) y 30 % (advertencia)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Text("Movimientos", style = MaterialTheme.typography.titleMedium) }

        if (state.movements.isEmpty()) {
            item { Text("Aún no hay movimientos registrados", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(state.movements, key = { it.id }) { movement ->
                Column(Modifier.animateItem()) {
                    MovementRow(movement)
                    HorizontalDivider()
                }
            }
        }
    }
}

private fun iconFor(type: MovementType): ImageVector = when (type) {
    MovementType.CARGA -> Icons.Default.Add
    MovementType.DESCARGA -> Icons.Default.Remove
    MovementType.CONSUMO -> Icons.Default.Restaurant
}

private fun labelFor(type: MovementType) = when (type) {
    MovementType.CARGA -> "Carga"
    MovementType.DESCARGA -> "Descarga"
    MovementType.CONSUMO -> "Consumo"
}

@Composable
private fun MovementRow(movement: Movement, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(iconFor(movement.type), contentDescription = labelFor(movement.type), tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(
                "${labelFor(movement.type)} · ${movement.kg.asKg()}",
                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium
            )
            Text(
                "Quedó en ${movement.resultingKg.asKg()} · ${movement.timestamp.asDateTime()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        movement.photoUri?.let { PhotoThumb(it, Modifier.size(48.dp)) }
    }
}

@Composable
private fun WeatherCard(weather: WeatherUi, farmName: String?, onRetry: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (farmName != null) "Clima en $farmName" else "Clima de la granja",
                style = MaterialTheme.typography.titleMedium
            )
            when (weather) {
                WeatherUi.Loading -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                is WeatherUi.Ok -> {
                    val w = weather.weather
                    Text("${"%.1f".format(w.temperatureC)} °C", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        listOfNotNull(
                            w.humidityPercent?.let { "Humedad ${it.toInt()} %" },
                            w.windKmh?.let { "Viento ${it.toInt()} km/h" },
                            w.precipitationMm?.let { "Lluvia ${"%.1f".format(it)} mm" }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Fuente: Open-Meteo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is WeatherUi.Failed -> {
                    Text(weather.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onRetry) { Text("Reintentar") }
                }
            }
        }
    }
}
