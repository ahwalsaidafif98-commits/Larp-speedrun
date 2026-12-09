# mclarp (Forge 1.16.1)

Mod client untuk Minecraft Java 1.16.1 (Forge 32.0.108).

## Fitur
- Tombol **mclarp** di menu utama, plus judul **LARPRUN** (gradasi kuning-hijau) di tengah menu
  utama dan di layar pilihan speedrun.
- **Mulai Speedrun**: membuat dunia baru (`mclarp-<tanggal>`) dengan seed dari `Seeds.java`.
- **Lawan bot** di seed/dunia yang sama: bot punya jadwal tahap (batu, besi, Nether, blaze rod,
  stronghold, End, naga). Tingkat: Mudah / Sedang / Susah. HUD menampilkan waktu dan progres.
- **Tata Cara Speedrun**: panduan beberapa halaman di dalam game.
- **Keybind bantuan** (bisa diubah di Controls, kategori mclarp): `N` night vision, `X` ESP/X-Ray,
  `Z` ganti mode ESP (sesuai tahap / semua target). ESP menggambar kotak tembus dinding di sekitar
  (radius 20 blok) untuk target tahap yang sedang dikejar, mis. tahap lebur besi -> bijih besi.
  Memakai bantuan saat balapan menandai hasil sebagai cheat.

## Catatan jujur
- Bot adalah *simulasi balapan* berbasis jadwal waktu, bukan karakter yang berjalan di dunia.
- Seed di `Seeds.java` adalah kandidat yang belum diverifikasi. Uji lalu ganti sesuai kebutuhan.
- Progres kamu dideteksi lewat advancement: Stone Age, Acquire Hardware, We Need to Go Deeper,
  Into Fire, Eye Spy, The End?, Free the End.

## Build
Push ke GitHub; workflow **Build mclarp** (Actions) membuat jar di artifact `mclarp-jar`.
Lokal: Java 8 + Gradle 4.10.3 → `gradle build` → `build/libs/mclarp-1.0.0.jar`.
