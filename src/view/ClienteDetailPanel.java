package view;

import controller.AppuntamentoController;
import controller.ClienteController;
import model.Appuntamento;
import model.Cliente;
import service.StatisticheCliente;
import util.DateUtil;
import util.Validator;
import view.ui.Avatar;
import view.ui.ListTableModel;
import view.ui.ListTableModel.Colonna;
import view.ui.Messaggi;
import view.ui.ResponsiveGridLayout;
import view.ui.RoundedButton;
import view.ui.RoundedPanel;
import view.ui.ScrollablePanel;
import view.ui.StatCard;
import view.ui.StatoCellRenderer;
import view.ui.Theme;
import view.ui.WrapLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Scheda dettagliata del cliente. Non è statica: mostra sempre il cliente corrente e si
 * aggiorna da sola quando cambiano i dati (modifica cliente, nuovi o eliminati appuntamenti).
 *
 * Responsive: sta dentro uno JScrollPane che ne segue la larghezza; le sezioni usano
 * ResponsiveGridLayout / WrapLayout, quindi su finestre strette vanno a capo su più righe.
 */
public class ClienteDetailPanel extends JPanel {
    private final ClienteController clienti;
    private final AppuntamentoController appuntamenti;
    private final Runnable tornaElenco;
    private int idCorrente = -1;

    private final JScrollPane scroll;
    private final Avatar avatar = new Avatar();
    private final JLabel nome = new JLabel();
    private final JLabel sottotitolo = Theme.sottotitolo(" ");
    private final JLabel vTelefono = new JLabel();
    private final JLabel vEmail = new JLabel();
    private final JLabel vNascita = new JLabel();
    private final JLabel vIndirizzo = new JLabel();
    private final JLabel vId = new JLabel();
    private final JLabel vRegistrazione = new JLabel();
    private final JTextArea note = new JTextArea(3, 20);

    private final StatCard cTotale = new StatCard("Appuntamenti totali", Theme.PRIMARY, 28);
    private final StatCard cFuturi = new StatCard("Appuntamenti futuri", Theme.WARNING, 28);
    private final StatCard cCompletati = new StatCard("Completati", Theme.SUCCESS, 28);
    private final StatCard cUltimo = new StatCard("Ultimo appuntamento", Theme.TEXT, 18);
    private final StatCard cProssimo = new StatCard("Prossimo appuntamento", Theme.PRIMARY, 18);

    private final ListTableModel<Appuntamento> modello;
    private final JTable tabella;
    private final JPanel corpoTabella = new JPanel(new BorderLayout());
    private final JLabel vuoto = new JLabel("Nessun appuntamento registrato per questo cliente", SwingConstants.CENTER);
    private final RoundedButton modificaAppuntamento = new RoundedButton("Modifica appuntamento", RoundedButton.Stile.SECONDARIO);
    private final RoundedButton eliminaAppuntamento = new RoundedButton("Elimina appuntamento", RoundedButton.Stile.PERICOLO);

    public ClienteDetailPanel(ClienteController clienti, AppuntamentoController appuntamenti, Runnable tornaElenco) {
        this.clienti = clienti;
        this.appuntamenti = appuntamenti;
        this.tornaElenco = tornaElenco;
        this.modello = new ListTableModel<>(
                new Colonna<Appuntamento>("Data", a -> DateUtil.formatData(a.getData())),
                new Colonna<Appuntamento>("Ora", a -> DateUtil.formatOra(a.getOra())),
                new Colonna<Appuntamento>("Servizio", Appuntamento::getServizio),
                new Colonna<Appuntamento>("Durata", a -> a.getDurata() + " min"),
                new Colonna<Appuntamento>("Stato", Appuntamento::getStato));
        this.tabella = new JTable(modello);
        this.scroll = costruisci();
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
        clienti.aggiungiAscoltatore(this::aggiorna);
    }

    // ------------------------------------------------------------------ costruzione

