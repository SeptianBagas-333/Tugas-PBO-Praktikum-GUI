import java.io.*;
import java.time.Year;
import java.util.*;

/**
 * Mengelola kumpulan data Buku (Collections) dan penyimpanan ke file CSV (File I/O).
 */
public class BukuRepository {
    private static final String HEADER = "id,judul,penulis,tahun,stok";

    private final List<Buku> daftar = new ArrayList<>();   // Collections: List
    private final Set<String> kumpulanId = new HashSet<>(); // Collections: Set (cegah ID ganda)
    private final String filePath;

    public BukuRepository(String filePath) {
        this.filePath = filePath;
    }

    // ===================== FILE I/O =====================

    /** Membaca data dari file CSV. */
    public void load() throws IOException, DataException {
        File file = new File(filePath);
        if (!file.exists()) {
            return; // belum ada file, mulai dengan data kosong
        }
        daftar.clear();
        kumpulanId.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            boolean barisPertama = true;
            while ((baris = br.readLine()) != null) {
                if (barisPertama) { barisPertama = false; continue; } // lewati header
                if (baris.isBlank()) continue;
                Buku b = Buku.fromCsv(baris);
                daftar.add(b);
                kumpulanId.add(b.getId());
            }
        }
    }

    /** Menyimpan seluruh data ke file CSV. */
    public void save() throws IOException {
        File file = new File(filePath);
        File folder = file.getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(HEADER);
            for (Buku b : daftar) {
                pw.println(b.toCsv());
            }
        }
    }

    // ===================== STRING OPERATION =====================

    /** Hapus koma (agar CSV aman), rapikan spasi berlebih. */
    public static String bersihkan(String teks) {
        return teks.trim().replace(",", " ").replaceAll("\\s+", " ");
    }

    /** Ubah "belajar java dasar" menjadi "Belajar Java Dasar". */
    public static String kapitalisasi(String teks) {
        String[] kata = teks.split(" ");
        for (int i = 0; i < kata.length; i++) {
            if (!kata[i].isEmpty()) {
                kata[i] = kata[i].substring(0, 1).toUpperCase()
                        + kata[i].substring(1).toLowerCase();
            }
        }
        return String.join(" ", kata);
    }

    // ===================== VALIDASI =====================

    /** Validasi input form lalu bentuk objek Buku. */
    public Buku buatBuku(String id, String judul, String penulis,
                         String tahunStr, String stokStr) throws DataException {
        id = bersihkan(id).toUpperCase();
        judul = kapitalisasi(bersihkan(judul));
        penulis = kapitalisasi(bersihkan(penulis));

        if (id.isEmpty() || judul.isEmpty() || penulis.isEmpty()
                || tahunStr.isBlank() || stokStr.isBlank()) {
            throw new DataException("Semua field wajib diisi!");
        }
        int tahun, stok;
        try {
            tahun = Integer.parseInt(tahunStr.trim());
            stok = Integer.parseInt(stokStr.trim());
        } catch (NumberFormatException e) {
            throw new DataException("Tahun dan stok harus berupa angka!");
        }
        int tahunSekarang = Year.now().getValue();
        if (tahun < 1000 || tahun > tahunSekarang) {
            throw new DataException("Tahun terbit harus antara 1000 - " + tahunSekarang);
        }
        if (stok < 0) {
            throw new DataException("Stok tidak boleh negatif!");
        }
        return new Buku(id, judul, penulis, tahun, stok);
    }

    // ===================== CRUD =====================

    public void tambah(Buku buku) throws DataException {
        if (kumpulanId.contains(buku.getId())) {
            throw new DataException("ID " + buku.getId() + " sudah digunakan!");
        }
        daftar.add(buku);
        kumpulanId.add(buku.getId());
    }

    public List<Buku> getSemua() {
        return new ArrayList<>(daftar);
    }

    public void ubah(Buku baru) throws DataException {
        for (Buku b : daftar) {
            if (b.getId().equals(baru.getId())) {
                b.setJudul(baru.getJudul());
                b.setPenulis(baru.getPenulis());
                b.setTahun(baru.getTahun());
                b.setStok(baru.getStok());
                return;
            }
        }
        throw new DataException("Data dengan ID " + baru.getId() + " tidak ditemukan!");
    }

    public void hapus(String id) throws DataException {
        Iterator<Buku> it = daftar.iterator();
        while (it.hasNext()) {
            if (it.next().getId().equals(id)) {
                it.remove();
                kumpulanId.remove(id);
                return;
            }
        }
        throw new DataException("Data dengan ID " + id + " tidak ditemukan!");
    }

    // ===================== CARI & URUT =====================

    /** Cari berdasarkan kata kunci pada id, judul, atau penulis. */
    public List<Buku> cari(String kataKunci) {
        String k = kataKunci.trim().toLowerCase();
        List<Buku> hasil = new ArrayList<>();
        for (Buku b : daftar) {
            if (b.getId().toLowerCase().contains(k)
                    || b.getJudul().toLowerCase().contains(k)
                    || b.getPenulis().toLowerCase().contains(k)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public void urutkan(String kriteria) {
        switch (kriteria) {
            case "Judul (A-Z)" -> daftar.sort(Comparator.comparing(b -> b.getJudul().toLowerCase()));
            case "Tahun (Terbaru)" -> daftar.sort(Comparator.comparingInt(Buku::getTahun).reversed());
            case "Stok (Terbanyak)" -> daftar.sort(Comparator.comparingInt(Buku::getStok).reversed());
            default -> daftar.sort(Comparator.comparing(Buku::getId));
        }
    }
}
