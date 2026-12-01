package model;

import exception.InputTidakValidException;

public class ItemPesanan {
    private MenuItem menu;
    private int jumlah;

    public ItemPesanan(MenuItem menu, int jumlah) throws InputTidakValidException {
        if (menu == null) {
            throw new InputTidakValidException("Menu tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new InputTidakValidException("Jumlah pesanan harus lebih dari 0.");
        }
        this.menu = menu;
        this.jumlah = jumlah;
    }

    public MenuItem getMenu() {
        return menu;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) throws InputTidakValidException {
        if (jumlah <= 0) {
            throw new InputTidakValidException("Jumlah pesanan harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public double hitungSubtotal() {
        return menu.hitungHargaAkhir() * jumlah;
    }
}
