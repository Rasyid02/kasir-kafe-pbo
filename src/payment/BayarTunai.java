package payment;

import exception.PembayaranKurangException;

public class BayarTunai implements MetodePembayaran {
    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public double prosesPembayaran(double totalTagihan, double uangDiterima) throws PembayaranKurangException {
        if (uangDiterima < totalTagihan) {
            double kurang = totalTagihan - uangDiterima;
            throw new PembayaranKurangException(
                    "Uang tunai kurang sebesar Rp " + String.format("%,.0f", kurang));
        }
        return uangDiterima - totalTagihan;
    }

    @Override
    public String getKeterangan() {
        return "Pembayaran tunai di kasir";
    }
}
