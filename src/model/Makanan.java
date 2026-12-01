package model;

import exception.InputTidakValidException;

public class Makanan extends MenuItem {
    private double biayaKemasan;
    private int tingkatPedas;

    public Makanan(String kode, String nama, double hargaDasar, int stok, double biayaKemasan, int tingkatPedas)
            throws InputTidakValidException {
        super(kode, nama, hargaDasar, stok);
        setBiayaKemasan(biayaKemasan);
        setTingkatPedas(tingkatPedas);
    }

    public double getBiayaKemasan() {
        return biayaKemasan;
    }

    public void setBiayaKemasan(double biayaKemasan) throws InputTidakValidException {
        if (biayaKemasan < 0) {
            throw new InputTidakValidException("Biaya kemasan tidak boleh negatif.");
        }
        this.biayaKemasan = biayaKemasan;
    }

    public int getTingkatPedas() {
        return tingkatPedas;
    }

    public void setTingkatPedas(int tingkatPedas) throws InputTidakValidException {
        if (tingkatPedas < 0 || tingkatPedas > 5) {
            throw new InputTidakValidException("Tingkat pedas harus antara 0 sampai 5.");
        }
        this.tingkatPedas = tingkatPedas;
    }

    @Override
    public double hitungHargaAkhir() {
        return getHargaDasar() + biayaKemasan;
    }

    @Override
    public String getDeskripsiKhusus() {
        return "Pedas Lv." + tingkatPedas + " (Kemasan +Rp" + String.format("%.0f", biayaKemasan) + ")";
    }
}
