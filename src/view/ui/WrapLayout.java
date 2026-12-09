package view.ui;

import java.awt.*;

/** FlowLayout che va a capo quando lo spazio finisce (utile per righe di pulsanti). */
public class WrapLayout extends FlowLayout {
    public WrapLayout(int allineamento, int hgap, int vgap) {
        super(allineamento, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return calcola(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension d = calcola(target, false);
        d.width -= getHgap() + 1;
        return d;
    }

    @Override
    public void layoutContainer(Container target) {
        LayoutUtil.installaRevalidazione(target);
        super.layoutContainer(target);
    }

    private Dimension calcola(Container target, boolean preferita) {
        synchronized (target.getTreeLock()) {
            Insets in = target.getInsets();
            int hgap = getHgap();
            int vgap = getVgap();
            int larghezzaMax = LayoutUtil.larghezzaDisponibile(target) - in.left - in.right - hgap * 2;

            Dimension totale = new Dimension(0, 0);
            int larghezzaRiga = 0;
            int altezzaRiga = 0;
            for (int i = 0; i < target.getComponentCount(); i++) {
                Component c = target.getComponent(i);
                if (!c.isVisible()) {
                    continue;
                }
                Dimension d = preferita ? c.getPreferredSize() : c.getMinimumSize();
                if (larghezzaRiga > 0 && larghezzaRiga + hgap + d.width > larghezzaMax) {
                    aggiungiRiga(totale, larghezzaRiga, altezzaRiga, vgap);
                    larghezzaRiga = 0;
                    altezzaRiga = 0;
                }
                if (larghezzaRiga > 0) {
                    larghezzaRiga += hgap;
                }
                larghezzaRiga += d.width;
                altezzaRiga = Math.max(altezzaRiga, d.height);
            }
            aggiungiRiga(totale, larghezzaRiga, altezzaRiga, vgap);

            totale.width += in.left + in.right + hgap * 2;
            totale.height += in.top + in.bottom + vgap * 2;
            return totale;
        }
    }

    private void aggiungiRiga(Dimension totale, int larghezzaRiga, int altezzaRiga, int vgap) {
        totale.width = Math.max(totale.width, larghezzaRiga);
        if (totale.height > 0) {
            totale.height += vgap;
        }
        totale.height += altezzaRiga;
    }
}
