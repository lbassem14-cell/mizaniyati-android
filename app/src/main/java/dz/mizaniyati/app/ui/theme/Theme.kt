package dz.mizaniyati.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B46),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3F2E0),
    onPrimaryContainer = Color(0xFF0A3822),
    secondary = Color(0xFF2E7D32),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2E9),
    onSecondaryContainer = Color(0xFF103B20),
    background = Color(0xFFF6F8F6),
    onBackground = Color(0xFF1A1C1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1A),
    surfaceVariant = Color(0xFFECEFED),
    onSurfaceVariant = Color(0xFF444A45),
    error = Color(0xFFC62828),
    onError = Color.White
)

@Composable
fun MizaniyatiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
