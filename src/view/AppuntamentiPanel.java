package view;

import controller.AppuntamentoController;
import controller.AppuntamentoController.Vista;
import controller.ClienteController;
import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import util.AppException;
import util.DateUtil;
import view.ui.CampoTesto;
import view.ui.ListTableModel;
import view.ui.ListTableModel.Colonna;
import view.ui.Messaggi;
import view.ui.RoundedButton;
import view.ui.RoundedPanel;
import view.ui.StatoCellRenderer;
import view.ui.Theme;
import view.ui.WrapLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.function.Consumer;

/** Sezione Appuntamenti: agenda del giorno, prossimi appuntamenti, ricerca e filtri. */
public class AppuntamentiPanel extends JPanel {
    private static final String CARTA_TABELLA = "tabella";
    private static final String CARTA_VUOTO = "vuoto";

    private final AppuntamentoController controller;
    private final ClienteController clienti;
    private final Consumer<Integer> apriCliente;

    private final JComboBox<String> vista = new JComboBox<>(
            new String[]{"Giorno selezionato", "Da oggi in poi", "Tutti gli appuntamenti"});
    private final CampoTesto campoData = new CampoTesto("gg/mm/aaaa", 8);
    private final RoundedButton precedente = new RoundedButton("‹", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton successivo = new RoundedButton("›", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton oggi = new RoundedButton("Oggi", RoundedButton.Stile.SECONDARIO);
    private final JComboBox<Object> filtroStato = new JComboBox<>();
    private final CampoTesto cercaCliente = new CampoTesto("Cerca per cliente…", 18);
    private final JLabel riepilogo = Theme.sottotitolo(" ");
    private final JLabel avvisoData = new JLabel(" ");

    private final ListTableModel<Appuntamento> modello;
    private final JTable tabella;
    private final CardLayout carte = new CardLayout();
    private final JPanel areaTabella = new JPanel(carte);

    private final RoundedButton modifica = new RoundedButton("Modifica", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton completa = new RoundedButton("Segna completato", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton annulla = new RoundedButton("Annulla appuntamento", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton elimina = new RoundedButton("Elimina", RoundedButton.Stile.PERICOLO);
    private final RoundedButton schedaCliente = new RoundedButton("Scheda cliente", RoundedButton.Stile.SECONDARIO);

    private javax.swing.table.TableColumn colonnaData;
    private boolean dataVisibile = true;
    private LocalDate giorno = LocalDate.now();
    private boolean aggiornandoCampo = false;

    public AppuntamentiPanel(AppuntamentoController controller, ClienteController clienti, Consumer<Integer> apriCliente) {
        this.controller = controller;
        this.clienti = clienti;
        this.apriCliente = apriCliente;
        this.modello = new ListTableModel<>(
                new Colonna<Appuntamento>("Data", a -> DateUtil.formatData(a.getData())),
                new Colonna<Appuntamento>("Orario", a -> DateUtil.formatOra(a.getOra()) + " – " + DateUtil.formatOra(a.getOraFine())),
                new Colonna<Appuntamento>("Cliente", a -> controller.nomeCliente(a.getIdCliente())),
                new Colonna<Appuntamento>("Servizio", Appuntamento::getServizio),
                new Colonna<Appuntamento>("Durata", a -> a.getDurata() + " min"),
                new Colonna<Appuntamento>("Stato", Appuntamento::getStato));
        this.tabella = new JTable(modello);
        costruisci();
        controller.aggiungiAscoltatore(this::aggiorna);
        campoData.setText(DateUtil.formatData(giorno));
        aggiorna();
    }

    private void costruisci() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // intestazione
        JPanel testa = new JPanel(new BorderLayout(16, 0));
        testa.setOpaque(false);
        JPanel titoli = new JPanel();
        titoli.setOpaque(false);
        titoli.setLayout(new BoxLayout(titoli, BoxLayout.Y_AXIS));
        JLabel titolo = Theme.titolo("Appuntamenti");
        titolo.setAlignmentX(Component.LEFT_ALIGNMENT);
        riepilogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titoli.add(titolo);
        titoli.add(Box.createVerticalStrut(2));
        titoli.add(riepilogo);
        testa.add(titoli, BorderLayout.CENTER);
        RoundedButton nuovo = new RoundedButton("Nuovo appuntamento", RoundedButton.Stile.PRIMARIO);
        nuovo.addActionListener(e -> {
            LocalDate proposta = vista.getSelectedIndex() == 0 ? giorno : null;
            AppuntamentoFormDialog.mostra(SwingUtilities.getWindowAncestor(this), controller, clienti, null, null, proposta);
        });
        JPanel destra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        destra.setOpaque(false);
        destra.add(nuovo);
        testa.add(destra, BorderLayout.EAST);

        // filtri su due righe, così restano ordinati anche con la finestra stretta
        RoundedPanel filtri = new RoundedPanel(14, Theme.CARD, Theme.BORDER);
        filtri.setLayout(new BoxLayout(filtri, BoxLayout.Y_AXIS));
        filtri.setBorder(new EmptyBorder(10, 12, 10, 12));
        JPanel riga1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        riga1.setOpaque(false);
        riga1.add(vista);
        riga1.add(precedente);
        riga1.add(campoData);
        riga1.add(successivo);
        riga1.add(oggi);
        avvisoData.setForeground(Theme.DANGER);
        avvisoData.setFont(Theme.FONT_SMALL_BOLD);
        riga1.add(avvisoData);
        JPanel riga2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        riga2.setOpaque(false);
        filtroStato.addItem("Tutti gli stati");
        for (StatoAppuntamento s : StatoAppuntamento.values()) {
            filtroStato.addItem(s);
        }
        riga2.add(filtroStato);
        riga2.add(cercaCliente);
        riga1.setAlignmentX(Component.LEFT_ALIGNMENT);
        riga2.setAlignmentX(Component.LEFT_ALIGNMENT);
        filtri.add(riga1);
        filtri.add(Box.createVerticalStrut(8));
        filtri.add(riga2);

        JPanel nord = new JPanel(new BorderLayout(0, 14));
        nord.setOpaque(false);
        nord.add(testa, BorderLayout.NORTH);
        nord.add(filtri, BorderLayout.CENTER);
        add(nord, BorderLayout.NORTH);

        // tabella (oppure messaggio se non ci sono risultati)
        Theme.stileTabella(tabella);
        tabella.getColumnModel().getColumn(5).setCellRenderer(new StatoCellRenderer());
        Theme.larghezzeColonne(tabella, 90, 120, 180, 160, 80, 110);
        int[] minime = {90, 115, 100, 100, 70, 105};
        for (int i = 0; i < minime.length; i++) {
            tabella.getColumnModel().getColumn(i).setMinWidth(minime[i]);
        }
        colonnaData = tabella.getColumnModel().getColumn(0);
        JScrollPane scroll = new JScrollPane(tabella);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.CARD);
        JLabel vuoto = new JLabel("Nessun appuntamento corrisponde ai filtri selezionati", SwingConstants.CENTER);
        vuoto.setFont(Theme.FONT);
        vuoto.setForeground(Theme.MUTED);
        areaTabella.setOpaque(false);
        areaTabella.add(scroll, CARTA_TABELLA);
        areaTabella.add(vuoto, CARTA_VUOTO);
        RoundedPanel cardTabella = new RoundedPanel(16, Theme.CARD, Theme.BORDER);
        cardTabella.setLayout(new BorderLayout());
        cardTabella.setBorder(new EmptyBorder(6, 6, 6, 6));
        cardTabella.add(areaTabella, BorderLayout.CENTER);
        add(cardTabella, BorderLayout.CENTER);

        // azioni sull'appuntamento selezionato
        JPanel azioni = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 0));
        azioni.setOpaque(false);
        azioni.add(modifica);
        azioni.add(completa);
        azioni.add(annulla);
        azioni.add(schedaCliente);
        azioni.add(elimina);
        add(azioni, BorderLayout.SOUTH);

        collegaEventi();
        aggiornaPulsanti();
    }

    private void collegaEventi() {
        vista.addActionListener(e -> {
            boolean giornaliero = vista.getSelectedIndex() == 0;
            precedente.setEnabled(giornaliero);
            successivo.setEnabled(giornaliero);
            oggi.setEnabled(giornaliero);
            campoData.setEnabled(giornaliero);
            aggiorna();
        });
        filtroStato.addActionListener(e -> aggiorna());
        cercaCliente.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aggiorna(); }
            @Override public void removeUpdate(DocumentEvent e) { aggiorna(); }
            @Override public void changedUpdate(DocumentEvent e) { aggiorna(); }
        });
        campoData.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { dataDigitata(); }
            @Override public void removeUpdate(DocumentEvent e) { dataDigitata(); }
            @Override public void changedUpdate(DocumentEvent e) { dataDigitata(); }
        });
        precedente.addActionListener(e -> impostaGiorno(giorno.minusDays(1)));
        successivo.addActionListener(e -> impostaGiorno(giorno.plusDays(1)));
        oggi.addActionListener(e -> impostaGiorno(LocalDate.now()));

        tabella.getSelectionModel().addListSelectionListener(e -> aggiornaPulsanti());
        tabella.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    modificaSelezionato();
                }
            }
        });
        modifica.addActionListener(e -> modificaSelezionato());
        completa.addActionListener(e -> cambiaStato(StatoAppuntamento.COMPLETATO));
        annulla.addActionListener(e -> cambiaStato(StatoAppuntamento.ANNULLATO));
        elimina.addActionListener(e -> {
            Appuntamento a = selezionato();
            if (a != null) {
                AzioniCliente.eliminaAppuntamento(this, controller, a);
            }
        });
        schedaCliente.addActionListener(e -> {
            Appuntamento a = selezionato();
            if (a != null && clienti.trova(a.getIdCliente()) != null) {
                apriCliente.accept(a.getIdCliente());
            }
        });
    }

    /** L'utente scrive una data: la si usa solo quando è valida, altrimenti si mostra un avviso. */
    private void dataDigitata() {
        if (aggiornandoCampo) {
            return;
        }
        LocalDate d = DateUtil.leggiDataOppureNull(campoData.getText());
        if (d == null) {
            avvisoData.setText(campoData.getText().isBlank() ? " " : "Data non valida (gg/mm/aaaa)");
            return;
        }
        avvisoData.setText(" ");
        giorno = d;
        aggiorna();
    }

    private void impostaGiorno(LocalDate nuovo) {
        giorno = nuovo;
        aggiornandoCampo = true;
        campoData.setText(DateUtil.formatData(nuovo));
        aggiornandoCampo = false;
        avvisoData.setText(" ");
        aggiorna();
    }

    private Appuntamento selezionato() {
        int riga = tabella.getSelectedRow();
        return riga < 0 || riga >= modello.getRowCount() ? null : modello.getRiga(riga);
    }

    private void modificaSelezionato() {
        Appuntamento a = selezionato();
        if (a == null) {
            return;
        }
        Cliente c = clienti.trova(a.getIdCliente());
        AppuntamentoFormDialog.mostra(SwingUtilities.getWindowAncestor(this), controller, clienti, a, c, null);
    }

    private void cambiaStato(StatoAppuntamento stato) {
        Appuntamento a = selezionato();
        if (a == null) {
            return;
        }
        try {
            controller.cambiaStato(a.getId(), stato);
        } catch (AppException e) {
            Messaggi.errore(this, e.getMessage());
        }
    }

    private void aggiornaPulsanti() {
        Appuntamento a = selezionato();
        boolean s = a != null;
        modifica.setEnabled(s);
        elimina.setEnabled(s);
        completa.setEnabled(s && a.getStato() != StatoAppuntamento.COMPLETATO);
        annulla.setEnabled(s && a.getStato() != StatoAppuntamento.ANNULLATO);
        schedaCliente.setEnabled(s && clienti.trova(a.getIdCliente()) != null);
    }

    /** Ricarica la tabella con i filtri correnti, mantenendo la selezione quando possibile. */
    public void aggiorna() {
        Appuntamento attuale = selezionato();
        int idSelezionato = attuale == null ? -1 : attuale.getId();

        Vista v = switch (vista.getSelectedIndex()) {
            case 0 -> Vista.GIORNO;
            case 1 -> Vista.DA_OGGI;
            default -> Vista.TUTTI;
        };
        // nella vista "giorno selezionato" la colonna Data sarebbe ripetuta su ogni riga: la si nasconde
        boolean mostraData = v != Vista.GIORNO;
        if (mostraData != dataVisibile) {
            if (mostraData) {
                tabella.getColumnModel().addColumn(colonnaData);
                tabella.getColumnModel().moveColumn(tabella.getColumnCount() - 1, 0);
            } else {
                tabella.getColumnModel().removeColumn(colonnaData);
            }
            dataVisibile = mostraData;
        }
        Object sceltaStato = filtroStato.getSelectedItem();
        StatoAppuntamento stato = sceltaStato instanceof StatoAppuntamento s ? s : null;
        var risultati = controller.cerca(v, giorno, stato, cercaCliente.getText());
        modello.setRighe(risultati);
        for (int i = 0; i < risultati.size(); i++) {
            if (risultati.get(i).getId() == idSelezionato) {
                tabella.setRowSelectionInterval(i, i);
            }
        }
        carte.show(areaTabella, risultati.isEmpty() ? CARTA_VUOTO : CARTA_TABELLA);

        String quanti = risultati.size() + (risultati.size() == 1 ? " appuntamento" : " appuntamenti");
        String periodo = switch (v) {
            case GIORNO -> DateUtil.formatDataEstesa(giorno);
            case DA_OGGI -> "da oggi in poi";
            case TUTTI -> "tutto lo storico";
        };
        riepilogo.setText(periodo + "  ·  " + quanti);
        aggiornaPulsanti();
    }
}
