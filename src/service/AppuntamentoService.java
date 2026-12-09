package service;

import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import persistence.JsonManager;
import util.AppException;
import util.DateUtil;
import util.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

/** Logica di gestione degli appuntamenti (validazione, sovrapposizioni, statistiche). */
public class AppuntamentoService {
    public static final int DURATA_MIN = 5;
    public static final int DURATA_MAX = 480;

    private static final Comparator<Appuntamento> PER_INIZIO = Comparator
            .comparing(Appuntamento::getInizio)
            .thenComparingInt(Appuntamento::getId);

    private final JsonManager json;
    private final ChangeNotifier notifier;
    private final ClienteService clienti;
    private final List<Appuntamento> appuntamenti;

    public AppuntamentoService(JsonManager json, ChangeNotifier notifier, ClienteService clienti)
            throws AppException {
        this.json = json;
        this.notifier = notifier;
        this.clienti = clienti;
        this.appuntamenti = new ArrayList<>(json.leggiAppuntamenti());
    }

    // ----------------------------------------------------------------- consultazione

    public List<Appuntamento> getTutti() {
        return filtra(null, null, null, null);
    }

    public Optional<Appuntamento> trova(int id) {
        return appuntamenti.stream().filter(a -> a.getId() == id).findFirst();
    }

    /**
     * Filtra gli appuntamenti; ogni parametro nullo viene ignorato.
     *
     * @param data       solo quel giorno
     * @param dal        da quel giorno in poi (incluso)
     * @param stato      solo quello stato
     * @param idCliente  solo di quel cliente
     */
    public List<Appuntamento> filtra(LocalDate data, LocalDate dal, StatoAppuntamento stato, Integer idCliente) {
        List<Appuntamento> risultato = new ArrayList<>();
        for (Appuntamento a : appuntamenti) {
            if (data != null && !a.getData().equals(data)) {
                continue;
            }
            if (dal != null && a.getData().isBefore(dal)) {
                continue;
            }
            if (stato != null && a.getStato() != stato) {
                continue;
            }
            if (idCliente != null && a.getIdCliente() != idCliente) {
                continue;
            }
            risultato.add(a);
        }
        risultato.sort(PER_INIZIO);
        return risultato;
    }

