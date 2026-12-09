package view;

import controller.AppuntamentoController;
import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import util.DateUtil;
import view.ui.ListTableModel;
import view.ui.ListTableModel.Colonna;
import view.ui.RoundedButton;
import view.ui.StatoCellRenderer;
import view.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Storico completo degli appuntamenti di un cliente, con filtro per stato e descrizione. */
public class StoricoDialog extends JDialog {
    private final AppuntamentoController controller;
    private final int idCliente;
    private final ListTableModel<Appuntamento> modello = new ListTableModel<>(
            new Colonna<Appuntamento>("Data", a -> DateUtil.formatData(a.getData())),
            new Colonna<Appuntamento>("Ora", a -> DateUtil.formatOra(a.getOra())),
            new Colonna<Appuntamento>("Servizio", Appuntamento::getServizio),
            new Colonna<Appuntamento>("Durata", a -> a.getDurata() + " min"),
            new Colonna<Appuntamento>("Stato", Appuntamento::getStato),
            new Colonna<Appuntamento>("Descrizione", a -> a.getDescrizione() == null ? "" : a.getDescrizione()));
    private final JComboBox<Object> filtro = new JComboBox<>();
    private final JLabel riepilogo = Theme.sottotitolo(" ");

    public static void mostra(Window owner, AppuntamentoController controller, Cliente cliente) {
        new StoricoDialog(owner, controller, cliente).setVisible(true);
    }

    private StoricoDialog(Window owner, AppuntamentoController controller, Cliente cliente) {
        super(owner, "Storico appuntamenti", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.idCliente = cliente.getId();

        JPanel contenuto = new JPanel(new BorderLayout(0, 12));
        contenuto.setBackground(Theme.BACKGROUND);
        contenuto.setBorder(new EmptyBorder(20, 24, 16, 24));

        JPanel testa = new JPanel(new BorderLayout(12, 0));
        testa.setOpaque(false);
        JPanel titoli = new JPanel(new GridLayout(2, 1));
        titoli.setOpaque(false);
        JLabel titolo = new JLabel(cliente.getNomeCompleto());
        titolo.setFont(Theme.FONT_TITLE.deriveFont(20f));
        titolo.setForeground(Theme.TEXT);
        titoli.add(titolo);
        titoli.add(riepilogo);
        testa.add(titoli, BorderLayout.CENTER);

        filtro.addItem("Tutti gli stati");
        for (StatoAppuntamento s : StatoAppuntamento.values()) {
            filtro.addItem(s);
        }
        filtro.addActionListener(e -> carica());
        testa.add(filtro, BorderLayout.EAST);
        contenuto.add(testa, BorderLayout.NORTH);

        JTable tabella = new JTable(modello);
        Theme.stileTabella(tabella);
        tabella.getColumnModel().getColumn(4).setCellRenderer(new StatoCellRenderer());
        Theme.larghezzeColonne(tabella, 90, 60, 140, 70, 110, 260);
        JScrollPane scroll = new JScrollPane(tabella);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.CARD);
        contenuto.add(scroll, BorderLayout.CENTER);

        RoundedButton chiudi = new RoundedButton("Chiudi", RoundedButton.Stile.PRIMARIO);
        chiudi.addActionListener(e -> dispose());
        JPanel sud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sud.setOpaque(false);
        sud.add(chiudi);
        contenuto.add(sud, BorderLayout.SOUTH);

        setContentPane(contenuto);
        getRootPane().setDefaultButton(chiudi);
        setSize(820, 480);
        setMinimumSize(new Dimension(560, 320));
        setLocationRelativeTo(owner);
        carica();
    }

    private void carica() {
        List<Appuntamento> tutti = controller.storico(idCliente);
        Object scelta = filtro.getSelectedItem();
        List<Appuntamento> visibili = tutti.stream()
                .filter(a -> !(scelta instanceof StatoAppuntamento s) || a.getStato() == s)
                .toList();
        modello.setRighe(visibili);
        riepilogo.setText(visibili.size() + (visibili.size() == 1 ? " appuntamento" : " appuntamenti")
                + (visibili.size() != tutti.size() ? " (su " + tutti.size() + ")" : "") + ", dal più recente");
    }
}
