package service;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import model.ItemPesanan;
import model.Transaksi;

public class StrukFormatter {
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static String format(Transaksi transaksi) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("             KAFE VETERAN JAVA            \n");
        sb.append("       Jl. RS. Fatmawati, Jakarta         \n");
        sb.append("==========================================\n");
        sb.append(String.format("ID Transaksi : %s\n", transaksi.getIdTransaksi()));
        sb.append(String.format("Waktu        : %s\n", transaksi.getTanggalWaktu().format(FORMAT_WAKTU)));
        sb.append(String.format("Kasir        : %s (%s)\n",
                transaksi.getKasir().getNamaKasir(), transaksi.getKasir().getIdKasir()));
        sb.append("------------------------------------------\n");

        for (ItemPesanan item : transaksi.getDaftarItem()) {
            String kategori = item.getMenu().getClass().getSimpleName();
            sb.append(String.format("[%s] %s\n", kategori, item.getMenu().getNama()));
            sb.append(String.format("  %s\n", item.getMenu().getDeskripsiKhusus()));
            sb.append(String.format(LOCALE_ID, "  %d x Rp %,-10.0f = Rp %,12.0f\n",
                    item.getJumlah(), item.getMenu().hitungHargaAkhir(), item.hitungSubtotal()));
        }

        sb.append("------------------------------------------\n");
        sb.append(String.format(LOCALE_ID, "Total Tagihan : Rp %,15.0f\n", transaksi.getTotalTagihan()));
        sb.append(String.format("Metode Bayar  : %s\n", transaksi.getMetodePembayaran().getNamaMetode()));
        sb.append(String.format("Keterangan    : %s\n", transaksi.getMetodePembayaran().getKeterangan()));
        sb.append(String.format(LOCALE_ID, "Uang Diterima : Rp %,15.0f\n", transaksi.getUangDiterima()));
        sb.append(String.format(LOCALE_ID, "Kembalian     : Rp %,15.0f\n", transaksi.getKembalian()));
        sb.append("==========================================\n");
        sb.append("      Terima Kasih Atas Kunjungan Anda    \n");
        sb.append("==========================================\n");
        return sb.toString();
    }
}
