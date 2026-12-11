# Masakin

Aplikasi resep masakan Indonesia untuk Android yang **offline-first**. Pembedanya: kamu memasukkan bahan yang ada di kulkas, lalu Masakin merekomendasikan resep yang bisa dimasak, diurutkan dari bahan yang paling lengkap. Dibuat dengan **Kotlin native** dan Jetpack Compose sebagai proyek portofolio.

> Fase 1 (dokumen ini): 100% offline, tanpa akun dan tanpa backend. Izin yang dipakai: `VIBRATE` (getar timer) dan `CAMERA` (hanya untuk fitur eksperimental pindai bahan, diminta saat fitur dibuka). Tidak ada izin `INTERNET` (ML Kit menambahkannya lewat manifest merge, lalu dibuang secara eksplisit karena model sudah ikut APK).

## Fitur

- **Resep:** 40 resep masakan Indonesia dalam 4 kategori (Nasi & Mie, Lauk, Sayur & Sup, Camilan), pencarian, dan favorit. Tiap resep punya daerah asal, tingkat kesulitan, tingkat pedas, waktu makan, teknik masak, dan penanda vegetarian, yang bisa dipakai sebagai filter.
- **Detail resep:** skala porsi 1–20, toggle satuan asli / metrik (sdm, sdt, cup menjadi g atau ml), dan penanda bahan yang ada atau kurang di kulkas.
- **Kulkas:** input bahan dengan autocomplete. Resep yang cocok muncul otomatis dengan persentase kecocokan, diurutkan dari yang paling lengkap. Bahan dasar (air, garam, gula, minyak) tidak dihitung.
- **Mode masak:** satu langkah per layar dengan teks besar, layar tetap menyala, beberapa timer paralel (maksimal 5), getar dan bunyi saat timer selesai. Pengaturan di layar masak: getar, bunyi, tombol volume untuk pindah langkah (bawah = berikutnya, atas = sebelumnya), dan lambaian tangan di atas sensor jarak untuk lanjut. Getar singkat tiap pindah langkah.
- **Belanja:** tombol "Tambah yang kurang ke belanja" di detail resep. Bahan dari beberapa resep digabung otomatis (1000 g + 500 g tampil "1,5 kg"), dikelompokkan per kategori bahan, bisa dicentang, dihapus, dan dibagikan sebagai teks. Rencana belanja: pilih beberapa resep sekaligus, semua bahan kurangnya digabung jadi satu daftar.
- **Fitur pintar:** tombol "Acak resep" (memilih dari resep yang paling lengkap bahannya), saran pengganti bahan yang kurang (yang ada di kulkas didahulukan), dan penyaring hasil kulkas "siap masak / maks. 1 atau 2 kurang".
- **Pindai bahan (eksperimental):** foto bahan di tab Kulkas dikenali ML Kit (model bawaan, jalan offline, foto tidak disimpan), lalu kamu mengonfirmasi bahan yang terdeteksi sebelum masuk kulkas. Model dasar hanya punya label umum, jadi sebagian bahan tidak dikenali; label yang dilihat model ditampilkan agar jelas.
- **Tampilan:** Material 3, mode gelap, edge-to-edge, ikon launcher adaptive bertema dapur.

## Tech stack

| Bagian | Teknologi |
| --- | --- |
| Bahasa | Kotlin 2.2.21 |
| UI | Jetpack Compose (BOM 2026.02.01) + Material 3 |
| Navigasi | Navigation Compose 2.9.8 |
| Database lokal | Room 2.8.5 (SQLite) + KSP |
| Asinkron | Coroutines dan Flow |
| Data awal | kotlinx.serialization (parsing seed JSON) |
| Build | AGP 8.13.2, Gradle 8.13, version catalog |
| SDK | minSdk 24, compileSdk dan targetSdk 36 |

Tanpa Hilt atau Dagger: injeksi dependensi dilakukan manual lewat `AppContainer`.

## Arsitektur

Satu modul dengan pola MVVM dan aliran data satu arah:

```
Room  ->  Repository  ->  ViewModel (StateFlow<UiState>)  ->  Composable
```

```
com.leon.masakin
├── data
│   ├── local        entity, DAO, MasakinDatabase, mapper
│   ├── seed         SeedLoader (tulis ke DB), SeedParser (parse + validasi, murni)
│   └── repository   interface + implementasi lokal berbasis Room (Local...)
├── domain
│   ├── model        model domain murni
│   └── logic        fungsi murni tanpa dependensi Android
├── ui
│   ├── theme, navigation, components
│   └── screens      recipes, detail, pantry, cook, shopping
└── util             helper kecil (getar/bunyi timer, akses container)
```

Aturan yang dijaga:

