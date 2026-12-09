package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Appuntamento di un cliente. La durata è espressa in minuti. */
public class Appuntamento {
    private int id;
    private int idCliente;
    private LocalDate data;
    private LocalTime ora;
    private int durata;
    private String servizio;
    private String descrizione;
    private StatoAppuntamento stato;

    public Appuntamento() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getOra() { return ora; }
    public void setOra(LocalTime ora) { this.ora = ora; }

    public int getDurata() { return durata; }
    public void setDurata(int durata) { this.durata = durata; }

    public String getServizio() { return servizio; }
    public void setServizio(String servizio) { this.servizio = servizio; }

    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }

    public StatoAppuntamento getStato() { return stato; }
    public void setStato(StatoAppuntamento stato) { this.stato = stato; }

    public LocalDateTime getInizio() {
        return LocalDateTime.of(data, ora);
    }

    public LocalDateTime getFine() {
        return getInizio().plusMinutes(durata);
    }

    public LocalTime getOraFine() {
        return ora.plusMinutes(durata);
    }

    /** Due appuntamenti si sovrappongono se uno inizia prima che l'altro finisca (e viceversa). */
    public boolean siSovrappone(Appuntamento altro) {
        return getInizio().isBefore(altro.getFine()) && altro.getInizio().isBefore(getFine());
    }
}
