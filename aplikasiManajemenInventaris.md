# Dokumentasi Proyek: Aplikasi Manajemen Inventaris Toko (InventarisKu)

Aplikasi Android berbasis mobile yang dirancang untuk mengelola stok barang di gudang atau toko secara luring (offline). Aplikasi ini menerapkan sistem autentikasi lokal, manajemen hak akses multi-role (Admin dan User), serta operasi CRUD (Create, Read, Update, Delete) menggunakan **Room Database**.

Untuk mempermudah manajemen sistem, aplikasi ini menggunakan mekanisme **Database Seeder** bawaan untuk otomatis membuat akun Admin utama saat aplikasi pertama kali dijalankan.

---

## 🚀 Fitur Utama & Pembatasan Role

### 1. Autentikasi Lokal & Database Seeder (Pre-populated)

- **Default Admin Account (Seeder):** Ketika aplikasi baru pertama kali diinstal, Room Database secara otomatis menyuntikkan satu data akun Admin ke dalam tabel user. Pengguna tidak perlu (dan tidak bisa) mendaftar sebagai Admin dari halaman registrasi UI.
- **Registrasi Akun (Khusus User):** Halaman registrasi hanya diperuntukkan bagi karyawan umum atau kasir. Setiap akun yang didaftarkan melalui form registrasi otomatis dikunci (_hardcoded_) dengan role `USER`.
- **Login Sistem:** Memvalidasi input username dan password pengguna ke database lokal. Jika login berhasil, aplikasi membaca data `role` untuk menentukan hak akses UI ke halaman dashboard.

### 2. Manajemen Hak Akses Multi-Role

- **Role Admin (Login menggunakan Akun Seeder):**
  - Memiliki otoritas penuh atas seluruh data di aplikasi.
  - Dapat melakukan semua operasi CRUD (Tambah, Lihat, Edit, Hapus) pada tabel barang.
  - Melihat ringkasan total aset dan jumlah jenis barang yang tersedia.
- **Role User (Login menggunakan Akun Hasil Registrasi):**
  - Hanya memiliki hak akses baca (**Read-Only**).
  - Bisa melihat daftar produk, detail barang, dan melakukan pencarian.
  - Elemen UI seperti tombol "Tambah", "Edit", dan "Hapus" otomatis disembunyikan/dinonaktifkan secara permanen dari layar mereka.

### 3. Manajemen Data Barang (CRUD) - _Khusus Admin_

- **Create:** Menambahkan barang baru (Nama Barang, SKU/Kode, Kategori, Harga, dan Stok).
- **Read:** Menampilkan daftar seluruh barang menggunakan `RecyclerView` dengan fitur pencarian teks yang responsif.
- **Update:** Mengubah informasi barang atau memperbarui jumlah stok saat barang baru datang atau terjual.
- **Delete:** Menghapus data barang tertentu yang sudah tidak diproduksi/dijual lagi dari database.

---

## 🛠️ Tech Stack & Library (Teknologi)

- **IDE:** Android Studio (Ladybug / versi terbaru)
- **Bahasa Pemrograman:** Kotlin
- **Arsitektur Aplikasi:** MVVM (Model-View-ViewModel) + LiveData / Flow (untuk memantau perubahan data Room DB secara real-time ke UI).
- **Database Lokal:** **Room Database** (Pustaka resmi dari Google Jetpack untuk mempermudah pengelolaan SQLite tanpa perlu menulis query SQL manual yang rumit).
- **Penyimpanan Session:** **SharedPreferences** atau **DataStore** (Digunakan untuk mengingat akun siapa yang terakhir login, sehingga pengguna tidak perlu login berulang kali setiap aplikasi dibuka kembali).

---

## 🗄️ Struktur Tabel Room DB (Entity)

Dalam Room Database, data akan dimodelkan ke dalam dua tabel utama menggunakan anotasi `@Entity`:

### 1. Tabel `User` (`user_table`)

| Nama Kolom | Tipe Data | Keterangan                            |
| :--------- | :-------- | :------------------------------------ |
| `id`       | Int       | Primary Key (Auto Increment)          |
| `username` | String    | Username unik untuk login             |
| `password` | String    | Kata sandi akun                       |
| `role`     | String    | Nilai mutlak: `"ADMIN"` atau `"USER"` |

> **Kredensial Default Admin (Seeder Data):**
> Saat database pertama kali diinisialisasi di HP pengguna, data berikut otomatis dimasukkan ke tabel user:
>
> - **Username:** `admin`
> - **Password:** `admin123`
> - **Role:** `ADMIN`

### 2. Tabel `Product` (`product_table`)

| Nama Kolom | Tipe Data | Keterangan                                 |
| :--------- | :-------- | :----------------------------------------- |
| `id`       | Int       | Primary Key (Auto Increment)               |
| `sku`      | String    | Kode unik barang (misal: BRG-001)          |
| `name`     | String    | Nama lengkap barang                        |
| `category` | String    | Kategori barang (Makanan, Alat Tulis, dll) |
| `price`    | Int       | Harga jual barang                          |
| `stock`    | Int       | Jumlah stok fisik yang tersedia            |

---

## 💻 Contoh Implementasi Code Seeder (Kotlin)

Berikut adalah gambaran struktur pembuatan database Room dengan menyisipkan Callback Seeder pada file `AppDatabase.kt`:

```kotlin
@Database(entities = [User::class, Product::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventaris_database"
                )
                // Menambahkan callback khusus untuk menyuntikkan data awal (Seeder)
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    // Eksekusi seeder akun Admin default secara otomatis
                    val userDao = database.userDao()
                    userDao.insertUser(User(
                        username = "admin",
                        password = "admin123", // Pada aplikasi nyata, disarankan untuk di-hash
                        role = "ADMIN"
                    ))
                }
            }
        }
    }
}
```
