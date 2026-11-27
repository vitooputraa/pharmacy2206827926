# Pharmacy Service - Apap Medika (`pharmacy2206827926`)

## Identitas Pengembang
- **Nama**: Vito Putra Sutarno
- **NPM**: 2206827926

## Fitur Utama
1. **Beranda (`/`)**: Ringkasan jumlah *Prescription to Process*, *Medicine*, dan *Patient*.
2. **Manajemen Obat (`/medicine`)**:
   - Daftar seluruh obat aktif dengan pencarian & pagination (*DataTables*).
   - Tambah obat baru dengan ID otomatis (`MED001`, dst.) dan validasi nama unik.
   - Detail obat, ubah informasi obat, tambah stok satuan, dan *restock* multi-baris.
   - *Soft delete* obat dengan validasi keterikatan pada resep aktif.
3. **Manajemen Resep Obat (`/prescription`)**:
   - Daftar seluruh resep beserta filter status (`Created`, `Waiting for stock`, `Done`, `Cancelled`).
   - Detail resep lengkap dengan daftar obat, status pemenuhan stok, dan tautan detail obat.
   - Pembuatan resep untuk pasien baru maupun pasien terdaftar (pencarian NIK) dengan penggabungan obat duplikat dan ID unik 16 karakter (`RES<qty><DAY><HH:mm:ss>`).
   - Pembaruan daftar obat pada resep berstatus `Created`.
   - Pemrosesan resep (*Mark as Done*) dengan dukungan pemenuhan stok parsial (`Waiting for stock`) maupun penuh (`Done`).
   - Pembatalan resep (`Cancelled`) dengan pengembalian stok otomatis apabila sebelumnya berstatus `Waiting for stock`.
4. **Statistik Pemakaian Obat (`/prescription/statistic`)**: Grafik batang interaktif (*Chart.js*) untuk 10 obat paling banyak diresepkan berdasarkan bulan dan tahun.
5. **REST API**:
   - `POST /api/medicine/create`: Menambahkan data obat baru melalui JSON payload.
   - `GET /api/prescription/{id}`: Mengambil detail resep obat beserta informasi pasien, apoteker, dan daftar obat dalam format JSON.
   - `GET /api/prescription/statistic?month={month}&year={year}`: Mengambil data agregasi pemakaian obat bulanan.

## Cara Menjalankan Aplikasi
1. Pastikan PostgreSQL berjalan pada `localhost:15001` dengan database `pharmacy2206827926` (`username: postgres`, `password: secret99`).
2. Jalankan unit test:
   ```bash
   ./gradlew test