package gui;

import exception.InputTidakValidException;
import exception.PembayaranKurangException;
import exception.StokTidakCukupException;
import java.awt.BorderLayout;
import java.awt.Color;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.ItemPesanan;
import model.Kasir;
import model.MenuItem;
import model.Transaksi;
import payment.MetodePembayaran;
import service.MenuService;
import service.TransaksiService;
import service.Validator;

public class FormKasir extends JFrame {
    private static final String NAMA_KAFE = "Veteran Java";
    private static final Color WARNA_KURANG = new Color(185, 58, 48);

    private final Kasir kasirAktif;
    private final MenuService menuService;
    private final TransaksiService transaksiService;

    private JTextField txtCariMenu;
    private JTextField txtJumlah;
    private JLabel lblJumlahMenuTampil;
    private JTable tblMenu;
    private DefaultTableModel modelMenu;

    private JLabel lblInfoKeranjang;
    private JTable tblKeranjang;
    private DefaultTableModel modelKeranjang;
    private JLabel lblTotalTagihan;
    private JLabel lblKembalian;
    private JComboBox<String> cmbMetodeBayar;
    private JTextField txtUangDiterima;
    private TemaUI.ModernButton[] tombolNominalCepat;

    public FormKasir(Kasir kasirAktif, MenuService menuService, TransaksiService transaksiService) {
        this.kasirAktif = kasirAktif;
        this.menuService = menuService;
        this.transaksiService = transaksiService;

        setTitle(NAMA_KAFE + " — Transaksi Kasir (" + kasirAktif.getNamaKasir() + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1140, 700);
        setMinimumSize(new Dimension(1020, 650));
        setLocationRelativeTo(null);

        initComponents();
        muatTabelMenu(menuService.getDaftarMenu());
        muatTabelKeranjang();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                muatTabelMenu(menuService.cariByNama(txtCariMenu.getText()));
                muatTabelKeranjang();
            }
        });
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaUI.BG_MAIN);

        root.add(buatTopBar(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(18, 22, 18, 22));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, buatPanelMenu(), buatPanelKeranjang());
        splitPane.setDividerLocation(530);
        splitPane.setResizeWeight(0.48);
        TemaUI.styleSplitPane(splitPane);

        body.add(splitPane, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buatTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setBackground(TemaUI.SIDEBAR_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.SIDEBAR_BORDER),
                new EmptyBorder(11, 22, 11, 22)));

        // Kiri: Monogram + Judul Modul
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JPanel monogram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TemaUI.PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8f, 8f));
                g2.setColor(Color.WHITE);
                g2.setFont(TemaUI.font(Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                String inisial = "VJ";
                int x = (getWidth() - fm.stringWidth(inisial)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(inisial, x, y);
                g2.dispose();
            }
        };
        monogram.setOpaque(false);
        monogram.setPreferredSize(new Dimension(32, 32));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel("Transaksi Kasir");
        lblJudul.setFont(TemaUI.font(Font.BOLD, 15));
        lblJudul.setForeground(TemaUI.SIDEBAR_TEXT);

        JLabel lblSub = new JLabel(NAMA_KAFE + "  •  Klik ganda menu untuk tambah cepat");
        lblSub.setFont(TemaUI.font(Font.PLAIN, 11));
        lblSub.setForeground(TemaUI.SIDEBAR_MUTED);

        titleStack.add(lblJudul);
        titleStack.add(lblSub);

        left.add(monogram);
        left.add(titleStack);

        // Kanan: Identitas Kasir + Tombol Tutup
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        TemaUI.RoundedPanel kasirPill = new TemaUI.RoundedPanel(8, TemaUI.SIDEBAR_SURFACE, TemaUI.SIDEBAR_BORDER);
        kasirPill.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 5));
        JLabel lblKasir = new JLabel("Kasir: " + kasirAktif.getNamaKasir() + " (" + kasirAktif.getIdKasir() + ")");
        lblKasir.setFont(TemaUI.font(Font.PLAIN, 12));
        lblKasir.setForeground(TemaUI.SIDEBAR_TEXT);
        kasirPill.add(lblKasir);

        TemaUI.ModernButton btnTutup = new TemaUI.ModernButton(
                "Tutup",
                TemaUI.SIDEBAR_SURFACE,
                TemaUI.SIDEBAR_HOVER,
                TemaUI.SIDEBAR_TEXT,
                TemaUI.SIDEBAR_BORDER);
        btnTutup.setPreferredSize(new Dimension(78, 32));
        btnTutup.setFont(TemaUI.font(Font.BOLD, 12));
        btnTutup.addActionListener(e -> dispose());

        right.add(kasirPill);
        right.add(btnTutup);

        topBar.add(left, BorderLayout.WEST);
        topBar.add(right, BorderLayout.EAST);
        return topBar;
    }

    private JPanel buatPanelMenu() {
        TemaUI.RoundedPanel panel = new TemaUI.RoundedPanel(10, TemaUI.BG_CARD, TemaUI.BORDER_LIGHT);
        panel.setLayout(new BorderLayout());

        // Header Panel Kiri
        JPanel headerWrap = new JPanel(new BorderLayout(0, 12));
        headerWrap.setOpaque(false);
        headerWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER_LIGHT),
                new EmptyBorder(14, 18, 14, 18)));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel lblSection = TemaUI.buatLabelSection("Daftar Menu Tersedia");
        lblJumlahMenuTampil = new JLabel("0 menu");
        lblJumlahMenuTampil.setFont(TemaUI.font(Font.PLAIN, 12));
        lblJumlahMenuTampil.setForeground(TemaUI.TEXT_SECONDARY);

        titleRow.add(lblSection, BorderLayout.WEST);
        titleRow.add(lblJumlahMenuTampil, BorderLayout.EAST);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);

        txtCariMenu = TemaUI.buatTextField(16);
        txtCariMenu.setPreferredSize(new Dimension(0, 36));
        txtCariMenu.setToolTipText("Ketik nama menu untuk mencari...");
        txtCariMenu.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                muatTabelMenu(menuService.cariByNama(txtCariMenu.getText()));
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                muatTabelMenu(menuService.cariByNama(txtCariMenu.getText()));
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                muatTabelMenu(menuService.cariByNama(txtCariMenu.getText()));
            }
        });

        TemaUI.ModernButton btnResetCari = TemaUI.buatTombolNetral("Reset");
        btnResetCari.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnResetCari.setPreferredSize(new Dimension(74, 36));
        btnResetCari.addActionListener(e -> {
            txtCariMenu.setText("");
            txtCariMenu.requestFocusInWindow();
        });

        searchRow.add(txtCariMenu, BorderLayout.CENTER);
        searchRow.add(btnResetCari, BorderLayout.EAST);

        headerWrap.add(titleRow, BorderLayout.NORTH);
        headerWrap.add(searchRow, BorderLayout.SOUTH);

        // Tabel Menu
        modelMenu = new DefaultTableModel(
                new String[]{"Kode", "Nama Menu", "Kategori", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblMenu = new JTable(modelMenu);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TemaUI.styleTable(tblMenu);
        aturLebarKolom(tblMenu, new int[]{68, 180, 92, 102, 54});
        tblMenu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblMenu.getSelectedRow() != -1) {
                    aksiTambahKeranjang();
                }
            }
        });

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(false);
        tableWrap.setBorder(new EmptyBorder(12, 18, 12, 18));
        tableWrap.add(TemaUI.buatScrollPane(tblMenu), BorderLayout.CENTER);

        // Footer Tambah ke Keranjang
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaUI.BORDER_LIGHT),
                new EmptyBorder(12, 18, 14, 18)));

        JPanel qtyGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        qtyGroup.setOpaque(false);
        qtyGroup.add(TemaUI.buatLabelForm("Jumlah"));
        qtyGroup.add(Box.createHorizontalStrut(4));

        TemaUI.ModernButton btnKurang = TemaUI.buatTombolNetral("-");
        btnKurang.setFont(TemaUI.font(Font.BOLD, 15));
        btnKurang.setBorder(new EmptyBorder(0, 0, 0, 0));
        btnKurang.setMargin(new Insets(0, 0, 0, 0));
        btnKurang.setPreferredSize(new Dimension(36, 36));
        btnKurang.addActionListener(e -> ubahJumlah(-1));

        txtJumlah = TemaUI.buatTextField("1", 4);
        txtJumlah.setHorizontalAlignment(SwingConstants.CENTER);
        txtJumlah.setPreferredSize(new Dimension(50, 36));
        txtJumlah.addActionListener(e -> aksiTambahKeranjang());

        TemaUI.ModernButton btnTambahQty = TemaUI.buatTombolNetral("+");
        btnTambahQty.setFont(TemaUI.font(Font.BOLD, 15));
        btnTambahQty.setBorder(new EmptyBorder(0, 0, 0, 0));
        btnTambahQty.setMargin(new Insets(0, 0, 0, 0));
        btnTambahQty.setPreferredSize(new Dimension(36, 36));
        btnTambahQty.addActionListener(e -> ubahJumlah(1));

        qtyGroup.add(btnKurang);
        qtyGroup.add(txtJumlah);
        qtyGroup.add(btnTambahQty);

        TemaUI.ModernButton btnTambahKeranjang = TemaUI.buatTombolPrimary("+ Tambah ke Keranjang");
        btnTambahKeranjang.setPreferredSize(new Dimension(196, 36));
        btnTambahKeranjang.addActionListener(e -> aksiTambahKeranjang());

        footer.add(qtyGroup, BorderLayout.WEST);
        footer.add(btnTambahKeranjang, BorderLayout.EAST);

        panel.add(headerWrap, BorderLayout.NORTH);
        panel.add(tableWrap, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelKeranjang() {
        TemaUI.RoundedPanel panel = new TemaUI.RoundedPanel(10, TemaUI.BG_CARD, TemaUI.BORDER_LIGHT);
        panel.setLayout(new BorderLayout());

        // Header Panel Kanan
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDER_LIGHT),
                new EmptyBorder(14, 18, 13, 18)));

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        titleGroup.setOpaque(false);
        titleGroup.add(TemaUI.buatLabelSection("Keranjang Pesanan"));

        lblInfoKeranjang = new JLabel("(0 item)");
        lblInfoKeranjang.setFont(TemaUI.font(Font.PLAIN, 12));
        lblInfoKeranjang.setForeground(TemaUI.TEXT_SECONDARY);
        titleGroup.add(lblInfoKeranjang);

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cartActions.setOpaque(false);

        TemaUI.ModernButton btnHapusItem = TemaUI.buatTombolNetral("Hapus Item");
        btnHapusItem.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnHapusItem.setPreferredSize(new Dimension(102, 32));
        btnHapusItem.addActionListener(e -> aksiHapusKeranjang());

        TemaUI.ModernButton btnKosongkan = TemaUI.buatTombolDangerSoft("Kosongkan");
        btnKosongkan.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnKosongkan.setPreferredSize(new Dimension(102, 32));
        btnKosongkan.addActionListener(e -> {
            if (!transaksiService.getKeranjang().isEmpty()) {
                transaksiService.kosongkanKeranjang();
                muatTabelKeranjang();
            }
        });

        cartActions.add(btnHapusItem);
        cartActions.add(btnKosongkan);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(cartActions, BorderLayout.EAST);

        // Tabel Keranjang
        modelKeranjang = new DefaultTableModel(
                new String[]{"Kode", "Nama Menu", "Kategori", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblKeranjang = new JTable(modelKeranjang);
        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TemaUI.styleTable(tblKeranjang);
        aturLebarKolom(tblKeranjang, new int[]{62, 152, 82, 92, 42, 102});

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(false);
        tableWrap.setBorder(new EmptyBorder(12, 18, 12, 18));
        tableWrap.add(TemaUI.buatScrollPane(tblKeranjang), BorderLayout.CENTER);

        // Panel Pembayaran
        JPanel payWrap = new JPanel(new BorderLayout());
        payWrap.setOpaque(false);
        payWrap.setBorder(new EmptyBorder(0, 18, 16, 18));
        payWrap.add(buatKotakPembayaran(), BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(tableWrap, BorderLayout.CENTER);
        panel.add(payWrap, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatKotakPembayaran() {
        TemaUI.RoundedPanel payPanel = new TemaUI.RoundedPanel(10, TemaUI.BG_SUBTLE, TemaUI.BORDER_LIGHT);
        payPanel.setLayout(new GridBagLayout());
        payPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Baris 0: Total Tagihan
        lblTotalTagihan = new JLabel("Rp 0");
        lblTotalTagihan.setFont(TemaUI.font(Font.BOLD, 22));
        lblTotalTagihan.setForeground(TemaUI.PRIMARY);
        lblTotalTagihan.setHorizontalAlignment(SwingConstants.RIGHT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.insets = new Insets(2, 4, 8, 8);
        payPanel.add(TemaUI.buatLabelForm("Total Tagihan"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(2, 4, 8, 4);
        payPanel.add(lblTotalTagihan, gbc);

        // Baris 1: Metode Bayar
        cmbMetodeBayar = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer Bank"});
        TemaUI.styleComboBox(cmbMetodeBayar);
        cmbMetodeBayar.setPreferredSize(new Dimension(0, 36));
        cmbMetodeBayar.addActionListener(e -> sesuaikanInputNominal());

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(4, 4, 4, 8);
        payPanel.add(TemaUI.buatLabelForm("Metode Bayar"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 4, 4, 4);
        payPanel.add(cmbMetodeBayar, gbc);

        // Baris 2: Uang Diterima
        txtUangDiterima = TemaUI.buatTextField(14);
        txtUangDiterima.setPreferredSize(new Dimension(0, 36));
        txtUangDiterima.addActionListener(e -> aksiProsesBayar());
        txtUangDiterima.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiLabelKembalian();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiLabelKembalian();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiLabelKembalian();
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.insets = new Insets(6, 4, 4, 8);
        payPanel.add(TemaUI.buatLabelForm("Uang Diterima (Rp)"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 4, 4, 4);
        payPanel.add(txtUangDiterima, gbc);

        // Baris 3: Tombol Nominal Cepat (Tunai)
        JPanel quickCashRow = new JPanel(new GridLayout(1, 4, 6, 0));
        quickCashRow.setOpaque(false);

        TemaUI.ModernButton btnPas = buatTombolNominal("Uang Pas", -1);
        TemaUI.ModernButton btn20k = buatTombolNominal("20 rb", 20000);
        TemaUI.ModernButton btn50k = buatTombolNominal("50 rb", 50000);
        TemaUI.ModernButton btn100k = buatTombolNominal("100 rb", 100000);
        tombolNominalCepat = new TemaUI.ModernButton[]{btnPas, btn20k, btn50k, btn100k};

        for (TemaUI.ModernButton btn : tombolNominalCepat) {
            quickCashRow.add(btn);
        }

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(2, 4, 6, 4);
        payPanel.add(quickCashRow, gbc);

        // Baris 4: Info Kembalian Live
        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(TemaUI.font(Font.BOLD, 14));
        lblKembalian.setForeground(TemaUI.TEXT_SECONDARY);
        lblKembalian.setHorizontalAlignment(SwingConstants.RIGHT);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.insets = new Insets(4, 4, 4, 8);
        payPanel.add(TemaUI.buatLabelForm("Kembalian"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 4, 4, 4);
        payPanel.add(lblKembalian, gbc);

        // Baris 5: Tombol Proses Pembayaran
        TemaUI.ModernButton btnBayar = TemaUI.buatTombolSuccess("Proses Pembayaran");
        btnBayar.setFont(TemaUI.font(Font.BOLD, 14));
        btnBayar.setPreferredSize(new Dimension(0, 42));
        btnBayar.addActionListener(e -> aksiProsesBayar());

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 4, 2, 4);
        payPanel.add(btnBayar, gbc);

        return payPanel;
    }

    private TemaUI.ModernButton buatTombolNominal(String label, double nominal) {
        TemaUI.ModernButton btn = TemaUI.buatTombolNetral(label);
        btn.setFont(TemaUI.font(Font.BOLD, 11));
        btn.setBorder(new EmptyBorder(4, 6, 4, 6));
        btn.setPreferredSize(new Dimension(0, 28));
        btn.addActionListener(e -> {
            if (!"Tunai".equals(String.valueOf(cmbMetodeBayar.getSelectedItem()))) {
                return;
            }
            double target = nominal < 0 ? transaksiService.hitungTotalKeranjang() : nominal;
            if (target > 0) {
                txtUangDiterima.setText(String.format(Locale.US, "%.0f", target));
            }
        });
        return btn;
    }

    private void aturLebarKolom(JTable table, int[] lebar) {
        TableColumnModel cm = table.getColumnModel();
        for (int i = 0; i < lebar.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private void ubahJumlah(int delta) {
        int nilaiSaatIni = 1;
        try {
            nilaiSaatIni = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException ignored) {
            nilaiSaatIni = 1;
        }
        int hasil = Math.max(1, nilaiSaatIni + delta);
        txtJumlah.setText(String.valueOf(hasil));
    }

    private MetodePembayaran ambilMetodePembayaran() {
        String pilihan = String.valueOf(cmbMetodeBayar.getSelectedItem());
        return transaksiService.buatMetodePembayaran(pilihan);
    }

    private void aksiTambahKeranjang() {
        int baris = tblMenu.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu pada daftar terlebih dahulu.");
            return;
        }
        String kode = String.valueOf(modelMenu.getValueAt(baris, 0));
        try {
            int qty = Validator.parseIntPositif(txtJumlah.getText(), "Jumlah Pesanan");
            MenuItem menu = menuService.cariByKode(kode);
            transaksiService.tambahKeKeranjang(menu, qty);
            muatTabelKeranjang();
            txtJumlah.setText("1");
        } catch (InputTidakValidException | StokTidakCukupException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusKeranjang() {
        try {
            transaksiService.hapusDariKeranjang(tblKeranjang.getSelectedRow());
            muatTabelKeranjang();
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void sesuaikanInputNominal() {
        String pilihan = String.valueOf(cmbMetodeBayar.getSelectedItem());
        boolean tunai = "Tunai".equals(pilihan);
        double total = transaksiService.hitungTotalKeranjang();

        txtUangDiterima.setEditable(tunai);
        if (tombolNominalCepat != null) {
            for (TemaUI.ModernButton btn : tombolNominalCepat) {
                btn.setEnabled(tunai && total > 0);
            }
        }

        if (!tunai && total > 0) {
            txtUangDiterima.setText(String.format(Locale.US, "%.0f", total));
        } else if (total == 0) {
            txtUangDiterima.setText("");
        }
        perbaruiLabelKembalian();
    }

    private void perbaruiLabelKembalian() {
        double total = transaksiService.hitungTotalKeranjang();
        String teksUang = txtUangDiterima.getText().trim();

        if (total <= 0 || teksUang.isEmpty()) {
            lblKembalian.setText("Rp 0");
            lblKembalian.setForeground(TemaUI.TEXT_SECONDARY);
            return;
        }

        try {
            double uang = Double.parseDouble(teksUang);
            double selisih = uang - total;
            if (selisih < 0) {
                lblKembalian.setText("Kurang " + TemaUI.formatRupiah(Math.abs(selisih)));
                lblKembalian.setForeground(WARNA_KURANG);
            } else {
                lblKembalian.setText(TemaUI.formatRupiah(selisih));
                lblKembalian.setForeground(TemaUI.SUCCESS);
            }
        } catch (NumberFormatException ex) {
            lblKembalian.setText("Input angka tidak valid");
            lblKembalian.setForeground(WARNA_KURANG);
        }
    }

    private void aksiProsesBayar() {
        try {
            MetodePembayaran metode = ambilMetodePembayaran();
            double uangDiterima = Validator.parseDoublePositif(txtUangDiterima.getText(), "Uang Diterima");
            Transaksi transaksi = transaksiService.prosesCheckout(kasirAktif, metode, uangDiterima);

            muatTabelMenu(menuService.cariByNama(txtCariMenu.getText()));
            muatTabelKeranjang();
            txtUangDiterima.setText("");

            JTextArea areaStruk = new JTextArea(transaksi.formatStruk(), 18, 44);
            areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
            areaStruk.setEditable(false);
            areaStruk.setBackground(TemaUI.BG_CARD);
            areaStruk.setForeground(TemaUI.TEXT_PRIMARY);
            areaStruk.setBorder(new EmptyBorder(12, 14, 12, 14));
            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(areaStruk),
                    "Transaksi Berhasil — " + transaksi.getIdTransaksi(),
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (InputTidakValidException | StokTidakCukupException | PembayaranKurangException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transaksi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void muatTabelMenu(ArrayList<MenuItem> daftar) {
        String kodeTerpilih = null;
        int barisAktif = tblMenu.getSelectedRow();
        if (barisAktif != -1 && barisAktif < modelMenu.getRowCount()) {
            kodeTerpilih = String.valueOf(modelMenu.getValueAt(barisAktif, 0));
        }

        modelMenu.setRowCount(0);
        int indeksPulih = -1;
        for (int i = 0; i < daftar.size(); i++) {
            MenuItem item = daftar.get(i);
            modelMenu.addRow(new Object[]{
                    item.getKode(),
                    item.getNama(),
                    item.getClass().getSimpleName(),
                    TemaUI.formatRupiah(item.hitungHargaAkhir()),
                    item.getStok()
            });
            if (kodeTerpilih != null && kodeTerpilih.equals(item.getKode())) {
                indeksPulih = i;
            }
        }
        lblJumlahMenuTampil.setText(daftar.size() + " menu");
        if (indeksPulih != -1) {
            tblMenu.setRowSelectionInterval(indeksPulih, indeksPulih);
        }
    }

    private void muatTabelKeranjang() {
        modelKeranjang.setRowCount(0);
        int totalQty = 0;
        for (ItemPesanan item : transaksiService.getKeranjang()) {
            totalQty += item.getJumlah();
            modelKeranjang.addRow(new Object[]{
                    item.getMenu().getKode(),
                    item.getMenu().getNama(),
                    item.getMenu().getClass().getSimpleName(),
                    TemaUI.formatRupiah(item.getMenu().hitungHargaAkhir()),
                    item.getJumlah(),
                    TemaUI.formatRupiah(item.hitungSubtotal())
            });
        }
        lblInfoKeranjang.setText("(" + totalQty + " item)");
        lblTotalTagihan.setText(TemaUI.formatRupiah(transaksiService.hitungTotalKeranjang()));
        sesuaikanInputNominal();
    }
}