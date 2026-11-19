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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
            onRegistrado = {
                okMsg = "Trabajo registrado."
                cicloSel = null
                recargar()
            },
            onSesionInvalida = onSalir,
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mantenimiento · ${sesion.usuario ?: ""}") },
                actions = {
                    TextButton(onClick = { recargar() }) { Text("Actualizar") }
                    TextButton(onClick = onSalir) { Text("Salir") }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
        ) {
            if (!okMsg.isNullOrBlank()) {
                Text(okMsg!!, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
            }
            if (!error.isNullOrBlank()) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            when {
                cargando -> {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) { CircularProgressIndicator() }
                }
                lista.isEmpty() -> Text("No hay móviles en mantenimiento.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lista, key = { it.id ?: it.idMovil ?: 0L }) { item ->
                        BotonFila(
                            titulo = item.nombreMovil ?: "Móvil ${item.idMovil}",
                            subtitulo = listOfNotNull(
                                item.patente,
                                etiquetaEstado(item.estado),
                                item.itemsFallidos?.takeIf { it.isNotBlank() },
                            ).joinToString(" · "),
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
    onRegistrado: () -> Unit,
    onSesionInvalida: () -> Unit,
) {
    var ordenes by remember { mutableStateOf<List<OrdenDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var ordenSel by remember { mutableStateOf<OrdenDto?>(null) }
    val scope = rememberCoroutineScope()

    fun cargarOrdenes() {
        cargando = true
        error = null
        scope.launch {
            when (val r = app.api.ordenes(sesion.token, ciclo.id!!)) {
                is Respuesta.Ok -> ordenes = r.valor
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
    if (orden != null) {
        FormularioTrabajo(
            titulo = orden.nombreComponente ?: orden.tipoMantenimiento ?: "Orden",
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
                        onRegistrado()
                        true
                    }
                    else -> {
                        error = r.mensajeUsuario()
                        if (r is Respuesta.Fallo && r.http == 401) onSesionInvalida()
                        false
                    }
                }
            },
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ciclo.nombreMovil ?: "Órdenes") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } },
            )
        },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
        ) {
            if (!ciclo.itemsFallidos.isNullOrBlank()) {
                Text("Fallos: ${ciclo.itemsFallidos}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }
            if (!error.isNullOrBlank()) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            when {
                cargando -> CircularProgressIndicator()
                ordenes.isEmpty() -> Text("No hay órdenes abiertas.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ordenes, key = { it.id ?: 0L }) { o ->
                        BotonFila(
                            titulo = o.nombreComponente ?: o.tipoMantenimiento ?: "Orden ${o.id}",
                            subtitulo = listOfNotNull(o.estadoActual, o.obsConMan).joinToString(" · "),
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
    titulo: String,
    onVolver: () -> Unit,
    onEnviar: suspend (observacion: String?, costo: Double?) -> Boolean,
) {
    var observacion by remember { mutableStateOf("") }
    var costoTxt by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } },
            )
        },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = observacion,
                onValueChange = { observacion = it },
                label = { Text("Observación") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = costoTxt,
                onValueChange = { costoTxt = it },
                label = { Text("Costo (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    enviando = true
                    error = null
                    scope.launch {
                        val costo = costoTxt.trim().replace(',', '.').toDoubleOrNull()
                        val ok = onEnviar(observacion.takeIf { it.isNotBlank() }, costo)
                        if (!ok) error = error ?: "No se pudo registrar. Intentá de nuevo."
                        enviando = false
                    }
                },
                enabled = !enviando,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (enviando) CircularProgressIndicator() else Text("Registrar trabajo")
            }
        }
    }
}
