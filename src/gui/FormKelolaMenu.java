package gui;

import exception.InputTidakValidException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import javax.swing.table.DefaultTableModel;
import model.Makanan;
import model.MenuItem;
import model.Minuman;
import service.MenuService;
import service.Validator;

public class FormKelolaMenu extends JFrame {
    private MenuService menuService;
    private boolean sedangMuatTabel;

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<String> cmbTipe;
    private JTextField txtHargaDasar;
    private JTextField txtStok;
    private JTextField txtBiayaKemasan;
    private JTextField txtTingkatPedas;
    private JComboBox<String> cmbUkuran;
    private JCheckBox chkDingin;
    private JTextField txtCari;
    private JTable tblMenu;
    private DefaultTableModel modelTabel;

    public FormKelolaMenu(MenuService menuService) {
        this.menuService = menuService;
        setTitle("Kelola Menu Kafe");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(920, 560);
        setLocationRelativeTo(null);
        initComponents();
        aturFieldSesuaiTipe();
        muatTabel(menuService.getDaftarMenu());

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                muatTabel(menuService.cariByNama(txtCari.getText()));
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Data Menu"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKode = new JTextField(14);
        txtNama = new JTextField(14);
        cmbTipe = new JComboBox<>(new String[]{"Makanan", "Minuman"});
        cmbTipe.addActionListener(e -> aturFieldSesuaiTipe());
        txtHargaDasar = new JTextField(14);
        txtStok = new JTextField(14);
        txtBiayaKemasan = new JTextField("1500", 14);
        txtTingkatPedas = new JTextField("0", 14);
        cmbUkuran = new JComboBox<>(new String[]{"Regular", "Large"});
        chkDingin = new JCheckBox("Disajikan Dingin", true);

        int row = 0;
        tambahBarisForm(formPanel, gbc, row++, "Kode Menu:", txtKode);
        tambahBarisForm(formPanel, gbc, row++, "Nama Menu:", txtNama);
        tambahBarisForm(formPanel, gbc, row++, "Kategori:", cmbTipe);
        tambahBarisForm(formPanel, gbc, row++, "Harga Dasar (Rp):", txtHargaDasar);
        tambahBarisForm(formPanel, gbc, row++, "Stok:", txtStok);
        tambahBarisForm(formPanel, gbc, row++, "Biaya Kemasan (Makanan):", txtBiayaKemasan);
        tambahBarisForm(formPanel, gbc, row++, "Tingkat Pedas 0-5:", txtTingkatPedas);
        tambahBarisForm(formPanel, gbc, row++, "Ukuran (Minuman):", cmbUkuran);
        tambahBarisForm(formPanel, gbc, row++, "Suhu (Minuman):", chkDingin);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchPanel.add(new JLabel("Cari Menu:"));
        txtCari = new JTextField(20);
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Tampil Semua");
        btnCari.addActionListener(e -> muatTabel(menuService.cariByNama(txtCari.getText())));
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            muatTabel(menuService.getDaftarMenu());
        });
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnTampilSemua);
        rightPanel.add(searchPanel, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new String[]{"Kode", "Nama", "Kategori", "Harga Dasar", "Harga Akhir", "Detail", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblMenu = new JTable(modelTabel);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMenu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMuatTabel) {
                isiFormDariTabel();
            }
        });

        rightPanel.add(new JScrollPane(tblMenu), BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int y, String label, java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void aturFieldSesuaiTipe() {
        boolean isMakanan = "Makanan".equals(cmbTipe.getSelectedItem());
        txtBiayaKemasan.setEnabled(isMakanan);
        txtTingkatPedas.setEnabled(isMakanan);
        cmbUkuran.setEnabled(!isMakanan);
        chkDingin.setEnabled(!isMakanan);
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
            muatTabel(menuService.getDaftarMenu());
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
            muatTabel(menuService.getDaftarMenu());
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
        int konfirmasi = JOptionPane.showConfirmDialog(
                this, "Hapus menu berkode " + kode + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                menuService.hapusMenu(kode);
                muatTabel(menuService.getDaftarMenu());
                resetForm();
                JOptionPane.showMessageDialog(this, "Menu berhasil dihapus.");
            } catch (InputTidakValidException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Hapus", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void isiFormDariTabel() {
        int baris = tblMenu.getSelectedRow();
        if (baris == -1) {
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
                String.format("Rp %,.0f", item.getHargaDasar()),
                String.format("Rp %,.0f", item.hitungHargaAkhir()),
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
    }
}
