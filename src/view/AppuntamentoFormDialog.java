package view;

import controller.AppuntamentoController;
import controller.AppuntamentoInput;
import controller.ClienteController;
import model.Appuntamento;
import model.Cliente;
import model.StatoAppuntamento;
import service.AppuntamentoService;
import util.AppException;
import util.DateUtil;
import view.ui.CampoTesto;
import view.ui.Messaggi;
import view.ui.RoundedButton;
import view.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Modulo per prenotare o modificare un appuntamento. */
public class AppuntamentoFormDialog extends JDialog {
    private static final String[] SERVIZI_BASE = {"Consulenza", "Visita", "Trattamento", "Revisione", "Controllo"};

    private final AppuntamentoController controller;
    private final Appuntamento esistente;
    private Appuntamento risultato;

    private final JComboBox<Cliente> cliente = new JComboBox<>();
    private final CampoTesto data = new CampoTesto("gg/mm/aaaa", 10);
    private final CampoTesto ora = new CampoTesto("hh:mm", 6);
    private final JSpinner durata = new JSpinner(new SpinnerNumberModel(30, AppuntamentoService.DURATA_MIN,
            AppuntamentoService.DURATA_MAX, 5));
    private final JComboBox<String> servizio = new JComboBox<>();
    private final JComboBox<StatoAppuntamento> stato = new JComboBox<>(StatoAppuntamento.values());
    private final JTextArea descrizione = new JTextArea(3, 20);
    private final JLabel errore = new JLabel(" ");

    /**
     * Mostra il modulo e restituisce l'appuntamento salvato (o null se annullato).
     *
     * @param daModificare        appuntamento esistente, oppure null per crearne uno nuovo
     * @param clientePredefinito  cliente da selezionare (e bloccare) in un nuovo appuntamento; può essere null
     * @param dataPredefinita     data iniziale per un nuovo appuntamento; null = oggi
     */
    public static Appuntamento mostra(Window owner, AppuntamentoController controller, ClienteController clienti,
                                      Appuntamento daModificare, Cliente clientePredefinito, LocalDate dataPredefinita) {
        List<Cliente> elenco = clienti.tutti();
        if (elenco.isEmpty()) {
            Messaggi.info(owner, "Per prenotare un appuntamento serve almeno un cliente.\n"
                    + "Registra prima un cliente dalla sezione Clienti.");
            return null;
        }
        AppuntamentoFormDialog d = new AppuntamentoFormDialog(owner, controller, elenco, daModificare,
                clientePredefinito, dataPredefinita);
        d.setVisible(true);
        return d.risultato;
    }

    private AppuntamentoFormDialog(Window owner, AppuntamentoController controller, List<Cliente> elenco,
                                   Appuntamento esistente, Cliente clientePredefinito, LocalDate dataPredefinita) {
        super(owner, esistente == null ? "Nuovo appuntamento" : "Modifica appuntamento",
                ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.esistente = esistente;
        costruisci(elenco);
        if (esistente != null) {
            riempi(esistente, elenco);
        } else {
            valoriIniziali(clientePredefinito, dataPredefinita);
        }
        pack();
        setMinimumSize(new Dimension(560, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void costruisci(List<Cliente> elenco) {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel contenuto = new JPanel(new GridBagLayout());
        contenuto.setBackground(Theme.CARD);
        contenuto.setBorder(new EmptyBorder(20, 24, 16, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.anchor = GridBagConstraints.NORTHWEST;

        for (Cliente c : elenco) {
            cliente.addItem(c);
        }
        cliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Component comp = super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Cliente c) {
                    String tel = c.getTelefono() == null || c.getTelefono().isBlank() ? "" : "  ·  " + c.getTelefono();
                    setText(c.getCognomeNome() + tel);
                }
                return comp;
            }
        });

        Set<String> suggerimenti = new LinkedHashSet<>(controller.serviziSuggeriti());
        for (String s : SERVIZI_BASE) {
            boolean presente = suggerimenti.stream().anyMatch(x -> x.equalsIgnoreCase(s));
            if (!presente) {
                suggerimenti.add(s);
            }
        }
        for (String s : suggerimenti) {
            servizio.addItem(s);
        }
        servizio.setEditable(true);
        servizio.setSelectedItem("");
        Component editor = servizio.getEditor().getEditorComponent();
        if (editor instanceof JTextField tf) {
            Theme.stileCampo(tf);
        }

        note(descrizione);
        JScrollPane scrollDescrizione = Theme.scrollConBordo(descrizione);

        g.gridwidth = 2;
        g.gridx = 0;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 12, 0);
        contenuto.add(cella("Cliente *", cliente), g);

        riga(contenuto, g, 1, cella("Data *", data), cella("Ora di inizio *", ora));
        riga(contenuto, g, 2, cella("Durata (minuti) *", durata), cella("Stato", stato));

        g.gridwidth = 2;
        g.gridx = 0;
        g.gridy = 3;
        g.insets = new Insets(0, 0, 12, 0);
        contenuto.add(cella("Servizio richiesto *", servizio), g);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 6, 0);
        contenuto.add(cella("Descrizione / note", scrollDescrizione), g);

        errore.setForeground(Theme.DANGER);
        errore.setFont(Theme.FONT_SMALL_BOLD);
        g.gridy = 5;
        g.insets = new Insets(4, 0, 8, 0);
        contenuto.add(errore, g);

        RoundedButton annulla = new RoundedButton("Annulla", RoundedButton.Stile.SECONDARIO);
        RoundedButton salva = new RoundedButton("Salva", RoundedButton.Stile.PRIMARIO);
        annulla.addActionListener(e -> dispose());
        salva.addActionListener(this::salva);
        JPanel pulsanti = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pulsanti.setOpaque(false);
        pulsanti.add(annulla);
        pulsanti.add(salva);
        g.gridy = 6;
        g.insets = new Insets(0, 0, 0, 0);
        contenuto.add(pulsanti, g);

        setContentPane(contenuto);
        getRootPane().setDefaultButton(salva);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private static void note(JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.FONT);
        area.setForeground(Theme.TEXT);
        area.setBorder(new EmptyBorder(4, 4, 4, 4));
    }

