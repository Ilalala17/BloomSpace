package bloomspace.view.admin;

import bloomspace.view.MenuUtamaFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Halaman utama (Beranda) Admin BloomSpace bernuansa Soft Pink estetik.
 * Fokus Orang 1: Admin & Pengelolaan Produk (katalog buket, jenis bunga,
 * foto produk, harga, stok, dan status ketersediaan bunga).
 */
public class DashboardAdminFrame extends JFrame {

    // ================= PALET WARNA SOFT PINK ESTETIK =================
    private static final Color BG_BLUSH        = new Color(255, 245, 247); // #FFF5F7
    private static final Color CARD_WHITE      = new Color(255, 255, 255); // #FFFFFF
    private static final Color PINK_TINT       = new Color(252, 231, 236); // #FCE7EC
    private static final Color PINK_HERO_START = new Color(255, 240, 244); // #FFF0F4
    private static final Color PINK_HERO_END   = new Color(251, 224, 232); // #FBE0E8
    private static final Color PINK_BORDER     = new Color(243, 206, 217); // #F3CED9
    private static final Color ROSE_PRIMARY    = new Color(217, 124, 147); // #D97C93
    private static final Color ROSE_HOVER      = new Color(199, 102, 126); // #C7667E
    private static final Color ROSE_DEEP       = new Color(143, 74, 92);   // #8F4A5C
    private static final Color TEXT_BODY       = new Color(98, 73, 80);    // #624950
    private static final Color TEXT_MUTED      = new Color(156, 126, 134); // #9C7E86

    // ================= TIPOGRAFI =================
    private static final Font FONT_BRAND    = new Font("Georgia", Font.BOLD, 21);
    private static final Font FONT_HEADING  = new Font("Georgia", Font.BOLD, 24);
    private static final Font FONT_SECTION  = new Font("Georgia", Font.BOLD, 18);
    private static final Font FONT_TILE_TTL = new Font("Georgia", Font.BOLD, 16);
    private static final Font FONT_STAT_NUM = new Font("Georgia", Font.BOLD, 24);
    private static final Font FONT_BODY     = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_SMALL    = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOLD_SM  = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_BTN      = new Font("SansSerif", Font.BOLD, 12);

    private final String adminName;

    public DashboardAdminFrame() {
        this("Admin Florist");
    }

    public DashboardAdminFrame(String adminName) {
        this.adminName = (adminName == null || adminName.isBlank()) ? "Admin Florist" : adminName;

        setTitle("BloomSpace - Dashboard Admin");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1160, 760);
        setMinimumSize(new Dimension(980, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_BLUSH);
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_BLUSH);
        content.setBorder(new EmptyBorder(24, 42, 34, 42));

