package service;

/** Campo su cui cercare un cliente. */
public enum CriterioRicerca {
    TUTTI("Nome, cognome o telefono"),
    NOME("Nome"),
    COGNOME("Cognome"),
    TELEFONO("Telefono");

    private final String etichetta;

    CriterioRicerca(String etichetta) {
        this.etichetta = etichetta;
    }

    @Override
    public String toString() {
        return etichetta;
    }
}
