# Tugas Pertemuan 10 — Secure Session Challenge
### AuthState • AuthRepository • Token/Session • Navigation Guard • Logout

Aplikasi Android berbasis **Jetpack Compose** dengan arsitektur **MVVM + Repository Pattern** yang dikembangkan dari Pertemuan 9 dengan menambahkan **Authentication Gate** dan **Secure Session Architecture** terstruktur menggunakan **Kotlin Coroutines**, **StateFlow**, **Navigation Guard**, dan **Session Lifecycle Management**.

---

## 👤 Identitas Mahasiswa & Tugas
* **Nama:** Adham Maula Tirtasaputra
* **NIM:** 0102524001
* **Digit Terakhir NIM:** `1` ➔ **Variasi Protected Area:** **Profile / Account** (Hanya pengguna `SignedIn` yang dapat mengkases halaman Profil & Akun)
* **Pilihan Provider:** **Opsi A — FakeAuthProvider / Mock Session Boundary**
* **Mata Kuliah:** Pemrograman Bergerak
* **Dosen Pengampu:** Dody
* **Program Studi:** Informatika — Universitas Al Azhar Indonesia
* **Repository Git:** [https://github.com/adhammmaula/PB10_AdhamMaula](https://github.com/adhammmaula/PB10_AdhamMaula)

---

## 🎯 Fitur & Ketentuan Pertemuan 10
1. **AuthState Management:** `AuthState` terstruktur dengan 4 kondisi: `Loading`, `SignedOut`, `SignedIn(user: UserSession)`, dan `Error(message: String)`.
2. **AuthRepository Boundary:** Memisahkan logika autentikasi dan penyimpanan token/sesi melalui `AuthRepository` & `DefaultAuthRepository`.
3. **AuthViewModel:** Mengekspor `StateFlow<AuthState>` read-only untuk dikonsumsi antarmuka UI.
4. **Root Navigation & Auth Gate:** Root NavHost memisahkan `AuthGraph` (`login`) dan `MainGraph` (`posts`, `post_detail/{postId}`, `profile`).
5. **Protected Area Guard (Digit NIM 1):** Halaman `ProfileScreen` dilindungi guard navigasi. Akses tanpa login akan ditolak & diredirect langsung ke `login`.
6. **Session Expiry (HTTP 401) Simulation:** Menyediakan simulasi penanganan sesi kadaluarsa 401 Unauthorized secara terisolasi tanpa memicu infinite loop.
7. **Security Hygiene:** Tidak ada password, token, atau secret yang ditampilkan secara polos di Logcat, screenshot, atau repository Git.

---

## 🏗️ Arsitektur Authentication & Navigation Guard

```text
┌────────────────────────────────────────────────────────────────────────┐
│                        APP ROOT NAVIGATION                             │
│                           AppNavigation                                │
│                     (Auth Gate & Protected Guard)                      │
└───────────────────┬────────────────────────────────┬───────────────────┘
                    │ SignedOut / Auth Failed        │ SignedIn
                    ▼                                ▼
┌───────────────────────────────────────┐┌───────────────────────────────┐
│              AUTH GRAPH               ││          MAIN GRAPH           │
│  AuthScreen (Sign In Form)            ││  ├── PostListScreen           │
│                                       ││  ├── PostDetailScreen        │
│                                       ││  └── ProfileScreen           │
│                                       ││      (Protected Area)        │
└───────────────────┬───────────────────┘└───────────────┬───────────────┘
                    │                                    │
                    └───────────────────┬────────────────┘
                                        ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        VIEWMODEL & REPOSITORY                          │
│  AuthViewModel (authState: StateFlow<AuthState>)                       │
│  └── DefaultAuthRepository (UserSession, Token Masking, Expiry 401)   │
└────────────────────────────────────────────────────────────────────────┘
```

---

## ⚙️ Rincian Komponen Sesi & Keamanan

- **UserSession (`data/auth/UserSession.kt`):** Entitas pembawa data sesi pengguna (`username`, `email`, `token`, `isExpired`).
- **AuthRepository (`data/auth/AuthRepository.kt` & `DefaultAuthRepository.kt`):** Kontrak & implementasi penyimpan sesi terenkapsulasi.
- **AuthViewModel (`ui/auth/AuthViewModel.kt`):** Mengelola StateFlow `authState` terikat `viewModelScope`.
- **AuthScreen (`ui/auth/AuthScreen.kt`):** Form login aman dengan visual transformation password, tombol demo akun, dan umpan balik error.
- **ProfileScreen (`ui/screens/ProfileScreen.kt`):** Protected Area untuk NIM digit 1, dilengkapi informasi sesi, token masking, tombol **Simulasikan Expired Session (401)**, dan tombol **Logout / Sign Out**.

---

## 🧪 Skenario Pengujian Wajib

Aplikasi telah diuji dan memenuhi seluruh 8 skenario wajib:

| No | Skenario Pengujian | Hasil Pengujian |
| :-: | :--- | :--- |
| 1 | **Cold Launch tanpa Sesi** | Aplikasi otomatis mengarah ke `AuthScreen` (`login`). |
| 2 | **Sign-In Success** | Memasukkan username & password berhasil membuka `MainGraph` (Daftar Artikel & Profil). |
| 3 | **Sign-In Error / Cancel** | Mengisi credential tidak valid atau password < 4 karakter menampilkan pesan error tanpa crash. |
| 4 | **Akses Protected Route saat SignedOut** | Mencoba membuka rute `profile` langsung ditolak & diredirect ke `login`. |
| 5 | **Simulasi Expired Session (401)** | Menekan *Simulasikan Session Expired (401)* di ProfileScreen memicu recovery teratur kembali ke `SignedOut` tanpa loop. |
| 6 | **Logout / Sign Out** | Menekan tombol Logout membersihkan sesi dan mengembalikan aplikasi ke `AuthGraph`. |
| 7 | **Rotation setelah Login** | Rotasi layar (Portrait ↔ Landscape) saat `SignedIn` menjaga konsistensi state sesi. |
| 8 | **Security Hygiene** | Token ditampilkan tersembunyi/masked (`sec_to***`) dan tidak ada secret yang bocor. |

---

## 📌 Rekomendasi 6 Commit Git Progress

Pengerjaan dapat didokumentasikan ke dalam 6 commit bertahap berikut:

1. `add auth model and session entity` — Menambahkan `UserSession` & `AuthState` sealed interface.
2. `add auth repository boundary and fake provider` — Menambahkan `AuthRepository` interface & `DefaultAuthRepository`.
3. `add auth viewmodel with stateflow` — Menambahkan `AuthViewModel` yang mengekspor read-only `StateFlow<AuthState>`.
4. `add auth screen and login form` — Membuat antarmuka `AuthScreen` dengan form login & validasi credential.
5. `add navigation guard and auth gate` — Merefactor `AppNavigation` dengan Auth Gate (AuthGraph & MainGraph).
6. `add profile protected area and session expiry logout` — Menambahkan protected area `ProfileScreen` (digit NIM 1), simulasi 401 session expired, dan penanganan logout.

---

## 🤖 Deklarasi Penggunaan AI

**Penggunaan AI:** **Menggunakan AI** (*Google Gemini*)

* **Tool AI yang digunakan:** Google Gemini (Assist via IDE Plugin / Agent System).
* **Bagian yang dibantu:**
  1. Perancangan struktur `AuthState` (`Loading`, `SignedOut`, `SignedIn`, `Error`) dan `AuthRepository` boundary.
  2. Implementasi **Auth Gate** & **Protected Navigation Guard** pada Compose Navigation `AppNavigation.kt`.
  3. Pembuatan `ProfileScreen` sebagai area terproteksi untuk NIM digit 1 serta penyusunan dokumentasi `README.md`.
* **Contoh Prompt:**  
  *"Buatkan Auth Gate navigation di Jetpack Compose dengan AuthState StateFlow, memisahkan AuthGraph dan MainGraph, serta protected route guard untuk ProfileScreen."*
* **Perubahan Mandiri:**  
  Memvalidasi integrasi `DefaultAuthRepository`, menyesuaikan visual transformation password pada `AuthScreen`, memverifikasi alur simulasi 401 session expired, dan menguji 8 skenario pengujian secara mandiri.
