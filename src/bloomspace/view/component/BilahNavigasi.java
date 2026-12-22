package bloomspace.view.component;

import bloomspace.util.SesiKeranjang;
import bloomspace.util.SesiLogin;
import bloomspace.view.MenuUtamaFrame;
import bloomspace.view.customer.ChatAdminFrame;
import bloomspace.view.customer.CustomBouquetFrame;
import bloomspace.view.customer.KatalogFrame;
import bloomspace.view.customer.KeranjangFrame;
import bloomspace.view.customer.TrackOrderFrame;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/**
 * Bilah navigasi atas untuk halaman customer (Beranda, Katalog, Custom Buket).
 * Menyediakan tombol navigasi antar halaman customer dengan gaya soft pink
 * yang sama seperti MenuUtamaFrame.
 */
public final class BilahNavigasi {

    private BilahNavigasi() {
    }

    public static JPanel buat(JFrame asal, String halamanAktif) {
        JPanel nav = new JPanel(new BorderLayout(20, 0));
        nav.setBackground(TemaBloom.CARD_WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBloom.PINK_BORDER),
                BorderFactory.createEmptyBorder(12, 32, 12, 32)
        ));
        nav.setPreferredSize(new Dimension(0, 68));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.add(new LogoBloom(36));

        JPanel brandText = new JPanel();
        brandText.setLayout(new javax.swing.BoxLayout(brandText, javax.swing.BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        JLabel title = new JLabel("BloomSpace");
        title.setFont(TemaBloom.FONT_BRAND);
        title.setForeground(TemaBloom.ROSE_DEEP);
        JLabel sub = new JLabel("Florist & Custom Bouquet");
        sub.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
        sub.setForeground(TemaBloom.TEXT_MUTED);
        brandText.add(title);
        brandText.add(sub);
        brand.add(brandText);
        nav.add(brand, BorderLayout.WEST);

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        menu.setOpaque(false);
        menu.add(tombolNav("Beranda", "beranda".equals(halamanAktif), () -> {
            if (!"beranda".equals(halamanAktif)) {
                new MenuUtamaFrame().setVisible(true);
                asal.dispose();
            }
        }));
        menu.add(tombolNav("Katalog", "katalog".equals(halamanAktif), () -> {
            if (!"katalog".equals(halamanAktif)) {
                new KatalogFrame().setVisible(true);
                asal.dispose();
            }
        }));
        menu.add(tombolNav("Custom Buket", "custom".equals(halamanAktif), () -> {
            if (!"custom".equals(halamanAktif)) {
                new CustomBouquetFrame().setVisible(true);
                asal.dispose();
            }
        }));
        menu.add(tombolNav("Lacak Pesanan", "track".equals(halamanAktif), () -> {
            if (!"track".equals(halamanAktif)) {
                if (!SesiLogin.wajibLogin(asal, null, "lacak pesanan")) {
                    return;
                }
                new TrackOrderFrame().setVisible(true);
                asal.dispose();
            }
        }));
        menu.add(tombolNav("Chat Admin", "chat".equals(halamanAktif), () -> {
            if (!"chat".equals(halamanAktif)) {
                if (!SesiLogin.wajibLogin(asal, null, "chat admin")) {
                    return;
                }
                new ChatAdminFrame().setVisible(true);
                asal.dispose();
            }
        }));
        String labelKeranjang = "Keranjang";
        int jumlahDiKeranjang = SesiKeranjang.get().jumlahItem();
        if (jumlahDiKeranjang > 0) {
            labelKeranjang += " (" + jumlahDiKeranjang + ")";
        }
        menu.add(tombolNav(labelKeranjang, "keranjang".equals(halamanAktif), () -> {
            if (!"keranjang".equals(halamanAktif)) {
                if (!SesiLogin.wajibLogin(asal, null, "keranjang belanja")) {
                    return;
                }
                new KeranjangFrame().setVisible(true);
                asal.dispose();
            }
        }));
        nav.add(menu, BorderLayout.EAST);

        return nav;
    }

    private static TombolBulat tombolNav(String teks, boolean aktif, Runnable aksi) {
        TombolBulat tombol;
        if (aktif) {
            tombol = new TombolBulat(teks, TemaBloom.PINK_TINT, TemaBloom.PINK_TINT,
                    TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 18);
        } else {
            tombol = new TombolBulat(teks, TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                    TemaBloom.TEXT_BODY, TemaBloom.PINK_BORDER, 18);
        }
        tombol.setFont(TemaBloom.FONT_BOLD_SM);
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }

    private static class LogoBloom extends JPanel {

        private final int ukuran;

        LogoBloom(int ukuran) {
            this.ukuran = ukuran;
            setOpaque(false);
            setPreferredSize(new Dimension(ukuran, ukuran));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TemaBloom.PINK_TINT);
            g2.fill(new Ellipse2D.Double(0, 0, ukuran, ukuran));
            g2.setColor(TemaBloom.ROSE_PRIMARY);
            double tengah = ukuran / 2.0;
            double kelipat = ukuran * 0.22;
            for (int i = 0; i < 5; i++) {
                double sudut = Math.toRadians(i * 72 - 90);
                double px = tengah + Math.cos(sudut) * kelipat - ukuran * 0.12;
                double py = tengah + Math.sin(sudut) * kelipat - ukuran * 0.12;
                g2.fill(new Ellipse2D.Double(px, py, ukuran * 0.24, ukuran * 0.24));
            }
            g2.setColor(TemaBloom.ROSE_DEEP);
            g2.fill(new Ellipse2D.Double(tengah - ukuran * 0.1, tengah - ukuran * 0.1,
                    ukuran * 0.2, ukuran * 0.2));
            g2.dispose();
        }
    }
}
