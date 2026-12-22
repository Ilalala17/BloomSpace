package bloomspace.view;

import bloomspace.dao.BuketJadiDAO;
import bloomspace.dao.PromoDAO;
import bloomspace.model.BuketJadi;
import bloomspace.model.Promo;
import bloomspace.thread.PromoCountdownThread;
import bloomspace.util.SesiLogin;
import bloomspace.view.admin.LoginAdminFrame;
import bloomspace.view.customer.ChatAdminFrame;
import bloomspace.view.customer.CustomBouquetFrame;
import bloomspace.view.customer.DetailProdukFrame;
import bloomspace.view.customer.KatalogFrame;
import bloomspace.view.customer.KeranjangFrame;
import bloomspace.view.customer.TrackOrderFrame;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Halaman Beranda (Menu Utama) BloomSpace dengan nuansa Soft Pink estetik.
 * - Menggunakan custom Swing Graphics2D (Modul 3: GUI).
 * - Menampilkan countdown promo real-time dengan PromoCountdownThread (Modul 4: Threads).
 * - Menjadi pusat navigasi halaman customer dan admin.
 */
public class MenuUtamaFrame extends JFrame {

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
    private static final Color BADGE_BG        = new Color(249, 217, 226); // #F9D9E2
    private static final Color ANNOUNCEMENT_BG = new Color(246, 211, 221); // #F6D3DD

    // ================= TIPOGRAFI =================
    private static final Font FONT_BRAND    = new Font("Georgia", Font.BOLD, 22);
    private static final Font FONT_HERO     = new Font("Georgia", Font.BOLD, 34);
    private static final Font FONT_SECTION  = new Font("Georgia", Font.BOLD, 23);
    private static final Font FONT_CARD_TTL = new Font("Georgia", Font.BOLD, 16);
    private static final Font FONT_BODY     = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_BODY_SM  = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOLD_SM  = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_BTN      = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_BADGE    = new Font("SansSerif", Font.BOLD, 10);

    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private PromoCountdownThread promoThread;
    private JLabel promoLabel;
    private RoundedButton claimPromoBtn;
    private Promo promoAktif;
    private JPanel rightBtnsPanel;

    // Status klaim disimpan static agar countdown TIDAK ter-reset saat pindah halaman lalu kembali ke Beranda
    private static boolean promoSudahDiklaim = false;
    private static String claimedKode;
    private static String claimedNama;
    private static Promo claimedPromoRef;
    private static java.time.LocalDateTime claimedSelesaiAt;
    private String loggedInName;
    private String loggedInRole;

    // Data produk unggulan untuk preview beranda
    private static class FeaturedItem {
        final String nama;
        final String kategori;
        final String deskripsi;
        final int harga;
        final String imagePath;

        FeaturedItem(String nama, String kategori, String deskripsi, int harga, String imagePath) {
            this.nama = nama;
            this.kategori = kategori;
            this.deskripsi = deskripsi;
            this.harga = harga;
            this.imagePath = imagePath;
        }
    }

    private static final FeaturedItem[] FEATURED_ITEMS = new FeaturedItem[] {
        new FeaturedItem(
            "Pink Rose Romance",
            "Siap Pilih",
            "Mawar pink segar dengan wrapping pastel lembut & pita satin.",
            185000,
            "Assets/Bouquet-jadi/pink-rose.jpeg"
        ),
        new FeaturedItem(
            "Blush Tulip Garden",
            "Siap Pilih",
            "Tulip merah muda pilihan, manis untuk ulang tahun & wisuda.",
            215000,
            "Assets/Bouquet-jadi/pink-tulip.jpeg"
        ),
        new FeaturedItem(
            "Soft Lily Serenity",
            "Siap Pilih",
            "Lily pink harum elegan dalam balutan kertas korea krem-pink.",
            235000,
            "Assets/Bouquet-jadi/pink-lily.jpeg"
        ),
        new FeaturedItem(
            "Lily & Rose Harmony",
            "Best Seller",
            "Perpaduan lily lembut dan mawar pink untuk momen spesial.",
            260000,
            "Assets/Bouquet-jadi/lily-rose.jpeg"
        )
    };

    public MenuUtamaFrame() {
        setTitle("BloomSpace — Florist & Custom Bouquet");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_BLUSH);
        setLayout(new BorderLayout());

