package view.ui;

import java.awt.*;

/**
 * Griglia che sceglie da sola quante colonne usare: ogni cella è larga almeno "larghezzaMinima".
 * Finestra larga = più colonne affiancate; finestra stretta = le celle si dispongono su più righe.
 */
public class ResponsiveGridLayout implements LayoutManager {
    private final int larghezzaMinima;
    private final int hgap;
    private final int vgap;

    public ResponsiveGridLayout(int larghezzaMinima, int hgap, int vgap) {
        this.larghezzaMinima = larghezzaMinima;
        this.hgap = hgap;
        this.vgap = vgap;
    }

    @Override public void addLayoutComponent(String nome, Component c) { }
    @Override public void removeLayoutComponent(Component c) { }

    private int colonne(int disponibile, int quanti) {
        int c = Math.max(1, (disponibile + hgap) / (larghezzaMinima + hgap));
        return Math.max(1, Math.min(c, quanti));
    }

    private Dimension misura(Container parent, int larghezzaTotale) {
        Insets in = parent.getInsets();
        int n = parent.getComponentCount();
        int disponibile = larghezzaTotale - in.left - in.right;
        if (n == 0) {
            return new Dimension(in.left + in.right, in.top + in.bottom);
        }
        int col = colonne(disponibile, n);
        int altezza = 0;
        int righe = 0;
        for (int i = 0; i < n; i += col) {
            int altezzaRiga = 0;
            for (int j = i; j < Math.min(i + col, n); j++) {
                altezzaRiga = Math.max(altezzaRiga, parent.getComponent(j).getPreferredSize().height);
            }
            altezza += altezzaRiga;
            righe++;
        }
        altezza += (righe - 1) * vgap;
        return new Dimension(larghezzaTotale, altezza + in.top + in.bottom);
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        synchronized (parent.getTreeLock()) {
            Dimension d = misura(parent, LayoutUtil.larghezzaDisponibile(parent));
            Insets in = parent.getInsets();
            d.width = larghezzaMinima + in.left + in.right;
            return d;
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return preferredLayoutSize(parent);
    }

    @Override
    public void layoutContainer(Container parent) {
        synchronized (parent.getTreeLock()) {
            LayoutUtil.installaRevalidazione(parent);
            Insets in = parent.getInsets();
            int n = parent.getComponentCount();
            if (n == 0) {
                return;
            }
            int disponibile = parent.getWidth() - in.left - in.right;
            int col = colonne(disponibile, n);
            int larghezzaCella = (disponibile - (col - 1) * hgap) / col;
            int y = in.top;
            for (int i = 0; i < n; i += col) {
                int altezzaRiga = 0;
                for (int j = i; j < Math.min(i + col, n); j++) {
                    altezzaRiga = Math.max(altezzaRiga, parent.getComponent(j).getPreferredSize().height);
                }
                for (int j = i; j < Math.min(i + col, n); j++) {
                    int x = in.left + (j - i) * (larghezzaCella + hgap);
                    parent.getComponent(j).setBounds(x, y, larghezzaCella, altezzaRiga);
                }
                y += altezzaRiga + vgap;
            }
        }
    }
}
