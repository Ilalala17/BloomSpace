package bloomspace.view.component;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Tombol Swing bersudut membulat dengan efek hover dan warna yang dapat diatur.
 * Dipakai untuk tombol aksi di katalog, detail produk, dan custom bouquet.
 */
public class TombolBulat extends JButton {

    private final int radius;
    private Color warnaNormal;
    private final Color warnaHover;
    private final Color warnaGaris;
    private boolean hover;

    public TombolBulat(String teks, Color warnaNormal, Color warnaHover, Color warnaTeks, int radius) {
        this(teks, warnaNormal, warnaHover, warnaTeks, null, radius);
    }

    public TombolBulat(String teks, Color warnaNormal, Color warnaHover, Color warnaTeks,
                       Color warnaGaris, int radius) {
        super(teks);
        this.warnaNormal = warnaNormal;
        this.warnaHover = warnaHover;
        this.warnaGaris = warnaGaris;
        this.radius = radius;

        setFont(TemaBloom.FONT_BTN);
        setForeground(warnaTeks);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(8, 16, 8, 16));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setWarnaNormal(Color warnaNormal) {
        this.warnaNormal = warnaNormal;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D bentuk = new RoundRectangle2D.Double(
                0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, radius, radius);
        Color isi = hover ? warnaHover : warnaNormal;
        if (isi != null) {
            g2.setColor(isi);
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
