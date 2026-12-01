package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Transaksi;
import service.RiwayatService;

public class FormRiwayat extends JFrame {
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private RiwayatService riwayatService;

    private JLabel lblRingkasan;
    private JComboBox<String> cmbFilterMetode;
    private JTextField txtCariId;
    private JTable tblRiwayat;
    private DefaultTableModel modelTabel;
    private JTextArea txtStruk;

    public FormRiwayat(RiwayatService riwayatService) {
        this.riwayatService = riwayatService;
        setTitle("Riwayat Transaksi & Pratinjau Struk");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 560);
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
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        lblRingkasan = new JLabel();
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(lblRingkasan, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.add(new JLabel("Filter Metode:"));
        cmbFilterMetode = new JComboBox<>(new String[]{"Semua", "Tunai", "QRIS", "Transfer Bank"});
        cmbFilterMetode.addActionListener(e -> terapkanFilter());
        filterPanel.add(cmbFilterMetode);

        filterPanel.add(new JLabel("Cari ID / Kasir:"));
        txtCariId = new JTextField(16);
        JButton btnFilter = new JButton("Cari");
        JButton btnReset = new JButton("Reset");
        btnFilter.addActionListener(e -> terapkanFilter());
        btnReset.addActionListener(e -> {
            cmbFilterMetode.setSelectedIndex(0);
            txtCariId.setText("");
            muatTabel(riwayatService.getSemuaTransaksi());
        });
        filterPanel.add(txtCariId);
        filterPanel.add(btnFilter);
        filterPanel.add(btnReset);

        topPanel.add(filterPanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        modelTabel = new DefaultTableModel(
                new String[]{"ID Transaksi", "Waktu", "Kasir", "Metode Bayar", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblRiwayat = new JTable(modelTabel);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanStrukTerpilih();
            }
        });

        txtStruk = new JTextArea();
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStruk.setEditable(false);
        txtStruk.setText("Pilih salah satu transaksi pada tabel untuk melihat pratinjau struk.");

        JScrollPane scrollStruk = new JScrollPane(txtStruk);
        scrollStruk.setBorder(BorderFactory.createTitledBorder("Pratinjau Struk"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tblRiwayat), scrollStruk);
        splitPane.setDividerLocation(520);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);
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

        modelTabel.setRowCount(0);
        int indeksPulih = -1;
        for (int i = 0; i < daftar.size(); i++) {
            Transaksi trx = daftar.get(i);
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
        lblRingkasan.setText(String.format(
                "Total Transaksi: %d   |   Total Omzet: Rp %,.0f",
                riwayatService.hitungJumlahTransaksi(),
                riwayatService.hitungTotalOmzet()));
    }

    private void tampilkanStrukTerpilih() {
        int baris = tblRiwayat.getSelectedRow();
        if (baris == -1) {
            return;
        }
        String id = String.valueOf(modelTabel.getValueAt(baris, 0));
        Transaksi trx = riwayatService.cariById(id);
        if (trx != null) {
            txtStruk.setText(trx.formatStruk());
            txtStruk.setCaretPosition(0);
        }
    }
}
