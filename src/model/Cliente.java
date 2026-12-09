package model;

import java.time.LocalDate;

/** Cliente dell'attività. I campi sono serializzati da Gson così come sono. */
public class Cliente {
    private int id;
    private String nome;
    private String cognome;
    private String telefono;
    private String email;
    private LocalDate dataNascita;
    private String indirizzo;
    private String note;
    private LocalDate dataRegistrazione;

    public Cliente() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCognome() { return cognome; }
    public void setCognome(String cognome) { this.cognome = cognome; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDataNascita() { return dataNascita; }
    public void setDataNascita(LocalDate dataNascita) { this.dataNascita = dataNascita; }

    public String getIndirizzo() { return indirizzo; }
    public void setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDate getDataRegistrazione() { return dataRegistrazione; }
    public void setDataRegistrazione(LocalDate dataRegistrazione) { this.dataRegistrazione = dataRegistrazione; }

    /** "Nome Cognome". */
    public String getNomeCompleto() {
        return (nz(nome) + " " + nz(cognome)).trim();
    }

    /** "Cognome Nome", utile per ordinamenti ed elenchi. */
    public String getCognomeNome() {
        return (nz(cognome) + " " + nz(nome)).trim();
    }

    public String getIniziali() {
        String n = nz(nome).trim();
        String c = nz(cognome).trim();
        String ini = (n.isEmpty() ? "" : n.substring(0, 1)) + (c.isEmpty() ? "" : c.substring(0, 1));
        return ini.toUpperCase();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    @Override
    public String toString() {
        return getCognomeNome();
    }
}
