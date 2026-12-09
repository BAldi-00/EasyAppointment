package view.ui;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Icone semplici disegnate con Java2D (nessun file immagine da distribuire). */
public final class Icons {
    public enum Tipo { DASHBOARD, PERSONE, CALENDARIO }

    private Icons() {
    }

    public static void disegna(Graphics2D g, Tipo tipo, int x, int y, int s, Color colore) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(colore);
        float u = s / 24f;
        g2.setStroke(new BasicStroke(1.8f * u, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case DASHBOARD -> {
                float q = 8.5f * u;
                float gap = 3f * u;
                float o = 3f * u;
                g2.fill(new RoundRectangle2D.Float(o, o, q, q, 3 * u, 3 * u));
                g2.fill(new RoundRectangle2D.Float(o + q + gap, o, q, q, 3 * u, 3 * u));
                g2.fill(new RoundRectangle2D.Float(o, o + q + gap, q, q, 3 * u, 3 * u));
                g2.fill(new RoundRectangle2D.Float(o + q + gap, o + q + gap, q, q, 3 * u, 3 * u));
            }
            case PERSONE -> {
                g2.fill(new Ellipse2D.Float(8 * u, 3 * u, 8 * u, 8 * u));
                g2.fill(new Arc2D.Float(4 * u, 13 * u, 16 * u, 16 * u, 0, 180, Arc2D.CHORD));
            }
            case CALENDARIO -> {
                g2.draw(new RoundRectangle2D.Float(3.5f * u, 5 * u, 17 * u, 15.5f * u, 4 * u, 4 * u));
                g2.drawLine(Math.round(3.5f * u), Math.round(10.5f * u), Math.round(20.5f * u), Math.round(10.5f * u));
                g2.drawLine(Math.round(8 * u), Math.round(2.5f * u), Math.round(8 * u), Math.round(6.5f * u));
                g2.drawLine(Math.round(16 * u), Math.round(2.5f * u), Math.round(16 * u), Math.round(6.5f * u));
                g2.fill(new Ellipse2D.Float(7 * u, 13.5f * u, 2.6f * u, 2.6f * u));
                g2.fill(new Ellipse2D.Float(11 * u, 13.5f * u, 2.6f * u, 2.6f * u));
                g2.fill(new Ellipse2D.Float(15 * u, 13.5f * u, 2.6f * u, 2.6f * u));
            }
        }
        g2.dispose();
    }
}
