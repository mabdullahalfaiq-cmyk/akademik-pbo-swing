# Akademik PBO — Academic Planner & Kalkulator IPK

Aplikasi desktop berbasis **Java Swing** dan **MySQL** dengan antarmuka **FlatLaf** (`FlatLightLaf`) untuk mengelola daftar mata kuliah KRS, memantau tugas/deadline, menghitung IPK sementara, serta menjalankan simulasi target IPK.

## Fitur Utama
- **Dashboard & IPK:** Kartu ringkasan IPK sementara, total SKS terambil, target IPK, jumlah tugas aktif, tabel tugas dengan *badge* tipe & status, serta panel kalkulator & simulasi target IPK.
- **Mata Kuliah:** CRUD data mata kuliah (kode, nama, SKS, semester, nilai skala 0–4, dan target huruf) yang terhubung ke database `akademik_pbo`.
- **Tugas & Jadwal:** Pencatatan tugas individu maupun kelompok beserta *deadline*, status (`BELUM`, `PROSES`, `SELESAI`), dan catatan tim.

## Struktur Proyek
- `src/akademikpbo/MainFrame.java` — GUI utama, *styling* FlatLaf, dan *event handler*.
- `src/akademikpbo/MataKuliah.java` & `MataKuliahDAO.java` — Model dan akses CRUD tabel mata kuliah.
- `src/akademikpbo/TugasDAO.java` — Akses CRUD dan *join* data tugas.
- `src/akademikpbo/KalkulatorIPK.java` — Perhitungan IPK, konversi huruf, dan simulasi rata-rata nilai.
- `src/akademikpbo/DBConnection.java` — Koneksi JDBC ke MySQL.
- `database.sql` — Skema dan data awal database `akademik_pbo` (termasuk KRS Semester 3).

## Dependensi (Libraries)
- **MySQL Connector/J** (`mysql-connector-j-8.4.0.jar`)
- **FlatLaf** (`flatlaf-3.7.jar`)
- **JDK** (diuji di Apache NetBeans dengan JDK 24)

## Cara Menjalankan
1. Jalankan **Apache** dan **MySQL** melalui XAMPP.
2. Buka **phpMyAdmin**, buat database `akademik_pbo` (jika belum ada), lalu **Import** file `database.sql`.
3. Periksa kredensial koneksi di `DBConnection.java` (`localhost:3306/akademik_pbo`, *username*/*password* sesuai XAMPP Anda).
4. Buka proyek **AkademikPBO** di Apache NetBeans, pastikan `mysql-connector-j-8.4.0.jar` dan `flatlaf-3.7.jar` ada di **Compile Libraries**.
5. *(Opsional untuk JDK 24)* Tambahkan `--enable-native-access=ALL-UNNAMED` pada **Properties → Run → VM Options** untuk meredam peringatan native library.
6. Jalankan **Clean and Build** (`Shift + F11`), lalu jalankan `MainFrame.java` (`Shift + F6`).