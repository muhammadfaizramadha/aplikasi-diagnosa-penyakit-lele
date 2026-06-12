# Aplikasi Penyakit Lele

Aplikasi Penyakit Lele adalah aplikasi desktop Java Swing untuk membantu pendataan gejala, penyakit, solusi, proses diagnosa, dan riwayat diagnosa penyakit pada ikan lele.

Proyek ini dibuat sebagai aplikasi pendukung tugas skripsi. Data disimpan secara lokal di komputer pengguna, sehingga aplikasi tetap bisa digunakan tanpa database server.

## Fitur Utama

- Login dan registrasi pengguna.
- Toggle lihat password pada form login dan registrasi.
- Dashboard ringkasan jumlah data.
- Kelola data gejala lele.
- Kelola data penyakit dan relasi gejalanya.
- Kelola solusi penyakit berisi penanganan dan pencegahan.
- Diagnosa penyakit berdasarkan gejala yang dipilih.
- Riwayat diagnosa berisi hasil, gejala, catatan, serta solusi saat diagnosa dilakukan.
- Kode gejala dan kode penyakit dibuat otomatis oleh sistem.

## Kebutuhan Sistem

- Windows 10 atau lebih baru.
- JDK 17 atau lebih baru.
- NetBeans, opsional jika ingin membuka proyek dari IDE.
- Maven, opsional karena aplikasi juga bisa dijalankan lewat file `.bat` atau `run.ps1`.

Untuk mengecek Java dari PowerShell:

```powershell
java -version
javac -version
```

Jika `javac` tidak ditemukan, yang terpasang kemungkinan hanya JRE. Instal JDK terlebih dahulu.

## Cara Menjalankan Aplikasi

### Opsi 1: Lewat File BAT

Cara paling mudah untuk pengguna:

1. Buka folder proyek.
2. Double click file `Jalankan Aplikasi Penyakit Lele.bat`.
3. Tunggu proses compile selesai.
4. Aplikasi akan terbuka otomatis.

File BAT akan memeriksa Java, meng-compile file `.java`, lalu menjalankan aplikasi.

### Opsi 2: Lewat PowerShell

Buka PowerShell di folder proyek, lalu jalankan:

```powershell
.\run.ps1
```

### Opsi 3: Lewat NetBeans

1. Buka NetBeans.
2. Pilih `File > Open Project`.
3. Pilih folder proyek:

```text
C:\Users\USER\Documents\Project lele aryo
```

4. Tunggu NetBeans membaca `pom.xml`.
5. Klik kanan proyek `Aplikasi Penyakit Lele`.
6. Pilih `Run`.

### Opsi 4: Lewat Maven

Jika Maven tersedia:

```powershell
mvn clean compile exec:java
```

Untuk membuat file JAR:

```powershell
mvn clean package
```

## Akun Awal

Gunakan akun berikut saat pertama kali membuka aplikasi:

```text
Username: admin
Password: admin123
```

Pengguna baru dapat dibuat melalui tombol `Buat Akun Baru` pada halaman login.

## Alur Penggunaan

### 1. Login

Masukkan username dan password, lalu klik `Masuk`.

Gunakan tombol ikon mata pada field password untuk melihat atau menyembunyikan password agar input tidak salah.

### 2. Registrasi Pengguna

Klik `Buat Akun Baru`, lalu isi:

- Nama lengkap.
- Username minimal 4 karakter.
- Password minimal 6 karakter.
- Konfirmasi password.

Setelah registrasi berhasil, pengguna langsung masuk ke aplikasi.

### 3. Data Gejala Lele

Menu ini digunakan untuk mengelola gejala yang muncul pada ikan lele.

Untuk menambah data:

1. Klik tombol `Tambah`.
2. Isi nama gejala.
3. Isi deskripsi gejala.
4. Klik `Simpan`.

Kode gejala dibuat otomatis oleh sistem, misalnya `G001`, `G002`, dan seterusnya.

Untuk mengubah data:

1. Pilih salah satu data pada tabel.
2. Ubah nama atau deskripsi pada form samping.
3. Klik `Ubah`.

Kode gejala tidak perlu diubah manual agar tidak terjadi bentrok data.

### 4. Data Penyakit

Menu ini digunakan untuk mengelola daftar penyakit lele.

Isi data penyakit:

- Nama penyakit.
- Deskripsi penyakit.
- Gejala terkait.

Kode penyakit dibuat otomatis oleh sistem, misalnya `P001`, `P002`, dan seterusnya.

