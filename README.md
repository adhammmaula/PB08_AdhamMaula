# Tugas Pertemuan 9 — Reactive Data Pipeline Challenge
### Coroutines • Flow • StateFlow • Repository • Compose

Aplikasi Android berbasis **Jetpack Compose** dengan arsitektur **MVVM + Repository Pattern** yang direfactor dari tugas REST API Pertemuan 8 menjadi aplikasi dengan **pipeline data asynchronous dan reactive** yang terstruktur menggunakan **Kotlin Coroutines**, **Flow**, **StateFlow**, dan **Lifecycle-aware Compose UI**.

---

## 👤 Identitas Mahasiswa & Tugas
* **Nama:** Adham Maula Tirtasaputra
* **NIM:** 0102524001
* **Digit Terakhir NIM:** `1` ➔ **Tema:** **Post / Artikel** (Search title + refresh)
* **Mata Kuliah:** Pemrograman Bergerak
* **Dosen Pengampu:** Dody
* **Program Studi:** Informatika — Universitas Al Azhar Indonesia
* **Repository Git:** [https://github.com/adhammmaula/PB09_AdhamMaula](https://github.com/adhammmaula/PB09_AdhamMaula_0102524001)

---

## 🎯 Tujuan & Refactoring Pertemuan 9
Merefactor project REST API Pertemuan 8 dengan menempatkan Coroutines, Flow, StateFlow, ViewModel, dan Repository pada layer yang tepat dengan prinsip:
1. **Clean Architecture Boundary:** Menjaga pemisahan layer agar UI & ViewModel tidak langsung memanggil Retrofit/DAO secara langsung.
2. **One-Shot & Data Stream Operations:** Menyiapkan fungsi `suspend` untuk one-shot operation (`refreshPosts()`, `getPostById()`) dan `Flow` stream data (`postsFlow`).
3. **Reactive Search Pipeline:** Menggabungkan stream pencarian dan data secara reaktif tanpa menggunakan tombol *Submit*.
4. **Lifecycle-Aware UI:** Mengoleksi state di UI mengggunakan `collectAsStateWithLifecycle()`.

---

## 🏗️ Arsitektur Data Pipeline Reaktif

```text
┌────────────────────────────────────────────────────────────────────────┐
│                        COMPOSE UI LAYER                                │
│  PostListScreen (collectAsStateWithLifecycle) / PostDetailScreen       │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Events (onSearchQueryChange, refreshPosts)
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        VIEWMODEL LAYER                                 │
│  PostViewModel (viewModelScope)                                        │
│  ├── searchQuery (StateFlow<String>)                                  │
│  ├── isRefreshing (StateFlow<Boolean>)                                 │
│  └── uiState (StateFlow<PostUiState>) ◄── Reactive Pipeline (combine)  │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Flow Data Stream & Suspend Calls
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                       REPOSITORY LAYER                                 │
│  PostRepository                                                        │
│  ├── postsFlow: Flow<List<PostDto>>  (Data Stream)                      │
│  ├── refreshPosts(): suspend         (One-Shot Refresh)                 │
│  └── getPostById(): suspend          (One-Shot Detail)                  │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Retrofit Calls
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                     REMOTE DATA SOURCE LAYER                           │
│  PostApiService & RetrofitClient (JSONPlaceholder API)                │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 💡 Operator Flow yang Digunakan

Pada `PostViewModel`, pipeline pencarian dan pemrosesan data dibentuk menggunakan **5 Operator Flow**:

1. **`debounce(300L)`**: Menunda emisi kata kunci pencarian selama 300 ms ketika pengguna mengetik dengan cepat (*rapid search*), mencegah pencarian berulang yang tidak perlu.
2. **`distinctUntilChanged()`**: Mencegah pemrosesan data berulang jika kata kunci pencarian yang dipancarkan sama persis dengan emisi sebelumnya.
3. **`combine(...)`**: Menggabungkan 4 stream data secara reaktif (`searchQuery`, `postsFlow`, `isRefreshing`, dan `errorMessage`) menjadi satu kesatuan `PostUiState`.
4. **`catch { ... }`**: Menangkap exception yang terjadi pada pipeline tanpa menelan `CancellationException` demi menjaga kelangsungan *structured concurrency*.
5. **`stateIn(...)`**: Mengonversi pipeline Flow dingin (*cold flow*) menjadi `StateFlow` read-only yang hangat (*hot flow*) yang terikat pada `viewModelScope`.

---

## ⚙️ Fitur Utama & Penanganan UI State

1. **Reactive Search Bar (Tanpa Tombol Submit):** Fitur pencarian reaktif pada `PostListScreen` dengan `OutlinedTextField`, icon pencarian, dan icon pembersih kata kunci (X). Filter berjalan otomatis seiring pengguna mengetik.
2. **Lifecycle-Aware State Collection:** Pengumpulan state di seluruh *Composable* menggunakan `collectAsStateWithLifecycle()` dari `androidx.lifecycle:lifecycle-runtime-compose`.
3. **Penanganan State Lengkap:**
   - **`Loading` / `Refreshing`:** Menampilkan indikator pemuatan melingkar maupun linier saat data dimuat dari jaringan.
   - **`Success`:** Menampilkan daftar artikel yang lolos filter pencarian beserta jumlah artikel yang ditemukan.
   - **`Empty`:** Menampilkan UI khusus ketika tidak ada artikel yang cocok dengan kata kunci pencarian (dilengkapi tombol *Reset Pencarian*).
   - **`Error` & `Retry`:** Menangkap kesalahan koneksi (`IOException`) dan HTTP error (`HttpException`) tanpa *crash*, serta menyediakan tombol **Coba Lagi (Retry)**.

---

## 📁 Struktur Package Project

```text
com.example.tugasku_adhammaula_0102524001
├── data
│   ├── dto
│   │   └── PostDto.kt                # Data model artikel JSONPlaceholder
│   ├── local                         # Data layer lokal (Room & DataStore)
│   ├── remote
│   │   ├── PostApiService.kt         # Service interface Retrofit (@GET posts & posts/{id})
│   │   └── RetrofitClient.kt         # Konfigurasi instance Retrofit & OkHttp Logging
│   └── repository
│       ├── PostRepository.kt         # Repository (suspend function + Flow data stream)
│       └── TugasRepository.kt        # Repository fitur TugasKu (base project)
├── ui
│   ├── navigation
│   │   └── AppNavigation.kt          # Compose Navigation (rute: "posts", "post_detail/{postId}")
│   ├── screens
│   │   ├── PostListScreen.kt         # Screen daftar artikel reaktif + pencarian + state
│   │   ├── PostDetailScreen.kt       # Screen detail artikel
│   │   ├── DaftarTugasScreen.kt      # Base screen TugasKu
│   │   ├── DetailTugasScreen.kt      # Base screen detail TugasKu
│   │   └── FormTugasScreen.kt        # Base screen form TugasKu
│   ├── theme                         # Material 3 Theme, Typography, & Color
│   └── viewmodel
│       ├── PostViewModel.kt          # ViewModel reactive pipeline (debounce, combine, stateIn)
│       └── TugasViewModel.kt         # ViewModel fitur TugasKu
└── MainActivity.kt                   # Activity utama & inisialisasi ViewModel
```

---

## 🧪 Skenario Pengujian Wajib

Aplikasi telah diuji dan memenuhi 6 skenario wajib:

| No | Skenario Pengujian | Hasil Pengujian |
| :-: | :--- | :--- |
| 1 | **Normal** | Data 100 artikel berhasil dimuat saat aplikasi dibuka pertama kali. |
| 2 | **Rapid Search** | Input kata kunci cepat (misal: `"sunt"`) ter-debounce 300 ms secara halus tanpa kendala lag/flicker. |
| 3 | **Offline** | Saat jaringan dimatikan lalu di-refresh, UI berpindah ke state Error + pesan jelas dan tombol Retry. |
| 4 | **Rotation** | Mengubah orientasi layar (Portrait ↔ Landscape) mempertahankan state pencarian & daftar artikel tanpa memicu network call ulang. |
| 5 | **Empty State** | Mengetik query yang tidak cocok (misal: `"xyz123"`) menampilkan state Empty dan opsi *Reset Pencarian*. |
| 6 | **Retry** | Menyalakan kembali koneksi internet dan menekan tombol *Coba Lagi (Retry)* berhasil memulihkan data artikel. |

---

## 📌 Contoh Git Commit Progress

Pengerjaan dilakukan secara bertahap dengan commit message terstruktur:
* `refactor repository contract`
* `add flow data stream`
* `add viewmodel stateflow`
* `add reactive search pipeline`
* `handle refresh and error`
* `test offline rotation and cleanup`

---

## 🤖 Deklarasi Penggunaan AI

**Penggunaan AI:** **Menggunakan AI** (*Google Gemini*)

* **Tool AI yang digunakan:** Google Gemini (Assist via IDE Plugin / Agent System).
* **Bagian yang dibantu:**
  1. Merancang pipeline operator Flow (`combine`, `debounce`, `distinctUntilChanged`, `catch`, `stateIn`) pada `PostViewModel`.
  2. Menyusun pengumpulan state *lifecycle-aware* (`collectAsStateWithLifecycle`) pada `PostListScreen` & `PostDetailScreen`.
  3. Menyusun laporan PDF & dokumentasi `README.md`.
* **Contoh Prompt:**  
  *"Buatkan reactive data pipeline menggunakan Flow combine dan debounce untuk fitur search artikel pada PostViewModel, sertakan koleksi state dengan collectAsStateWithLifecycle di Compose UI."*
* **Perubahan Mandiri:**  
  Menyesuaikan `PostRepository` contract, memvalidasi pemisahan layer arsitektur, menyelaraskan navigasi `AppNavigation`, serta melakukan pengujian langsung pada 6 skenario wajib.
