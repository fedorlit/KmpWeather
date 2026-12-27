package com.example.kmpweather.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kmpweather.domain.model.AppException
import com.example.kmpweather.domain.model.City
import com.example.kmpweather.ui.theme.DeepNavy
import com.example.kmpweather.ui.theme.SoftWhite
import com.example.kmpweather.ui.theme.skyGradient
import org.koin.compose.viewmodel.koinViewModel

/** Conecta el ViewModel (Koin) con la pantalla, que es stateless. */
@Composable
fun WeatherRoute(viewModel: WeatherViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WeatherScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onCitySelected = viewModel::onCitySelected,
        onRefresh = viewModel::refresh,
    )
}

@Composable
fun WeatherScreen(
    state: WeatherUiState,
    onQueryChange: (String) -> Unit,
    onCitySelected: (City) -> Unit,
    onRefresh: () -> Unit,
) {
    val current = state.report?.current
    val (top, bottom) = skyGradient(current?.condition, current?.isDay ?: true)
    val animTop by animateColorAsState(top, tween(900))
    val animBottom by animateColorAsState(bottom, tween(900))
    val report = state.report

    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(animTop, animBottom))),
        ) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                SearchField(state.query, state.isSearching, onQueryChange)
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color.White)
                        report != null -> WeatherContent(report, state.isRefreshing, onRefresh)
                        state.error != null -> ErrorView(state.error, onRefresh, Modifier.align(Alignment.Center))
                    }
                    if (state.results.isNotEmpty()) {
                        SearchResults(state.results, onCitySelected)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, isSearching: Boolean, onQueryChange: (String) -> Unit) {
    val white = Color.White
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        placeholder = { Text("Busca una ciudad") },
        leadingIcon = { Text("🔍") },
        trailingIcon = {
            when {
                isSearching -> CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = white)
                query.isNotEmpty() -> IconButton(onClick = { onQueryChange("") }) { Text("✕") }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = white.copy(alpha = 0.22f),
            unfocusedContainerColor = white.copy(alpha = 0.16f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = white,
            unfocusedTextColor = white,
            cursorColor = white,
            focusedPlaceholderColor = SoftWhite,
            unfocusedPlaceholderColor = SoftWhite,
        ),
    )
}

@Composable
private fun SearchResults(results: List<City>, onSelect: (City) -> Unit) {
    val focus: FocusManager = LocalFocusManager.current
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DeepNavy.copy(alpha = 0.96f)),
    ) {
        results.forEach { city ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { focus.clearFocus(); onSelect(city) }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                Text(city.name, fontWeight = FontWeight.Medium)
                if (city.subtitle.isNotEmpty()) {
                    Text(city.subtitle, style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                }
            }
        }
    }
}

@Composable
private fun ErrorView(error: AppException, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val message = when (error) {
        is AppException.Network -> "No hay conexión y todavía no tienes datos guardados para esta ciudad."
        is AppException.Server -> "El servicio del tiempo no responde (código ${error.code}). Inténtalo en unos minutos."
        is AppException.Unknown -> "Algo ha fallado al leer los datos del tiempo."
    }
    Column(modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🛰️", style = MaterialTheme.typography.displayMedium)
        Text(message, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DeepNavy),
        ) { Text("Reintentar") }
    }
}