        content.add(createWelcomeBanner());
        content.add(Box.createVerticalStrut(22));
        content.add(createStatsRow());
        content.add(Box.createVerticalStrut(28));
        content.add(createSectionTitle("Menu Pengelolaan Toko", "Pilih modul yang ingin dikelola hari ini."));
        content.add(Box.createVerticalStrut(14));
        content.add(createMenuTileGrid());
        content.add(Box.createVerticalStrut(24));
        content.add(createFooter());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_BLUSH);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    // ================= TOP BAR =================
    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(CARD_WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, PINK_BORDER),
            new EmptyBorder(14, 42, 14, 42)
        ));

        // Left: Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.add(new FlowerEmblem(34));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel title = new JLabel("BloomSpace Admin");
        title.setFont(FONT_BRAND);
        title.setForeground(ROSE_DEEP);

        JLabel sub = new JLabel("Pengelolaan Produk & Inventaris");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(TEXT_MUTED);

        brandText.add(title);
        brandText.add(sub);
        brand.add(brandText);
        bar.add(brand, BorderLayout.WEST);

        // Right: Admin badge + buttons
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        JLabel roleBadge = new JLabel("  " + adminName + "  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PINK_TINT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        roleBadge.setFont(FONT_BOLD_SM);
        roleBadge.setForeground(ROSE_DEEP);
        roleBadge.setBorder(new EmptyBorder(7, 10, 7, 10));

        RoundedButton chatBtn = new RoundedButton("Chat Masuk", CARD_WHITE, PINK_TINT, ROSE_DEEP, PINK_BORDER, 18);
        chatBtn.setPreferredSize(new Dimension(112, 34));
        chatBtn.addActionListener(e -> {
            new KelolaChatFrame().setVisible(true);
            dispose();
        });

        RoundedButton homeBtn = new RoundedButton("Beranda Toko", CARD_WHITE, PINK_TINT, ROSE_DEEP, PINK_BORDER, 18);
        homeBtn.setPreferredSize(new Dimension(118, 34));
        homeBtn.addActionListener(e -> new MenuUtamaFrame().setVisible(true));

        RoundedButton logoutBtn = new RoundedButton("Keluar", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 18);
        logoutBtn.setPreferredSize(new Dimension(84, 34));
        logoutBtn.addActionListener(e -> {
            bloomspace.util.SesiLogin.logout();
            new LoginAdminFrame().setVisible(true);
            dispose();
        });

        right.add(roleBadge);
        right.add(chatBtn);
        right.add(homeBtn);
        right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // ================= WELCOME BANNER =================
    private JPanel createWelcomeBanner() {
        RoundedPanel banner = new RoundedPanel(24, PINK_HERO_START, PINK_HERO_END, PINK_BORDER);
        banner.setLayout(new BorderLayout(20, 0));
        banner.setBorder(new EmptyBorder(24, 30, 24, 30));
        banner.setMaximumSize(new Dimension(1076, 126));
        banner.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel heading = new JLabel("Selamat Datang, " + adminName);
        heading.setFont(FONT_HEADING);
        heading.setForeground(ROSE_DEEP);

        JLabel desc = new JLabel("Kelola katalog buket, stok bunga, foto produk, harga, dan status ketersediaan dengan mudah.");
        desc.setFont(FONT_BODY);
        desc.setForeground(TEXT_BODY);

        left.add(heading);
        left.add(Box.createVerticalStrut(6));
        left.add(desc);
        banner.add(left, BorderLayout.CENTER);

        RoundedButton quickAdd = new RoundedButton("+ Tambah Buket Baru", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 20);
        quickAdd.setPreferredSize(new Dimension(176, 40));
        quickAdd.addActionListener(e -> {
            new KelolaProdukFrame().setVisible(true);
            dispose();
        });

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(quickAdd);
        banner.add(rightWrap, BorderLayout.EAST);

        return banner;
    }

    // ================= STATS ROW (4 KPI CARDS - LIVE FROM DB/DEMO) =================
    private JPanel createStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 18, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(1076, 102));
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        int totalBuket = 5;
        int totalBunga = 6;
        int bungaTersedia = 5;
        int bungaHabis = 1;
        int pesananAktif = 0;

        try {
            totalBuket = new bloomspace.dao.BuketJadiDAO().findAll().size();
            java.util.List<bloomspace.model.Bunga> listBunga = new bloomspace.dao.BungaDAO().findAll();
            totalBunga = listBunga.size();
            bungaTersedia = 0;
            bungaHabis = 0;
            for (bloomspace.model.Bunga b : listBunga) {
                if (b.cekStok() > 0) bungaTersedia++; else bungaHabis++;
            }
            for (bloomspace.dao.PesananDAO.RingkasanPesanan rp : new bloomspace.dao.PesananDAO().getAll("semua")) {
                String st = rp.getPesanan().getStatusPesanan();
                if (!"selesai".equalsIgnoreCase(st) && !"ditolak".equalsIgnoreCase(st)) {
                    pesananAktif++;
                }
            }
        } catch (Exception e) {
            for (bloomspace.dao.PesananDAO.RingkasanPesanan rp : bloomspace.util.PesananDemoStore.getAll("semua")) {
                String st = rp.getPesanan().getStatusPesanan();
                if (!"selesai".equalsIgnoreCase(st) && !"ditolak".equalsIgnoreCase(st)) {
                    pesananAktif++;
                }
            }
        }

        row.add(createStatCard("Total Buket", String.valueOf(totalBuket), "Produk siap pilih di katalog"));
        row.add(createStatCard("Jenis Bunga", String.valueOf(totalBunga), "Varian bunga custom bouquet"));
        row.add(createStatCard("Bunga Tersedia", String.valueOf(bungaTersedia), bungaHabis + " varian stok habis"));
        row.add(createStatCard("Pesanan Aktif", String.valueOf(pesananAktif), "Perlu diproses / dikonfirmasi"));
        return row;
    }

    private JPanel createStatCard(String label, String value, String note) {
        RoundedPanel card = new RoundedPanel(18, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BOLD_SM);
        lbl.setForeground(TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(FONT_STAT_NUM);
        val.setForeground(ROSE_DEEP);

        JLabel n = new JLabel(note);
        n.setFont(new Font("SansSerif", Font.PLAIN, 11));
        n.setForeground(TEXT_BODY);

        card.add(lbl);
        card.add(Box.createVerticalStrut(4));
        card.add(val);
        card.add(Box.createVerticalStrut(2));
        card.add(n);
        return card;
    }

    private JPanel createSectionTitle(String titleText, String subText) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(1076, 48));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel t = new JLabel(titleText);
        t.setFont(FONT_SECTION);
        t.setForeground(ROSE_DEEP);

        JLabel s = new JLabel(subText);
        s.setFont(FONT_SMALL);
        s.setForeground(TEXT_MUTED);

        p.add(t);
        p.add(Box.createVerticalStrut(2));
        p.add(s);
        return p;
    }

    // ================= 6-TILE MENU GRID (3x2) =================
    private JPanel createMenuTileGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1076, 356));
        grid.setAlignmentX(Component.CENTER_ALIGNMENT);

        grid.add(createMenuTile(
            "BK",
            "Katalog Buket",
            "Tambah, ubah, dan hapus data buket siap pilih.",
            () -> {
                new KelolaProdukFrame().setVisible(true);
                dispose();
            }
        ));
        grid.add(createMenuTile(
            "BG",
            "Jenis & Stok Bunga",
            "Kelola harga per tangkai, stok, dan status tersedia/habis.",
            () -> {
                new KelolaBungaFrame().setVisible(true);
                dispose();
            }
        ));
        grid.add(createMenuTile(
            "FT",
            "Upload & Edit Foto",
            "Unggah atau perbarui foto bunga maupun buket katalog.",
            () -> {
                new KelolaProdukFrame().setVisible(true);
                dispose();
            }
        ));
        grid.add(createMenuTile(
            "PS",
            "Kelola Pesanan",
            "Tinjau pesanan masuk dan perbarui status pengerjaan.",
            () -> {
                new KelolaPesananFrame().setVisible(true);
                dispose();
            }
        ));
        grid.add(createMenuTile(
            "PR",
            "Kelola Promo",
            "Atur kode diskon, kuota, dan durasi promo aktif.",
            () -> {
                new KelolaPromoFrame().setVisible(true);
                dispose();
            }
        ));
        grid.add(createMenuTile(
            "LP",
            "Laporan & Stok",
            "Ringkasan ketersediaan produk dan aktivitas toko.",
            this::tampilkanLaporanStok
        ));

        return grid;
    }

    private JPanel createMenuTile(String code, String title, String desc, Runnable action) {
        RoundedPanel tile = new RoundedPanel(22, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBorder(new EmptyBorder(24, 24, 22, 24));
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Icon circle
        JPanel circle = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PINK_TINT);
                g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        circle.setOpaque(false);
        circle.setPreferredSize(new Dimension(54, 54));
        circle.setMaximumSize(new Dimension(54, 54));
        circle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel codeLbl = new JLabel(code);
        codeLbl.setFont(new Font("Georgia", Font.BOLD, 16));
        codeLbl.setForeground(ROSE_DEEP);
        circle.add(codeLbl);

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(FONT_TILE_TTL);
        titleLbl.setForeground(ROSE_DEEP);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLbl = new JLabel("<html><div style='text-align:center; width:220px; line-height:1.35;'>" + desc + "</div></html>");
        descLbl.setFont(FONT_SMALL);
        descLbl.setForeground(TEXT_MUTED);
        descLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        tile.add(Box.createVerticalGlue());
        tile.add(circle);
        tile.add(Box.createVerticalStrut(12));
        tile.add(titleLbl);
        tile.add(Box.createVerticalStrut(6));
        tile.add(descLbl);
        tile.add(Box.createVerticalGlue());

        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tile.setColors(new Color(255, 250, 252), new Color(255, 250, 252), ROSE_PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tile.setColors(CARD_WHITE, CARD_WHITE, PINK_BORDER);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return tile;
    }

    private void tampilkanLaporanStok() {
        int totalBuket = 0;
        int totalBunga = 0;
        int bungaTersedia = 0;
        int bungaHabis = 0;
        int totalPesanan = 0;
        String sumber = "Database MySQL";

        try {
            totalBuket = new bloomspace.dao.BuketJadiDAO().findAll().size();
            java.util.List<bloomspace.model.Bunga> bungaList = new bloomspace.dao.BungaDAO().findAll();
            totalBunga = bungaList.size();
            for (bloomspace.model.Bunga b : bungaList) {
                if (b.cekStok() > 0) bungaTersedia++; else bungaHabis++;
            }
            totalPesanan = new bloomspace.dao.PesananDAO().getAll("semua").size();
        } catch (Exception e) {
            sumber = "Data Demo (MySQL belum aktif)";
            totalBuket = 5;
            totalBunga = 6;
            bungaTersedia = 5;
            bungaHabis = 1;
            totalPesanan = 3;
        }

        showInfo("Ringkasan Laporan (" + sumber + ")",
                "Total Katalog Buket : " + totalBuket + " produk\n"
                + "Total Jenis Bunga   : " + totalBunga + " varian\n"
                + "  - Tersedia        : " + bungaTersedia + "\n"
                + "  - Habis           : " + bungaHabis + "\n"
                + "Total Pesanan       : " + totalPesanan + " pesanan");
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, PINK_BORDER),
            new EmptyBorder(14, 4, 4, 4)
        ));
        footer.setMaximumSize(new Dimension(1076, 42));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel left = new JLabel("BloomSpace Admin Panel  |  Fokus Pengelolaan Produk & Inventaris");
        left.setFont(new Font("SansSerif", Font.PLAIN, 11));
        left.setForeground(TEXT_MUTED);

        footer.add(left, BorderLayout.WEST);
        return footer;
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, "BloomSpace Admin - " + title, JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= CUSTOM COMPONENTS =================
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private Color colorStart;
        private Color colorEnd;
        private Color borderColor;

        RoundedPanel(int radius, Color colorStart, Color colorEnd, Color borderColor) {
            this.radius = radius;
            this.colorStart = colorStart;
            this.colorEnd = colorEnd;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        void setColors(Color start, Color end, Color border) {
            this.colorStart = start;
            this.colorEnd = end;
            this.borderColor = border;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, radius, radius);

            if (colorStart.equals(colorEnd)) {
                g2.setColor(colorStart);
            } else {
                g2.setPaint(new GradientPaint(0, 0, colorStart, w, h, colorEnd));
            }
            g2.fill(round);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private final Color borderColor;
        private final int radius;
        private boolean hovered = false;

        RoundedButton(String text, Color normalBg, Color hoverBg, Color fg, Color borderColor, int radius) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;
            this.radius = radius;

            setFont(FONT_BTN);
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Shape round = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(hovered ? hoverBg : normalBg);
            g2.fill(round);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class FlowerEmblem extends JComponent {
        private final int size;

        FlowerEmblem(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double cx = getWidth() / 2.0;
            double cy = getHeight() / 2.0;
            double r = size * 0.44;

            g2.setColor(PINK_TINT);
            g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

            g2.setColor(ROSE_PRIMARY);
            double petalR = size * 0.14;
            double dist = size * 0.17;
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(i * 72 - 90);
                double px = cx + Math.cos(angle) * dist;
                double py = cy + Math.sin(angle) * dist;
                g2.fill(new Ellipse2D.Double(px - petalR, py - petalR, petalR * 2, petalR * 2));
            }

            g2.setColor(new Color(255, 240, 244));
            double cR = size * 0.09;
            g2.fill(new Ellipse2D.Double(cx - cR, cy - cR, cR * 2, cR * 2));
            g2.dispose();
        }
    }
}
