package py.com.monitor.circuito.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import py.com.monitor.circuito.CircuitoApp
import py.com.monitor.circuito.api.Respuesta
import py.com.monitor.circuito.api.mensajeUsuario

@Composable
fun PantallaLogin(
    app: CircuitoApp,
    mensajeInicial: String? = null,
    onOk: () -> Unit,
) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf(app.baseUrl) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(mensajeInicial) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Circuito de control", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Ingresá con tu usuario de la app",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("Servidor") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
            supportingText = {
                Text("Emulador: http://10.0.2.2:8081 · Teléfono: adb reverse o IP de la PC")
            },
        )
        if (!error.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))
        if (cargando) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    error = null
                    if (usuario.isBlank() || clave.isBlank()) {
                        error = "Completá usuario y contraseña."
                        return@Button
                    }
                    cargando = true
                    scope.launch {
                        app.baseUrl = baseUrl.trim().ifBlank { app.baseUrl }
                        when (val r = app.api.login(usuario.trim(), clave)) {
                            is Respuesta.Ok -> {
                                app.sesion.guardar(r.valor)
                                onOk()
                            }
                            else -> error = r.mensajeUsuario()
                        }
                        cargando = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Ingresar")
            }
        }
    }
}
