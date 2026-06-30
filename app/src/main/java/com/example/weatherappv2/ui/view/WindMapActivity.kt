package com.example.weatherappv2.ui.view

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.weatherappv2.R
import com.example.weatherappv2.ui.viewmodel.WeatherState
import com.example.weatherappv2.ui.viewmodel.WeatherViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.TileOverlayOptions
import com.google.android.gms.maps.model.UrlTileProvider
import java.net.MalformedURLException
import java.net.URL
import java.util.Locale

class WindMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private val LOCATION_PERMISSION_CODE = 100
    private val apiKey = "b7267ca44b48317b3a7bd2683ab98cfa"

    private val weatherViewModel: WeatherViewModel by viewModels()

    // Variabel banyangan untuk menyimpan koordinat GPS live agar aman dari eror tipe data model
    private var liveLat: Double = 0.0
    private var liveLon: Double = 0.0

    // Deklarasi komponen UI BottomSheet
    private lateinit var tvLocation: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvWindSpeed: TextView
    private lateinit var tvWindDirection: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wind_map)

        // Inisialisasi komponen UI setelah setContentView
        tvLocation = findViewById(R.id.tvLocation)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvWindSpeed = findViewById(R.id.tvWindSpeed)
        tvWindDirection = findViewById(R.id.tvWindDirection)

        // Inisialisasi Google Maps Fragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Mengamati perubahan data cuaca (Weather State)
        setupWeatherObserver()
    }

    private fun setupWeatherObserver() {
        weatherViewModel.weatherState.observe(this) { state ->
            when (state) {
                is WeatherState.Success -> {
                    val data = state.weather

                    // FIX AMAN: Pakai liveLat dan liveLon dari GPS langsung, bukan dari objek 'coord' model yang eror
                    var realLocationName = data.name

                    if (liveLat != 0.0 && liveLon != 0.0) {
                        try {
                            val geocoder = Geocoder(this, Locale("id", "ID"))
                            val addresses = geocoder.getFromLocation(liveLat, liveLon, 1)
                            if (!addresses.isNullOrEmpty()) {
                                val locality = addresses[0].locality          // Nama Kecamatan
                                val subAdmin = addresses[0].subAdminArea      // Nama Kabupaten
                                realLocationName = locality ?: subAdmin ?: data.name
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    // Teks lokasi akurat tanpa intervensi model coord
                    tvLocation.text = "📍 $realLocationName"

                    tvTemperature.text = "🌡 ${data.main.temp.toInt()} °C"
                    tvWindSpeed.text = "💨 ${data.wind.speed} m/s"
                    tvWindDirection.text = "🧭 ${getWindDirection(data.wind.deg)}"
                }
                is WeatherState.Error -> {
                    tvLocation.text = "❌ Gagal memuat lokasi"
                }
                else -> {}
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.mapType = GoogleMap.MAP_TYPE_NORMAL

        // Set overlay angin OpenWeather
        val tileProvider = object : UrlTileProvider(256, 256) {
            override fun getTileUrl(x: Int, y: Int, zoom: Int): URL? {
                val urlString = "https://tile.openweathermap.org/map/wind_new/$zoom/$x/$y.png?appid=$apiKey"
                return try { URL(urlString) } catch (e: MalformedURLException) { null }
            }
        }
        mMap.addTileOverlay(TileOverlayOptions().tileProvider(tileProvider).transparency(0.5f))

        // Cek Permission Lokasi
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_CODE)
            return
        }

        mMap.isMyLocationEnabled = true

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Bikin konfigurasi request GPS yang agresif & real-time
        val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, 5000
        ).setMinUpdateIntervalMillis(2000).build()

        // Ambil lokasi secara live
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            object : com.google.android.gms.location.LocationCallback() {
                override fun onLocationResult(locationResult: com.google.android.gms.location.LocationResult) {
                    val location = locationResult.lastLocation
                    if (location != null) {
                        val myLocation = LatLng(location.latitude, location.longitude)

                        // Simpan koordinat murni dari hardware ke variabel global
                        liveLat = location.latitude
                        liveLon = location.longitude

                        // Bersihkan marker lama biar gak numpuk pas kamu gerak
                        mMap.clear()
                        mMap.addTileOverlay(TileOverlayOptions().tileProvider(tileProvider).transparency(0.5f))

                        // Tambah marker baru di posisi real-time
                        mMap.addMarker(
                            MarkerOptions()
                                .position(myLocation)
                                .title("Lokasi Saya")
                                .icon(com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_AZURE))
                        )

                        // Gerakkan kamera ke lokasi baru
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 10f))

                        // Tembak API Cuaca berdasarkan koordinat baru
                        weatherViewModel.getWeatherByLocation(location.latitude, location.longitude, apiKey)

                        // Stop update lokasi setelah berhasil dapet koordinat pertama biar hemat baterai
                        fusedLocationClient.removeLocationUpdates(this)
                    }
                }
            },
            android.os.Looper.getMainLooper()
        )
    }

    // Konversi derajat arah angin menjadi teks Bahasa Indonesia
    private fun getWindDirection(degree: Int): String {
        return when {
            degree >= 337 || degree < 22 -> "Utara"
            degree < 67 -> "Timur Laut"
            degree < 112 -> "Timur"
            degree < 157 -> "Tenggara"
            degree < 202 -> "Selatan"
            degree < 247 -> "Barat Daya"
            degree < 292 -> "Barat"
            else -> "Barat Laut"
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_CODE && grantResults.isNotEmpty()) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val mapFragment = supportFragmentManager
                    .findFragmentById(R.id.map) as SupportMapFragment
                mapFragment.getMapAsync(this)
            }
        }
    }
}