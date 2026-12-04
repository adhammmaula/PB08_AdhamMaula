# Tugas Pertemuan 8 — Remote Data Challenge (REST API + Retrofit)

Aplikasi Android berbasis **Jetpack Compose** dengan arsitektur **MVVM + Repository Pattern** untuk mengambil dan menampilkan daftar serta detail artikel (*Post*) secara *real-time* dari REST API menggunakan **Retrofit** dan **Gson Converter**.

## Identitas Mahasiswa
* **Nama:** Adham Maula Tirtasaputra
* **NIM:** 0102524001 (Digit terakhir NIM: `1` — Tema: **Post / Artikel**)
* **Program Studi:** Informatika — Universitas Al Azhar Indonesia
* **Mata Kuliah:** Pemrograman Bergerak (3 SKS)
* **Repository GitHub:** [https://github.com/adhammmaula/PB08_AdhamMaula](https://github.com/adhammmaula/PB08_AdhamMaula)

---

## Endpoint REST API yang Digunakan
Sumber data utama menggunakan **JSONPlaceholder** (`https://jsonplaceholder.typicode.com/`):

| Method | Endpoint | Deskripsi |
| :--- | :--- | :--- |
| `GET` | `posts` | Mengambil seluruh daftar artikel (100 item) beserta `userId`, `id`, `title`, dan `body`. |
| `GET` | `posts/{id}` | Mengambil detail lengkap satu artikel berdasarkan parameter `id` yang dipilih pengguna. |

---

## Fitur Utama
1. **Daftar Artikel (`PostListScreen`):** Menampilkan daftar artikel dari REST API menggunakan `LazyColumn` dengan informasi nomor post, ID penulis, judul, dan ringkasan isi artikel.
2. **Detail Artikel (`PostDetailScreen`):** Menampilkan judul lengkap, metadata (`Post ID` dan `Author ID`), serta isi lengkap artikel berdasarkan ID item yang diklik pada halaman daftar.
3. **Manajemen UI State Lengkap:** Menangani seluruh kondisi *network request* melalui `PostUiState` dan `PostDetailUiState` (`Loading`, `Success`, `Empty`, dan `Error`).
4. **Error Handling & Retry:** Menangkap kegagalan koneksi internet (`IOException`) maupun kesalahan respons server/endpoint (`HttpException`) tanpa membuat aplikasi *crash*, lengkap dengan tombol **Retry** dan tombol **Refresh** untuk memuat ulang data.
5. **Arsitektur Data Layer Terpisah:** Akses jaringan diisolasi sepenuhnya pada `RetrofitClient`, `PostApiService`, dan `PostRepository` sehingga *ViewModel* dan *Composable* tidak bergantung langsung pada detail implementasi Retrofit.

---

## Struktur Package
```text
com.example.tugasku_adhammaula_0102524001
├── data
│   ├── dto
│   │   └── PostDto.kt                # Data class pemetaan respons JSON artikel
│   ├── local                         # Penyimpanan lokal dari base project sebelumnya (Room & DataStore)
│   ├── remote
│   │   ├── PostApiService.kt         # Interface endpoint Retrofit (@GET posts & posts/{id})
│   │   └── RetrofitClient.kt         # Konfigurasi instance Retrofit, Gson, & OkHttp Logging
│   └── repository
│       ├── PostRepository.kt         # Abstraksi sumber data remote untuk ViewModel
│       └── TugasRepository.kt        # Repository lokal dari base project sebelumnya
├── ui
│   ├── navigation
│   │   └── AppNavigation.kt          # Pengaturan rute Compose Navigation (posts & post_detail/{postId})
│   ├── screens
│   │   ├── PostListScreen.kt         # Tampilan daftar artikel + penanganan state Loading/Empty/Error/Retry
│   │   └── PostDetailScreen.kt       # Tampilan detail artikel berdasarkan ID
│   ├── theme                         # Konfigurasi tema Material 3, warna, dan tipografi
│   └── viewmodel
│       └── PostViewModel.kt          # Pengelolaan StateFlow UI State dan coroutine network call
└── MainActivity.kt                   # Entry point utama aplikasi

Dalam pengerjaan tugas ini, saya menggunakan bantuan tool AI Google Gemini sebagai asisten pendamping teknis pada bagian berikut:

Perancangan Arsitektur & Konfigurasi Dependensi: Membantu menyusun konfigurasi Retrofit, Gson Converter, dan OkHttp Logging Interceptor pada libs.versions.toml dan build.gradle.kts.

Penyusunan Kerangka Data Layer & State Management: Membantu menyusun struktur PostDto, PostApiService, RetrofitClient, PostRepository, serta manajemen StateFlow (Loading, Success, Empty, Error) pada PostViewModel.

Penyusunan Antarmuka Compose & Dokumentasi: Membantu menyusun kerangka komponen UI PostListScreen, PostDetailScreen, rute navigasi, serta penyusunan struktur dokumentasi README.md