package gui;

import exception.InputTidakValidException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.Makanan;
import model.MenuItem;
import model.Minuman;
import service.MenuService;
import service.Validator;

public class FormKelolaMenu extends JFrame {
    private static final String NAMA_KAFE = "Kafe Veteran Java";
    private static final Color TEXT_MUTED = new Color(108, 117, 125);
    private static final Color BORDER_SOFT = new Color(224, 228, 234);
    private static final Color BADGE_EDIT_BG = new Color(255, 243, 224);
    private static final Color BADGE_EDIT_FG = new Color(180, 95, 6);
    private static final Color BADGE_ADD_BG = new Color(232, 245, 233);
    private static final Color BADGE_ADD_FG = new Color(36, 113, 63);
    private static final Color STOK_HABIS_FG = new Color(192, 57, 43);
    private static final Color STOK_TIPIS_FG = new Color(183, 110, 0);

    private final MenuService menuService;
    private boolean sedangMuatTabel;

    private JLabel lblStatTotal;
    private JLabel lblStatMakanan;
    private JLabel lblStatMinuman;
    private JLabel lblStatStokTipis;
    private JLabel lblModeForm;
    private JLabel lblInfoTabel;

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<String> cmbTipe;
    private JTextField txtHargaDasar;
    private JTextField txtStok;
    private JTextField txtBiayaKemasan;
    private JTextField txtTingkatPedas;
    private JComboBox<String> cmbUkuran;
    private JCheckBox chkDingin;

    private CardLayout cardDetailLayout;
    private JPanel panelDetailKategori;

    private JComboBox<String> cmbFilterKategori;
    private JTextField txtCari;
    private JTable tblMenu;
    private DefaultTableModel modelTabel;