        // Top wrapper: Announcement bar + Navigation bar
        JPanel topBar = new JPanel();
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));
        topBar.setOpaque(false);
        topBar.add(createAnnouncementBar());
        topBar.add(createNavBar());
        add(topBar, BorderLayout.NORTH);

        // Main scrollable content
        JPanel pageContent = new JPanel();
        pageContent.setLayout(new BoxLayout(pageContent, BoxLayout.Y_AXIS));
        pageContent.setBackground(BG_BLUSH);
        pageContent.setBorder(new EmptyBorder(26, 48, 40, 48));

        pageContent.add(createHeroSection());
        pageContent.add(Box.createVerticalStrut(34));
        pageContent.add(createFeatureRow());
        pageContent.add(Box.createVerticalStrut(38));
        pageContent.add(createFeaturedSectionHeader());
        pageContent.add(Box.createVerticalStrut(16));
        pageContent.add(createFeaturedGrid());
        pageContent.add(Box.createVerticalStrut(38));
        pageContent.add(createCustomBanner());
        pageContent.add(Box.createVerticalStrut(36));
        pageContent.add(createFooter());

        JScrollPane scrollPane = new JScrollPane(pageContent);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_BLUSH);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        // Promo menunggu diklaim user sebelum countdown dimulai
        muatPromoBeranda();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopPromoThread();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                stopPromoThread();
            }
        });
    }

    private void stopPromoThread() {
        if (promoThread != null) {
            promoThread.stopCountdown();
        }
    }

    // ================= 1. ANNOUNCEMENT BAR (KLAIM DULU -> LIVE THREAD) =================
    private JPanel createAnnouncementBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        bar.setBackground(ANNOUNCEMENT_BG);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, PINK_BORDER));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel dot = new JLabel("✿");
        dot.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dot.setForeground(ROSE_DEEP);

        promoLabel = new JLabel("Promo spesial tersedia! Klik tombol Klaim untuk mengaktifkan.");
        promoLabel.setFont(FONT_BOLD_SM);
        promoLabel.setForeground(ROSE_DEEP);

        claimPromoBtn = new RoundedButton("Klaim Promo", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 14);
        claimPromoBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        claimPromoBtn.setPreferredSize(new Dimension(108, 26));
        claimPromoBtn.addActionListener(e -> klaimPromo());

        bar.add(dot);
        bar.add(promoLabel);
        bar.add(claimPromoBtn);
        return bar;
    }

    private void muatPromoBeranda() {
        java.util.List<Promo> semuaAktif = ambilSemuaPromoAktif();
        if (!semuaAktif.isEmpty()) {
            promoAktif = semuaAktif.get(0);
        }

        // Jika promo sudah pernah diklaim di sesi ini, lanjutkan countdown dari waktu selesai asli
        if (promoSudahDiklaim && claimedSelesaiAt != null && SesiLogin.getPromoDiklaim() != null) {
            long sisa = Math.max(0, java.time.Duration.between(java.time.LocalDateTime.now(), claimedSelesaiAt).getSeconds());
            claimPromoBtn.setText("Pilih Promo");
            claimPromoBtn.setVisible(true);
            String prefix = claimedNama + " (" + claimedKode + ") aktif! Berakhir dalam ";
            String expired = claimedNama + " (" + claimedKode + ")  |  Promo Habis";
            if (sisa <= 0) {
                SesiLogin.clearPromoDiklaim();
                promoSudahDiklaim = false;
                promoLabel.setText(expired);
                return;
            }
            mulaiThreadPromoBeranda(prefix, expired, sisa, claimedPromoRef);
            return;
        }

        claimPromoBtn.setText("Klaim Promo");
        claimPromoBtn.setVisible(true);
        if (semuaAktif.size() > 1) {
            promoLabel.setText(semuaAktif.size() + " Promo Aktif tersedia (terbaru: "
                    + semuaAktif.get(0).getKodePromo() + ")  |  Klik Klaim Promo untuk pilih!");
        } else if (promoAktif != null && !promoAktif.isHabis()) {
            String teksDiskon = "nominal".equalsIgnoreCase(promoAktif.getJenisDiskon())
                    ? formatRupiah((int) promoAktif.getNilaiDiskon())
                    : ((long) promoAktif.getNilaiDiskon()) + "%";
            promoLabel.setText(promoAktif.getNamaPromo() + "  |  Diskon " + teksDiskon
                    + " kode " + promoAktif.getKodePromo() + "  |  Klaim untuk mulai countdown!");
        } else {
            promoLabel.setText("Belum ada promo aktif saat ini.");
            claimPromoBtn.setVisible(false);
        }
    }

    private java.util.List<Promo> ambilSemuaPromoAktif() {
        java.util.List<Promo> hasil = new java.util.ArrayList<>();
        try {
            for (Promo p : new PromoDAO().getAll()) {
                if ("aktif".equalsIgnoreCase(p.getStatusPromo()) && !p.isHabis()) {
                    hasil.add(p);
                }
            }
            return hasil;
        } catch (Exception ignored) {
            for (Promo p : bloomspace.util.PromoDemoStore.getAll()) {
                if ("aktif".equalsIgnoreCase(p.getStatusPromo()) && !p.isHabis()) {
                    hasil.add(p);
                }
            }
            return hasil;
        }
    }

    private void klaimPromo() {
        if (!SesiLogin.wajibLogin(this, this, "klaim promo")) {
            return;
        }

        java.util.List<Promo> daftarAktif = ambilSemuaPromoAktif();
        if (daftarAktif.isEmpty()) {
            showInfoDialog("Promo", "Saat ini belum ada promo aktif yang bisa diklaim.");
            return;
        }

        // Tampilkan semua promo aktif dari Admin supaya user bebas pilih (BLOOM20, BLOOM15, dll.)
        JDialog dlg = new JDialog(this, "Pilih & Klaim Promo Aktif", true);
        dlg.setSize(520, 420);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_BLUSH);
        dlg.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BG_BLUSH);
        header.setBorder(new EmptyBorder(18, 22, 4, 22));
        JLabel ttl = new JLabel("Promo Aktif dari BloomSpace");
        ttl.setFont(new Font("Georgia", Font.BOLD, 20));
        ttl.setForeground(ROSE_DEEP);
        JLabel sub = new JLabel("Pilih promo yang ingin diklaim — potongan otomatis dipakai di Keranjang & Checkout.");
        sub.setFont(FONT_BODY_SM);
        sub.setForeground(TEXT_MUTED);
        header.add(ttl);
        header.add(Box.createVerticalStrut(3));
        header.add(sub);
        dlg.add(header, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG_BLUSH);
        listPanel.setBorder(new EmptyBorder(6, 22, 18, 22));

        for (Promo p : daftarAktif) {
            RoundedPanel card = new RoundedPanel(16, CARD_WHITE, CARD_WHITE, PINK_BORDER);
            card.setLayout(new BorderLayout(12, 0));
            card.setBorder(new EmptyBorder(12, 16, 12, 16));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            String teksDiskon = "nominal".equalsIgnoreCase(p.getJenisDiskon())
                    ? formatRupiah((int) p.getNilaiDiskon())
                    : ((long) p.getNilaiDiskon()) + "%";
            boolean sedangDipakai = SesiLogin.getPromoDiklaim() != null
                    && p.getKodePromo().equalsIgnoreCase(SesiLogin.getPromoDiklaim().getKodePromo());

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            JLabel namaLbl = new JLabel(p.getNamaPromo() + " (" + p.getKodePromo() + ")");
            namaLbl.setFont(new Font("Georgia", Font.BOLD, 14));
            namaLbl.setForeground(ROSE_DEEP);
            JLabel detailLbl = new JLabel("Diskon " + teksDiskon
                    + "  |  Min. beli " + formatRupiah((int) p.getMinPembelian())
                    + "  |  Sisa " + PromoCountdownThread.formatDurasi(p.getSisaDetik()));
            detailLbl.setFont(FONT_BODY_SM);
            detailLbl.setForeground(TEXT_MUTED);
            info.add(namaLbl);
            info.add(Box.createVerticalStrut(4));
            info.add(detailLbl);

            RoundedButton pilihBtn = new RoundedButton(
                    sedangDipakai ? "Aktif" : "Klaim",
                    sedangDipakai ? PINK_TINT : ROSE_PRIMARY,
                    ROSE_HOVER,
                    sedangDipakai ? ROSE_DEEP : Color.WHITE,
                    sedangDipakai ? PINK_BORDER : null,
                    16
            );
            pilihBtn.setPreferredSize(new Dimension(84, 34));
            pilihBtn.addActionListener(ev -> {
                aktifkanPromo(p);
                dlg.dispose();
            });

            card.add(info, BorderLayout.CENTER);
            card.add(pilihBtn, BorderLayout.EAST);
            listPanel.add(card);
            listPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane sc = new JScrollPane(listPanel);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(BG_BLUSH);
        dlg.add(sc, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void aktifkanPromo(Promo p) {
        String kode = p.getKodePromo();
        String namaPromo = p.getNamaPromo();
        long durasi = Math.max(1, p.getSisaDetik());

        java.awt.datatransfer.StringSelection sel = new java.awt.datatransfer.StringSelection(kode);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);

        promoSudahDiklaim = true;
        claimedKode = kode;
        claimedNama = namaPromo;
        claimedPromoRef = p;
        claimedSelesaiAt = p.getTanggalSelesai() != null
                ? p.getTanggalSelesai()
                : java.time.LocalDateTime.now().plusSeconds(durasi);

        SesiLogin.setPromoDiklaim(p);
        claimPromoBtn.setText("Pilih Promo");
        claimPromoBtn.setVisible(true);

        String prefix = claimedNama + " (" + claimedKode + ") aktif! Berakhir dalam ";
        String expired = claimedNama + " (" + claimedKode + ")  |  Promo Habis";
        mulaiThreadPromoBeranda(prefix, expired, durasi, p);

        showInfoDialog("Promo Berhasil Diklaim!",
                "Promo " + namaPromo + " (" + kode + ") aktif & disalin ke clipboard.\n"
                + "Min. pembelian: " + formatRupiah((int) p.getMinPembelian()) + ".\n"
                + "Harga otomatis terpotong di Keranjang & Checkout!");
    }

    private void mulaiThreadPromoBeranda(String prefix, String expired, long durasi, Promo refPromo) {
        stopPromoThread();
        promoThread = new PromoCountdownThread(promoLabel, prefix, expired, durasi, () -> {
            SesiLogin.clearPromoDiklaim();
            if (refPromo != null) {
                try {
                    new PromoDAO().tandaiHabis(refPromo.getIdPromo());
                } catch (Exception ignored) {
                }
            }
        });
        promoThread.start();
    }

    // ================= 2. NAVIGATION BAR =================
    private JPanel createNavBar() {
        JPanel nav = new JPanel(new BorderLayout(20, 0));
        nav.setBackground(CARD_WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, PINK_BORDER),
            new EmptyBorder(14, 48, 14, 48)
        ));
        nav.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        // Left: Brand Emblem + Wordmark
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        brandPanel.add(new FlowerEmblem(34));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel title = new JLabel("BloomSpace");
        title.setFont(FONT_BRAND);
        title.setForeground(ROSE_DEEP);

        JLabel subtitle = new JLabel("Florist & Custom Bouquet");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(TEXT_MUTED);

        brandText.add(title);
        brandText.add(subtitle);
        brandPanel.add(brandText);
        nav.add(brandPanel, BorderLayout.WEST);

        // Center: Navigation links
        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 6));
        links.setOpaque(false);
        links.add(createNavLink("Beranda", true, () -> {}));
        links.add(createNavLink("Katalog", false, this::bukaKatalog));
        links.add(createNavLink("Custom Buket", false, this::bukaCustomBouquet));
        links.add(createNavLink("Lacak Pesanan", false, () -> {
            if (!SesiLogin.wajibLogin(this, this, "lacak pesanan")) {
                return;
            }
            new TrackOrderFrame().setVisible(true);
            dispose();
        }));
        links.add(createNavLink("Chat Admin", false, () -> {
            if (!SesiLogin.wajibLogin(this, this, "chat admin")) {
                return;
            }
            new ChatAdminFrame().setVisible(true);
            dispose();
        }));
        nav.add(links, BorderLayout.CENTER);

        // Right: Action Buttons
        rightBtnsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        rightBtnsPanel.setOpaque(false);
        refreshAuthButtons();
        nav.add(rightBtnsPanel, BorderLayout.EAST);

        return nav;
    }

    public void setLoggedInUser(String displayName, String role) {
        SesiLogin.login(displayName, role);
        this.loggedInName = displayName;
        this.loggedInRole = role;
        refreshAuthButtons();
    }

    private void refreshAuthButtons() {
        this.loggedInName = SesiLogin.getNama();
        this.loggedInRole = SesiLogin.getRole();
        rightBtnsPanel.removeAll();

        RoundedButton cartBtn = new RoundedButton("Keranjang", CARD_WHITE, PINK_TINT, ROSE_DEEP, PINK_BORDER, 20);
        cartBtn.setPreferredSize(new Dimension(108, 36));
        cartBtn.addActionListener(e -> {
            if (!SesiLogin.wajibLogin(this, this, "keranjang belanja")) {
                return;
            }
            new KeranjangFrame().setVisible(true);
            dispose();
        });
        rightBtnsPanel.add(cartBtn);

        if (loggedInName == null) {
            RoundedButton loginUserBtn = new RoundedButton("Masuk", CARD_WHITE, PINK_TINT, ROSE_DEEP, PINK_BORDER, 20);
            loginUserBtn.setPreferredSize(new Dimension(88, 36));
            loginUserBtn.addActionListener(e -> new LoginFrame(LoginFrame.Role.USER, this).setVisible(true));

            RoundedButton adminBtn = new RoundedButton("Admin", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 20);
            adminBtn.setPreferredSize(new Dimension(88, 36));
            adminBtn.addActionListener(e -> new LoginAdminFrame(this).setVisible(true));

            rightBtnsPanel.add(loginUserBtn);
            rightBtnsPanel.add(adminBtn);
        } else {
            JLabel greeting = new JLabel("Halo, " + loggedInName + " (" + ("ADMIN".equals(loggedInRole) ? "Admin" : "User") + ")");
            greeting.setFont(FONT_BOLD_SM);
            greeting.setForeground(ROSE_DEEP);

            RoundedButton logoutBtn = new RoundedButton("Keluar", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 20);
            logoutBtn.setPreferredSize(new Dimension(84, 36));
            logoutBtn.addActionListener(e -> {
                SesiLogin.logout();
                loggedInName = null;
                loggedInRole = null;
                refreshAuthButtons();
            });

            rightBtnsPanel.add(greeting);
            rightBtnsPanel.add(logoutBtn);
        }

        rightBtnsPanel.revalidate();
        rightBtnsPanel.repaint();
    }

    private JButton createNavLink(String text, boolean active, Runnable onClick) {
        JButton btn = new JButton(text);
        btn.setFont(active ? new Font("SansSerif", Font.BOLD, 13) : new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(active ? ROSE_DEEP : TEXT_BODY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(ROSE_PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(active ? ROSE_DEEP : TEXT_BODY);
            }
        });
        btn.addActionListener(e -> onClick.run());
        return btn;
    }

    // ================= 3. HERO SECTION =================
    private JPanel createHeroSection() {
        RoundedPanel hero = new RoundedPanel(28, PINK_HERO_START, PINK_HERO_END, PINK_BORDER);
        hero.setLayout(new GridBagLayout());
        hero.setBorder(new EmptyBorder(34, 42, 34, 38));
        hero.setMaximumSize(new Dimension(1140, 410));
        hero.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Left copy column
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel badge = createPillBadge("FRESH & HANDCRAFTED DAILY", BADGE_BG, ROSE_DEEP);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headline = new JLabel("<html><div style='line-height:1.18;'>Rangkai Momen Manis<br>dengan Buket Bunga</div></html>");
        headline.setFont(FONT_HERO);
        headline.setForeground(ROSE_DEEP);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel(
            "<html><div style='width:420px; line-height:1.5;'>"
            + "Pilih buket siap jadi dari koleksi terbaik kami, atau rancang rangkaian custom "
            + "sesuai jenis bunga, warna wrapping, dan kartu ucapan spesialmu.</div></html>"
        );
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(TEXT_BODY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel ctaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        ctaRow.setOpaque(false);
        ctaRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton catalogBtn = new RoundedButton("Jelajahi Katalog  →", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 24);
        catalogBtn.setPreferredSize(new Dimension(182, 44));
        catalogBtn.addActionListener(e -> bukaKatalog());

        RoundedButton customBtn = new RoundedButton("Buat Custom Buket", CARD_WHITE, PINK_TINT, ROSE_DEEP, PINK_BORDER, 24);
        customBtn.setPreferredSize(new Dimension(172, 44));
        customBtn.addActionListener(e -> bukaCustomBouquet());

        ctaRow.add(catalogBtn);
        ctaRow.add(customBtn);

        JPanel trustRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        trustRow.setOpaque(false);
        trustRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        trustRow.add(createTrustItem("✿ Bunga segar pilihan"));
        trustRow.add(createTrustItem("♡ Gratis kartu ucapan"));
        trustRow.add(createTrustItem("✦ Bisa custom warna"));

        left.add(Box.createVerticalGlue());
        left.add(badge);
        left.add(Box.createVerticalStrut(14));
        left.add(headline);
        left.add(Box.createVerticalStrut(14));
        left.add(sub);
        left.add(Box.createVerticalStrut(24));
        left.add(ctaRow);
        left.add(Box.createVerticalStrut(22));
        left.add(trustRow);
        left.add(Box.createVerticalGlue());

        gbc.gridx = 0;
        gbc.weightx = 0.56;
        gbc.insets = new Insets(0, 0, 0, 26);
        hero.add(left, gbc);

        // Right featured photo card
        JPanel right = new JPanel(new BorderLayout(0, 10));
        right.setOpaque(false);

        RoundedPanel photoFrame = new RoundedPanel(24, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        photoFrame.setLayout(new BorderLayout(0, 0));
        photoFrame.setBorder(new EmptyBorder(10, 10, 12, 10));

        RoundedImagePanel heroImg = new RoundedImagePanel("Assets/Bouquet-jadi/pink-rose.jpeg", 18);
        heroImg.setPreferredSize(new Dimension(360, 270));
        photoFrame.add(heroImg, BorderLayout.CENTER);

        JPanel captionRow = new JPanel(new BorderLayout());
        captionRow.setOpaque(false);
        captionRow.setBorder(new EmptyBorder(10, 6, 0, 6));

        JLabel capTitle = new JLabel("Pink Rose Romance");
        capTitle.setFont(new Font("Georgia", Font.BOLD, 14));
        capTitle.setForeground(ROSE_DEEP);

        JLabel capPrice = new JLabel("Best Seller  •  " + formatRupiah(185000));
        capPrice.setFont(FONT_BOLD_SM);
        capPrice.setForeground(ROSE_PRIMARY);

        captionRow.add(capTitle, BorderLayout.WEST);
        captionRow.add(capPrice, BorderLayout.EAST);
        photoFrame.add(captionRow, BorderLayout.SOUTH);

        right.add(photoFrame, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.44;
        gbc.insets = new Insets(0, 0, 0, 0);
        hero.add(right, gbc);

        return hero;
    }

    private JLabel createTrustItem(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY_SM);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    // ================= 4. QUICK FEATURE CARDS =================
    private JPanel createFeatureRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 20, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(1140, 142));
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        row.add(createFeatureCard(
            "♡",
            "Buket Siap Pilih",
            "Langsung pilih buket favorit yang sudah dirangkai cantik dan siap dipesan kapan saja.",
            this::bukaKatalog
        ));
        
        row.add(createFeatureCard(
            "♥",
            "Custom Bouquet",
            "Bebas pilih jenis bunga, warna pembungkus pastel, ukuran, serta kartu ucapan pribadimu.",
            this::bukaCustomBouquet
        ));
        
        row.add(createFeatureCard(
            "%",
            "Promo Spesial Aktif",
            "Klik untuk klaim promo dan mulai hitung mundur sebelum waktu promo berakhir.",
            this::klaimPromo
        ));

        return row;
    }

    private JPanel createFeatureCard(String symbol, String title, String desc, Runnable onClick) {
    RoundedPanel card = new RoundedPanel(20, CARD_WHITE, CARD_WHITE, PINK_BORDER);
    card.setLayout(new BorderLayout(16, 0));
    card.setBorder(new EmptyBorder(20, 22, 20, 22));
    card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    JPanel iconWrap = new JPanel(new GridBagLayout());
    iconWrap.setOpaque(false);

    JPanel circle = new JPanel(new GridBagLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(PINK_TINT);
            g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    };

    circle.setOpaque(false);
    circle.setPreferredSize(new Dimension(52, 52));

    JLabel sym = new JLabel(symbol);
    sym.setFont(new Font("SansSerif", Font.BOLD, 17));
    sym.setForeground(ROSE_DEEP);
    circle.add(sym);
    iconWrap.add(circle);
    card.add(iconWrap, BorderLayout.WEST);

    JPanel textCol = new JPanel();
    textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
    textCol.setOpaque(false);

    JLabel t = new JLabel(title);
    t.setFont(FONT_CARD_TTL);
    t.setForeground(ROSE_DEEP);

    JLabel d = new JLabel(
            "<html><div style='width:210px; line-height:1.4;'>"
            + desc + "</div></html>"
    );
    d.setFont(FONT_BODY_SM);
    d.setForeground(TEXT_BODY);

    textCol.add(Box.createVerticalGlue());
    textCol.add(t);
    textCol.add(Box.createVerticalStrut(6));
    textCol.add(d);
    textCol.add(Box.createVerticalGlue());

    card.add(textCol, BorderLayout.CENTER);

    // Pasang aksi klik pada seluruh isi kartu, bukan panel luarnya saja.
    pasangKlikKeSemuaKomponen(card, onClick);

    card.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            card.setColors(
                    new Color(255, 250, 252),
                    new Color(255, 250, 252),
                    ROSE_PRIMARY
            );
        }

        @Override
        public void mouseExited(MouseEvent e) {
            card.setColors(CARD_WHITE, CARD_WHITE, PINK_BORDER);
        }
    });

    return card;
}

