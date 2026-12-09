package controller;

import model.Cliente;
import service.AppuntamentoService;
import service.ChangeNotifier;
import service.ClienteService;
import service.CriterioRicerca;
import util.AppException;
import util.DateUtil;
import util.Validator;

import java.util.List;

/** Collega le finestre dei clienti ai service: converte l'input e coordina le operazioni. */
public class ClienteController {
    private final ClienteService clienti;
    private final AppuntamentoService appuntamenti;
    private final ChangeNotifier notifier;

    public ClienteController(ClienteService clienti, AppuntamentoService appuntamenti, ChangeNotifier notifier) {
        this.clienti = clienti;
        this.appuntamenti = appuntamenti;
        this.notifier = notifier;
    }

    public void aggiungiAscoltatore(Runnable ascoltatore) {
        notifier.aggiungiAscoltatore(ascoltatore);
    }

    public List<Cliente> tutti() {
        return clienti.getTutti();
    }

    public List<Cliente> cerca(String testo, CriterioRicerca criterio) {
        return clienti.cerca(testo, criterio);
    }

    /** Restituisce il cliente o null se non esiste (più). */
    public Cliente trova(int id) {
        return clienti.trova(id).orElse(null);
    }

    public int numeroAppuntamenti(int idCliente) {
        return appuntamenti.statistiche(idCliente).totale();
    }

    public Cliente crea(ClienteInput input) throws AppException {
        return clienti.aggiungi(daInput(input));
    }

    public Cliente aggiorna(int id, ClienteInput input) throws AppException {
        Cliente esistente = clienti.trova(id)
                .orElseThrow(() -> new AppException("Il cliente che stai modificando non esiste più."));
        Cliente modificato = daInput(input);
        modificato.setId(id);
        modificato.setDataRegistrazione(esistente.getDataRegistrazione());
        clienti.aggiorna(modificato);
        return modificato;
    }

    /**
     * Elimina il cliente insieme ai suoi appuntamenti, così non restano riferimenti non validi.
     * La finestra chiede conferma prima di chiamare questo metodo.
     */
    public void elimina(int id) throws AppException {
        notifier.raggruppa(() -> {
            clienti.elimina(id);
            appuntamenti.eliminaPerCliente(id);
        });
    }

    private Cliente daInput(ClienteInput in) throws AppException {
        Cliente c = new Cliente();
        c.setNome(Validator.pulisci(in.nome()));
        c.setCognome(Validator.pulisci(in.cognome()));
        c.setTelefono(Validator.pulisci(in.telefono()));
        c.setEmail(Validator.pulisci(in.email()));
        c.setIndirizzo(Validator.pulisci(in.indirizzo()));
        c.setNote(Validator.pulisci(in.note()));
        String nascita = Validator.pulisci(in.dataNascita());
        c.setDataNascita(nascita.isEmpty() ? null : DateUtil.parseData(nascita, "Data di nascita"));
        return c;
    }
}
