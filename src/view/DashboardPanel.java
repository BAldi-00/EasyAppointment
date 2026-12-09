package view;

import controller.AppuntamentoController;
import controller.ClienteController;
import controller.Riepilogo;
import model.Appuntamento;
import util.DateUtil;
import view.ui.ListTableModel;
import view.ui.ListTableModel.Colonna;
import view.ui.ResponsiveGridLayout;
import view.ui.RoundedButton;
import view.ui.ScrollablePanel;
import view.ui.StatCard;
import view.ui.StatoCellRenderer;
import view.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

/** Schermata iniziale: riepilogo numerico e appuntamenti di oggi. */
public class DashboardPanel extends JPanel {
    private final ClienteController clienti;
    private final AppuntamentoController appuntamenti;

    private final StatCard cardClienti = new StatCard("Clienti totali", Theme.PRIMARY, 30);
    private final StatCard cardOggi = new StatCard("Appuntamenti di oggi", Theme.PRIMARY, 30);
    private final StatCard cardFuturi = new StatCard("Appuntamenti futuri", Theme.WARNING, 30);
    private final StatCard cardCompletati = new StatCard("Appuntamenti completati", Theme.SUCCESS, 30);
    private final JLabel data = Theme.sottotitolo(" ");
    private final JLabel conteggioOggi = Theme.sottotitolo(" ");

    private final ListTableModel<Appuntamento> modello;
    private final JTable tabella;
    private final JPanel corpoTabella = new JPanel(new BorderLayout());
    private final JLabel vuoto = new JLabel("Nessun appuntamento in programma per oggi", SwingConstants.CENTER);

    public DashboardPanel(ClienteController clienti, AppuntamentoController appuntamenti) {
        this.clienti = clienti;
        this.appuntamenti = appuntamenti;
        this.modello = new ListTableModel<>(
                new Colonna<Appuntamento>("Orario", a -> DateUtil.formatOra(a.getOra()) + " – " + DateUtil.formatOra(a.getOraFine())),
                new Colonna<Appuntamento>("Cliente", a -> appuntamenti.nomeCliente(a.getIdCliente())),
                new Colonna<Appuntamento>("Servizio", Appuntamento::getServizio),
                new Colonna<Appuntamento>("Durata", a -> a.getDurata() + " min"),
                new Colonna<Appuntamento>("Stato", Appuntamento::getStato));
        this.tabella = new JTable(modello);
        costruisci();
        clienti.aggiungiAscoltatore(this::aggiorna);
        // "appuntamenti futuri" dipende dall'ora attuale: ricalcolo ogni minuto
        new javax.swing.Timer(60_000, e -> aggiorna()).start();
        aggiorna();
    }

    private void costruisci() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        ScrollablePanel contenuto = new ScrollablePanel(new GridBagLayout());
        contenuto.setBorder(new EmptyBorder(24, 28, 24, 28));

        // intestazione: titolo a sinistra, azioni rapide a destra
        JPanel testa = new JPanel(new BorderLayout(16, 0));
        testa.setOpaque(false);
        JPanel titoli = new JPanel();
        titoli.setOpaque(false);
        titoli.setLayout(new BoxLayout(titoli, BoxLayout.Y_AXIS));
        JLabel titolo = Theme.titolo("Dashboard");
        titolo.setAlignmentX(Component.LEFT_ALIGNMENT);
        data.setAlignmentX(Component.LEFT_ALIGNMENT);
        titoli.add(titolo);
        titoli.add(Box.createVerticalStrut(2));
        titoli.add(data);
        testa.add(titoli, BorderLayout.CENTER);

        RoundedButton nuovoCliente = new RoundedButton("Nuovo cliente", RoundedButton.Stile.SECONDARIO);
        RoundedButton nuovoAppuntamento = new RoundedButton("Nuovo appuntamento", RoundedButton.Stile.PRIMARIO);
        nuovoCliente.addActionListener(e -> ClienteFormDialog.mostra(SwingUtilities.getWindowAncestor(this), clienti, null));
        nuovoAppuntamento.addActionListener(e -> AppuntamentoFormDialog.mostra(SwingUtilities.getWindowAncestor(this),
                appuntamenti, clienti, null, null, null));
        JPanel azioni = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        azioni.setOpaque(false);
        azioni.add(nuovoCliente);
        azioni.add(nuovoAppuntamento);
        testa.add(azioni, BorderLayout.EAST);

        // contatori: si dispongono su 1, 2 o 4 colonne in base alla larghezza
        JPanel contatori = new JPanel(new ResponsiveGridLayout(200, 16, 16));
        contatori.setOpaque(false);
        contatori.add(cardClienti);
        contatori.add(cardOggi);
        contatori.add(cardFuturi);
        contatori.add(cardCompletati);

        // tabella degli appuntamenti di oggi
        Theme.stileTabella(tabella);
        tabella.getColumnModel().getColumn(4).setCellRenderer(new StatoCellRenderer());
        Theme.larghezzeColonne(tabella, 130, 200, 170, 80, 120);
        tabella.getColumnModel().getColumn(4).setMinWidth(105);
        corpoTabella.setOpaque(false);
        corpoTabella.add(tabella.getTableHeader(), BorderLayout.NORTH);
        corpoTabella.add(tabella, BorderLayout.CENTER);
        vuoto.setFont(Theme.FONT);
        vuoto.setForeground(Theme.MUTED);
        vuoto.setBorder(new EmptyBorder(28, 0, 28, 0));

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(conteggioOggi, BorderLayout.NORTH);
        JPanel tabellaOVuoto = new JPanel(new BorderLayout());
        tabellaOVuoto.setOpaque(false);
        tabellaOVuoto.add(corpoTabella, BorderLayout.CENTER);
        tabellaOVuoto.add(vuoto, BorderLayout.SOUTH);
        centro.add(tabellaOVuoto, BorderLayout.CENTER);
        JPanel sezioneOggi = Theme.sezione("Appuntamenti di oggi", centro);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(0, 0, 20, 0);
        g.gridy = 0;
        contenuto.add(testa, g);
        g.gridy = 1;
        contenuto.add(contatori, g);
        g.gridy = 2;
        contenuto.add(sezioneOggi, g);
        g.gridy = 3;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 0, 0);
        contenuto.add(Box.createGlue(), g);

        add(contenuto.inScroll(), BorderLayout.CENTER);
    }

    /** Ricarica numeri e tabella dai dati correnti. */
    public void aggiorna() {
        Riepilogo r = appuntamenti.riepilogo();
        cardClienti.setValore(String.valueOf(r.clientiTotali()));
        cardOggi.setValore(String.valueOf(r.appuntamentiOggi()));
        cardFuturi.setValore(String.valueOf(r.appuntamentiFuturi()));
        cardCompletati.setValore(String.valueOf(r.appuntamentiCompletati()));
        cardOggi.setDettaglio("esclusi gli annullati");
        cardFuturi.setDettaglio("prenotati da adesso in poi");

        LocalDate oggi = LocalDate.now();
        String giorno = DateUtil.formatDataEstesa(oggi);
        data.setText(giorno.isEmpty() ? " " : Character.toUpperCase(giorno.charAt(0)) + giorno.substring(1));

        var oggiLista = appuntamenti.oggi();
        modello.setRighe(oggiLista);
        corpoTabella.setVisible(!oggiLista.isEmpty());
        vuoto.setVisible(oggiLista.isEmpty());
        conteggioOggi.setText(oggiLista.isEmpty() ? " "
                : oggiLista.size() + (oggiLista.size() == 1 ? " appuntamento" : " appuntamenti") + " in agenda");
        revalidate();
        repaint();
    }
}
