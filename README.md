# Kasir Kafe — Aplikasi Desktop Java Swing

Proyek UAS mata kuliah **Pemrograman Berorientasi Objek (INF124308)**, S1 Informatika, Fakultas Ilmu Komputer, UPN "Veteran" Jakarta (Semester Ganjil TA 2026/2027).

Aplikasi ini adalah sistem kasir kafe (Point of Sale) berbasis desktop menggunakan **Java Swing** di **Apache NetBeans** dengan penyimpanan data otomatis ke file `.csv` lokal (tanpa perlu instalasi database).

---

## Anggota Kelompok (Kelas B)

| No | Nama | NIM | Bagian Tugas |
|---|---|---|---|
| 1 | Fauzi Surya Rasyid | 2510511038 | Arsitektur Sistem & Modul Kelola Menu |
| 2 | Dimitri Putranto | 2510511059 | Modul Transaksi, Keranjang & Pembayaran |
| 3 | Nofita | [NIM] | Modul Login, Dashboard, Validasi & Exception |
| 4 | Halwa Syahidah] | [NIM] | Modul Riwayat, Cetak Struk & QA |

**Dosen Pengampu:** Dr. Noor Falih, S.Kom., M.T.

---

## Fitur Utama

- **Login Kasir & Dashboard:** Autentikasi akun kasir serta ringkasan jumlah menu, total transaksi, dan omzet.
- **Kelola Menu (CRUD):** Tambah, ubah, hapus, dan cari menu kategori **Makanan** dan **Minuman** beserta pengaturan stok.
- **Transaksi Kasir:** Pilih menu ke keranjang, hitung total otomatis, dan bayar menggunakan **Tunai**, **QRIS**, atau **Transfer Bank**.
- **Riwayat & Pratinjau Struk:** Filter transaksi berdasarkan metode pembayaran, cari berdasarkan ID/kasir, dan lihat struk belanja.
- **Penyimpanan Permanen (CSV):** Data menu, transaksi, dan detail item otomatis tersimpan di folder `data/` (`menu.csv`, `transaksi.csv`, `detail_transaksi.csv`).

---

## Struktur Folder (`src/`)

- `model/` — Class domain utama (`MenuItem`, `Makanan`, `Minuman`, `ItemPesanan`, `Transaksi`, `Kasir`)
- `payment/` — Interface `MetodePembayaran` beserta implementasinya (`BayarTunai`, `BayarQRIS`, `BayarTransfer`)
- `exception/` — Custom exception (`StokTidakCukupException`, `PembayaranKurangException`, `InputTidakValidException`)
- `service/` — Logika bisnis, validasi, format struk, dan baca-tulis CSV (`MenuService`, `TransaksiService`, `RiwayatService`, `FileStorageService`, `StrukFormatter`, `Validator`, `Printable`)
- `gui/` — 5 layar antarmuka Java Swing (`FormLogin`, `FormDashboard`, `FormKelolaMenu`, `FormKasir`, `FormRiwayat`)

---

## Konsep OOP & SOLID yang Diterapkan

- **OOP:** Encapsulation, Inheritance (`Makanan` & `Minuman` turunan `MenuItem`), Polymorphism (`hitungHargaAkhir()`), Abstract Class (`MenuItem`), Interface (`MetodePembayaran` & `Printable`), Custom Exception Handling, Collection Framework (`ArrayList` & `HashMap`), serta relasi *Association*, *Aggregation*, dan *Composition*.
- **SOLID:**
  - **SRP:** Pemisahan tanggung jawab ke package `model`, `payment`, `exception`, `service`, dan `gui`.
  - **OCP:** Menambah metode bayar baru cukup membuat class baru yang mengimplementasikan `MetodePembayaran`.
  - **DIP:** `TransaksiService` bergantung pada interface `MetodePembayaran`, bukan class konkret.

---

## Cara Menjalankan Proyek

1. Unduh proyek ini lewat tombol **Code → Download ZIP**, lalu ekstrak.
2. Buka **Apache NetBeans** → **File → Open Project** → pilih folder proyek `KasirKafe`.
3. Klik kanan proyek `KasirKafe` → pilih **Clean and Build**.
4. Buka `Source Packages → gui`, klik kanan **`FormLogin.java`** → pilih **Run File**.

### Akun Uji Coba
- **Username:** `fauzi` / `dimitri` / `nofita` / `halwa`
- **Password:** `1234`
