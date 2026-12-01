package payment;

import exception.PembayaranKurangException;
import java.util.UUID;

public class BayarQRIS implements MetodePembayaran {
    private String kodeReferensi;

    public BayarQRIS() {
        this.kodeReferensi = "QRIS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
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
