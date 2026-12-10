package service;

import exception.InputTidakValidException;
import exception.PembayaranKurangException;
import exception.StokTidakCukupException;
import java.util.ArrayList;
import model.ItemPesanan;
import model.Kasir;
import model.MenuItem;
import model.Transaksi;
import payment.BayarQRIS;
import payment.BayarTransfer;
import payment.BayarTunai;
import payment.MetodePembayaran;

public class TransaksiService {
    private MenuService menuService;
    private RiwayatService riwayatService;
    private ArrayList<ItemPesanan> keranjang;

    public TransaksiService(MenuService menuService, RiwayatService riwayatService) {
        this.menuService = menuService;
        this.riwayatService = riwayatService;
        this.keranjang = new ArrayList<>();
    }

    public void tambahKeKeranjang(MenuItem item, int qty)
            throws InputTidakValidException, StokTidakCukupException {
        if (item == null) {
            throw new InputTidakValidException("Pilih menu terlebih dahulu.");
        }
        if (qty <= 0) {
            throw new InputTidakValidException("Jumlah pesanan harus lebih dari 0.");
        }

        for (ItemPesanan pesanan : keranjang) {
            if (pesanan.getMenu().getKode().equals(item.getKode())) {
                int totalBaru = pesanan.getJumlah() + qty;
                if (totalBaru > item.getStok()) {
                    throw new StokTidakCukupException(
                            "Total pesanan " + item.getNama() + " melebihi stok (" + item.getStok() + ").");
                }
                pesanan.setJumlah(totalBaru);
                return;
            }
        }

        if (qty > item.getStok()) {
            throw new StokTidakCukupException(
                    "Stok " + item.getNama() + " tidak mencukupi. Tersisa: " + item.getStok());
        }
        keranjang.add(new ItemPesanan(item, qty));
    }

    public void hapusDariKeranjang(int index) throws InputTidakValidException {
        if (index < 0 || index >= keranjang.size()) {
            throw new InputTidakValidException("Pilih item di keranjang yang akan dihapus.");
        }
        keranjang.remove(index);
    }

    public void kosongkanKeranjang() {
        keranjang.clear();
    }

    public ArrayList<ItemPesanan> getKeranjang() {
        return new ArrayList<>(keranjang);
    }

    public double hitungTotalKeranjang() {
        double total = 0;
        for (ItemPesanan item : keranjang) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public MetodePembayaran buatMetodePembayaran(String namaMetode) {
        if ("QRIS".equalsIgnoreCase(namaMetode)) {
            return new BayarQRIS();
        } else if ("Transfer Bank".equalsIgnoreCase(namaMetode)) {
            return new BayarTransfer();
        }
        return new BayarTunai();
    }

    public Transaksi prosesCheckout(Kasir kasir, MetodePembayaran metode, double uangDiterima)
            throws StokTidakCukupException, PembayaranKurangException, InputTidakValidException {
        if (keranjang.isEmpty()) {
            throw new InputTidakValidException("Keranjang belanja masih kosong.");
        }
        if (metode == null) {
            throw new InputTidakValidException("Metode pembayaran belum dipilih.");
        }

        for (ItemPesanan item : keranjang) {
            MenuItem menu = menuService.cariByKode(item.getMenu().getKode());
            if (menu == null || item.getJumlah() > menu.getStok()) {
                throw new StokTidakCukupException("Stok " + item.getMenu().getNama() + " tidak mencukupi.");
            }
        }

        double totalTagihan = hitungTotalKeranjang();
        double kembalian = metode.prosesPembayaran(totalTagihan, uangDiterima);

        String idTransaksi = riwayatService.generateIdTransaksi();
        Transaksi transaksi = new Transaksi(idTransaksi, kasir, metode);

        for (ItemPesanan item : keranjang) {
            menuService.kurangiStok(item.getMenu().getKode(), item.getJumlah());
            transaksi.tambahItem(item.getMenu(), item.getJumlah());
        }

        transaksi.setPembayaran(uangDiterima, kembalian);
        riwayatService.tambahTransaksi(transaksi);
        kosongkanKeranjang();
        return transaksi;
    }
}
