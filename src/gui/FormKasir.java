package gui;

import exception.InputTidakValidException;
import exception.PembayaranKurangException;
import exception.StokTidakCukupException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import javax.swing.table.DefaultTableModel;
import model.ItemPesanan;
import model.Kasir;
import model.MenuItem;
import model.Transaksi;
import payment.BayarQRIS;
import payment.BayarTransfer;
import payment.BayarTunai;
import payment.MetodePembayaran;
import service.MenuService;
import service.TransaksiService;
import service.Validator;

public class FormKasir extends JFrame {
    private Kasir kasirAktif;
    private MenuService menuService;
    private TransaksiService transaksiService;

    private JTextField txtCariMenu;
    private JTextField txtJumlah;
    private JTable tblMenu;
    private DefaultTableModel modelMenu;

    private JTable tblKeranjang;
    private DefaultTableModel modelKeranjang;
    private JLabel lblTotalTagihan;
    private JComboBox<String> cmbMetodeBayar;
    private JTextField txtUangDiterima;

    public FormKasir(Kasir kasirAktif, MenuService menuService, TransaksiService transaksiService) {
        this.kasirAktif = kasirAktif;
        this.menuService = menuService;
        this.transaksiService = transaksiService;

        setTitle("Transaksi Kasir - " + kasirAktif.getNamaKasir());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 600);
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
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Daftar Menu Tersedia"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.add(new JLabel("Cari:"));
        txtCariMenu = new JTextField(16);
        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatTabelMenu(menuService.cariByNama(txtCariMenu.getText())));
        searchPanel.add(txtCariMenu);
        searchPanel.add(btnCari);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        modelMenu = new DefaultTableModel(
                new String[]{"Kode", "Nama", "Kategori", "Harga Akhir", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblMenu = new JTable(modelMenu);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leftPanel.add(new JScrollPane(tblMenu), BorderLayout.CENTER);

        JPanel addCartPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        addCartPanel.add(new JLabel("Jumlah:"));
        txtJumlah = new JTextField("1", 5);
        JButton btnTambahKeranjang = new JButton("Tambah ke Keranjang");
        btnTambahKeranjang.addActionListener(e -> aksiTambahKeranjang());
        addCartPanel.add(txtJumlah);
        addCartPanel.add(btnTambahKeranjang);
        leftPanel.add(addCartPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Keranjang & Pembayaran"));

        modelKeranjang = new DefaultTableModel(
                new String[]{"Kode", "Nama", "Kategori", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblKeranjang = new JTable(modelKeranjang);
        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rightPanel.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);

        JPanel cartActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnKosongkan = new JButton("Kosongkan");
        btnHapusItem.addActionListener(e -> aksiHapusKeranjang());
        btnKosongkan.addActionListener(e -> {
            transaksiService.kosongkanKeranjang();
            muatTabelKeranjang();
        });
        cartActionPanel.add(btnHapusItem);
        cartActionPanel.add(btnKosongkan);
        rightPanel.add(cartActionPanel, BorderLayout.NORTH);

        JPanel payPanel = new JPanel(new GridBagLayout());
        payPanel.setBorder(BorderFactory.createTitledBorder("Pembayaran"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTotalTagihan = new JLabel("Rp 0");
        lblTotalTagihan.setFont(new Font("SansSerif", Font.BOLD, 18));
        cmbMetodeBayar = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer Bank"});
        cmbMetodeBayar.addActionListener(e -> sesuaikanInputNominal());
        txtUangDiterima = new JTextField(14);
        JButton btnBayar = new JButton("Proses Bayar");
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBayar.addActionListener(e -> aksiProsesBayar());

        gbc.gridx = 0;
        gbc.gridy = 0;
        payPanel.add(new JLabel("Total Tagihan:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        payPanel.add(lblTotalTagihan, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        payPanel.add(new JLabel("Metode Bayar:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        payPanel.add(cmbMetodeBayar, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        payPanel.add(new JLabel("Uang Diterima (Rp):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        payPanel.add(txtUangDiterima, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        payPanel.add(btnBayar, gbc);

        rightPanel.add(payPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(460);
        splitPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(splitPane);
    }

    private MetodePembayaran ambilMetodePembayaran() {
        String pilihan = String.valueOf(cmbMetodeBayar.getSelectedItem());
        if ("QRIS".equals(pilihan)) {
            return new BayarQRIS();
        } else if ("Transfer Bank".equals(pilihan)) {
            return new BayarTransfer();
        }
        return new BayarTunai();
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
        double total = transaksiService.hitungTotalKeranjang();
        if (!"Tunai".equals(pilihan) && total > 0) {
            txtUangDiterima.setText(String.format("%.0f", total));
        } else if (total == 0) {
            txtUangDiterima.setText("");
        }
    }

    private void aksiProsesBayar() {
        try {
            MetodePembayaran metode = ambilMetodePembayaran();
            double uangDiterima = Validator.parseDoublePositif(txtUangDiterima.getText(), "Uang Diterima");
            Transaksi transaksi = transaksiService.prosesCheckout(kasirAktif, metode, uangDiterima);

            muatTabelMenu(menuService.getDaftarMenu());
            muatTabelKeranjang();
            txtUangDiterima.setText("");

            JTextArea areaStruk = new JTextArea(transaksi.formatStruk(), 18, 44);
            areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
            areaStruk.setEditable(false);
            JOptionPane.showMessageDialog(
                    this, new JScrollPane(areaStruk), "Transaksi Berhasil - " + transaksi.getIdTransaksi(),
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
                String.format("Rp %,.0f", item.hitungHargaAkhir()),
                item.getStok()
            });
            if (kodeTerpilih != null && kodeTerpilih.equals(item.getKode())) {
                indeksPulih = i;
            }
        }
        if (indeksPulih != -1) {
            tblMenu.setRowSelectionInterval(indeksPulih, indeksPulih);
        }
    }

    private void muatTabelKeranjang() {
        modelKeranjang.setRowCount(0);
        for (ItemPesanan item : transaksiService.getKeranjang()) {
            modelKeranjang.addRow(new Object[]{
                item.getMenu().getKode(),
                item.getMenu().getNama(),
                item.getMenu().getClass().getSimpleName(),
                String.format("Rp %,.0f", item.getMenu().hitungHargaAkhir()),
                item.getJumlah(),
                String.format("Rp %,.0f", item.hitungSubtotal())
            });
        }
        lblTotalTagihan.setText("Rp " + String.format("%,.0f", transaksiService.hitungTotalKeranjang()));
        sesuaikanInputNominal();
    }
}
