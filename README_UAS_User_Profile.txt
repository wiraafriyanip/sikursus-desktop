SIKURSUS DESKTOP - PENGEMBANGAN UAS PBO 2026/2027
FITUR USER PROFILE

FITUR YANG TERSEDIA
1. Profil Saya mengambil data berdasarkan akun yang sedang login.
2. Informasi yang ditampilkan: username, role, status akun, nama lengkap,
   email, nomor HP, dan foto profil.
3. Username, nama lengkap, email, nomor HP, dan foto profil dapat diperbarui.
4. Role dan status akun ditampilkan sebagai informasi akun dan tidak dapat
   diubah dari halaman profil.
5. Foto profil dapat dipilih dari file JPG/JPEG/PNG dan disimpan ke database.
6. Ganti password memverifikasi password lama, memeriksa konfirmasi, menolak
   password baru yang sama dengan password lama, lalu menyimpan hash PBKDF2.
7. Perubahan username langsung diperbarui pada informasi session dashboard.

PERSIAPAN DATABASE
1. Jalankan Laragon/MySQL.
2. Pastikan database db_sikursus dan tabel users yang dipakai project sudah ada.
3. Kolom profil akan ditambahkan otomatis saat halaman Profil Saya pertama kali
   dibuka. Jika ingin menyiapkan database terlebih dahulu, jalankan file:
   database/UAS_User_Profile.sql
4. File SQL aman dijalankan berulang kali.
5. Koneksi database mengikuti konfigurasi pada:
   src/main/java/config/Database.java

MENJALANKAN PROJECT
1. Buka folder sikursus-desktop sebagai Maven Project di NetBeans.
2. Pastikan dependency Maven pada pom.xml berhasil diunduh.
3. Pastikan MySQL aktif dan konfigurasi Database.java sesuai dengan komputer.
4. Jalankan class:
   id.ac.uinbukittinggi.sikursus.dekstop.Main

AKUN DEMO
Jika database belum memiliki akun, jalankan util.UserSeeder satu kali.
Akun demo:
- ADMIN: admin / Admin@123
- OPERATOR: operator / Operator@123

ALUR PENGUJIAN UAS
1. Login menggunakan akun yang sudah terdaftar.
2. Pada dashboard, buka menu Akun > Profil Saya.
3. Pastikan username, role, status akun, nama lengkap, email, nomor HP,
   dan foto profil ditampilkan.
4. Ubah nama lengkap, username, email, atau nomor HP.
5. Pilih foto profil, kemudian klik Simpan Perubahan.
6. Tutup dan buka kembali Profil Saya untuk memastikan data tetap tersimpan.
7. Masukkan password lama yang benar.
8. Masukkan password baru dan konfirmasi yang sama.
9. Klik Perbarui Password.
10. Logout dari aplikasi.
11. Login kembali menggunakan username dan password baru.
12. Pastikan login dengan password lama tidak lagi berhasil.

PENGUJIAN VALIDASI PASSWORD
- Password lama salah: perubahan ditolak.
- Password baru kosong: perubahan ditolak.
- Konfirmasi berbeda: perubahan ditolak.
- Password baru sama dengan password lama: perubahan ditolak.
- Password lama benar dan password baru valid: hash password diperbarui.

CATATAN PENGGUNAAN
- Foto profil disimpan sebagai data BLOB pada tabel users, bukan sebagai path
  file lokal.
- Gambar akan diperkecil maksimal 512 x 512 piksel sebelum disimpan.
- Password tidak disimpan sebagai teks biasa. Project menggunakan utilitas
  PasswordUtil dengan PBKDF2WithHmacSHA256.
- Role dan status akun tidak dapat diubah melalui halaman Profil Saya agar
  pengguna tidak dapat menaikkan hak aksesnya sendiri.
