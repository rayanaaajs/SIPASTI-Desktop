# SIPASTI Desktop

Sistem Informasi Manajemen Servis berbasis desktop untuk tugas akhir mata kuliah Pemrograman Berorientasi Objek (PBO), Politeknik Negeri Malang.

SIPASTI Desktop mengadaptasi alur utama SIPASTI Web untuk membantu admin mencatat servis, membagi tugas teknisi, mengelola pelanggan dan sparepart, serta menyelesaikan transaksi servis. Versi desktop dibuat lebih sederhana supaya fokus pada penerapan OOP dan Java Swing.

## 1. Gambaran sistem

Aplikasi hanya memiliki satu role, yaitu **Admin**. Teknisi tidak perlu login karena penugasan disampaikan langsung oleh admin. Tidak ada fitur pelacakan pelanggan, pengiriman WhatsApp, atau penghapusan data.

| Menu | Fungsi |
| --- | --- |
| Dashboard | Ringkasan antrean, finalisasi, riwayat, pendapatan hari ini dan beban teknisi. |
| Antrean | Mencatat servis baru, memilih pelanggan dan teknisi, mengedit, melihat detail, menyelesaikan atau membatalkan servis. |
| Finalisasi | Mencatat biaya jasa, biaya Express, sparepart, pembayaran dan pengambilan perangkat. |
| Riwayat | Menampilkan servis yang sudah selesai seluruh transaksinya atau dibatalkan. Hanya detail. |
| Teknisi | Tambah, cari, edit, detail, status aktif/nonaktif dan unit aktif teknisi. |
| Pelanggan | Tambah, cari, edit dan detail pelanggan. |
| Sparepart | Mengelola jenis sparepart, harga, stok dan ketersediaan. |

## 2. Alur bisnis

```mermaid
flowchart TD
    A[Admin login] --> B[Pelanggan datang]
    B --> C{Pelanggan sudah terdaftar?}
    C -->|Belum| D[Tambah pelanggan]
    C -->|Sudah| E[Pilih pelanggan]
    D --> E
    E --> F[Buat antrean dan pilih teknisi aktif]
    F --> G[Menunggu]
    G -->|Selesai| H[Finalisasi]
    G -->|Dibatalkan| L[Riwayat]
    H --> I[Catat jasa dan sparepart]
    I --> J[Validasi pembayaran]
    J -->|Lunas| K[Validasi pengambilan]
    K -->|Sudah diambil| L
```

Admin mencatat keluhan perangkat, memilih layanan Reguler atau Express dan menentukan teknisi. Setelah pekerjaan selesai, admin mengubah status menjadi Selesai, lalu mencatat biaya dan pemakaian sparepart pada menu Finalisasi.

### Aturan yang wajib dipertahankan

- Status pengerjaan hanya **Menunggu → Selesai** atau **Menunggu → Dibatalkan**. Status tidak dapat dikembalikan.
- Layanan Express ditampilkan lebih dahulu pada antrean. Biaya tambahan Express tetap Rp50.000; Reguler tidak memiliki biaya tambahan.
- Teknisi baru berstatus Aktif. Teknisi nonaktif tidak dapat menerima antrean baru. Teknisi yang masih memiliki unit aktif tidak boleh dinonaktifkan.
- Stok sparepart 0 berarti Habis, sedangkan stok di atas 0 berarti Tersedia.
- Pemakaian sparepart dicatat saat finalisasi dan stok berkurang otomatis oleh trigger PostgreSQL. Jangan mengurangi stok sekali lagi di Java.
- Sebelum lunas, perubahan jumlah pemakaian menyesuaikan stok berdasarkan selisih jumlah. Menyimpan ulang jumlah yang sama tidak boleh memotong stok lagi.
- Setelah lunas, biaya dan rincian sparepart tidak dapat diubah.
- Perangkat tidak boleh ditandai Sudah Diambil jika belum Lunas.
- Servis selesai yang belum lunas atau belum diambil tetap berada di Finalisasi dan tampil pada Dashboard.
- Servis lunas dan sudah diambil, serta servis dibatalkan, masuk Riwayat. Tidak ada edit maupun hapus pada Riwayat.
- Tidak ada fitur hapus pada master data ataupun transaksi.

