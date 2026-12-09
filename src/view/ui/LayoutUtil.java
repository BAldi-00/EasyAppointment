package view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/** Funzioni di supporto ai layout "responsive". */
public final class LayoutUtil {
    private static final String CHIAVE_REVALIDAZIONE = "easyappointment.revalidazione";

    private LayoutUtil() {
    }

    /**
     * Larghezza che il contenitore avrà a disposizione. Dentro un JScrollPane la si ricava dalla
     * larghezza visibile, così l'altezza dei layout "a capo" è corretta anche prima del ridimensionamento.
     */
    public static int larghezzaDisponibile(Container c) {
        JViewport vp = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, c);
        if (vp != null && vp.getExtentSize().width > 0) {
            int w = vp.getExtentSize().width;
            for (Container p = c.getParent(); p != null && p != vp; p = p.getParent()) {
                Insets in = p.getInsets();
                w -= in.left + in.right;
            }
            return Math.max(w, 0);
        }
        return c.getWidth() > 0 ? c.getWidth() : 10_000;
    }

    /**
     * Quando cambia la larghezza di un contenitore con layout "a capo", le dimensioni preferite
     * memorizzate dei suoi genitori non sono più valide: le ricalcola.
     */
    public static void installaRevalidazione(Container c) {
        if (!(c instanceof JComponent jc) || jc.getClientProperty(CHIAVE_REVALIDAZIONE) != null) {
            return;
        }
        jc.putClientProperty(CHIAVE_REVALIDAZIONE, Boolean.TRUE);
        jc.addComponentListener(new ComponentAdapter() {
            private int ultimaLarghezza = -1;

            @Override
            public void componentResized(ComponentEvent e) {
                int w = jc.getWidth();
                if (w != ultimaLarghezza) {
                    ultimaLarghezza = w;
                    SwingUtilities.invokeLater(jc::revalidate);
                }
            }
        });
    }
}
