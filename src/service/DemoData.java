package service;

import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import util.AppException;

import java.time.LocalDate;
import java.time.LocalTime;

/** Dati di esempio (solo se si avvia il programma con --demo e gli archivi sono vuoti). */
public final class DemoData {
    private DemoData() {
    }

    public static void popola(ClienteService clienti, AppuntamentoService appuntamenti) throws AppException {
        if (clienti.conta() > 0) {
            return;
        }
        Cliente giulia = cliente(clienti, "Giulia", "Bianchi", "+39 347 1122334", "giulia.bianchi@example.it",
                LocalDate.of(1991, 4, 12), "Via Roma 14, Vicenza", "Preferisce gli appuntamenti al mattino. Allergica ai prodotti con ammoniaca.");
        Cliente marco = cliente(clienti, "Marco", "Rossi", "333 5566778", "marco.rossi@example.it",
                LocalDate.of(1985, 9, 3), "Contrà Porti 8, Vicenza", "");
        Cliente elena = cliente(clienti, "Elena", "Ferrari", "349 2233445", "elena.ferrari@example.it",
                LocalDate.of(1998, 1, 27), "Viale Milano 102, Vicenza", "Cliente dal primo giorno di apertura.");
        Cliente luca = cliente(clienti, "Luca", "Romano", "320 9988776", "", null, "", "");
        Cliente sara = cliente(clienti, "Sara", "Colombo", "338 4455667", "sara.colombo@example.it",
                LocalDate.of(1993, 11, 19), "Via Cavour 5, Thiene", "");
        Cliente andrea = cliente(clienti, "Andrea", "Ricci", "366 1239876", "", LocalDate.of(1979, 6, 30), "", "Chiama sempre il giorno prima per confermare.");
        Cliente chiara = cliente(clienti, "Chiara", "Marino", "345 8765432", "chiara.marino@example.it", null, "Via Verdi 21, Schio", "");
        Cliente davide = cliente(clienti, "Davide", "Greco", "331 7654321", "", LocalDate.of(2001, 3, 8), "", "");

        // storico di Giulia
        prenota(appuntamenti, giulia, -42, "09:30", 60, "Colorazione", StatoAppuntamento.COMPLETATO, "Ricrescita e tono caldo.");
        prenota(appuntamenti, giulia, -28, "10:00", 30, "Piega", StatoAppuntamento.COMPLETATO, "");
        prenota(appuntamenti, giulia, -14, "09:00", 45, "Taglio", StatoAppuntamento.COMPLETATO, "");
        prenota(appuntamenti, giulia, -6, "16:30", 30, "Piega", StatoAppuntamento.ANNULLATO, "Ha avvisato per un imprevisto.");
        prenota(appuntamenti, giulia, 5, "09:30", 60, "Colorazione", StatoAppuntamento.PRENOTATO, "");

        // giorni passati
        prenota(appuntamenti, marco, -1, "09:00", 30, "Taglio", StatoAppuntamento.COMPLETATO, "");
        prenota(appuntamenti, elena, -1, "11:00", 60, "Trattamento viso", StatoAppuntamento.COMPLETATO, "");
        prenota(appuntamenti, sara, -3, "15:00", 45, "Consulenza", StatoAppuntamento.COMPLETATO, "");
        prenota(appuntamenti, andrea, -9, "17:00", 30, "Taglio", StatoAppuntamento.COMPLETATO, "");

        // oggi
        prenota(appuntamenti, marco, 0, "09:00", 30, "Taglio", StatoAppuntamento.COMPLETATO, "");
        prenota(appuntamenti, elena, 0, "10:30", 60, "Trattamento viso", StatoAppuntamento.PRENOTATO, "");
        prenota(appuntamenti, luca, 0, "14:00", 30, "Consulenza", StatoAppuntamento.PRENOTATO, "Prima visita.");
        prenota(appuntamenti, chiara, 0, "16:00", 45, "Colorazione", StatoAppuntamento.PRENOTATO, "");
        prenota(appuntamenti, davide, 0, "18:00", 30, "Taglio", StatoAppuntamento.ANNULLATO, "");

        // prossimi giorni
        prenota(appuntamenti, sara, 1, "09:30", 45, "Taglio", StatoAppuntamento.PRENOTATO, "");
        prenota(appuntamenti, andrea, 1, "11:00", 30, "Taglio", StatoAppuntamento.PRENOTATO, "");
        prenota(appuntamenti, elena, 2, "15:00", 30, "Piega", StatoAppuntamento.PRENOTATO, "");
        prenota(appuntamenti, davide, 3, "10:00", 45, "Taglio", StatoAppuntamento.PRENOTATO, "");
        prenota(appuntamenti, marco, 7, "17:30", 30, "Taglio", StatoAppuntamento.PRENOTATO, "");
    }

    private static Cliente cliente(ClienteService s, String nome, String cognome, String tel, String email,
                                   LocalDate nascita, String indirizzo, String note) throws AppException {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setCognome(cognome);
        c.setTelefono(tel);
        c.setEmail(email);
        c.setDataNascita(nascita);
        c.setIndirizzo(indirizzo);
        c.setNote(note);
        c.setDataRegistrazione(LocalDate.now().minusDays(60 + nome.length() * 9L));
        return s.aggiungi(c);
    }

    private static void prenota(AppuntamentoService s, Cliente c, int giorniDa, String ora, int durata,
                                String servizio, StatoAppuntamento stato, String descrizione) throws AppException {
        Appuntamento a = new Appuntamento();
        a.setIdCliente(c.getId());
        a.setData(LocalDate.now().plusDays(giorniDa));
        a.setOra(LocalTime.parse(ora));
        a.setDurata(durata);
        a.setServizio(servizio);
        a.setDescrizione(descrizione);
        a.setStato(stato);
        s.aggiungi(a);
    }
}
