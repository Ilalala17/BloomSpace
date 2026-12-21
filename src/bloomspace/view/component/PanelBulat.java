package bloomspace.view.component;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;


public class PanelBulat extends JPanel {

    private final int radius;
    private Color warnaIsi;
    private Color warnaGaris;

    public PanelBulat(int radius, Color warnaIsi, Color warnaGaris) {
        this.radius = radius;
        this.warnaIsi = warnaIsi;
        this.warnaGaris = warnaGaris;
        setOpaque(false);
    }

    public PanelBulat(int radius, Color warnaIsi) {
        this(radius, warnaIsi, null);
    }

    public void setWarnaIsi(Color warnaIsi) {
        this.warnaIsi = warnaIsi;
        repaint();
    }

    public void setWarnaGaris(Color warnaGaris) {
        this.warnaGaris = warnaGaris;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D bentuk = new RoundRectangle2D.Double(
                0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, radius, radius);
        if (warnaIsi != null) {
            g2.setColor(warnaIsi);
            g2.fill(bentuk);
        }
        if (warnaGaris != null) {
            g2.setColor(warnaGaris);
            g2.draw(bentuk);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
