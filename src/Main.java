import controller.AppuntamentoController;
import controller.ClienteController;
import persistence.JsonManager;
import service.AppuntamentoService;
import service.ChangeNotifier;
import service.ClienteService;
import service.DemoData;
import util.AppException;
import view.MainFrame;
import view.ui.Messaggi;
import view.ui.Theme;

import javax.swing.SwingUtilities;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Punto di avvio di EasyAppointment.
 *
 * Opzioni (facoltative):
 *   --demo            carica clienti e appuntamenti di esempio se gli archivi sono vuoti
 *   --dati=CARTELLA   usa una cartella dati diversa da quella predefinita
 */
public class Main {
    public static void main(String[] args) {
        boolean demo = false;
        String cartella = null;
        for (String a : args) {
            if (a.equals("--demo")) {
                demo = true;
            } else if (a.startsWith("--dati=")) {
                cartella = a.substring("--dati=".length());
            }
        }
        final boolean caricaDemo = demo;
        final String cartellaDati = cartella;
        SwingUtilities.invokeLater(() -> avvia(caricaDemo, cartellaDati));
    }

    private static void avvia(boolean demo, String cartellaDati) {
        Theme.installa();
        try {
            JsonManager json = new JsonManager(trovaCartellaDati(cartellaDati));
            ChangeNotifier notifier = new ChangeNotifier();
            ClienteService clienti = new ClienteService(json, notifier);
            AppuntamentoService appuntamenti = new AppuntamentoService(json, notifier, clienti);

            if (demo) {
                DemoData.popola(clienti, appuntamenti);
            }
            if (!json.getAvvisi().isEmpty()) {
                Messaggi.avviso(null, String.join("\n\n", json.getAvvisi()));
            }

            ClienteController clienteController = new ClienteController(clienti, appuntamenti, notifier);
            AppuntamentoController appuntamentoController = new AppuntamentoController(appuntamenti, clienti, notifier);
            new MainFrame(clienteController, appuntamentoController).setVisible(true);
        } catch (AppException e) {
            Messaggi.errore(null, e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Se il programma parte da EasyAppointment.jar usa la cartella "data" accanto al jar
     * (così funziona anche con il doppio clic); altrimenti usa "data" nella cartella corrente.
     */
    private static Path trovaCartellaDati(String indicata) {
        if (indicata != null && !indicata.isBlank()) {
            return Paths.get(indicata).toAbsolutePath();
        }
        try {
            Path origine = Paths.get(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(origine) && origine.toString().endsWith(".jar")) {
                return origine.toAbsolutePath().getParent().resolve("data");
            }
        } catch (Exception e) {
            // si usa la cartella corrente
        }
        return Paths.get("data").toAbsolutePath();
    }
}
