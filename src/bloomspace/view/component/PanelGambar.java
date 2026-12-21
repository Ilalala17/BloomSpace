package bloomspace.view.component;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel untuk menampilkan foto produk dengan sudut membulat (mode cover).
 * Bila file foto tidak ditemukan, panel menggambar placeholder bergradasi pink
 * sehingga tampilan katalog dan detail tetap rapi.
 */
public class PanelGambar extends JPanel {

    private final int radius;
    private String path;
    private String teksPlaceholder;
    private Image gambar;

    public PanelGambar(String path, int radius) {
        this(path, radius, "BloomSpace");
    }

    public PanelGambar(String path, int radius, String teksPlaceholder) {
        this.radius = radius;
        this.teksPlaceholder = teksPlaceholder;
        setOpaque(false);
        setGambar(path);
    }

    public void setGambar(String path) {
        this.path = path;
        this.gambar = TemaBloom.muatGambar(path);
        repaint();
    }

    public void setTeksPlaceholder(String teksPlaceholder) {
        this.teksPlaceholder = teksPlaceholder;
        repaint();
    }

    public String getPath() {
        return path;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        RoundRectangle2D bentuk = new RoundRectangle2D.Double(
                0, 0, getWidth(), getHeight(), radius, radius);
        g2.setClip(bentuk);

        if (gambar != null && gambar.getWidth(null) > 0 && gambar.getHeight(null) > 0) {
            int imgW = gambar.getWidth(null);
            int imgH = gambar.getHeight(null);
            double skala = Math.max((double) getWidth() / imgW, (double) getHeight() / imgH);
            int drawW = (int) Math.round(imgW * skala);
            int drawH = (int) Math.round(imgH * skala);
            int x = (getWidth() - drawW) / 2;
            int y = (getHeight() - drawH) / 2;
            g2.drawImage(gambar, x, y, drawW, drawH, null);
        } else {
            g2.setPaint(new GradientPaint(0, 0, TemaBloom.PINK_TINT,
                    0, getHeight(), new Color(245, 214, 224)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(TemaBloom.ROSE_DEEP);
            g2.setFont(new Font("Georgia", Font.BOLD, Math.max(14, getHeight() / 9)));
            String teks = (teksPlaceholder == null || teksPlaceholder.isBlank())
                    ? "BloomSpace" : teksPlaceholder;
            int lebarTeks = g2.getFontMetrics().stringWidth(teks);
            g2.drawString(teks, (getWidth() - lebarTeks) / 2,
                    (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 4);
        }
        g2.dispose();
    }
}
