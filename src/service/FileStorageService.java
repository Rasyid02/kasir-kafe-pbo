package service;

import exception.InputTidakValidException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import model.ItemPesanan;
import model.Kasir;
import model.Makanan;
import model.MenuItem;
import model.Minuman;
import model.Transaksi;
import payment.BayarQRIS;
import payment.BayarTransfer;
import payment.BayarTunai;
import payment.MetodePembayaran;

public class FileStorageService {
    private static final String FOLDER_DATA = "data";
    private static final String FILE_MENU = FOLDER_DATA + File.separator + "menu.csv";
    private static final String FILE_TRANSAKSI = FOLDER_DATA + File.separator + "transaksi.csv";
    private static final String FILE_DETAIL = FOLDER_DATA + File.separator + "detail_transaksi.csv";

    private static void pastikanFolderAda() {
        File folder = new File(FOLDER_DATA);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private static String bersihkanTeks(String teks) {
        return teks == null ? "" : teks.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }

    public static void simpanMenu(ArrayList<MenuItem> daftarMenu) {
        pastikanFolderAda();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_MENU))) {
            writer.write("kode;nama;kategori;hargaDasar;stok;atribut1;atribut2");
            writer.newLine();
            for (MenuItem item : daftarMenu) {
                String kategori = item.getClass().getSimpleName();
                String attr1 = "";
                String attr2 = "";
                if (item instanceof Makanan) {
                    Makanan m = (Makanan) item;
                    attr1 = String.valueOf(m.getBiayaKemasan());
                    attr2 = String.valueOf(m.getTingkatPedas());
                } else if (item instanceof Minuman) {
                    Minuman mn = (Minuman) item;
                    attr1 = mn.getUkuran();
                    attr2 = String.valueOf(mn.isDingin());
                }
                writer.write(String.join(";",
                        bersihkanTeks(item.getKode()),
                        bersihkanTeks(item.getNama()),
                        kategori,
                        String.valueOf(item.getHargaDasar()),
                        String.valueOf(item.getStok()),
                        attr1,
                        attr2));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data menu ke CSV: " + e.getMessage());
        }
    }

    public static ArrayList<MenuItem> muatMenu() {
        ArrayList<MenuItem> hasil = new ArrayList<>();
        File file = new File(FILE_MENU);
        if (!file.exists()) {
            return hasil;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String baris = reader.readLine();
            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }
                String[] kolom = baris.split(";");
                if (kolom.length < 7) {
                    continue;
                }
                String kode = kolom[0];
                String nama = kolom[1];
                String kategori = kolom[2];
                double hargaDasar = Double.parseDouble(kolom[3]);
                int stok = Integer.parseInt(kolom[4]);

                if ("Makanan".equalsIgnoreCase(kategori)) {
                    double biayaKemasan = Double.parseDouble(kolom[5]);
                    int tingkatPedas = Integer.parseInt(kolom[6]);
                    hasil.add(new Makanan(kode, nama, hargaDasar, stok, biayaKemasan, tingkatPedas));
                } else if ("Minuman".equalsIgnoreCase(kategori)) {
                    String ukuran = kolom[5];
                    boolean dingin = Boolean.parseBoolean(kolom[6]);
                    hasil.add(new Minuman(kode, nama, hargaDasar, stok, ukuran, dingin));
                }
            }
        } catch (IOException | NumberFormatException | InputTidakValidException e) {
            System.err.println("Gagal memuat data menu dari CSV: " + e.getMessage());
        }
        return hasil;
    }

    public static void simpanTransaksi(ArrayList<Transaksi> daftarTransaksi) {
        pastikanFolderAda();
        try (BufferedWriter writerTrx = new BufferedWriter(new FileWriter(FILE_TRANSAKSI));
             BufferedWriter writerDetail = new BufferedWriter(new FileWriter(FILE_DETAIL))) {

            writerTrx.write("idTransaksi;waktu;idKasir;namaKasir;metodeBayar;keteranganBayar;totalTagihan;uangDiterima;kembalian");
            writerTrx.newLine();

            writerDetail.write("idTransaksi;kodeMenu;namaMenu;kategori;hargaDasar;atribut1;atribut2;jumlah");
            writerDetail.newLine();

            for (Transaksi trx : daftarTransaksi) {
                writerTrx.write(String.join(";",
                        bersihkanTeks(trx.getIdTransaksi()),
                        trx.getTanggalWaktu().toString(),
                        bersihkanTeks(trx.getKasir().getIdKasir()),
                        bersihkanTeks(trx.getKasir().getNamaKasir()),
                        bersihkanTeks(trx.getMetodePembayaran().getNamaMetode()),
                        bersihkanTeks(trx.getMetodePembayaran().getKeterangan()),
                        String.valueOf(trx.getTotalTagihan()),
                        String.valueOf(trx.getUangDiterima()),
                        String.valueOf(trx.getKembalian())));
                writerTrx.newLine();

                for (ItemPesanan item : trx.getDaftarItem()) {
                    MenuItem menu = item.getMenu();
                    String kategori = menu.getClass().getSimpleName();
                    String attr1 = "";
                    String attr2 = "";
                    if (menu instanceof Makanan) {
                        Makanan m = (Makanan) menu;
                        attr1 = String.valueOf(m.getBiayaKemasan());
                        attr2 = String.valueOf(m.getTingkatPedas());
                    } else if (menu instanceof Minuman) {
                        Minuman mn = (Minuman) menu;
                        attr1 = mn.getUkuran();
                        attr2 = String.valueOf(mn.isDingin());
                    }
                    writerDetail.write(String.join(";",
                            bersihkanTeks(trx.getIdTransaksi()),
                            bersihkanTeks(menu.getKode()),
                            bersihkanTeks(menu.getNama()),
                            kategori,
                            String.valueOf(menu.getHargaDasar()),
                            attr1,
                            attr2,
                            String.valueOf(item.getJumlah())));
                    writerDetail.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data transaksi ke CSV: " + e.getMessage());
        }
    }

    public static ArrayList<Transaksi> muatTransaksi() {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        HashMap<String, Transaksi> petaTransaksi = new HashMap<>();

        File fileTrx = new File(FILE_TRANSAKSI);
        if (!fileTrx.exists()) {
            return hasil;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fileTrx))) {
            String baris = reader.readLine();
            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }
                String[] kolom = baris.split(";");
                if (kolom.length < 8) {
                    continue;
                }
                String idTrx = kolom[0];
                LocalDateTime waktu = LocalDateTime.parse(kolom[1]);
                Kasir kasir = new Kasir(kolom[2], kolom[3], "", "");
                String keterangan;
                double uangDiterima;
                double kembalian;

                if (kolom.length >= 9) {
                    keterangan = kolom[5];
                    uangDiterima = Double.parseDouble(kolom[7]);
                    kembalian = Double.parseDouble(kolom[8]);
                } else {
                    keterangan = "";
                    uangDiterima = Double.parseDouble(kolom[6]);
                    kembalian = Double.parseDouble(kolom[7]);
                }

                MetodePembayaran metode = buatMetode(kolom[4], keterangan);
                Transaksi trx = new Transaksi(idTrx, waktu, kasir, metode);
                trx.setPembayaran(uangDiterima, kembalian);
                hasil.add(trx);
                petaTransaksi.put(idTrx, trx);
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat data transaksi dari CSV: " + e.getMessage());
        }

        File fileDetail = new File(FILE_DETAIL);
        if (fileDetail.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(fileDetail))) {
                String baris = reader.readLine();
                while ((baris = reader.readLine()) != null) {
                    if (baris.trim().isEmpty()) {
                        continue;
                    }
                    String[] kolom = baris.split(";");
                    if (kolom.length < 8) {
                        continue;
                    }
                    Transaksi trx = petaTransaksi.get(kolom[0]);
                    if (trx == null) {
                        continue;
                    }
                    String kode = kolom[1];
                    String nama = kolom[2];
                    String kategori = kolom[3];
                    double hargaDasar = Double.parseDouble(kolom[4]);
                    int jumlah = Integer.parseInt(kolom[7]);

                    MenuItem menu;
                    if ("Makanan".equalsIgnoreCase(kategori)) {
                        menu = new Makanan(kode, nama, hargaDasar, 0,
                                Double.parseDouble(kolom[5]), Integer.parseInt(kolom[6]));
                    } else {
                        menu = new Minuman(kode, nama, hargaDasar, 0,
                                kolom[5], Boolean.parseBoolean(kolom[6]));
                    }
                    trx.tambahItem(menu, jumlah);
                }
            } catch (Exception e) {
                System.err.println("Gagal memuat detail transaksi dari CSV: " + e.getMessage());
            }
        }

        for (Transaksi trx : hasil) {
            trx.setPembayaran(trx.getUangDiterima(), trx.getKembalian());
        }
        return hasil;
    }

    private static MetodePembayaran buatMetode(String namaMetode, String keterangan) {
        if ("QRIS".equalsIgnoreCase(namaMetode)) {
            return new BayarQRIS(keterangan);
        } else if ("Transfer Bank".equalsIgnoreCase(namaMetode)) {
            return new BayarTransfer(keterangan);
        }
        return new BayarTunai();
    }
}