Pilih minimal satu gejala agar penyakit dapat digunakan dalam proses diagnosa.

### 5. Solusi Penyakit

Menu ini digunakan untuk mengelola solusi dari setiap penyakit.

Isi data solusi:

- Penyakit.
- Judul solusi.
- Penanganan.
- Pencegahan.

Setiap penyakit hanya memiliki satu data solusi aktif. Jika solusi sudah ada, pilih data tersebut lalu klik `Ubah`.

### 6. Diagnosa Penyakit

Menu ini digunakan untuk melakukan diagnosa berdasarkan gejala.

Langkah penggunaan:

1. Pilih gejala yang terlihat pada lele.
2. Isi catatan pemeriksaan jika diperlukan.
3. Klik `Proses Diagnosa`.
4. Hasil diagnosa akan menampilkan penyakit, tingkat kecocokan, gejala yang cocok, solusi, penanganan, dan pencegahan.

Setiap hasil diagnosa akan otomatis tersimpan ke menu `Riwayat Penyakit`.

### 7. Riwayat Penyakit

Menu ini menampilkan riwayat hasil diagnosa.

Detail riwayat berisi:

- Tanggal diagnosa.
- Pengguna.
- Hasil penyakit.
- Tingkat kecocokan.
- Gejala yang dipilih.
- Ringkasan diagnosa.
- Solusi penyakit.
- Penanganan.
- Pencegahan.
- Catatan pemeriksaan.

Solusi pada riwayat disimpan sebagai snapshot saat diagnosa dilakukan. Artinya, jika data solusi diubah di kemudian hari, riwayat lama tetap menyimpan solusi yang diberikan pada saat diagnosa tersebut dibuat.

## Penyimpanan Data

Data aplikasi disimpan otomatis di:

```text
C:\Users\USER\.aplikasi-penyakit-lele\app-data.ser
```

File tersebut berisi:

- Data pengguna.
- Data gejala.
- Data penyakit.
- Data solusi.
- Data riwayat diagnosa.

Aplikasi tidak menggunakan database server. Semua data tersimpan lokal di komputer pengguna.

## Backup dan Reset Data

### Backup Data

Salin file berikut ke folder backup:

```text
C:\Users\USER\.aplikasi-penyakit-lele\app-data.ser
```

### Reset Data

Tutup aplikasi terlebih dahulu, lalu hapus file:

```text
C:\Users\USER\.aplikasi-penyakit-lele\app-data.ser
```

Saat aplikasi dijalankan lagi, sistem akan membuat ulang data awal termasuk akun `admin`.

## Catatan Struktur Data

Aplikasi memakai dua jenis identitas data:

- `id` internal, digunakan sebagai primary key dan relasi antar data.
- `kode`, digunakan sebagai identitas yang ditampilkan ke pengguna.

Contoh:

- Gejala memiliki `id` internal seperti `GJL-xxxxxxxx`, sedangkan kode tampilannya `G001`.
- Penyakit memiliki `id` internal seperti `PNY-xxxxxxxx`, sedangkan kode tampilannya `P001`.

Relasi penyakit, solusi, dan riwayat menggunakan `id` internal agar lebih aman meskipun nama atau kode tampilan berubah.

## Troubleshooting

### Java belum terpasang

Jika muncul pesan Java belum tersedia, instal JDK 17 atau lebih baru.

### `javac` tidak ditemukan

Pastikan yang terpasang adalah JDK, bukan hanya JRE. Setelah instal JDK, tutup dan buka kembali PowerShell.

### Aplikasi tidak terbuka setelah compile

Jalankan dari PowerShell agar pesan error terlihat:

```powershell
.\run.ps1
```

### Data lama tidak muncul

Periksa apakah file data masih ada di:

```text
C:\Users\USER\.aplikasi-penyakit-lele\app-data.ser
```

Jika file terhapus, aplikasi akan membuat data awal baru.

## Struktur Folder Singkat

```text
src/main/java/com/leleapp
  Main.java
  model/
  repository/
  service/
  ui/
  util/

README.md
run.ps1
Jalankan Aplikasi Penyakit Lele.bat
pom.xml
```

## Build Singkat

Compile manual:

```powershell
javac -encoding UTF-8 -d target\classes (Get-ChildItem -Path src\main\java -Recurse -Filter *.java).FullName
```

Run manual:

```powershell
java -cp target\classes com.leleapp.Main
```
# aplikasi-diagnosa-penyakit-lele
