package cl.agro.silos.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.Role
import cl.agro.silos.data.SessionStore
import cl.agro.silos.domain.AuthService
import cl.agro.silos.domain.User
import cl.agro.silos.domain.Validators
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val selectedRole: Role? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val authError: String? = null,
    val loading: Boolean = false,
    val user: User? = null
)

class LoginViewModel(
    private val auth: AuthService,
    private val session: SessionStore
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    val demoCredentials get() = auth.demoCredentials
    val availableRoles = Role.entries

    fun onEmailChange(value: String) = _state.update {
        it.copy(email = value, emailError = Validators.email(value), authError = null)
    }

    fun onPasswordChange(value: String) = _state.update {
        it.copy(password = value, passwordError = Validators.password(value), authError = null)
    }

    fun onRoleSelected(role: Role) = _state.update {
        it.copy(selectedRole = role, authError = null)
    }

    fun submit() {
        val current = _state.value
        if (current.loading) return

        val cleanEmail = current.email.trim()
        val emailError = Validators.email(cleanEmail)
        val passwordError = Validators.password(current.password)
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(loading = true, authError = null) }
            delay(600)
            auth.login(cleanEmail, current.password)
                .onSuccess { user ->
                    val chosenRole = current.selectedRole
                    val finalUser = if (chosenRole != null) user.copy(role = chosenRole) else user
                    session.save(finalUser)
                    _state.update { st -> st.copy(loading = false, user = finalUser) }
                }
                .onFailure { e ->
                    _state.update { st -> st.copy(loading = false, authError = e.message) }
                }
        }
    }
}