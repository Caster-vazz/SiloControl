package cl.agro.silos.ui.silos

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.data.Silo
import cl.agro.silos.data.SiloStatus
import cl.agro.silos.data.percent
import cl.agro.silos.data.status
import cl.agro.silos.ui.asDateTime
import cl.agro.silos.ui.asKg
import cl.agro.silos.ui.asPercent
import cl.agro.silos.ui.components.LevelBar
import cl.agro.silos.ui.components.StatusChip
import cl.agro.silos.ui.theme.statusColor
import cl.agro.silos.ui.theme.statusLabel

@Composable
fun SilosScreen(
    vm: SilosViewModel,
    canCreate: Boolean,
    onSiloClick: (Long) -> Unit,
    onNewSilo: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { FilterRow(selected = state.filter, onSelect = vm::onFilter) }
                IconButton(onClick = vm::refresh, enabled = !state.syncing) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar desde el servidor")
                }
            }

            if (state.syncError != null && state.groups.isNotEmpty()) {
                Text(
                    "${state.syncError}. Mostrando los últimos datos guardados.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.groups.isEmpty() && state.syncError != null -> Box(
                    Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(state.syncError.orEmpty(), color = MaterialTheme.colorScheme.error)
                        Button(onClick = vm::refresh) { Text("Reintentar") }
                    }
                }
                state.groups.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay silos con este filtro", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.groups.forEach { group ->
                        item(key = "farm-${group.farm.id}") {
                            Column(Modifier.padding(top = 8.dp)) {
                                Text(group.farm.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    group.farm.region,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        items(group.silos, key = { it.id }) { silo ->
                            SiloCard(silo, onClick = { onSiloClick(silo.id) }, modifier = Modifier.animateItem())
                        }
                    }
                }
            }
        }

        if (canCreate) {
            ExtendedFloatingActionButton(
                onClick = onNewSilo,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo silo") },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }
}

@Composable
private fun FilterRow(selected: SiloStatus?, onSelect: (SiloStatus?) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("Todos") })
        SiloStatus.entries.forEach { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(if (selected == status) null else status) },
                label = { Text(statusLabel(status)) }
            )
        }
    }
}

@Composable
private fun SiloCard(silo: Silo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val status = silo.status()
    Card(
        modifier = modifier.fillMaxWidth().animateContentSize().clickable(onClick = onClick),
        border = BorderStroke(1.5.dp, statusColor(status).copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Silo ${silo.code}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                StatusChip(status)
            }
            LevelBar(silo.percent(), status)
            Text(
                "${silo.percent().asPercent()} · ${silo.currentKg.asKg()} de ${silo.capacityKg.asKg()}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Actualizado ${silo.updatedAt.asDateTime()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
