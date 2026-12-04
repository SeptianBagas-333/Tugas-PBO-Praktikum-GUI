import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

/**
 * Tampilan GUI utama (Java Swing).
 */
public class MainFrame extends JFrame {
    private static final String FILE_CSV = "data/buku.csv";

    private final BukuRepository repo = new BukuRepository(FILE_CSV);

    private final JTextField txtId = new JTextField(12);
    private final JTextField txtJudul = new JTextField(20);
    private final JTextField txtPenulis = new JTextField(20);
    private final JTextField txtTahun = new JTextField(8);
    private final JTextField txtStok = new JTextField(8);
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbUrut = new JComboBox<>(
            new String[]{"ID", "Judul (A-Z)", "Tahun (Terbaru)", "Stok (Terbanyak)"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Judul", "Penulis", "Tahun", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabel = new JTable(model);

    public MainFrame() {
        super("Aplikasi Manajemen Data Buku Perpustakaan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buatPanelForm(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        add(buatPanelTombol(), BorderLayout.SOUTH);

        muatData();
    }

    // ---------- Susunan komponen ----------

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Form Data Buku"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        tambahBaris(p, g, 0, "ID Buku", txtId, "Tahun Terbit", txtTahun);
        tambahBaris(p, g, 1, "Judul", txtJudul, "Stok", txtStok);
        g.gridy = 2; g.gridx = 0; p.add(new JLabel("Penulis"), g);
        g.gridx = 1; p.add(txtPenulis, g);
        return p;
    }

    private void tambahBaris(JPanel p, GridBagConstraints g, int y,
                             String l1, JComponent c1, String l2, JComponent c2) {
        g.gridy = y;
        g.gridx = 0; p.add(new JLabel(l1), g);
        g.gridx = 1; p.add(c1, g);
        g.gridx = 2; p.add(new JLabel(l2), g);
        g.gridx = 3; p.add(c2, g);
    }

    private JScrollPane buatPanelTabel() {
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
        return new JScrollPane(tabel);
    }

    private JPanel buatPanelTombol() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JButton btnSimpan = new JButton("Simpan ke CSV");
        JButton btnCari = new JButton("Cari");

        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBersih.addActionListener(e -> bersihkanForm());
        btnSimpan.addActionListener(e -> simpanKeCsv(true));
        btnCari.addActionListener(e -> tampilkan(repo.cari(txtCari.getText())));
        cmbUrut.addActionListener(e -> {
            repo.urutkan((String) cmbUrut.getSelectedItem());
            tampilkan(repo.getSemua());
        });

        p.add(btnTambah); p.add(btnUbah); p.add(btnHapus);
        p.add(btnBersih); p.add(btnSimpan);
        p.add(new JLabel("  Cari:")); p.add(txtCari); p.add(btnCari);
        p.add(new JLabel("Urutkan:")); p.add(cmbUrut);
        return p;
    }

    // ---------- Aksi CRUD ----------

    private void aksiTambah() {
        try {
            Buku b = repo.buatBuku(txtId.getText(), txtJudul.getText(),
                    txtPenulis.getText(), txtTahun.getText(), txtStok.getText());
            repo.tambah(b);
            simpanKeCsv(false);
            tampilkan(repo.getSemua());
            bersihkanForm();
            info("Data berhasil ditambahkan.");
        } catch (DataException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void aksiUbah() {
        if (tabel.getSelectedRow() < 0) {
            peringatan("Pilih data pada tabel yang ingin diubah!");
            return;
        }
        try {
            Buku b = repo.buatBuku(txtId.getText(), txtJudul.getText(),
                    txtPenulis.getText(), txtTahun.getText(), txtStok.getText());
            repo.ubah(b);
            simpanKeCsv(false);
            tampilkan(repo.getSemua());
            bersihkanForm();
            info("Data berhasil diubah.");
        } catch (DataException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void aksiHapus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih data pada tabel yang ingin dihapus!");
            return;
        }
        String id = model.getValueAt(baris, 0).toString();
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus buku dengan ID " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            repo.hapus(id);
            simpanKeCsv(false);
            tampilkan(repo.getSemua());
            bersihkanForm();
        } catch (DataException ex) {
            peringatan(ex.getMessage());
        }
    }

    // ---------- File I/O ----------

    private void muatData() {
        try {
            repo.load();
        } catch (IOException ex) {
            peringatan("Gagal membaca file CSV: " + ex.getMessage());
        } catch (DataException ex) {
            peringatan("File CSV rusak: " + ex.getMessage());
        } finally {
            tampilkan(repo.getSemua());
        }
    }

    private void simpanKeCsv(boolean tampilPesan) {
        try {
            repo.save();
            if (tampilPesan) info("Data tersimpan di " + FILE_CSV);
        } catch (IOException ex) {
            peringatan("Gagal menyimpan file CSV: " + ex.getMessage());
        }
    }

    // ---------- Helper tampilan ----------

    private void tampilkan(List<Buku> data) {
        model.setRowCount(0);
        for (Buku b : data) {
            model.addRow(new Object[]{b.getId(), b.getJudul(), b.getPenulis(),
                    b.getTahun(), b.getStok()});
        }
    }

    private void isiFormDariTabel() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        txtId.setText(model.getValueAt(r, 0).toString());
        txtJudul.setText(model.getValueAt(r, 1).toString());
        txtPenulis.setText(model.getValueAt(r, 2).toString());
        txtTahun.setText(model.getValueAt(r, 3).toString());
        txtStok.setText(model.getValueAt(r, 4).toString());
        txtId.setEditable(false); // ID tidak boleh diubah saat edit
    }

    private void bersihkanForm() {
        txtId.setText(""); txtJudul.setText(""); txtPenulis.setText("");
        txtTahun.setText(""); txtStok.setText(""); txtCari.setText("");
        txtId.setEditable(true);
        tabel.clearSelection();
        tampilkan(repo.getSemua());
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
