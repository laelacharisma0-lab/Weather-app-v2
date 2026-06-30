package com.example.weatherappv2.ui.viewmodel

import com.example.weatherappv2.model.WeatherResponse

sealed class WeatherState {

    object Idle : WeatherState()

    object Loading : WeatherState()

    data class Success(
        val weather: WeatherResponse
    ) : WeatherState()

    data class Error(
        val message: String
    ) : WeatherState()
}