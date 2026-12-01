package payment;

import exception.PembayaranKurangException;
import java.util.UUID;

public class BayarQRIS implements MetodePembayaran {
    private String kodeReferensi;

    public BayarQRIS() {
        this.kodeReferensi = "QRIS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public BayarQRIS(String kodeReferensi) {
        if (kodeReferensi == null || kodeReferensi.trim().isEmpty()) {
            this.kodeReferensi = "QRIS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } else {
            String bersih = kodeReferensi.trim();
            if (bersih.startsWith("Ref:")) {
                bersih = bersih.substring(4).trim();
            }
            this.kodeReferensi = bersih;
        }
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public double prosesPembayaran(double totalTagihan, double uangDiterima) throws PembayaranKurangException {
        if (uangDiterima < totalTagihan) {
            throw new PembayaranKurangException("Nominal QRIS harus sesuai atau minimal sebesar total tagihan.");
        }
        return 0;
    }

    @Override
    public String getKeterangan() {
        return "Ref: " + kodeReferensi;
    }
}
