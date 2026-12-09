package view;

import controller.AppuntamentoController;
import controller.ClienteController;
import util.DateUtil;
import view.ui.Icons;
import view.ui.NavButton;
import view.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDate;

/** Finestra principale: menu laterale a sinistra e sezioni (Dashboard, Clienti, Appuntamenti) a destra. */
public class MainFrame extends JFrame {
    private static final String DASHBOARD = "dashboard";
    private static final String CLIENTI = "clienti";
    private static final String APPUNTAMENTI = "appuntamenti";

    private final CardLayout carte = new CardLayout();
    private final JPanel contenuto = new JPanel(carte);
    private final ClientiPanel clientiPanel;
    private final NavButton navDashboard = new NavButton("Dashboard", Icons.Tipo.DASHBOARD);
    private final NavButton navClienti = new NavButton("Clienti", Icons.Tipo.PERSONE);
    private final NavButton navAppuntamenti = new NavButton("Appuntamenti", Icons.Tipo.CALENDARIO);

    public MainFrame(ClienteController clienti, AppuntamentoController appuntamenti) {
        super("EasyAppointment");
        setIconImage(creaIcona());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        clientiPanel = new ClientiPanel(clienti, appuntamenti);
        DashboardPanel dashboard = new DashboardPanel(clienti, appuntamenti);
        AppuntamentiPanel agenda = new AppuntamentiPanel(appuntamenti, clienti, id -> {
            seleziona(CLIENTI);
            clientiPanel.apriScheda(id);
        });
        contenuto.setBackground(Theme.BACKGROUND);
        contenuto.add(dashboard, DASHBOARD);
        contenuto.add(clientiPanel, CLIENTI);
        contenuto.add(agenda, APPUNTAMENTI);

        setLayout(new BorderLayout());
        add(costruisciMenu(), BorderLayout.WEST);
        add(contenuto, BorderLayout.CENTER);

        setSize(1200, 750);                       // dimensione iniziale, ma la finestra resta ridimensionabile
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        seleziona(DASHBOARD);
    }

    private JPanel costruisciMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Theme.CARD);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER), new EmptyBorder(26, 18, 18, 18)));
        menu.setPreferredSize(new Dimension(232, 100));

        JLabel marchio = new JLabel("EasyAppointment");
        marchio.setFont(Theme.FONT.deriveFont(Font.BOLD, 19f));
        marchio.setForeground(Theme.PRIMARY);
        marchio.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel slogan = new JLabel("Clienti e appuntamenti");
        slogan.setFont(Theme.FONT_SMALL);
        slogan.setForeground(Theme.MUTED);
        slogan.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(marchio);
        menu.add(Box.createVerticalStrut(2));
        menu.add(slogan);
        menu.add(Box.createVerticalStrut(30));

        ButtonGroup gruppo = new ButtonGroup();
        for (NavButton b : new NavButton[]{navDashboard, navClienti, navAppuntamenti}) {
            gruppo.add(b);
            menu.add(b);
            menu.add(Box.createVerticalStrut(6));
        }
        navDashboard.addActionListener(e -> seleziona(DASHBOARD));
        navClienti.addActionListener(e -> {
            clientiPanel.mostraElenco();
            seleziona(CLIENTI);
        });
        navAppuntamenti.addActionListener(e -> seleziona(APPUNTAMENTI));

        menu.add(Box.createVerticalGlue());
        JLabel oggi = new JLabel(DateUtil.formatData(LocalDate.now()));
        oggi.setFont(Theme.FONT_SMALL);
        oggi.setForeground(Theme.MUTED);
        oggi.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(oggi);
        return menu;
    }

    private void seleziona(String nome) {
        carte.show(contenuto, nome);
        navDashboard.setSelected(DASHBOARD.equals(nome));
        navClienti.setSelected(CLIENTI.equals(nome));
        navAppuntamenti.setSelected(APPUNTAMENTI.equals(nome));
    }

    private static Image creaIcona() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.PRIMARY);
        g.fillRoundRect(0, 0, 63, 63, 18, 18);
        Icons.disegna(g, Icons.Tipo.CALENDARIO, 10, 10, 44, Color.WHITE);
        g.dispose();
        return img;
    }
}
