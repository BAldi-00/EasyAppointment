package view.ui;

import javax.swing.*;
import java.awt.*;

/** Pannello da mettere in un JScrollPane: segue sempre la larghezza visibile (niente scroll orizzontale). */
public class ScrollablePanel extends JPanel implements Scrollable {
    public ScrollablePanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
        return Math.max(40, r.height - 40);
    }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport vp && vp.getHeight() > getPreferredSize().height;
    }

    /** Crea lo JScrollPane già configurato per questo pannello. */
    public JScrollPane inScroll() {
        JScrollPane sp = new JScrollPane(this, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getViewport().setBackground(Theme.BACKGROUND);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        return sp;
    }
}
