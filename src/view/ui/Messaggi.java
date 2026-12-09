package view.ui;

import javax.swing.*;
import java.awt.*;

/** Finestre di messaggio in italiano: mai stack trace, solo testo comprensibile. */
public final class Messaggi {
    private static final String TITOLO = "EasyAppointment";

    private Messaggi() {
    }

    public static String html(String testo) {
        String esc = testo.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html><body style='width:340px'>" + esc + "</body></html>";
    }

    public static void errore(Component parent, String messaggio) {
        JOptionPane.showMessageDialog(parent, html(messaggio), TITOLO, JOptionPane.ERROR_MESSAGE);
    }

    public static void avviso(Component parent, String messaggio) {
        JOptionPane.showMessageDialog(parent, html(messaggio), TITOLO, JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String messaggio) {
        JOptionPane.showMessageDialog(parent, html(messaggio), TITOLO, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Chiede conferma; il pulsante predefinito è "Annulla" per evitare cancellazioni accidentali. */
    public static boolean conferma(Component parent, String titolo, String messaggio, String etichettaConferma) {
        Object[] opzioni = {etichettaConferma, "Annulla"};
        int r = JOptionPane.showOptionDialog(parent, html(messaggio), titolo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, opzioni, opzioni[1]);
        return r == 0;
    }
}
