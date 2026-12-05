package simba.gui;

import simba.service.LaporanService;
import simba.service.LaporanService.Laporan;
import simba.utils.CsvUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LaporanPanel extends JPanel {
    private final LaporanService laporanService = new LaporanService();
    private final NumberFormat formatAngka = NumberFormat.getNumberInstance(Locale.of("id", "ID"));

    private final JTextField tanggalAwalField;
    private final JTextField tanggalAkhirField;

    private final JLabel masyarakatLabel;
    private final JLabel bantuanLabel;
    private final JLabel pengajuanLabel;
    private final JLabel menungguLabel;
    private final JLabel diprosesLabel;
    private final JLabel diterimaLabel;
    private final JLabel ditolakLabel;
    private final JLabel seleksiLabel;
    private final JLabel rekomendasiLabel;
    private final JLabel sudahDisalurkanLabel;
    private final JLabel belumDisalurkanLabel;
    private final JLabel totalNominalLabel;

    private Laporan laporanTerakhir;

    public LaporanPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        JLabel judul = new JLabel("Laporan dan Rekapitulasi");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel deskripsi = new JLabel(
                "Ringkasan data masyarakat, bantuan, pengajuan, seleksi, dan penyaluran."
        );
        deskripsi.setForeground(Color.GRAY);

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 0, 5));
        panelJudul.setOpaque(false);
        panelJudul.add(judul);
        panelJudul.add(deskripsi);

        tanggalAwalField = new JTextField(10);
        tanggalAkhirField = new JTextField(10);

        JButton filterButton = new JButton("Tampilkan Laporan");
        JButton resetButton = new JButton("Reset Filter");

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFilter.setBackground(Color.WHITE);
        panelFilter.add(new JLabel("Dari tanggal (YYYY-MM-DD):"));
        panelFilter.add(tanggalAwalField);
        panelFilter.add(new JLabel("Sampai tanggal:"));
        panelFilter.add(tanggalAkhirField);
        panelFilter.add(filterButton);
        panelFilter.add(resetButton);

        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));
        panelAtas.setOpaque(false);
        panelAtas.add(panelJudul, BorderLayout.NORTH);
        panelAtas.add(panelFilter, BorderLayout.SOUTH);

        masyarakatLabel = buatLabelAngka();
        bantuanLabel = buatLabelAngka();
        pengajuanLabel = buatLabelAngka();
        menungguLabel = buatLabelAngka();
        diprosesLabel = buatLabelAngka();
        diterimaLabel = buatLabelAngka();
        ditolakLabel = buatLabelAngka();
        seleksiLabel = buatLabelAngka();
        rekomendasiLabel = buatLabelAngka();
        sudahDisalurkanLabel = buatLabelAngka();
        belumDisalurkanLabel = buatLabelAngka();
        totalNominalLabel = buatLabelAngka();

        JPanel panelKartu = new JPanel(new GridLayout(0, 3, 12, 12));
        panelKartu.setOpaque(false);

        tambahKartu(panelKartu, "Jumlah Masyarakat", masyarakatLabel);
        tambahKartu(panelKartu, "Jenis Bantuan", bantuanLabel);
        tambahKartu(panelKartu, "Total Pengajuan", pengajuanLabel);
        tambahKartu(panelKartu, "Status Menunggu", menungguLabel);
        tambahKartu(panelKartu, "Status Diproses", diprosesLabel);
        tambahKartu(panelKartu, "Status Diterima", diterimaLabel);
        tambahKartu(panelKartu, "Status Ditolak", ditolakLabel);
        tambahKartu(panelKartu, "Hasil Seleksi", seleksiLabel);
        tambahKartu(panelKartu, "Direkomendasikan Ditinjau", rekomendasiLabel);
        tambahKartu(panelKartu, "Sudah Disalurkan", sudahDisalurkanLabel);
        tambahKartu(panelKartu, "Belum Disalurkan / Gagal", belumDisalurkanLabel);
        tambahKartu(panelKartu, "Nominal Sudah Disalurkan", totalNominalLabel);

        JScrollPane scrollPane = new JScrollPane(panelKartu);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(245, 247, 250));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.setOpaque(false);

        JButton eksporCsvButton = new JButton("Ekspor CSV");
        JButton eksporTxtButton = new JButton("Ekspor TXT");
        panelTombol.add(eksporCsvButton);
        panelTombol.add(eksporTxtButton);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setOpaque(false);
        panelBawah.add(panelTombol, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        filterButton.addActionListener(e -> muatLaporan());
        resetButton.addActionListener(e -> {
            tanggalAwalField.setText("");
            tanggalAkhirField.setText("");
            muatLaporan();
        });
        eksporCsvButton.addActionListener(e -> ekspor("csv"));
        eksporTxtButton.addActionListener(e -> ekspor("txt"));

        muatLaporan();
    }

    private JLabel buatLabelAngka() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(new Color(35, 91, 150));
        return label;
    }

    private void tambahKartu(JPanel induk, String judul, JLabel angka) {
        JPanel kartu = new JPanel(new BorderLayout(5, 10));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 235)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel labelJudul = new JLabel(judul);
        labelJudul.setForeground(Color.DARK_GRAY);
        labelJudul.setFont(new Font("SansSerif", Font.PLAIN, 13));

        kartu.add(labelJudul, BorderLayout.NORTH);
        kartu.add(angka, BorderLayout.CENTER);
        induk.add(kartu);
    }

    private void muatLaporan() {
        try {
            LocalDate awal = bacaTanggal(tanggalAwalField.getText());
            LocalDate akhir = bacaTanggal(tanggalAkhirField.getText());

            if (awal != null && akhir != null && awal.isAfter(akhir)) {
                JOptionPane.showMessageDialog(this, "Tanggal awal tidak boleh melewati tanggal akhir.");
                return;
            }

            laporanTerakhir = laporanService.buatLaporan(awal, akhir);
            tampilkanLaporan(laporanTerakhir);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.\nContoh: 2026-12-02");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal membuat laporan: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private LocalDate bacaTanggal(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        return LocalDate.parse(teks.trim());
    }

    private void tampilkanLaporan(Laporan laporan) {
        masyarakatLabel.setText(String.valueOf(laporan.getJumlahMasyarakat()));
        bantuanLabel.setText(String.valueOf(laporan.getJumlahBantuan()));
        pengajuanLabel.setText(String.valueOf(laporan.getJumlahPengajuan()));
        menungguLabel.setText(String.valueOf(laporan.hitungStatusPengajuan("Menunggu")));
        diprosesLabel.setText(String.valueOf(laporan.hitungStatusPengajuan("Diproses")));
        diterimaLabel.setText(String.valueOf(laporan.hitungStatusPengajuan("Diterima")));
        ditolakLabel.setText(String.valueOf(laporan.hitungStatusPengajuan("Ditolak")));
        seleksiLabel.setText(String.valueOf(laporan.getJumlahSeleksi()));
        rekomendasiLabel.setText(String.valueOf(laporan.getJumlahDirekomendasikan()));
        sudahDisalurkanLabel.setText(String.valueOf(laporan.getJumlahSudahDisalurkan()));
        belumDisalurkanLabel.setText(String.valueOf(laporan.getJumlahBelumDisalurkan()));
        totalNominalLabel.setText("Rp " + formatAngka.format(laporan.getTotalNominalDisalurkan()));
    }

    private void ekspor(String jenis) {
        if (laporanTerakhir == null) {
            JOptionPane.showMessageDialog(this, "Belum ada laporan untuk diekspor.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan");
        chooser.setSelectedFile(new java.io.File("csv".equals(jenis) ? "laporan_simba.csv" : "laporan_simba.txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File file = chooser.getSelectedFile();
        try {
            String isi = "csv".equals(jenis) ? buatIsiCsv() : buatIsiTxt();
            Files.writeString(file.toPath(), isi, StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Laporan berhasil disimpan:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan laporan: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String buatIsiCsv() {
        List<String> baris = new ArrayList<>();
        baris.add("Kategori,Jumlah");
        tambahCsv(baris, "Jumlah Masyarakat", laporanTerakhir.getJumlahMasyarakat());
        tambahCsv(baris, "Jenis Bantuan", laporanTerakhir.getJumlahBantuan());
        tambahCsv(baris, "Total Pengajuan", laporanTerakhir.getJumlahPengajuan());
        tambahCsv(baris, "Menunggu", laporanTerakhir.hitungStatusPengajuan("Menunggu"));
        tambahCsv(baris, "Diproses", laporanTerakhir.hitungStatusPengajuan("Diproses"));
        tambahCsv(baris, "Diterima", laporanTerakhir.hitungStatusPengajuan("Diterima"));
        tambahCsv(baris, "Ditolak", laporanTerakhir.hitungStatusPengajuan("Ditolak"));
        tambahCsv(baris, "Hasil Seleksi", laporanTerakhir.getJumlahSeleksi());
        tambahCsv(baris, "Direkomendasikan untuk Ditinjau", laporanTerakhir.getJumlahDirekomendasikan());
        tambahCsv(baris, "Sudah Disalurkan", laporanTerakhir.getJumlahSudahDisalurkan());
        tambahCsv(baris, "Belum Disalurkan atau Gagal", laporanTerakhir.getJumlahBelumDisalurkan());
        tambahCsv(baris, "Nominal Sudah Disalurkan", laporanTerakhir.getTotalNominalDisalurkan());
        return String.join(System.lineSeparator(), baris);
    }

    private void tambahCsv(List<String> baris, String kategori, long jumlah) {
        baris.add(CsvUtil.encode(kategori) + "," + CsvUtil.encode(String.valueOf(jumlah)));
    }

    private String buatIsiTxt() {
        StringBuilder teks = new StringBuilder();
        teks.append("LAPORAN SIMBA\n");
        teks.append("==============================\n\n");
        teks.append("Jumlah Masyarakat: ").append(laporanTerakhir.getJumlahMasyarakat()).append("\n");
        teks.append("Jenis Bantuan: ").append(laporanTerakhir.getJumlahBantuan()).append("\n");
        teks.append("Total Pengajuan: ").append(laporanTerakhir.getJumlahPengajuan()).append("\n\n");

        teks.append("REKAP STATUS PENGAJUAN\n");
        teks.append("Menunggu: ").append(laporanTerakhir.hitungStatusPengajuan("Menunggu")).append("\n");
        teks.append("Diproses: ").append(laporanTerakhir.hitungStatusPengajuan("Diproses")).append("\n");
        teks.append("Diterima: ").append(laporanTerakhir.hitungStatusPengajuan("Diterima")).append("\n");
        teks.append("Ditolak: ").append(laporanTerakhir.hitungStatusPengajuan("Ditolak")).append("\n\n");

        teks.append("REKAP SELEKSI\n");
        teks.append("Jumlah Hasil Seleksi: ").append(laporanTerakhir.getJumlahSeleksi()).append("\n");
        teks.append("Direkomendasikan untuk Ditinjau: ").append(laporanTerakhir.getJumlahDirekomendasikan()).append("\n\n");

        teks.append("REKAP PENYALURAN\n");
        teks.append("Sudah Disalurkan: ").append(laporanTerakhir.getJumlahSudahDisalurkan()).append("\n");
        teks.append("Belum Disalurkan atau Gagal: ").append(laporanTerakhir.getJumlahBelumDisalurkan()).append("\n");
        teks.append("Total Nominal Disalurkan: Rp ")
                .append(formatAngka.format(laporanTerakhir.getTotalNominalDisalurkan()))
                .append("\n");

        teks.append("\nCatatan: Laporan ini merupakan rekapitulasi data dari aplikasi SIMBA.\n");
        return teks.toString();
    }
}