    private JScrollPane costruisci() {
        ScrollablePanel contenuto = new ScrollablePanel(new GridBagLayout());
        contenuto.setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedButton indietro = new RoundedButton("←  Torna all'elenco", RoundedButton.Stile.SECONDARIO);
        indietro.addActionListener(e -> tornaElenco.run());
        JPanel rigaIndietro = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rigaIndietro.setOpaque(false);
        rigaIndietro.add(indietro);

        // intestazione con avatar, nome e azioni sul cliente
        nome.setFont(Theme.FONT_TITLE);
        nome.setForeground(Theme.TEXT);
        JPanel testi = new JPanel();
        testi.setOpaque(false);
        testi.setLayout(new BoxLayout(testi, BoxLayout.Y_AXIS));
        nome.setAlignmentX(Component.LEFT_ALIGNMENT);
        sottotitolo.setAlignmentX(Component.LEFT_ALIGNMENT);
        testi.add(Box.createVerticalGlue());
        testi.add(nome);
        testi.add(Box.createVerticalStrut(2));
        testi.add(sottotitolo);
        testi.add(Box.createVerticalGlue());

        JPanel identita = new JPanel(new BorderLayout(16, 0));
        identita.setOpaque(false);
        identita.add(avatar, BorderLayout.WEST);
        identita.add(testi, BorderLayout.CENTER);

        RoundedButton modificaCliente = new RoundedButton("Modifica cliente", RoundedButton.Stile.SECONDARIO);
        RoundedButton nuovoAppuntamento = new RoundedButton("Nuovo appuntamento", RoundedButton.Stile.PRIMARIO);
        RoundedButton eliminaCliente = new RoundedButton("Elimina cliente", RoundedButton.Stile.PERICOLO);
        modificaCliente.addActionListener(e -> {
            Cliente c = clienti.trova(idCorrente);
            if (c != null) {
                ClienteFormDialog.mostra(finestra(), clienti, c);
            }
        });
        nuovoAppuntamento.addActionListener(e -> {
            Cliente c = clienti.trova(idCorrente);
            if (c != null) {
                AppuntamentoFormDialog.mostra(finestra(), appuntamenti, clienti, null, c, null);
            }
        });
        eliminaCliente.addActionListener(e -> {
            Cliente c = clienti.trova(idCorrente);
            if (c != null && AzioniCliente.elimina(this, clienti, c)) {
                chiudi();
                tornaElenco.run();
            }
        });
        JPanel azioniCliente = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 0));
        azioniCliente.setOpaque(false);
        azioniCliente.add(nuovoAppuntamento);
        azioniCliente.add(modificaCliente);
        azioniCliente.add(eliminaCliente);

        RoundedPanel intestazione = new RoundedPanel(16, Theme.CARD, Theme.BORDER);
        intestazione.setLayout(new BorderLayout(0, 14));
        intestazione.setBorder(new EmptyBorder(18, 20, 18, 20));
        intestazione.add(identita, BorderLayout.NORTH);
        intestazione.add(azioniCliente, BorderLayout.CENTER);

        // informazioni personali
        JPanel griglia = new JPanel(new ResponsiveGridLayout(220, 24, 14));
        griglia.setOpaque(false);
        griglia.add(Theme.coppia("Telefono", vTelefono));
        griglia.add(Theme.coppia("Email", vEmail));
        griglia.add(Theme.coppia("Data di nascita", vNascita));
        griglia.add(Theme.coppia("Indirizzo", vIndirizzo));
        griglia.add(Theme.coppia("ID cliente", vId));
        griglia.add(Theme.coppia("Cliente dal", vRegistrazione));

        note.setEditable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setFont(Theme.FONT);
        note.setForeground(Theme.TEXT);
        note.setBackground(new Color(0xF8F9FC));
        note.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane scrollNote = Theme.scrollConBordo(note);
        scrollNote.setPreferredSize(new Dimension(100, 80));
        JPanel cellaNote = new JPanel(new BorderLayout(0, 4));
        cellaNote.setOpaque(false);
        cellaNote.add(Theme.etichettaPiccola("Note personali"), BorderLayout.NORTH);
        cellaNote.add(scrollNote, BorderLayout.CENTER);

        JPanel infoCentro = new JPanel(new BorderLayout(0, 16));
        infoCentro.setOpaque(false);
        infoCentro.add(griglia, BorderLayout.NORTH);
        infoCentro.add(cellaNote, BorderLayout.CENTER);
        JPanel sezioneInfo = Theme.sezione("Informazioni personali", infoCentro);

        // contatori degli appuntamenti
        JPanel contatori = new JPanel(new ResponsiveGridLayout(190, 14, 14));
        contatori.setOpaque(false);
        contatori.add(cTotale);
        contatori.add(cFuturi);
        contatori.add(cCompletati);
        contatori.add(cUltimo);
        contatori.add(cProssimo);
        JPanel blocchiContatori = new JPanel(new BorderLayout(0, 10));
        blocchiContatori.setOpaque(false);
        blocchiContatori.add(Theme.etichettaSezione("Riepilogo appuntamenti"), BorderLayout.NORTH);
        blocchiContatori.add(contatori, BorderLayout.CENTER);

        // storico
        Theme.stileTabella(tabella);
        tabella.getColumnModel().getColumn(4).setCellRenderer(new StatoCellRenderer());
        Theme.larghezzeColonne(tabella, 100, 70, 220, 90, 120);
        tabella.getColumnModel().getColumn(4).setMinWidth(105);
        tabella.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    modificaSelezionato();
                }
            }
        });
        tabella.getSelectionModel().addListSelectionListener(e -> aggiornaPulsantiAppuntamento());
        corpoTabella.setOpaque(false);
        corpoTabella.add(tabella.getTableHeader(), BorderLayout.NORTH);
        corpoTabella.add(tabella, BorderLayout.CENTER);
        vuoto.setFont(Theme.FONT);
        vuoto.setForeground(Theme.MUTED);
        vuoto.setBorder(new EmptyBorder(24, 0, 24, 0));

        modificaAppuntamento.addActionListener(e -> modificaSelezionato());
        eliminaAppuntamento.addActionListener(e -> {
            Appuntamento a = appuntamentoSelezionato();
            if (a == null) {
                Messaggi.info(this, "Seleziona un appuntamento dalla tabella.");
            } else {
                AzioniCliente.eliminaAppuntamento(this, appuntamenti, a);
            }
        });
        RoundedButton storico = new RoundedButton("Visualizza storico", RoundedButton.Stile.SECONDARIO);
        storico.addActionListener(e -> {
            Cliente c = clienti.trova(idCorrente);
            if (c != null) {
                StoricoDialog.mostra(finestra(), appuntamenti, c);
            }
        });
        JPanel azioniStorico = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 0));
        azioniStorico.setOpaque(false);
        azioniStorico.add(modificaAppuntamento);
        azioniStorico.add(eliminaAppuntamento);
        azioniStorico.add(storico);

        JPanel tabellaOVuoto = new JPanel(new BorderLayout());
        tabellaOVuoto.setOpaque(false);
        tabellaOVuoto.add(corpoTabella, BorderLayout.CENTER);
        tabellaOVuoto.add(vuoto, BorderLayout.SOUTH);
        JPanel centroStorico = new JPanel(new BorderLayout(0, 12));
        centroStorico.setOpaque(false);
        centroStorico.add(azioniStorico, BorderLayout.NORTH);
        centroStorico.add(tabellaOVuoto, BorderLayout.CENTER);
        JPanel sezioneStorico = Theme.sezione("Storico appuntamenti", centroStorico);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(0, 0, 18, 0);
        JComponent[] blocchi = {rigaIndietro, intestazione, sezioneInfo, blocchiContatori, sezioneStorico};
        for (int i = 0; i < blocchi.length; i++) {
            g.gridy = i;
            contenuto.add(blocchi[i], g);
        }
        g.gridy = blocchi.length;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 0, 0);
        contenuto.add(Box.createGlue(), g);

        return contenuto.inScroll();
    }

    // ------------------------------------------------------------------ comportamento

    /** Mostra il cliente indicato. */
    public void setCliente(int idCliente) {
        this.idCorrente = idCliente;
        aggiorna();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    /** Smette di seguire il cliente corrente (quando si torna all'elenco). */
    public void chiudi() {
        idCorrente = -1;
    }

    /** Rilegge tutti i dati del cliente corrente. Se è stato eliminato, torna all'elenco. */
    public void aggiorna() {
        if (idCorrente < 0) {
            return;
        }
        Cliente c = clienti.trova(idCorrente);
        if (c == null) {
            idCorrente = -1;
            tornaElenco.run();
            return;
        }
        avatar.setTesto(c.getIniziali());
        nome.setText(c.getNomeCompleto());
        sottotitolo.setText("Cliente n. " + c.getId());
        vTelefono.setText(oTrattino(c.getTelefono()));
        vEmail.setText(oTrattino(c.getEmail()));
        vNascita.setText(DateUtil.dataODash(c.getDataNascita()));
        vIndirizzo.setText(oTrattino(c.getIndirizzo()));
        vId.setText(String.valueOf(c.getId()));
        vRegistrazione.setText(DateUtil.dataODash(c.getDataRegistrazione()));
        for (JLabel l : new JLabel[]{vTelefono, vEmail, vNascita, vIndirizzo, vId, vRegistrazione}) {
            l.setToolTipText(l.getText());
        }
        note.setText(Validator.vuoto(c.getNote()) ? "Nessuna nota." : c.getNote());
        note.setCaretPosition(0);

        StatisticheCliente s = appuntamenti.statistiche(c.getId());
        cTotale.setValore(String.valueOf(s.totale()));
        cFuturi.setValore(String.valueOf(s.futuri()));
        cCompletati.setValore(String.valueOf(s.completati()));
        impostaData(cUltimo, s.ultimo());
        impostaData(cProssimo, s.prossimo());

        var storico = appuntamenti.storico(c.getId());
        int selezionato = appuntamentoSelezionato() == null ? -1 : appuntamentoSelezionato().getId();
        modello.setRighe(storico);
        for (int i = 0; i < storico.size(); i++) {
            if (storico.get(i).getId() == selezionato) {
                tabella.setRowSelectionInterval(i, i);
            }
        }
        corpoTabella.setVisible(!storico.isEmpty());
        vuoto.setVisible(storico.isEmpty());
        aggiornaPulsantiAppuntamento();
        revalidate();
        repaint();
    }

    private void impostaData(StatCard card, Appuntamento a) {
        if (a == null) {
            card.setValore("—");
            card.setDettaglio("nessuno");
        } else {
            card.setValore(DateUtil.formatData(a.getData()));
            card.setDettaglio("alle " + DateUtil.formatOra(a.getOra()) + " · " + a.getServizio());
        }
    }

    private Appuntamento appuntamentoSelezionato() {
        int riga = tabella.getSelectedRow();
        return riga < 0 || riga >= modello.getRowCount() ? null : modello.getRiga(riga);
    }

    private void aggiornaPulsantiAppuntamento() {
        boolean selezionato = appuntamentoSelezionato() != null;
        modificaAppuntamento.setEnabled(selezionato);
        eliminaAppuntamento.setEnabled(selezionato);
    }

    private void modificaSelezionato() {
        Appuntamento a = appuntamentoSelezionato();
        Cliente c = clienti.trova(idCorrente);
        if (a == null) {
            Messaggi.info(this, "Seleziona un appuntamento dalla tabella.");
        } else if (c != null) {
            AppuntamentoFormDialog.mostra(finestra(), appuntamenti, clienti, a, c, null);
        }
    }

    private Window finestra() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private static String oTrattino(String s) {
        return Validator.vuoto(s) ? "—" : s;
    }
}
