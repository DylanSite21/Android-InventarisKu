# InventarisKu - Manajemen Inventaris Toko

Aplikasi Android untuk manajemen stok barang offline dengan autentikasi lokal dan sistem multi-role.

## Arsitektur
Aplikasi ini menggunakan pola **MVVM (Model-View-ViewModel)**:
- **Data Layer**: Room Database, Repository.
- **UI Layer**: Activity, ViewModel, ViewBinding, RecyclerView.
- **Session Management**: SharedPreferences (via `SessionManager`).

## Fitur Utama
- **Login & Register**: Mendukung role `ADMIN` dan `USER`.
- **Database Seeder**: Akun admin default (`admin`/`admin123`) dibuat otomatis saat instalasi pertama.
- **CRUD Barang**: Khusus Admin dapat Menambah, Mengubah, dan Menghapus data barang.
- **Pencarian**: Filter barang berdasarkan Nama atau SKU.
- **Ringkasan Aset**: Menampilkan total barang dan total nilai aset (Khusus Admin).

## Konvensi Kode
- **Package `data`**: Berisi Entity, DAO, Database, dan Repository.
- **Package `ui`**: Berisi Activity, ViewModel, Adapter, dan Factory.
- **ViewBinding**: Digunakan di semua Activity dan Adapter.
- **Coroutines & Flow**: Digunakan untuk operasi asinkron dan reaktifitas data.

## Kredensial Default
- **Username**: `admin`
- **Password**: `admin123`
- **Role**: `ADMIN`
