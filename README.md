# EasyAppointment

Gestionale desktop per **clienti e appuntamenti**, pensato per piccoli studi, centri estetici,
parrucchieri, consulenti e officine che lavorano su prenotazione.
Java 17+, Swing, Gson, dati salvati in file JSON. Funziona senza Internet e senza server.

## Funzionalità

- **Dashboard**: clienti totali, appuntamenti di oggi / futuri / completati e tabella degli appuntamenti di oggi.
- **Clienti**: inserimento, modifica, eliminazione (con conferma), ricerca per nome, cognome o telefono.
- **Scheda cliente dinamica e responsive**: dati personali, contatori (totali, futuri, completati, ultimo e
  prossimo appuntamento), storico in tabella, azioni rapide. Si aggiorna da sola quando cambiano i dati e
  riorganizza le sezioni su più righe quando la finestra si restringe.
- **Appuntamenti**: creazione, modifica, eliminazione, cambio stato (Prenotato / Completato / Annullato),
  vista per giorno, da oggi in poi o tutti, filtro per stato e ricerca per cliente.
- **Nessuna sovrapposizione**: il controllo considera la durata; gli appuntamenti annullati non bloccano l'orario.
- **Persistenza**: `data/clienti.json` e `data/appuntamenti.json`, aggiornati a ogni modifica.

## Come si avvia

Serve un JDK 17 o superiore (`java -version`). Gson è già in `lib/`.

```
./build.sh      # (Windows: build.bat)  compila e crea EasyAppointment.jar
./run.sh        # (Windows: run.bat)    avvia il programma
./run.sh --demo # avvia con dati di esempio (solo se gli archivi sono vuoti)
```

Dopo la build si può anche fare doppio clic su `EasyAppointment.jar`: i dati restano nella cartella `data/`
accanto al jar. Con `--dati=CARTELLA` si sceglie un'altra cartella dati.

**IntelliJ / Eclipse / VS Code**: apri la cartella, imposta `src` come cartella dei sorgenti, aggiungi
`lib/gson-2.10.1.jar` alle librerie ed esegui la classe `Main`.

## Test

```
./test.sh
```
Esegue 17 test sulla logica (persistenza, file danneggiati, validazioni, sovrapposizioni, eliminazione
a cascata, statistiche, filtri) senza aprire finestre.

## Architettura (MVC semplificato + service)

```
src/
├── Main.java                 avvio: costruisce i livelli e apre la finestra
├── model/                    Cliente, Appuntamento, StatoAppuntamento (solo dati)
├── persistence/JsonManager   lettura/scrittura JSON con Gson
├── service/                  regole di business: validazione, sovrapposizioni, ricerche, statistiche
│   ├── ClienteService, AppuntamentoService
│   └── ChangeNotifier        avvisa le finestre quando i dati cambiano
├── controller/               collega view e service: converte il testo dei moduli, coordina le operazioni
├── view/                     finestre e pannelli Swing
│   └── ui/                   componenti riutilizzabili (stile, pulsanti, layout responsive, tabelle)
└── util/                     AppException (errori leggibili), Validator, DateUtil
```

Flusso: la **view** raccoglie testo → il **controller** lo converte → il **service** valida e modifica →
**JsonManager** salva → **ChangeNotifier** avvisa le view che si ridisegnano.

### Scelte da conoscere (utili per la presentazione)

- **Eliminare un cliente elimina anche i suoi appuntamenti**, dopo una conferma che dice quanti sono: così non
  restano riferimenti non validi. L'operazione è un'unica azione con un solo aggiornamento grafico.
- **File JSON danneggiato**: non viene mai sovrascritto alla cieca. Se ne conserva una copia
  (`*.corrotto-AAAAMMGG-hhmmss`) e il programma avvisa l'utente. Il salvataggio passa da un file temporaneo,
  quindi un errore a metà scrittura non lascia un JSON troncato.
- **Gson e `java.time`**: Gson non gestisce `LocalDate`/`LocalTime` da solo con Java 17+, per questo
  `JsonManager` registra due adapter (formato ISO).
- **Telefono ed email** sono facoltativi ma, se compilati, devono essere validi. Nome e cognome sono obbligatori.
- **Appuntamenti futuri** = prenotati che iniziano dopo l'ora attuale (include quelli di oggi non ancora iniziati).
- **Responsive**: la scheda sta in uno `JScrollPane` che ne segue la larghezza; `ResponsiveGridLayout`
  sceglie quante colonne usare e `WrapLayout` manda a capo i pulsanti. Nessuna dimensione rigida sulle tabelle.

## Piano di sviluppo (3–4 settimane)

| Settimana | Fasi | Obiettivo |
|---|---|---|
| 1 | 1–3 | Progetto, Gson, classi `Cliente` e `Appuntamento`, `JsonManager` con file mancanti/corrotti |
| 2 | 4–5 | CRUD clienti e appuntamenti nei service, validazioni, sovrapposizioni, test sulla logica |
| 3 | 6–8 | Interfaccia: finestra principale e menu, dashboard, elenchi, moduli, scheda cliente responsive |
| 4 | 9–10 | Prove a mano e correzioni, test, README, screenshot e consegna |

## Possibili estensioni

Esportazione CSV, promemoria degli appuntamenti, vista settimanale, backup automatico dei dati.
