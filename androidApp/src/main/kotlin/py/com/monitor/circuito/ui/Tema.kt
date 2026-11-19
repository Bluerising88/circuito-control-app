package py.com.monitor.circuito.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Teal = Color(0xFF0D7377)
private val TealDark = Color(0xFF14919B)

@Composable
fun TemaCircuito(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) {
        darkColorScheme(primary = TealDark, secondary = Teal)
    } else {
        lightColorScheme(primary = Teal, secondary = TealDark)
    }
    MaterialTheme(colorScheme = colors, content = content)
}
