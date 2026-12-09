package view.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Riquadro con titolo piccolo, valore ben visibile e una riga di dettaglio opzionale. */
public class StatCard extends RoundedPanel {
    private final JLabel valore = new JLabel("0");
    private final JLabel dettaglio = new JLabel(" ");

    public StatCard(String titolo, Color colore, int dimensioneValore) {
        super(16, Theme.CARD, Theme.BORDER);
        setLayout(new BorderLayout(0, 4));
        setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel t = new JLabel(titolo);
        t.setFont(Theme.FONT_SMALL_BOLD);
        t.setForeground(Theme.MUTED);
        valore.setFont(Theme.FONT.deriveFont(Font.BOLD, (float) dimensioneValore));
        valore.setForeground(colore);
        dettaglio.setFont(Theme.FONT_SMALL);
        dettaglio.setForeground(Theme.MUTED);
        add(t, BorderLayout.NORTH);
        add(valore, BorderLayout.CENTER);
        add(dettaglio, BorderLayout.SOUTH);
    }

    public void setValore(String testo) {
        valore.setText(testo);
    }

    public void setDettaglio(String testo) {
        dettaglio.setText(testo == null || testo.isEmpty() ? " " : testo);
    }
}
