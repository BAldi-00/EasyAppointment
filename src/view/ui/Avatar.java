package view.ui;

import javax.swing.*;
import java.awt.*;

/** Cerchio con le iniziali del cliente. */
public class Avatar extends JComponent {
    private String testo = "";

    public Avatar() {
        setPreferredSize(new Dimension(56, 56));
        setMinimumSize(new Dimension(56, 56));
        setMaximumSize(new Dimension(56, 56));
    }

    public void setTesto(String testo) {
        this.testo = testo == null ? "" : testo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int d = Math.min(getWidth(), getHeight()) - 1;
        g2.setColor(Theme.PRIMARY_SOFT);
        g2.fillOval(0, 0, d, d);
        g2.setColor(Theme.PRIMARY);
        g2.setFont(Theme.FONT.deriveFont(Font.BOLD, 20f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(testo, (d - fm.stringWidth(testo)) / 2, (d - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
