package model;

import exception.InputTidakValidException;
import exception.StokTidakCukupException;

public abstract class MenuItem {
    private String kode;
    private String nama;
    private double hargaDasar;
    private int stok;

    public MenuItem(String kode, String nama, double hargaDasar, int stok) throws InputTidakValidException {
        setKode(kode);
        setNama(nama);
        setHargaDasar(hargaDasar);
        setStok(stok);
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) throws InputTidakValidException {
        if (kode == null || kode.trim().isEmpty()) {
            throw new InputTidakValidException("Kode menu tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) throws InputTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new InputTidakValidException("Nama menu tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(double hargaDasar) throws InputTidakValidException {
        if (hargaDasar <= 0) {
            throw new InputTidakValidException("Harga dasar harus lebih dari 0.");
        }
        this.hargaDasar = hargaDasar;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) throws InputTidakValidException {
        if (stok < 0) {
            throw new InputTidakValidException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public void kurangiStok(int qty) throws StokTidakCukupException {
        if (qty <= 0) {
            throw new StokTidakCukupException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (qty > this.stok) {
            throw new StokTidakCukupException("Stok " + nama + " tidak mencukupi. Tersisa: " + stok);
        }
        this.stok -= qty;
    }

    public void tambahStok(int qty) throws InputTidakValidException {
        if (qty <= 0) {
            throw new InputTidakValidException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stok += qty;
    }

    public abstract double hitungHargaAkhir();

    public abstract String getDeskripsiKhusus();
}
