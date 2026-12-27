package com.example.kmpweather.domain.model

sealed class AppException(message: String) : Exception(message) {
    class Network : AppException("Sin conexión")
    class Server(val code: Int) : AppException("Error del servidor ($code)")
    class Unknown : AppException("Error desconocido")
}
