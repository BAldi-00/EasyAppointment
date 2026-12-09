package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import util.AppException;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Legge e scrive clienti.json e appuntamenti.json con Gson.
 *
 * Scelte per non perdere dati:
 *  - i file mancanti vengono creati automaticamente;
 *  - un file danneggiato non viene mai distrutto: ne viene conservata una copia
 *    ("*.corrotto-AAAAMMGG-hhmmss") e l'utente riceve un avviso;
 *  - la scrittura avviene su un file temporaneo che poi sostituisce quello vero,
 *    così un errore a metà scrittura non lascia un JSON troncato.
 */
public class JsonManager {
    public static final String FILE_CLIENTI = "clienti.json";
    public static final String FILE_APPUNTAMENTI = "appuntamenti.json";

    private static final Type TIPO_CLIENTI = new TypeToken<List<Cliente>>() { }.getType();
    private static final Type TIPO_APPUNTAMENTI = new TypeToken<List<Appuntamento>>() { }.getType();

    private final Path cartella;
    private final Gson gson;
    private final List<String> avvisi = new ArrayList<>();

    public JsonManager(Path cartella) throws AppException {
        this.cartella = cartella;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
                .create();
        try {
            Files.createDirectories(cartella);
        } catch (IOException e) {
            throw new AppException("Impossibile creare la cartella dei dati:\n" + cartella.toAbsolutePath(), e);
        }
    }

    public Path getCartella() {
        return cartella;
    }

    /** Messaggi su problemi incontrati in lettura (file danneggiati, voci scartate). */
    public List<String> getAvvisi() {
        return Collections.unmodifiableList(avvisi);
    }

    // ------------------------------------------------------------------ clienti

    public List<Cliente> leggiClienti() throws AppException {
        List<Cliente> letti = leggi(FILE_CLIENTI, TIPO_CLIENTI);
        List<Cliente> validi = new ArrayList<>();
        int scartati = 0;
        for (Cliente c : letti) {
            if (c == null || c.getId() <= 0 || c.getNome() == null || c.getCognome() == null) {
                scartati++;
            } else {
                validi.add(c);
            }
        }
        if (scartati > 0) {
            segnalaScartati(FILE_CLIENTI, scartati, "clienti");
        }
        return validi;
    }

    public void scriviClienti(List<Cliente> clienti) throws AppException {
        scrivi(FILE_CLIENTI, clienti, TIPO_CLIENTI);
    }

    // -------------------------------------------------------------- appuntamenti

    public List<Appuntamento> leggiAppuntamenti() throws AppException {
        List<Appuntamento> letti = leggi(FILE_APPUNTAMENTI, TIPO_APPUNTAMENTI);
        List<Appuntamento> validi = new ArrayList<>();
        int scartati = 0;
        for (Appuntamento a : letti) {
            if (a == null || a.getId() <= 0 || a.getData() == null || a.getOra() == null || a.getDurata() <= 0) {
                scartati++;
                continue;
            }
            if (a.getStato() == null) {
                a.setStato(StatoAppuntamento.PRENOTATO);
            }
            validi.add(a);
        }
        if (scartati > 0) {
            segnalaScartati(FILE_APPUNTAMENTI, scartati, "appuntamenti");
        }
        return validi;
    }

    public void scriviAppuntamenti(List<Appuntamento> appuntamenti) throws AppException {
        scrivi(FILE_APPUNTAMENTI, appuntamenti, TIPO_APPUNTAMENTI);
    }

    // ------------------------------------------------------------------ interno

    private <T> List<T> leggi(String nomeFile, Type tipoLista) throws AppException {
        Path file = cartella.resolve(nomeFile);
        if (!Files.exists(file)) {
            scrivi(nomeFile, new ArrayList<T>(), tipoLista);
            return new ArrayList<>();
        }
        String contenuto;
        try {
            contenuto = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AppException("Impossibile leggere il file " + nomeFile + ".\n"
                    + "Controlla che esista e che tu abbia i permessi per la cartella:\n"
                    + cartella.toAbsolutePath(), e);
        }
        if (contenuto.isBlank()) {
            return new ArrayList<>();
        }
        try {
            List<T> lista = gson.fromJson(contenuto, tipoLista);
            return lista == null ? new ArrayList<>() : new ArrayList<>(lista);
        } catch (RuntimeException e) {
            // JsonParseException, date non valide, tipi inattesi: il file non è utilizzabile.
            Path copia = copiaDiSicurezza(file, "corrotto");
            avvisi.add("Il file " + nomeFile + " è danneggiato e non può essere letto.\n"
                    + "Ne ho conservato una copia (" + copia.getFileName() + ") nella cartella dei dati; "
                    + "per questo elenco il programma riparte da zero.");
            scrivi(nomeFile, new ArrayList<T>(), tipoLista);
            return new ArrayList<>();
        }
    }

    private void segnalaScartati(String nomeFile, int quanti, String cosa) {
        Path copia = copiaDiSicurezza(cartella.resolve(nomeFile), "originale");
        avvisi.add(quanti + " " + cosa + " in " + nomeFile + " erano incompleti e sono stati ignorati.\n"
                + "Il file originale è stato conservato come " + (copia == null ? "copia" : copia.getFileName()) + ".");
    }

    /** Copia il file accanto all'originale; restituisce null se la copia non riesce. */
    private Path copiaDiSicurezza(Path file, String etichetta) {
        String marca = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path copia = file.resolveSibling(file.getFileName() + "." + etichetta + "-" + marca);
        try {
            Files.copy(file, copia, StandardCopyOption.REPLACE_EXISTING);
            return copia;
        } catch (IOException e) {
            return null;
        }
    }

    private void scrivi(String nomeFile, Object dati, Type tipo) throws AppException {
        Path destinazione = cartella.resolve(nomeFile);
        Path temporaneo = cartella.resolve(nomeFile + ".tmp");
        try {
            Files.writeString(temporaneo, gson.toJson(dati, tipo), StandardCharsets.UTF_8);
            try {
                Files.move(temporaneo, destinazione,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaneo, destinazione, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporaneo);
            } catch (IOException ignorata) {
                // niente da fare: il file temporaneo verrà sovrascritto al prossimo salvataggio
            }
            throw new AppException("Non sono riuscito a salvare i dati su " + nomeFile + ".\n"
                    + "Controlla che il disco non sia pieno o protetto da scrittura.", e);
        }
    }

    // ----------------------------------------------------- adapter per java.time

    private static class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate valore) throws IOException {
            if (valore == null) {
                out.nullValue();
            } else {
                out.value(valore.toString());
            }
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            try {
                return LocalDate.parse(in.nextString());
            } catch (RuntimeException e) {
                throw new JsonParseException("Data non valida", e);
            }
        }
    }

    private static class LocalTimeAdapter extends TypeAdapter<LocalTime> {
        @Override
        public void write(JsonWriter out, LocalTime valore) throws IOException {
            if (valore == null) {
                out.nullValue();
            } else {
                out.value(valore.toString());
            }
        }

        @Override
        public LocalTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            try {
                return LocalTime.parse(in.nextString());
            } catch (RuntimeException e) {
                throw new JsonParseException("Orario non valido", e);
            }
        }
    }
}
