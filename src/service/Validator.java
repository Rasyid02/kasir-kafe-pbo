package service;

import exception.InputTidakValidException;

public class Validator {
    public static String validasiTeks(String input, String namaField) throws InputTidakValidException {
        if (input == null || input.trim().isEmpty()) {
            throw new InputTidakValidException(namaField + " tidak boleh kosong.");
        }
        return input.trim();
    }

    public static double parseDoublePositif(String input, String namaField) throws InputTidakValidException {
        validasiTeks(input, namaField);
        try {
            double nilai = Double.parseDouble(input.trim());
            if (nilai <= 0) {
                throw new InputTidakValidException(namaField + " harus lebih dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new InputTidakValidException(namaField + " harus berupa angka yang valid.");
        }
    }

    public static double parseDoubleNonNegatif(String input, String namaField) throws InputTidakValidException {
        validasiTeks(input, namaField);
        try {
            double nilai = Double.parseDouble(input.trim());
            if (nilai < 0) {
                throw new InputTidakValidException(namaField + " tidak boleh negatif.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new InputTidakValidException(namaField + " harus berupa angka yang valid.");
        }
    }

    public static int parseIntPositif(String input, String namaField) throws InputTidakValidException {
        validasiTeks(input, namaField);
        try {
            int nilai = Integer.parseInt(input.trim());
            if (nilai <= 0) {
                throw new InputTidakValidException(namaField + " harus bilangan bulat lebih dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new InputTidakValidException(namaField + " harus berupa bilangan bulat.");
        }
    }

    public static int parseIntNonNegatif(String input, String namaField) throws InputTidakValidException {
        validasiTeks(input, namaField);
        try {
            int nilai = Integer.parseInt(input.trim());
            if (nilai < 0) {
                throw new InputTidakValidException(namaField + " tidak boleh negatif.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new InputTidakValidException(namaField + " harus berupa bilangan bulat.");
        }
    }
}
