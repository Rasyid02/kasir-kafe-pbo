package service;

import java.util.ArrayList;
import model.Transaksi;

public class RiwayatService {
    private ArrayList<Transaksi> daftarTransaksi;
    private int nomorUrut;

    public RiwayatService() {
        this.daftarTransaksi = FileStorageService.muatTransaksi();
        this.nomorUrut = hitungNomorUrutBerikutnya();
    }

    private int hitungNomorUrutBerikutnya() {
        int maks = 0;
        for (Transaksi trx : daftarTransaksi) {
            String id = trx.getIdTransaksi();
            if (id != null && id.startsWith("TRX-")) {
                try {
                    int angka = Integer.parseInt(id.substring(4));
                    if (angka > maks) {
                        maks = angka;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return maks + 1;
    }

    public String generateIdTransaksi() {
        return String.format("TRX-%04d", nomorUrut++);
    }

    public void tambahTransaksi(Transaksi trx) {
        if (trx != null) {
            daftarTransaksi.add(trx);
            FileStorageService.simpanTransaksi(daftarTransaksi);
        }
    }

    public ArrayList<Transaksi> getSemuaTransaksi() {
        return new ArrayList<>(daftarTransaksi);
    }

    public ArrayList<Transaksi> filterByMetode(String metode) {
        if (metode == null || metode.equalsIgnoreCase("Semua") || metode.trim().isEmpty()) {
            return getSemuaTransaksi();
        }
        ArrayList<Transaksi> hasil = new ArrayList<>();
        for (Transaksi trx : daftarTransaksi) {
            if (trx.getMetodePembayaran().getNamaMetode().equalsIgnoreCase(metode.trim())) {
                hasil.add(trx);
            }
        }
        return hasil;
    }

    public ArrayList<Transaksi> filterDanCari(String metode, String keywordId) {
        ArrayList<Transaksi> hasilMetode = filterByMetode(metode);
        if (keywordId == null || keywordId.trim().isEmpty()) {
            return hasilMetode;
        }
        String kata = keywordId.trim().toLowerCase();
        ArrayList<Transaksi> hasil = new ArrayList<>();
        for (Transaksi trx : hasilMetode) {
            if (trx.getIdTransaksi().toLowerCase().contains(kata)
                    || trx.getKasir().getNamaKasir().toLowerCase().contains(kata)) {
                hasil.add(trx);
            }
        }
        return hasil;
    }

    public Transaksi cariById(String idTransaksi) {
        if (idTransaksi == null) {
            return null;
        }
        for (Transaksi trx : daftarTransaksi) {
            if (trx.getIdTransaksi().equalsIgnoreCase(idTransaksi.trim())) {
                return trx;
            }
        }
        return null;
    }

    public int hitungJumlahTransaksi() {
        return daftarTransaksi.size();
    }

    public double hitungTotalOmzet() {
        return hitungTotalOmzet(daftarTransaksi);
    }

    public double hitungTotalOmzet(ArrayList<Transaksi> daftar) {
        double total = 0;
        if (daftar == null) {
            return total;
        }
        for (Transaksi trx : daftar) {
            total += trx.getTotalTagihan();
        }
        return total;
    }

    public double hitungRataRataTransaksi() {
        if (daftarTransaksi.isEmpty()) {
            return 0;
        }
        return hitungTotalOmzet() / daftarTransaksi.size();
    }
}
