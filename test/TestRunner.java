import controller.AppuntamentoController;
import controller.AppuntamentoInput;
import controller.ClienteController;
import controller.ClienteInput;
import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import persistence.JsonManager;
import service.AppuntamentoService;
import service.ChangeNotifier;
import service.ClienteService;
import service.CriterioRicerca;
import service.StatisticheCliente;
import util.AppException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Test senza librerie esterne: java -cp out:lib/gson-2.10.1.jar:test-out TestRunner */
public class TestRunner {
    private static int ok = 0;
    private static int ko = 0;

    static class Ambiente {
        final Path cartella;
        final ChangeNotifier notifier = new ChangeNotifier();
        final JsonManager json;
        final ClienteService clienti;
        final AppuntamentoService appuntamenti;
        final ClienteController cc;
        final AppuntamentoController ac;

        Ambiente(Path cartella) throws Exception {
            this.cartella = cartella;
            json = new JsonManager(cartella);
            clienti = new ClienteService(json, notifier);
            appuntamenti = new AppuntamentoService(json, notifier, clienti);
            cc = new ClienteController(clienti, appuntamenti, notifier);
            ac = new AppuntamentoController(appuntamenti, clienti, notifier);
        }
    }

    interface Prova { void esegui() throws Exception; }

    static void test(String nome, Prova p) {
        try {
            p.esegui();
            ok++;
            System.out.println("  OK   " + nome);
        } catch (Throwable t) {
            ko++;
            System.out.println("  FAIL " + nome + " -> " + t);
        }
    }

    static void assertTrue(boolean c, String msg) { if (!c) throw new AssertionError(msg); }
    static void assertEq(Object a, Object b, String msg) {
        if (!java.util.Objects.equals(a, b)) throw new AssertionError(msg + " (atteso " + b + ", trovato " + a + ")");
    }
    static void deveFallire(Prova p, String frammento) throws Exception {
        try { p.esegui(); } catch (AppException e) {
            if (frammento != null && !e.getMessage().toLowerCase().contains(frammento.toLowerCase()))
                throw new AssertionError("Messaggio inatteso: " + e.getMessage());
            return;
        }
        throw new AssertionError("Era attesa un'AppException (" + frammento + ")");
    }

    static ClienteInput cliente(String nome, String cognome, String tel) {
        return new ClienteInput(nome, cognome, tel, "", "", "", "");
    }
    static AppuntamentoInput app(int idCliente, String data, String ora, int durata, StatoAppuntamento s) {
        return new AppuntamentoInput(idCliente, data, ora, durata, "Taglio", "", s);
    }
    static Path nuovaCartella() throws Exception { return Files.createTempDirectory("easyapp-test"); }

