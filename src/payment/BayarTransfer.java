package payment;

import exception.PembayaranKurangException;
import java.util.UUID;

public class BayarTransfer implements MetodePembayaran {
    private String kodeReferensi;

    public BayarTransfer() {
        this.kodeReferensi = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank";
    }

    @Override
    public double prosesPembayaran(double totalTagihan, double uangDiterima) throws PembayaranKurangException {
        if (uangDiterima < totalTagihan) {
            throw new PembayaranKurangException("Nominal transfer kurang dari total tagihan.");
        }
        return 0;
    }

    @Override
    public String getKeterangan() {
        return "Ref: " + kodeReferensi;
    }
}
