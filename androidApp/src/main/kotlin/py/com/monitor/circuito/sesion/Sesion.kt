package py.com.monitor.circuito.sesion

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.serialization.Serializable
import py.com.monitor.circuito.api.JsonApi
import py.com.monitor.circuito.api.LoginResponse

@Serializable
data class SesionGuardada(
    val token: String,
    val rol: String,
    val usuario: String?,
    val idUsuario: Long?,
    val expiraMs: Long,
)

class GestorSesion(context: Context) {

    private val prefs = try {
        val master = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context.applicationContext,
            "circuito_sesion",
            master,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    } catch (_: Exception) {
        context.applicationContext.getSharedPreferences("circuito_sesion_plano", Context.MODE_PRIVATE)
    }

    fun leer(): SesionGuardada? {
        val texto = prefs.getString(CLAVE, null) ?: return null
        return try {
            val s = JsonApi.decodeFromString(SesionGuardada.serializer(), texto)
            if (s.expiraMs > 0 && s.expiraMs < System.currentTimeMillis()) {
                cerrar()
                null
            } else {
                s
            }
        } catch (_: Exception) {
            cerrar()
            null
        }
    }

    fun guardar(login: LoginResponse) {
        val expira = System.currentTimeMillis() + (login.expiresIn ?: 43_200L) * 1000L
        val s = SesionGuardada(
            token = login.token,
            rol = login.rol,
            usuario = login.usuario,
            idUsuario = login.idUsuario,
            expiraMs = expira,
        )
        prefs.edit().putString(CLAVE, JsonApi.encodeToString(SesionGuardada.serializer(), s)).apply()
    }

    fun cerrar() {
        prefs.edit().remove(CLAVE).apply()
    }

    companion object {
        private const val CLAVE = "sesion"
    }
}