Contoh perhitungan:

| Komponen | Biaya |
| --- | ---: |
| Jasa servis | Rp75.000 |
| Layanan Express | Rp50.000 |
| 2 sparepart × Rp100.000 | Rp200.000 |
| **Total** | **Rp325.000** |

## 3. Pembagian tugas kelompok

Pembagian mengikuti paket modul yang sudah dibagikan. Masing-masing anggota bertanggung jawab terhadap kode, desain GUI, pengujian dan penjelasan modulnya saat presentasi, bukan sekadar mengekstrak ZIP.

| Anggota | Branch | Tanggung jawab |
| --- | --- | --- |
| **Rayana Jaka Surya** | `rayana` | Fondasi aplikasi, database, autentikasi, dashboard, navigasi, integrasi akhir. |
| **Varel** | `varel` | Antrean, perubahan status, finalisasi, pemakaian sparepart dan riwayat. |
| **Rafael** | `rafael` | Master sparepart dan tipe sparepart, stok dan harga. |
| **Adit** | `adit` | Master pelanggan dan teknisi, status aktif dan unit aktif. |

### Rayana — Fondasi, autentikasi dan dashboard

- Mengelola koneksi PostgreSQL, konfigurasi Maven, skema database dan model bersama.
- Menangani pembuatan akun admin pertama, login, logout, hashing password dan validasi kredensial.
- Membuat dashboard dan navigasi antarmodul.
- Memastikan seluruh branch bisa digabung dan aplikasi berjalan.

File utama: `SIPASTIDesktop.java`, `DatabaseConnection.java`, `Jdbc.java`, `AdminDAO.java`, `AdminJdbcDAO.java`, `AuthService.java`, `KataSandi.java`, `Navigasi.java`, `Modul.java`, `DashboardDAO.java`, `Ui.java`, `LoginFrame`, `UtamaFrame`, `DashboardPanel`.

Materi yang harus dipahami: JDBC, PreparedStatement, hashing, interface DAO, transaksi database, navigasi Swing.

### Varel — Antrean, finalisasi dan riwayat

- Menangani tambah/edit/detail antrean, pencarian serta status selesai atau dibatalkan.
- Menghubungkan antrean dengan data pelanggan dan teknisi.
- Menghitung biaya servis, biaya layanan dan sparepart; memastikan pembayaran dan pengambilan valid.
- Menampilkan riwayat tanpa edit atau hapus.

File utama: `ServisDAO.java`, `ServisService.java`, `ServisController.java`, `AntreanPanel`, `FormAntrean`, `FinalisasiPanel`, `FormFinalisasi`, `RiwayatPanel`, `DetailServisPanel`.

Materi yang harus dipahami: relasi objek, interface `Layanan`, polymorphism, validasi status dan commit/rollback.

### Rafael — Sparepart

- Mengelola master sparepart: pencarian, filter, tambah, edit dan detail.
- Mengelola tipe sparepart.
- Mengatur harga, stok dan status Tersedia/Habis.
- Memastikan perubahan harga master tidak mengubah harga sparepart yang sudah tercatat dalam nota.

File utama: `SparepartDAO.java`, `SparepartController.java`, `SparepartPanel`, `FormSparepart`, `TipeSparepartPanel`, `FormTipeSparepart`.

Materi yang harus dipahami: encapsulation, relasi tipe dengan sparepart, JDBC dan validasi input.

### Adit — Pelanggan dan teknisi

- Menangani tambah, pencarian, edit dan detail pelanggan.
- Menangani tambah, edit dan detail teknisi, status Aktif/Nonaktif dan unit aktif.
- Menyediakan form tambah pelanggan yang dapat dipanggil dari form antrean.
- Memastikan teknisi dengan antrean aktif tidak bisa dinonaktifkan.