private void pasangKlikKeSemuaKomponen(Component komponen, Runnable aksi) {
    komponen.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    komponen.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            aksi.run();
        }
    });

    if (komponen instanceof Container) {
        for (Component anak : ((Container) komponen).getComponents()) {
            pasangKlikKeSemuaKomponen(anak, aksi);
        }
    }
}

    // ================= 5. FEATURED BOUQUETS SECTION =================
    private JPanel createFeaturedSectionHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(1140, 56));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel title = new JLabel("Koleksi Favorit Pilihan");
        title.setFont(FONT_SECTION);
        title.setForeground(ROSE_DEEP);

        JLabel sub = new JLabel("Buket bernuansa lembut yang paling sering dipilih untuk kado & momen berkesan.");
        sub.setFont(FONT_BODY);
        sub.setForeground(TEXT_MUTED);

        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(sub);
        header.add(left, BorderLayout.WEST);

        RoundedButton viewAll = new RoundedButton("Lihat Semua  →", CARD_WHITE, PINK_TINT, ROSE_DEEP, PINK_BORDER, 20);
        viewAll.setPreferredSize(new Dimension(142, 36));
        viewAll.addActionListener(e -> bukaKatalog());

        JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        rightWrap.setOpaque(false);
        rightWrap.add(viewAll);
        header.add(rightWrap, BorderLayout.EAST);

        return header;
    }

    private JPanel createFeaturedGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 20, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(1140, 355));
        grid.setAlignmentX(Component.CENTER_ALIGNMENT);

        for (FeaturedItem item : FEATURED_ITEMS) {
            grid.add(createProductCard(item));
        }
        return grid;
    }

    private JPanel createProductCard(FeaturedItem item) {
        RoundedPanel card = new RoundedPanel(22, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(12, 12, 14, 12));

        RoundedImagePanel img = new RoundedImagePanel(item.imagePath, 16);
        img.setPreferredSize(new Dimension(230, 190));
        card.add(img, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(2, 4, 0, 4));

        JLabel cat = createPillBadge(item.kategori.toUpperCase(), PINK_TINT, ROSE_DEEP);
        cat.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel(item.nama);
        name.setFont(new Font("Georgia", Font.BOLD, 15));
        name.setForeground(ROSE_DEEP);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='width:205px; line-height:1.35;'>" + item.deskripsi + "</div></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        desc.setForeground(TEXT_MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel price = new JLabel(formatRupiah(item.harga));
        price.setFont(new Font("SansSerif", Font.BOLD, 13));
        price.setForeground(ROSE_DEEP);

        RoundedButton detailBtn = new RoundedButton("Detail", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 16);
        detailBtn.setPreferredSize(new Dimension(78, 30));
        detailBtn.setFont(FONT_BOLD_SM);
        detailBtn.addActionListener(e -> bukaDetailBuket(item.nama));

        footer.add(price, BorderLayout.WEST);
        footer.add(detailBtn, BorderLayout.EAST);

        body.add(cat);
        body.add(Box.createVerticalStrut(7));
        body.add(name);
        body.add(Box.createVerticalStrut(4));
        body.add(desc);
        body.add(Box.createVerticalGlue());
        body.add(Box.createVerticalStrut(10));
        body.add(footer);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // ================= 6. CUSTOM BOUQUET BANNER =================
    private JPanel createCustomBanner() {
        RoundedPanel banner = new RoundedPanel(26, PINK_HERO_END, PINK_HERO_START, PINK_BORDER);
        banner.setLayout(new GridBagLayout());
        banner.setBorder(new EmptyBorder(28, 34, 28, 34));
        banner.setMaximumSize(new Dimension(1140, 215));
        banner.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;

        // Left: 3 mini flower thumbnails
        JPanel thumbs = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        thumbs.setOpaque(false);
        thumbs.add(createMiniFlowerThumb("Assets/Bouqet-custom/pink_tulip.jpeg", "Pink Tulip"));
        thumbs.add(createMiniFlowerThumb("Assets/Bouqet-custom/pink_rose.jpeg", "Pink Rose"));
        thumbs.add(createMiniFlowerThumb("Assets/Bouqet-custom/white_lily.jpeg", "White Lily"));

        gbc.gridx = 0;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(0, 0, 0, 24);
        banner.add(thumbs, gbc);

        // Right: Copy + CTA
        JPanel copy = new JPanel();
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.setOpaque(false);

        JLabel title = new JLabel("Ingin Rangkaian yang Lebih Personal?");
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(ROSE_DEEP);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel text = new JLabel(
            "<html><div style='width:460px; line-height:1.45;'>"
            + "Padukan mawar, tulip, lily, atau anyelir pilihanmu. Tentukan warna wrapping pastel "
            + "dan tambahkan catatan manis untuk orang tersayang.</div></html>"
        );
        text.setFont(FONT_BODY);
        text.setForeground(TEXT_BODY);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton startCustom = new RoundedButton("Mulai Rangkai Sekarang  →", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 22);
        startCustom.setPreferredSize(new Dimension(224, 42));
        startCustom.setMaximumSize(new Dimension(224, 42));
        startCustom.setAlignmentX(Component.LEFT_ALIGNMENT);
        startCustom.addActionListener(e -> bukaCustomBouquet());

        copy.add(Box.createVerticalGlue());
        copy.add(title);
        copy.add(Box.createVerticalStrut(8));
        copy.add(text);
        copy.add(Box.createVerticalStrut(18));
        copy.add(startCustom);
        copy.add(Box.createVerticalGlue());

        gbc.gridx = 1;
        gbc.weightx = 0.55;
        gbc.insets = new Insets(0, 0, 0, 0);
        banner.add(copy, gbc);

        return banner;
    }

    private JPanel createMiniFlowerThumb(String path, String labelText) {
        RoundedPanel frame = new RoundedPanel(18, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        frame.setLayout(new BorderLayout(0, 5));
        frame.setBorder(new EmptyBorder(6, 6, 8, 6));

        RoundedImagePanel img = new RoundedImagePanel(path, 12);
        img.setPreferredSize(new Dimension(112, 112));
        frame.add(img, BorderLayout.CENTER);

        JLabel lbl = new JLabel(labelText, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(ROSE_DEEP);
        frame.add(lbl, BorderLayout.SOUTH);

        return frame;
    }

    // ================= 7. FOOTER =================
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, PINK_BORDER),
            new EmptyBorder(18, 8, 6, 8)
        ));
        footer.setMaximumSize(new Dimension(1140, 54));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel left = new JLabel("© 2026 BloomSpace Florist  •  Handcrafted with love");
        left.setFont(FONT_BODY_SM);
        left.setForeground(TEXT_MUTED);

        JLabel right = new JLabel("Buka setiap hari  08.00 – 21.00 WITA");
        right.setFont(FONT_BODY_SM);
        right.setForeground(TEXT_MUTED);

        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    // ================= NAVIGASI KE HALAMAN KATALOG & CUSTOM =================
    private void bukaKatalog() {
        new KatalogFrame().setVisible(true);
        dispose();
    }

    private void bukaCustomBouquet() {
        new CustomBouquetFrame().setVisible(true);
        dispose();
    }

    private void bukaDetailBuket(String namaBuket) {
        try {
            BuketJadi buket = new BuketJadiDAO().findByNama(namaBuket);
            if (buket != null) {
                new DetailProdukFrame(buket.getIdBuket()).setVisible(true);
                dispose();
                return;
            }
        } catch (Exception ignored) {
            // Fallback ke preview visual langsung agar tombol tetap berfungsi tanpa MySQL
        }
        for (FeaturedItem item : FEATURED_ITEMS) {
            if (item.nama.equalsIgnoreCase(namaBuket)) {
                showProductPreview(item);
                return;
            }
        }
        bukaKatalog();
    }

    // ================= DIALOG PREVIEW =================
    private void showProductPreview(FeaturedItem item) {
        JDialog dialog = new JDialog(this, item.nama, true);
        dialog.setSize(460, 480);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_BLUSH);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_BLUSH);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));

        RoundedImagePanel img = new RoundedImagePanel(item.imagePath, 20);
        img.setPreferredSize(new Dimension(380, 235));
        img.setMaximumSize(new Dimension(410, 235));
        img.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel badge = createPillBadge(item.kategori.toUpperCase(), PINK_TINT, ROSE_DEEP);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(item.nama);
        title.setFont(new Font("Georgia", Font.BOLD, 20));
        title.setForeground(ROSE_DEEP);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel price = new JLabel(formatRupiah(item.harga));
        price.setFont(new Font("SansSerif", Font.BOLD, 16));
        price.setForeground(ROSE_PRIMARY);
        price.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='text-align:center; width:340px;'>" + item.deskripsi + "</div></html>");
        desc.setFont(FONT_BODY);
        desc.setForeground(TEXT_BODY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton addBtn = new RoundedButton("Tambah ke Keranjang", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 20);
        addBtn.setPreferredSize(new Dimension(210, 40));
        addBtn.setMaximumSize(new Dimension(210, 40));
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.addActionListener(e -> {
            if (!SesiLogin.wajibLogin(dialog, this, "memesan buket")) {
                return;
            }
            dialog.dispose();
            showInfoDialog("Ditambahkan!", item.nama + " siap dimasukkan ke KeranjangFrame.");
        });

        content.add(img);
        content.add(Box.createVerticalStrut(14));
        content.add(badge);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(price);
        content.add(Box.createVerticalStrut(8));
        content.add(desc);
        content.add(Box.createVerticalStrut(18));
        content.add(addBtn);

        dialog.add(content, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void showInfoDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, "BloomSpace — " + title, JOptionPane.INFORMATION_MESSAGE);
    }

    private JLabel createPillBadge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(FONT_BADGE);
        lbl.setForeground(fg);
        lbl.setOpaque(false);
        lbl.setBorder(new EmptyBorder(4, 11, 4, 11));
        return lbl;
    }

    private static String formatRupiah(int amount) {
        String s = RUPIAH.format(amount);
        return s.replace(",00", "");
    }

    private static BufferedImage loadAssetImage(String relativePath) {
        String[] candidates = {
            relativePath,
            "BloomSpace/" + relativePath,
            "../" + relativePath
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                try {
                    return ImageIO.read(f);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    // ================= CUSTOM SWING COMPONENTS (GRAPHICS2D) =================

    /** Panel dengan sudut membulat, gradasi lembut, dan border pastel tipis. */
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

    /** Tombol pill dengan efek hover halus. */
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

    /** Panel gambar foto buket dengan crop cover proporsional & sudut membulat. */
    private static class RoundedImagePanel extends JPanel {
        private final BufferedImage image;
        private final int radius;

        RoundedImagePanel(String assetPath, int radius) {
            this.image = loadAssetImage(assetPath);
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w, h, radius, radius);
            g2.setClip(clip);

            if (image != null) {
                double scaleX = (double) w / image.getWidth();
                double scaleY = (double) h / image.getHeight();
                double scale = Math.max(scaleX, scaleY);
                int drawW = (int) Math.round(image.getWidth() * scale);
                int drawH = (int) Math.round(image.getHeight() * scale);
                int drawX = (w - drawW) / 2;
                int drawY = (h - drawH) / 2;
                g2.drawImage(image, drawX, drawY, drawW, drawH, null);
            } else {
                g2.setPaint(new GradientPaint(0, 0, PINK_TINT, w, h, PINK_HERO_END));
                g2.fillRect(0, 0, w, h);
                g2.setColor(ROSE_DEEP);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 28));
                FontMetrics fm = g2.getFontMetrics();
                String icon = "✿";
                g2.drawString(icon, (w - fm.stringWidth(icon)) / 2, (h + fm.getAscent()) / 2 - 4);
            }

            g2.setClip(null);
            g2.setColor(new Color(243, 206, 217, 130));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, radius, radius));
            g2.dispose();
        }
    }

    /** Emblem logo bunga 5 kelopak minimalis berwarna soft pink. */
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

            // 5 petals
            g2.setColor(ROSE_PRIMARY);
            double petalR = size * 0.14;
            double dist = size * 0.17;
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(i * 72 - 90);
                double px = cx + Math.cos(angle) * dist;
                double py = cy + Math.sin(angle) * dist;
                g2.fill(new Ellipse2D.Double(px - petalR, py - petalR, petalR * 2, petalR * 2));
            }

            // Center dot
            g2.setColor(new Color(255, 240, 244));
            double cR = size * 0.09;
            g2.fill(new Ellipse2D.Double(cx - cR, cy - cR, cR * 2, cR * 2));
            g2.dispose();
        }
    }
}
