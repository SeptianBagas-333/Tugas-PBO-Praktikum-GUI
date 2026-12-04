# Aplikasi Manajemen Data Buku Perpustakaan

## Identitas
- **Nama  :** (isi nama kamu)
- **NIM   :** (isi NIM kamu)
- **Kelas :** (isi kelas kamu)

## Deskripsi Program
Aplikasi desktop berbasis **Java Swing** untuk mengelola data buku perpustakaan.
Fitur utama:
- **CRUD** (Tambah, Lihat, Ubah, Hapus) data buku
- Data ditampilkan dalam bentuk **tabel (JTable)**
- Data disimpan otomatis ke file **CSV** (`data/buku.csv`) dan dapat disimpan manual lewat tombol *Simpan ke CSV*
- Pencarian (berdasarkan ID/judul/penulis) dan pengurutan data

## Penerapan Materi
| Materi | Penerapan |
|---|---|
| File I/O | `BufferedReader`/`PrintWriter` untuk baca-tulis CSV di `BukuRepository` |
| Exception | `DataException` (custom), `IOException`, `NumberFormatException`, `try-catch-finally` |
| String operation | `trim`, `replace`, `split`, `substring`, `toUpperCase`, `String.join`, `contains` |
| Collections | `ArrayList` (daftar buku), `HashSet` (cegah ID ganda), `Comparator` untuk sorting |

## Struktur Proyek
```
AplikasiBuku/
├── src/
│   ├── Main.java
│   ├── MainFrame.java
│   ├── Buku.java
│   ├── BukuRepository.java
│   └── DataException.java
├── data/buku.csv
├── screenshots/
└── README.md
```

## Cara Menjalankan
```bash
javac -d bin src/*.java
java -cp bin Main
```
Atau buka folder di VS Code lalu klik **Run** pada `Main.java` (butuh *Extension Pack for Java*).

## Screenshot
![Tampilan Utama](screenshots/tampilan-utama.png)
![Tambah/Ubah Data](screenshots/tambah-data.png)
