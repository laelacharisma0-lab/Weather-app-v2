# 🌤️ WeatherApp v2.0

WeatherApp v2.0 adalah aplikasi pelacak cuaca berbasis Android modern yang dirancang dengan antarmuka **Glassmorphism UI** (iPhone-Style Dark Mode). Aplikasi ini menyajikan informasi cuaca real-time, prakiraan cuaca (forecast) beberapa hari ke depan, serta visualisasi peta pergerakan arah dan kecepatan angin secara dinamis menggunakan OpenWeatherMap API dan Google Maps SDK.

---

## 🚀 Fitur Utama
- **Real-time Live GPS Tracking:** Mendeteksi lokasi pengguna secara akurat menggunakan *Fused Location Provider Client* dan mengonversi koordinat langsung menjadi nama wilayah Indonesia melalui *Geocoder*.
- **Modern Glassmorphism UI:** Desain antarmuka premium, bersih, dan *thumb-friendly* yang mendukung peralihan tema gelap (*Dark Mode*).
- **Weather Forecast:** Menampilkan ramalan cuaca berkala untuk memantau kondisi beberapa hari ke depan.
- **Interactive Wind Map Overlay:** Integrasi Google Maps dengan Tile Overlay khusus untuk memetakan kondisi angin global secara real-time.
- **Search History & Caching:** Menyimpan riwayat pencarian kota sebelumnya menggunakan *SharedPreferences*.

---

## 🛠️ Daftar Tech Stack & Library Pihak Ketiga

Aplikasi ini dibangun menggunakan ekosistem pengembangan Android modern:

### Core Stack
- **Language:** Kotlin
- **IDE:** Android Studio
- **Architecture:** MVVM (Model-View-ViewModel) dengan LiveData dan ViewModel Component.
- **UI Framework:** Android Jetpack (ConstraintLayout, Material Design 3).

### Library Pihak Ketiga (Third-Party Libraries)
1. **Google Play Services Location (`com.google.android.gms:play-services-location`)**
   Used for capturing real-time hardware GPS coordinates aggressively with high accuracy.
2. **Google Maps SDK for Android (`com.google.android.gms:play-services-maps`)**
   Used to render interactive maps and handle `UrlTileProvider` overlays for wind data.
3. **Glide (`com.github.bumptech.glide:glide`)**
   An image loading and caching library used to smoothly fetch and display weather state icons from OpenWeather URLs.
4. **Retrofit & GSON Converter (`com.squareup.retrofit2:retrofit`)**
   Type-safe HTTP client for Android to fetch data asynchronously from the OpenWeather API endpoints.

---

## ⚙️ Langkah-Langkah Instalasi & Cara Running

Ikuti panduan berikut untuk menjalankan project ini di komputer lokal atau perangkat Android Anda:

### Prerequisites
- Android Studio Jellyfish (atau versi yang lebih baru).
- Gradle JDK versi 17 atau yang kompatibel.
- Android SDK 34 (Android 14) atau di atasnya.

### 1. Clone Repository
Buka terminal/git bash Anda dan jalankan perintah berikut:
```bash
git clone [https://github.com/alvittt/weather_app)
2. Konfigurasi API Key
Aplikasi ini membutuhkan API Key dari OpenWeatherMap.
Jika Anda ingin mengganti atau memastikan kunci aktif, pastikan variabel apiKey di dalam file MainActivity.kt dan WindMapActivity.kt sudah terisi dengan benar:

Kotlin
private val apiKey = "b7267ca44b48317b3a7bd2683ab98cfa"
3. Membuka Project di Android Studio
Buka Android Studio.

Pilih File > Open... lalu arahkan ke direktori hasil clone repository ini.

Tunggu proses Gradle Sync selesai hingga seluruh dependensi terunduh dengan sempurna.

4. Menjalankan Aplikasi (Running)
Sambungkan HP Android fisik melalui USB Debugging atau gunakan Android Virtual Device (Emulator).

Pastikan perangkat terhubung ke internet dan fitur lokasi/GPS aktif.

Klik tombol Run 'app' (ikon Play hijau) di bar atas Android Studio atau gunakan pintasan Shift + F10.