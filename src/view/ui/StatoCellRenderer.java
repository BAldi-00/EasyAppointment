package view.ui;

import model.StatoAppuntamento;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/** Mostra lo stato di un appuntamento come "pillola" colorata. */
public class StatoCellRenderer extends DefaultTableCellRenderer {
    private Color sfondoRiga = Color.WHITE;
    private Color sfondoPillola = Color.LIGHT_GRAY;
    private Color testoPillola = Color.DARK_GRAY;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        super.getTableCellRendererComponent(table, value, selected, false, row, column);
        StatoAppuntamento stato = value instanceof StatoAppuntamento s ? s : null;
        Color[] colori = Theme.coloriStato(stato);
        sfondoPillola = colori[0];
        testoPillola = colori[1];
        sfondoRiga = selected ? Theme.PRIMARY_SOFT : table.getBackground();
        setText(stato == null ? "" : stato.getEtichetta());
        setFont(Theme.FONT_SMALL_BOLD);
        setOpaque(false);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(sfondoRiga);
        g2.fillRect(0, 0, getWidth(), getHeight());
        String testo = getText();
        if (testo != null && !testo.isEmpty()) {
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int w = Math.min(fm.stringWidth(testo) + 20, getWidth() - 12);
            int h = fm.getHeight() + 6;
            int x = 8;
            int y = (getHeight() - h) / 2;
            g2.setColor(sfondoPillola);
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(testoPillola);
            g2.setClip(x, y, w, h);
            g2.drawString(testo, x + 10, y + (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
