package py.com.monitor.circuito.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import py.com.monitor.circuito.CircuitoApp
import py.com.monitor.circuito.api.ROL_CHECKLIST
import py.com.monitor.circuito.api.ROL_MANTENIMIENTO
import py.com.monitor.circuito.sesion.SesionGuardada

@Composable
fun Raiz(app: CircuitoApp) {
    var sesion by remember { mutableStateOf(app.sesion.leer()) }

    when (val s = sesion) {
        null -> PantallaLogin(
            app = app,
            onOk = { sesion = app.sesion.leer() },
        )
        else -> when (s.rol.uppercase()) {
            ROL_CHECKLIST -> PantallaChecklist(
                app = app,
                sesion = s,
                onSalir = {
                    app.sesion.cerrar()
                    sesion = null
                },
            )
            ROL_MANTENIMIENTO -> PantallaMantenimiento(
                app = app,
                sesion = s,
                onSalir = {
                    app.sesion.cerrar()
                    sesion = null
                },
            )
            else -> PantallaLogin(
                app = app,
                mensajeInicial = "Rol no reconocido. Pedí ayuda a tu administrador.",
                onOk = { sesion = app.sesion.leer() },
            )
        }
    }
}
