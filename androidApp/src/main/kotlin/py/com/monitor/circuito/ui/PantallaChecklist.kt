package py.com.monitor.circuito.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import py.com.monitor.circuito.CircuitoApp
import py.com.monitor.circuito.api.CAMPOS_CHECKLIST
import py.com.monitor.circuito.api.CicloDto
import py.com.monitor.circuito.api.Respuesta
import py.com.monitor.circuito.api.ValorItem
import py.com.monitor.circuito.api.armarChecklistRequest
import py.com.monitor.circuito.api.etiquetaEstado
import py.com.monitor.circuito.api.mensajeUsuario
import py.com.monitor.circuito.sesion.SesionGuardada

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaChecklist(
    app: CircuitoApp,
    sesion: SesionGuardada,
    onSalir: () -> Unit,
) {
    var lista by remember { mutableStateOf<List<CicloDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var seleccionado by remember { mutableStateOf<CicloDto?>(null) }
    var okMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun recargar() {
        cargando = true
        error = null
        scope.launch {
            when (val r = app.api.pendientesChecklist(sesion.token)) {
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

    val sel = seleccionado
    if (sel != null && sel.idMovil != null) {
        FormularioChecklist(
            ciclo = sel,
            onVolver = { seleccionado = null },
            onGuardar = { body ->
                when (val r = app.api.guardarChecklist(sesion.token, body)) {
                    is Respuesta.Ok -> {
                        seleccionado = null
                        okMsg = "Check-list guardado."
                        recargar()
                        true
                    }
                    else -> {
                        error = r.mensajeUsuario()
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
                title = { Text("Check-list · ${sesion.usuario ?: ""}") },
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
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                    }
                }
                lista.isEmpty() -> Text("No hay móviles pendientes de check-list.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lista, key = { it.id ?: it.idMovil ?: 0L }) { item ->
                        BotonFila(
                            titulo = item.nombreMovil ?: "Móvil ${item.idMovil}",
                            subtitulo = listOfNotNull(item.patente, etiquetaEstado(item.estado)).joinToString(" · "),
                            onClick = { seleccionado = item },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioChecklist(
    ciclo: CicloDto,
    onVolver: () -> Unit,
    onGuardar: suspend (py.com.monitor.circuito.api.ChecklistRequest) -> Boolean,
) {
    val valores = remember { mutableStateMapOf<String, String>() }
    val obs = remember { mutableStateMapOf<String, String>() }
    var obsGeneral by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ciclo.nombreMovil ?: "Check-list") },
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
            Text(
                listOfNotNull(ciclo.patente, etiquetaEstado(ciclo.estado)).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            CAMPOS_CHECKLIST.forEach { campo ->
                Text(campo.label, style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ValorItem.CORRECTO to "OK",
                        ValorItem.REGULAR to "Regular",
                        ValorItem.MALO to "Malo",
                    ).forEach { (v, label) ->
                        FilterChip(
                            selected = valores[campo.key] == v,
                            onClick = { valores[campo.key] = v },
                            label = { Text(label) },
                        )
                    }
                }
                if (valores[campo.key] == ValorItem.REGULAR || valores[campo.key] == ValorItem.MALO) {
                    OutlinedTextField(
                        value = obs[campo.key] ?: "",
                        onValueChange = { obs[campo.key] = it },
                        label = { Text("Observación") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = obsGeneral,
                onValueChange = { obsGeneral = it },
                label = { Text("Observación general") },
                modifier = Modifier.fillMaxWidth(),
            )
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (valores.values.none { it.isNotBlank() }) {
                        error = "Completá al menos un ítem del check-list."
                        return@Button
                    }
                    enviando = true
                    error = null
                    scope.launch {
                        val body = armarChecklistRequest(
                            idMovil = ciclo.idMovil!!,
                            valores = valores.toMap(),
                            observaciones = obs.toMap(),
                            observacionCircuito = obsGeneral,
                        )
                        val ok = onGuardar(body)
                        if (!ok) error = error ?: "No se pudo guardar. Intentá de nuevo."
                        enviando = false
                    }
                },
                enabled = !enviando,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (enviando) CircularProgressIndicator() else Text("Guardar check-list")
            }
        }
    }
}

@Composable
fun BotonFila(titulo: String, subtitulo: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(titulo)
            if (subtitulo.isNotBlank()) {
                Text(subtitulo, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
