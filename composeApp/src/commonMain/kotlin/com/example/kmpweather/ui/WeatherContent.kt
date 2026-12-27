package com.example.kmpweather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmpweather.domain.model.CurrentWeather
import com.example.kmpweather.domain.model.DailyForecast
import com.example.kmpweather.domain.model.HourlyForecast
import com.example.kmpweather.domain.model.WeatherReport
import com.example.kmpweather.ui.theme.Glass
import com.example.kmpweather.ui.theme.SoftWhite
import kotlin.math.roundToInt

private val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

private fun Double.deg() = "${roundToInt()}°"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherContent(report: WeatherReport, isRefreshing: Boolean, onRefresh: () -> Unit) {
    PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (report.isStale) item { StaleBanner() }
            item { Header(report) }
            item { HourlyStrip(report.hourly) }
            item { DetailsRow(report.current) }
            item { DailyList(report.daily) }
        }
    }
}

@Composable
private fun StaleBanner() {
    Text(
        "Sin conexión · mostrando los últimos datos guardados",
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .padding(12.dp),
    )
}

@Composable
private fun Header(report: WeatherReport) {
    val c = report.current
    val today = report.daily.firstOrNull()
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(report.city.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
        if (report.city.subtitle.isNotEmpty()) {
            Text(report.city.subtitle, style = MaterialTheme.typography.bodyMedium, color = SoftWhite)
        }
        Text(c.condition.icon(c.isDay), fontSize = 72.sp, modifier = Modifier.padding(top = 12.dp))
        Text(c.temperature.deg(), style = MaterialTheme.typography.displayLarge)
        Text(c.condition.label, style = MaterialTheme.typography.titleLarge)
        if (today != null) {
            Text(
                "Máxima ${today.max.deg()} y mínima ${today.min.deg()}",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftWhite,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun Panel(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Glass).padding(vertical = 16.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = SoftWhite, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        content()
    }
}

@Composable
private fun HourlyStrip(hours: List<HourlyForecast>) {
    Panel("Próximas horas") {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            itemsIndexed(hours) { index, h ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (index == 0) "Ahora" else h.time, style = MaterialTheme.typography.labelMedium, color = SoftWhite)
                    Text(h.condition.icon(h.isDay), fontSize = 26.sp)
                    Text(h.temperature.deg(), fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun DetailsRow(c: CurrentWeather) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Detail("Humedad", "💧", "${c.humidity}%", Modifier.weight(1f))
        Detail("Viento", "🌬️", "${c.windSpeed.roundToInt()} km/h", Modifier.weight(1f))
        Detail("Sensación", "🌡️", c.feelsLike.deg(), Modifier.weight(1f))
    }
}

@Composable
private fun Detail(label: String, icon: String, value: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(Glass).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(icon, fontSize = 20.sp)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = SoftWhite)
    }
}

@Composable
private fun DailyList(days: List<DailyForecast>) {
    val weekMin = days.minOfOrNull { it.min } ?: 0.0
    val weekMax = days.maxOfOrNull { it.max } ?: 1.0
    Panel("Próximos 7 días") {
        days.forEachIndexed { i, d ->
            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Color.White.copy(alpha = 0.12f))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(if (i == 0) "Hoy" else dayNames[d.date.dayOfWeek.ordinal], Modifier.width(92.dp))
                Text(d.condition.icon(true), fontSize = 22.sp, modifier = Modifier.width(36.dp))
                Text(
                    if (d.rainProbability >= 10) "${d.rainProbability}%" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftWhite,
                    modifier = Modifier.width(40.dp),
                )
                Text(d.min.deg(), color = SoftWhite, modifier = Modifier.width(36.dp))
                RangeBar(d.min, d.max, weekMin, weekMax, Modifier.weight(1f))
                Text(d.max.deg(), fontWeight = FontWeight.Medium, modifier = Modifier.width(44.dp).padding(start = 8.dp))
            }
        }
    }
}

/** Barra con el rango min–max del día, relativa al rango de toda la semana. */
@Composable
private fun RangeBar(min: Double, max: Double, weekMin: Double, weekMax: Double, modifier: Modifier) {
    val span = (weekMax - weekMin).takeIf { it > 0 } ?: 1.0
    val start = ((min - weekMin) / span).toFloat().coerceIn(0f, 1f)
    val end = ((max - weekMin) / span).toFloat().coerceIn(0f, 1f)
    Row(modifier.height(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) {
        Spacer(Modifier.weight(start.coerceAtLeast(0.001f)))
        Box(
            Modifier
                .weight((end - start).coerceAtLeast(0.02f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Color.White),
        )
        Spacer(Modifier.weight((1f - end).coerceAtLeast(0.001f)))
    }
}
