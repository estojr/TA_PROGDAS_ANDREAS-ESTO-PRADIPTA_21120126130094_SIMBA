package simba.gui;

import simba.model.Aktivitas;
import simba.service.RiwayatService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class RiwayatPanel extends JPanel {
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    private final DefaultTableModel modelTabel;
    private final JTable tabel;
    private final JLabel jumlahLabel;
    private final JLabel terbaruLabel;
    private final JTextField pencarianField;
    private final JTextField tanggalAwalField;
    private final JTextField tanggalAkhirField;
    private final JLabel hasilLabel;

    public RiwayatPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        JLabel judul = new JLabel("Riwayat Aktivitas");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel deskripsi = new JLabel("Catatan aktivitas pengguna dalam aplikasi SIMBA.");
        deskripsi.setForeground(Color.GRAY);

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 0, 5));
        panelJudul.setOpaque(false);
        panelJudul.add(judul);
        panelJudul.add(deskripsi);

        jumlahLabel = new JLabel("0");
        terbaruLabel = new JLabel("-");

        JPanel panelRingkasan = new JPanel(new GridLayout(1, 2, 15, 0));
        panelRingkasan.setOpaque(false);
        panelRingkasan.add(buatKartu("Total Aktivitas", jumlahLabel));
        panelRingkasan.add(buatKartu("Aktivitas Terbaru", terbaruLabel));

        JPanel panelAtas = new JPanel(new BorderLayout(0, 15));
        panelAtas.setOpaque(false);
        panelAtas.add(panelJudul, BorderLayout.NORTH);
        panelAtas.add(panelRingkasan, BorderLayout.SOUTH);

        pencarianField = new JTextField(18);
        tanggalAwalField = new JTextField(10);
        tanggalAkhirField = new JTextField(10);
        hasilLabel = new JLabel("Menampilkan seluruh aktivitas");

        JButton cariButton = new JButton("Cari");
        JButton resetButton = new JButton("Reset");

        JPanel panelPencarian = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelPencarian.setOpaque(false);
        panelPencarian.add(new JLabel("Kata kunci:"));
        panelPencarian.add(pencarianField);
        panelPencarian.add(new JLabel("Dari (YYYY-MM-DD):"));
        panelPencarian.add(tanggalAwalField);
        panelPencarian.add(new JLabel("Sampai:"));
        panelPencarian.add(tanggalAkhirField);
        panelPencarian.add(cariButton);
        panelPencarian.add(resetButton);

        String[] kolom = {"No", "Waktu", "Pengguna", "Aktivitas", "Detail"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(modelTabel);
        tabel.setRowHeight(30);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

        JButton muatButton = new JButton("Muat Ulang");
        JButton hapusButton = new JButton("Hapus Semua Riwayat");

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.setOpaque(false);
        panelTombol.add(muatButton);
        panelTombol.add(hapusButton);

        JPanel panelKonten = new JPanel(new BorderLayout(0, 10));
        panelKonten.setOpaque(false);
        panelKonten.add(panelPencarian, BorderLayout.NORTH);
        panelKonten.add(scrollPane, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setOpaque(false);
        panelBawah.add(hasilLabel, BorderLayout.WEST);
        panelBawah.add(panelTombol, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);
        add(panelKonten, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        muatButton.addActionListener(e -> resetPencarian());
        resetButton.addActionListener(e -> resetPencarian());
        hapusButton.addActionListener(e -> hapusRiwayat());
        cariButton.addActionListener(e -> cariData());

        muatData();
    }

    private void resetPencarian() {
        pencarianField.setText("");
        tanggalAwalField.setText("");
        tanggalAkhirField.setText("");
        muatData();
    }

    private JPanel buatKartu(String judul, JLabel angka) {
        JPanel kartu = new JPanel(new BorderLayout(5, 10));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 235)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel labelJudul = new JLabel(judul);
        labelJudul.setForeground(Color.GRAY);

        angka.setFont(new Font("SansSerif", Font.BOLD, 20));
        angka.setForeground(new Color(35, 91, 150));

        kartu.add(labelJudul, BorderLayout.NORTH);
        kartu.add(angka, BorderLayout.CENTER);
        return kartu;
    }

    private void muatData() {
        List<Aktivitas> daftar = riwayatService.getSemua();
        tampilkanData(daftar);

        jumlahLabel.setText(String.valueOf(riwayatService.getJumlahAktivitas()));
        hasilLabel.setText("Menampilkan seluruh aktivitas: " + daftar.size());

        Aktivitas terbaru = riwayatService.lihatAktivitasTerbaru();
        terbaruLabel.setText(terbaru == null ? "-" : terbaru.getAksi());
    }

    private void cariData() {
        try {
            String kataKunci = pencarianField.getText().trim();
            String awal = tanggalAwalField.getText().trim();
            String akhir = tanggalAkhirField.getText().trim();

            LocalDate tanggalMulai = awal.isEmpty() ? null : LocalDate.parse(awal);
            LocalDate tanggalSelesai = akhir.isEmpty() ? null : LocalDate.parse(akhir);

            List<Aktivitas> daftar = (tanggalMulai != null || tanggalSelesai != null)
                    ? riwayatService.filterTanggal(tanggalMulai, tanggalSelesai)
                    : riwayatService.getSemua();

            if (!kataKunci.isEmpty()) {
                String keyword = kataKunci.toLowerCase();
                daftar.removeIf(a ->
                        !a.getPengguna().toLowerCase().contains(keyword)
                                && !a.getAksi().toLowerCase().contains(keyword)
                                && !a.getDetail().toLowerCase().contains(keyword)
                );
            }

            tampilkanData(daftar);
            hasilLabel.setText("Hasil pencarian: " + daftar.size() + " aktivitas");
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus YYYY-MM-DD.\nContoh: 2026-12-02",
                    "Format Tanggal Salah",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void tampilkanData(List<Aktivitas> daftar) {
        modelTabel.setRowCount(0);
        int nomor = 1;
        for (Aktivitas aktivitas : daftar) {
            modelTabel.addRow(new Object[]{
                    nomor++,
                    aktivitas.getWaktu(),
                    aktivitas.getPengguna(),
                    aktivitas.getAksi(),
                    aktivitas.getDetail()
            });
        }
    }

    private void hapusRiwayat() {
        if (riwayatService.isKosong()) {
            JOptionPane.showMessageDialog(this, "Riwayat masih kosong.");
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus seluruh riwayat aktivitas?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            try {
                riwayatService.hapusSemua();
                muatData();
                JOptionPane.showMessageDialog(this, "Seluruh riwayat berhasil dihapus.");
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menghapus riwayat: " + e.getMessage(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
