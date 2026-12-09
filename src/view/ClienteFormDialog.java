package view;

import controller.ClienteController;
import controller.ClienteInput;
import model.Cliente;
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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Modulo per inserire o modificare un cliente. Gli errori compaiono nel modulo, senza chiuderlo. */
public class ClienteFormDialog extends JDialog {
    private final ClienteController controller;
    private final Cliente esistente;
    private Cliente risultato;

    private final CampoTesto nome = new CampoTesto("", 16);
    private final CampoTesto cognome = new CampoTesto("", 16);
    private final CampoTesto telefono = new CampoTesto("es. 333 1234567", 16);
    private final CampoTesto email = new CampoTesto("nome@esempio.it", 16);
    private final CampoTesto dataNascita = new CampoTesto("gg/mm/aaaa", 16);
    private final CampoTesto indirizzo = new CampoTesto("Via, numero, città", 16);
    private final JTextArea note = new JTextArea(4, 20);
    private final JLabel errore = new JLabel(" ");

    /** Mostra il modulo; restituisce il cliente salvato oppure null se l'utente annulla. */
    public static Cliente mostra(Window owner, ClienteController controller, Cliente daModificare) {
        ClienteFormDialog d = new ClienteFormDialog(owner, controller, daModificare);
        d.setVisible(true);
        return d.risultato;
    }

    private ClienteFormDialog(Window owner, ClienteController controller, Cliente esistente) {
        super(owner, esistente == null ? "Nuovo cliente" : "Modifica cliente", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.esistente = esistente;
        costruisci();
        if (esistente != null) {
            riempi(esistente);
        }
        pack();
        setMinimumSize(new Dimension(560, getHeight()));
        setLocationRelativeTo(owner);
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { nome.requestFocusInWindow(); }
        });
    }

    private void costruisci() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel contenuto = new JPanel(new GridBagLayout());
        contenuto.setBackground(Theme.CARD);
        contenuto.setBorder(new EmptyBorder(20, 24, 16, 24));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.anchor = GridBagConstraints.NORTHWEST;

        riga(contenuto, g, 0, cella("Nome *", nome), cella("Cognome *", cognome));
        riga(contenuto, g, 1, cella("Telefono", telefono), cella("Email", email));
        riga(contenuto, g, 2, cella("Data di nascita", dataNascita), cella("Indirizzo", indirizzo));

        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setFont(Theme.FONT);
        note.setForeground(Theme.TEXT);
        note.setBorder(new EmptyBorder(4, 4, 4, 4));
        JScrollPane scrollNote = Theme.scrollConBordo(note);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        g.insets = new Insets(0, 0, 6, 0);
        contenuto.add(cella("Note", scrollNote), g);

        errore.setForeground(Theme.DANGER);
        errore.setFont(Theme.FONT_SMALL_BOLD);
        g.gridy = 4;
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
        g.gridy = 5;
        g.insets = new Insets(0, 0, 0, 0);
        contenuto.add(pulsanti, g);

        setContentPane(contenuto);
        getRootPane().setDefaultButton(salva);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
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

    private void riempi(Cliente c) {
        nome.setText(c.getNome());
        cognome.setText(c.getCognome());
        telefono.setText(c.getTelefono());
        email.setText(c.getEmail());
        dataNascita.setText(DateUtil.formatData(c.getDataNascita()));
        indirizzo.setText(c.getIndirizzo());
        note.setText(c.getNote());
    }

    private void salva(ActionEvent e) {
        ClienteInput input = new ClienteInput(nome.getText(), cognome.getText(), telefono.getText(),
                email.getText(), dataNascita.getText(), indirizzo.getText(), note.getText());
        try {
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
