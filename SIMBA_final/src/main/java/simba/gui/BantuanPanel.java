package simba.gui;

import simba.model.Bantuan;
import simba.service.BantuanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class BantuanPanel extends JPanel {
    private final BantuanService service = new BantuanService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Bantuan", "Deskripsi", "Bentuk", "Nominal", "Periode", "Kuota", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);
    private final JTextField nama = new JTextField();
    private final JTextField deskripsi = new JTextField();
    private final JComboBox<String> bentuk = new JComboBox<>(new String[]{"Tunai", "Barang", "Pendidikan", "Pangan"});
    private final JTextField nominal = new JTextField();
    private final JTextField periode = new JTextField();
    private final JTextField kuota = new JTextField();
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Aktif", "Tidak Aktif"});
    private final JTextField pencarian = new JTextField(18);
    private String idTerpilih = null;

    public BantuanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel("Manajemen Jenis Bantuan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(judul, BorderLayout.NORTH);

        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cariPanel.add(new JLabel("Cari bantuan:"));
        cariPanel.add(pencarian);
        JButton cari = new JButton("Cari");
        JButton semua = new JButton("Tampilkan Semua");
        cariPanel.add(cari);
        cariPanel.add(semua);
        atas.add(cariPanel, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        tabel.setRowHeight(25);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Form Jenis Bantuan"));
        tambahField(form, "Nama Bantuan", nama);
        tambahField(form, "Deskripsi", deskripsi);
        tambahField(form, "Bentuk Bantuan", bentuk);
        tambahField(form, "Nominal (Rp)", nominal);
        tambahField(form, "Periode", periode);
        tambahField(form, "Kuota", kuota);
        tambahField(form, "Status", status);

        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JButton bersihkan = new JButton("Bersihkan");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        tombol.add(bersihkan);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        cari.addActionListener(e -> muatTabel(pencarian.getText()));
        semua.addActionListener(e -> {
            pencarian.setText("");
            muatTabel("");
        });
        tambah.addActionListener(e -> tambahData());
        ubah.addActionListener(e -> ubahData());
        hapus.addActionListener(e -> hapusData());
        bersihkan.addActionListener(e -> bersihkanForm());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                isiForm();
            }
        });

        muatTabel("");
    }

    private void tambahField(JPanel panel, String label, JComponent komponen) {
        panel.add(new JLabel(label));
        panel.add(komponen);
    }

    private void muatTabel(String keyword) {
        model.setRowCount(0);
        for (Bantuan b : service.cari(keyword)) {
            model.addRow(new Object[]{
                    b.getId(),
                    b.getNama(),
                    b.getDeskripsi(),
                    b.getBentuk(),
                    rupiah(b.getNominal()),
                    b.getPeriode(),
                    b.getKuota(),
                    b.isAktif() ? "Aktif" : "Tidak Aktif"
            });
        }
    }

    private String rupiah(long nilai) {
        return NumberFormat.getNumberInstance(Locale.of("id", "ID")).format(nilai);
    }

    private void tambahData() {
        try {
            service.tambah(
                    nama.getText(),
                    deskripsi.getText(),
                    bentuk.getSelectedItem().toString(),
                    Long.parseLong(nominal.getText().trim()),
                    periode.getText(),
                    Integer.parseInt(kuota.getText().trim()),
                    "Aktif".equals(status.getSelectedItem())
            );
            muatTabel(pencarian.getText());
            bersihkanForm();
            pesan("Jenis bantuan berhasil ditambahkan.");
        } catch (NumberFormatException e) {
            pesan("Nominal dan kuota harus berupa angka.");
        } catch (IllegalArgumentException e) {
            pesan(e.getMessage());
        }
    }

    private void ubahData() {
        if (idTerpilih == null) {
            pesan("Pilih data bantuan terlebih dahulu.");
            return;
        }

        try {
            service.ubah(
                    idTerpilih,
                    nama.getText(),
                    deskripsi.getText(),
                    bentuk.getSelectedItem().toString(),
                    Long.parseLong(nominal.getText().trim()),
                    periode.getText(),
                    Integer.parseInt(kuota.getText().trim()),
                    "Aktif".equals(status.getSelectedItem())
            );
            muatTabel(pencarian.getText());
            bersihkanForm();
            pesan("Data bantuan berhasil diperbarui.");
        } catch (NumberFormatException e) {
            pesan("Nominal dan kuota harus berupa angka.");
        } catch (IllegalArgumentException e) {
            pesan(e.getMessage());
        }
    }

    private void hapusData() {
        if (idTerpilih == null) {
            pesan("Pilih data bantuan terlebih dahulu.");
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this, "Yakin ingin menghapus bantuan ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            try {
                service.hapus(idTerpilih);
                muatTabel(pencarian.getText());
                bersihkanForm();
                pesan("Data bantuan berhasil dihapus.");
            } catch (IllegalArgumentException e) {
                pesan(e.getMessage());
            }
        }
    }

    private void isiForm() {
        int selected = tabel.getSelectedRow();
        if (selected < 0) return;
        int row = tabel.convertRowIndexToModel(selected);

        idTerpilih = model.getValueAt(row, 0).toString();
        nama.setText(model.getValueAt(row, 1).toString());
        deskripsi.setText(model.getValueAt(row, 2).toString());
        bentuk.setSelectedItem(model.getValueAt(row, 3).toString());
        nominal.setText(model.getValueAt(row, 4).toString().replace(".", "").replace(",", ""));
        periode.setText(model.getValueAt(row, 5).toString());
        kuota.setText(model.getValueAt(row, 6).toString());
        status.setSelectedItem(model.getValueAt(row, 7).toString());
    }

    private void bersihkanForm() {
        idTerpilih = null;
        tabel.clearSelection();
        nama.setText("");
        deskripsi.setText("");
        nominal.setText("");
        periode.setText("");
        kuota.setText("");
        bentuk.setSelectedIndex(0);
        status.setSelectedIndex(0);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}