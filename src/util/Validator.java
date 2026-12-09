package util;

import java.util.regex.Pattern;

/** Controlli di formato usati dai service. */
public final class Validator {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+?[0-9(][0-9 .\\-/()]*$");

    private Validator() {
    }

    public static boolean vuoto(String s) {
        return s == null || s.isBlank();
    }

    /** Restituisce il testo senza spazi ai lati; null diventa stringa vuota. */
    public static String pulisci(String s) {
        return s == null ? "" : s.trim();
    }

    public static boolean emailValida(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    /** Ammette +, spazi, trattini, parentesi; richiede da 6 a 15 cifre. */
    public static boolean telefonoValido(String telefono) {
        if (telefono == null || !TELEFONO.matcher(telefono.trim()).matches()) {
            return false;
        }
        int cifre = soloCifre(telefono).length();
        return cifre >= 6 && cifre <= 15;
    }

    public static String soloCifre(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
