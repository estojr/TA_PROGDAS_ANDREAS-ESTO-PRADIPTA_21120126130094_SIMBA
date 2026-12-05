package simba.gui;

import simba.model.Bantuan;
import simba.model.Masyarakat;
import simba.model.Pengajuan;
import simba.service.AntreanService;
import simba.service.PengajuanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AntreanPanel extends JPanel {
    private final AntreanService antreanService;
    private final PengajuanService pengajuanService;

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JLabel lblJumlah;
    private JLabel lblBerikutnya;

    public AntreanPanel() {
        this.antreanService = new AntreanService();
        this.pengajuanService = new PengajuanService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buatJudul();
        buatInformasi();
        buatTabel();
        buatTombol();
        muatTabel();
    }

    private void buatJudul() { //bikin judul
        JLabel judul = new JLabel("Antrean Pengajuan Bantuan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel deskripsi = new JLabel("Pengajuan diproses berdasarkan urutan masuk (FIFO).");

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(judul, BorderLayout.NORTH);
        panel.add(deskripsi, BorderLayout.SOUTH);
        add(panel, BorderLayout.NORTH);
    }

    private void buatInformasi() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));

        lblJumlah = new JLabel("Jumlah antrean: 0");
        lblBerikutnya = new JLabel("Berikutnya: -");
        lblJumlah.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBerikutnya.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblJumlah.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        lblBerikutnya.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(lblJumlah);
        panel.add(lblBerikutnya);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setBorder(BorderFactory.createTitledBorder("Informasi Antrean"));
        pembungkus.add(panel, BorderLayout.CENTER);
        add(pembungkus, BorderLayout.BEFORE_FIRST_LINE);
    }

    private void buatTabel() {
        String[] kolom = {"No.", "ID Pengajuan", "Nama Masyarakat", "Jenis Bantuan", "Tanggal", "Keterangan", "Status"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);
        tabel.setRowHeight(25);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Daftar Antrean"));
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);
    }

    private void buatTombol() {
        JButton btnProses = new JButton("Proses Pengajuan Berikutnya");
        JButton btnMuatUlang = new JButton("Muat Ulang Antrean");

        btnProses.addActionListener(e -> prosesPengajuan());
        btnMuatUlang.addActionListener(e -> muatTabel());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.add(btnMuatUlang);
        panel.add(btnProses);
        add(panel, BorderLayout.SOUTH);
    }

    private void muatTabel() {
        antreanService.muatAntrean();
        modelTabel.setRowCount(0);

        List<Pengajuan> daftarAntrean = antreanService.getAntrean();
        int nomor = 1;
        for (Pengajuan pengajuan : daftarAntrean) {
            modelTabel.addRow(new Object[]{
                    nomor++,
                    pengajuan.getId(),
                    namaMasyarakat(pengajuan.getIdMasyarakat()),
                    namaBantuan(pengajuan.getIdBantuan()),
                    pengajuan.getTanggal(),
                    pengajuan.getKeterangan(),
                    pengajuan.getStatus()
            });
        }

        lblJumlah.setText("Jumlah antrean: " + daftarAntrean.size());
        Pengajuan berikutnya = antreanService.lihatBerikutnya();
        if (berikutnya == null) {
            lblBerikutnya.setText("Berikutnya: Tidak ada");
        } else {
            lblBerikutnya.setText("Berikutnya: " + namaMasyarakat(berikutnya.getIdMasyarakat()));
        }
    }

    private String namaMasyarakat(String id) {
        return pengajuanService.getMasyarakatService().getSemua().stream()
                .filter(m -> m.getId().equals(id))
                .map(Masyarakat::getNama)
                .findFirst()
                .orElse("Data tidak ditemukan");
    }

    private String namaBantuan(String id) {
        return pengajuanService.getBantuanService().getSemua().stream()
                .filter(b -> b.getId().equals(id))
                .map(Bantuan::getNama)
                .findFirst()
                .orElse("Data tidak ditemukan");
    }

    private void prosesPengajuan() {
        Pengajuan berikutnya = antreanService.lihatBerikutnya();
        if (berikutnya == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada pengajuan yang menunggu diproses.",
                    "Antrean Kosong",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String nama = namaMasyarakat(berikutnya.getIdMasyarakat());
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Proses pengajuan milik " + nama + "?",
                "Konfirmasi Proses",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            antreanService.prosesBerikutnya();
            JOptionPane.showMessageDialog(this, "Pengajuan berhasil dipindahkan ke status Diproses.");
            muatTabel();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Memproses",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}