    public FormKelolaMenu(MenuService menuService) {
        this.menuService = menuService;
        setTitle("Kelola Menu — " + NAMA_KAFE);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1160, 680);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);

        initComponents();
        aturFieldSesuaiTipe();
        perbaruiModeForm(null);
        terapkanFilterTabel();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                terapkanFilterTabel();
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBackground(TemaUI.BG_MAIN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // 1. Header Atas + Ringkasan Cepat
        mainPanel.add(buatHeaderPanel(), BorderLayout.NORTH);

        // 2. Konten Utama (Kiri: Form Input, Kanan: Daftar Menu)
        JPanel contentPanel = new JPanel(new BorderLayout(16, 0));
        contentPanel.setOpaque(false);
        contentPanel.add(buatFormCard(), BorderLayout.WEST);
        contentPanel.add(buatTabelCard(), BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel buatHeaderPanel() {
        TemaUI.RoundedPanel headerCard = new TemaUI.RoundedPanel(14);
        headerCard.setLayout(new BorderLayout(16, 0));
        headerCard.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel("Kelola Menu Kafe");
        lblJudul.setFont(TemaUI.font(Font.BOLD, 18));
        lblJudul.setForeground(TemaUI.TEXT_PRIMARY);

        JLabel lblSub = new JLabel(NAMA_KAFE + "  •  Tambah, ubah, dan pantau ketersediaan menu");
        lblSub.setFont(TemaUI.font(Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(lblSub);
        headerCard.add(titleBox, BorderLayout.WEST);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setOpaque(false);

        lblStatTotal = buatValueStat(TemaUI.PRIMARY);
        lblStatMakanan = buatValueStat(TemaUI.TEXT_PRIMARY);
        lblStatMinuman = buatValueStat(TemaUI.TEXT_PRIMARY);
        lblStatStokTipis = buatValueStat(STOK_TIPIS_FG);

        statsPanel.add(buatChipStat("Total Menu", lblStatTotal));
        statsPanel.add(buatChipStat("Makanan", lblStatMakanan));
        statsPanel.add(buatChipStat("Minuman", lblStatMinuman));
        statsPanel.add(buatChipStat("Stok <= 5", lblStatStokTipis));

        headerCard.add(statsPanel, BorderLayout.EAST);
        return headerCard;
    }

    private JLabel buatValueStat(Color warna) {
        JLabel lbl = new JLabel("0");
        lbl.setFont(TemaUI.font(Font.BOLD, 16));
        lbl.setForeground(warna);
        return lbl;
    }

    private JPanel buatChipStat(String judul, JLabel lblNilai) {
        JPanel chip = new JPanel();
        chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
        chip.setBackground(TemaUI.BG_SUBTLE);
        chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        chip.setPreferredSize(new Dimension(102, 48));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(TemaUI.font(Font.PLAIN, 11));
        lblTitle.setForeground(TEXT_MUTED);

        chip.add(lblTitle);
        chip.add(Box.createVerticalStrut(2));
        chip.add(lblNilai);
        return chip;
    }

    private JPanel buatFormCard() {
        TemaUI.RoundedPanel formCard = new TemaUI.RoundedPanel(14);
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        formCard.setPreferredSize(new Dimension(390, 0));

        // Header Form + Badge Mode
        JPanel topForm = new JPanel(new BorderLayout(8, 0));
        topForm.setOpaque(false);
        topForm.add(TemaUI.buatLabelSection("Data Menu"), BorderLayout.WEST);

        lblModeForm = new JLabel("Tambah Baru");
        lblModeForm.setFont(TemaUI.font(Font.BOLD, 11));
        lblModeForm.setOpaque(true);
        lblModeForm.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        topForm.add(lblModeForm, BorderLayout.EAST);
        formCard.add(topForm, BorderLayout.NORTH);

        // Isi Form
        JPanel bodyForm = new JPanel();
        bodyForm.setOpaque(false);
        bodyForm.setLayout(new BoxLayout(bodyForm, BoxLayout.Y_AXIS));
        bodyForm.setBorder(new EmptyBorder(0, 0, 4, 6));

        JPanel baseFields = new JPanel(new GridBagLayout());
        baseFields.setOpaque(false);
        baseFields.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKode = TemaUI.buatTextField(10);
        txtNama = TemaUI.buatTextField(10);
        cmbTipe = new JComboBox<>(new String[]{"Makanan", "Minuman"});
        TemaUI.styleComboBox(cmbTipe);
        cmbTipe.addActionListener(e -> aturFieldSesuaiTipe());

        txtHargaDasar = TemaUI.buatTextField(10);
        txtStok = TemaUI.buatTextField(5);

        TemaUI.ModernButton btnTambahStok = TemaUI.buatTombolAksenSoft("+ Stok");
        btnTambahStok.setFont(TemaUI.font(Font.BOLD, 12));
        btnTambahStok.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnTambahStok.setToolTipText("Tambah stok ke menu yang dipilih");
        btnTambahStok.addActionListener(e -> aksiTambahStok());

        JPanel stokRow = new JPanel(new BorderLayout(6, 0));
        stokRow.setOpaque(false);
        stokRow.add(txtStok, BorderLayout.CENTER);
        stokRow.add(btnTambahStok, BorderLayout.EAST);

        int row = 0;
        tambahBarisForm(baseFields, gbc, row++, "Kode Menu", txtKode);
        tambahBarisForm(baseFields, gbc, row++, "Nama Menu", txtNama);
        tambahBarisForm(baseFields, gbc, row++, "Kategori", cmbTipe);
        tambahBarisForm(baseFields, gbc, row++, "Harga Dasar (Rp)", txtHargaDasar);
        tambahBarisForm(baseFields, gbc, row++, "Stok Tersedia", stokRow);

        bodyForm.add(baseFields);
        bodyForm.add(Box.createVerticalStrut(12));

        // Sub-panel Detail Khusus Kategori (CardLayout: Makanan vs Minuman)
        JPanel detailWrapper = new JPanel(new BorderLayout(0, 8));
        detailWrapper.setBackground(TemaUI.BG_SUBTLE);
        detailWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        detailWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubDetail = new JLabel("Pengaturan Khusus Kategori");
        lblSubDetail.setFont(TemaUI.font(Font.BOLD, 12));
        lblSubDetail.setForeground(TemaUI.TEXT_PRIMARY);
        detailWrapper.add(lblSubDetail, BorderLayout.NORTH);

        cardDetailLayout = new CardLayout();
        panelDetailKategori = new JPanel(cardDetailLayout);
        panelDetailKategori.setOpaque(false);

        // Card Makanan
        JPanel cardMakanan = new JPanel(new GridBagLayout());
        cardMakanan.setOpaque(false);
        GridBagConstraints gbcM = new GridBagConstraints();
        gbcM.insets = new Insets(4, 0, 4, 8);
        gbcM.fill = GridBagConstraints.HORIZONTAL;

        txtBiayaKemasan = TemaUI.buatTextField("1500", 10);
        txtTingkatPedas = TemaUI.buatTextField("0", 10);
        tambahBarisForm(cardMakanan, gbcM, 0, "Biaya Kemasan (Rp)", txtBiayaKemasan);
        tambahBarisForm(cardMakanan, gbcM, 1, "Tingkat Pedas (0-5)", txtTingkatPedas);

        // Card Minuman
        JPanel cardMinuman = new JPanel(new GridBagLayout());
        cardMinuman.setOpaque(false);
        GridBagConstraints gbcMn = new GridBagConstraints();
        gbcMn.insets = new Insets(4, 0, 4, 8);
        gbcMn.fill = GridBagConstraints.HORIZONTAL;

        cmbUkuran = new JComboBox<>(new String[]{"Regular", "Large"});
        TemaUI.styleComboBox(cmbUkuran);
        chkDingin = new JCheckBox("Disajikan Dingin (Es)", true);
        TemaUI.styleCheckBox(chkDingin);
        chkDingin.setOpaque(false);
        tambahBarisForm(cardMinuman, gbcMn, 0, "Ukuran Gelas", cmbUkuran);
        tambahBarisForm(cardMinuman, gbcMn, 1, "Penyajian", chkDingin);

        panelDetailKategori.add(cardMakanan, "Makanan");
        panelDetailKategori.add(cardMinuman, "Minuman");
        detailWrapper.add(panelDetailKategori, BorderLayout.CENTER);

        bodyForm.add(detailWrapper);

        JPanel scrollContent = buatPanelScrollVertikal(bodyForm);

        JScrollPane scrollForm = new JScrollPane(scrollContent);
        scrollForm.setBorder(null);
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);
        scrollForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollForm.getVerticalScrollBar().setUnitIncrement(16);
        formCard.add(scrollForm, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        TemaUI.ModernButton btnTambah = TemaUI.buatTombolPrimary("Tambah Menu");
        TemaUI.ModernButton btnUbah = TemaUI.buatTombolNetral("Simpan Ubah");
        TemaUI.ModernButton btnHapus = TemaUI.buatTombolDangerSoft("Hapus Menu");
        TemaUI.ModernButton btnReset = TemaUI.buatTombolNetral("Reset Form");

        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);
        formCard.add(btnPanel, BorderLayout.SOUTH);

        return formCard;
    }

    private JPanel buatTabelCard() {
        TemaUI.RoundedPanel rightCard = new TemaUI.RoundedPanel(14);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel topRight = new JPanel(new BorderLayout(0, 10));
        topRight.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);
        headerRow.add(TemaUI.buatLabelSection("Daftar Menu Kafe"), BorderLayout.WEST);

        lblInfoTabel = new JLabel("Menampilkan 0 menu");
        lblInfoTabel.setFont(TemaUI.font(Font.PLAIN, 12));
        lblInfoTabel.setForeground(TEXT_MUTED);
        headerRow.add(lblInfoTabel, BorderLayout.EAST);
        topRight.add(headerRow, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);

        cmbFilterKategori = new JComboBox<>(new String[]{"Semua Kategori", "Makanan", "Minuman"});
        TemaUI.styleComboBox(cmbFilterKategori);
        cmbFilterKategori.addActionListener(e -> terapkanFilterTabel());

        txtCari = TemaUI.buatTextField(18);
        txtCari.addActionListener(e -> terapkanFilterTabel());

        TemaUI.ModernButton btnCari = TemaUI.buatTombolPrimary("Cari");
        TemaUI.ModernButton btnTampilSemua = TemaUI.buatTombolNetral("Reset");

        btnCari.addActionListener(e -> terapkanFilterTabel());
        btnTampilSemua.addActionListener(e -> {
            cmbFilterKategori.setSelectedIndex(0);
            txtCari.setText("");
            terapkanFilterTabel();
        });

        searchPanel.add(cmbFilterKategori);
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnTampilSemua);
        topRight.add(searchPanel, BorderLayout.SOUTH);

        rightCard.add(topRight, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new String[]{"Kode", "Nama Menu", "Kategori", "Harga Dasar", "Harga Akhir", "Detail", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblMenu = new JTable(modelTabel);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TemaUI.styleTable(tblMenu);
        aturTampilanKolomTabel();

        tblMenu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMuatTabel) {
                isiFormDariTabel();
            }
        });

        rightCard.add(TemaUI.buatScrollPane(tblMenu), BorderLayout.CENTER);
        return rightCard;
    }

    private void aturTampilanKolomTabel() {
        TableColumnModel cm = tblMenu.getColumnModel();
        cm.getColumn(0).setPreferredWidth(68);   // Kode
        cm.getColumn(1).setPreferredWidth(160);  // Nama
        cm.getColumn(2).setPreferredWidth(80);   // Kategori
        cm.getColumn(3).setPreferredWidth(100);  // Harga Dasar
        cm.getColumn(4).setPreferredWidth(100);  // Harga Akhir
        cm.getColumn(5).setPreferredWidth(165);  // Detail
        cm.getColumn(6).setPreferredWidth(60);   // Stok

        DefaultTableCellRenderer centerRenderer = buatCellRenderer(SwingConstants.CENTER, false);
        DefaultTableCellRenderer rightRenderer = buatCellRenderer(SwingConstants.RIGHT, true);
        DefaultTableCellRenderer stokRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(TemaUI.font(Font.BOLD, 12));
                if (!isSelected) {
                    int stok = 0;
                    try {
                        stok = Integer.parseInt(String.valueOf(value));
                    } catch (NumberFormatException ignored) {
                    }
                    if (stok == 0) {
                        c.setForeground(STOK_HABIS_FG);
                    } else if (stok <= 5) {
                        c.setForeground(STOK_TIPIS_FG);
                    } else {
                        c.setForeground(TemaUI.TEXT_PRIMARY);
                    }
                }
                return c;
            }
        };

        cm.getColumn(0).setCellRenderer(centerRenderer);
        cm.getColumn(2).setCellRenderer(centerRenderer);
        cm.getColumn(3).setCellRenderer(rightRenderer);
        cm.getColumn(4).setCellRenderer(rightRenderer);
        cm.getColumn(6).setCellRenderer(stokRenderer);
    }

    private DefaultTableCellRenderer buatCellRenderer(int align, boolean bold) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(align);
                setFont(TemaUI.font(bold ? Font.BOLD : Font.PLAIN, 12));
                if (!isSelected) {
                    c.setForeground(TemaUI.TEXT_PRIMARY);
                }
                return c;
            }
        };
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int y, String label, Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(TemaUI.buatLabelForm(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private JPanel buatPanelScrollVertikal(Component isi) {
        class VerticalScrollPanel extends JPanel implements Scrollable {
            VerticalScrollPanel() {
                super(new BorderLayout());
                setOpaque(false);
                add(isi, BorderLayout.NORTH);
            }

            @Override
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            @Override
            public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
                return 16;
            }

            @Override
            public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
                return 64;
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                return false;
            }
        }
        return new VerticalScrollPanel();
    }

    private void aturFieldSesuaiTipe() {
        String tipe = String.valueOf(cmbTipe.getSelectedItem());
        cardDetailLayout.show(panelDetailKategori, "Makanan".equals(tipe) ? "Makanan" : "Minuman");
    }

    private void perbaruiModeForm(String kodeEdit) {
        if (kodeEdit == null || kodeEdit.isEmpty()) {
            lblModeForm.setText("Mode: Tambah");
            lblModeForm.setBackground(BADGE_ADD_BG);
            lblModeForm.setForeground(BADGE_ADD_FG);
        } else {
            lblModeForm.setText("Edit: " + kodeEdit);
            lblModeForm.setBackground(BADGE_EDIT_BG);
            lblModeForm.setForeground(BADGE_EDIT_FG);
        }
    }

    private MenuItem bangunObjekMenu() throws InputTidakValidException {
        String kode = Validator.validasiTeks(txtKode.getText(), "Kode Menu");
        String nama = Validator.validasiTeks(txtNama.getText(), "Nama Menu");
        double hargaDasar = Validator.parseDoublePositif(txtHargaDasar.getText(), "Harga Dasar");
        int stok = Validator.parseIntNonNegatif(txtStok.getText(), "Stok");

        if ("Makanan".equals(cmbTipe.getSelectedItem())) {
            double biayaKemasan = Validator.parseDoubleNonNegatif(txtBiayaKemasan.getText(), "Biaya Kemasan");
            int pedas = Validator.parseIntNonNegatif(txtTingkatPedas.getText(), "Tingkat Pedas");
            return new Makanan(kode, nama, hargaDasar, stok, biayaKemasan, pedas);
        } else {
            String ukuran = String.valueOf(cmbUkuran.getSelectedItem());
            boolean dingin = chkDingin.isSelected();
            return new Minuman(kode, nama, hargaDasar, stok, ukuran, dingin);
        }
    }

    private void aksiTambah() {
        try {
            MenuItem item = bangunObjekMenu();
            menuService.tambahMenu(item);
            terapkanFilterTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan.");
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbah() {
        int baris = tblMenu.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu pada tabel terlebih dahulu.");
            return;
        }
        String kodeLama = String.valueOf(modelTabel.getValueAt(baris, 0));
        try {
            MenuItem itemBaru = bangunObjekMenu();
            menuService.ubahMenu(kodeLama, itemBaru);
            terapkanFilterTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Menu berhasil diperbarui.");
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ubah Menu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapus() {
        int baris = tblMenu.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu pada tabel yang ingin dihapus.");
            return;
        }
        String kode = String.valueOf(modelTabel.getValueAt(baris, 0));
        String nama = String.valueOf(modelTabel.getValueAt(baris, 1));
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Hapus menu \"" + nama + "\" (" + kode + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                menuService.hapusMenu(kode);
                terapkanFilterTabel();
                resetForm();
                JOptionPane.showMessageDialog(this, "Menu berhasil dihapus.");
            } catch (InputTidakValidException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Hapus", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void aksiTambahStok() {
        int baris = tblMenu.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu pada tabel yang ingin ditambah stoknya.");
            return;
        }
        String kode = String.valueOf(modelTabel.getValueAt(baris, 0));
        MenuItem item = menuService.cariByKode(kode);
        if (item == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(
                this,
                "Masukkan jumlah tambahan stok untuk \"" + item.getNama()
                        + "\" (stok saat ini: " + item.getStok() + "):",
                "Tambah Stok Menu",
                JOptionPane.PLAIN_MESSAGE);
        if (input == null) {
            return;
        }
        try {
            int qty = Validator.parseIntPositif(input, "Jumlah Tambahan Stok");
            menuService.tambahStok(kode, qty);
            terapkanFilterTabel();
            isiFormDariTabel();
            JOptionPane.showMessageDialog(
                    this,
                    "Stok \"" + item.getNama() + "\" berhasil ditambah +" + qty
                            + " (total sekarang: " + item.getStok() + ").");
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Tambah Stok", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void isiFormDariTabel() {
        int baris = tblMenu.getSelectedRow();
        if (baris == -1) {
            perbaruiModeForm(null);
            return;
        }
        String kode = String.valueOf(modelTabel.getValueAt(baris, 0));
        MenuItem item = menuService.cariByKode(kode);
        if (item == null) {
            return;
        }
        txtKode.setText(item.getKode());
        txtNama.setText(item.getNama());
        txtHargaDasar.setText(String.format("%.0f", item.getHargaDasar()));
        txtStok.setText(String.valueOf(item.getStok()));

        if (item instanceof Makanan) {
            Makanan m = (Makanan) item;
            cmbTipe.setSelectedItem("Makanan");
            txtBiayaKemasan.setText(String.format("%.0f", m.getBiayaKemasan()));
            txtTingkatPedas.setText(String.valueOf(m.getTingkatPedas()));
        } else if (item instanceof Minuman) {
            Minuman mn = (Minuman) item;
            cmbTipe.setSelectedItem("Minuman");
            cmbUkuran.setSelectedItem(mn.getUkuran());
            chkDingin.setSelected(mn.isDingin());
        }
        aturFieldSesuaiTipe();
        perbaruiModeForm(item.getKode());
    }

    private void terapkanFilterTabel() {
        String filterKategori = String.valueOf(cmbFilterKategori.getSelectedItem());
        ArrayList<MenuItem> terfilter = menuService.filterDanCari(filterKategori, txtCari.getText());
        muatTabel(terfilter);
        perbaruiStatistik();
    }

    private void perbaruiStatistik() {
        int jmlTotal = menuService.hitungJumlahMenu();
        int jmlMakanan = menuService.hitungJumlahByKategori("Makanan");
        int jmlMinuman = menuService.hitungJumlahByKategori("Minuman");
        int jmlStokTipis = menuService.hitungStokTipis(5);

        lblStatTotal.setText(String.valueOf(jmlTotal));
        lblStatMakanan.setText(String.valueOf(jmlMakanan));
        lblStatMinuman.setText(String.valueOf(jmlMinuman));
        lblStatStokTipis.setText(String.valueOf(jmlStokTipis));
        lblStatStokTipis.setForeground(jmlStokTipis > 0 ? STOK_HABIS_FG : BADGE_ADD_FG);
    }

    private void muatTabel(ArrayList<MenuItem> daftar) {
        String kodeTerpilih = null;
        int barisAktif = tblMenu.getSelectedRow();
        if (barisAktif != -1 && barisAktif < modelTabel.getRowCount()) {
            kodeTerpilih = String.valueOf(modelTabel.getValueAt(barisAktif, 0));
        }

        sedangMuatTabel = true;
        modelTabel.setRowCount(0);
        int indeksPulih = -1;
        for (int i = 0; i < daftar.size(); i++) {
            MenuItem item = daftar.get(i);
            modelTabel.addRow(new Object[]{
                    item.getKode(),
                    item.getNama(),
                    item.getClass().getSimpleName(),
                    TemaUI.formatRupiah(item.getHargaDasar()),
                    TemaUI.formatRupiah(item.hitungHargaAkhir()),
                    item.getDeskripsiKhusus(),
                    item.getStok()
            });
            if (kodeTerpilih != null && kodeTerpilih.equals(item.getKode())) {
                indeksPulih = i;
            }
        }
        if (indeksPulih != -1) {
            tblMenu.setRowSelectionInterval(indeksPulih, indeksPulih);
        }
        lblInfoTabel.setText("Menampilkan " + daftar.size() + " menu");
        sedangMuatTabel = false;
    }

    private void resetForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtHargaDasar.setText("");
        txtStok.setText("");
        txtBiayaKemasan.setText("1500");
        txtTingkatPedas.setText("0");
        cmbTipe.setSelectedIndex(0);
        cmbUkuran.setSelectedIndex(0);
        chkDingin.setSelected(true);
        tblMenu.clearSelection();
        aturFieldSesuaiTipe();
        perbaruiModeForm(null);
        txtKode.requestFocusInWindow();
    }
}