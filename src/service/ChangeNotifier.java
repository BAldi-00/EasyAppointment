package service;

import util.AppException;

import java.util.ArrayList;
import java.util.List;

/**
 * Avvisa le finestre quando i dati cambiano, così tabelle, contatori e scheda cliente
 * si aggiornano subito. Con raggruppa() più modifiche generano un solo aggiornamento.
 */
public class ChangeNotifier {
    /** Operazione che può fallire con un errore comprensibile per l'utente. */
    public interface Azione {
        void esegui() throws AppException;
    }

    private final List<Runnable> ascoltatori = new ArrayList<>();
    private int profondita = 0;
    private boolean inAttesa = false;

    public void aggiungiAscoltatore(Runnable ascoltatore) {
        ascoltatori.add(ascoltatore);
    }

    public void notifica() {
        if (profondita > 0) {
            inAttesa = true;
            return;
        }
        for (Runnable r : new ArrayList<>(ascoltatori)) {
            try {
                r.run();
            } catch (RuntimeException e) {
                e.printStackTrace(); // solo console: l'utente non vede mai stack trace
            }
        }
    }

    public void raggruppa(Azione azione) throws AppException {
        profondita++;
        try {
            azione.esegui();
        } finally {
            profondita--;
            if (profondita == 0 && inAttesa) {
                inAttesa = false;
                notifica();
            }
        }
    }
}
