package cl.agro.silos.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.agro.silos.domain.User
import cl.agro.silos.ui.components.AppTextField
import cl.agro.silos.ui.components.ErrorBanner

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(vm: LoginViewModel, onLoggedIn: (User) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.user) { state.user?.let(onLoggedIn) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Icon(
            Icons.Default.Storage,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text("SiloControl", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Monitoreo de alimento en silos",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        AppTextField(
            value = state.email,
            onValueChange = vm::onEmailChange,
            label = "Correo",
            icon = Icons.Default.Email,
            error = state.emailError,
            keyboardType = KeyboardType.Email
        )
        AppTextField(
            value = state.password,
            onValueChange = vm::onPasswordChange,
            label = "Contraseña",
            icon = Icons.Default.Lock,
            error = state.passwordError,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onDone = vm::submit,
            isPassword = true
        )

        Spacer(Modifier.height(4.dp))
        Text(
            "Selecciona tu rol activo",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )
        // FlowRow evita que los 4 chips se corten en pantallas pequeñas
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            vm.availableRoles.forEach { role ->
                FilterChip(
                    selected = state.selectedRole == role,
                    onClick = { vm.onRoleSelected(role) },
                    label = { Text(role.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        ErrorBanner(state.authError)

        Button(
            onClick = vm::submit,
            enabled = !state.loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.loading) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Ingresar")
            }
        }
    }
}