package cl.agro.silos.ui.movement

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.data.MovementType
import cl.agro.silos.device.CameraHelper
import cl.agro.silos.ui.asKg
import cl.agro.silos.ui.components.AppTextField
import cl.agro.silos.ui.components.ErrorBanner
import cl.agro.silos.ui.components.PhotoThumb

@Composable
fun MovementScreen(vm: MovementViewModel, onSaved: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Cámara: si el usuario cancela, se descarta la foto pendiente.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        if (!taken) vm.clearPhoto()
    }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            Toast.makeText(context, "Movimiento registrado", Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    val silo = state.silo
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (silo != null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Silo ${silo.code}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Nivel actual: ${silo.currentKg.asKg()} de ${silo.capacityKg.asKg()}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Text("Tipo de movimiento", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MovementType.entries.forEach { type ->
                FilterChip(
                    selected = state.type == type,
                    onClick = { vm.onTypeChange(type) },
                    label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        AppTextField(
            value = state.kgText,
            onValueChange = vm::onKgChange,
            label = "Cantidad",
            icon = Icons.Default.Edit,
            error = state.kgError,
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done,
            onDone = vm::save,
            suffix = "kg"
        )

        Text("Evidencia (opcional)", style = MaterialTheme.typography.labelLarge)
        val photo = state.photoUri
        if (photo == null) {
            OutlinedButton(
                onClick = {
                    val uri: Uri = CameraHelper.newPhotoUri(context)
                    vm.onPhotoPending(uri.toString())
                    try {
                        camera.launch(uri)
                    } catch (e: ActivityNotFoundException) {
                        vm.clearPhoto()
                        vm.onCameraError("Este dispositivo no tiene una app de cámara disponible")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tomar foto del silo")
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PhotoThumb(photo, Modifier.size(96.dp))
                Text("Foto adjunta", Modifier.weight(1f))
                IconButton(onClick = vm::clearPhoto) {
                    Icon(Icons.Default.Close, contentDescription = "Quitar foto")
                }
            }
        }

        ErrorBanner(state.formError)

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = vm::save,
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.saving) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("Guardar movimiento")
        }
    }
}
