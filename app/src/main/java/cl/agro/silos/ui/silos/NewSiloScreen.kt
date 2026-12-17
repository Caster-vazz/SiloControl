package cl.agro.silos.ui.silos

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.ui.components.AppTextField
import cl.agro.silos.ui.components.ErrorBanner

@Composable
fun NewSiloScreen(vm: NewSiloViewModel, onSaved: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(context, if (state.isEdit) "Silo actualizado" else "Silo creado", Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Granja", style = MaterialTheme.typography.labelLarge)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.farms.forEach { farm ->
                FilterChip(
                    selected = state.farmId == farm.id,
                    onClick = { vm.onFarm(farm.id) },
                    label = { Text(farm.name) }
                )
            }
        }
        if (state.farmError != null) {
            Text(state.farmError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        AppTextField(
            value = state.code, onValueChange = vm::onCode, label = "Código del silo",
            icon = Icons.Default.Info, error = state.codeError
        )
        AppTextField(
            value = state.capacity, onValueChange = vm::onCapacity, label = "Capacidad total",
            icon = Icons.Default.Storage, error = state.capacityError,
            keyboardType = KeyboardType.Decimal, suffix = "kg"
        )
        if (!state.isEdit) {
            AppTextField(
                value = state.initial, onValueChange = vm::onInitial, label = "Nivel inicial",
                icon = Icons.Default.Edit, error = state.initialError,
                keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done,
                onDone = vm::save, suffix = "kg"
            )
        }

        ErrorBanner(state.formError)

        Button(
            onClick = vm::save,
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.saving) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text(if (state.isEdit) "Guardar cambios" else "Crear silo")
        }
    }
}
