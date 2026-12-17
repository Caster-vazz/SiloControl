package cl.agro.silos.data

import android.content.Context
import cl.agro.silos.domain.User
import cl.agro.silos.network.SessionToken

/** Persistencia local de la sesión (SharedPreferences): la app recuerda el perfil al reabrir. */
class SessionStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(user: User, token: String? = SessionToken.jwt) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_NAME, user.name)
            .putString(KEY_ROLE, user.role.name)
            .apply()
    }

    fun load(): User? {
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        val role = runCatching { Role.valueOf(prefs.getString(KEY_ROLE, "") ?: "") }.getOrNull()
            ?: return null
        return User(email, name, role)
    }

    /** Token JWT guardado, para no pedir login otra vez al reabrir la app. */
    fun loadToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun clear() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "name"
        const val KEY_ROLE = "role"
        const val KEY_TOKEN = "token"
    }
}
