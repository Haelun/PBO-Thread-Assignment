# Aplikasi CRUD Mahasiswa (Java Swing + JDBC + Thread)

**Nama:** Nyoman Adhi Dhira Purnomo
**NIM:** F1D02410132

Aplikasi Java Swing sederhana untuk mengelola data mahasiswa (CRUD) yang terhubung ke database MySQL menggunakan JDBC.

---

## Penjelasan Kode

### `StudentDAO.java`
Menangani seluruh operasi database agar kode GUI tidak menulis query SQL secara langsung:
- `getConnection()` — membuka koneksi ke database `java_thread_db`.
- `insert()` — menambah data mahasiswa baru (`nim`, `name`).
- `getAll()` — mengambil seluruh data mahasiswa baris demi baris menggunakan `ResultSet` dan menyimpannya ke `List`.
- `update()` — mengubah nama mahasiswa berdasarkan `nim`.
- `delete()` — menghapus data mahasiswa berdasarkan `nim`.

Semua query menggunakan `PreparedStatement` untuk mencegah SQL Injection, serta transaksi (`setAutoCommit(false)`, `commit()`, `rollback()`) pada proses `insert`, `update`, dan `delete` agar data tetap konsisten.

### `App.java`
Jendela utama aplikasi Swing sekaligus entry point (`main`), berisi form input (`NIM`, `Name`), tombol CRUD (`Save`, `Update`, `Delete`, `Load`), label status, dan area tampilan data.

Setiap kali tombol ditekan, program menjalankan 3 langkah:
1. Semua tombol dinonaktifkan (`setButtonsEnabled(false)`) dan label status menampilkan `"Saving..."` (atau status proses terkait) agar tombol tidak ditekan berulang kali.
2. Proses database dijalankan di `Thread` baru sehingga tampilan aplikasi tidak macet/freeze.
3. Setelah selesai, tampilan data dan label status diperbarui melalui `SwingUtilities.invokeLater`, lalu tombol diaktifkan kembali.

---

## Cara Menjalankan

1. Nyalakan **MySQL** di XAMPP (atau Laragon/MySQL Server).
2. Import atau jalankan `sql/init.sql` melalui **phpMyAdmin**.
3. Pastikan `mysql-connector-j-9.1.0.jar` ada di folder `lib/` dan sudah ditambahkan ke **Referenced Libraries** di VS Code.
4. Jalankan `src/App.java`.

---

## Screenshot
<img width="391" height="266" alt="image" src="https://github.com/user-attachments/assets/ecd7b62e-23b9-4898-8803-5619e5e40e24" />

