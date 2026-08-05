# Panduan Setup SISampah di Laptop Baru

## Persyaratan Sistem

### Software yang Harus Terinstall:
- **Android Studio** (versi 2023.2.1 atau lebih baru)
- **JDK 11** atau lebih baru (sudah included dengan Android Studio)
- **Git** (untuk clone project dari repository)

### Hardware:
- RAM minimal 8GB (recommended 16GB)
- Storage minimal 10GB free space
- Internet connection (untuk download dependencies)

---

## Langkah Setup

### 1. Clone/Download Project

```bash
# Jika pakai Git
git clone https://github.com/[username]/SISampah.git

# Atau download ZIP dari repository dan extract
```

### 2. Buka Project di Android Studio

1. Buka Android Studio
2. Klik **File → Open**
3. Navigate ke folder project **SISampah**
4. Klik **OK**
5. Tunggu sampai Gradle sync selesai (butuh beberapa menit)

### 3. Konfigurasi Local Properties

Buka file `local.properties` di root project dan edit path SDK:

```properties
# Ganti [USERNAME] dengan username laptop Anda
sdk.dir=C\:\\Users\\[USERNAME]\\AppData\\Local\\Android\\Sdk

# Contoh untuk user "John":
sdk.dir=C\:\\Users\\John\\AppData\\Local\\Android\\Sdk
```

**Cara menemukan path SDK:**
1. Buka Android Studio
2. Klik **File → Settings → Languages & Frameworks → Android SDK**
3. Copy path yang terlihat di field **Android SDK Location**

### 4. Install SDK dan Build Tools

1. Buka **SDK Manager** di Android Studio:
   - **Tools → SDK Manager**
2. Pastikan terinstall:
   - Android SDK Platform 35 (compileSdk)
   - Android SDK Build-Tools 35.0.0
   - Android Emulator (jika test di emulator)
   - Intel/ARM System Images (untuk emulator)
3. Klik **Apply** untuk install

### 5. Sync Gradle

1. Klik **File → Sync Project with Gradle Files**
   - Atau klik icon 🐘 (elephant) di toolbar
2. Tunggu sampai sync selesai
3. Pastikan tidak ada error di panel **Build**

### 6. Konfigurasi Google Maps API Key (Jika Diperlukan)

Jika ingin menggunakan Google Maps dengan fitur lengkap:

