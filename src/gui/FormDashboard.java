package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.Kasir;
import service.MenuService;
import service.RiwayatService;
import service.TransaksiService;

public class FormDashboard extends JFrame {
    private Kasir kasirAktif;
    private MenuService menuService;
    private RiwayatService riwayatService;
    private TransaksiService transaksiService;

    private JLabel lblJumlahMenu;
    private JLabel lblJumlahTransaksi;
    private JLabel lblTotalOmzet;

    public FormDashboard(Kasir kasirAktif) {
        this.kasirAktif = kasirAktif;
        this.menuService = new MenuService();
        this.menuService.inisialisasiDataAwal();
        this.riwayatService = new RiwayatService();
        this.transaksiService = new TransaksiService(menuService, riwayatService);

        setTitle("Dashboard Utama - Sistem Kasir Kafe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(640, 420);
        setLocationRelativeTo(null);
        initComponents();
        perbaruiRingkasan();

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                perbaruiRingkasan();
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        JLabel lblJudul = new JLabel("DASHBOARD KASIR KAFE", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel lblKasir = new JLabel(
                "Kasir Aktif: " + kasirAktif.getNamaKasir() + " (" + kasirAktif.getIdKasir() + ")",
                SwingConstants.CENTER);
        lblKasir.setFont(new Font("SansSerif", Font.PLAIN, 13));
        headerPanel.add(lblJudul);
        headerPanel.add(lblKasir);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        lblJumlahMenu = buatKartuStatistik(statsPanel, "Total Menu");
        lblJumlahTransaksi = buatKartuStatistik(statsPanel, "Transaksi Selesai");
        lblTotalOmzet = buatKartuStatistik(statsPanel, "Total Omzet");
        centerPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel(new GridLayout(2, 2, 14, 14));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnKelolaMenu = buatTombolNavigasi("Kelola Menu Kafe");
        btnKelolaMenu.addActionListener(e -> new FormKelolaMenu(menuService).setVisible(true));

        JButton btnKasir = buatTombolNavigasi("Transaksi Kasir");
        btnKasir.addActionListener(e -> new FormKasir(kasirAktif, menuService, transaksiService).setVisible(true));

        JButton btnRiwayat = buatTombolNavigasi("Riwayat & Cetak Struk");
        btnRiwayat.addActionListener(e -> new FormRiwayat(riwayatService).setVisible(true));

        JButton btnLogout = buatTombolNavigasi("Logout");
        btnLogout.addActionListener(e -> prosesLogout());

        navPanel.add(btnKelolaMenu);
        navPanel.add(btnKasir);
        navPanel.add(btnRiwayat);
        navPanel.add(btnLogout);
        centerPanel.add(navPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JLabel buatKartuStatistik(JPanel parent, String judul) {
        JPanel card = new JPanel(new GridLayout(2, 1, 2, 2));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel lblNilai = new JLabel("0", SwingConstants.CENTER);
        lblNilai.setFont(new Font("SansSerif", Font.BOLD, 16));
        card.add(lblJudul);
        card.add(lblNilai);
        parent.add(card);
        return lblNilai;
    }

    private JButton buatTombolNavigasi(String teks) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(200, 55));
        return btn;
    }

    private void perbaruiRingkasan() {
        lblJumlahMenu.setText(String.valueOf(menuService.getDaftarMenu().size()));
        lblJumlahTransaksi.setText(String.valueOf(riwayatService.hitungJumlahTransaksi()));
        lblTotalOmzet.setText("Rp " + String.format("%,.0f", riwayatService.hitungTotalOmzet()));
    }

    private void prosesLogout() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this, "Yakin ingin logout dari sesi kasir?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            new FormLogin().setVisible(true);
            dispose();
        }
    }
}
