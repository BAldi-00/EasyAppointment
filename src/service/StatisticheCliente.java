package service;

import model.Appuntamento;

/** Contatori mostrati nella scheda cliente. ultimo e prossimo possono essere null. */
public record StatisticheCliente(int totale, int futuri, int completati,
                                 Appuntamento ultimo, Appuntamento prossimo) {
}
