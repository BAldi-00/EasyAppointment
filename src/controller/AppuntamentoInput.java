package controller;

import model.StatoAppuntamento;

/** Dati grezzi inseriti nel modulo appuntamento (data e ora ancora in forma di testo). */
public record AppuntamentoInput(int idCliente, String data, String ora, int durata,
                                String servizio, String descrizione, StatoAppuntamento stato) {
}
