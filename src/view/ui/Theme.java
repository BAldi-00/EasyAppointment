package view.ui;

import model.StatoAppuntamento;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Colori, font e piccoli "costruttori" di componenti per avere uno stile uniforme. */
public final class Theme {
    public static final Color PRIMARY = new Color(0x5B5BD6);
    public static final Color PRIMARY_DARK = new Color(0x4646B8);
    public static final Color PRIMARY_SOFT = new Color(0xEEEEFC);
    public static final Color BACKGROUND = new Color(0xF4F5FA);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E4EF);
    public static final Color TEXT = new Color(0x1E2140);
    public static final Color MUTED = new Color(0x6C7090);
    public static final Color DANGER = new Color(0xD64550);
    public static final Color SUCCESS = new Color(0x1F9D6B);
    public static final Color WARNING = new Color(0xC7861A);

    public static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_BOLD = FONT.deriveFont(Font.BOLD);
    public static final Font FONT_SMALL = FONT.deriveFont(12f);
    public static final Font FONT_SMALL_BOLD = FONT_SMALL.deriveFont(Font.BOLD);
    public static final Font FONT_TITLE = FONT.deriveFont(Font.BOLD, 24f);
    public static final Font FONT_SECTION = FONT.deriveFont(Font.BOLD, 15f);

    private Theme() {
    }

    /** Da chiamare una volta, prima di creare le finestre. */
    public static void installa() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            MetalLookAndFeel.setCurrentTheme(new TemaViola());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // si resta con lo stile predefinito: l'applicazione funziona comunque
        }
        UIManager.put("ScrollBarUI", "view.ui.ModernScrollBarUI");
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Viewport.background", BACKGROUND);
        UIManager.put("ToolTip.background", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", new EmptyBorder(4, 8, 4, 8));
    }

    private static class TemaViola extends DefaultMetalTheme {
        private final ColorUIResource p1 = new ColorUIResource(0x5B5BD6);
        private final ColorUIResource p2 = new ColorUIResource(0xC9C9F0);
        private final ColorUIResource p3 = new ColorUIResource(0xE6E6FA);
        private final ColorUIResource s1 = new ColorUIResource(0xB9BCD0);
        private final ColorUIResource s2 = new ColorUIResource(0xD9DBE8);
        private final ColorUIResource s3 = new ColorUIResource(0xF4F5FA);
        private final FontUIResource f = new FontUIResource(FONT);
        private final FontUIResource fb = new FontUIResource(FONT_BOLD);

        @Override public String getName() { return "EasyAppointment"; }
        @Override protected ColorUIResource getPrimary1() { return p1; }
        @Override protected ColorUIResource getPrimary2() { return p2; }
        @Override protected ColorUIResource getPrimary3() { return p3; }
        @Override protected ColorUIResource getSecondary1() { return s1; }
        @Override protected ColorUIResource getSecondary2() { return s2; }
        @Override protected ColorUIResource getSecondary3() { return s3; }
        @Override public FontUIResource getControlTextFont() { return f; }
        @Override public FontUIResource getSystemTextFont() { return f; }
        @Override public FontUIResource getUserTextFont() { return f; }
        @Override public FontUIResource getMenuTextFont() { return f; }
        @Override public FontUIResource getSubTextFont() { return f; }
        @Override public FontUIResource getWindowTitleFont() { return fb; }
    }

    // ------------------------------------------------------------------ componenti

    public static JLabel titolo(String testo) {
        JLabel l = new JLabel(testo);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel sottotitolo(String testo) {
        JLabel l = new JLabel(testo);
        l.setFont(FONT);
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel etichettaSezione(String testo) {
        JLabel l = new JLabel(testo);
        l.setFont(FONT_SECTION);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel etichettaPiccola(String testo) {
        JLabel l = new JLabel(testo);
        l.setFont(FONT_SMALL_BOLD);
        l.setForeground(MUTED);
        return l;
    }

    public static Border bordoCampo(boolean focus) {
        return new CompoundBorder(new LineBorder(focus ? PRIMARY : BORDER, 1, true), new EmptyBorder(6, 10, 6, 10));
    }

    public static void stileCampo(JTextComponent c) {
        c.setFont(FONT);
        c.setForeground(TEXT);
        c.setBackground(Color.WHITE);
        c.setCaretColor(PRIMARY);
        c.setBorder(bordoCampo(false));
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.setBorder(bordoCampo(true)); }
            @Override public void focusLost(FocusEvent e) { c.setBorder(bordoCampo(false)); }
        });
    }

    public static JScrollPane scrollConBordo(JComponent contenuto) {
        JScrollPane sp = new JScrollPane(contenuto);
        sp.setBorder(bordoCampo(false));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static Color[] coloriStato(StatoAppuntamento s) {
        if (s == null) {
            return new Color[]{new Color(0xEEEEEE), MUTED};
        }
        return switch (s) {
            case PRENOTATO -> new Color[]{new Color(0xE6EBFF), new Color(0x3A45B5)};
            case COMPLETATO -> new Color[]{new Color(0xDDF5EA), new Color(0x16764F)};
            case ANNULLATO -> new Color[]{new Color(0xFCE4E6), new Color(0xB23A45)};
        };
    }

    /** Card bianca con titolo: contiene il contenuto indicato. */
    public static RoundedPanel sezione(String titolo, JComponent contenuto) {
        RoundedPanel p = new RoundedPanel(16, CARD, BORDER);
        p.setLayout(new BorderLayout(0, 12));
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        p.add(etichettaSezione(titolo), BorderLayout.NORTH);
        p.add(contenuto, BorderLayout.CENTER);
        return p;
    }

    /** Coppia "etichetta piccola + valore" usata nelle schede. */
    public static JPanel coppia(String etichetta, JLabel valore) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel e = etichettaPiccola(etichetta);
        e.setAlignmentX(Component.LEFT_ALIGNMENT);
        valore.setFont(FONT);
        valore.setForeground(TEXT);
        valore.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(e);
        p.add(Box.createVerticalStrut(2));
        p.add(valore);
        return p;
    }

    // --------------------------------------------------------------------- tabelle

    public static void stileTabella(JTable t) {
        t.setFont(FONT);
        t.setForeground(TEXT);
        t.setBackground(CARD);
        t.setRowHeight(36);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xEEF0F7));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new IntestazioneRenderer());
        h.setPreferredSize(new Dimension(10, 36));

        DefaultTableCellRenderer cella = new CellaRenderer();
        t.setDefaultRenderer(Object.class, cella);
        t.setDefaultRenderer(Number.class, cella);
    }

    /** Imposta le larghezze "ideali" delle colonne: la tabella le adatta allo spazio disponibile. */
    public static void larghezzeColonne(JTable t, int... larghezze) {
        for (int i = 0; i < larghezze.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(larghezze[i]);
        }
    }

    private static class CellaRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(SwingConstants.LEFT);
            setToolTipText(value == null ? null : value.toString());
            return this;
        }
    }

    private static class IntestazioneRenderer extends DefaultTableCellRenderer {
        IntestazioneRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(FONT_SMALL_BOLD);
            setForeground(MUTED);
            setBackground(new Color(0xF5F6FB));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new CompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }
}
