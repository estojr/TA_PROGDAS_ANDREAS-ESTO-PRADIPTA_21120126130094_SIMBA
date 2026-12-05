package simba.gui;

import simba.model.Masyarakat;
import simba.service.MasyarakatService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class MasyarakatPanel extends JPanel {
    private final MasyarakatService service = new MasyarakatService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama", "Identitas Demo", "Alamat", "Pekerjaan", "Penghasilan (Rp)", "Tanggungan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);
    private final JTextField pencarian = new JTextField(18);
    private final JTextField nama = new JTextField();
    private final JTextField nik = new JTextField();
    private final JTextField alamat = new JTextField();
    private final JTextField pekerjaan = new JTextField();
    private final JTextField penghasilan = new JTextField();
    private final JTextField tanggungan = new JTextField();
    private String idTerpilih = null;

    public MasyarakatPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel("Manajemen Data Masyarakat");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel bagianAtas = new JPanel(new BorderLayout(8, 8));
        bagianAtas.add(judul, BorderLayout.NORTH);

        JPanel pencarianPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarianPanel.add(new JLabel("Cari nama / ID / identitas demo:"));
        pencarianPanel.add(pencarian);
        JButton cari = new JButton("Cari");
        JButton semua = new JButton("Tampilkan Semua");
        pencarianPanel.add(cari);
        pencarianPanel.add(semua);
        bagianAtas.add(pencarianPanel, BorderLayout.SOUTH);
        add(bagianAtas, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.setRowHeight(25);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Form Data Masyarakat"));
        tambahField(form, "Nama", nama);
        tambahField(form, "Identitas demo (angka fiktif)", nik);
        tambahField(form, "Alamat", alamat);
        tambahField(form, "Pekerjaan", pekerjaan);
        tambahField(form, "Penghasilan per bulan", penghasilan);
        tambahField(form, "Jumlah tanggungan", tanggungan);

        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JButton bersihkan = new JButton("Bersihkan Form");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        tombol.add(bersihkan);

        JPanel bagianBawah = new JPanel(new BorderLayout());
        bagianBawah.add(form, BorderLayout.CENTER);
        bagianBawah.add(tombol, BorderLayout.SOUTH);
        add(bagianBawah, BorderLayout.SOUTH);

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
                isiFormDariTabel();
            }
        });

        muatTabel("");
    }

    private void tambahField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void muatTabel(String kataKunci) {
        model.setRowCount(0);
        for (Masyarakat m : service.cari(kataKunci)) {
            model.addRow(new Object[]{
                    m.getId(), m.getNama(), m.getNik(), m.getAlamat(), m.getPekerjaan(),
                    formatRupiah(m.getPenghasilan()), m.getJumlahTanggungan()
            });
        }
    }

    private String formatRupiah(long nilai) {
        return NumberFormat.getNumberInstance(Locale.of("id", "ID")).format(nilai);
    }

    private void tambahData() {
        try {
            service.tambah(
                    nama.getText(), nik.getText(), alamat.getText(), pekerjaan.getText(),
                    Long.parseLong(penghasilan.getText().trim()),
                    Integer.parseInt(tanggungan.getText().trim())
            );
            muatTabel(pencarian.getText());
            bersihkanForm();
            tampilkanPesan("Data berhasil ditambahkan.");
        } catch (NumberFormatException e) {
            tampilkanPesan("Penghasilan dan tanggungan harus berupa angka.");
        } catch (IllegalArgumentException e) {
            tampilkanPesan(e.getMessage());
        }
    }

    private void ubahData() {
        if (idTerpilih == null) {
            tampilkanPesan("Pilih data pada tabel terlebih dahulu.");
            return;
        }

        try {
            service.ubah(
                    idTerpilih, nama.getText(), nik.getText(), alamat.getText(), pekerjaan.getText(),
                    Long.parseLong(penghasilan.getText().trim()),
                    Integer.parseInt(tanggungan.getText().trim())
            );
            muatTabel(pencarian.getText());
            bersihkanForm();
            tampilkanPesan("Data berhasil diperbarui.");
        } catch (NumberFormatException e) {
            tampilkanPesan("Penghasilan dan tanggungan harus berupa angka.");
        } catch (IllegalArgumentException e) {
            tampilkanPesan(e.getMessage());
        }
    }

    private void hapusData() {
        if (idTerpilih == null) {
            tampilkanPesan("Pilih data yang ingin dihapus.");
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this, "Yakin ingin menghapus data terpilih?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {
            try {
                service.hapus(idTerpilih);
                muatTabel(pencarian.getText());
                bersihkanForm();
                tampilkanPesan("Data berhasil dihapus.");
            } catch (IllegalArgumentException e) {
                tampilkanPesan(e.getMessage());
            }
        }
    }

    private void isiFormDariTabel() {
        int barisTampilan = tabel.getSelectedRow();
        if (barisTampilan < 0) return;
        int barisModel = tabel.convertRowIndexToModel(barisTampilan);

        idTerpilih = model.getValueAt(barisModel, 0).toString();
        nama.setText(model.getValueAt(barisModel, 1).toString());
        nik.setText(model.getValueAt(barisModel, 2).toString());
        alamat.setText(model.getValueAt(barisModel, 3).toString());
        pekerjaan.setText(model.getValueAt(barisModel, 4).toString());
        penghasilan.setText(model.getValueAt(barisModel, 5).toString().replace(".", "").replace(",", ""));
        tanggungan.setText(model.getValueAt(barisModel, 6).toString());
    }

    private void bersihkanForm() {
        idTerpilih = null;
        tabel.clearSelection();
        nama.setText("");
        nik.setText("");
        alamat.setText("");
        pekerjaan.setText("");
        penghasilan.setText("");
        tanggungan.setText("");
    }

    private void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }
}