File utama: `KontakDAO.java`, `KontakController.java`, `PelangganPanel`, `FormPelanggan`, `TeknisiPanel`, `FormTeknisi`.

Materi yang harus dipahami: inheritance pada `Kontak`, encapsulation, JDBC dan validasi master data.

> Model bersama, konfigurasi database, helper JDBC dan navigasi merupakan fondasi bersama. Koordinasikan perubahan file tersebut dengan Rayana agar tidak terjadi konflik saat merge.

## 4. Struktur project dan penerapan OOP

Teknologi: Java 17 atau lebih baru (target kompilasi Java 17), Java Swing, NetBeans GUI Builder, Maven, PostgreSQL 15, JDBC, DBeaver dan Git.

Base package: `id.ac.polinema.sipasti`.

```text
SIPASTI-Desktop/
├── database/
│   └── sipasti_desktop.sql
├── docs/                         # Panduan per anggota
├── src/main/java/id/ac/polinema/sipasti/
│   ├── config/                   # Koneksi database
│   ├── controller/               # Registrasi modul dan navigasi
│   ├── dao/                      # Query dan pemetaan objek
│   ├── model/                    # Entitas dan aturan objek
│   │   └── layanan/              # Interface, Reguler, Express
│   ├── service/                  # Logika autentikasi dan transaksi
│   ├── util/                     # Helper Swing
│   ├── view/                     # Form .java dan .form
│   └── SIPASTIDesktop.java       # Main class
├── database.properties.example
├── nbactions.xml
├── pom.xml
├── .gitignore
└── README.md
```

### Cara kerja antar-layer

View membaca input pengguna. Untuk autentikasi dan transaksi servis, Service menjalankan validasi serta aturan bisnis bersama Model, kemudian DAO menyimpan atau mengambil data melalui JDBC. Modul master data dapat menggunakan DAO langsung dari view sesuai implementasi yang ada. Controller mendaftarkan panel dan Navigasi menangani perpindahan halaman.

| Konsep PBO | Contoh penerapan |
| --- | --- |
| Class dan object | Objek `Admin`, `Servis`, `Pelanggan`, `Teknisi`, `Sparepart`. |
| Encapsulation | Atribut private, getter serta method yang memvalidasi perubahan objek. |
| Inheritance | `Pelanggan` dan `Teknisi` mewarisi abstract class `Kontak`. |
| Abstraction | Interface `Layanan`, `AdminDAO`, `Modul`. |
| Polymorphism | `LayananReguler` dan `LayananExpress` mengimplementasikan cara penghitungan biaya melalui interface yang sama. |
| Dependency Inversion | `AuthService` menerima `AdminDAO`, bukan bergantung langsung pada implementasi JDBC. |
| Separation of concerns | View, DAO, model, service dan navigasi dipisahkan menurut tanggung jawabnya. |
| Exception handling | Penanganan error input, database serta transaksi gagal. |

Pada autentikasi, `LoginFrame` memanggil `AuthService`, yang mengambil data admin melalui `AdminJdbcDAO`. Query memakai placeholder `?` dan disiapkan oleh `Jdbc.java` dengan `prepareStatement()` dan binding parameter `setObject()`. Password diverifikasi terhadap hash melalui `KataSandi.java`, bukan disimpan sebagai teks biasa. Versi paket awal memakai PBKDF2; revisi yang disepakati adalah BCrypt. Gunakan versi autentikasi terbaru dari branch main setelah revisi tersebut digabung, jangan mencampur hash lama dan implementasi baru.

## 5. Database lokal

Nama database: `sipasti_desktop`, terpisah dari database SIPASTI Web/Supabase.

| Tabel | Keterangan |
| --- | --- |
| `admin` | Akun admin dan hash kata sandi. |
| `pelanggan` | Master pelanggan. |
| `teknisi` | Master teknisi. |
| `servis` | Nota, perangkat, antrean, jenis layanan dan biaya. |
| `validasi` | Status pembayaran dan pengambilan. |
| `tipe_sparepart` | Kategori sparepart. |
| `sparepart` | Harga dan stok master. |
| `detail_servis` | Pemakaian sparepart per nota beserta harga transaksi. |

