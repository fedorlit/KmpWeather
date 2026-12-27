package com.example.kmpweather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.kmpweather.domain.model.WeatherCondition

val SoftWhite = Color.White.copy(alpha = 0.72f)
val Glass = Color.White.copy(alpha = 0.14f)
val DeepNavy = Color(0xFF111B33)

@Composable
fun WeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = Color(0xFF9AD8FF), surface = DeepNavy),
        typography = Typography(
            // Serif del sistema para el titular; el resto, sans del sistema.
            displayLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Light, fontSize = 96.sp, letterSpacing = (-2).sp),
        ),
        content = content,
    )
}

/** El cielo cambia con el tiempo y la hora: es el "elemento memorable" de la app. */
fun skyGradient(condition: WeatherCondition?, isDay: Boolean): Pair<Color, Color> = when (condition) {
    WeatherCondition.CLEAR ->
        if (isDay) Color(0xFF1B8FD6) to Color(0xFFFFC46B) else Color(0xFF0A1030) to Color(0xFF3B4A7A)
    WeatherCondition.PARTLY_CLOUDY ->
        if (isDay) Color(0xFF4A86B8) to Color(0xFFB8CBDD) else Color(0xFF16213E) to Color(0xFF51608A)
    WeatherCondition.CLOUDY, WeatherCondition.FOG ->
        if (isDay) Color(0xFF6B7C8F) to Color(0xFFB4BFC9) else Color(0xFF232B38) to Color(0xFF4A5566)
    WeatherCondition.DRIZZLE, WeatherCondition.RAIN ->
        if (isDay) Color(0xFF34506B) to Color(0xFF7C95AB) else Color(0xFF111A28) to Color(0xFF2F4358)
    WeatherCondition.SNOW ->
        if (isDay) Color(0xFF7F9DB8) to Color(0xFFE3EEF7) else Color(0xFF1C2740) to Color(0xFF6D82A3)
    WeatherCondition.THUNDERSTORM -> Color(0xFF1E1633) to Color(0xFF55427A)
    null -> Color(0xFF1B3A63) to Color(0xFF4E7DB0)
}
