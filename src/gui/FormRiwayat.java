package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.Transaksi;
import service.RiwayatService;

public class FormRiwayat extends JFrame {
    private static final String NAMA_KAFE = "Kafe Veteran Java";
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final String PLACEHOLDER_STRUK =
            "\n  Pilih salah satu transaksi pada tabel di kiri\n  untuk melihat pratinjau struk pembayaran.";

    private static final Color TEXT_MUTED = new Color(108, 117, 125);
    private static final Color BORDER_SOFT = new Color(224, 228, 234);
    private static final Color KERTAS_STRUK = new Color(252, 251, 247);
    private static final Color BADGE_BG = new Color(235, 242, 250);

    private final RiwayatService riwayatService;
    private boolean sedangMuatTabel;

    private JLabel lblTotalTransaksi;
    private JLabel lblTotalOmzet;
    private JLabel lblRingkasanFilter;
    private JLabel lblInfoTabel;
    private JLabel lblBadgeStruk;

    private JComboBox<String> cmbFilterMetode;
    private JTextField txtCariId;
    private JTable tblRiwayat;
    private DefaultTableModel modelTabel;
    private JTextArea txtStruk;

    public FormRiwayat(RiwayatService riwayatService) {
        this.riwayatService = riwayatService;
        setTitle("Riwayat Transaksi — " + NAMA_KAFE);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 660);
        setMinimumSize(new Dimension(940, 560));
        setLocationRelativeTo(null);

        initComponents();
        muatTabel(riwayatService.getSemuaTransaksi());

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                terapkanFilter();
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBackground(TemaUI.BG_MAIN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // 1. Bagian Atas: Header + Kartu Ringkasan + Filter
        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setOpaque(false);
        northContainer.add(buatHeaderDanStatPanel(), BorderLayout.NORTH);
        northContainer.add(buatFilterCard(), BorderLayout.SOUTH);
        mainPanel.add(northContainer, BorderLayout.NORTH);

        // 2. Bagian Tengah: Split Pane (Tabel Riwayat + Pratinjau Struk)
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buatTabelCard(),
                buatStrukCard()
        );
        splitPane.setDividerLocation(640);
        splitPane.setResizeWeight(0.62);
        TemaUI.styleSplitPane(splitPane);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel buatHeaderDanStatPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel("Riwayat Transaksi & Struk");
        lblJudul.setFont(TemaUI.font(Font.BOLD, 18));
        lblJudul.setForeground(TemaUI.TEXT_PRIMARY);