View: `v_servis` untuk klasifikasi transaksi, `v_sparepart` untuk status stok, dan `v_beban_teknisi` untuk jumlah antrean aktif. Constraint serta trigger menjaga konsistensi aturan bisnis.

Setiap anggota memiliki database lokal sendiri. Data pengujian tidak otomatis tersinkronisasi antaranggota melalui Git.

## 6. Cara menjalankan project

### A. Persiapan

1. Instal Git, JDK 17 atau lebih baru, NetBeans, serta PostgreSQL. DBeaver dan VS Code dapat digunakan untuk pengelolaan database dan Git.
2. Clone repository SIPASTI Desktop yang dibagikan kelompok. Buka folder yang berisi `pom.xml` melalui NetBeans → File → Open Project.
3. Pastikan PostgreSQL lokal berjalan. Buat database kosong dari DBeaver atau terminal. Jalankan ini pada database administrasi `postgres` dengan auto-commit:

```sql
CREATE DATABASE sipasti_desktop;
```

4. Dari terminal di root project, import skema ke database baru tersebut (sesuaikan user/port lokal):

```bash
psql -h localhost -p 5432 -U postgres -d sipasti_desktop -v ON_ERROR_STOP=1 -f database/sipasti_desktop.sql
```

Jika database sudah diinisialisasi, jangan menjalankan skema ulang. Jika menggunakan DBeaver, pastikan seluruh script PL/pgSQL dan delimiter `$$` terbaca dengan benar. Gunakan psql jika eksekusi script DBeaver mengalami masalah.

### B. Konfigurasi koneksi

Duplikat `database.properties.example` menjadi `database.properties` di root project, sejajar dengan pom.xml.

```properties
db.url=jdbc:postgresql://localhost:5432/sipasti_desktop
db.user=USERNAME_POSTGRESQL_LOKAL
db.password=PASSWORD_POSTGRESQL_LOKAL
```

Ganti username dan password sesuai akun database lokal masing-masing. Gunakan akun database aplikasi dengan izin yang diperlukan. File root diprioritaskan; konfigurasi lama di `src/main/resources/database.properties` juga didukung jika file root tidak ada.

**Jangan commit file database.properties, password asli, file .env atau folder target.**

### C. Run aplikasi

1. Pada NetBeans, klik kanan project → **Clean and Build**.
2. Klik **Run Project (F6)**. Main class: `id.ac.polinema.sipasti.SIPASTIDesktop`.
3. Jika tabel admin kosong, buat akun admin pertama melalui form setup.
4. Login dengan akun yang baru dibuat.

Alternatif jika Maven tersedia di terminal:

```bash
mvn clean compile exec:java
```

Jika muncul `ClassNotFoundException: ${packageClassName}`, periksa konfigurasi Run pada NetBeans dan pastikan `nbactions.xml` serta main class sesuai dengan project grup.

## 7. Kerja kelompok menggunakan Git

Gunakan NetBeans untuk coding dan mengedit GUI, serta terminal VS Code untuk Git. Semua anggota bekerja pada repository yang sama, tetapi branch berbeda.

Setelah fondasi terbaru tersedia di main, mulai dari working tree bersih:

```bash
git switch main
git pull --ff-only origin main
git switch -c varel
```

Ganti `varel` sesuai nama branch masing-masing. Jika branch sudah ada, gunakan `git switch varel` lalu gabungkan main terbaru dengan `git merge main`; jangan membuat branch ulang atau menimpa perubahan yang belum disimpan.

Jika modul belum tersedia, ekstrak ZIP bagiannya dan gabungkan isi folder `src` dan `docs` ke root project. Jangan mengganti seluruh folder `src`. Jika kode sudah tersedia di branch, lanjutkan kode tersebut tanpa ekstrak ulang.

