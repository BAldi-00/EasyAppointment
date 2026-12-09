package util;

/**
 * Errore "comprensibile" per l'utente: il messaggio può essere mostrato così com'è
 * in una finestra di dialogo. La causa tecnica (se presente) resta solo nel codice.
 */
public class AppException extends Exception {
    private static final long serialVersionUID = 1L;

    public AppException(String messaggio) {
        super(messaggio);
    }

    public AppException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