    public static void main(String[] args) throws Exception {
        String domani = util.DateUtil.formatData(LocalDate.now().plusDays(1));

        System.out.println("Persistenza");
        test("i file mancanti vengono creati", () -> {
            Path d = nuovaCartella().resolve("nuova");
            new Ambiente(d);
            assertTrue(Files.exists(d.resolve("clienti.json")) && Files.exists(d.resolve("appuntamenti.json")), "file non creati");
        });
        test("i dati sopravvivono alla chiusura (riapertura)", () -> {
            Path d = nuovaCartella();
            Ambiente a = new Ambiente(d);
            Cliente c = a.cc.crea(new ClienteInput("Mario", "Rossi", "333 1234567", "mario@rossi.it", "05/03/1990", "Via Roma 1", "VIP"));
            a.ac.crea(app(c.getId(), domani, "09:30", 45, StatoAppuntamento.PRENOTATO));
            Ambiente b = new Ambiente(d);
            assertEq(b.clienti.conta(), 1, "clienti riletti");
            Cliente r = b.cc.trova(c.getId());
            assertEq(r.getDataNascita(), LocalDate.of(1990, 3, 5), "data nascita");
            assertEq(r.getNote(), "VIP", "note");
            assertEq(b.appuntamenti.getTutti().size(), 1, "appuntamenti riletti");
            assertEq(b.appuntamenti.getTutti().get(0).getOra().toString(), "09:30", "ora");
        });
        test("JSON corrotto: copia di sicurezza, nessun crash, avviso", () -> {
            Path d = nuovaCartella();
            Files.writeString(d.resolve("clienti.json"), "{ questo non è json [", StandardCharsets.UTF_8);
            Ambiente a = new Ambiente(d);
            assertEq(a.clienti.conta(), 0, "clienti");
            assertEq(a.json.getAvvisi().size(), 1, "avvisi");
            try (var s = Files.list(d)) {
                assertTrue(s.anyMatch(p -> p.getFileName().toString().startsWith("clienti.json.corrotto-")), "copia mancante");
            }
        });
        test("data non valida nel JSON: trattata come file corrotto", () -> {
            Path d = nuovaCartella();
            Files.writeString(d.resolve("appuntamenti.json"),
                    "[{\"id\":1,\"idCliente\":1,\"data\":\"31/02/2026\",\"ora\":\"09:00\",\"durata\":30,\"servizio\":\"x\",\"stato\":\"PRENOTATO\"}]");
            Ambiente a = new Ambiente(d);
            assertEq(a.appuntamenti.getTutti().size(), 0, "appuntamenti");
            assertEq(a.json.getAvvisi().size(), 1, "avvisi");
        });
        test("voci incomplete ignorate ma file originale conservato", () -> {
            Path d = nuovaCartella();
            Files.writeString(d.resolve("clienti.json"),
                    "[{\"id\":1,\"nome\":\"Anna\",\"cognome\":\"Bianchi\"},{\"id\":2,\"nome\":\"SenzaCognome\"}]");
            Ambiente a = new Ambiente(d);
            assertEq(a.clienti.conta(), 1, "clienti validi");
            assertEq(a.json.getAvvisi().size(), 1, "avvisi");
        });
        test("file vuoto accettato", () -> {
            Path d = nuovaCartella();
            Files.writeString(d.resolve("clienti.json"), "");
            assertEq(new Ambiente(d).clienti.conta(), 0, "clienti");
        });

        System.out.println("Clienti");
        test("validazione campi", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            deveFallire(() -> a.cc.crea(cliente("", "Rossi", "")), "nome");
            deveFallire(() -> a.cc.crea(cliente("Mario", "  ", "")), "cognome");
            deveFallire(() -> a.cc.crea(cliente("Mario", "Rossi", "abc")), "telefono");
            deveFallire(() -> a.cc.crea(cliente("Mario", "Rossi", "123")), "telefono");
            deveFallire(() -> a.cc.crea(new ClienteInput("M", "R", "", "non-una-email", "", "", "")), "email");
            deveFallire(() -> a.cc.crea(new ClienteInput("M", "R", "", "", "31/02/1990", "", "")), "data");
            deveFallire(() -> a.cc.crea(new ClienteInput("M", "R", "", "", "01/01/2999", "", "")), "futuro");
            a.cc.crea(new ClienteInput("Mario", "Rossi", "", "", "", "", ""));
            a.cc.crea(cliente("Anna", "Verdi", "+39 333-123 4567"));
            assertEq(a.clienti.conta(), 2, "clienti validi inseriti");
        });
        test("id univoci", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            int i1 = a.cc.crea(cliente("A", "A", "")).getId();
            int i2 = a.cc.crea(cliente("B", "B", "")).getId();
            assertTrue(i1 != i2, "id duplicati");
        });
        test("ricerca per nome, cognome e telefono", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            a.cc.crea(cliente("Mario", "Rossi", "333 1234567"));
            a.cc.crea(cliente("Rosa", "Marini", "347 9876543"));
            a.cc.crea(cliente("Luca", "Bianchi", "+39 0444 123456"));
            assertEq(a.cc.cerca("mar", CriterioRicerca.NOME).size(), 1, "nome");
            assertEq(a.cc.cerca("mar", CriterioRicerca.COGNOME).size(), 1, "cognome");
            assertEq(a.cc.cerca("mar", CriterioRicerca.TUTTI).size(), 2, "tutti");
            assertEq(a.cc.cerca("3471", CriterioRicerca.TELEFONO).size(), 0, "telefono assente");
            assertEq(a.cc.cerca("347 987", CriterioRicerca.TELEFONO).size(), 1, "telefono con spazio");
            assertEq(a.cc.cerca("0444123", CriterioRicerca.TELEFONO).size(), 1, "telefono senza spazi");
            assertEq(a.cc.cerca("", CriterioRicerca.TUTTI).size(), 3, "vuoto = tutti");
        });
        test("modifica cliente mantiene id e data registrazione", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            LocalDate reg = c.getDataRegistrazione();
            a.cc.aggiorna(c.getId(), cliente("Marco", "Rossi", "333 111222"));
            Cliente r = a.cc.trova(c.getId());
            assertEq(r.getNome(), "Marco", "nome"); assertEq(r.getDataRegistrazione(), reg, "registrazione");
        });

        System.out.println("Appuntamenti");
        test("sovrapposizioni: bloccate, adiacenti ok, annullati ignorati", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            Cliente d = a.cc.crea(cliente("Anna", "Verdi", ""));
            Appuntamento base = a.ac.crea(app(c.getId(), domani, "10:00", 60, StatoAppuntamento.PRENOTATO));
            deveFallire(() -> a.ac.crea(app(d.getId(), domani, "10:30", 30, StatoAppuntamento.PRENOTATO)), "sovrappone");
            deveFallire(() -> a.ac.crea(app(d.getId(), domani, "09:30", 45, StatoAppuntamento.PRENOTATO)), "sovrappone");
            deveFallire(() -> a.ac.crea(app(d.getId(), domani, "09:00", 180, StatoAppuntamento.PRENOTATO)), "sovrappone");
            a.ac.crea(app(d.getId(), domani, "11:00", 30, StatoAppuntamento.PRENOTATO));  // adiacente dopo
            a.ac.crea(app(d.getId(), domani, "09:00", 60, StatoAppuntamento.PRENOTATO));  // adiacente prima
            a.ac.cambiaStato(base.getId(), StatoAppuntamento.ANNULLATO);
            a.ac.crea(app(d.getId(), domani, "10:00", 60, StatoAppuntamento.PRENOTATO));  // slot liberato
            deveFallire(() -> a.ac.cambiaStato(base.getId(), StatoAppuntamento.PRENOTATO), "sovrappone");
        });
        test("modificare un appuntamento non confligge con se stesso", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            Appuntamento x = a.ac.crea(app(c.getId(), domani, "10:00", 60, StatoAppuntamento.PRENOTATO));
            a.ac.aggiorna(x.getId(), app(c.getId(), domani, "10:15", 30, StatoAppuntamento.PRENOTATO));
            assertEq(a.ac.trova(x.getId()).getOra().toString(), "10:15", "ora aggiornata");
        });
        test("validazione appuntamento", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            deveFallire(() -> a.ac.crea(app(999, domani, "10:00", 30, StatoAppuntamento.PRENOTATO)), "cliente");
            deveFallire(() -> a.ac.crea(app(c.getId(), "31/02/2030", "10:00", 30, StatoAppuntamento.PRENOTATO)), "data");
            deveFallire(() -> a.ac.crea(app(c.getId(), domani, "25:00", 30, StatoAppuntamento.PRENOTATO)), "orario");
            deveFallire(() -> a.ac.crea(app(c.getId(), domani, "10:00", 0, StatoAppuntamento.PRENOTATO)), "durata");
            deveFallire(() -> a.ac.crea(app(c.getId(), domani, "23:30", 60, StatoAppuntamento.PRENOTATO)), "mezzanotte");
            deveFallire(() -> a.ac.crea(new AppuntamentoInput(c.getId(), domani, "10:00", 30, " ", "", StatoAppuntamento.PRENOTATO)), "servizio");
        });
        test("eliminazione cliente elimina i suoi appuntamenti (nessun riferimento orfano) con un solo aggiornamento", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            Cliente d = a.cc.crea(cliente("Anna", "Verdi", ""));
            a.ac.crea(app(c.getId(), domani, "09:00", 30, StatoAppuntamento.PRENOTATO));
            a.ac.crea(app(c.getId(), domani, "10:00", 30, StatoAppuntamento.PRENOTATO));
            a.ac.crea(app(d.getId(), domani, "11:00", 30, StatoAppuntamento.PRENOTATO));
            AtomicInteger notifiche = new AtomicInteger();
            a.notifier.aggiungiAscoltatore(notifiche::incrementAndGet);
            a.cc.elimina(c.getId());
            assertEq(notifiche.get(), 1, "notifiche");
            assertEq(a.appuntamenti.getTutti().size(), 1, "appuntamenti rimasti");
            assertEq(a.appuntamenti.getTutti().get(0).getIdCliente(), d.getId(), "appuntamento di Anna");
            Ambiente b = new Ambiente(a.cartella);
            assertEq(b.appuntamenti.getTutti().size(), 1, "persistenza dopo cascata");
        });
        test("statistiche cliente (totale, futuri, completati, ultimo, prossimo)", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            String ieri = util.DateUtil.formatData(LocalDate.now().minusDays(1));
            String altroIeri = util.DateUtil.formatData(LocalDate.now().minusDays(2));
            String fra3 = util.DateUtil.formatData(LocalDate.now().plusDays(3));
            a.ac.crea(app(c.getId(), altroIeri, "10:00", 30, StatoAppuntamento.COMPLETATO));
            Appuntamento ultimo = a.ac.crea(app(c.getId(), ieri, "10:00", 30, StatoAppuntamento.COMPLETATO));
            a.ac.crea(app(c.getId(), domani, "10:00", 30, StatoAppuntamento.PRENOTATO));
            a.ac.crea(app(c.getId(), fra3, "10:00", 30, StatoAppuntamento.PRENOTATO));
            a.ac.crea(app(c.getId(), fra3, "15:00", 30, StatoAppuntamento.ANNULLATO));
            StatisticheCliente s = a.ac.statistiche(c.getId());
            assertEq(s.totale(), 5, "totale"); assertEq(s.futuri(), 2, "futuri"); assertEq(s.completati(), 2, "completati");
            assertEq(s.ultimo().getId(), ultimo.getId(), "ultimo"); assertEq(s.prossimo().getData(), LocalDate.now().plusDays(1), "prossimo");
            List<Appuntamento> storico = a.ac.storico(c.getId());
            assertTrue(storico.get(0).getInizio().isAfter(storico.get(storico.size() - 1).getInizio()), "storico ordinato dal più recente");
        });
        test("filtri: giorno, da oggi, stato, nome cliente", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            Cliente d = a.cc.crea(cliente("Anna", "Verdi", ""));
            String ieri = util.DateUtil.formatData(LocalDate.now().minusDays(1));
            a.ac.crea(app(c.getId(), ieri, "10:00", 30, StatoAppuntamento.COMPLETATO));
            a.ac.crea(app(c.getId(), domani, "10:00", 30, StatoAppuntamento.PRENOTATO));
            a.ac.crea(app(d.getId(), domani, "11:00", 30, StatoAppuntamento.ANNULLATO));
            LocalDate dom = LocalDate.now().plusDays(1);
            assertEq(a.ac.cerca(AppuntamentoController.Vista.GIORNO, dom, null, "").size(), 2, "giorno");
            assertEq(a.ac.cerca(AppuntamentoController.Vista.DA_OGGI, null, null, "").size(), 2, "da oggi");
            assertEq(a.ac.cerca(AppuntamentoController.Vista.TUTTI, null, StatoAppuntamento.ANNULLATO, "").size(), 1, "stato");
            assertEq(a.ac.cerca(AppuntamentoController.Vista.TUTTI, null, null, "verdi anna").size(), 1, "cliente");
            assertEq(a.ac.cerca(AppuntamentoController.Vista.TUTTI, null, null, "anna verdi").size(), 1, "cliente invertito");
        });
        test("riepilogo dashboard", () -> {
            Ambiente a = new Ambiente(nuovaCartella());
            Cliente c = a.cc.crea(cliente("Mario", "Rossi", ""));
            String oggi = util.DateUtil.formatData(LocalDate.now());
            a.ac.crea(app(c.getId(), oggi, "00:05", 10, StatoAppuntamento.COMPLETATO));
            a.ac.crea(app(c.getId(), domani, "10:00", 30, StatoAppuntamento.PRENOTATO));
            var r = a.ac.riepilogo();
            assertEq(r.clientiTotali(), 1, "clienti"); assertEq(r.appuntamentiOggi(), 1, "oggi");
            assertEq(r.appuntamentiFuturi(), 1, "futuri"); assertEq(r.appuntamentiCompletati(), 1, "completati");
        });

        System.out.println("\nRisultato: " + ok + " superati, " + ko + " falliti");
        System.exit(ko == 0 ? 0 : 1);
    }
}
