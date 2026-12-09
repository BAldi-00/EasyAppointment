package view;

import controller.AppuntamentoController;
import controller.ClienteController;
import model.Cliente;
import service.CriterioRicerca;
import view.ui.CampoTesto;
import view.ui.ListTableModel;
import view.ui.ListTableModel.Colonna;
import view.ui.RoundedButton;
import view.ui.RoundedPanel;
import view.ui.Theme;
import view.ui.WrapLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Sezione Clienti: elenco con ricerca e, a parte, la scheda dettagliata del cliente scelto. */
public class ClientiPanel extends JPanel {
    private static final String CARTA_ELENCO = "elenco";
    private static final String CARTA_SCHEDA = "scheda";

    private final ClienteController controller;
    private final CardLayout carte = new CardLayout();
    private final JPanel contenitore = new JPanel(carte);
    private final ClienteDetailPanel scheda;

    private final ListTableModel<Cliente> modello;
    private final JTable tabella;
    private final CampoTesto ricerca = new CampoTesto("Cerca un cliente…", 22);
    private final JComboBox<CriterioRicerca> criterio = new JComboBox<>(CriterioRicerca.values());
    private final JLabel conteggio = Theme.sottotitolo(" ");
    private final RoundedButton apri = new RoundedButton("Apri scheda", RoundedButton.Stile.PRIMARIO);
    private final RoundedButton modifica = new RoundedButton("Modifica", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton elimina = new RoundedButton("Elimina", RoundedButton.Stile.PERICOLO);

    public ClientiPanel(ClienteController controller, AppuntamentoController appuntamenti) {
        this.controller = controller;
        this.modello = new ListTableModel<>(
                new Colonna<Cliente>("ID", Cliente::getId, Integer.class),
                new Colonna<Cliente>("Cognome", Cliente::getCognome),
                new Colonna<Cliente>("Nome", Cliente::getNome),
                new Colonna<Cliente>("Telefono", Cliente::getTelefono),
                new Colonna<Cliente>("Email", Cliente::getEmail),
                new Colonna<Cliente>("Appuntamenti", c -> controller.numeroAppuntamenti(c.getId()), Integer.class));
        this.tabella = new JTable(modello);
        this.scheda = new ClienteDetailPanel(controller, appuntamenti, this::mostraElenco);

        setLayout(new BorderLayout());
        contenitore.setOpaque(false);
        contenitore.add(costruisciElenco(), CARTA_ELENCO);
        contenitore.add(scheda, CARTA_SCHEDA);
        add(contenitore, BorderLayout.CENTER);

        controller.aggiungiAscoltatore(this::aggiorna);
        aggiorna();
    }

    private JPanel costruisciElenco() {
        JPanel elenco = new JPanel(new BorderLayout(0, 14));
        elenco.setBackground(Theme.BACKGROUND);
        elenco.setBorder(new EmptyBorder(24, 28, 24, 28));

        // intestazione
        JPanel testa = new JPanel(new BorderLayout(16, 0));
        testa.setOpaque(false);
        JPanel titoli = new JPanel();
        titoli.setOpaque(false);
        titoli.setLayout(new BoxLayout(titoli, BoxLayout.Y_AXIS));
        JLabel titolo = Theme.titolo("Clienti");
        titolo.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteggio.setAlignmentX(Component.LEFT_ALIGNMENT);
        titoli.add(titolo);
        titoli.add(Box.createVerticalStrut(2));
        titoli.add(conteggio);
        testa.add(titoli, BorderLayout.CENTER);
        RoundedButton nuovo = new RoundedButton("Nuovo cliente", RoundedButton.Stile.PRIMARIO);
        nuovo.addActionListener(e -> ClienteFormDialog.mostra(SwingUtilities.getWindowAncestor(this), controller, null));
        JPanel destra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        destra.setOpaque(false);
        destra.add(nuovo);
        testa.add(destra, BorderLayout.EAST);

        // barra di ricerca
        RoundedPanel barra = new RoundedPanel(14, Theme.CARD, Theme.BORDER);
        barra.setLayout(new BorderLayout(10, 0));
        barra.setBorder(new EmptyBorder(10, 12, 10, 12));
        barra.add(ricerca, BorderLayout.CENTER);
        barra.add(criterio, BorderLayout.EAST);
        ricerca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aggiorna(); }
            @Override public void removeUpdate(DocumentEvent e) { aggiorna(); }
            @Override public void changedUpdate(DocumentEvent e) { aggiorna(); }
        });
        criterio.addActionListener(e -> aggiorna());

        JPanel nord = new JPanel(new BorderLayout(0, 14));
        nord.setOpaque(false);
        nord.add(testa, BorderLayout.NORTH);
        nord.add(barra, BorderLayout.CENTER);
        elenco.add(nord, BorderLayout.NORTH);

        // tabella
        Theme.stileTabella(tabella);
        tabella.setAutoCreateRowSorter(true);
        Theme.larghezzeColonne(tabella, 50, 140, 130, 130, 220, 100);
        JScrollPane scroll = new JScrollPane(tabella);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.CARD);
        RoundedPanel cardTabella = new RoundedPanel(16, Theme.CARD, Theme.BORDER);
        cardTabella.setLayout(new BorderLayout());
        cardTabella.setBorder(new EmptyBorder(6, 6, 6, 6));
        cardTabella.add(scroll, BorderLayout.CENTER);
        elenco.add(cardTabella, BorderLayout.CENTER);

        tabella.getSelectionModel().addListSelectionListener(e -> aggiornaPulsanti());
        tabella.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && clienteSelezionato() != null) {
                    apriScheda(clienteSelezionato().getId());
                }
            }
        });

        // azioni sul cliente selezionato
        apri.addActionListener(e -> {
            Cliente c = clienteSelezionato();
            if (c != null) {
                apriScheda(c.getId());
            }
        });
        modifica.addActionListener(e -> {
            Cliente c = clienteSelezionato();
            if (c != null) {
                ClienteFormDialog.mostra(SwingUtilities.getWindowAncestor(this), controller, c);
            }
        });
        elimina.addActionListener(e -> {
            Cliente c = clienteSelezionato();
            if (c != null) {
                AzioniCliente.elimina(this, controller, c);
            }
        });
        JPanel azioni = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 0));
        azioni.setOpaque(false);
        azioni.add(apri);
        azioni.add(modifica);
        azioni.add(elimina);
        elenco.add(azioni, BorderLayout.SOUTH);
        aggiornaPulsanti();
        return elenco;
    }

    private Cliente clienteSelezionato() {
        int riga = tabella.getSelectedRow();
        return riga < 0 ? null : modello.getRiga(tabella.convertRowIndexToModel(riga));
    }

    private void aggiornaPulsanti() {
        boolean selezionato = clienteSelezionato() != null;
        apri.setEnabled(selezionato);
        modifica.setEnabled(selezionato);
        elimina.setEnabled(selezionato);
    }

    /** Ricarica l'elenco applicando la ricerca corrente e mantenendo il cliente selezionato. */
    public void aggiorna() {
        Cliente selezionato = clienteSelezionato();
        int idSelezionato = selezionato == null ? -1 : selezionato.getId();
        var risultati = controller.cerca(ricerca.getText(), (CriterioRicerca) criterio.getSelectedItem());
        modello.setRighe(risultati);
        for (int i = 0; i < modello.getRowCount(); i++) {
            if (modello.getRiga(i).getId() == idSelezionato) {
                int vista = tabella.convertRowIndexToView(i);
                tabella.getSelectionModel().setSelectionInterval(vista, vista);
                break;
            }
        }
        int totale = controller.tutti().size();
        boolean filtrato = !ricerca.getText().isBlank();
        conteggio.setText(filtrato
                ? risultati.size() + " risultati su " + totale + (totale == 1 ? " cliente" : " clienti")
                : totale + (totale == 1 ? " cliente registrato" : " clienti registrati"));
        aggiornaPulsanti();
    }

    /** Mostra la scheda del cliente indicato. */
    public void apriScheda(int idCliente) {
        scheda.setCliente(idCliente);
        carte.show(contenitore, CARTA_SCHEDA);
    }

    public void mostraElenco() {
        scheda.chiudi();
        carte.show(contenitore, CARTA_ELENCO);
    }
}
