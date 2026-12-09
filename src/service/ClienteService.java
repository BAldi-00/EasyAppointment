package service;

import model.Cliente;
import persistence.JsonManager;
import util.AppException;
import util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Logica di gestione dei clienti; salva su JSON dopo ogni modifica. */
public class ClienteService {
    private static final Comparator<Cliente> PER_COGNOME = Comparator
            .comparing((Cliente c) -> minuscolo(c.getCognome()))
            .thenComparing(c -> minuscolo(c.getNome()))
            .thenComparingInt(Cliente::getId);

    private final JsonManager json;
    private final ChangeNotifier notifier;
    private final List<Cliente> clienti;

    public ClienteService(JsonManager json, ChangeNotifier notifier) throws AppException {
        this.json = json;
        this.notifier = notifier;
        this.clienti = new ArrayList<>(json.leggiClienti());
    }

    public List<Cliente> getTutti() {
        List<Cliente> copia = new ArrayList<>(clienti);
        copia.sort(PER_COGNOME);
        return copia;
    }

    public int conta() {
        return clienti.size();
    }

    public Optional<Cliente> trova(int id) {
        return clienti.stream().filter(c -> c.getId() == id).findFirst();
    }

    public Cliente aggiungi(Cliente nuovo) throws AppException {
        valida(nuovo);
        nuovo.setId(prossimoId());
        if (nuovo.getDataRegistrazione() == null) {
            nuovo.setDataRegistrazione(LocalDate.now());
        }
        clienti.add(nuovo);
        try {
            json.scriviClienti(clienti);
        } catch (AppException e) {
            clienti.remove(nuovo);
            throw e;
        }
        notifier.notifica();
        return nuovo;
    }

    public void aggiorna(Cliente modificato) throws AppException {
        valida(modificato);
        int indice = indiceDi(modificato.getId());
        if (indice < 0) {
            throw new AppException("Il cliente che stai modificando non esiste più.");
        }
        Cliente precedente = clienti.get(indice);
        clienti.set(indice, modificato);
        try {
            json.scriviClienti(clienti);
        } catch (AppException e) {
            clienti.set(indice, precedente);
            throw e;
        }
        notifier.notifica();
    }

    /** Elimina solo il cliente: la rimozione dei suoi appuntamenti è coordinata dal controller. */
    public void elimina(int id) throws AppException {
        int indice = indiceDi(id);
        if (indice < 0) {
            throw new AppException("Il cliente selezionato non esiste più.");
        }
        Cliente rimosso = clienti.remove(indice);
        try {
            json.scriviClienti(clienti);
        } catch (AppException e) {
            clienti.add(indice, rimosso);
            throw e;
        }
        notifier.notifica();
    }

    public List<Cliente> cerca(String testo, CriterioRicerca criterio) {
        String q = minuscolo(Validator.pulisci(testo));
        if (q.isEmpty()) {
            return getTutti();
        }
        String cifre = Validator.soloCifre(q);
        List<Cliente> risultato = new ArrayList<>();
        for (Cliente c : getTutti()) {
            if (corrisponde(c, q, cifre, criterio)) {
                risultato.add(c);
            }
        }
        return risultato;
    }

    private boolean corrisponde(Cliente c, String q, String cifre, CriterioRicerca criterio) {
        boolean nome = minuscolo(c.getNome()).contains(q);
        boolean cognome = minuscolo(c.getCognome()).contains(q);
        boolean telefono = !cifre.isEmpty() && Validator.soloCifre(c.getTelefono()).contains(cifre);
        return switch (criterio) {
            case NOME -> nome;
            case COGNOME -> cognome;
            case TELEFONO -> telefono;
            case TUTTI -> nome || cognome || telefono
                    || minuscolo(c.getNomeCompleto()).contains(q)
                    || minuscolo(c.getCognomeNome()).contains(q);
        };
    }

    private void valida(Cliente c) throws AppException {
        if (Validator.vuoto(c.getNome())) {
            throw new AppException("Il nome è obbligatorio.");
        }
        if (Validator.vuoto(c.getCognome())) {
            throw new AppException("Il cognome è obbligatorio.");
        }
        if (!Validator.vuoto(c.getTelefono()) && !Validator.telefonoValido(c.getTelefono())) {
            throw new AppException("Il numero di telefono non è valido. "
                    + "Usa solo cifre, spazi e un eventuale prefisso (es. +39 333 1234567).");
        }
        if (!Validator.vuoto(c.getEmail()) && !Validator.emailValida(c.getEmail())) {
            throw new AppException("L'indirizzo email non è valido (esempio: nome@dominio.it).");
        }
        if (c.getDataNascita() != null) {
            if (c.getDataNascita().isAfter(LocalDate.now())) {
                throw new AppException("La data di nascita non può essere nel futuro.");
            }
            if (c.getDataNascita().getYear() < 1900) {
                throw new AppException("La data di nascita non è plausibile (anno precedente al 1900).");
            }
        }
    }

    private int prossimoId() {
        int max = 0;
        for (Cliente c : clienti) {
            max = Math.max(max, c.getId());
        }
        return max + 1;
    }

    private int indiceDi(int id) {
        for (int i = 0; i < clienti.size(); i++) {
            if (clienti.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private static String minuscolo(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