        JLabel lblSub = new JLabel(NAMA_KAFE + "  •  Rekap penjualan dan pratinjau struk kasir");
        lblSub.setFont(TemaUI.font(Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        titleBox.add(lblJudul);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(lblSub);
        titleRow.add(titleBox, BorderLayout.WEST);
        wrapper.add(titleRow, BorderLayout.NORTH);

        // 3 Kartu Ringkasan
        JPanel statRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statRow.setOpaque(false);

        lblTotalTransaksi = buatLabelAngkaStat(TemaUI.TEXT_PRIMARY);
        lblTotalOmzet = buatLabelAngkaStat(TemaUI.PRIMARY);
        lblRingkasanFilter = buatLabelAngkaStat(TemaUI.TEXT_PRIMARY);

        statRow.add(buatStatCard("Total Transaksi (Keseluruhan)", lblTotalTransaksi));
        statRow.add(buatStatCard("Total Omzet (Keseluruhan)", lblTotalOmzet));
        statRow.add(buatStatCard("Subtotal Hasil Filter", lblRingkasanFilter));

        wrapper.add(statRow, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel buatLabelAngkaStat(Color warna) {
        JLabel lbl = new JLabel("-");
        lbl.setFont(TemaUI.font(Font.BOLD, 17));
        lbl.setForeground(warna);
        return lbl;
    }

    private JPanel buatStatCard(String judul, JLabel lblNilai) {
        TemaUI.RoundedPanel card = new TemaUI.RoundedPanel(12);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(TemaUI.font(Font.PLAIN, 11));
        lblJudul.setForeground(TEXT_MUTED);

        card.add(lblJudul);
        card.add(Box.createVerticalStrut(4));
        card.add(lblNilai);
        return card;
    }

    private JPanel buatFilterCard() {
        TemaUI.RoundedPanel filterCard = new TemaUI.RoundedPanel(14);
        filterCard.setLayout(new BorderLayout(12, 0));
        filterCard.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);

        filterPanel.add(TemaUI.buatLabelForm("Metode Bayar:"));
        cmbFilterMetode = new JComboBox<>(new String[]{"Semua", "Tunai", "QRIS", "Transfer Bank"});
        TemaUI.styleComboBox(cmbFilterMetode);
        cmbFilterMetode.addActionListener(e -> terapkanFilter());
        filterPanel.add(cmbFilterMetode);

        filterPanel.add(Box.createHorizontalStrut(6));
        filterPanel.add(TemaUI.buatLabelForm("Cari ID / Kasir:"));
        txtCariId = TemaUI.buatTextField(18);
        txtCariId.addActionListener(e -> terapkanFilter());
        filterPanel.add(txtCariId);

        TemaUI.ModernButton btnFilter = TemaUI.buatTombolPrimary("Cari");
        TemaUI.ModernButton btnReset = TemaUI.buatTombolNetral("Reset");

        btnFilter.addActionListener(e -> terapkanFilter());
        btnReset.addActionListener(e -> {
            cmbFilterMetode.setSelectedIndex(0);
            txtCariId.setText("");
            muatTabel(riwayatService.getSemuaTransaksi());
        });

        filterPanel.add(btnFilter);
        filterPanel.add(btnReset);

        filterCard.add(filterPanel, BorderLayout.WEST);
        return filterCard;
    }

    private JPanel buatTabelCard() {
        TemaUI.RoundedPanel tableCard = new TemaUI.RoundedPanel(14);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(TemaUI.buatLabelSection("Daftar Transaksi"), BorderLayout.WEST);

        lblInfoTabel = new JLabel("0 transaksi");
        lblInfoTabel.setFont(TemaUI.font(Font.PLAIN, 12));
        lblInfoTabel.setForeground(TEXT_MUTED);
        headerRow.add(lblInfoTabel, BorderLayout.EAST);
        tableCard.add(headerRow, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new String[]{"ID Transaksi", "Waktu", "Kasir", "Metode Bayar", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblRiwayat = new JTable(modelTabel);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TemaUI.styleTable(tblRiwayat);
        aturTampilanKolomTabel();

        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMuatTabel) {
                tampilkanStrukTerpilih();
            }
        });

        tableCard.add(TemaUI.buatScrollPane(tblRiwayat), BorderLayout.CENTER);
        return tableCard;
    }

    private void aturTampilanKolomTabel() {
        TableColumnModel cm = tblRiwayat.getColumnModel();
        cm.getColumn(0).setPreferredWidth(115); // ID
        cm.getColumn(1).setPreferredWidth(125); // Waktu
        cm.getColumn(2).setPreferredWidth(110); // Kasir
        cm.getColumn(3).setPreferredWidth(105); // Metode
        cm.getColumn(4).setPreferredWidth(115); // Total

        DefaultTableCellRenderer centerRenderer = buatCellRenderer(SwingConstants.CENTER, false);
        DefaultTableCellRenderer idRenderer = buatCellRenderer(SwingConstants.CENTER, true);
        DefaultTableCellRenderer totalRenderer = buatCellRenderer(SwingConstants.RIGHT, true);

        cm.getColumn(0).setCellRenderer(idRenderer);
        cm.getColumn(1).setCellRenderer(centerRenderer);
        cm.getColumn(3).setCellRenderer(centerRenderer);
        cm.getColumn(4).setCellRenderer(totalRenderer);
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

    private JPanel buatStrukCard() {
        TemaUI.RoundedPanel strukCard = new TemaUI.RoundedPanel(14);
        strukCard.setLayout(new BorderLayout(0, 10));
        strukCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel headerStruk = new JPanel(new BorderLayout(8, 0));
        headerStruk.setOpaque(false);
        headerStruk.add(TemaUI.buatLabelSection("Pratinjau Struk"), BorderLayout.WEST);

        lblBadgeStruk = new JLabel("Belum dipilih");
        lblBadgeStruk.setFont(TemaUI.font(Font.BOLD, 11));
        lblBadgeStruk.setForeground(TemaUI.PRIMARY);
        lblBadgeStruk.setBackground(BADGE_BG);
        lblBadgeStruk.setOpaque(true);
        lblBadgeStruk.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        headerStruk.add(lblBadgeStruk, BorderLayout.EAST);
        strukCard.add(headerStruk, BorderLayout.NORTH);

        txtStruk = new JTextArea();
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStruk.setForeground(TemaUI.TEXT_PRIMARY);
        txtStruk.setBackground(KERTAS_STRUK);
        txtStruk.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        txtStruk.setEditable(false);
        txtStruk.setText(PLACEHOLDER_STRUK);

        strukCard.add(TemaUI.buatScrollPane(txtStruk), BorderLayout.CENTER);

        JPanel footerStruk = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerStruk.setOpaque(false);
        TemaUI.ModernButton btnSalin = TemaUI.buatTombolNetral("Salin Teks Struk");
        btnSalin.addActionListener(e -> aksiSalinStruk());
        footerStruk.add(btnSalin);
        strukCard.add(footerStruk, BorderLayout.SOUTH);

        return strukCard;
    }

    private void aksiSalinStruk() {
        if (tblRiwayat.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu untuk menyalin struk.");
            return;
        }
        StringSelection selection = new StringSelection(txtStruk.getText());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
        JOptionPane.showMessageDialog(this, "Teks struk berhasil disalin ke clipboard.");
    }

    private void terapkanFilter() {
        String metode = String.valueOf(cmbFilterMetode.getSelectedItem());
        String keyword = txtCariId.getText();
        muatTabel(riwayatService.filterDanCari(metode, keyword));
    }

    private void muatTabel(ArrayList<Transaksi> daftar) {
        String idTerpilih = null;
        int barisAktif = tblRiwayat.getSelectedRow();
        if (barisAktif != -1 && barisAktif < modelTabel.getRowCount()) {
            idTerpilih = String.valueOf(modelTabel.getValueAt(barisAktif, 0));
        }

        sedangMuatTabel = true;
        modelTabel.setRowCount(0);
        int indeksPulih = -1;
        double subtotalFilter = 0;

        for (int i = 0; i < daftar.size(); i++) {
            Transaksi trx = daftar.get(i);
            subtotalFilter += trx.getTotalTagihan();
            modelTabel.addRow(new Object[]{
                    trx.getIdTransaksi(),
                    trx.getTanggalWaktu().format(FORMAT_WAKTU),
                    trx.getKasir().getNamaKasir(),
                    trx.getMetodePembayaran().getNamaMetode(),
                    String.format("Rp %,.0f", trx.getTotalTagihan())
            });
            if (idTerpilih != null && idTerpilih.equals(trx.getIdTransaksi())) {
                indeksPulih = i;
            }
        }

        if (indeksPulih != -1) {
            tblRiwayat.setRowSelectionInterval(indeksPulih, indeksPulih);
        }
        sedangMuatTabel = false;

        if (indeksPulih != -1) {
            tampilkanStrukTerpilih();
        } else {
            resetPratinjauStruk();
        }

        lblInfoTabel.setText("Menampilkan " + daftar.size() + " transaksi");
        lblTotalTransaksi.setText(riwayatService.hitungJumlahTransaksi() + " Transaksi");
        lblTotalOmzet.setText(String.format("Rp %,.0f", riwayatService.hitungTotalOmzet()));
        lblRingkasanFilter.setText(String.format("Rp %,.0f (%d)", subtotalFilter, daftar.size()));
    }

    private void tampilkanStrukTerpilih() {
        int baris = tblRiwayat.getSelectedRow();
        if (baris == -1) {
            resetPratinjauStruk();
            return;
        }
        String id = String.valueOf(modelTabel.getValueAt(baris, 0));
        Transaksi trx = riwayatService.cariById(id);
        if (trx != null) {
            lblBadgeStruk.setText(trx.getIdTransaksi());
            txtStruk.setText(trx.formatStruk());
            txtStruk.setCaretPosition(0);
        }
    }

    private void resetPratinjauStruk() {
        lblBadgeStruk.setText("Belum dipilih");
        txtStruk.setText(PLACEHOLDER_STRUK);
        txtStruk.setCaretPosition(0);
    }
}