    private static void riga(JPanel p, GridBagConstraints g, int y, JComponent sinistra, JComponent destra) {
        g.gridy = y;
        g.gridwidth = 1;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 12, 8);
        p.add(sinistra, g);
        g.gridx = 1;
        g.insets = new Insets(0, 8, 12, 0);
        p.add(destra, g);
    }

    private static JPanel cella(String etichetta, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(Theme.etichettaPiccola(etichetta), BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private void valoriIniziali(Cliente predefinito, LocalDate dataPredefinita) {
        if (predefinito != null) {
            for (int i = 0; i < cliente.getItemCount(); i++) {
                if (cliente.getItemAt(i).getId() == predefinito.getId()) {
                    cliente.setSelectedIndex(i);
                    break;
                }
            }
            cliente.setEnabled(false);
        }
        LocalDate giorno = dataPredefinita == null ? LocalDate.now() : dataPredefinita;
        data.setText(DateUtil.formatData(giorno));
        LocalTime adesso = LocalTime.now().plusMinutes(30);
        LocalTime proposta = LocalTime.of(adesso.getHour(), adesso.getMinute() < 30 ? 0 : 30);
        if (adesso.getHour() >= 22 || !giorno.equals(LocalDate.now())) {
            proposta = LocalTime.of(9, 0);
        }
        ora.setText(DateUtil.formatOra(proposta));
        stato.setSelectedItem(StatoAppuntamento.PRENOTATO);
    }

    private void riempi(Appuntamento a, List<Cliente> elenco) {
        List<Cliente> lista = new ArrayList<>(elenco);
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == a.getIdCliente()) {
                cliente.setSelectedIndex(i);
            }
        }
        data.setText(DateUtil.formatData(a.getData()));
        ora.setText(DateUtil.formatOra(a.getOra()));
        durata.setValue(a.getDurata());
        servizio.setSelectedItem(a.getServizio());
        stato.setSelectedItem(a.getStato());
        descrizione.setText(a.getDescrizione());
    }

    private void salva(ActionEvent e) {
        try {
            Cliente scelto = (Cliente) cliente.getSelectedItem();
            if (scelto == null) {
                throw new AppException("Seleziona un cliente.");
            }
            try {
                durata.commitEdit();
            } catch (java.text.ParseException ex) {
                throw new AppException("La durata deve essere un numero di minuti (es. 30).");
            }
            String testoServizio = ((JTextField) servizio.getEditor().getEditorComponent()).getText();
            AppuntamentoInput input = new AppuntamentoInput(scelto.getId(), data.getText(), ora.getText(),
                    ((Number) durata.getValue()).intValue(), testoServizio, descrizione.getText(),
                    (StatoAppuntamento) stato.getSelectedItem());
            risultato = esistente == null
                    ? controller.crea(input)
                    : controller.aggiorna(esistente.getId(), input);
            dispose();
        } catch (AppException ex) {
            errore.setText(Messaggi.html(ex.getMessage()));
            pack();
        }
    }
}
