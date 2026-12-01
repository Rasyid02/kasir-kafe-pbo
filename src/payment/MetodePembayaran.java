package payment;

import exception.PembayaranKurangException;

public interface MetodePembayaran {
    String getNamaMetode();

    double prosesPembayaran(double totalTagihan, double uangDiterima) throws PembayaranKurangException;

    String getKeterangan();
}
