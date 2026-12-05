package simba.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;

public class LoginFrame extends JFrame {
    private JTextField username;
    private JPasswordField password;

    public LoginFrame() {
        setTitle("SIMBA");
        setSize(850, 520);
        setMinimumSize(new Dimension(750, 450));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        add(buatPanelIdentitas());
        add(buatPanelLogin());
    }

    private JPanel buatPanelIdentitas() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.SIDEBAR);
        panel.setBorder(new EmptyBorder(30, 35, 30, 35));

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        URL lokasiGambar = getClass().getResource("/images/logo.jpg");
        JLabel labelGambar;
        if (lokasiGambar != null) {
            ImageIcon gambarAsli = new ImageIcon(lokasiGambar);
            Image gambarResize = gambarAsli.getImage().getScaledInstance(230, 230, Image.SCALE_SMOOTH);
            labelGambar = new JLabel(new ImageIcon(gambarResize));
        } else {
            labelGambar = new JLabel("SIMBA");
            labelGambar.setFont(new Font("SansSerif", Font.BOLD, 32));
            labelGambar.setForeground(Theme.WHITE);
        }
        labelGambar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nama = new JLabel("SIMBA");
        nama.setForeground(Theme.WHITE);
        nama.setFont(new Font("SansSerif", Font.BOLD, 32));
        nama.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel deskripsi = new JLabel("<html><center>Sistem Manajemen<br>Bantuan Masyarakat</center></html>");
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 14));
        deskripsi.setForeground(new Color(203, 213, 225));
        deskripsi.setAlignmentX(Component.CENTER_ALIGNMENT);
        deskripsi.setHorizontalAlignment(SwingConstants.CENTER);

        isi.add(labelGambar);
        isi.add(Box.createVerticalStrut(20));
        isi.add(nama);
        isi.add(Box.createVerticalStrut(8));
        isi.add(deskripsi);

        panel.add(isi);
        return panel;
    }

    private JPanel buatPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.WHITE);
        panel.setBorder(new EmptyBorder(35, 45, 35, 45));

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        JLabel judul = new JLabel("Selamat Datang");
        judul.setFont(Theme.FONT_TITLE);
        judul.setForeground(Theme.TEXT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel deskripsi = new JLabel("Silakan masuk menggunakan akun administrator.");
        deskripsi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        deskripsi.setForeground(Theme.TEXT_SECONDARY);
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelUsername = new JLabel("Username");
        aturLabel(labelUsername);
        username = new JTextField();
        aturInput(username);

        JLabel labelPassword = new JLabel("Password");
        aturLabel(labelPassword);
        password = new JPasswordField();
        aturInput(password);

        JButton tombolMasuk = new JButton("Masuk");
        tombolMasuk.setFont(Theme.FONT_MEDIUM);
        tombolMasuk.setBackground(Theme.PRIMARY);
        tombolMasuk.setForeground(Theme.WHITE);
        tombolMasuk.setFocusPainted(false);
        tombolMasuk.setBorderPainted(false);
        tombolMasuk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombolMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        tombolMasuk.setPreferredSize(new Dimension(300, 45));
        tombolMasuk.addActionListener(e -> prosesLogin());

        getRootPane().setDefaultButton(tombolMasuk);

        JLabel akunDemo = new JLabel(
                "<html><b>Akun Demo</b><br>Username: admin<br>Password: simba123</html>"
        );
        akunDemo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        akunDemo.setForeground(Theme.TEXT_SECONDARY);
        akunDemo.setAlignmentX(Component.LEFT_ALIGNMENT);

        isi.add(judul);
        isi.add(Box.createVerticalStrut(8));
        isi.add(deskripsi);
        isi.add(Box.createVerticalStrut(35));
        isi.add(labelUsername);
        isi.add(Box.createVerticalStrut(8));
        isi.add(username);
        isi.add(Box.createVerticalStrut(20));
        isi.add(labelPassword);
        isi.add(Box.createVerticalStrut(8));
        isi.add(password);
        isi.add(Box.createVerticalStrut(25));
        isi.add(tombolMasuk);
        isi.add(Box.createVerticalStrut(25));
        isi.add(akunDemo);

        panel.add(isi);
        return panel;
    }

    private void aturLabel(JLabel label) {
        label.setFont(Theme.FONT_MEDIUM);
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void aturInput(JTextField input) {
        input.setFont(Theme.FONT_REGULAR);
        input.setForeground(Theme.TEXT);
        input.setBackground(Theme.BACKGROUND);
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(10, 12, 10, 12)
        ));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void prosesLogin() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());

        if ("admin".equals(user) && "simba123".equals(pass)) {
            dispose();
            new DashboardFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
            password.setText("");
            password.requestFocus();
        }
    }
}
