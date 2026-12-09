package view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Voce del menu laterale: icona + testo, evidenziata quando selezionata. */
public class NavButton extends JToggleButton {
    private final Icons.Tipo icona;
    private boolean sopra = false;

    public NavButton(String testo, Icons.Tipo icona) {
        super(testo);
        this.icona = icona;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.FONT_BOLD);
        setHorizontalAlignment(SwingConstants.LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(180, 44));
        setMinimumSize(new Dimension(120, 44));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { sopra = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { sopra = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (isSelected()) {
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        } else if (sopra) {
            g2.setColor(Theme.BACKGROUND);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        }
        Color colore = isSelected() ? Theme.PRIMARY : Theme.MUTED;
        Icons.disegna(g2, icona, 14, (getHeight() - 22) / 2, 22, colore);
        g2.setFont(getFont());
        g2.setColor(isSelected() ? Theme.PRIMARY : Theme.TEXT);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), 46, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
