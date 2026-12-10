package service;

import exception.InputTidakValidException;
import exception.StokTidakCukupException;
import java.util.ArrayList;
import java.util.HashMap;
import model.Makanan;
import model.MenuItem;
import model.Minuman;

public class MenuService {
    private ArrayList<MenuItem> daftarMenu;
    private HashMap<String, MenuItem> indeksMenu;

    public MenuService() {
        this.daftarMenu = new ArrayList<>();
        this.indeksMenu = new HashMap<>();
    }

    public void inisialisasiDataAwal() {
        if (!daftarMenu.isEmpty()) {
            return;
        }

        ArrayList<MenuItem> dataTersimpan = FileStorageService.muatMenu();
        if (!dataTersimpan.isEmpty()) {
            for (MenuItem item : dataTersimpan) {
                daftarMenu.add(item);
                indeksMenu.put(item.getKode(), item);
            }
            return;
        }

        try {
            tambahMenuTanpaSimpan(new Makanan("MK01", "Nasi Goreng Kafe", 25000, 15, 2000, 2));
            tambahMenuTanpaSimpan(new Makanan("MK02", "Croissant Butter", 22000, 12, 1500, 0));
            tambahMenuTanpaSimpan(new Makanan("MK03", "Kentang Goreng", 18000, 20, 1000, 1));
            tambahMenuTanpaSimpan(new Makanan("MK04", "Rice Bowl Chicken Katsu", 28000, 10, 2000, 3));
            tambahMenuTanpaSimpan(new Minuman("MN01", "Es Kopi Susu Gula Aren", 20000, 25, "Large", true));
            tambahMenuTanpaSimpan(new Minuman("MN02", "Caffe Latte", 24000, 18, "Regular", false));
            tambahMenuTanpaSimpan(new Minuman("MN03", "Matcha Latte", 25000, 15, "Large", true));
            tambahMenuTanpaSimpan(new Minuman("MN04", "Americano", 18000, 20, "Regular", true));
            FileStorageService.simpanMenu(daftarMenu);
        } catch (InputTidakValidException e) {
            throw new IllegalStateException("Gagal memuat data menu awal: " + e.getMessage());
        }
    }

    private void tambahMenuTanpaSimpan(MenuItem item) throws InputTidakValidException {
        if (item == null) {
            throw new InputTidakValidException("Objek menu tidak boleh kosong.");
        }
        if (indeksMenu.containsKey(item.getKode())) {
            throw new InputTidakValidException("Kode menu " + item.getKode() + " sudah digunakan.");
        }
        daftarMenu.add(item);
        indeksMenu.put(item.getKode(), item);
    }

    public void tambahMenu(MenuItem item) throws InputTidakValidException {
        tambahMenuTanpaSimpan(item);
        FileStorageService.simpanMenu(daftarMenu);
    }

    public boolean ubahMenu(String kode, MenuItem itemBaru) throws InputTidakValidException {
        String key = Validator.validasiTeks(kode, "Kode Menu").toUpperCase();
        if (!indeksMenu.containsKey(key)) {
            throw new InputTidakValidException("Menu dengan kode " + key + " tidak ditemukan.");
        }
        if (!key.equals(itemBaru.getKode()) && indeksMenu.containsKey(itemBaru.getKode())) {
            throw new InputTidakValidException("Kode baru " + itemBaru.getKode() + " sudah digunakan menu lain.");
        }

        for (int i = 0; i < daftarMenu.size(); i++) {
            if (daftarMenu.get(i).getKode().equals(key)) {
                daftarMenu.set(i, itemBaru);
                indeksMenu.remove(key);
                indeksMenu.put(itemBaru.getKode(), itemBaru);
                FileStorageService.simpanMenu(daftarMenu);
                return true;
            }
        }
        return false;
    }

    public boolean hapusMenu(String kode) throws InputTidakValidException {
        String key = Validator.validasiTeks(kode, "Kode Menu").toUpperCase();
        MenuItem target = indeksMenu.remove(key);
        if (target == null) {
            throw new InputTidakValidException("Menu dengan kode " + key + " tidak ditemukan.");
        }
        boolean terhapus = daftarMenu.remove(target);
        if (terhapus) {
            FileStorageService.simpanMenu(daftarMenu);
        }
        return terhapus;
    }

    public MenuItem cariByKode(String kode) {
        if (kode == null) {
            return null;
        }
        return indeksMenu.get(kode.trim().toUpperCase());
    }

    public ArrayList<MenuItem> cariByNama(String keyword) {
        ArrayList<MenuItem> hasil = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getDaftarMenu();
        }
        String kata = keyword.trim().toLowerCase();
        for (MenuItem item : daftarMenu) {
            if (item.getNama().toLowerCase().contains(kata) || item.getKode().toLowerCase().contains(kata)) {
                hasil.add(item);
            }
        }
        return hasil;
    }

    public ArrayList<MenuItem> filterDanCari(String kategori, String keyword) {
        ArrayList<MenuItem> hasilCari = cariByNama(keyword);
        if (kategori == null || kategori.trim().isEmpty()
                || "Semua Kategori".equalsIgnoreCase(kategori.trim())
                || "Semua".equalsIgnoreCase(kategori.trim())) {
            return hasilCari;
        }
        ArrayList<MenuItem> hasil = new ArrayList<>();
        for (MenuItem item : hasilCari) {
            if (item.getClass().getSimpleName().equalsIgnoreCase(kategori.trim())) {
                hasil.add(item);
            }
        }
        return hasil;
    }

    public int hitungJumlahMenu() {
        return daftarMenu.size();
    }

    public int hitungJumlahByKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            return 0;
        }
        int jumlah = 0;
        for (MenuItem item : daftarMenu) {
            if (item.getClass().getSimpleName().equalsIgnoreCase(kategori.trim())) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public int hitungStokTipis(int batasMaksimal) {
        int jumlah = 0;
        for (MenuItem item : daftarMenu) {
            if (item.getStok() <= batasMaksimal) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public ArrayList<MenuItem> getDaftarMenu() {
        return new ArrayList<>(daftarMenu);
    }

    public void kurangiStok(String kode, int qty) throws StokTidakCukupException, InputTidakValidException {
        MenuItem item = cariByKode(kode);
        if (item == null) {
            throw new InputTidakValidException("Menu dengan kode " + kode + " tidak ditemukan.");
        }
        item.kurangiStok(qty);
        FileStorageService.simpanMenu(daftarMenu);
    }

    public void tambahStok(String kode, int qty) throws InputTidakValidException {
        MenuItem item = cariByKode(kode);
        if (item == null) {
            throw new InputTidakValidException("Menu dengan kode " + kode + " tidak ditemukan.");
        }
        item.tambahStok(qty);
        FileStorageService.simpanMenu(daftarMenu);
    }
}