1. Dapatkan API Key dari [Google Cloud Console](https://console.cloud.google.com)
2. Buka file `app/src/main/AndroidManifest.xml`
3. Ganti placeholder API key:

```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_API_KEY_DISINI"/>
```

### 7. Build Project

```bash
# Dari command line (opsional)
./gradlew clean
./gradlew assembleDebug

# Atau dari Android Studio:
# Build → Make Project
```

### 8. Run di Emulator atau Device

**Menggunakan Emulator:**
1. Buka **Device Manager** (icon phone di toolbar)
2. Buat virtual device baru jika belum ada:
   - Klik **Create Device**
   - Pilih **Pixel 7** atau **Pixel 5**
   - Pilih **API 35** atau lebih baru
   - Klik **Finish**
3. Jalankan emulator
4. Klik **Run 'app'** (tombol hijau play) di toolbar

**Menggunakan Physical Device:**
1. Aktifkan **USB Debugging** di HP:
   - Settings → About Phone
   - Tap **Build Number** 7 kali
   - Settings → Developer Options → USB Debugging → ON
2. Hubungkan HP ke laptop via USB
3. Klik **Run 'app'** di Android Studio

---

## Troubleshooting

### Error: "SDK not found"
**Solusi:** Edit `local.properties` dan pastikan path SDK benar

### Error: "Gradle sync failed"
**Solusi:**
```bash
# Hapus cache dan sync ulang
./gradlew clean
# Lalu sync ulang dari Android Studio
```

### Error: "Could not resolve dependencies"
**Solusi:**
1. Pastikan internet connection aktif
2. Buka **File → Settings → Build → Gradle**
3. Centang **Offline work** untuk disable (uncheck)

### Error: "ADB not found"
**Solusi:**
1. Buka **SDK Manager → SDK Tools**
2. Install **Android SDK Platform-Tools**

### Error: "Map tidak tampil / blank"
**Solusi:**
1. Pastikan internet connection aktif
2. Clear app cache:
   ```bash
   adb shell pm clear com.example.sisampah
   ```
3. Rebuild dan run lagi

### Error: "Compilation failed"
**Solusi:**
1. **Build → Clean Project**
2. **Build → Rebuild Project**
3. Jika masih gagal, hapus folder `.gradle` di root project dan sync ulang

### Error: "Cannot find symbol R"
**Solusi:**
1. **Build → Clean Project**
2. **File → Invalidate Caches / Restart**
3. Pilih **Invalidate and Restart**

---

## Konfigurasi Database

Aplikasi ini menggunakan database MySQL. Pastikan:

1. **MySQL Server** sudah running
2. **Database sisampah** sudah terbuat
3. **Tabel-tabel** sudah terbuat (users, trash_reports, schedules, dll)
4. **Koneksi database** sudah dikonfigurasi di `MySqlHelper.kt`

### Koneksi Database

Buka file `app/src/main/java/com/example/sisampah/data/MySqlHelper.kt` dan edit:

```kotlin
private const val DB_URL = "jdbc:mysql://[ALAMAT_IP]:3306/sisampah"
private const val DB_USER = "[USERNAME_MYSQL]"
private const val DB_PASSWORD = "[PASSWORD_MYSQL]"
```

### Test Koneksi

1. Buka **MySQL Workbench** atau **phpMyAdmin**
2. Jalankan query test:
   ```sql
   SELECT * FROM users LIMIT 5;
   ```
3. Jika berhasil, berarti koneksi sudah benar

---

## Struktur Project

```
SISampah/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/sisampah/
│           │   ├── MainActivity.kt
│           │   ├── data/
│           │   │   └── MySqlHelper.kt
│           │   ├── model/
│           │   │   └── Models.kt
│           │   └── ui/
│           │       ├── components/
│           │       │   └── LiveMapScreen.kt    ← Shared map component
│           │       ├── screens/
│           │       │   ├── admin/
│           │       │   ├── auth/
│           │       │   ├── dlh/
│           │       │   │   └── MapScreen.kt    ← Peta DLH
│           │       │   ├── masyarakat/
│           │       │   │   └── MapScreen.kt    ← Peta Masyarakat
│           │       │   ├── petugas/
│           │       │   └── petugas_dokumentasi/
│           │       └── theme/
│           └── AndroidManifest.xml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── local.properties    ← EDIT INI untuk laptop baru
```

---

## User Accounts (Default)

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| DLH | dlh | dlh123 |
| Petugas | petugas | petugas123 |
| Masyarakat | masyarakat | masyarakat123 |

---

## Fitur Aplikasi

### Masyarakat:
- Lihat jadwal petugas
- Buat laporan sampah dengan foto
- Cek status laporan
- Lihat peta live petugas
- Cek tagihan

### Petugas:
- Lihat jadwal kerja
- Update status laporan
- Lihat rute navigasi ke lokasi

### Petugas Dokumentasi:
- Update status laporan sampah
- Lihat rute navigasi
- Dokumentasi foto

### DLH (Dinas Lingkungan Hidup):
- Dashboard monitoring
- Kelola jadwal petugas
- Lihat rekap laporan
- Lihat peta monitoring petugas
- Generate laporan pembayaran

### Admin:
- Kelola semua user
- Kelola jadwal
- Dashboard admin

---

## Catatan Penting

1. **Jangan commit `local.properties`** ke repository (sudah di-gitignore)
2. **Jangan commit `.idea/workspace.xml`** (akan di-generate otomatis)
3. **Pastikan MySQL server running** sebelum test aplikasi
4. **Google Maps API Key** hanya untuk development, jangan share
5. **Clear app data** sebelum test dengan user baru:
   ```bash
   adb shell pm clear com.example.sisampah
   ```

---

## Support

Jika mengalami masalah:
1. Cek error log di **Build → Build Output**
2. Buka **Logcat** di Android Studio (filter dengan nama app)
3. Cek koneksi internet dan database
4. Restart Android Studio jika perlu

---

## Referensi

- [Android Studio Documentation](https://developer.android.com/studio)
- [Gradle Documentation](https://docs.gradle.org/)
- [Google Maps Android Documentation](https://developers.google.com/maps/documentation/android)
- [MySQL Connector/J](https://dev.mysql.com/doc/connector-j/)
