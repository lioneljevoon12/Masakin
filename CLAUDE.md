# Masakin

Aplikasi resep masakan Indonesia, **offline-first**. Pembeda: pengguna memasukkan bahan di kulkas, aplikasi merekomendasikan resep yang bisa dimasak (diurutkan dari bahan paling lengkap). Proyek portofolio, kode harus sederhana dan mudah dijelaskan.

## Ruang lingkup
- **Fase 1 (sekarang):** 100% offline. Tanpa akun/login/backend. Permission: `VIBRATE`, dan `CAMERA` khusus fitur eksperimental pindai bahan (JANGAN tambah `INTERNET`; `RECORD_AUDIO` hanya bila pengguna menyetujui perintah suara).
- **Fase 2 (bukan pekerjaan ini):** platform komunitas online (akun, upload/berbagi resep, forum, komentar, sinkronisasi). Jangan implementasikan, jangan tambah library/kolom DB untuk itu. Cukup catat di bagian Roadmap README.
- Di luar lingkup: gambar internet, scan kamera, notifikasi background, multi-bahasa, layout tablet khusus.
- Jangan menambah fitur di luar PRD (resep, kulkas, detail+skala porsi, mode masak+timer, belanja). Ide tambahan masuk Roadmap README saja.

## Stack
Kotlin 2.2.21, AGP 8.13.2, Gradle 8.13, KSP 2.2.21-2.0.5, Jetpack Compose (BOM 2026.02.01) + Material 3, Room 2.8.5, Navigation Compose 2.9.8, Coroutines/Flow, kotlinx.serialization (parsing seed). minSdk 24, compileSdk/targetSdk 36. Version catalog: `gradle/libs.versions.toml`.
- BOM/AndroidX terbaru (Des 2026) butuh AGP 9.1 + compileSdk 37, jadi versi sengaja ditahan. Jangan naikkan tanpa menaikkan AGP.
- Tanpa Hilt/Dagger. DI manual lewat `AppContainer` (dipegang `MasakinApp`), ViewModel memakai factory.
- Jangan pakai `java.time` (minSdk 24, tanpa desugaring).

## Struktur paket (`com.leon.masakin`)
- `data/local` entity, DAO, `MasakinDatabase` (Room v2, migrasi 1->2, `exportSchema = true`, skema di `app/schemas`), mapper
- `data/seed` `SeedLoader` (tulis ke DB), `SeedParser` (parse + validasi, murni), model JSON; data di `assets/recipes_seed.json`
- `data/repository` interface `RecipeRepository`/`PantryRepository`/`ShoppingRepository` + implementasi lokal berbasis Room (`Local...`)
- `domain/model` model domain murni; `domain/logic` fungsi murni tanpa dependensi Android (pencocokan, skala porsi, konversi satuan, agregasi belanja, hitung sisa timer)
- `ui/theme`, `ui/navigation`, `ui/components`, `ui/screens/{recipes,detail,pantry,cook,shopping}`
- `util` helper kecil

## Aturan arsitektur
- Satu modul, MVVM, aliran satu arah: Room -> Repository -> ViewModel (`StateFlow<UiState>`) -> Composable.
- Logika bisnis (pencocokan, skala, konversi, agregasi) HANYA di `domain/logic` sebagai fungsi murni. ViewModel tidak berisi rumus.
- ViewModel bergantung pada interface repository, bukan implementasinya.
- Semua akses DB lewat repository, di luar main thread.
- Semua teks UI di `strings.xml` (bahasa Indonesia), tanpa string hardcoded. Identifier kode berbahasa Inggris.
- Dukung dark mode, dynamic color (Android 12+) dengan fallback palet terakota, edge-to-edge, `contentDescription` untuk ikon penting, state tahan rotasi.
- Tidak ada TODO yang tertinggal di kode.

## Perintah
Android Studio JBR dipakai sebagai JDK (java tidak ada di PATH):
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest      # unit test
.\gradlew.bat assembleDebug          # APK -> app/build/outputs/apk/debug/
```
Build pertama lambat (unduh dependensi, ~8 menit); berikutnya cepat.

## Git
Commit lokal per milestone dengan Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `chore:`). JANGAN `git push`.

## Milestone
M1 fondasi, M2 resep + detail (skala/konversi), M3 kulkas + pencocokan, M4 mode masak + timer, M5 belanja, M6 poles + README + APK. Build dan test harus hijau di akhir tiap milestone.

## Perluasan lingkup yang disetujui pengguna (setelah M6)
Pengguna meminta redesain UI modern dan fitur tambahan, jadi aturan "jangan menambah fitur di luar PRD" dan "hanya VIBRATE" berlaku sebagian. Rencana: M7 redesain UI (selesai), M8 atribut resep (daerah, kesulitan, pedas, waktu makan, teknik, vegetarian) + filter (selesai), M9 mode masak (toggle getar/bunyi, haptic per langkah, tombol volume, lambaian sensor jarak), M10 fitur pintar (rencana mingguan, saran pengganti bahan, filter kurang 1-2 bahan, "masak apa hari ini"), M11 eksperimen kamera (ML Kit apa adanya, izin CAMERA; selesai, belum diuji di perangkat) dan perintah suara (RECORD_AUDIO; belum dikerjakan, di Roadmap). Fase 2 (online) tetap di luar lingkup. Foto resep: belum diputuskan (jangan memakai gambar Pinterest/Google; sumber harus berlisensi jelas).

## Keputusan yang sengaja menyimpang dari PRD
- Dynamic color default mati (`dynamicColor = false` di `MasakinTheme`) supaya identitas terakota konsisten.
- Badge "0% cocok" disembunyikan, dan penanda ada/kurang pada bahan hanya tampil bila kulkas berisi.
- Belanja: baris mentah per resep disimpan di `shopping_items`, digabung saat dibaca oleh `ShoppingAggregator`. Menambah ulang resep yang sama menimpa barisnya.
- APK debug disalin ke `release/` (diabaikan git) untuk dibagikan.
