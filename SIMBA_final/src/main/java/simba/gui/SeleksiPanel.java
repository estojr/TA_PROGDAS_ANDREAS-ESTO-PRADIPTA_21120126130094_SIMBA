package simba.gui;

import simba.model.HasilSeleksi;
import simba.model.Pengajuan;
import simba.service.SeleksiService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class SeleksiPanel extends JPanel {
    private final SeleksiService service = new SeleksiService();

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JLabel lblKandidat;
    private JLabel lblDirekomendasikan;
    private JLabel lblPerluDitinjau;
    private JPanel panelRingkasan;

    public SeleksiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buatJudul();
        buatRingkasan();
        buatTabel();
        buatTombol();
        muatKandidat();
    }

    private void buatJudul() {
        JLabel judul = new JLabel("Seleksi Penerima Bantuan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel deskripsi = new JLabel("Simulasi penilaian pengajuan berdasarkan kriteria.");

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(judul, BorderLayout.NORTH);
        panel.add(deskripsi, BorderLayout.SOUTH);
        add(panel, BorderLayout.NORTH);
    }

    private void buatRingkasan() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));

        lblKandidat = new JLabel("Kandidat: 0");
        lblDirekomendasikan = new JLabel("Direkomendasikan: 0");
        lblPerluDitinjau = new JLabel("Perlu ditinjau: 0");

        Font fontRingkasan = new Font("SansSerif", Font.BOLD, 15);
        lblKandidat.setFont(fontRingkasan);
        lblDirekomendasikan.setFont(fontRingkasan);
        lblPerluDitinjau.setFont(fontRingkasan);

        panel.add(lblKandidat);
        panel.add(lblDirekomendasikan);
        panel.add(lblPerluDitinjau);

        panelRingkasan = new JPanel(new BorderLayout());
        panelRingkasan.setBorder(BorderFactory.createTitledBorder("Ringkasan Seleksi"));
        panelRingkasan.add(panel, BorderLayout.CENTER);
    }

    private void buatTabel() {
        String[] kolom = {
                "ID Pengajuan", "Nama Masyarakat", "Jenis Bantuan",
                "Penghasilan", "Tanggungan", "Skor", "Rekomendasi", "Tanggal Seleksi"
        };

        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);
        tabel.setRowHeight(25);

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Hasil Penilaian"));
        panel.add(panelRingkasan, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);
    }

    private void buatTombol() {
        JButton btnSeleksi = new JButton("Jalankan Seleksi");
        JButton btnMuatUlang = new JButton("Muat Hasil Tersimpan");

        btnSeleksi.addActionListener(e -> jalankanSeleksi());
        btnMuatUlang.addActionListener(e -> muatHasilTersimpan());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.add(btnMuatUlang);
        panel.add(btnSeleksi);
        add(panel, BorderLayout.SOUTH);
    }

    private void muatKandidat() {
        modelTabel.setRowCount(0);
        List<Pengajuan> kandidat = service.getKandidat();
        lblKandidat.setText("Kandidat: " + kandidat.size());
        lblDirekomendasikan.setText("Direkomendasikan: -");
        lblPerluDitinjau.setText("Perlu ditinjau: -");
    }

    private void jalankanSeleksi() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Jalankan simulasi seleksi untuk seluruh pengajuan berstatus Diproses?",
                "Konfirmasi Seleksi",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            List<HasilSeleksi> hasil = service.jalankanSeleksi();
            tampilkanHasil(hasil);
            JOptionPane.showMessageDialog(
                    this,
                    "Seleksi berhasil. Silakan tinjau hasil rekomendasi sebelum melanjutkan ke proses penyaluran bantuan.",
                    "Seleksi Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Seleksi Belum Dapat Dilakukan",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Terjadi Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tampilkanHasil(List<HasilSeleksi> hasil) {
        modelTabel.setRowCount(0);
        int direkomendasikan = 0;
        int perluDitinjau = 0;
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

        for (HasilSeleksi data : hasil) {
            if ("Direkomendasikan untuk Ditinjau".equalsIgnoreCase(data.getRekomendasi())) {
                direkomendasikan++;
            } else {
                perluDitinjau++;
            }

            modelTabel.addRow(new Object[]{
                    data.getIdPengajuan(),
                    data.getNamaMasyarakat(),
                    data.getNamaBantuan(),
                    formatRupiah.format(data.getPenghasilan()),
                    data.getJumlahTanggungan(),
                    data.getSkor(),
                    data.getRekomendasi(),
                    data.getTanggalSeleksi()
            });
        }

        lblKandidat.setText("Kandidat: " + hasil.size());
        lblDirekomendasikan.setText("Direkomendasikan: " + direkomendasikan);
        lblPerluDitinjau.setText("Perlu ditinjau: " + perluDitinjau);
    }

    private void muatHasilTersimpan() {
        try {
            List<HasilSeleksi> hasil = service.getSemuaHasil();
            if (hasil.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Belum ada hasil seleksi tersimpan.");
                return;
            }
            tampilkanHasil(hasil);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Memuat Hasil",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}