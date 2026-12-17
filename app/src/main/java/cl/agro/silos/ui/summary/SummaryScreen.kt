package cl.agro.silos.ui.summary

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.ui.asKg
import cl.agro.silos.ui.asPercent
import cl.agro.silos.ui.components.LevelBar
import cl.agro.silos.ui.theme.StatusCritical
import cl.agro.silos.ui.theme.StatusNormal
import cl.agro.silos.ui.theme.StatusWarning

@Composable
fun SummaryScreen(vm: SummaryViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Existencias totales", style = MaterialTheme.typography.titleMedium)
                    Text(state.percent.asPercent(), style = MaterialTheme.typography.headlineMedium)
                    LevelBar(state.percent, state.status)
                    Text("${state.currentKg.asKg()} de ${state.capacityKg.asKg()}")
                    Text(
                        "Consumo últimos 7 días: ${state.consumption7dKg.asKg()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Counter("Normal", state.normal, StatusNormal, Color.White, Modifier.weight(1f))
                Counter("Advertencia", state.warning, StatusWarning, Color.Black, Modifier.weight(1f))
                Counter("Crítico", state.critical, StatusCritical, Color.White, Modifier.weight(1f))
            }
        }

        item { Text("Por granja", style = MaterialTheme.typography.titleMedium) }

        items(state.farms, key = { it.farm.id }) { f ->
            Card(Modifier.fillMaxWidth().animateItem()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(f.farm.name, fontWeight = FontWeight.SemiBold)
                        Text(f.percent.asPercent())
                    }
                    LevelBar(f.percent, f.status)
                    Text(
                        "${f.siloCount} silos · ${f.critical} críticos · consumo 7 días: ${f.consumption7dKg.asKg()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Contador con número animado (sube desde 0 al abrir la pantalla). */
@Composable
private fun Counter(label: String, value: Int, color: Color, onColor: Color, modifier: Modifier = Modifier) {
    val animated by animateIntAsState(value, tween(800), label = "counter")
    Card(modifier, colors = CardDefaults.cardColors(containerColor = color, contentColor = onColor)) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$animated", style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
