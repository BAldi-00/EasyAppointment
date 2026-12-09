package view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Pulsante uniforme con angoli arrotondati e tre stili. */
public class RoundedButton extends JButton {
    public enum Stile { PRIMARIO, SECONDARIO, PERICOLO }

    private final Stile stile;
    private boolean sopra = false;

    public RoundedButton(String testo, Stile stile) {
        super(testo);
        this.stile = stile;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setFont(Theme.FONT_BOLD);
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

        Color sfondo;
        Color bordo = null;
        Color testo;
        boolean premuto = getModel().isArmed() && getModel().isPressed();
        if (!isEnabled()) {
            sfondo = new Color(0xECEDF4);
            testo = new Color(0xA2A5BC);
        } else {
            switch (stile) {
                case PRIMARIO -> {
                    sfondo = premuto ? Theme.PRIMARY_DARK.darker() : sopra ? Theme.PRIMARY_DARK : Theme.PRIMARY;
                    testo = Color.WHITE;
                }
                case PERICOLO -> {
                    sfondo = premuto ? new Color(0xFAD3D6) : sopra ? new Color(0xFDEBEC) : Color.WHITE;
                    bordo = Theme.DANGER;
                    testo = Theme.DANGER;
                }
                default -> {
                    sfondo = premuto ? new Color(0xDDDDF7) : sopra ? Theme.PRIMARY_SOFT : Color.WHITE;
                    bordo = Theme.BORDER;
                    testo = Theme.TEXT;
                }
            }
        }
        int w = getWidth();
        int h = getHeight();
        g2.setColor(sfondo);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        if (bordo != null) {
            g2.setColor(bordo);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        }
        g2.setFont(getFont());
        g2.setColor(testo);
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
