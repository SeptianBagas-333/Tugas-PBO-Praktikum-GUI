/**
 * Model data Buku (menerapkan konsep class, encapsulation).
 */
public class Buku {
    private final String id;
    private String judul;
    private String penulis;
    private int tahun;
    private int stok;

    public Buku(String id, String judul, String penulis, int tahun, int stok) {
        this.id = id;
        this.judul = judul;
        this.penulis = penulis;
        this.tahun = tahun;
        this.stok = stok;
    }

    public String getId() { return id; }
    public String getJudul() { return judul; }
    public String getPenulis() { return penulis; }
    public int getTahun() { return tahun; }
    public int getStok() { return stok; }

    public void setJudul(String judul) { this.judul = judul; }
    public void setPenulis(String penulis) { this.penulis = penulis; }
    public void setTahun(int tahun) { this.tahun = tahun; }
    public void setStok(int stok) { this.stok = stok; }

    /** Ubah objek menjadi satu baris CSV. */
    public String toCsv() {
        return String.join(",", id, judul, penulis,
                String.valueOf(tahun), String.valueOf(stok));
    }

    /** Buat objek Buku dari satu baris CSV (String operation: split, trim). */
    public static Buku fromCsv(String baris) throws DataException {
        String[] p = baris.split(",", -1);
        if (p.length != 5) {
            throw new DataException("Format baris CSV tidak valid: " + baris);
        }
        try {
            return new Buku(p[0].trim(), p[1].trim(), p[2].trim(),
                    Integer.parseInt(p[3].trim()), Integer.parseInt(p[4].trim()));
        } catch (NumberFormatException e) {
            throw new DataException("Tahun/stok bukan angka pada baris: " + baris);
        }
    }
}
