package cl.agro.silos

import android.app.Application
import android.content.Context
import cl.agro.silos.data.AppDatabase
import cl.agro.silos.data.RoomTransactionRunner
import cl.agro.silos.data.SessionStore
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.data.WeatherRepository
import cl.agro.silos.domain.AuthService
import cl.agro.silos.network.RetrofitClient
import cl.agro.silos.network.SessionToken
import cl.agro.silos.notifications.Notifier

/** Contenedor de dependencias manual (sin Hilt): una sola instancia por proceso. */
class AppContainer(context: Context) {
    val notifier = Notifier(context)
    private val database = AppDatabase.get(context)
    val repository = SiloRepository(
        dao = database.dao(),
        api = RetrofitClient.inventarioApi,
        notifier = notifier,
        tx = RoomTransactionRunner(database)
    )
    val weather = WeatherRepository(RetrofitClient.weatherApi)
    val session = SessionStore(context)
    val auth = AuthService()
}

class AgroApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notifier.createChannel()
        // Si había una sesión guardada, se restaura el token para seguir llamando a los microservicios.
        SessionToken.jwt = container.session.loadToken()
    }
}