    public List<String> serviziUsati() {
        TreeSet<String> servizi = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Appuntamento a : appuntamenti) {
            if (!Validator.vuoto(a.getServizio())) {
                servizi.add(a.getServizio().trim());
            }
        }
        return new ArrayList<>(servizi);
    }

    public int contaOggi() {
        LocalDate oggi = LocalDate.now();
        int n = 0;
        for (Appuntamento a : appuntamenti) {
            if (a.getData().equals(oggi) && a.getStato() != StatoAppuntamento.ANNULLATO) {
                n++;
            }
        }
        return n;
    }

    /** Appuntamenti prenotati che iniziano dopo questo momento. */
    public int contaFuturi() {
        LocalDateTime adesso = LocalDateTime.now();
        int n = 0;
        for (Appuntamento a : appuntamenti) {
            if (a.getStato() == StatoAppuntamento.PRENOTATO && a.getInizio().isAfter(adesso)) {
                n++;
            }
        }
        return n;
    }

    public int contaCompletati() {
        int n = 0;
        for (Appuntamento a : appuntamenti) {
            if (a.getStato() == StatoAppuntamento.COMPLETATO) {
                n++;
            }
        }
        return n;
    }

    public StatisticheCliente statistiche(int idCliente) {
        LocalDateTime adesso = LocalDateTime.now();
        int totale = 0;
        int futuri = 0;
        int completati = 0;
        Appuntamento ultimo = null;
        Appuntamento prossimo = null;
        for (Appuntamento a : appuntamenti) {
            if (a.getIdCliente() != idCliente) {
                continue;
            }
            totale++;
            if (a.getStato() == StatoAppuntamento.COMPLETATO) {
                completati++;
                if (ultimo == null || a.getInizio().isAfter(ultimo.getInizio())) {
                    ultimo = a;
                }
            }
            if (a.getStato() == StatoAppuntamento.PRENOTATO && a.getInizio().isAfter(adesso)) {
                futuri++;
                if (prossimo == null || a.getInizio().isBefore(prossimo.getInizio())) {
                    prossimo = a;
                }
            }
        }
        return new StatisticheCliente(totale, futuri, completati, ultimo, prossimo);
    }

    // ------------------------------------------------------------------ modifiche

    public Appuntamento aggiungi(Appuntamento nuovo) throws AppException {
        valida(nuovo);
        nuovo.setId(prossimoId());
        appuntamenti.add(nuovo);
        try {
            json.scriviAppuntamenti(appuntamenti);
        } catch (AppException e) {
            appuntamenti.remove(nuovo);
            throw e;
        }
        notifier.notifica();
        return nuovo;
    }

    public void aggiorna(Appuntamento modificato) throws AppException {
        valida(modificato);
        int indice = indiceDi(modificato.getId());
        if (indice < 0) {
            throw new AppException("L'appuntamento che stai modificando non esiste più.");
        }
        Appuntamento precedente = appuntamenti.get(indice);
        appuntamenti.set(indice, modificato);
        try {
            json.scriviAppuntamenti(appuntamenti);
        } catch (AppException e) {
            appuntamenti.set(indice, precedente);
            throw e;
        }
        notifier.notifica();
    }

    public void cambiaStato(int id, StatoAppuntamento nuovoStato) throws AppException {
        Appuntamento esistente = trova(id)
                .orElseThrow(() -> new AppException("L'appuntamento selezionato non esiste più."));
        Appuntamento copia = copia(esistente);
        copia.setStato(nuovoStato);
        aggiorna(copia); // ricontrolla anche le sovrapposizioni (es. da ANNULLATO a PRENOTATO)
    }

    public void elimina(int id) throws AppException {
        int indice = indiceDi(id);
        if (indice < 0) {
            throw new AppException("L'appuntamento selezionato non esiste più.");
        }
        Appuntamento rimosso = appuntamenti.remove(indice);
        try {
            json.scriviAppuntamenti(appuntamenti);
        } catch (AppException e) {
            appuntamenti.add(indice, rimosso);
            throw e;
        }
        notifier.notifica();
    }

    /** Elimina tutti gli appuntamenti di un cliente; restituisce quanti ne ha rimossi. */
    public int eliminaPerCliente(int idCliente) throws AppException {
        List<Appuntamento> daRimuovere = new ArrayList<>();
        for (Appuntamento a : appuntamenti) {
            if (a.getIdCliente() == idCliente) {
                daRimuovere.add(a);
            }
        }
        if (daRimuovere.isEmpty()) {
            return 0;
        }
        List<Appuntamento> copiaElenco = new ArrayList<>(appuntamenti);
        appuntamenti.removeAll(daRimuovere);
        try {
            json.scriviAppuntamenti(appuntamenti);
        } catch (AppException e) {
            appuntamenti.clear();
            appuntamenti.addAll(copiaElenco);
            throw e;
        }
        notifier.notifica();
        return daRimuovere.size();
    }

    // ----------------------------------------------------------------- validazione

    /**
     * Cerca un appuntamento attivo che si sovrappone a quello indicato.
     * Gli annullati non bloccano nessuno e un appuntamento annullato non blocca nessuno.
     */
    public Optional<Appuntamento> trovaSovrapposizione(Appuntamento candidato) {
        if (candidato.getStato() == StatoAppuntamento.ANNULLATO) {
            return Optional.empty();
        }
        for (Appuntamento a : appuntamenti) {
            if (a.getId() != candidato.getId()
                    && a.getStato() != StatoAppuntamento.ANNULLATO
                    && a.siSovrappone(candidato)) {
                return Optional.of(a);
            }
        }
        return Optional.empty();
    }

    private void valida(Appuntamento a) throws AppException {
        if (clienti.trova(a.getIdCliente()).isEmpty()) {
            throw new AppException("Il cliente selezionato non esiste. Scegli un cliente dall'elenco.");
        }
        if (a.getData() == null) {
            throw new AppException("La data dell'appuntamento è obbligatoria.");
        }
        if (a.getOra() == null) {
            throw new AppException("L'orario dell'appuntamento è obbligatorio.");
        }
        if (a.getDurata() < DURATA_MIN || a.getDurata() > DURATA_MAX) {
            throw new AppException("La durata deve essere compresa tra " + DURATA_MIN
                    + " e " + DURATA_MAX + " minuti.");
        }
        if (Validator.vuoto(a.getServizio())) {
            throw new AppException("Indica il servizio richiesto.");
        }
        if (a.getStato() == null) {
            throw new AppException("Seleziona lo stato dell'appuntamento.");
        }
        int fineInMinuti = a.getOra().getHour() * 60 + a.getOra().getMinute() + a.getDurata();
        if (fineInMinuti > 24 * 60) {
            throw new AppException("L'appuntamento non può terminare dopo la mezzanotte: "
                    + "riduci la durata o anticipa l'orario.");
        }
        Optional<Appuntamento> conflitto = trovaSovrapposizione(a);
        if (conflitto.isPresent()) {
            Appuntamento c = conflitto.get();
            String chi = clienti.trova(c.getIdCliente()).map(Cliente::getCognomeNome).orElse("altro cliente");
            throw new AppException("Orario non disponibile: si sovrappone all'appuntamento di " + chi
                    + " del " + DateUtil.formatData(c.getData()) + " dalle " + DateUtil.formatOra(c.getOra())
                    + " alle " + DateUtil.formatOra(c.getOraFine()) + ".");
        }
    }

    private int prossimoId() {
        int max = 0;
        for (Appuntamento a : appuntamenti) {
            max = Math.max(max, a.getId());
        }
        return max + 1;
    }

    private int indiceDi(int id) {
        for (int i = 0; i < appuntamenti.size(); i++) {
            if (appuntamenti.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private static Appuntamento copia(Appuntamento o) {
        Appuntamento c = new Appuntamento();
        c.setId(o.getId());
        c.setIdCliente(o.getIdCliente());
        c.setData(o.getData());
        c.setOra(o.getOra());
        c.setDurata(o.getDurata());
        c.setServizio(o.getServizio());
        c.setDescrizione(o.getDescrizione());
        c.setStato(o.getStato());
        return c;
    }
}
