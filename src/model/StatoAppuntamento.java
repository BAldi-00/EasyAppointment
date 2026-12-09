package model;

/** Stati possibili di un appuntamento. */
public enum StatoAppuntamento {
    PRENOTATO("Prenotato"),
    COMPLETATO("Completato"),
    ANNULLATO("Annullato");

    private final String etichetta;

    StatoAppuntamento(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() {
        return etichetta;
    }

    @Override
    public String toString() {
        return etichetta;
    }
}
