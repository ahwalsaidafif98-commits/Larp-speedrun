# mclarp (Forge 1.16.1)

Mod client untuk Minecraft Java 1.16.1 (Forge 32.0.108).

## Fitur (gaya MCSR Ranked)
- Tombol **mclarp** di menu utama, plus judul **LARPRUN** (gradasi kuning-hijau) di menu utama dan
  layar pilihan speedrun.
- **Seed acak tiap main**: mod mencari seed secara acak lalu menyaringnya (seperti seed terfilter di
  MCSR): spawn bukan laut, ada **desa** dan **ruined portal** dekat spawn (dihitung dari seed tanpa
  membuat dunia). Bila waktu pencarian (4 detik) habis, dipakai seed terbaik yang ketemu.
- **Hitung mundur 5 detik** (pemain tidak bisa bergerak), lalu timer jalan.
- **Lawan bot** di seed yang sama, tingkat Mudah / Sedang / Susah, dengan timeline split:
  besi, Nether, Bastion, Fortress, blaze rod, stronghold, End, naga. Tiap split tampil di chat
  dengan selisih waktu vs lawan.
- **Penunjuk struktur terdekat** di HUD (jarak, panah arah, koordinat): desa + ruined portal di awal,
  fortress + bastion di Nether, stronghold setelah dari Nether.
- **Layar hasil**: menang/kalah, tabel split kamu vs bot, dan **Elo lokal** (mclarp_elo.txt).
- **Tata Cara Speedrun**: panduan beberapa halaman di dalam game.
- **Keybind bantuan** (bisa diubah di Controls, kategori mclarp): `N` night vision, `X` ESP/X-Ray,
  `Z` ganti mode ESP (sesuai tahap / semua target). Memakai bantuan saat balapan menandai hasil
  sebagai cheat dan Elo tidak berubah.

## Catatan jujur
- Bot adalah *simulasi balapan* berbasis jadwal waktu, bukan karakter yang berjalan di dunia.
- Filter seed memakai logika struktur Minecraft 1.16.1 dari seed; hasilnya tetap perlu dicoba langsung di game.
- Ini mod buatan sendiri yang terinspirasi gaya MCSR Ranked, bukan MCSR resmi dan tanpa matchmaking online.
- Progres kamu dideteksi lewat advancement: Stone Age, Acquire Hardware, We Need to Go Deeper,
  Into Fire, Eye Spy, The End?, Free the End, plus Those Were the Days (bastion) dan A Terrible Fortress.

## Build
Push ke GitHub; workflow **Build mclarp** (Actions) membuat jar di artifact `mclarp-jar`.
Lokal: Java 8 + Gradle 4.10.3 → `gradle build` → `build/libs/mclarp-1.0.0.jar`.
