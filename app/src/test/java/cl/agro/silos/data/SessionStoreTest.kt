package cl.agro.silos.data

import android.content.Context
import android.content.SharedPreferences
import cl.agro.silos.domain.User
import cl.agro.silos.network.SessionToken
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** SessionStore usa SharedPreferences: se simula con un mapa en memoria para probarlo sin emulador. */
class SessionStoreTest {

    private val values = mutableMapOf<String, String?>()
    private val editor = mockk<SharedPreferences.Editor>()
    private val prefs = mockk<SharedPreferences>()
    private val context = mockk<Context>()
    private lateinit var store: SessionStore

    private val user = User("supervisor@silos.cl", "Supervisor Demo", Role.SUPERVISOR)

    @Before
    fun preparar() {
        every { editor.putString(any(), any()) } answers { values[firstArg()] = secondArg(); editor }
        every { editor.clear() } answers { values.clear(); editor }
        every { editor.apply() } just Runs
        every { prefs.edit() } returns editor
        every { prefs.getString(any(), any()) } answers { values[firstArg()] ?: secondArg() }
        every { context.applicationContext } returns context
        every { context.getSharedPreferences("session", Context.MODE_PRIVATE) } returns prefs
        store = SessionStore(context)
    }

    @After
    fun limpiar() {
        SessionToken.jwt = null
    }

    @Test
    fun guardar_y_cargar_devuelve_el_mismo_usuario_y_token() {
        store.save(user, "token-abc")

        assertEquals(user, store.load())
        assertEquals("token-abc", store.loadToken())
    }

    @Test
    fun sin_sesion_guardada_no_hay_usuario_ni_token() {
        assertNull(store.load())
        assertNull(store.loadToken())
    }

    @Test
    fun un_rol_guardado_invalido_se_ignora() {
        values["email"] = "a@b.cl"
        values["name"] = "A"
        values["role"] = "ADMIN"

        assertNull(store.load())
    }

    @Test
    fun si_falta_el_nombre_no_se_restaura_la_sesion() {
        values["email"] = "a@b.cl"
        values["role"] = "OPERARIO"

        assertNull(store.load())
    }

    @Test
    fun cerrar_sesion_borra_usuario_y_token() {
        store.save(user, "token-abc")

        store.clear()

        assertNull(store.load())
        assertNull(store.loadToken())
    }

    @Test
    fun por_defecto_guarda_el_token_de_la_sesion_actual() {
        SessionToken.jwt = "jwt-en-memoria"

        store.save(user)

        assertEquals("jwt-en-memoria", store.loadToken())
    }

    @Test
    fun cada_perfil_se_restaura_con_su_rol() {
        Role.entries.forEach { role ->
            store.save(User("x@silos.cl", "X", role), null)
            assertEquals(role, store.load()?.role)
        }
    }
}
