package py.com.monitor.circuito.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Teal = Color(0xFF0D7377)
private val TealClaro = Color(0xFF14919B)
private val TealSuave = Color(0xFFE6F3F3)
private val TealSuaveOscuro = Color(0xFF1A3334)

private val ColoresClaros = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealSuave,
    onPrimaryContainer = Color(0xFF083E40),
    secondary = TealClaro,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8EEF0),
    onSecondaryContainer = Color(0xFF0A3D42),
    background = Color(0xFFF3F5F5),
    onBackground = Color(0xFF1A1C1C),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1C),
    surfaceVariant = Color(0xFFE8ECEC),
    onSurfaceVariant = Color(0xFF4A5353),
    outline = Color(0xFF7A8484),
    outlineVariant = Color(0xFFC5CDCD),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val ColoresOscuros = darkColorScheme(
    primary = TealClaro,
    onPrimary = Color.White,
    primaryContainer = TealSuaveOscuro,
    onPrimaryContainer = Color(0xFFB8E4E6),
    secondary = Color(0xFF7BC4C9),
    onSecondary = Color(0xFF00363A),
    secondaryContainer = Color(0xFF1E3A3C),
    onSecondaryContainer = Color(0xFFC5E8EB),
    background = Color(0xFF101414),
    onBackground = Color(0xFFE2E8E8),
    surface = Color(0xFF1A1F1F),
    onSurface = Color(0xFFE2E8E8),
    surfaceVariant = Color(0xFF2A3030),
    onSurfaceVariant = Color(0xFFB8C2C2),
    outline = Color(0xFF8A9494),
    outlineVariant = Color(0xFF3A4242),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

private val Tipografia = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun TemaCircuito(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) ColoresOscuros else ColoresClaros,
        typography = Tipografia,
        shapes = Formas,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content,
        )
    }
}
