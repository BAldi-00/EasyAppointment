package controller;

/** Dati grezzi (testo) inseriti nel modulo cliente. La conversione e i controlli li fa il controller. */
public record ClienteInput(String nome, String cognome, String telefono, String email,
                           String dataNascita, String indirizzo, String note) {
}
