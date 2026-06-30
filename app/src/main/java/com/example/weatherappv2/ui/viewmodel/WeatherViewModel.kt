package com.example.weatherappv2.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherappv2.data.network.RetrofitClient
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val _weatherState =
        MutableLiveData<WeatherState>(WeatherState.Idle)

    val weatherState: LiveData<WeatherState>
        get() = _weatherState

    fun getWeatherByLocation(
        lat: Double,
        lon: Double,
        apiKey: String
    ) {

        _weatherState.value = WeatherState.Loading

        viewModelScope.launch {

            try {

                val response =
                    RetrofitClient.api.getWeatherByLocation(
                        lat,
                        lon,
                        apiKey
                    )

                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {

                    _weatherState.postValue(
                        WeatherState.Success(
                            response.body()!!
                        )
                    )

                } else {

                    _weatherState.postValue(
                        WeatherState.Error(
                            "Lokasi tidak ditemukan"
                        )
                    )
                }

            } catch (e: Exception) {

                _weatherState.postValue(
                    WeatherState.Error(
                        e.message ?: "Error"
                    )
                )
            }
        }
    }
    fun getWeatherByCity(
        city: String,
        apiKey: String
    ) {

        _weatherState.value = WeatherState.Loading

        viewModelScope.launch {

            try {

                val response =
                    RetrofitClient.api.getWeather(
                        city,
                        apiKey
                    )

                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {

                    _weatherState.postValue(
                        WeatherState.Success(
                            response.body()!!
                        )
                    )

                } else {

                    _weatherState.postValue(
                        WeatherState.Error(
                            "Kota tidak ditemukan"
                        )
                    )
                }

            } catch (e: Exception) {

                _weatherState.postValue(
                    WeatherState.Error(
                        e.message ?: "Error"
                    )
                )
            }
        }
    }
}