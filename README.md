# Masakin

Aplikasi resep masakan **offline-first** untuk Android yang membantu kamu memasak dari bahan yang sudah ada di kulkas. Dibuat sepenuhnya dengan **Kotlin native** dan Jetpack Compose.

> Status: dalam pengembangan

## Fitur

- [ ] **Masak dari isi kulkas** — input bahan yang ada, resep diurutkan berdasarkan persentase bahan yang cocok
- [ ] **Mode masak** — langkah per layar, layar tetap menyala, beberapa timer paralel
- [ ] **Skala porsi & konversi satuan** — ubah jumlah porsi, takaran menyesuaikan otomatis
- [ ] **Daftar belanja gabungan** — bahan dari beberapa resep digabung otomatis
- [ ] **Offline-first** — semua fitur utama jalan tanpa internet
- [ ] *(Opsional)* Scan bahan lewat kamera dengan ML Kit / TFLite
- [ ] *(Opsional)* Sinkronisasi favorit dan menu mingguan saat online

## Tech Stack

| Bagian | Teknologi |
| --- | --- |
| Bahasa | Kotlin |
| UI | Jetpack Compose |
| Database lokal | Room (SQLite) |
| Code generation | KSP |
| Min SDK | 26 (Android 8.0) |

## Skema Database

Lima tabel utama di Room:

- `recipes` — data resep (nama, porsi, waktu masak, favorit)
- `ingredients` — master bahan (nama dinormalisasi lowercase)
- `recipe_ingredients` — relasi resep dan bahan (jumlah, satuan, flag skala porsi)
- `recipe_steps` — langkah memasak, dengan timer opsional per langkah
- `pantry_items` — bahan yang sedang tersedia di kulkas pengguna

## Cara Menjalankan

1. Clone repo ini
   ```bash
   git clone https://github.com/lioneljevoon12/Masakin.git
   ```
2. Buka di Android Studio
3. Sync Gradle, lalu Run di emulator atau perangkat fisik

## Screenshot

*Segera hadir.*

## Roadmap

1. Skema Room dan setup proyek ✅
2. DAO, seed data resep, dan query pencocokan bahan
3. UI Compose: daftar resep, detail, dan input bahan
4. Mode masak dan timer
5. Skala porsi dan daftar belanja
6. Poles UI dan rilis APK

## Penulis

**Leon** — [@lioneljevoon12](https://github.com/lioneljevoon12)
