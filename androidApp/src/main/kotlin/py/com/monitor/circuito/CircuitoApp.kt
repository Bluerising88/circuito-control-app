package py.com.monitor.circuito

import android.app.Application
import py.com.monitor.circuito.api.ApiCircuito
import py.com.monitor.circuito.sesion.GestorSesion

class CircuitoApp : Application() {
    lateinit var sesion: GestorSesion
        private set
    lateinit var api: ApiCircuito
        private set

    /** URL fija de build (producción). Solo se puede cambiar en desarrollo vía local.properties. */
    val baseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/')

    override fun onCreate() {
        super.onCreate()
        sesion = GestorSesion(this)
        api = ApiCircuito(baseUrl)
        // Limpia URL custom de versiones anteriores (campo Servidor en login).
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove(KEY_URL).apply()
    }

    companion object {
        private const val PREFS = "circuito_prefs"
        private const val KEY_URL = "base_url"
    }
}

val Application.circuito: CircuitoApp
    get() = this as CircuitoApp
