package py.com.monitor.circuito

import android.app.Application
import py.com.monitor.circuito.api.ApiCircuito
import py.com.monitor.circuito.sesion.GestorSesion

class CircuitoApp : Application() {
    lateinit var sesion: GestorSesion
        private set
    lateinit var api: ApiCircuito
        private set

    /** Base URL editable en runtime (pantalla de login / ajustes). */
    var baseUrl: String = BuildConfig.API_BASE_URL
        set(value) {
            field = value.trimEnd('/')
            if (::api.isInitialized) api.cerrar()
            api = ApiCircuito(field)
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_URL, field).apply()
        }

    override fun onCreate() {
        super.onCreate()
        sesion = GestorSesion(this)
        val guardada = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_URL, null)
        baseUrl = guardada?.takeIf { it.isNotBlank() } ?: BuildConfig.API_BASE_URL
    }

    companion object {
        private const val PREFS = "circuito_prefs"
        private const val KEY_URL = "base_url"
    }
}

val Application.circuito: CircuitoApp
    get() = this as CircuitoApp
