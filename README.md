# LokerID - Informasi Lowongan Kerja Indonesia

Aplikasi Android untuk menampilkan informasi lowongan kerja terbaru di Indonesia.

## 📱 Fitur Utama

- **Pencarian Lowongan** - Cari lowongan berdasarkan posisi atau perusahaan
- **Filter Kategori** - Filter berdasarkan bidang pekerjaan (IT, Design, Marketing, dll)
- **Filter Lokasi** - Filter berdasarkan kota (Jakarta, Bandung, Surabaya, dll)
- **Detail Lowongan** - Lihat informasi lengkap lowongan kerja
- **Tautan Sumber Resmi** - Akses langsung ke sumber lowongan

## 🛠️ Teknologi

- **Bahasa**: Kotlin
- **Arsitektur**: MVVM (Model-View-ViewModel)
- **Networking**: Retrofit + Gson
- **Async**: Kotlin Coroutines
- **UI**: Material Design 3
- **State Management**: ViewModel + LiveData
- **List**: RecyclerView dengan DiffUtil

## 📁 Struktur Package

```
com.lokerid.app
│
├── data
│   ├── model         # Data classes (Job, JobResponse, Resource)
│   ├── api           # Retrofit service & client
│   └── repository    # Data repository
│
├── ui
│   ├── splash        # Splash screen
│   ├── home          # Home screen dengan list lowongan
│   └── detail        # Detail lowongan
│
├── viewmodel         # ViewModels untuk setiap screen
│
└── utils             # Utility classes & extensions
```

## 🚀 Cara Menjalankan

1. **Buka Project**
   - Buka Android Studio
   - File → Open → Pilih folder `LokerID`

2. **Sync Gradle**
   - Tunggu proses sync selesai
   - Pastikan semua dependencies terdownload

3. **Run Aplikasi**
   - Pilih emulator atau device
   - Klik Run (▶️) atau tekan `Shift + F10`

## 📋 Requirements

- Android Studio Hedgehog (2023.1.1) atau lebih baru
- Minimum SDK: 21 (Android 5.0)
- Target SDK: 34 (Android 14)
- Kotlin 1.9.20
- Gradle 8.2

## 🎨 Screenshots

### Splash Screen
- Logo aplikasi dengan animasi fade-in
- Tagline "Informasi Lowongan Kerja Terpercaya"

### Home Screen
- Greeting header
- Search box untuk pencarian
- Category chips untuk filter bidang
- Location selector untuk filter lokasi
- List lowongan dengan CardView
- Pull-to-refresh
- Shimmer loading effect
- Empty state & error handling

### Detail Screen
- Header dengan info lengkap lowongan
- Deskripsi pekerjaan
- Kualifikasi (bullet points)
- Informasi gaji (jika tersedia)
- Tombol "Lihat di Sumber Resmi"

## 🔧 Konfigurasi API

Aplikasi menggunakan mock data untuk demo. Untuk menggunakan API nyata:

1. Buka `RetrofitClient.kt`
2. Ubah `BASE_URL` ke endpoint API yang sesuai
3. Buka `JobRepository.kt`
4. Set `useMockData = false`

## 📝 Catatan

- Aplikasi ini bukan platform rekrutmen, hanya penyaji informasi lowongan kerja
- Data lowongan bersumber dari API atau mock data untuk demo
- Tautan sumber resmi akan membuka browser eksternal

## 👨‍💻 Dikembangkan dengan

- Kotlin
- Android Jetpack Components
- Material Design Guidelines
- Clean Architecture Principles