- Logika bisnis hanya ada di `domain/logic` sebagai fungsi murni: pencocokan resep, skala porsi, konversi satuan, format takaran, agregasi belanja, dan hitungan sisa waktu timer. ViewModel tidak berisi rumus.
- ViewModel bergantung pada interface repository, bukan implementasinya.
- Semua akses database lewat repository, di luar main thread.
- Semua teks UI ada di `strings.xml` (bahasa Indonesia).

## Skema database

Room versi 2 (migrasi 1 ke 2 menambah atribut resep; atribut diisi dari seed tanpa menghapus data pengguna). Berkas skema ada di `app/schemas`.

| Tabel | Isi |
| --- | --- |
| `recipes` | nama, deskripsi, kategori, porsi, waktu masak, favorit, daerah, kesulitan, tingkat pedas, waktu makan, teknik, vegetarian |
| `ingredients` | master bahan: nama (lowercase, unik), kategori, penanda bahan dasar |
| `recipe_ingredients` | relasi resep dan bahan: jumlah, satuan, catatan, bisa-diskala atau tidak |
| `recipe_steps` | langkah memasak, dengan timer opsional per langkah |
| `pantry_items` | bahan yang ada di kulkas pengguna |
| `shopping_items` | baris belanja mentah per resep. Penggabungan dilakukan saat dibaca, bukan disimpan |

Data awal (40 resep dan 75 bahan) dibaca dari `assets/recipes_seed.json` pada peluncuran pertama, lalu divalidasi oleh `SeedParser`.

## Cara menjalankan

1. Clone repo
   ```bash
   git clone https://github.com/lioneljevoon12/Masakin.git
   ```
2. Buka di Android Studio, tunggu Gradle sync (build pertama lambat karena mengunduh dependensi).
3. Jalankan di emulator atau perangkat fisik (Android 7.0 ke atas).

Lewat terminal (Windows, PowerShell). `java` tidak ada di PATH, jadi pakai JDK bawaan Android Studio:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest   # unit test
.\gradlew.bat assembleDebug       # APK -> app/build/outputs/apk/debug/
```

## Pengujian

Unit test ada di `app/src/test`, berfokus pada `domain/logic` dan validasi seed: skala porsi, konversi dan format satuan, filter, pencocokan resep, pencarian bahan, logika timer, agregasi belanja, dan satu berkas seed asli.

## Keterbatasan yang diketahui

- **Pindai bahan masih eksperimental.** Akurasinya terbatas pada label umum ML Kit (telur, tomat, wortel, dll.) dan sangat bergantung pada cahaya dan jarak foto. Perintah suara belum ada (lihat Roadmap).
- **Ukuran APK debug ~50–70 MB** karena model dan pustaka ML Kit ikut dibundel.
- **Timer hanya berjalan saat aplikasi di layar.** Tidak ada notifikasi atau service latar belakang (di luar lingkup). Bila aplikasi ditutup atau mode masak ditinggalkan, timer berhenti.
- Konversi sdm ke gram memakai tabel perkiraan untuk bahan umum. Bahan di luar tabel dikonversi ke ml.
- Menekan "Tambah yang kurang ke belanja" lagi untuk resep yang sama mengganti baris lama dan menghapus status centangnya.
- Tidak ada foto resep. Kartu memakai gradien warna dan emoji sesuai kategori agar aplikasi tetap ringan dan sepenuhnya offline.
- Penanda vegetarian dihitung dari daftar bahan (terasi, saus tiram, dan kaldu bubuk dianggap bukan vegetarian). Ini perkiraan, periksa label bahan jadi.
- Sebagian besar resep berdaerah "Nusantara" karena merupakan masakan rumahan umum; resep khas daerah lain bisa ditambah lewat seed.
- Dynamic color (Android 12+) tersedia di kode tetapi dimatikan secara default agar identitas warna terakota tetap konsisten.

## Screenshot

*Letakkan screenshot di `docs/screenshots/` lalu tautkan di sini.*

## Roadmap

**Fase 2: platform komunitas online** (belum dikerjakan):

- Akun pengguna dan login
- Upload dan berbagi resep sendiri
- Forum dan komentar pada resep
- Sinkronisasi favorit, kulkas, dan belanja antar perangkat

**Ide lain:**

- Menu mingguan
- Scan bahan lewat kamera
- Timer yang tetap berjalan di latar belakang dengan notifikasi
- Perintah suara untuk mode masak (butuh izin mikrofon; pengenalan suara offline belum konsisten di Android)
- Model pengenal bahan khusus masakan Indonesia (TFLite) agar pindai bahan lebih akurat
- Foto resep berlisensi jelas
- Dukungan beberapa bahasa dan layout tablet

## Penulis

**Leon** — [@lioneljevoon12](https://github.com/lioneljevoon12)