Setelah mengedit:

```bash
git status --short
git diff
git add <path-file-modul>
git diff --cached
git commit -m "feat: implement queue management"
git push -u origin varel
```

Ganti placeholder `<path-file-modul>` dengan path file sebenarnya, pesan commit sesuai fitur dan nama branch sesuai anggota. Selanjutnya buat Pull Request ke main. Rayana memeriksa hasil build dan integrasi sebelum merge.

Contoh commit:

- Rayana: `feat: implement admin authentication and dashboard`
- Varel: `feat: implement service queue and finalization`
- Rafael: `feat: manage sparepart inventory and categories`
- Adit: `feat: manage customers and technicians`

### Mengedit GUI di NetBeans

- Buka package `view`, pilih form milikmu dan klik tab **Design**.
- Gunakan Palette dan Properties untuk mengatur komponen Swing.
- Simpan pasangan file `.java` dan `.form` dalam commit yang sama.
- Jangan mengubah blok kode generated `initComponents()` secara manual.
- Letakkan logika event dan validasi di luar blok generated.

Menu bergantung pada controller yang sudah terpasang. Jika suatu menu belum aktif karena modul anggota lain belum digabung, itu bukan berarti koneksi database rusak. Untuk menguji antrean secara lengkap, diperlukan master pelanggan, teknisi dan sparepart.

## 8. Checklist pengujian sebelum merge

| Penanggung jawab | Pengujian |
| --- | --- |
| Rayana | Setup akun pertama, login salah/benar, logout, koneksi, navigasi dan dashboard aktual. |
| Varel | Buat antrean, edit, batal, selesai, hitung total, simpan ulang stok, tolak pengambilan sebelum lunas, riwayat hanya detail. |
| Rafael | Tambah jenis, tambah/edit sparepart, stok habis/tersedia, input negatif ditolak, cari dan filter. |
| Adit | Tambah/edit/cari pelanggan, teknisi aktif/nonaktif, unit aktif, blok penonaktifan saat masih memiliki antrean. |

### Skenario integrasi

- [ ] Buat pelanggan, teknisi aktif dan sparepart stok 3 dengan harga Rp100.000.
- [ ] Buat antrean Express dan pastikan unit aktif teknisi bertambah.
- [ ] Selesaikan antrean, isi harga jasa Rp75.000 dan 2 unit sparepart.
- [ ] Pastikan total Rp325.000 dan stok menjadi 1.
- [ ] Simpan ulang rincian yang sama, stok harus tetap 1.
- [ ] Coba tandai sudah diambil sebelum lunas, harus ditolak.
- [ ] Lunasi pembayaran. Pastikan biaya terkunci, tetapi servis masih tampil di Finalisasi.
- [ ] Tandai sudah diambil. Pastikan nota masuk Riwayat dan tidak dapat diedit.
- [ ] Buat antrean lain lalu batalkan, pastikan masuk Riwayat tanpa tagihan.
- [ ] Tutup aplikasi dan buka kembali. Pastikan data tetap tersimpan.

Skema database telah lulus 12 pengujian SQL pada PostgreSQL lokal Rayana. Kode paket modul sebelumnya telah dikompilasi dalam simulasi integrasi. Checklist di atas perlu dijalankan kembali pada versi terbaru setelah seluruh branch digabung.

## 9. Persiapan presentasi

Setiap anggota wajib memahami:

1. Fitur dan alur bisnis modul yang menjadi tanggung jawabnya.
2. Cara GUI mengirim input dan menampilkan hasil.
3. File yang mengakses database dan cara query memakai PreparedStatement.
4. Konsep PBO yang diterapkan, beserta contoh class/method pada kode.
5. Cara validasi mencegah kesalahan dan hasil pengujian modul.

Target akhir: satu aplikasi desktop yang terintegrasi, dapat dijalankan dari repository bersama, mudah dipelihara, serta dapat dijelaskan oleh seluruh anggota kelompok.
