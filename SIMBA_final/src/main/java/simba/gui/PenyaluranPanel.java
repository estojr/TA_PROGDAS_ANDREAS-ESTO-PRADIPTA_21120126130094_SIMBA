package simba.gui;

import simba.model.Bantuan;
import simba.model.Masyarakat;
import simba.model.Pengajuan;
import simba.model.Penyaluran;
import simba.service.PengajuanService;
import simba.service.PenyaluranService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;

public class PenyaluranPanel extends JPanel {
    private final PenyaluranService service = new PenyaluranService();
    private final PengajuanService pengajuanService = new PengajuanService();
    private final NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JComboBox<Pilihan> pilihanPengajuan;
    private JComboBox<String> pilihanMetode;
    private JTextField txtTanggal;
    private JTextField txtKeterangan;
    private JLabel lblNominal;

    public PenyaluranPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buatJudul();
        buatTabel();
        buatForm();

        muatPilihanPengajuan();
        muatTabel();
    }

    private void buatJudul() {
        JLabel judul = new JLabel("Penyaluran Bantuan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel deskripsi = new JLabel("Catat rencana dan realisasi penyaluran bantuan.");

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(judul, BorderLayout.NORTH);
        panel.add(deskripsi, BorderLayout.SOUTH);
        add(panel, BorderLayout.NORTH);
    }

    private void buatTabel() {
        String[] kolom = {
                "ID Penyaluran", "Nama Masyarakat", "Jenis Bantuan",
                "Tanggal Rencana", "Tanggal Realisasi", "Nominal", "Metode", "Status"
        };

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
        panel.setBorder(BorderFactory.createTitledBorder("Riwayat Penyaluran"));
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);
    }

    private void buatForm() {
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Penyaluran Bantuan"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        pilihanPengajuan = new JComboBox<>();
        pilihanMetode = new JComboBox<>(new String[]{"Tunai", "Transfer"});
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtKeterangan = new JTextField();
        lblNominal = new JLabel("Pilih pengajuan terlebih dahulu");

        pilihanPengajuan.addActionListener(e -> tampilkanNominal());

        tambahBaris(panelForm, gbc, 0, "Pengajuan Diterima", pilihanPengajuan);
        tambahBaris(panelForm, gbc, 1, "Nominal Bantuan", lblNominal);
        tambahBaris(panelForm, gbc, 2, "Tanggal Rencana (YYYY-MM-DD)", txtTanggal);
        tambahBaris(panelForm, gbc, 3, "Metode Penyaluran", pilihanMetode);
        tambahBaris(panelForm, gbc, 4, "Keterangan", txtKeterangan);

        JButton btnTambah = new JButton("Buat Rencana Penyaluran");
        JButton btnDisalurkan = new JButton("Tandai Disalurkan");
        JButton btnGagal = new JButton("Tandai Gagal");
        JButton btnMuatUlang = new JButton("Muat Ulang");

        btnTambah.addActionListener(e -> tambahPenyaluran());
        btnDisalurkan.addActionListener(e -> ubahStatus("Disalurkan"));
        btnGagal.addActionListener(e -> ubahStatus("Gagal"));
        btnMuatUlang.addActionListener(e -> muatUlang());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnMuatUlang);
        panelTombol.add(btnGagal);
        panelTombol.add(btnDisalurkan);
        panelTombol.add(btnTambah);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panelForm.add(panelTombol, gbc);

        add(panelForm, BorderLayout.SOUTH);
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String label, JComponent komponen) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(komponen, gbc);
    }

    private void muatPilihanPengajuan() {
        pilihanPengajuan.removeAllItems();
        List<Pengajuan> daftar = service.getPengajuanDiterima();

        for (Pengajuan pengajuan : daftar) {
            String nama = namaMasyarakat(pengajuan.getIdMasyarakat());
            String bantuan = namaBantuan(pengajuan.getIdBantuan());
            pilihanPengajuan.addItem(new Pilihan(pengajuan.getId(), nama + " - " + bantuan));
        }
        tampilkanNominal();
    }

    private void tampilkanNominal() {
        Pilihan pilihan = (Pilihan) pilihanPengajuan.getSelectedItem();
        if (pilihan == null) {
            lblNominal.setText("Tidak ada pengajuan yang tersedia");
            return;
        }

        try {
            long nominal = service.getNominalBantuan(pilihan.id);
            lblNominal.setText(formatRupiah.format(nominal));
        } catch (RuntimeException e) {
            lblNominal.setText("Nominal tidak tersedia");
        }
    }

    private void muatTabel() {
        modelTabel.setRowCount(0);
        List<Pengajuan> daftarPengajuan = pengajuanService.getSemua();

        for (Penyaluran p : service.getSemua()) {
            Pengajuan pengajuan = daftarPengajuan.stream()
                    .filter(data -> data.getId().equals(p.getIdPengajuan()))
                    .findFirst()
                    .orElse(null);

            String nama = "-";
            String bantuan = "-";
            if (pengajuan != null) {
                nama = namaMasyarakat(pengajuan.getIdMasyarakat());
                bantuan = namaBantuan(pengajuan.getIdBantuan());
            }

            modelTabel.addRow(new Object[]{
                    p.getId(),
                    nama,
                    bantuan,
                    p.getTanggalRencana(),
                    p.getTanggalRealisasi().isBlank() ? "-" : p.getTanggalRealisasi(),
                    formatRupiah.format(p.getNominal()),
                    p.getMetode(),
                    p.getStatus()
            });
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

    private void tambahPenyaluran() {
        Pilihan pilihan = (Pilihan) pilihanPengajuan.getSelectedItem();
        if (pilihan == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Belum ada pengajuan yang berstatus Diterima.",
                    "Pengajuan Tidak Tersedia",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            long nominal = service.getNominalBantuan(pilihan.id);
            Penyaluran penyaluran = new Penyaluran(
                    "",
                    pilihan.id,
                    txtTanggal.getText().trim(),
                    "",
                    nominal,
                    (String) pilihanMetode.getSelectedItem(),
                    "Direncanakan",
                    txtKeterangan.getText().trim()
            );

            service.tambah(penyaluran);
            JOptionPane.showMessageDialog(this, "Rencana penyaluran berhasil dibuat.");
            bersihkanForm();
            muatUlang();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Data Tidak Valid",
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

    private void ubahStatus(String status) {
        int selected = tabel.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data penyaluran pada tabel terlebih dahulu.");
            return;
        }

        int baris = tabel.convertRowIndexToModel(selected);
        String id = modelTabel.getValueAt(baris, 0).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Ubah status penyaluran menjadi " + status + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.ubahStatus(id, status);
            JOptionPane.showMessageDialog(this, "Status penyaluran berhasil diperbarui.");
            muatUlang();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Mengubah Status",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void bersihkanForm() {
        txtTanggal.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
        pilihanMetode.setSelectedIndex(0);
    }

    private void muatUlang() {
        muatPilihanPengajuan();
        muatTabel();
    }

    private static class Pilihan {
        private final String id;
        private final String nama;

        Pilihan(String id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }
}