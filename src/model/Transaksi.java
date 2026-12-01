package model;

import exception.InputTidakValidException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import payment.MetodePembayaran;
import service.Printable;
import service.StrukFormatter;

public class Transaksi implements Printable {
    private String idTransaksi;
    private LocalDateTime tanggalWaktu;
    private Kasir kasir;
    private ArrayList<ItemPesanan> daftarItem;
    private MetodePembayaran metodePembayaran;
    private double totalTagihan;
    private double uangDiterima;
    private double kembalian;

    public Transaksi(String idTransaksi, Kasir kasir, MetodePembayaran metodePembayaran) {
        this(idTransaksi, LocalDateTime.now(), kasir, metodePembayaran);
    }

    public Transaksi(String idTransaksi, LocalDateTime tanggalWaktu, Kasir kasir, MetodePembayaran metodePembayaran) {
        this.idTransaksi = idTransaksi;
        this.tanggalWaktu = tanggalWaktu;
        this.kasir = kasir;
        this.daftarItem = new ArrayList<>();
        this.metodePembayaran = metodePembayaran;
    }

    public void tambahItem(MenuItem menu, int jumlah) throws InputTidakValidException {
        daftarItem.add(new ItemPesanan(menu, jumlah));
        this.totalTagihan = hitungTotal();
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemPesanan item : daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public void setPembayaran(double uangDiterima, double kembalian) {
        this.totalTagihan = hitungTotal();
        this.uangDiterima = uangDiterima;
        this.kembalian = kembalian;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDateTime getTanggalWaktu() {
        return tanggalWaktu;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public ArrayList<ItemPesanan> getDaftarItem() {
        return new ArrayList<>(daftarItem);
    }

    public MetodePembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public double getTotalTagihan() {
        return totalTagihan;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    @Override
    public String formatStruk() {
        return StrukFormatter.format(this);
    }
}
