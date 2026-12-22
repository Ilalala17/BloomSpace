package bloomspace.view.customer;

import bloomspace.dao.PesananDAO;
import bloomspace.dao.PesananDAO.RingkasanPesanan;
import bloomspace.dao.RiwayatStatusPesananDAO;
import bloomspace.model.Pesanan;
import bloomspace.model.RiwayatStatusPesanan;
import bloomspace.model.StatusPesanan;
import bloomspace.util.PesananDemoStore;
import bloomspace.view.component.BilahNavigasi;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Halaman Track Order Customer (Orang 4: Promo & Track Order).
 * Customer memasukkan nomor pesanan & nomor telepon untuk melihat
 * status terbaru beserta progress stepper dan timeline riwayat perubahan status.
 */
public class TrackOrderFrame extends JFrame {

    private static final SimpleDateFormat FMT_DATE = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_LOKAL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PesananDAO pesananDAO = new PesananDAO();
    private final RiwayatStatusPesananDAO riwayatDAO = new RiwayatStatusPesananDAO();

    private JTextField idPesananField;
    private JTextField noHpField;
    private JPanel hasilContainer;
    private JLabel infoModeLabel;

    public TrackOrderFrame() {
        setTitle("BloomSpace - Lacak Pesanan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 760);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "track"), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(TemaBloom.BG_BLUSH);
        content.setBorder(new EmptyBorder(26, 48, 36, 48));

        content.add(buatFormPencarian());
        content.add(Box.createVerticalStrut(18));
        content.add(buatPanelRiwayatUser());
        content.add(Box.createVerticalStrut(22));

        hasilContainer = new JPanel();
        hasilContainer.setLayout(new BoxLayout(hasilContainer, BoxLayout.Y_AXIS));
        hasilContainer.setOpaque(false);
        hasilContainer.setMaximumSize(new Dimension(980, Integer.MAX_VALUE));
        hasilContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        tampilkanKondisiAwal();

        content.add(hasilContainer);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaBloom.BG_BLUSH);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buatFormPencarian() {
        PanelBulat card = new PanelBulat(24, new Color(255, 240, 244), TemaBloom.PINK_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 30, 24, 30));
        card.setMaximumSize(new Dimension(980, 195));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = TemaBloom.buatLabel("Lacak Status Pesananmu", TemaBloom.FONT_HEADING, TemaBloom.ROSE_DEEP);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = TemaBloom.buatLabel(
                "Masukkan nomor pesanan dan nomor telepon yang digunakan saat checkout.",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 12);

        JPanel colId = buatInputColumn("Nomor Pesanan (contoh: 1001)");
        idPesananField = (JTextField) colId.getComponent(2);
        gbc.gridx = 0;
        gbc.weightx = 0.36;
        row.add(colId, gbc);

        JPanel colHp = buatInputColumn("Nomor Telepon (contoh: 081234567890)");
        noHpField = (JTextField) colHp.getComponent(2);
        noHpField.addActionListener(e -> cariPesanan());
        gbc.gridx = 1;
        gbc.weightx = 0.42;
        row.add(colHp, gbc);

        TombolBulat cariBtn = new TombolBulat("Lacak Pesanan", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 20);
        cariBtn.setPreferredSize(new Dimension(160, 40));
        cariBtn.addActionListener(e -> cariPesanan());
        JPanel btnWrap = new JPanel(new BorderLayout());
        btnWrap.setOpaque(false);
        btnWrap.add(Box.createVerticalStrut(18), BorderLayout.NORTH);
        btnWrap.add(cariBtn, BorderLayout.CENTER);

        gbc.gridx = 2;
        gbc.weightx = 0.22;
        gbc.insets = new Insets(0, 0, 0, 0);
        row.add(btnWrap, gbc);

        infoModeLabel = TemaBloom.buatLabel(
                "Contoh demo bila MySQL belum aktif: Nomor Pesanan 1001  |  No. HP 081234567890",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        infoModeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(16));
        card.add(row);
        card.add(Box.createVerticalStrut(10));
        card.add(infoModeLabel);
        return card;
    }

