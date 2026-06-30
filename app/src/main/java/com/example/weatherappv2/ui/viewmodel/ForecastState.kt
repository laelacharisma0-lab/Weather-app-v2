package com.example.weatherappv2.ui.viewmodel

import com.example.weatherappv2.model.ForecastResponse

sealed class ForecastState {

    object Idle : ForecastState()

    object Loading : ForecastState()

    data class Success(
        val forecast: ForecastResponse
    ) : ForecastState()

    data class Error(
        val message: String
    ) : ForecastState()
}