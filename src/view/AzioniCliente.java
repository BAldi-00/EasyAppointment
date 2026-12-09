package view;

import controller.AppuntamentoController;
import controller.ClienteController;
import model.Appuntamento;
import model.Cliente;
import util.AppException;
import util.DateUtil;
import view.ui.Messaggi;

import java.awt.Component;

/** Operazioni con conferma condivise tra elenco clienti, scheda cliente e appuntamenti. */
final class AzioniCliente {
    private AzioniCliente() {
    }

    /** Chiede conferma ed elimina il cliente (e i suoi appuntamenti). Restituisce true se eliminato. */
    static boolean elimina(Component parent, ClienteController controller, Cliente c) {
        int n = controller.numeroAppuntamenti(c.getId());
        String msg = "Vuoi eliminare il cliente " + c.getNomeCompleto() + "?";
        if (n > 0) {
            msg += "\n\nVerranno eliminati anche i suoi " + n + (n == 1 ? " appuntamento" : " appuntamenti")
                    + ", comprese le prenotazioni future.";
        }
        msg += "\n\nL'operazione non si può annullare.";
        if (!Messaggi.conferma(parent, "Elimina cliente", msg, "Elimina")) {
            return false;
        }
        try {
            controller.elimina(c.getId());
            return true;
        } catch (AppException e) {
            Messaggi.errore(parent, e.getMessage());
            return false;
        }
    }

    /** Chiede conferma ed elimina l'appuntamento. */
    static boolean eliminaAppuntamento(Component parent, AppuntamentoController controller, Appuntamento a) {
        String msg = "Vuoi eliminare l'appuntamento del " + DateUtil.formatData(a.getData()) + " alle "
                + DateUtil.formatOra(a.getOra()) + " (" + controller.nomeCliente(a.getIdCliente()) + ")?"
                + "\n\nL'operazione non si può annullare. Se vuoi solo liberare l'orario puoi annullarlo.";
        if (!Messaggi.conferma(parent, "Elimina appuntamento", msg, "Elimina")) {
            return false;
        }
        try {
            controller.elimina(a.getId());
            return true;
        } catch (AppException e) {
            Messaggi.errore(parent, e.getMessage());
            return false;
        }
    }
}
