package py.com.monitor.circuito.api

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val usuario: String, val clave: String)

@Serializable
data class LoginResponse(
    val token: String,
    val expiresIn: Long? = null,
    val idUsuario: Long? = null,
    val usuario: String? = null,
    val rol: String,
)

@Serializable
data class ErrorApi(val error: String? = null, val mensaje: String? = null, val codigo: String? = null)

@Serializable
data class CicloDto(
    val id: Long? = null,
    val idMovil: Long? = null,
    val nombreMovil: String? = null,
    val patente: String? = null,
    val estado: String? = null,
    val itemsFallidos: String? = null,
    val observacion: String? = null,
    val idsConfigMantenimiento: List<Long>? = null,
    val cantidadRegistrosMantenimiento: Int? = null,
    val mantenimientoRegistrado: Boolean? = null,
    val cantidadFotosChecklist: Int? = null,
)

@Serializable
data class FotoChecklistDto(
    val id: Long? = null,
    val idCiclo: Long? = null,
    val campo: String? = null,
    val contentType: String? = null,
    val ancho: Int? = null,
    val alto: Int? = null,
    val orden: Int? = null,
)

@Serializable
data class OrdenDto(
    val id: Long? = null,
    val idMovil: Long? = null,
    val nombreMovil: String? = null,
    val idTipoMantenimiento: Int? = null,
    val tipoMantenimiento: String? = null,
    val idComponente: Long? = null,
    val nombreComponente: String? = null,
    val estadoActual: String? = null,
    val obsConMan: String? = null,
)

@Serializable
data class ChecklistRequest(
    val idMovil: Long,
    val observacionCircuito: String? = null,
    val frenos: String? = null,
    val frenosObs: String? = null,
    val direccion: String? = null,
    val direccionObs: String? = null,
    val puntaEje: String? = null,
    val puntaEjeObs: String? = null,
    val masas: String? = null,
    val masasObs: String? = null,
    val cardan: String? = null,
    val cardanObs: String? = null,
    val soportesMotor: String? = null,
    val soportesMotorObs: String? = null,
    val soportesCaja: String? = null,
    val soportesCajaObs: String? = null,
    val elasticos: String? = null,
    val elasticosObs: String? = null,
    val cubiertas: String? = null,
    val cubiertasObs: String? = null,
    val luces: String? = null,
    val lucesObs: String? = null,
    val limpiaParabrisas: String? = null,
    val limpiaParabrisasObs: String? = null,
    val parabrisa: String? = null,
    val parabrisaObs: String? = null,
    val presentacion: String? = null,
    val presentacionObs: String? = null,
    val bocina: String? = null,
    val bocinaObs: String? = null,
    val extinguidor: String? = null,
    val extinguidorObs: String? = null,
    val cinturonSeguridad: String? = null,
    val cinturonSeguridadObs: String? = null,
    val ruedaAuxilio: String? = null,
    val ruedaAuxilioObs: String? = null,
    val baliza: String? = null,
    val balizaObs: String? = null,
    val gato: String? = null,
    val gatoObs: String? = null,
    val llaveRueda: String? = null,
    val llaveRuedaObs: String? = null,
)

@Serializable
data class RegistrarTrabajoRequest(
    val idConfig: Long? = null,
    val observacion: String? = null,
    val costo: Double? = null,
)

data class CampoChecklist(val key: String, val label: String)

val CAMPOS_CHECKLIST = listOf(
    CampoChecklist("frenos", "Frenos"),
    CampoChecklist("direccion", "Dirección"),
    CampoChecklist("puntaEje", "Punta eje"),
    CampoChecklist("masas", "Masas"),
    CampoChecklist("cardan", "Cardan"),
    CampoChecklist("soportesMotor", "Soportes motor"),
    CampoChecklist("soportesCaja", "Soportes caja"),
    CampoChecklist("elasticos", "Elásticos"),
    CampoChecklist("cubiertas", "Cubiertas"),
    CampoChecklist("luces", "Luces"),
    CampoChecklist("limpiaParabrisas", "Limpia parabrisas"),
    CampoChecklist("parabrisa", "Parabrisa"),
    CampoChecklist("presentacion", "Presentación"),
    CampoChecklist("bocina", "Bocina"),
    CampoChecklist("extinguidor", "Extinguidor"),
    CampoChecklist("cinturonSeguridad", "Cinturón de seguridad"),
    CampoChecklist("ruedaAuxilio", "Rueda de auxilio"),
    CampoChecklist("baliza", "Baliza"),
    CampoChecklist("gato", "Gato"),
    CampoChecklist("llaveRueda", "Llave de rueda"),
).sortedBy { it.label.lowercase() }

/** Valores API: "1"=correcto, "2"=regular, "3"=malo */
object ValorItem {
    const val CORRECTO = "1"
    const val REGULAR = "2"
    const val MALO = "3"
}

const val ROL_CHECKLIST = "CHECKLIST"
const val ROL_MANTENIMIENTO = "MANTENIMIENTO"

fun etiquetaEstado(estado: String?): String = when (estado) {
    "pendiente_checklist", "analisis" -> "Pendiente de check-list"
    "en_mantenimiento", "taller" -> "En mantenimiento"
    "listo_viaje" -> "Listo para viaje"
    else -> estado ?: "—"
}

fun armarChecklistRequest(
    idMovil: Long,
    valores: Map<String, String>,
    observaciones: Map<String, String>,
    observacionCircuito: String?,
): ChecklistRequest {
    fun v(k: String) = valores[k]?.takeIf { it.isNotBlank() }
    fun o(k: String) = observaciones[k]?.takeIf { it.isNotBlank() }
    return ChecklistRequest(
        idMovil = idMovil,
        observacionCircuito = observacionCircuito?.takeIf { it.isNotBlank() },
        frenos = v("frenos"), frenosObs = o("frenos"),
        direccion = v("direccion"), direccionObs = o("direccion"),
        puntaEje = v("puntaEje"), puntaEjeObs = o("puntaEje"),
        masas = v("masas"), masasObs = o("masas"),
        cardan = v("cardan"), cardanObs = o("cardan"),
        soportesMotor = v("soportesMotor"), soportesMotorObs = o("soportesMotor"),
        soportesCaja = v("soportesCaja"), soportesCajaObs = o("soportesCaja"),
        elasticos = v("elasticos"), elasticosObs = o("elasticos"),
        cubiertas = v("cubiertas"), cubiertasObs = o("cubiertas"),
        luces = v("luces"), lucesObs = o("luces"),
        limpiaParabrisas = v("limpiaParabrisas"), limpiaParabrisasObs = o("limpiaParabrisas"),
        parabrisa = v("parabrisa"), parabrisaObs = o("parabrisa"),
        presentacion = v("presentacion"), presentacionObs = o("presentacion"),
        bocina = v("bocina"), bocinaObs = o("bocina"),
        extinguidor = v("extinguidor"), extinguidorObs = o("extinguidor"),
        cinturonSeguridad = v("cinturonSeguridad"), cinturonSeguridadObs = o("cinturonSeguridad"),
        ruedaAuxilio = v("ruedaAuxilio"), ruedaAuxilioObs = o("ruedaAuxilio"),
        baliza = v("baliza"), balizaObs = o("baliza"),
        gato = v("gato"), gatoObs = o("gato"),
        llaveRueda = v("llaveRueda"), llaveRuedaObs = o("llaveRueda"),
    )
}
