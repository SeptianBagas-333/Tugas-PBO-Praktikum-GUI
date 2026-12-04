# Aplikasi Manajemen Data Buku Perpustakaan

## Identitas
- **Nama  :** Septian Bagas Trihadiansyah
- **NIM   :** L0125067
- **Kelas :** Kelas C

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

## Screenshot
![Tampilan Utama](screenshots/Screenshot%202026-12-04%20184655.png)
![Tambah/Ubah Data](screenshots/Screenshot%202026-12-04%20185208.png)
