package gui;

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
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import model.Kasir;
import service.MenuService;
import service.RiwayatService;
import service.TransaksiService;

public class FormDashboard extends JFrame {
    private static final String NAMA_KAFE = "Veteran Java";
    private static final String SUB_BRAND = "Sistem Kasir";

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy  •  HH:mm:ss", TemaUI.LOCALE_ID);
    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH:mm", TemaUI.LOCALE_ID);
    private static final DateTimeFormatter FORMAT_JAM_DETIK =
            DateTimeFormatter.ofPattern("HH:mm:ss", TemaUI.LOCALE_ID);

    private final Kasir kasirAktif;
    private final MenuService menuService;
    private final RiwayatService riwayatService;
    private final TransaksiService transaksiService;
    private final LocalDateTime waktuMulaiShift;

    private JLabel lblJumlahMenu;
    private JLabel lblJumlahTransaksi;
    private JLabel lblTotalOmzet;
    private JLabel lblWaktuShift;
    private JLabel lblDurasiShift;
    private JLabel lblRataRataStruk;
    private JLabel lblTerakhirSinkron;
    private Timer clockTimer;
    private FormKasir formKasir;
    private FormKelolaMenu formKelolaMenu;
    private FormRiwayat formRiwayat;

    public FormDashboard(Kasir kasirAktif) {
        this.kasirAktif = kasirAktif;
        this.menuService = new MenuService();
        this.menuService.inisialisasiDataAwal();
        this.riwayatService = new RiwayatService();
        this.transaksiService = new TransaksiService(menuService, riwayatService);
        this.waktuMulaiShift = LocalDateTime.now();

        setTitle(NAMA_KAFE + " — Dashboard Kasir");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 680);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);

        initComponents();
        daftarPintasanKeyboard();
        perbaruiRingkasan();
        mulaiJamShift();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                perbaruiRingkasan();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                hentikanJamShift();
            }
        });
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaUI.BG_MAIN);

        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(buatWorkspace(), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setBackground(TemaUI.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, TemaUI.SIDEBAR_BORDER));

        // Bagian Atas: Brand + Menu Navigasi
        JPanel topWrap = new JPanel();
        topWrap.setOpaque(false);
        topWrap.setLayout(new BoxLayout(topWrap, BoxLayout.Y_AXIS));
        topWrap.setBorder(new EmptyBorder(24, 16, 16, 16));

        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        String inisialBrand = ambilInisial(NAMA_KAFE);
        JPanel monogram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TemaUI.PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 9f, 9f));
                g2.setColor(Color.WHITE);
                g2.setFont(TemaUI.font(Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(inisialBrand)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(inisialBrand, x, y);
                g2.dispose();
            }
        };
        monogram.setOpaque(false);
        monogram.setPreferredSize(new Dimension(36, 36));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel(NAMA_KAFE);
        lblBrand.setFont(TemaUI.font(Font.BOLD, 15));
        lblBrand.setForeground(TemaUI.SIDEBAR_TEXT);

        JLabel lblSubBrand = new JLabel(SUB_BRAND);
        lblSubBrand.setFont(TemaUI.font(Font.PLAIN, 11));
        lblSubBrand.setForeground(TemaUI.SIDEBAR_MUTED);

        brandText.add(lblBrand);
        brandText.add(lblSubBrand);

        brandPanel.add(monogram, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);

        topWrap.add(brandPanel);
        topWrap.add(Box.createVerticalStrut(22));
        topWrap.add(buatGarisSidebar());
        topWrap.add(Box.createVerticalStrut(18));

        JLabel lblNavGroup = new JLabel("NAVIGASI");
        lblNavGroup.setFont(TemaUI.font(Font.BOLD, 10));
        lblNavGroup.setForeground(TemaUI.SIDEBAR_MUTED);
        lblNavGroup.setBorder(new EmptyBorder(0, 10, 8, 10));
        lblNavGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        topWrap.add(lblNavGroup);

        topWrap.add(buatItemSidebar("Ringkasan", true, this::perbaruiRingkasan));
        topWrap.add(Box.createVerticalStrut(4));
        topWrap.add(buatItemSidebar("Transaksi Kasir", false, this::bukaFormKasir));
        topWrap.add(Box.createVerticalStrut(4));
        topWrap.add(buatItemSidebar("Kelola Menu", false, this::bukaFormKelolaMenu));
        topWrap.add(Box.createVerticalStrut(4));
        topWrap.add(buatItemSidebar("Riwayat & Struk", false, this::bukaFormRiwayat));

        // Bagian Bawah: Profil Kasir + Logout
        JPanel bottomWrap = new JPanel();
        bottomWrap.setOpaque(false);
        bottomWrap.setLayout(new BoxLayout(bottomWrap, BoxLayout.Y_AXIS));
        bottomWrap.setBorder(new EmptyBorder(12, 16, 20, 16));

        TemaUI.RoundedPanel profileBox = new TemaUI.RoundedPanel(8, TemaUI.SIDEBAR_SURFACE, TemaUI.SIDEBAR_BORDER);
        profileBox.setLayout(new BorderLayout(10, 0));
        profileBox.setBorder(new EmptyBorder(10, 10, 10, 10));
        profileBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        String inisialKasir = ambilInisial(kasirAktif.getNamaKasir());
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(68, 59, 52));
                g2.fillOval(0, 0, 34, 34);
                g2.setColor(TemaUI.SIDEBAR_TEXT);
                g2.setFont(TemaUI.font(Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                int x = (34 - fm.stringWidth(inisialKasir)) / 2;
                int y = ((34 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(inisialKasir, x, y);
                // Titik status aktif
                g2.setColor(TemaUI.SIDEBAR_SURFACE);
                g2.fillOval(24, 24, 11, 11);
                g2.setColor(new Color(74, 173, 128));
                g2.fillOval(26, 26, 7, 7);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(36, 36));

        JPanel userMeta = new JPanel();
        userMeta.setOpaque(false);
        userMeta.setLayout(new BoxLayout(userMeta, BoxLayout.Y_AXIS));

        JLabel lblNama = new JLabel(kasirAktif.getNamaKasir());
        lblNama.setFont(TemaUI.font(Font.BOLD, 12));
        lblNama.setForeground(TemaUI.SIDEBAR_TEXT);

        JLabel lblId = new JLabel(kasirAktif.getIdKasir() + " • Shift Aktif");
        lblId.setFont(TemaUI.font(Font.PLAIN, 11));
        lblId.setForeground(TemaUI.SIDEBAR_MUTED);

        userMeta.add(lblNama);
        userMeta.add(Box.createVerticalStrut(2));
        userMeta.add(lblId);

        profileBox.add(avatar, BorderLayout.WEST);
        profileBox.add(userMeta, BorderLayout.CENTER);

        TemaUI.ModernButton btnLogout = new TemaUI.ModernButton(
                "Keluar Sesi",
                TemaUI.SIDEBAR_SURFACE,
                new Color(92, 41, 35),
                new Color(235, 198, 193),
                TemaUI.SIDEBAR_BORDER);
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.setPreferredSize(new Dimension(204, 36));
        btnLogout.setFont(TemaUI.font(Font.BOLD, 12));
        btnLogout.addActionListener(e -> prosesLogout());

        bottomWrap.add(profileBox);
        bottomWrap.add(Box.createVerticalStrut(10));
        bottomWrap.add(btnLogout);

        sidebar.add(topWrap, BorderLayout.NORTH);
        sidebar.add(bottomWrap, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buatGarisSidebar() {
        JPanel line = new JPanel();
        line.setBackground(TemaUI.SIDEBAR_BORDER);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(0, 1));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    private JPanel buatItemSidebar(String teks, boolean aktif, Runnable aksi) {
        final boolean[] hover = {false};

        JPanel item = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (aktif) {
                    g2.setColor(TemaUI.SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 7f, 7f));
                    g2.setColor(TemaUI.PRIMARY);
                    g2.fill(new RoundRectangle2D.Float(0, 8, 3f, getHeight() - 16f, 3f, 3f));
                } else if (hover[0]) {
                    g2.setColor(TemaUI.SIDEBAR_SURFACE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 7f, 7f));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        item.setOpaque(false);
        item.setBorder(new EmptyBorder(10, 14, 10, 12));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblTeks = new JLabel(teks);
        lblTeks.setFont(TemaUI.font(aktif ? Font.BOLD : Font.PLAIN, 13));
        lblTeks.setForeground(aktif ? TemaUI.SIDEBAR_TEXT : new Color(205, 197, 188));
        item.add(lblTeks, BorderLayout.CENTER);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover[0] = true;
                item.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover[0] = false;
                item.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                aksi.run();
            }
        });

        return item;
    }

    private JPanel buatWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 20));
        workspace.setBackground(TemaUI.BG_MAIN);
        workspace.setBorder(new EmptyBorder(24, 30, 24, 30));

        // Header Workspace
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblJudul = TemaUI.buatJudulHalaman("Ringkasan Shift");
        lblWaktuShift = TemaUI.buatSubjudul("");
        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblWaktuShift);

        TemaUI.ModernButton btnTransaksiBaru = TemaUI.buatTombolPrimary("+ Transaksi Baru");
        btnTransaksiBaru.setPreferredSize(new Dimension(168, 40));
        btnTransaksiBaru.addActionListener(e -> bukaFormKasir());

        JPanel ctaWrap = new JPanel(new BorderLayout());
        ctaWrap.setOpaque(false);
        ctaWrap.add(btnTransaksiBaru, BorderLayout.NORTH);

        header.add(titleBox, BorderLayout.WEST);
        header.add(ctaWrap, BorderLayout.EAST);
        workspace.add(header, BorderLayout.NORTH);

        // Konten Utama: KPI Strip + Panel Operasional 2 Kolom
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);

        body.add(buatStripStatistik(), BorderLayout.NORTH);
        body.add(buatAreaOperasional(), BorderLayout.CENTER);

        workspace.add(body, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel buatStripStatistik() {
        TemaUI.RoundedPanel strip = new TemaUI.RoundedPanel(10, TemaUI.BG_CARD, TemaUI.BORDER_LIGHT);
        strip.setLayout(new GridLayout(1, 3, 0, 0));

        lblTotalOmzet = buatKolomMetrik(strip, "TOTAL OMZET", "Pendapatan tercatat", true, false);
        lblJumlahTransaksi = buatKolomMetrik(strip, "TRANSAKSI SELESAI", "Pesanan berhasil dibayar", false, true);
        lblJumlahMenu = buatKolomMetrik(strip, "KATALOG MENU", "Item terdaftar di sistem", false, true);

        return strip;
    }

    private JLabel buatKolomMetrik(
            JPanel parent, String label, String keterangan, boolean sorotUtama, boolean garisKiri) {
        JPanel cell = new JPanel();
        cell.setOpaque(false);
        cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));

        if (garisKiri) {
            cell.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 1, 0, 0, TemaUI.BORDER_LIGHT),
                    new EmptyBorder(18, 22, 18, 22)));
        } else {
            cell.setBorder(new EmptyBorder(18, 22, 18, 22));
        }

        JLabel lblJudul = new JLabel(label);
        lblJudul.setFont(TemaUI.font(Font.BOLD, 10));
        lblJudul.setForeground(TemaUI.TEXT_SECONDARY);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNilai = new JLabel("0");
        lblNilai.setFont(TemaUI.font(Font.BOLD, 24));
        lblNilai.setForeground(sorotUtama ? TemaUI.PRIMARY : TemaUI.TEXT_PRIMARY);
        lblNilai.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKet = new JLabel(keterangan);
        lblKet.setFont(TemaUI.font(Font.PLAIN, 11));
        lblKet.setForeground(TemaUI.TEXT_SECONDARY);
        lblKet.setAlignmentX(Component.LEFT_ALIGNMENT);

        cell.add(lblJudul);
        cell.add(Box.createVerticalStrut(6));
        cell.add(lblNilai);
        cell.add(Box.createVerticalStrut(4));
        cell.add(lblKet);

        parent.add(cell);
        return lblNilai;
    }

    private JPanel buatAreaOperasional() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Kolom Kiri (60%): Daftar Modul Operasional
        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 0, 0, 18);
        grid.add(buatPanelAksesCepat(), gbc);

        // Kolom Kanan (40%): Detail Sesi & Performa Shift
        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(buatPanelInfoSesi(), gbc);

        return grid;
    }

    private JPanel buatPanelAksesCepat() {
        TemaUI.RoundedPanel container = new TemaUI.RoundedPanel(10, TemaUI.BG_CARD, TemaUI.BORDER_LIGHT);
        container.setLayout(new BorderLayout());

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER_LIGHT),
                new EmptyBorder(14, 20, 13, 20)));

        JLabel lblTitle = new JLabel("Modul Operasional");
        lblTitle.setFont(TemaUI.font(Font.BOLD, 14));
        lblTitle.setForeground(TemaUI.TEXT_PRIMARY);

        JLabel lblHint = new JLabel("Klik baris atau tekan F1–F3");
        lblHint.setFont(TemaUI.font(Font.PLAIN, 11));
        lblHint.setForeground(TemaUI.TEXT_SECONDARY);

        head.add(lblTitle, BorderLayout.WEST);
        head.add(lblHint, BorderLayout.EAST);

        JPanel list = new JPanel(new GridLayout(3, 1, 0, 0));
        list.setOpaque(false);

        list.add(buatBarisOperasional(
                "Kasir & Pembayaran",
                "Input pesanan, pembayaran, dan cetak struk",
                "F1",
                true,
                this::bukaFormKasir));

        list.add(buatBarisOperasional(
                "Kelola Menu & Stok",
                "Atur daftar menu, harga, dan stok harian",
                "F2",
                true,
                this::bukaFormKelolaMenu));

        list.add(buatBarisOperasional(
                "Riwayat & Arsip Struk",
                "Cek transaksi selesai dan cetak ulang struk",
                "F3",
                false,
                this::bukaFormRiwayat));

        container.add(head, BorderLayout.NORTH);
        container.add(list, BorderLayout.CENTER);
        return container;
    }

    private JPanel buatBarisOperasional(
            String judul, String deskripsi, String keyBadge, boolean garisBawah, Runnable aksi) {
        final boolean[] hovered = {false};

        JPanel row = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                if (hovered[0]) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TemaUI.SELECTION_BG);
                    if (garisBawah) {
                        g2.fillRect(1, 0, getWidth() - 2, getHeight() - 1);
                    } else {
                        g2.fill(new RoundRectangle2D.Float(1, 0, getWidth() - 2, getHeight() - 1, 10f, 10f));
                        g2.fillRect(1, 0, getWidth() - 2, 10);
                    }
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        row.setOpaque(false);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (garisBawah) {
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER_LIGHT),
                    new EmptyBorder(14, 20, 14, 20)));
        } else {
            row.setBorder(new EmptyBorder(14, 20, 14, 20));
        }

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(TemaUI.font(Font.BOLD, 14));
        lblJudul.setForeground(TemaUI.TEXT_PRIMARY);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel(deskripsi);
        lblDesc.setFont(TemaUI.font(Font.PLAIN, 12));
        lblDesc.setForeground(TemaUI.TEXT_SECONDARY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        textCol.add(Box.createVerticalGlue());
        textCol.add(lblJudul);
        textCol.add(Box.createVerticalStrut(5));
        textCol.add(lblDesc);
        textCol.add(Box.createVerticalGlue());

        JPanel rightInner = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightInner.setOpaque(false);

        JLabel badge = buatKeycap(keyBadge);
        JLabel arrow = new JLabel("→");
        arrow.setFont(TemaUI.font(Font.BOLD, 15));
        arrow.setForeground(TemaUI.TEXT_SECONDARY);

        rightInner.add(badge);
        rightInner.add(arrow);

        JPanel rightCol = new JPanel(new GridBagLayout());
        rightCol.setOpaque(false);
        rightCol.add(rightInner);

        row.add(textCol, BorderLayout.CENTER);
        row.add(rightCol, BorderLayout.EAST);

        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                lblJudul.setForeground(TemaUI.PRIMARY_HOVER);
                arrow.setForeground(TemaUI.PRIMARY);
                row.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                lblJudul.setForeground(TemaUI.TEXT_PRIMARY);
                arrow.setForeground(TemaUI.TEXT_SECONDARY);
                row.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                aksi.run();
            }
        });

        return row;
    }

    private JPanel buatPanelInfoSesi() {
        TemaUI.RoundedPanel panel = new TemaUI.RoundedPanel(10, TemaUI.BG_CARD, TemaUI.BORDER_LIGHT);
        panel.setLayout(new BorderLayout());

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER_LIGHT),
                new EmptyBorder(14, 18, 13, 18)));

        JLabel lblTitle = new JLabel("Detail Sesi");
        lblTitle.setFont(TemaUI.font(Font.BOLD, 14));
        lblTitle.setForeground(TemaUI.TEXT_PRIMARY);
        head.add(lblTitle, BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(16, 18, 16, 18));

        content.add(buatBarisInfo("Kasir Bertugas", kasirAktif.getNamaKasir(), TemaUI.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(9));
        content.add(buatBarisInfo("ID Petugas", kasirAktif.getIdKasir(), TemaUI.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(9));
        content.add(buatBarisInfo("Mulai Shift", waktuMulaiShift.format(FORMAT_JAM) + " WIB", TemaUI.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(9));

        lblDurasiShift = buatLabelNilai("0 mnt", TemaUI.TEXT_PRIMARY);
        content.add(buatBarisInfoDinamis("Durasi Aktif", lblDurasiShift));
        content.add(Box.createVerticalStrut(14));

        JPanel divider = new JPanel();
        divider.setBackground(TemaUI.BORDER_LIGHT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(0, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(divider);
        content.add(Box.createVerticalStrut(14));

        JLabel lblPerformaTitle = new JLabel("PERFORMA & SINKRONISASI");
        lblPerformaTitle.setFont(TemaUI.font(Font.BOLD, 10));
        lblPerformaTitle.setForeground(TemaUI.TEXT_SECONDARY);
        lblPerformaTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblPerformaTitle);
        content.add(Box.createVerticalStrut(10));

        lblRataRataStruk = buatLabelNilai("Rp 0", TemaUI.PRIMARY);
        content.add(buatBarisInfoDinamis("Rata-rata / Struk", lblRataRataStruk));
        content.add(Box.createVerticalStrut(9));
        content.add(buatBarisInfo("Status Data", "Tersinkron", TemaUI.SUCCESS));
        content.add(Box.createVerticalStrut(9));

        lblTerakhirSinkron = buatLabelNilai("-", TemaUI.TEXT_SECONDARY);
        content.add(buatBarisInfoDinamis("Diperbarui", lblTerakhirSinkron));
        content.add(Box.createVerticalGlue());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaUI.BORDER_LIGHT),
                new EmptyBorder(14, 18, 16, 18)));

        TemaUI.ModernButton btnRefresh = TemaUI.buatTombolNetral("Muat Ulang Data  (F5)");
        btnRefresh.setPreferredSize(new Dimension(0, 36));
        btnRefresh.setFont(TemaUI.font(Font.BOLD, 12));
        btnRefresh.addActionListener(e -> perbaruiRingkasan());
        footer.add(btnRefresh, BorderLayout.CENTER);

        panel.add(head, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel buatLabelNilai(String teks, Color warna) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(TemaUI.font(Font.BOLD, 12));
        lbl.setForeground(warna);
        return lbl;
    }

    private JPanel buatBarisInfo(String label, String nilai, Color warnaNilai) {
        return buatBarisInfoDinamis(label, buatLabelNilai(nilai, warnaNilai));
    }

    private JPanel buatBarisInfoDinamis(String label, JLabel lblKanan) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel lblKiri = new JLabel(label);
        lblKiri.setFont(TemaUI.font(Font.PLAIN, 12));
        lblKiri.setForeground(TemaUI.TEXT_SECONDARY);

        row.add(lblKiri, BorderLayout.WEST);
        row.add(lblKanan, BorderLayout.EAST);
        return row;
    }

    private JLabel buatKeycap(String teks) {
        JLabel badge = new JLabel(teks, SwingConstants.CENTER);
        badge.setFont(TemaUI.font(Font.BOLD, 10));
        badge.setForeground(TemaUI.TEXT_SECONDARY);
        badge.setOpaque(true);
        badge.setBackground(TemaUI.BG_SUBTLE);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.BORDER_LIGHT, 1),
                new EmptyBorder(2, 7, 2, 7)));
        return badge;
    }

    private void daftarPintasanKeyboard() {
        javax.swing.InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap actionMap = getRootPane().getActionMap();

        pasangPintasan(inputMap, actionMap, "F1", "bukaKasir", this::bukaFormKasir);
        pasangPintasan(inputMap, actionMap, "F2", "bukaMenu", this::bukaFormKelolaMenu);
        pasangPintasan(inputMap, actionMap, "F3", "bukaRiwayat", this::bukaFormRiwayat);
        pasangPintasan(inputMap, actionMap, "F5", "refreshRingkasan", this::perbaruiRingkasan);
    }

    private void pasangPintasan(
            javax.swing.InputMap inputMap,
            javax.swing.ActionMap actionMap,
            String keyStroke,
            String actionKey,
            Runnable aksi) {
        inputMap.put(KeyStroke.getKeyStroke(keyStroke), actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    private void mulaiJamShift() {
        perbaruiTeksWaktu();
        clockTimer = new Timer(1000, e -> perbaruiTeksWaktu());
        clockTimer.start();
    }

    private void hentikanJamShift() {
        if (clockTimer != null && clockTimer.isRunning()) {
            clockTimer.stop();
        }
    }

    private void perbaruiTeksWaktu() {
        LocalDateTime sekarang = LocalDateTime.now();
        lblWaktuShift.setText(sekarang.format(FORMAT_WAKTU));

        Duration durasi = Duration.between(waktuMulaiShift, sekarang);
        long jam = durasi.toHours();
        long menit = durasi.toMinutes() % 60;
        if (jam > 0) {
            lblDurasiShift.setText(jam + " jam " + menit + " mnt");
        } else {
            lblDurasiShift.setText(menit + " mnt");
        }
    }

    private String ambilInisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "K";
        }
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, 1).toUpperCase();
        }
        return (bagian[0].substring(0, 1) + bagian[1].substring(0, 1)).toUpperCase();
    }

    private void bukaFormKasir() {
        if (formKasir == null || !formKasir.isDisplayable()) {
            formKasir = new FormKasir(kasirAktif, menuService, transaksiService);
        }
        formKasir.setVisible(true);
        formKasir.toFront();
    }

    private void bukaFormKelolaMenu() {
        if (formKelolaMenu == null || !formKelolaMenu.isDisplayable()) {
            formKelolaMenu = new FormKelolaMenu(menuService);
        }
        formKelolaMenu.setVisible(true);
        formKelolaMenu.toFront();
    }

    private void bukaFormRiwayat() {
        if (formRiwayat == null || !formRiwayat.isDisplayable()) {
            formRiwayat = new FormRiwayat(riwayatService);
        }
        formRiwayat.setVisible(true);
        formRiwayat.toFront();
    }

    private void tutupSemuaFormAnak() {
        if (formKasir != null && formKasir.isDisplayable()) {
            formKasir.dispose();
        }
        if (formKelolaMenu != null && formKelolaMenu.isDisplayable()) {
            formKelolaMenu.dispose();
        }
        if (formRiwayat != null && formRiwayat.isDisplayable()) {
            formRiwayat.dispose();
        }
    }

    private void perbaruiRingkasan() {
        int jumlahMenu = menuService.hitungJumlahMenu();
        int jumlahTransaksi = riwayatService.hitungJumlahTransaksi();
        double totalOmzet = riwayatService.hitungTotalOmzet();
        double rataRata = riwayatService.hitungRataRataTransaksi();

        lblJumlahMenu.setText(String.valueOf(jumlahMenu));
        lblJumlahTransaksi.setText(String.valueOf(jumlahTransaksi));
        lblTotalOmzet.setText(TemaUI.formatRupiah(totalOmzet));
        lblRataRataStruk.setText(TemaUI.formatRupiah(rataRata));
        lblTerakhirSinkron.setText(LocalDateTime.now().format(FORMAT_JAM_DETIK));
    }

    private void prosesLogout() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this, "Yakin ingin keluar dari sesi kasir?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            hentikanJamShift();
            tutupSemuaFormAnak();
            new FormLogin().setVisible(true);
            dispose();
        }
    }
}