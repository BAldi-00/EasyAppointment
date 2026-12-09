package controller;

import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import service.AppuntamentoService;
import service.ChangeNotifier;
import service.ClienteService;
import service.StatisticheCliente;
import util.AppException;
import util.DateUtil;
import util.Validator;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Collega le finestre degli appuntamenti ai service. */
public class AppuntamentoController {
    /** Quali appuntamenti mostrare nell'elenco. */
    public enum Vista {
        GIORNO, DA_OGGI, TUTTI
    }

    public static final String CLIENTE_ELIMINATO = "(cliente eliminato)";

    private final AppuntamentoService appuntamenti;
    private final ClienteService clienti;
    private final ChangeNotifier notifier;

    public AppuntamentoController(AppuntamentoService appuntamenti, ClienteService clienti, ChangeNotifier notifier) {
        this.appuntamenti = appuntamenti;
        this.clienti = clienti;
        this.notifier = notifier;
    }

    public void aggiungiAscoltatore(Runnable ascoltatore) {
        notifier.aggiungiAscoltatore(ascoltatore);
    }

    // -------------------------------------------------------------- consultazione

    public Appuntamento trova(int id) {
        return appuntamenti.trova(id).orElse(null);
    }

    public String nomeCliente(int idCliente) {
        return clienti.trova(idCliente).map(Cliente::getCognomeNome).orElse(CLIENTE_ELIMINATO);
    }

    public List<Appuntamento> cerca(Vista vista, LocalDate giorno, StatoAppuntamento stato, String testoCliente) {
        LocalDate data = vista == Vista.GIORNO ? giorno : null;
        LocalDate dal = vista == Vista.DA_OGGI ? LocalDate.now() : null;
        List<Appuntamento> risultato = appuntamenti.filtra(data, dal, stato, null);
        String q = Validator.pulisci(testoCliente).toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return risultato;
        }
        return risultato.stream().filter(a -> {
            Cliente c = clienti.trova(a.getIdCliente()).orElse(null);
            if (c == null) {
                return false;
            }
            return c.getCognomeNome().toLowerCase(Locale.ROOT).contains(q)
                    || c.getNomeCompleto().toLowerCase(Locale.ROOT).contains(q);
        }).toList();
    }

    public List<Appuntamento> oggi() {
        return appuntamenti.filtra(LocalDate.now(), null, null, null);
    }

    /** Storico di un cliente, dal più recente al più vecchio. */
    public List<Appuntamento> storico(int idCliente) {
        return appuntamenti.filtra(null, null, null, idCliente).stream()
                .sorted(Comparator.comparing(Appuntamento::getInizio).reversed())
                .toList();
    }

    public StatisticheCliente statistiche(int idCliente) {
        return appuntamenti.statistiche(idCliente);
    }

    public Riepilogo riepilogo() {
        return new Riepilogo(clienti.conta(), appuntamenti.contaOggi(),
                appuntamenti.contaFuturi(), appuntamenti.contaCompletati());
    }

    public List<String> serviziSuggeriti() {
        return appuntamenti.serviziUsati();
    }

    // ------------------------------------------------------------------- modifiche

    public Appuntamento crea(AppuntamentoInput input) throws AppException {
        Appuntamento a = daInput(input);
        return appuntamenti.aggiungi(a);
    }

    public Appuntamento aggiorna(int id, AppuntamentoInput input) throws AppException {
        if (appuntamenti.trova(id).isEmpty()) {
            throw new AppException("L'appuntamento che stai modificando non esiste più.");
        }
        Appuntamento a = daInput(input);
        a.setId(id);
        appuntamenti.aggiorna(a);
        return a;
    }

    public void cambiaStato(int id, StatoAppuntamento stato) throws AppException {
        appuntamenti.cambiaStato(id, stato);
    }

    public void elimina(int id) throws AppException {
        appuntamenti.elimina(id);
    }

    private Appuntamento daInput(AppuntamentoInput in) throws AppException {
        Appuntamento a = new Appuntamento();
        a.setIdCliente(in.idCliente());
        a.setData(DateUtil.parseData(in.data(), "Data"));
        a.setOra(DateUtil.parseOra(in.ora(), "Ora"));
        a.setDurata(in.durata());
        a.setServizio(Validator.pulisci(in.servizio()));
        a.setDescrizione(Validator.pulisci(in.descrizione()));
        a.setStato(in.stato());
        return a;
    }
}
