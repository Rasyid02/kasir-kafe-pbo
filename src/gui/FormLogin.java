package gui;

import exception.InputTidakValidException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import model.Kasir;

public class FormLogin extends JFrame {
    private static final String NAMA_KAFE = "Veteran Java";
    private static final String SUB_BRAND = "Sistem Kasir";

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private TemaUI.ModernButton btnLogin;
    private char defaultEchoChar;

    public FormLogin() {
        setTitle(NAMA_KAFE + " — Masuk Kasir");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaUI.BG_CARD);

        root.add(buatPanelBrand(), BorderLayout.WEST);
        root.add(buatPanelForm(), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buatPanelBrand() {
        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(280, 0));
        left.setBackground(TemaUI.SIDEBAR_BG);
        left.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, TemaUI.SIDEBAR_BORDER),
                new EmptyBorder(34, 28, 28, 28)));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        // Monogram + Nama Brand
        JPanel brandRow = new JPanel(new BorderLayout(12, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel monogram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TemaUI.PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10f, 10f));
                g2.setColor(Color.WHITE);
                g2.setFont(TemaUI.font(Font.BOLD, 15));
                FontMetrics fm = g2.getFontMetrics();
                String inisial = "VJ";
                int x = (getWidth() - fm.stringWidth(inisial)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(inisial, x, y);
                g2.dispose();
            }
        };
        monogram.setOpaque(false);
        monogram.setPreferredSize(new Dimension(40, 40));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel(NAMA_KAFE);
        lblBrand.setFont(TemaUI.font(Font.BOLD, 17));
        lblBrand.setForeground(TemaUI.SIDEBAR_TEXT);

        JLabel lblSubBrand = new JLabel(SUB_BRAND);
        lblSubBrand.setFont(TemaUI.font(Font.PLAIN, 12));
        lblSubBrand.setForeground(TemaUI.SIDEBAR_MUTED);

        brandText.add(lblBrand);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(lblSubBrand);

        brandRow.add(monogram, BorderLayout.WEST);
        brandRow.add(brandText, BorderLayout.CENTER);

        top.add(brandRow);
        top.add(Box.createVerticalStrut(24));

        JPanel divider = new JPanel();
        divider.setBackground(TemaUI.SIDEBAR_BORDER);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(0, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(divider);
        top.add(Box.createVerticalStrut(22));

        JLabel lblTagline = new JLabel(
                "<html><div style='width:195px; line-height:1.45;'>"
                        + "Kelola transaksi kasir,<br>menu kafe, dan riwayat<br>penjualan dalam satu tempat."
                        + "</div></html>");
        lblTagline.setFont(TemaUI.font(Font.PLAIN, 13));
        lblTagline.setForeground(new Color(205, 197, 188));
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(lblTagline);

        // Status Box di Bawah
        TemaUI.RoundedPanel statusBox = new TemaUI.RoundedPanel(8, TemaUI.SIDEBAR_SURFACE, TemaUI.SIDEBAR_BORDER);
        statusBox.setLayout(new BorderLayout(10, 0));
        statusBox.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel dotPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(74, 173, 128));
                g2.fillOval(0, (getHeight() - 8) / 2, 8, 8);
                g2.dispose();
            }
        };
        dotPanel.setOpaque(false);
        dotPanel.setPreferredSize(new Dimension(10, 16));

        JPanel statusText = new JPanel();
        statusText.setOpaque(false);
        statusText.setLayout(new BoxLayout(statusText, BoxLayout.Y_AXIS));

        JLabel lblStatusTitle = new JLabel("Terminal Kasir Siap");
        lblStatusTitle.setFont(TemaUI.font(Font.BOLD, 12));
        lblStatusTitle.setForeground(TemaUI.SIDEBAR_TEXT);

        JLabel lblStatusSub = new JLabel("Masuk untuk memulai shift");
        lblStatusSub.setFont(TemaUI.font(Font.PLAIN, 11));
        lblStatusSub.setForeground(TemaUI.SIDEBAR_MUTED);

        statusText.add(lblStatusTitle);
        statusText.add(Box.createVerticalStrut(2));
        statusText.add(lblStatusSub);

        statusBox.add(dotPanel, BorderLayout.WEST);
        statusBox.add(statusText, BorderLayout.CENTER);

        left.add(top, BorderLayout.NORTH);
        left.add(statusBox, BorderLayout.SOUTH);
        return left;
    }

    private JPanel buatPanelForm() {
        JPanel right = new JPanel(new BorderLayout(0, 20));
        right.setBackground(TemaUI.BG_CARD);
        right.setBorder(new EmptyBorder(34, 42, 28, 42));

        // Header Form
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel lblJudul = TemaUI.buatJudulHalaman("Masuk Sesi Kasir");
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = TemaUI.buatSubjudul("Gunakan username dan password petugas Anda");
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(lblJudul);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        right.add(header, BorderLayout.NORTH);

        // Input Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(TemaUI.buatLabelForm("Username"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        txtUsername = TemaUI.buatTextField(20);
        txtUsername.setPreferredSize(new Dimension(0, 38));
        formPanel.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(TemaUI.buatLabelForm("Password"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        txtPassword = TemaUI.buatPasswordField(20);
        txtPassword.setPreferredSize(new Dimension(0, 38));
        defaultEchoChar = txtPassword.getEchoChar();
        formPanel.add(txtPassword, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 18, 0);
        JCheckBox chkTampil = new JCheckBox("Tampilkan password");
        chkTampil.setOpaque(false);
        chkTampil.setFocusPainted(false);
        chkTampil.setFont(TemaUI.font(Font.PLAIN, 12));
        chkTampil.setForeground(TemaUI.TEXT_SECONDARY);
        chkTampil.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chkTampil.addActionListener(e ->
                txtPassword.setEchoChar(chkTampil.isSelected() ? (char) 0 : defaultEchoChar));

        JPanel chkWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chkWrap.setOpaque(false);
        chkWrap.add(chkTampil);
        formPanel.add(chkWrap, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        btnLogin = TemaUI.buatTombolPrimary("Masuk ke Dashboard");
        btnLogin.setFont(TemaUI.font(Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(0, 42));
        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);
        formPanel.add(btnLogin, gbc);

        right.add(formPanel, BorderLayout.CENTER);

        // Info Akun Uji
        TemaUI.RoundedPanel hintBox = new TemaUI.RoundedPanel(8, TemaUI.BG_SUBTLE, TemaUI.BORDER_LIGHT);
        hintBox.setLayout(new BoxLayout(hintBox, BoxLayout.Y_AXIS));
        hintBox.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel lblHintTitle = new JLabel("AKUN PETUGAS TERDAFTAR");
        lblHintTitle.setFont(TemaUI.font(Font.BOLD, 10));
        lblHintTitle.setForeground(TemaUI.TEXT_SECONDARY);
        lblHintTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHintBody = new JLabel("fauzi  •  dimitri  •  nofita  •  halwa    (pass: 1234)");
        lblHintBody.setFont(TemaUI.font(Font.PLAIN, 12));
        lblHintBody.setForeground(TemaUI.TEXT_PRIMARY);
        lblHintBody.setAlignmentX(Component.LEFT_ALIGNMENT);

        hintBox.add(lblHintTitle);
        hintBox.add(Box.createVerticalStrut(3));
        hintBox.add(lblHintBody);

        right.add(hintBox, BorderLayout.SOUTH);
        return right;
    }

    private void prosesLogin() {
        try {
            String username = txtUsername.getText().trim().toLowerCase();
            String password = new String(txtPassword.getPassword());
            Kasir kasirAktif = Kasir.login(username, password);
            FormDashboard dashboard = new FormDashboard(kasirAktif);
            dashboard.setVisible(true);
            dispose();
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Gagal", JOptionPane.WARNING_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }

    public static void main(String[] args) {
        TemaUI.terapkanTemaGlobal();
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}