    private JPanel buatPanelRiwayatUser() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 24, 18, 24));
        card.setMaximumSize(new Dimension(980, 260));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = TemaBloom.buatLabel("Riwayat Pesanan Kamu (Klik untuk Lacak)",
                TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(10));

        List<RingkasanPesanan> listUser = new ArrayList<>();
        String namaLogin = bloomspace.util.SesiLogin.getNama();
        int idLogin = bloomspace.util.SesiLogin.getIdPengguna();
        try {
            for (RingkasanPesanan rp : pesananDAO.getAll("semua")) {
                boolean cocok = (idLogin > 0 && rp.getPesanan().getIdUser() == idLogin)
                        || (namaLogin != null && rp.getNamaUser().equalsIgnoreCase(namaLogin));
                if (cocok) {
                    listUser.add(rp);
                }
            }
            if (listUser.isEmpty()) {
                // Tampilkan pesanan terbaru bila nama user checkout berbeda dengan nama akun
                List<RingkasanPesanan> semua = pesananDAO.getAll("semua");
                for (int i = 0; i < Math.min(5, semua.size()); i++) {
                    listUser.add(semua.get(i));
                }
            }
        } catch (SQLException e) {
            listUser.addAll(PesananDemoStore.getAll("semua"));
        }

        if (listUser.isEmpty()) {
            JLabel kosong = TemaBloom.buatLabel("Belum ada riwayat pesanan yang tersimpan.",
                    TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(kosong);
            return card;
        }

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        for (RingkasanPesanan rp : listUser) {
            Pesanan p = rp.getPesanan();
            PanelBulat row = new PanelBulat(14, TemaBloom.INPUT_BG, TemaBloom.PINK_BORDER);
            row.setLayout(new BorderLayout(12, 0));
            row.setBorder(new EmptyBorder(10, 14, 10, 14));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            String tgl = p.getTanggalPesanan() != null ? FMT_DATE.format(p.getTanggalPesanan()) : "-";
            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            info.add(TemaBloom.buatLabel(
                    "#" + p.getIdPesanan() + "  -  " + rp.getNamaUser()
                            + "  |  " + (p.getKategoriPesanan() != null ? p.getKategoriPesanan() : "Buket")
                            + "  |  " + TemaBloom.formatRupiah(p.getTotalHarga()),
                    TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP));
            info.add(TemaBloom.buatLabel(
                    "No. HP: " + rp.getNoHp() + "  |  " + tgl
                            + "  |  Status: " + formatLabelStatus(p.getStatusPesanan()),
                    TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED));

            TombolBulat btn = new TombolBulat("Lacak", TemaBloom.PINK_TINT, TemaBloom.ROSE_PRIMARY,
                    TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 14);
            btn.setPreferredSize(new Dimension(80, 30));
            btn.setFont(TemaBloom.FONT_BOLD_SM);
            btn.addActionListener(e -> {
                idPesananField.setText(String.valueOf(p.getIdPesanan()));
                noHpField.setText(rp.getNoHp());
                cariPesanan();
            });

            row.add(info, BorderLayout.CENTER);
            row.add(btn, BorderLayout.EAST);
            listPanel.add(row);
            listPanel.add(Box.createVerticalStrut(6));
        }

        JScrollPane sp = new JScrollPane(listPanel);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(TemaBloom.CARD_WHITE);
        sp.setPreferredSize(new Dimension(900, Math.min(180, listUser.size() * 64)));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sp);
        return card;
    }

    private JPanel buatInputColumn(String label) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel lbl = TemaBloom.buatLabel(label, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tf = TemaBloom.buatTextField(label);
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setPreferredSize(new Dimension(200, 40));
        p.add(lbl);
        p.add(Box.createVerticalStrut(5));
        p.add(tf);
        return p;
    }

    private void tampilkanKondisiAwal() {
        hasilContainer.removeAll();
        PanelBulat empty = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setBorder(new EmptyBorder(36, 30, 36, 30));
        empty.setMaximumSize(new Dimension(980, 140));
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = TemaBloom.buatLabel("Belum ada pesanan yang dicari",
                new Font("Georgia", Font.BOLD, 17), TemaBloom.ROSE_DEEP);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel desc = TemaBloom.buatLabel(
                "Ketik nomor pesanan dan nomor telepon di atas untuk melihat perkembangan buketmu.",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        empty.add(title);
        empty.add(Box.createVerticalStrut(6));
        empty.add(desc);
        hasilContainer.add(empty);
        hasilContainer.revalidate();
        hasilContainer.repaint();
    }

    private void cariPesanan() {
        String idText = idPesananField.getText().trim().replace("#", "");
        String noHp = noHpField.getText().trim();

        if (idText.isEmpty() || noHp.isEmpty()) {
            tampilkanPesanHasil("Data Belum Lengkap", "Mohon isi nomor pesanan dan nomor telepon.");
            return;
        }

        int idPesanan;
        try {
            idPesanan = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            tampilkanPesanHasil("Format Tidak Valid", "Nomor pesanan harus berupa angka.");
            return;
        }

        RingkasanPesanan hasil = null;
        List<RiwayatStatusPesanan> riwayat = new ArrayList<>();
        boolean pakaiDemo = false;

        try {
            hasil = pesananDAO.findForTrack(idPesanan, noHp);
            if (hasil != null) {
                riwayat = riwayatDAO.getByPesanan(idPesanan);
            }
            infoModeLabel.setText("Terhubung ke database MySQL.");
        } catch (SQLException e) {
            pakaiDemo = true;
            infoModeLabel.setText("Mode demo (MySQL belum aktif) - sinkron dengan status dari Admin.");
            hasil = PesananDemoStore.findForTrack(idPesanan, noHp);
            if (hasil != null) {
                riwayat = PesananDemoStore.getRiwayat(idPesanan);
            }
        }

        if (hasil == null) {
            String hint = pakaiDemo
                    ? "Untuk mencoba mode demo, gunakan Nomor Pesanan 1001 dan No. HP 081234567890."
                    : "Periksa kembali nomor pesanan dan nomor telepon yang kamu masukkan.";
            tampilkanPesanHasil("Pesanan Tidak Ditemukan", hint);
            return;
        }

        tampilkanHasilTracking(hasil, riwayat);
    }

    private void tampilkanPesanHasil(String title, String message) {
        hasilContainer.removeAll();
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 30, 32, 30));
        card.setMaximumSize(new Dimension(980, 140));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel t = TemaBloom.buatLabel(title, new Font("Georgia", Font.BOLD, 17), TemaBloom.RED_FG);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel m = TemaBloom.buatLabel(message, TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY);
        m.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(t);
        card.add(Box.createVerticalStrut(6));
        card.add(m);
        hasilContainer.add(card);
        hasilContainer.revalidate();
        hasilContainer.repaint();
    }

    private void tampilkanHasilTracking(RingkasanPesanan rp, List<RiwayatStatusPesanan> riwayat) {
        Pesanan p = rp.getPesanan();
        hasilContainer.removeAll();

        // 1. Summary Card + Stepper
        PanelBulat summary = new PanelBulat(22, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(new EmptyBorder(22, 26, 22, 26));
        summary.setMaximumSize(new Dimension(980, 260));
        summary.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftInfo = new JPanel();
        leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));
        leftInfo.setOpaque(false);
        leftInfo.add(TemaBloom.buatLabel("Pesanan #" + p.getIdPesanan() + "  -  " + rp.getNamaUser(),
                new Font("Georgia", Font.BOLD, 20), TemaBloom.ROSE_DEEP));
        String tgl = p.getTanggalPesanan() != null ? FMT_DATE.format(p.getTanggalPesanan()) : "-";
        leftInfo.add(Box.createVerticalStrut(4));
        leftInfo.add(TemaBloom.buatLabel(
                (p.getKategoriPesanan() != null ? p.getKategoriPesanan() : "Buket")
                        + "  |  " + tgl
                        + "  |  Total " + TemaBloom.formatRupiah(p.getTotalHarga()),
                TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED));

        String statusLabel = formatLabelStatus(p.getStatusPesanan());
        JLabel badge = TemaBloom.buatLabel(statusLabel, TemaBloom.FONT_BOLD_SM,
                "selesai".equalsIgnoreCase(p.getStatusPesanan()) ? TemaBloom.GREEN_FG
                        : ("ditolak".equalsIgnoreCase(p.getStatusPesanan()) ? TemaBloom.RED_FG : TemaBloom.ROSE_DEEP));
        badge.setOpaque(true);
        badge.setBackground("selesai".equalsIgnoreCase(p.getStatusPesanan()) ? TemaBloom.GREEN_BG
                : ("ditolak".equalsIgnoreCase(p.getStatusPesanan()) ? TemaBloom.RED_BG : TemaBloom.PINK_TINT));
        badge.setBorder(new EmptyBorder(7, 16, 7, 16));

        topRow.add(leftInfo, BorderLayout.WEST);
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge);
        topRow.add(badgeWrap, BorderLayout.EAST);

        summary.add(topRow);
        summary.add(Box.createVerticalStrut(24));
        summary.add(buatStepperStatus(p.getStatusPesanan()));

        if (p.getCatatan() != null && !p.getCatatan().isBlank()) {
            summary.add(Box.createVerticalStrut(18));
            JLabel cat = TemaBloom.buatLabel("Catatan pesanan: " + p.getCatatan(),
                    TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
            cat.setAlignmentX(Component.LEFT_ALIGNMENT);
            summary.add(cat);
        }

        // 2. Timeline Riwayat Card
        PanelBulat timelineCard = new PanelBulat(22, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        timelineCard.setLayout(new BoxLayout(timelineCard, BoxLayout.Y_AXIS));
        timelineCard.setBorder(new EmptyBorder(22, 26, 22, 26));
        timelineCard.setMaximumSize(new Dimension(980, Integer.MAX_VALUE));
        timelineCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tlTitle = TemaBloom.buatLabel("Riwayat Perkembangan Pesanan", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP);
        tlTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        timelineCard.add(tlTitle);
        timelineCard.add(Box.createVerticalStrut(14));

        if (riwayat.isEmpty()) {
            JLabel kosong = TemaBloom.buatLabel("Belum ada catatan perubahan status untuk pesanan ini.",
                    TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            timelineCard.add(kosong);
        } else {
            for (int i = 0; i < riwayat.size(); i++) {
                RiwayatStatusPesanan r = riwayat.get(i);
                boolean terbaru = (i == riwayat.size() - 1);
                timelineCard.add(buatBarisTimeline(r, terbaru));
                if (!terbaru) {
                    timelineCard.add(Box.createVerticalStrut(10));
                }
            }
        }

        hasilContainer.add(summary);
        hasilContainer.add(Box.createVerticalStrut(18));
        hasilContainer.add(timelineCard);
        hasilContainer.revalidate();
        hasilContainer.repaint();
    }

    private JPanel buatStepperStatus(String statusDb) {
        StatusPesanan current = StatusPesanan.dariDatabase(statusDb);
        int tahap = switch (current) {
            case MENUNGGU -> 0;
            case DIVERIFIKASI -> 1;
            case DIPROSES -> 2;
            case SELESAI -> 3;
            case DITOLAK -> -1;
        };

        String[] langkah = {"Menunggu", "Diverifikasi", "Diproses", "Selesai"};
        JPanel stepper = new JPanel(new GridLayout(1, 4, 10, 0));
        stepper.setOpaque(false);
        stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        for (int i = 0; i < langkah.length; i++) {
            boolean aktif = tahap >= i;
            Color circleColor = (tahap == -1 && i == 0) ? TemaBloom.RED_FG
                    : (aktif ? TemaBloom.ROSE_PRIMARY : TemaBloom.PINK_TINT);
            Color numColor = (aktif || (tahap == -1 && i == 0)) ? Color.WHITE : TemaBloom.TEXT_MUTED;
            Color labelColor = aktif ? TemaBloom.ROSE_DEEP : TemaBloom.TEXT_MUTED;

            JPanel step = new JPanel();
            step.setLayout(new BoxLayout(step, BoxLayout.Y_AXIS));
            step.setOpaque(false);

            final int nomor = i + 1;
            JPanel circle = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(circleColor);
                    g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            circle.setOpaque(false);
            circle.setPreferredSize(new Dimension(38, 38));
            circle.setMaximumSize(new Dimension(38, 38));
            circle.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel numLbl = TemaBloom.buatLabel(String.valueOf(nomor), TemaBloom.FONT_BOLD_SM, numColor);
            circle.add(numLbl);

            JLabel lbl = TemaBloom.buatLabel(langkah[i], TemaBloom.FONT_BOLD_SM, labelColor);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            step.add(circle);
            step.add(Box.createVerticalStrut(6));
            step.add(lbl);
            stepper.add(step);
        }
        return stepper;
    }

    private JPanel buatBarisTimeline(RiwayatStatusPesanan r, boolean terbaru) {
        Color bg = terbaru ? TemaBloom.PINK_TINT : TemaBloom.INPUT_BG;
        PanelBulat item = new PanelBulat(14, bg, TemaBloom.PINK_BORDER);
        item.setLayout(new BorderLayout(12, 0));
        item.setBorder(new EmptyBorder(12, 16, 12, 16));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        String judul = (r.getStatusSebelumnya() == null || r.getStatusSebelumnya().isBlank())
                ? formatLabelStatus(r.getStatusTerbaru())
                : formatLabelStatus(r.getStatusSebelumnya()) + "  ->  " + formatLabelStatus(r.getStatusTerbaru());

        left.add(TemaBloom.buatLabel(judul, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP));
        left.add(Box.createVerticalStrut(3));
        left.add(TemaBloom.buatLabel(r.getKeterangan() != null ? r.getKeterangan() : "-",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY));

        String waktu = r.getWaktuPerubahan() != null ? r.getWaktuPerubahan().format(FMT_LOKAL) : "-";
        JLabel right = TemaBloom.buatLabel(waktu, TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);

        item.add(left, BorderLayout.CENTER);
        item.add(right, BorderLayout.EAST);
        return item;
    }

    private static String formatLabelStatus(String statusDb) {
        if (statusDb == null || statusDb.isBlank()) {
            return "-";
        }
        String lower = statusDb.trim().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static RingkasanPesanan buatDemoPesanan1001() {
        Pesanan p = new Pesanan();
        p.setIdPesanan(1001);
        p.setKategoriPesanan("Buket Jadi");
        p.setTanggalPesanan(new Date(System.currentTimeMillis() - 7200_000L));
        p.setTotalHarga(185000);
        p.setStatusPesanan(StatusPesanan.DIPROSES.keDatabase());
        p.setCatatan("Kartu ucapan: Selamat ulang tahun ya!");
        return new RingkasanPesanan(p, "Salsa", "081234567890", "salsa@bloomspace.com");
    }

    private static List<RiwayatStatusPesanan> buatDemoRiwayat1001() {
        List<RiwayatStatusPesanan> list = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        RiwayatStatusPesanan r1 = new RiwayatStatusPesanan(1001, null, "menunggu", 185000,
                "Pesanan berhasil dibuat oleh pelanggan.");
        r1.setWaktuPerubahan(now.minusHours(2));
        list.add(r1);

        RiwayatStatusPesanan r2 = new RiwayatStatusPesanan(1001, "menunggu", "diverifikasi", 185000,
                "Pembayaran telah diverifikasi oleh admin florist.");
        r2.setWaktuPerubahan(now.minusHours(1).minusMinutes(25));
        list.add(r2);

        RiwayatStatusPesanan r3 = new RiwayatStatusPesanan(1001, "diverifikasi", "diproses", 185000,
                "Florist sedang merangkai buket Pink Rose Romance.");
        r3.setWaktuPerubahan(now.minusMinutes(30));
        list.add(r3);

        return list;
    }
}
