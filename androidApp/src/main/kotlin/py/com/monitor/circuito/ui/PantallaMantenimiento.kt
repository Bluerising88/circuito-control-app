package py.com.monitor.circuito.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import py.com.monitor.circuito.CircuitoApp
import py.com.monitor.circuito.api.CicloDto
import py.com.monitor.circuito.api.OrdenDto
import py.com.monitor.circuito.api.RegistrarTrabajoRequest
import py.com.monitor.circuito.api.Respuesta
import py.com.monitor.circuito.api.etiquetaEstado
import py.com.monitor.circuito.api.mensajeUsuario
import py.com.monitor.circuito.sesion.SesionGuardada

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMantenimiento(
    app: CircuitoApp,
    sesion: SesionGuardada,
    onSalir: () -> Unit,
) {
    var lista by remember { mutableStateOf<List<CicloDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var okMsg by remember { mutableStateOf<String?>(null) }
    var cicloSel by remember { mutableStateOf<CicloDto?>(null) }
    val scope = rememberCoroutineScope()

    fun recargar() {
        cargando = true
        error = null
        scope.launch {
            when (val r = app.api.pendientesMantenimiento(sesion.token)) {
                is Respuesta.Ok -> lista = r.valor
                else -> {
                    error = r.mensajeUsuario()
                    if (r is Respuesta.Fallo && r.http == 401) onSalir()
                }
            }
            cargando = false
        }
    }

    LaunchedEffect(Unit) { recargar() }

    val ciclo = cicloSel
    if (ciclo != null && ciclo.id != null) {
        DetalleOrdenes(
            app = app,
            sesion = sesion,
            ciclo = ciclo,
            onVolver = { cicloSel = null },
            onCicloSinOrdenes = {
                okMsg = "No quedan órdenes abiertas."
                cicloSel = null
                recargar()
            },
            onSesionInvalida = onSalir,
        )
        return
    }

    Scaffold(
        topBar = {
            BarraApp(
                titulo = "Mantenimiento",
                subtitulo = sesion.usuario,
                onActualizar = { recargar() },
                onSalir = onSalir,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (!okMsg.isNullOrBlank()) {
                BannerMensaje(okMsg!!)
                Spacer(Modifier.height(12.dp))
            }
            if (!error.isNullOrBlank()) {
                BannerMensaje(error!!, error = true)
                Spacer(Modifier.height(12.dp))
            }
            when {
                cargando -> EstadoCarga()
                lista.isEmpty() -> EstadoVacio(
                    titulo = "Sin pendientes",
                    detalle = "No hay móviles en mantenimiento.",
                    icono = Icons.Outlined.Build,
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lista, key = { it.id ?: it.idMovil ?: 0L }) { item ->
                        val nOrdenes = item.idsConfigMantenimiento?.size
                        TarjetaLista(
                            titulo = item.nombreMovil ?: "Móvil ${item.idMovil}",
                            subtitulo = listOfNotNull(
                                item.patente,
                                when {
                                    nOrdenes != null && nOrdenes > 0 ->
                                        if (nOrdenes == 1) "1 orden pendiente" else "$nOrdenes órdenes pendientes"
                                    !item.itemsFallidos.isNullOrBlank() -> item.itemsFallidos
                                    else -> null
                                },
                            ).joinToString(" · "),
                            chip = etiquetaEstado(item.estado),
                            onClick = { cicloSel = item },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetalleOrdenes(
    app: CircuitoApp,
    sesion: SesionGuardada,
    ciclo: CicloDto,
    onVolver: () -> Unit,
    onCicloSinOrdenes: () -> Unit,
    onSesionInvalida: () -> Unit,
) {
    var ordenes by remember { mutableStateOf<List<OrdenDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var okMsg by remember { mutableStateOf<String?>(null) }
    var ordenSel by remember { mutableStateOf<OrdenDto?>(null) }
    val scope = rememberCoroutineScope()

    fun cargarOrdenes(trasRegistro: Boolean = false) {
        cargando = true
        error = null
        scope.launch {
            when (val r = app.api.ordenes(sesion.token, ciclo.id!!)) {
                is Respuesta.Ok -> {
                    ordenes = r.valor.filter { it.id != null }
                    if (trasRegistro && ordenes.isEmpty()) {
                        onCicloSinOrdenes()
                        return@launch
                    }
                }
                else -> {
                    error = r.mensajeUsuario()
                    if (r is Respuesta.Fallo && r.http == 401) onSesionInvalida()
                }
            }
            cargando = false
        }
    }

    LaunchedEffect(ciclo.id) { cargarOrdenes() }

    val orden = ordenSel
    if (orden != null && orden.id != null) {
        FormularioTrabajo(
            tituloOrden = etiquetaOrden(orden),
            nombreMovil = ciclo.nombreMovil,
            patente = ciclo.patente,
            onVolver = { ordenSel = null },
            onEnviar = { observacion, costo ->
                when (
                    val r = app.api.registrarTrabajo(
                        sesion.token,
                        ciclo.id!!,
                        RegistrarTrabajoRequest(
                            idConfig = orden.id,
                            observacion = observacion,
                            costo = costo,
                        ),
                    )
                ) {
                    is Respuesta.Ok -> {
                        ordenSel = null
                        okMsg = "Trabajo registrado."
                        cargarOrdenes(trasRegistro = true)
                        null
                    }
                    else -> {
                        if (r is Respuesta.Fallo && r.http == 401) onSesionInvalida()
                        r.mensajeUsuario()
                    }
                }
            },
        )
        return
    }

    Scaffold(
        topBar = {
            BarraApp(
                titulo = ciclo.nombreMovil ?: "Órdenes",
                subtitulo = listOfNotNull(ciclo.patente, etiquetaEstado(ciclo.estado)).joinToString(" · "),
                onVolver = onVolver,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                "Elegí el mantenimiento a registrar",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!ciclo.itemsFallidos.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Fallos del check-list: ${ciclo.itemsFallidos}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (!okMsg.isNullOrBlank()) {
                BannerMensaje(okMsg!!)
                Spacer(Modifier.height(12.dp))
            }
            if (!error.isNullOrBlank()) {
                BannerMensaje(error!!, error = true)
                Spacer(Modifier.height(12.dp))
            }
            when {
                cargando -> EstadoCarga()
                ordenes.isEmpty() -> EstadoVacio(
                    titulo = "Sin órdenes abiertas",
                    detalle = "Este móvil no tiene trabajos pendientes.",
                    icono = Icons.Outlined.Build,
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ordenes, key = { it.id!! }) { o ->
                        TarjetaLista(
                            titulo = etiquetaOrden(o),
                            subtitulo = "Tocá para registrar el trabajo",
                            chip = o.estadoActual?.takeIf { it.isNotBlank() },
                            onClick = { ordenSel = o },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioTrabajo(
    tituloOrden: String,
    nombreMovil: String?,
    patente: String?,
    onVolver: () -> Unit,
    onEnviar: suspend (observacion: String?, costo: Double?) -> String?,
) {
    var observacion by remember { mutableStateOf("") }
    var costoTxt by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            BarraApp(
                titulo = nombreMovil?.takeIf { it.isNotBlank() } ?: "Registrar trabajo",
                subtitulo = patente,
                onVolver = onVolver,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Orden",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tituloOrden,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = observacion,
                        onValueChange = { observacion = it },
                        label = { Text("Qué se hizo") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = MaterialTheme.shapes.small,
                        colors = coloresCampoTexto(),
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = costoTxt,
                        onValueChange = { costoTxt = it },
                        label = { Text("Costo (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        colors = coloresCampoTexto(),
                    )
                }
            }
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                BannerMensaje(error!!, error = true)
            }
            Spacer(Modifier.height(20.dp))
            BotonPrimario(
                texto = "Registrar trabajo",
                cargando = enviando,
                onClick = {
                    enviando = true
                    error = null
                    scope.launch {
                        try {
                            val costo = costoTxt.trim().replace(',', '.').toDoubleOrNull()
                            val fallo = onEnviar(observacion.takeIf { it.isNotBlank() }, costo)
                            if (fallo != null) {
                                error = fallo.ifBlank { "No se pudo registrar. Intentá de nuevo." }
                            }
                        } catch (_: Exception) {
                            error = "No se pudo registrar. Intentá de nuevo."
                        } finally {
                            enviando = false
                        }
                    }
                },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun etiquetaOrden(o: OrdenDto): String {
    val deTipo = o.tipoMantenimiento?.trim()?.takeIf { it.isNotBlank() }
    val deComp = o.nombreComponente?.trim()?.takeIf { it.isNotBlank() }
    val deObs = o.obsConMan
        ?.trim()
        ?.removePrefix("CIRCUITO CONTROL")
        ?.trim()
        ?.trimStart('—', '-', '–')
        ?.trim()
        ?.takeIf { it.isNotBlank() }
    return deTipo ?: deComp ?: deObs ?: "Orden ${o.id}"
}
