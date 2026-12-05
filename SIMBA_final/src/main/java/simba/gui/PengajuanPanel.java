package simba.gui;

import simba.model.Bantuan;
import simba.model.Masyarakat;
import simba.model.Pengajuan;
import simba.service.PengajuanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PengajuanPanel extends JPanel {
    private final PengajuanService service = new PengajuanService();

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JComboBox<Pilihan> pilihanMasyarakat;
    private JComboBox<Pilihan> pilihanBantuan;
    private JTextField txtTanggal;
    private JTextField txtKeterangan;
    private JTextField txtCari;
    private JComboBox<String> pilihanStatus;

    public PengajuanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buatJudul();
        buatTabel();
        buatForm();

        muatPilihan();
        muatTabel();
    }

    private void buatJudul() {
        JLabel judul = new JLabel("Pengajuan Bantuan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel deskripsi = new JLabel("Kelola pengajuan bantuan dari masyarakat.");

        JPanel panelJudul = new JPanel(new BorderLayout(5, 5));
        panelJudul.add(judul, BorderLayout.NORTH);
        panelJudul.add(deskripsi, BorderLayout.SOUTH);
        add(panelJudul, BorderLayout.NORTH);
    }

    private void buatTabel() {
        String[] kolom = {"ID", "Nama Masyarakat", "Jenis Bantuan", "Tanggal", "Keterangan", "Status"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);
        tabel.setRowHeight(25);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                int row = tabel.convertRowIndexToModel(tabel.getSelectedRow());
                pilihanStatus.setSelectedItem(modelTabel.getValueAt(row, 5).toString());
            }
        });

        JPanel panelTabel = new JPanel(new BorderLayout(5, 5));
        panelTabel.setBorder(BorderFactory.createTitledBorder("Daftar Pengajuan"));

        txtCari = new JTextField();
        JButton btnCari = new JButton("Cari");
        JButton btnMuatUlang = new JButton("Muat Ulang");

        btnCari.addActionListener(e -> cariData());
        btnMuatUlang.addActionListener(e -> {
            muatPilihan();
            muatTabel();
        });

        JPanel panelCari = new JPanel(new BorderLayout(5, 5));
        panelCari.add(txtCari, BorderLayout.CENTER);

        JPanel tombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        tombolCari.add(btnCari);
        tombolCari.add(btnMuatUlang);
        panelCari.add(tombolCari, BorderLayout.EAST);

        panelTabel.add(panelCari, BorderLayout.NORTH);
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelTabel, BorderLayout.CENTER);
    }

    private void buatForm() {
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Pengajuan Baru"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        pilihanMasyarakat = new JComboBox<>();
        pilihanBantuan = new JComboBox<>();
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtKeterangan = new JTextField();
        pilihanStatus = new JComboBox<>(new String[]{"Menunggu", "Diproses", "Diterima", "Ditolak", "Dibatalkan"});

        tambahBarisForm(panelForm, gbc, 0, "Masyarakat", pilihanMasyarakat);
        tambahBarisForm(panelForm, gbc, 1, "Jenis Bantuan", pilihanBantuan);
        tambahBarisForm(panelForm, gbc, 2, "Tanggal (YYYY-MM-DD)", txtTanggal);
        tambahBarisForm(panelForm, gbc, 3, "Keterangan", txtKeterangan);
        tambahBarisForm(panelForm, gbc, 4, "Status", pilihanStatus);

        JButton btnTambah = new JButton("Tambah Pengajuan");
        JButton btnUbahStatus = new JButton("Ubah Status");
        JButton btnBersihkan = new JButton("Bersihkan");

        btnTambah.addActionListener(e -> tambahPengajuan());
        btnUbahStatus.addActionListener(e -> ubahStatus());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnBersihkan);
        panelTombol.add(btnUbahStatus);
        panelTombol.add(btnTambah);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panelForm.add(panelTombol, gbc);

        add(panelForm, BorderLayout.SOUTH);
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, String label, JComponent komponen) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(komponen, gbc);
    }

    private void muatPilihan() {
        pilihanMasyarakat.removeAllItems();
        pilihanBantuan.removeAllItems();

        List<Masyarakat> daftarMasyarakat = service.getMasyarakatService().getSemua();
        for (Masyarakat masyarakat : daftarMasyarakat) {
            pilihanMasyarakat.addItem(new Pilihan(masyarakat.getId(), masyarakat.getNama()));
        }

        List<Bantuan> daftarBantuan = service.getBantuanService().getSemua();
        for (Bantuan bantuan : daftarBantuan) {
            if (bantuan.isAktif()) {
                pilihanBantuan.addItem(new Pilihan(bantuan.getId(), bantuan.getNama()));
            }
        }
    }

    private void muatTabel() {
        modelTabel.setRowCount(0);
        for (Pengajuan pengajuan : service.getSemua()) {
            modelTabel.addRow(new Object[]{
                    pengajuan.getId(),
                    namaMasyarakat(pengajuan.getIdMasyarakat()),
                    namaBantuan(pengajuan.getIdBantuan()),
                    pengajuan.getTanggal(),
                    pengajuan.getKeterangan(),
                    pengajuan.getStatus()
            });
        }
    }

    private String namaMasyarakat(String id) {
        return service.getMasyarakatService().getSemua().stream()
                .filter(m -> m.getId().equals(id))
                .map(Masyarakat::getNama)
                .findFirst()
                .orElse("Data tidak ditemukan");
    }

    private String namaBantuan(String id) {
        return service.getBantuanService().getSemua().stream()
                .filter(b -> b.getId().equals(id))
                .map(Bantuan::getNama)
                .findFirst()
                .orElse("Data tidak ditemukan");
    }

    private void tambahPengajuan() {
        Pilihan masyarakat = (Pilihan) pilihanMasyarakat.getSelectedItem();
        Pilihan bantuan = (Pilihan) pilihanBantuan.getSelectedItem();

        if (masyarakat == null || bantuan == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pastikan data masyarakat dan jenis bantuan sudah tersedia.",
                    "Data Belum Lengkap",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            LocalDate.parse(txtTanggal.getText().trim());
            Pengajuan pengajuan = new Pengajuan(
                    "",
                    masyarakat.id,
                    bantuan.id,
                    txtTanggal.getText().trim(),
                    txtKeterangan.getText().trim(),
                    "Menunggu"
            );

            service.tambah(pengajuan);
            JOptionPane.showMessageDialog(this, "Pengajuan berhasil ditambahkan.");
            bersihkanForm();
            muatTabel();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus YYYY-MM-DD. Contoh: 2026-12-02",
                    "Tanggal Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Pengajuan Tidak Dapat Disimpan",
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

    private void ubahStatus() {
        int selected = tabel.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pengajuan pada tabel terlebih dahulu.");
            return;
        }

        int baris = tabel.convertRowIndexToModel(selected);
        String id = modelTabel.getValueAt(baris, 0).toString();
        String status = (String) pilihanStatus.getSelectedItem();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Ubah status pengajuan menjadi " + status + "?",
                "Konfirmasi Perubahan",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.ubahStatus(id, status);
            muatTabel();
            JOptionPane.showMessageDialog(this, "Status pengajuan berhasil diperbarui.");
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Mengubah Status",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cariData() {
        String kataKunci = txtCari.getText().trim().toLowerCase();
        modelTabel.setRowCount(0);

        for (Pengajuan pengajuan : service.getSemua()) {
            String nama = namaMasyarakat(pengajuan.getIdMasyarakat());
            String bantuan = namaBantuan(pengajuan.getIdBantuan());
            String status = pengajuan.getStatus();

            if (nama.toLowerCase().contains(kataKunci)
                    || bantuan.toLowerCase().contains(kataKunci)
                    || status.toLowerCase().contains(kataKunci)) {
                modelTabel.addRow(new Object[]{
                        pengajuan.getId(),
                        nama,
                        bantuan,
                        pengajuan.getTanggal(),
                        pengajuan.getKeterangan(),
                        status
                });
            }
        }
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        txtTanggal.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
        pilihanStatus.setSelectedItem("Menunggu");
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