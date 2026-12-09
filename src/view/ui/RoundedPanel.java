package view.ui;

import javax.swing.*;
import java.awt.*;

/** Pannello con sfondo e bordo arrotondati. */
public class RoundedPanel extends JPanel {
    private final int arco;
    private final Color bordo;

    public RoundedPanel(int arco, Color sfondo, Color bordo) {
        this.arco = arco;
        this.bordo = bordo;
        setOpaque(false);
        setBackground(sfondo);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        if (bordo != null) {
            g2.setColor(bordo);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
