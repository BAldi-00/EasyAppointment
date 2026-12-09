package util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Conversione tra testo e date/orari nel formato italiano (gg/mm/aaaa, hh:mm). */
public final class DateUtil {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter LETTURA_DATA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter LETTURA_ORA =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATA_ESTESA =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.ITALIAN);

    private DateUtil() {
    }

    public static String formatData(LocalDate d) {
        return d == null ? "" : d.format(FORMATO_DATA);
    }

    public static String formatOra(LocalTime t) {
        return t == null ? "" : t.format(FORMATO_ORA);
    }

    public static String formatDataEstesa(LocalDate d) {
        return d == null ? "" : d.format(DATA_ESTESA);
    }

    /** Come formatData ma con un trattino se la data manca. */
    public static String dataODash(LocalDate d) {
        return d == null ? "—" : formatData(d);
    }

    /** Legge una data; restituisce null se il testo non è una data valida. */
    public static LocalDate leggiDataOppureNull(String testo) {
        try {
            return LocalDate.parse(Validator.pulisci(testo), LETTURA_DATA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalDate parseData(String testo, String nomeCampo) throws AppException {
        LocalDate d = leggiDataOppureNull(testo);
        if (d == null) {
            throw new AppException("Il campo \"" + nomeCampo + "\" non contiene una data valida. "
                    + "Usa il formato gg/mm/aaaa, ad esempio 25/12/2026.");
        }
        return d;
    }

    public static LocalTime parseOra(String testo, String nomeCampo) throws AppException {
        try {
            return LocalTime.parse(Validator.pulisci(testo), LETTURA_ORA);
        } catch (DateTimeParseException e) {
            throw new AppException("Il campo \"" + nomeCampo + "\" non contiene un orario valido. "
                    + "Usa il formato hh:mm, ad esempio 09:30.");
        }
    }
}
