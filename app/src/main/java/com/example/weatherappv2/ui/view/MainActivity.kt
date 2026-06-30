package com.example.weatherappv2.ui.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.weatherappv2.R
import com.example.weatherappv2.model.WeatherResponse
import com.example.weatherappv2.ui.viewmodel.ForecastState
import com.example.weatherappv2.ui.viewmodel.ForecastViewModel
import com.example.weatherappv2.ui.viewmodel.WeatherState
import com.example.weatherappv2.ui.viewmodel.WeatherViewModel
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val apiKey = "b7267ca44b48317b3a7bd2683ab98cfa"

    private val viewModel: WeatherViewModel by viewModels()
    private val forecastViewModel: ForecastViewModel by viewModels()

    private lateinit var tvResult: TextView
    private lateinit var imgWeather: ImageView
    private lateinit var prefs: SharedPreferences
    private lateinit var progressBar: ProgressBar
    private lateinit var mainNestedScrollView: NestedScrollView

    private lateinit var tvForecastHeader: TextView
    private lateinit var rvForecast: RecyclerView
    private lateinit var etCity: EditText

    // Variabel bayangan untuk mengunci lokasi asli dari GPS hardware
    private var liveLat: Double = 0.0
    private var liveLon: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("settings", MODE_PRIVATE)

        etCity = findViewById(R.id.etCity)
        val lastCity = prefs.getString("last_city", "")

        // Jika tidak ada history pencarian kota, langsung panggil GPS secara otomatis saat start up
        if (!lastCity.isNullOrEmpty()) {
            etCity.setText(lastCity)
            viewModel.getWeatherByCity(lastCity, apiKey)
        } else {
            requestLiveLocation()
        }

        val btnSearch = findViewById<MaterialButton>(R.id.btnSearch)
        val btnLocation = findViewById<MaterialButton>(R.id.btnLocation)
        val btnHistory = findViewById<MaterialButton>(R.id.btnHistory)
        val switchTheme = findViewById<MaterialSwitch>(R.id.switchTheme)
        val btnForecast = findViewById<MaterialButton>(R.id.btnForecast)
        val btnWindMap = findViewById<MaterialButton>(R.id.btnWindMap)

        tvResult = findViewById(R.id.tvResult)
        imgWeather = findViewById(R.id.imgWeather)
        progressBar = findViewById(R.id.progressBar)

        tvForecastHeader = findViewById(R.id.tvForecastHeader)
        rvForecast = findViewById(R.id.rvForecast)
        mainNestedScrollView = findViewById(R.id.mainNestedScrollView)

        // --- SISTEM MODE GELAP / TERANG ---
        val isDark = prefs.getBoolean("dark_mode", false)
        switchTheme.isChecked = isDark

        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        // Observer Cuaca Saat Ini
        viewModel.weatherState.observe(this) { state ->
            when (state) {
                is WeatherState.Idle -> {
                    progressBar.visibility = android.view.View.GONE
                }
                is WeatherState.Loading -> {
                    progressBar.visibility = android.view.View.VISIBLE
                    tvResult.text = "Mengambil data cuaca..."
                }
                is WeatherState.Success -> {
                    progressBar.visibility = android.view.View.GONE
                    showWeather(state.weather)
                    focusOnResultCard()
                }
                is WeatherState.Error -> {
                    progressBar.visibility = android.view.View.GONE
                    tvResult.text = state.message
                }
            }
        }

        // Observer Prakiraan Cuaca
        forecastViewModel.forecastState.observe(this) { state ->
            when (state) {
                is ForecastState.Loading -> {
                    progressBar.visibility = android.view.View.VISIBLE
                }
                is ForecastState.Success -> {
                    progressBar.visibility = android.view.View.GONE
                    val forecastList = state.forecast.list
                    val displayList = ArrayList<ForecastDisplayData>()

                    for (i in 0 until minOf(5, forecastList.size)) {
                        val targetIndex = i * 8
                        if (targetIndex < forecastList.size) {
                            val item = forecastList[targetIndex]
                            val rawDate = item.dt_txt.substring(5, 10)

                            displayList.add(
                                ForecastDisplayData(
                                    dayTitle = "Hari ${i + 1}",
                                    dateText = rawDate,
                                    temp = item.main.temp.toString(),
                                    desc = item.weather[0].description.replaceFirstChar { it.uppercase() },
                                    iconCode = item.weather[0].icon
                                )
                            )
                        }
                    }

                    tvForecastHeader.visibility = android.view.View.VISIBLE
                    rvForecast.visibility = android.view.View.VISIBLE
                    rvForecast.adapter = ForecastAdapter(displayList)

                    Toast.makeText(this, "Forecast berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
                is ForecastState.Error -> {
                    progressBar.visibility = android.view.View.GONE
                    Toast.makeText(this, "Gagal memuat forecast: ${state.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        btnSearch.setOnClickListener {
            val city = etCity.text.toString().trim()
            if (city.isEmpty()) {
                etCity.error = "Nama kota wajib diisi!"
                return@setOnClickListener
            }
            // Reset koordinat live karena user mencari manual lewat ketikan teks kota
            liveLat = 0.0
            liveLon = 0.0
            viewModel.getWeatherByCity(city, apiKey)
            saveHistory(city)
        }

        // Tombol lokasi dipaksa refresh mencari koordinat live agresif
        btnLocation.setOnClickListener {
            requestLiveLocation()
        }

        btnHistory.setOnClickListener {
            val historyPrefs = getSharedPreferences("weather_history", Context.MODE_PRIVATE)
            val history = historyPrefs.getString("cities", "Belum ada riwayat")

            AlertDialog.Builder(this)
                .setTitle("Riwayat Pencarian")
                .setMessage(history)
                .setPositiveButton("Tutup", null)
                .setNegativeButton("Hapus") { _, _ ->
                    historyPrefs.edit().remove("cities").apply()
                    Toast.makeText(this, "Riwayat berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        btnForecast.setOnClickListener {
            val city = etCity.text.toString().trim()
            if (city.isEmpty()) {
                etCity.error = "Masukkan nama kota terlebih dahulu"
                return@setOnClickListener
            }
            forecastViewModel.getForecast(city, apiKey)
        }

        btnWindMap.setOnClickListener {
            startActivity(Intent(this, WindMapActivity::class.java))
        }
    }

    // Fungsi khusus pemanggil GPS Real-Time Berakurasi Tinggi
    private fun requestLiveLocation() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }

        Toast.makeText(this, "Mencari koordinat live GPS kamu...", Toast.LENGTH_SHORT).show()

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 4000
        ).setMinUpdateIntervalMillis(2000).build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    val location = locationResult.lastLocation
                    if (location != null) {
                        // Simpan posisi hardware asli ke variabel global
                        liveLat = location.latitude
                        liveLon = location.longitude

                        viewModel.getWeatherByLocation(location.latitude, location.longitude, apiKey)
                        etCity.text.clear()
                        fusedLocationClient.removeLocationUpdates(this)
                    }
                }
            },
            mainLooper
        )
    }

    private fun showWeather(data: WeatherResponse) {
        val updateTime = SimpleDateFormat("EEEE, dd MMM", Locale("id", "ID")).format(Date())
        findViewById<TextView>(R.id.tvCurrentDate).text = updateTime

        // --- ANTIDOTE GOMBONG: Menerjemahkan koordinat GPS murni menjadi nama asli Indonesia ---
        var realCityName = data.name

        if (liveLat != 0.0 && liveLon != 0.0) {
            try {
                val geocoder = Geocoder(this, Locale("id", "ID"))
                val addresses = geocoder.getFromLocation(liveLat, liveLon, 1)
                if (!addresses.isNullOrEmpty()) {
                    val locality = addresses[0].locality          // Nama Kecamatan (misal: Pejagoan)
                    val subAdmin = addresses[0].subAdminArea      // Nama Kabupaten (misal: Kebumen)
                    realCityName = locality ?: subAdmin ?: data.name
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Tampilkan nama wilayah yang sudah divalidasi Geocoder
        findViewById<TextView>(R.id.tvCityName).text = "📍 $realCityName"

        findViewById<TextView>(R.id.tvMainTemp).text = "${data.main.temp.toInt()}°"
        findViewById<TextView>(R.id.tvWeatherDesc).text = data.weather[0].description

        findViewById<TextView>(R.id.tvWindValue).text = "${data.wind.speed} m/s"
        findViewById<TextView>(R.id.tvHumidityValue).text = "${data.main.humidity} %"

        val iconCode = data.weather[0].icon
        val aestheticIconUrl = "https://openweathermap.org/img/wn/$iconCode@4x.png"
        Glide.with(this)
            .load(aestheticIconUrl)
            .into(imgWeather)
    }

    private fun focusOnResultCard() {
        mainNestedScrollView.post {
            mainNestedScrollView.smoothScrollTo(0, findViewById<com.google.android.material.card.MaterialCardView>(R.id.weatherCard).top)
        }
    }

    private fun saveHistory(city: String) {
        val historyPrefs = getSharedPreferences("weather_history", Context.MODE_PRIVATE)
        prefs.edit().putString("last_city", city).apply()

        val oldHistory = historyPrefs.getString("cities", "")
        val newHistory = oldHistory + city + "\n"

        historyPrefs.edit().putString("cities", newHistory).apply()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_about -> {
                Toast.makeText(this, "Weather App v2.0", Toast.LENGTH_LONG).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}