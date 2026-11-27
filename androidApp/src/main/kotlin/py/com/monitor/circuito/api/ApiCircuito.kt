package py.com.monitor.circuito.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

val JsonApi = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = false
}

sealed interface Respuesta<out T> {
    data class Ok<T>(val valor: T) : Respuesta<T>
    data class Fallo(val http: Int, val mensaje: String) : Respuesta<Nothing>
    data class SinConexion(val detalle: String?) : Respuesta<Nothing>
}

class ApiCircuito(baseUrl: String) {

    private val base = baseUrl.trimEnd('/') + "/api/circuito-app/v1"

    private val http = HttpClient(Android) {
        expectSuccess = false
        install(ContentNegotiation) { json(JsonApi) }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }
    }

    suspend fun login(usuario: String, clave: String): Respuesta<LoginResponse> = pedir {
        post("$base/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(usuario, clave))
        }
    }

    suspend fun pendientesChecklist(token: String): Respuesta<List<CicloDto>> = pedir {
        get("$base/checklist/pendientes") {
            bearerAuth(token)
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
    }

    suspend fun guardarChecklist(token: String, body: ChecklistRequest): Respuesta<CicloDto> = pedir {
        post("$base/checklist") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend fun listarFotosChecklist(token: String, idCiclo: Long): Respuesta<List<FotoChecklistDto>> = pedir {
        get("$base/checklist/$idCiclo/fotos") {
            bearerAuth(token)
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
    }

    suspend fun subirFotosChecklist(
        token: String,
        idCiclo: Long,
        archivos: List<Pair<String, ByteArray>>,
        campo: String? = null,
    ): Respuesta<List<FotoChecklistDto>> = pedir {
        post("$base/checklist/$idCiclo/fotos") {
            bearerAuth(token)
            setBody(
                MultiPartFormDataContent(
                    formData {
                        if (!campo.isNullOrBlank()) {
                            append("campo", campo)
                        }
                        archivos.forEachIndexed { i, (nombre, bytes) ->
                            append(
                                "files",
                                bytes,
                                Headers.build {
                                    append(HttpHeaders.ContentType, "image/jpeg")
                                    append(
                                        HttpHeaders.ContentDisposition,
                                        "filename=\"${nombre.ifBlank { "foto$i.jpg" }}\"",
                                    )
                                },
                            )
                        }
                    },
                ),
            )
        }
    }

    suspend fun borrarFotoChecklist(token: String, idCiclo: Long, idFoto: Long): Respuesta<Unit> {
        val respuesta = try {
            http.delete("$base/checklist/$idCiclo/fotos/$idFoto") {
                bearerAuth(token)
                header(HttpHeaders.Accept, ContentType.Application.Json.toString())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Respuesta.SinConexion(e.message)
        }
        if (!respuesta.status.isSuccess()) return fallo(respuesta)
        return Respuesta.Ok(Unit)
    }

    suspend fun bytesFotoChecklist(token: String, idFoto: Long): Respuesta<ByteArray> {
        val respuesta = try {
            http.get("$base/checklist/fotos/$idFoto") {
                bearerAuth(token)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Respuesta.SinConexion(e.message)
        }
        if (!respuesta.status.isSuccess()) return fallo(respuesta)
        return try {
            Respuesta.Ok(respuesta.readRawBytes())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Respuesta.Fallo(respuesta.status.value, MSG_GENERICO)
        }
    }

    suspend fun pendientesMantenimiento(token: String): Respuesta<List<CicloDto>> = pedir {
        get("$base/mantenimiento/pendientes") {
            bearerAuth(token)
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
    }

    suspend fun ordenes(token: String, idCiclo: Long): Respuesta<List<OrdenDto>> = pedir {
        get("$base/mantenimiento/$idCiclo/ordenes") {
            bearerAuth(token)
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
    }

    suspend fun registrarTrabajo(
        token: String,
        idCiclo: Long,
        body: RegistrarTrabajoRequest,
    ): Respuesta<CicloDto> = pedir {
        post("$base/mantenimiento/$idCiclo") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    fun cerrar() = http.close()

    private suspend inline fun <reified T> pedir(
        crossinline pedido: suspend HttpClient.() -> HttpResponse,
    ): Respuesta<T> {
        val respuesta = try {
            http.pedido()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Respuesta.SinConexion(e.message)
        }
        if (!respuesta.status.isSuccess()) return fallo(respuesta)
        return try {
            Respuesta.Ok(respuesta.body())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Respuesta.Fallo(respuesta.status.value, MSG_GENERICO)
        }
    }

    private suspend fun fallo(respuesta: HttpResponse): Respuesta.Fallo {
        val texto = try {
            respuesta.bodyAsText()
        } catch (_: Exception) {
            ""
        }
        val error = try {
            if (texto.isBlank()) null else JsonApi.decodeFromString(ErrorApi.serializer(), texto)
        } catch (_: Exception) {
            null
        }
        val mensaje = error?.error?.takeIf { it.isNotBlank() }
            ?: error?.mensaje?.takeIf { it.isNotBlank() }
            ?: MSG_GENERICO
        return Respuesta.Fallo(respuesta.status.value, mensaje)
    }

    companion object {
        const val MSG_GENERICO = "No se pudo completar. Intentá de nuevo."
        const val MSG_SIN_CONEXION = "Sin conexión. Revisá la red e intentá de nuevo."
    }
}

fun Respuesta<*>.mensajeUsuario(): String = when (this) {
    is Respuesta.Ok -> ""
    is Respuesta.Fallo -> mensaje.ifBlank { ApiCircuito.MSG_GENERICO }
    is Respuesta.SinConexion -> ApiCircuito.MSG_SIN_CONEXION
}
