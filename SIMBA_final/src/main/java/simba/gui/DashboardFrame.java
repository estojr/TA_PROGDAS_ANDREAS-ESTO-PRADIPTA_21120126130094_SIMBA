package simba.gui;
import simba.service.RiwayatService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final JPanel konten = new JPanel(new BorderLayout());
    private final JLabel judulHalaman = new JLabel("Dashboard");
    private final List<JButton> tombolMenu = new ArrayList<>();

    public DashboardFrame() {
        setTitle("SIMBA");
        setSize(1200, 760);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout());

        add(buatSidebar(), BorderLayout.WEST);
        add(buatAreaUtama(), BorderLayout.CENTER);

        tampilkanHalaman("Dashboard");
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JPanel identitas = new JPanel(new BorderLayout(10, 5));
        identitas.setOpaque(false);
        identitas.setBorder(new EmptyBorder(5, 5, 25, 5));

        JLabel logo = new JLabel("S");
        logo.setOpaque(true);
        logo.setBackground(Theme.PRIMARY);
        logo.setForeground(Theme.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(48, 48));

        JLabel namaAplikasi = new JLabel("<html><b>SIMBA</b><br><font size='2'>Administration System</font></html>");
        namaAplikasi.setForeground(Theme.WHITE);
        namaAplikasi.setFont(new Font("SansSerif", Font.PLAIN, 15));

        identitas.add(logo, BorderLayout.WEST);
        identitas.add(namaAplikasi, BorderLayout.CENTER);
        sidebar.add(identitas, BorderLayout.NORTH);

        String[] menu = {
                "Dashboard",
                "Data Masyarakat",
                "Jenis Bantuan",
                "Pengajuan Bantuan",
                "Antrean Pengajuan",
                "Seleksi Penerima",
                "Penyaluran Bantuan",
                "Laporan",
                "Riwayat Aktivitas"
        };

        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setOpaque(false);

        JLabel labelMenu = new JLabel("MENU UTAMA");
        labelMenu.setForeground(new Color(148, 163, 184));
        labelMenu.setFont(new Font("SansSerif", Font.BOLD, 11));
        labelMenu.setBorder(new EmptyBorder(5, 10, 12, 5));
        panelMenu.add(labelMenu);

        for (String namaMenu : menu) {
            JButton tombol = new JButton(namaMenu);
            tombol.setFont(Theme.FONT_REGULAR);
            tombol.setForeground(new Color(203, 213, 225));
            tombol.setBackground(Theme.SIDEBAR);
            tombol.setHorizontalAlignment(SwingConstants.LEFT);
            tombol.setFocusPainted(false);
            tombol.setBorderPainted(false);
            tombol.setOpaque(true);
            tombol.setBorder(new EmptyBorder(13, 15, 13, 10));
            tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
            tombol.addActionListener(e -> tampilkanHalaman(namaMenu));

            tombolMenu.add(tombol);
            panelMenu.add(tombol);
            panelMenu.add(Box.createVerticalStrut(5));
        }

        sidebar.add(panelMenu, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel();
        panelBawah.setLayout(new BoxLayout(panelBawah, BoxLayout.Y_AXIS));
        panelBawah.setOpaque(false);

        JButton tombolLogout = new JButton("Logout");
        tombolLogout.setFont(Theme.FONT_MEDIUM);
        tombolLogout.setForeground(Theme.WHITE);
        tombolLogout.setBackground(Theme.DANGER);
        tombolLogout.setHorizontalAlignment(SwingConstants.LEFT);
        tombolLogout.setFocusPainted(false);
        tombolLogout.setBorderPainted(false);
        tombolLogout.setOpaque(true);
        tombolLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombolLogout.setBorder(new EmptyBorder(12, 15, 12, 10));
        tombolLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tombolLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolLogout.addActionListener(e -> prosesLogout());

        JLabel footer = new JLabel(
                "<html>SIMBA v1.0<br><font color='#94A3B8'>Prototype Administrasi</font></html>"
        );
        footer.setForeground(Theme.WHITE);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(16, 5, 0, 5));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelBawah.add(tombolLogout);
        panelBawah.add(footer);
        sidebar.add(panelBawah, BorderLayout.SOUTH);

        return sidebar;
    }

    private void prosesLogout() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari aplikasi?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        RiwayatService.getInstance().catat("Logout", "Pengguna keluar dari aplikasi.");
        dispose();
        new LoginFrame().setVisible(true);
    }

    private JPanel buatAreaUtama() {
        JPanel areaUtama = new JPanel(new BorderLayout());
        areaUtama.setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(18, 25, 18, 25)
        ));

        judulHalaman.setFont(Theme.FONT_SUBTITLE);
        judulHalaman.setForeground(Theme.TEXT);

        JLabel informasi = new JLabel("Administrator");
        informasi.setFont(Theme.FONT_REGULAR);
        informasi.setForeground(Theme.TEXT_SECONDARY);

        header.add(judulHalaman, BorderLayout.WEST);
        header.add(informasi, BorderLayout.EAST);

        konten.setBackground(Theme.BACKGROUND);
        konten.setBorder(new EmptyBorder(25, 30, 25, 30));

        areaUtama.add(header, BorderLayout.NORTH);
        areaUtama.add(konten, BorderLayout.CENTER);
        return areaUtama;
    }

    private JPanel buatDashboard() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JPanel bagianAtas = new JPanel();
        bagianAtas.setLayout(new BoxLayout(bagianAtas, BoxLayout.Y_AXIS));
        bagianAtas.setOpaque(false);

        JLabel judul = new JLabel("Selamat Datang di SIMBA");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);

        JLabel deskripsi = new JLabel("Sistem Manajemen Bantuan Masyarakat");
        deskripsi.setFont(Theme.FONT_REGULAR);
        deskripsi.setForeground(Theme.TEXT_SECONDARY);

        bagianAtas.add(judul);
        bagianAtas.add(Box.createVerticalStrut(8));
        bagianAtas.add(deskripsi);

        JPanel informasi = new JPanel();
        informasi.setLayout(new BoxLayout(informasi, BoxLayout.Y_AXIS));
        informasi.setBackground(Theme.WHITE);
        informasi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel judulFungsi = new JLabel("Fungsi Aplikasi");
        judulFungsi.setFont(Theme.FONT_SUBTITLE);
        judulFungsi.setForeground(Theme.TEXT);
        judulFungsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea deskripsiFungsi = buatTeksInfo(
                "SIMBA digunakan untuk mengelola data masyarakat, jenis bantuan, "
                        + "pengajuan, antrean, seleksi penerima, penyaluran, dan laporan bantuan.",
                60
        );

        JLabel judulAlur = new JLabel("Alur Penggunaan");
        judulAlur.setFont(Theme.FONT_SUBTITLE);
        judulAlur.setForeground(Theme.TEXT);
        judulAlur.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea deskripsiAlur = buatTeksInfo(
                "1. Kelola data masyarakat dan jenis bantuan.\n"
                        + "2. Buat pengajuan bantuan.\n"
                        + "3. Proses antrean pengajuan.\n"
                        + "4. Jalankan seleksi dan tinjau hasilnya.\n"
                        + "5. Kelola penyaluran bantuan.\n"
                        + "6. Lihat laporan dan riwayat aktivitas.",
                150
        );

        informasi.add(judulFungsi);
        informasi.add(Box.createVerticalStrut(10));
        informasi.add(deskripsiFungsi);
        informasi.add(Box.createVerticalStrut(25));
        informasi.add(judulAlur);
        informasi.add(Box.createVerticalStrut(10));
        informasi.add(deskripsiAlur);

        JLabel catatan = new JLabel("SIMBA v1.0 | Gunakan data fiktif untuk pengujian.");
        catatan.setFont(new Font("SansSerif", Font.ITALIC, 12));
        catatan.setForeground(Theme.TEXT_SECONDARY);

        panel.add(bagianAtas, BorderLayout.NORTH);
        panel.add(informasi, BorderLayout.CENTER);
        panel.add(catatan, BorderLayout.SOUTH);
        return panel;
    }

    private JTextArea buatTeksInfo(String teks, int maxTinggi) {
        JTextArea area = new JTextArea(teks);
        area.setFont(Theme.FONT_REGULAR);
        area.setForeground(Theme.TEXT_SECONDARY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFocusable(false);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, maxTinggi));
        return area;
    }

    private void tampilkanHalaman(String menu) {
        konten.removeAll();
        judulHalaman.setText(menu);

        for (JButton tombol : tombolMenu) {
            if (tombol.getText().equals(menu)) {
                tombol.setBackground(Theme.PRIMARY);
                tombol.setForeground(Theme.WHITE);
            } else {
                tombol.setBackground(Theme.SIDEBAR);
                tombol.setForeground(new Color(203, 213, 225));
            }
        }

        switch (menu) {
            case "Dashboard":
                konten.add(buatDashboard(), BorderLayout.CENTER);
                break;
            case "Data Masyarakat":
                konten.add(new MasyarakatPanel(), BorderLayout.CENTER);
                break;
            case "Jenis Bantuan":
                konten.add(new BantuanPanel(), BorderLayout.CENTER);
                break;
            case "Pengajuan Bantuan":
                konten.add(new PengajuanPanel(), BorderLayout.CENTER);
                break;
            case "Antrean Pengajuan":
                konten.add(new AntreanPanel(), BorderLayout.CENTER);
                break;
            case "Seleksi Penerima":
                konten.add(new SeleksiPanel(), BorderLayout.CENTER);
                break;
            case "Penyaluran Bantuan":
                konten.add(new PenyaluranPanel(), BorderLayout.CENTER);
                break;
            case "Laporan":
                konten.add(new LaporanPanel(), BorderLayout.CENTER);
                break;
            case "Riwayat Aktivitas":
                konten.add(new RiwayatPanel(), BorderLayout.CENTER);
                break;
            default:
                JLabel label = new JLabel(menu + " - Modul sedang dikembangkan", SwingConstants.CENTER);
                label.setFont(Theme.FONT_TITLE);
                label.setForeground(Theme.TEXT);
                konten.add(label, BorderLayout.CENTER);
                break;
        }

        konten.revalidate();
        konten.repaint();
    }
}
