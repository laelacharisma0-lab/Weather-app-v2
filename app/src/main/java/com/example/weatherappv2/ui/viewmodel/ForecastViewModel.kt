package com.example.weatherappv2.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherappv2.data.network.RetrofitClient
import kotlinx.coroutines.launch

class ForecastViewModel : ViewModel() {

    private val _forecastState =
        MutableLiveData<ForecastState>(ForecastState.Idle)

    val forecastState: LiveData<ForecastState> =
        _forecastState

    fun getForecast(
        city: String,
        apiKey: String
    ) {

        _forecastState.value =
            ForecastState.Loading

        viewModelScope.launch {

            try {

                val response =
                    RetrofitClient.api.getForecast(
                        city,
                        apiKey
                    )

                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {

                    _forecastState.postValue(
                        ForecastState.Success(
                            response.body()!!
                        )
                    )

                } else {

                    _forecastState.postValue(
                        ForecastState.Error(
                            "Forecast tidak ditemukan"
                        )
                    )
                }

            } catch (e: Exception) {

                _forecastState.postValue(
                    ForecastState.Error(
                        e.message ?: "Terjadi kesalahan"
                    )
                )
            }
        }
    }
}