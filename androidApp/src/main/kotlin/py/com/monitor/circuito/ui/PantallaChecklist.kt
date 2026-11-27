package py.com.monitor.circuito.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import py.com.monitor.circuito.CircuitoApp
import py.com.monitor.circuito.api.CAMPOS_CHECKLIST
import py.com.monitor.circuito.api.CicloDto
import py.com.monitor.circuito.api.FotoChecklistDto
import py.com.monitor.circuito.api.Respuesta
import py.com.monitor.circuito.api.ValorItem
import py.com.monitor.circuito.api.armarChecklistRequest
import py.com.monitor.circuito.api.etiquetaEstado
import py.com.monitor.circuito.api.mensajeUsuario
import py.com.monitor.circuito.sesion.SesionGuardada
import java.io.File
import java.text.Normalizer

private const val MAX_FOTOS = 5

private val ColorOkApagado = Color(0xFF2E7D32).copy(alpha = 0.28f)
private val ColorOkLit = Color(0xFF43A047)
private val ColorOkTexto = Color(0xFFA5D6A7)
private val ColorRegularApagado = Color(0xFFF9A825).copy(alpha = 0.28f)
private val ColorRegularLit = Color(0xFFFDD835)
private val ColorRegularTexto = Color(0xFFFFE082)
private val ColorMaloApagado = Color(0xFFC62828).copy(alpha = 0.28f)
private val ColorMaloLit = Color(0xFFE53935)
private val ColorMaloTexto = Color(0xFFEF9A9A)
private val ColorSobreLit = Color(0xFF1A1A1A)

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
            app = app,
            sesion = sesion,
            ciclo = sel,
            onVolver = { seleccionado = null },
            onGuardar = { body ->
                when (val r = app.api.guardarChecklist(sesion.token, body)) {
                    is Respuesta.Ok -> {
                        seleccionado = null
                        okMsg = "Check-list guardado."
                        recargar()
                        null
                    }
                    else -> {
                        if (r is Respuesta.Fallo && r.http == 401) onSalir()
                        r.mensajeUsuario()
                    }
                }
            },
            onSesionInvalida = onSalir,
        )
        return
    }

    Scaffold(
        topBar = {
            BarraApp(
                titulo = "Check-list",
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
                    detalle = "Cuando te asignen un check-list desde el portal, aparece acá.",
                    icono = Icons.Outlined.Assignment,
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lista, key = { it.id ?: it.idMovil ?: 0L }) { item ->
                        TarjetaLista(
                            titulo = item.nombreMovil ?: "Móvil ${item.idMovil}",
                            subtitulo = item.patente.orEmpty(),
                            chip = etiquetaEstado(item.estado),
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
    app: CircuitoApp,
    sesion: SesionGuardada,
    ciclo: CicloDto,
    onVolver: () -> Unit,
    onGuardar: suspend (py.com.monitor.circuito.api.ChecklistRequest) -> String?,
    onSesionInvalida: () -> Unit,
) {
    val valores = remember { mutableStateMapOf<String, String>() }
    val obs = remember { mutableStateMapOf<String, String>() }
    var obsGeneral by remember { mutableStateOf("") }
    var buscarItem by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var fotos by remember { mutableStateOf<List<FotoChecklistDto>>(emptyList()) }
    var thumbs by remember { mutableStateOf<Map<Long, android.graphics.Bitmap>>(emptyMap()) }
    var subiendoFoto by remember { mutableStateOf(false) }
    var avisoPush by remember { mutableStateOf<String?>(null) }
    var campoFotoPendiente by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var fotoCamaraUri by remember { mutableStateOf<Uri?>(null) }

    val camposVisibles = remember(buscarItem) {
        val q = normalizarBusqueda(buscarItem)
        if (q.isEmpty()) CAMPOS_CHECKLIST
        else CAMPOS_CHECKLIST.filter { normalizarBusqueda(it.label).contains(q) }
    }

    LaunchedEffect(avisoPush) {
        if (avisoPush != null) {
            delay(3000)
            avisoPush = null
        }
    }

    fun refrescarFotos() {
        val idCiclo = ciclo.id ?: return
        scope.launch {
            when (val r = app.api.listarFotosChecklist(sesion.token, idCiclo)) {
                is Respuesta.Ok -> {
                    fotos = r.valor
                    val map = mutableMapOf<Long, android.graphics.Bitmap>()
                    for (f in r.valor) {
                        val id = f.id ?: continue
                        when (val b = app.api.bytesFotoChecklist(sesion.token, id)) {
                            is Respuesta.Ok -> {
                                val bmp = withContext(Dispatchers.Default) {
                                    BitmapFactory.decodeByteArray(b.valor, 0, b.valor.size)
                                }
                                if (bmp != null) map[id] = bmp
                            }
                            is Respuesta.Fallo -> if (b.http == 401) onSesionInvalida()
                            else -> {}
                        }
                    }
                    thumbs = map
                }
                is Respuesta.Fallo -> if (r.http == 401) onSesionInvalida()
                else -> {}
            }
        }
    }

    LaunchedEffect(ciclo.id) { refrescarFotos() }

    suspend fun subirBytes(nombre: String, bytes: ByteArray, campo: String?) {
        val idCiclo = ciclo.id
        if (idCiclo == null) {
            error = "Este check-list aún no tiene ciclo asignado."
            return
        }
        if (fotos.size >= MAX_FOTOS) {
            avisoPush = "Límite de fotos alcanzado"
            return
        }
        subiendoFoto = true
        error = null
        when (
            val r = app.api.subirFotosChecklist(
                sesion.token,
                idCiclo,
                listOf(nombre to bytes),
                campo = campo,
            )
        ) {
            is Respuesta.Ok -> refrescarFotos()
            else -> {
                if (r is Respuesta.Fallo && r.http == 401) onSesionInvalida()
                error = r.mensajeUsuario()
            }
        }
        subiendoFoto = false
    }

    fun leerUri(uri: Uri, campo: String?) {
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (bytes == null || bytes.isEmpty()) {
                error = "No se pudo leer la foto."
                return@launch
            }
            subirBytes("foto.jpg", bytes, campo)
        }
    }

    val camara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { ok ->
        val uri = fotoCamaraUri
        val campo = campoFotoPendiente
        campoFotoPendiente = null
        if (ok && uri != null) leerUri(uri, campo)
    }

    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            error = "Se necesita permiso de cámara."
            campoFotoPendiente = null
            return@rememberLauncherForActivityResult
        }
        try {
            val file = File(context.cacheDir, "circuito_foto_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            fotoCamaraUri = uri
            camara.launch(uri)
        } catch (_: Exception) {
            error = "No se pudo abrir la cámara."
            campoFotoPendiente = null
        }
    }

    fun pedirFoto(campoKey: String) {
        if (ciclo.id == null) {
            error = "Las fotos se habilitan cuando el check-list está asignado desde el portal."
            return
        }
        if (subiendoFoto) return
        if (fotos.size >= MAX_FOTOS) {
            avisoPush = "Límite de fotos alcanzado"
            return
        }
        campoFotoPendiente = campoKey
        permisoCamara.launch(android.Manifest.permission.CAMERA)
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                BarraApp(
                    titulo = ciclo.nombreMovil ?: "Check-list",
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    "Marcá cada ítem",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Fotos: ${fotos.size}/$MAX_FOTOS",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = buscarItem,
                    onValueChange = { buscarItem = it },
                    label = { Text("Buscar ítem") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (buscarItem.isNotEmpty()) {
                            IconButton(onClick = { buscarItem = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    colors = coloresCampoTexto(),
                )
                Spacer(Modifier.height(12.dp))
                if (camposVisibles.isEmpty()) {
                    Text(
                        "Ningún ítem coincide con «$buscarItem».",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
                camposVisibles.forEach { campo ->
                    val fotosCampo = fotos.filter { it.campo == campo.key }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                campo.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                listOf(
                                    ValorItem.CORRECTO to "OK",
                                    ValorItem.REGULAR to "Regular",
                                    ValorItem.MALO to "Malo",
                                ).forEach { (v, label) ->
                                    val selChip = valores[campo.key] == v
                                    FilterChip(
                                        selected = selChip,
                                        onClick = { valores[campo.key] = v },
                                        label = { Text(label) },
                                        colors = coloresOpcionChecklist(v),
                                        border = bordeOpcionChecklist(v, selChip),
                                    )
                                }
                                IconButton(
                                    onClick = { pedirFoto(campo.key) },
                                    enabled = !subiendoFoto && ciclo.id != null,
                                ) {
                                    Icon(
                                        Icons.Outlined.PhotoCamera,
                                        contentDescription = "Sacar foto",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (valores[campo.key] == ValorItem.REGULAR || valores[campo.key] == ValorItem.MALO) {
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = obs[campo.key] ?: "",
                                    onValueChange = { obs[campo.key] = it },
                                    label = { Text("Observación") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    colors = coloresCampoTexto(),
                                )
                            }
                            if (fotosCampo.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    fotosCampo.forEach { f ->
                                        val id = f.id ?: return@forEach
                                        val bmp = thumbs[id]
                                        Card(
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            ),
                                        ) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                if (bmp != null) {
                                                    Image(
                                                        bitmap = bmp.asImageBitmap(),
                                                        contentDescription = "Foto ${f.orden}",
                                                        modifier = Modifier
                                                            .size(72.dp)
                                                            .clip(RoundedCornerShape(10.dp)),
                                                        contentScale = ContentScale.Crop,
                                                    )
                                                } else {
                                                    Spacer(Modifier.size(72.dp))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        scope.launch {
                                                            when (
                                                                val r = app.api.borrarFotoChecklist(
                                                                    sesion.token,
                                                                    ciclo.id!!,
                                                                    id,
                                                                )
                                                            ) {
                                                                is Respuesta.Ok -> refrescarFotos()
                                                                else -> {
                                                                    if (r is Respuesta.Fallo && r.http == 401) {
                                                                        onSesionInvalida()
                                                                    }
                                                                    error = r.mensajeUsuario()
                                                                }
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.size(32.dp),
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.Close,
                                                        contentDescription = "Quitar foto",
                                                        tint = MaterialTheme.colorScheme.error,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = obsGeneral,
                    onValueChange = { obsGeneral = it },
                    label = { Text("Observación general") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = MaterialTheme.shapes.small,
                    colors = coloresCampoTexto(),
                )

                if (subiendoFoto) {
                    Spacer(Modifier.height(8.dp))
                    Text("Subiendo foto…", style = MaterialTheme.typography.bodySmall)
                }

                if (!error.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    BannerMensaje(error!!, error = true)
                }
                Spacer(Modifier.height(20.dp))
                BotonPrimario(
                    texto = "Guardar check-list",
                    cargando = enviando,
                    onClick = {
                        if (valores.values.none { it.isNotBlank() }) {
                            error = "Completá al menos un ítem del check-list."
                            return@BotonPrimario
                        }
                        enviando = true
                        error = null
                        scope.launch {
                            try {
                                val body = armarChecklistRequest(
                                    idMovil = ciclo.idMovil!!,
                                    valores = valores.toMap(),
                                    observaciones = obs.toMap(),
                                    observacionCircuito = obsGeneral,
                                )
                                val fallo = onGuardar(body)
                                if (fallo != null) {
                                    error = fallo.ifBlank { "No se pudo guardar. Intentá de nuevo." }
                                }
                            } catch (_: Exception) {
                                error = "No se pudo guardar. Intentá de nuevo."
                            } finally {
                                enviando = false
                            }
                        }
                    },
                )
                Spacer(Modifier.height(24.dp))
            }
        }

        val push = avisoPush
        if (push != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Text(
                    push,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xE6121212))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun coloresOpcionChecklist(valor: String) =
    when (valor) {
        ValorItem.CORRECTO -> FilterChipDefaults.filterChipColors(
            containerColor = ColorOkApagado,
            labelColor = ColorOkTexto,
            selectedContainerColor = ColorOkLit,
            selectedLabelColor = ColorSobreLit,
        )
        ValorItem.REGULAR -> FilterChipDefaults.filterChipColors(
            containerColor = ColorRegularApagado,
            labelColor = ColorRegularTexto,
            selectedContainerColor = ColorRegularLit,
            selectedLabelColor = ColorSobreLit,
        )
        else -> FilterChipDefaults.filterChipColors(
            containerColor = ColorMaloApagado,
            labelColor = ColorMaloTexto,
            selectedContainerColor = ColorMaloLit,
            selectedLabelColor = Color.White,
        )
    }

@Composable
private fun bordeOpcionChecklist(valor: String, seleccionado: Boolean) =
    FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = seleccionado,
        borderColor = when (valor) {
            ValorItem.CORRECTO -> ColorOkLit.copy(alpha = 0.45f)
            ValorItem.REGULAR -> ColorRegularLit.copy(alpha = 0.45f)
            else -> ColorMaloLit.copy(alpha = 0.45f)
        },
        selectedBorderColor = when (valor) {
            ValorItem.CORRECTO -> ColorOkLit
            ValorItem.REGULAR -> ColorRegularLit
            else -> ColorMaloLit
        },
    )

private fun normalizarBusqueda(texto: String): String =
    Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
