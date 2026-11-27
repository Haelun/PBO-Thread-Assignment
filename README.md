# Java Thread & Database – Student CRUD

Proyek ini dibuat untuk memenuhi tugas eksplorasi **Thread dan Database di Java** dengan Swing GUI.

---

## Struktur Proyek

```
JavaThreadDB/
├── lib/
│   └── mysql-connector-j-*.jar      ← letakkan connector di sini
├── sql/
│   └── init.sql                     ← script inisialisasi database
└── src/
    ├── db/
    │   └── DBConnection.java        ← Singleton koneksi MySQL
    ├── model/
    │   └── Student.java             ← POJO / Model
    ├── dao/
    │   └── StudentDAO.java          ← DAO: CRUD dengan PreparedStatement & Transaction
    └── ui/
        └── MainFrame.java           ← Swing GUI + Thread pattern
```

---

## Persyaratan

| Kebutuhan | Keterangan |
|---|---|
| Java | JDK 11 atau lebih baru |
| MySQL | 8.x (lokal / XAMPP / Laragon) |
| MySQL Connector/J | Download di https://dev.mysql.com/downloads/connector/j/ |

---

## Cara Setup

### 1. Siapkan database

Jalankan `sql/init.sql` di MySQL:

```sql
SOURCE /path/ke/JavaThreadDB/sql/init.sql;
```

atau buka di MySQL Workbench / phpMyAdmin.

### 2. Download & letakkan MySQL Connector

Download **mysql-connector-j-9.x.x.jar** dari:  
https://dev.mysql.com/downloads/connector/j/

Salin file `.jar` ke folder `lib/`.

### 3. Import ke VS Code (Referenced Libraries)

1. Buka folder `JavaThreadDB` di VS Code.
2. Klik ikon **Java Projects** di sidebar.
3. Di bagian **Referenced Libraries** → klik `+` → pilih `lib/mysql-connector-j-*.jar`.

### 4. Sesuaikan konfigurasi koneksi

Edit `src/db/DBConnection.java`:

```java
private static final String DB_URL   = "jdbc:mysql://localhost:3306/java_thread_db?useSSL=false&serverTimezone=UTC";
private static final String USER     = "root";
private static final String PASSWORD = "";   // ← ganti password MySQL Anda
```

### 5. Jalankan aplikasi

Jalankan `src/ui/MainFrame.java` → klik tombol **Run** di VS Code.

---

## Pola yang Diimplementasikan

### DAO Pattern

```
DBConnection  →  StudentDAO (PreparedStatement, Transaction, ResultSet)  →  Student (Model)
```

### Thread + invokeLater + UI

```
Klik tombol Save
    │
    ▼
[EDT] disable button  →  label "Saving..."
    │
    ▼
[Background Thread]  →  dao.insertStudent(...)  (operasi DB)
    │
    ▼
SwingUtilities.invokeLater(...)
    │
    ▼
[EDT] enable button  →  label "✅ Data berhasil disimpan."  →  refresh tabel
```

### CRUD

| Operasi | Method DAO | SQL |
|---|---|---|
| Create | `insertStudent()` | `INSERT INTO students ...` |
| Read All | `getAllStudents()` | `SELECT ... FROM students` |
| Read One | `getStudentById()` | `SELECT ... WHERE id=?` |
| Update | `updateStudent()` | `UPDATE students SET ... WHERE id=?` |
| Delete | `deleteStudent()` | `DELETE FROM students WHERE id=?` |

---

## Screenshot

> Tambahkan screenshot aplikasi yang berjalan di sini sebelum dikumpulkan.

---

## Informasi Mahasiswa

**NIM:**  
**Name:**  
**GitHub Repository Link:**
