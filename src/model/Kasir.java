package model;

import exception.InputTidakValidException;
import java.util.ArrayList;

public class Kasir {
    private String idKasir;
    private String namaKasir;
    private String username;
    private String password;

    public Kasir(String idKasir, String namaKasir, String username, String password) {
        this.idKasir = idKasir;
        this.namaKasir = namaKasir;
        this.username = username;
        this.password = password;
    }

    public String getIdKasir() {
        return idKasir;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public String getUsername() {
        return username;
    }

    public boolean autentikasi(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public static Kasir login(String username, String password) throws InputTidakValidException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new InputTidakValidException("Username dan password wajib diisi.");
        }

        ArrayList<Kasir> daftarKasir = new ArrayList<>();
        daftarKasir.add(new Kasir("KSR01", "Fauzi Surya Rasyid", "fauzi", "1234"));
        daftarKasir.add(new Kasir("KSR02", "Dimitri Putranto", "dimitri", "1234"));
        daftarKasir.add(new Kasir("KSR03", "Nofita", "nofita", "1234"));
        daftarKasir.add(new Kasir("KSR04", "Halwa Syahidah", "halwa", "1234"));

        for (Kasir k : daftarKasir) {
            if (k.autentikasi(username.trim(), password)) {
                return k;
            }
        }
        throw new InputTidakValidException("Username atau password salah.");
    }
}
