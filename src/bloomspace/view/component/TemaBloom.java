package bloomspace.view.component;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Kumpulan tema warna, font, dan helper tampilan untuk halaman customer BloomSpace.
 * Dipakai oleh KatalogFrame, DetailProdukFrame, dan CustomBouquetFrame
 * agar gaya visual tetap konsisten dengan beranda aplikasi.
 */
public final class TemaBloom {

    public static final Color BG_BLUSH = new Color(255, 245, 247);
    public static final Color CARD_WHITE = new Color(255, 255, 255);
    public static final Color PINK_TINT = new Color(252, 231, 236);
    public static final Color PINK_BORDER = new Color(243, 206, 217);
    public static final Color ROSE_PRIMARY = new Color(217, 124, 147);
    public static final Color ROSE_HOVER = new Color(199, 102, 126);
    public static final Color ROSE_DEEP = new Color(143, 74, 92);
    public static final Color TEXT_BODY = new Color(98, 73, 80);
    public static final Color TEXT_MUTED = new Color(156, 126, 134);
    public static final Color INPUT_BG = new Color(255, 250, 252);
    public static final Color GREEN_BG = new Color(227, 244, 233);
    public static final Color GREEN_FG = new Color(46, 125, 80);
    public static final Color RED_BG = new Color(252, 228, 233);
    public static final Color RED_FG = new Color(183, 62, 85);

    public static final Font FONT_BRAND = new Font("Georgia", Font.BOLD, 21);
    public static final Font FONT_HEADING = new Font("Georgia", Font.BOLD, 28);
    public static final Font FONT_SECTION = new Font("Georgia", Font.BOLD, 18);
    public static final Font FONT_CARD_TITLE = new Font("Georgia", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_BOLD_SM = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BTN = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_PRICE = new Font("SansSerif", Font.BOLD, 17);

    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private static final Map<String, Image> CACHE_GAMBAR = new HashMap<>();

    private TemaBloom() {
    }

    public static String formatRupiah(double jumlah) {
        String hasil = RUPIAH.format(jumlah);
        hasil = hasil.replace(",00", "");
        return hasil.replace('\u00A0', ' ');
    }

    public static JLabel buatLabel(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }

    public static JTextField buatTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_BODY);
        field.setBackground(INPUT_BG);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PINK_BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));

        if (placeholder != null && !placeholder.isEmpty()) {
            field.setToolTipText(placeholder);
        }

        return field;
    }

    public static Image muatGambar(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }

        if (CACHE_GAMBAR.containsKey(path)) {
            return CACHE_GAMBAR.get(path);
        }

        String[] kandidat = {
                path,
                "BloomSpace/" + path,
                "../" + path
        };

        Image gambar = null;

        for (String kandidatPath : kandidat) {
            File file = new File(kandidatPath);

            if (file.exists()) {
                try {
                    gambar = ImageIO.read(file);

                    if (gambar != null) {
                        break;
                    }
                } catch (Exception ignored) {
                    gambar = null;
                }
            }
        }

        CACHE_GAMBAR.put(path, gambar);
        return gambar;
    }

    public static String escapeHtml(String teks) {
        if (teks == null) {
            return "";
        }

        return teks.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public static Color parseWarnaHex(String hex, Color fallback) {
        if (hex == null || hex.isBlank()) {
            return fallback;
        }

        try {
            return Color.decode(hex.startsWith("#") ? hex : "#" + hex);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
