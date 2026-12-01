package model;

import exception.InputTidakValidException;

public class Minuman extends MenuItem {
    private static final double BIAYA_LARGE = 3000;
    private String ukuran;
    private boolean dingin;

    public Minuman(String kode, String nama, double hargaDasar, int stok, String ukuran, boolean dingin)
            throws InputTidakValidException {
        super(kode, nama, hargaDasar, stok);
        setUkuran(ukuran);
        this.dingin = dingin;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) throws InputTidakValidException {
        if (ukuran == null || (!ukuran.equalsIgnoreCase("Regular") && !ukuran.equalsIgnoreCase("Large"))) {
            throw new InputTidakValidException("Ukuran minuman harus Regular atau Large.");
        }
        this.ukuran = ukuran.equalsIgnoreCase("Large") ? "Large" : "Regular";
    }

    public boolean isDingin() {
        return dingin;
    }

    public void setDingin(boolean dingin) {
        this.dingin = dingin;
    }

    @Override
    public double hitungHargaAkhir() {
        double tambahan = ukuran.equalsIgnoreCase("Large") ? BIAYA_LARGE : 0;
        return getHargaDasar() + tambahan;
    }

    @Override
    public String getDeskripsiKhusus() {
        return ukuran + " / " + (dingin ? "Dingin" : "Panas");
    }
}
