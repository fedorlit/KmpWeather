package com.example.kmpweather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmpweather.domain.model.AppException
import com.example.kmpweather.domain.model.City
import com.example.kmpweather.domain.model.WeatherReport
import com.example.kmpweather.domain.usecase.GetInitialCityUseCase
import com.example.kmpweather.domain.usecase.GetWeatherUseCase
import com.example.kmpweather.domain.usecase.SearchCitiesUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val city: City? = null,
    val report: WeatherReport? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: AppException? = null,
    val query: String = "",
    val results: List<City> = emptyList(),
    val isSearching: Boolean = false,
)

class WeatherViewModel(
    private val getInitialCity: GetInitialCityUseCase,
    private val getWeather: GetWeatherUseCase,
    private val searchCities: SearchCitiesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherUiState())
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var loadJob: Job? = null

    init {
        loadWeather(getInitialCity())
        observeSearch()
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun onCitySelected(city: City) {
        onQueryChange("")
        _state.update { it.copy(results = emptyList()) }
        loadWeather(city)
    }

    fun refresh() = loadWeather(_state.value.city ?: City.Default)

    private fun loadWeather(city: City) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update {
                val sameCity = it.city == city && it.report != null
                it.copy(
                    city = city,
                    report = if (sameCity) it.report else null,
                    error = null,
                    isLoading = !sameCity,
                    isRefreshing = sameCity,
                )
            }
            getWeather(city).fold(
                onSuccess = { report ->
                    _state.update { it.copy(report = report, isLoading = false, isRefreshing = false) }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = e as? AppException ?: AppException.Unknown(),
                        )
                    }
                },
            )
        }
    }

    /** Búsqueda con debounce: no se llama a la API en cada pulsación. */
    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            queryFlow.debounce(400).distinctUntilChanged().collectLatest { q ->
                if (q.trim().length < 2) {
                    _state.update { it.copy(results = emptyList(), isSearching = false) }
                    return@collectLatest
                }
                _state.update { it.copy(isSearching = true) }
                val cities = searchCities(q).getOrDefault(emptyList())
                _state.update { it.copy(results = cities, isSearching = false) }
            }
        }
    }
}
