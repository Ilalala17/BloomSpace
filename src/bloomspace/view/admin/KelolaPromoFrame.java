package bloomspace.view.admin;

import bloomspace.dao.PromoDAO;
import bloomspace.model.Promo;
import bloomspace.thread.PromoCountdownThread;
import bloomspace.util.PromoDemoStore;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Halaman Admin untuk mengelola Promo (Orang 4: Promo & Track Order).
 * - CRUD promo (kode, nama, jenis & nilai diskon, min pembelian, kuota, periode).
 * - Menjalankan PromoCountdownThread untuk setiap promo aktif.
 * - Otomatis mengubah status promo menjadi "Promo Habis" saat waktunya berakhir.
 */
public class KelolaPromoFrame extends JFrame {

    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FMT_TAMPIL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PromoDAO promoDAO = new PromoDAO();
    private final List<Promo> daftarPromo = new ArrayList<>();
    private final Map<Integer, PromoCountdownThread> threadsCountdown = new HashMap<>();
    private final List<Promo> dataDemo = PromoDemoStore.getAll();

    private boolean modeDatabase = true;
    private int selectedPromoId = -1;

    private JLabel infoModeLabel;
    private JLabel liveBannerLabel;
    private JTable tabelPromo;
    private DefaultTableModel tableModel;
    private javax.swing.Timer uiRefreshTimer;
    private PromoCountdownThread bannerThread;

    // Form fields
    private JTextField kodeField;
    private JTextField namaField;
    private JComboBox<String> jenisCombo;
    private JTextField nilaiField;
    private JTextField minBeliField;
    private JTextField maksDiskonField;
    private JTextField kuotaField;
    private JTextField mulaiField;
    private JTextField selesaiField;
    private JComboBox<String> statusCombo;

    public KelolaPromoFrame() {
        setTitle("BloomSpace Admin - Kelola Promo");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1240, 790);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 16));
        body.setBackground(TemaBloom.BG_BLUSH);
        body.setBorder(new EmptyBorder(18, 28, 22, 28));

        body.add(buatBannerCountdown(), BorderLayout.NORTH);
        body.add(buatPanelTabel(), BorderLayout.CENTER);
        body.add(buatPanelForm(), BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        muatDataPromo();

        // Timer ringan hanya untuk menyegarkan teks kolom Countdown di JTable setiap detik
        uiRefreshTimer = new javax.swing.Timer(1000, e -> segarkanKolomCountdown());
        uiRefreshTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                hentikanSemuaThread();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                hentikanSemuaThread();
            }
        });
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(TemaBloom.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBloom.PINK_BORDER),
                new EmptyBorder(14, 28, 14, 28)
        ));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel title = TemaBloom.buatLabel("Kelola Promo & Diskon", TemaBloom.FONT_HEADING, TemaBloom.ROSE_DEEP);
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        infoModeLabel = TemaBloom.buatLabel("Memuat data promo...", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(infoModeLabel);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        TombolBulat refreshBtn = new TombolBulat("Muat Ulang", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 18);
        refreshBtn.setPreferredSize(new Dimension(110, 34));
        refreshBtn.addActionListener(e -> muatDataPromo());

        TombolBulat kembaliBtn = new TombolBulat("Dashboard Admin", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 18);
        kembaliBtn.setPreferredSize(new Dimension(142, 34));
        kembaliBtn.addActionListener(e -> {
            new DashboardAdminFrame().setVisible(true);
            dispose();
        });

        right.add(refreshBtn);
        right.add(kembaliBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buatBannerCountdown() {
        PanelBulat banner = new PanelBulat(20, new Color(255, 240, 244), TemaBloom.PINK_BORDER);
        banner.setLayout(new BorderLayout(12, 0));
        banner.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel title = TemaBloom.buatLabel("LIVE PROMO COUNTDOWN (THREAD)", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_PRIMARY);
        liveBannerLabel = TemaBloom.buatLabel("Tidak ada promo aktif yang sedang berjalan.",
                new Font("Georgia", Font.BOLD, 16), TemaBloom.ROSE_DEEP);

        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);
        col.add(title);
        col.add(Box.createVerticalStrut(3));
        col.add(liveBannerLabel);
        banner.add(col, BorderLayout.CENTER);

        TombolBulat ujiHabisBtn = new TombolBulat("Uji Timer 5 Detik", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        ujiHabisBtn.setPreferredSize(new Dimension(140, 34));
        ujiHabisBtn.setFont(TemaBloom.FONT_BOLD_SM);
        ujiHabisBtn.setToolTipText("Mengisi tanggal selesai = 5 detik dari sekarang untuk menguji status otomatis Promo Habis");
        ujiHabisBtn.addActionListener(e -> {
            LocalDateTime now = LocalDateTime.now();
            mulaiField.setText(now.format(FMT_DT));
            selesaiField.setText(now.plusSeconds(5).format(FMT_DT));
            statusCombo.setSelectedItem("aktif");
        });

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(ujiHabisBtn);
        banner.add(wrap, BorderLayout.EAST);
        return banner;
    }

    private JPanel buatPanelTabel() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = TemaBloom.buatLabel("Daftar Promo", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP);
        card.add(title, BorderLayout.NORTH);

        String[] kolom = {"ID", "Kode", "Nama Promo", "Diskon", "Min. Beli", "Selesai", "Countdown", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPromo = new JTable(tableModel);
        tabelPromo.setRowHeight(32);
        tabelPromo.setFont(TemaBloom.FONT_BODY);
        tabelPromo.setForeground(TemaBloom.TEXT_BODY);
        tabelPromo.setSelectionBackground(TemaBloom.PINK_TINT);
        tabelPromo.setSelectionForeground(TemaBloom.ROSE_DEEP);
        tabelPromo.setGridColor(new Color(246, 226, 232));
        tabelPromo.getTableHeader().setFont(TemaBloom.FONT_BOLD_SM);
        tabelPromo.getTableHeader().setBackground(TemaBloom.PINK_TINT);
        tabelPromo.getTableHeader().setForeground(TemaBloom.ROSE_DEEP);
        tabelPromo.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabelPromo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Lebar kolom proporsional
        int[] widths = {42, 92, 160, 95, 92, 118, 105, 96};
        for (int i = 0; i < widths.length; i++) {
            tabelPromo.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Renderer status berwarna lembut
        tabelPromo.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                String status = value != null ? value.toString() : "";
                if (!isSelected) {
                    if ("Promo Habis".equalsIgnoreCase(status)) {
                        lbl.setBackground(TemaBloom.RED_BG);
                        lbl.setForeground(TemaBloom.RED_FG);
                    } else if ("Aktif".equalsIgnoreCase(status)) {
                        lbl.setBackground(TemaBloom.GREEN_BG);
                        lbl.setForeground(TemaBloom.GREEN_FG);
                    } else {
                        lbl.setBackground(TemaBloom.PINK_TINT);
                        lbl.setForeground(TemaBloom.TEXT_MUTED);
                    }
                }
                lbl.setFont(TemaBloom.FONT_BOLD_SM);
                return lbl;
            }
        });

        tabelPromo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JScrollPane scroll = new JScrollPane(tabelPromo);
        scroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        scroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelForm() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(330, 0));

        JLabel title = TemaBloom.buatLabel("Form Promo", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        kodeField = TemaBloom.buatTextField("Contoh: BLOOM15");
        namaField = TemaBloom.buatTextField("Contoh: Promo Musim Bunga");
        jenisCombo = new JComboBox<>(new String[]{"persen", "nominal"});
        styleCombo(jenisCombo);
        nilaiField = TemaBloom.buatTextField("Contoh: 15 atau 25000");
        minBeliField = TemaBloom.buatTextField("Contoh: 100000");
        maksDiskonField = TemaBloom.buatTextField("Opsional, kosongkan jika tanpa batas");
        kuotaField = TemaBloom.buatTextField("Opsional, kosongkan jika tanpa batas");
        mulaiField = TemaBloom.buatTextField("yyyy-MM-dd HH:mm:ss");
        selesaiField = TemaBloom.buatTextField("yyyy-MM-dd HH:mm:ss");
        statusCombo = new JComboBox<>(new String[]{"aktif", "nonaktif", "habis"});
        styleCombo(statusCombo);

        tambahBarisForm(form, "Kode Promo", kodeField);
        tambahBarisForm(form, "Nama Promo", namaField);
        tambahBarisForm(form, "Jenis Diskon", jenisCombo);
        tambahBarisForm(form, "Nilai Diskon (% atau Rp)", nilaiField);
        tambahBarisForm(form, "Minimal Pembelian (Rp)", minBeliField);
        tambahBarisForm(form, "Maks. Diskon (opsional)", maksDiskonField);
        tambahBarisForm(form, "Kuota (opsional)", kuotaField);
        tambahBarisForm(form, "Tanggal Mulai (yyyy-MM-dd HH:mm:ss)", mulaiField);
        tambahBarisForm(form, "Tanggal Selesai (yyyy-MM-dd HH:mm:ss)", selesaiField);
        tambahBarisForm(form, "Status Promo", statusCombo);

        resetForm();

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(formScroll, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel aksi = new JPanel(new GridLayout(2, 2, 8, 8));
        aksi.setOpaque(false);

        TombolBulat tambahBtn = new TombolBulat("Tambah", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 16);
        tambahBtn.setPreferredSize(new Dimension(0, 36));
        tambahBtn.addActionListener(e -> simpanPromoBaru());

        TombolBulat ubahBtn = new TombolBulat("Simpan Ubah", TemaBloom.PINK_TINT, TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        ubahBtn.setPreferredSize(new Dimension(0, 36));
        ubahBtn.addActionListener(e -> ubahPromo());

        TombolBulat hapusBtn = new TombolBulat("Hapus", TemaBloom.RED_BG, new Color(245, 200, 210),
                TemaBloom.RED_FG, TemaBloom.PINK_BORDER, 16);
        hapusBtn.setPreferredSize(new Dimension(0, 36));
        hapusBtn.addActionListener(e -> hapusPromo());

        TombolBulat resetBtn = new TombolBulat("Reset Form", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.TEXT_BODY, TemaBloom.PINK_BORDER, 16);
        resetBtn.setPreferredSize(new Dimension(0, 36));
        resetBtn.addActionListener(e -> resetForm());

        aksi.add(tambahBtn);
        aksi.add(ubahBtn);
        aksi.add(hapusBtn);
        aksi.add(resetBtn);
        card.add(aksi, BorderLayout.SOUTH);

        return card;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(TemaBloom.FONT_BODY);
        combo.setBackground(TemaBloom.INPUT_BG);
        combo.setForeground(TemaBloom.TEXT_BODY);
    }

    private void tambahBarisForm(JPanel parent, String label, JComponent field) {
        JLabel lbl = TemaBloom.buatLabel(label, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(9));
    }

    // ================= LOAD & COUNTDOWN THREADS =================
    private void muatDataPromo() {
        hentikanThreadPromo();
        daftarPromo.clear();

        try {
            List<Promo> dariDb = promoDAO.getAll();
            daftarPromo.addAll(dariDb);
            modeDatabase = true;
            infoModeLabel.setText("Terhubung ke database MySQL (" + daftarPromo.size() + " promo).");
        } catch (SQLException e) {
            modeDatabase = false;
            daftarPromo.addAll(dataDemo);
            infoModeLabel.setText("Mode demo (MySQL belum aktif) - perubahan tersimpan sementara di memori.");
        }

        // Cek apakah ada promo aktif yang waktunya sudah lewat
        for (Promo p : daftarPromo) {
            if ("aktif".equalsIgnoreCase(p.getStatusPromo()) && p.isHabis()) {
                tandaiPromoHabis(p);
            }
        }

        isiTabel();
        mulaiThreadPromo();
    }

    private void isiTabel() {
        tableModel.setRowCount(0);
        for (Promo p : daftarPromo) {
            String diskon = "nominal".equalsIgnoreCase(p.getJenisDiskon())
                    ? TemaBloom.formatRupiah(p.getNilaiDiskon())
                    : trimAngka(p.getNilaiDiskon()) + "%";
            String selesai = p.getTanggalSelesai() != null ? p.getTanggalSelesai().format(FMT_TAMPIL) : "-";
            String countdown = p.isHabis() ? "Promo Habis"
                    : ("aktif".equalsIgnoreCase(p.getStatusPromo()) ? PromoCountdownThread.formatDurasi(p.getSisaDetik()) : "-");

            tableModel.addRow(new Object[]{
                    p.getIdPromo(),
                    p.getKodePromo(),
                    p.getNamaPromo(),
                    diskon,
                    TemaBloom.formatRupiah(p.getMinPembelian()),
                    selesai,
                    countdown,
                    p.getLabelStatus()
            });
        }
    }

    private void mulaiThreadPromo() {
        Promo promoBanner = null;
        for (Promo p : daftarPromo) {
            if ("aktif".equalsIgnoreCase(p.getStatusPromo()) && !p.isHabis()) {
                long sisa = p.getSisaDetik();
                PromoCountdownThread t = new PromoCountdownThread(
                        null,
                        "",
                        "Promo Habis",
                        sisa,
                        () -> tandaiPromoHabis(p)
                );
                threadsCountdown.put(p.getIdPromo(), t);
                t.start();

                if (promoBanner == null || sisa < promoBanner.getSisaDetik()) {
                    promoBanner = p;
                }
            }
        }

        if (promoBanner != null) {
            Promo aktifTerdekat = promoBanner;
            String prefix = aktifTerdekat.getNamaPromo() + " (" + aktifTerdekat.getKodePromo() + ")  |  Berakhir dalam ";
            bannerThread = new PromoCountdownThread(
                    liveBannerLabel,
                    prefix,
                    aktifTerdekat.getNamaPromo() + " (" + aktifTerdekat.getKodePromo() + ")  |  Promo Habis",
                    aktifTerdekat.getSisaDetik(),
                    () -> tandaiPromoHabis(aktifTerdekat)
            );
            bannerThread.start();
        } else {
            liveBannerLabel.setText("Promo Habis - Belum ada promo aktif saat ini.");
        }
    }

    /** Dipanggil otomatis saat PromoCountdownThread mencapai 00:00:00. */
    private void tandaiPromoHabis(Promo p) {
        if ("habis".equalsIgnoreCase(p.getStatusPromo())) {
            return;
        }
        p.setStatusPromo("habis");
        if (modeDatabase) {
            try {
                promoDAO.tandaiHabis(p.getIdPromo());
            } catch (SQLException ignored) {
                // Tetap tampilkan status Promo Habis di UI
            }
        } else {
            PromoDemoStore.tandaiHabis(p.getIdPromo());
        }
        segarkanKolomCountdown();
    }

    private void segarkanKolomCountdown() {
        for (int i = 0; i < daftarPromo.size() && i < tableModel.getRowCount(); i++) {
            Promo p = daftarPromo.get(i);
            String teksCountdown;
            if (p.isHabis()) {
                teksCountdown = "Promo Habis";
                if (!"habis".equalsIgnoreCase(p.getStatusPromo())) {
                    tandaiPromoHabis(p);
                }
            } else if ("aktif".equalsIgnoreCase(p.getStatusPromo())) {
                teksCountdown = PromoCountdownThread.formatDurasi(p.getSisaDetik());
            } else {
                teksCountdown = "-";
            }
            tableModel.setValueAt(teksCountdown, i, 6);
            tableModel.setValueAt(p.getLabelStatus(), i, 7);
        }
    }

    private void hentikanThreadPromo() {
        if (bannerThread != null) {
            bannerThread.stopCountdown();
            bannerThread = null;
        }
        for (PromoCountdownThread t : threadsCountdown.values()) {
            t.stopCountdown();
        }
        threadsCountdown.clear();
    }

    private void hentikanSemuaThread() {
        if (uiRefreshTimer != null) {
            uiRefreshTimer.stop();
        }
        hentikanThreadPromo();
    }

    // ================= CRUD ACTIONS =================
    private void isiFormDariTabel() {
        int row = tabelPromo.getSelectedRow();
        if (row < 0 || row >= daftarPromo.size()) {
            return;
        }
        Promo p = daftarPromo.get(row);
        selectedPromoId = p.getIdPromo();
        kodeField.setText(p.getKodePromo());
        namaField.setText(p.getNamaPromo());
        jenisCombo.setSelectedItem(p.getJenisDiskon());
        nilaiField.setText(trimAngka(p.getNilaiDiskon()));
        minBeliField.setText(trimAngka(p.getMinPembelian()));
        maksDiskonField.setText(p.getMaksDiskon() != null ? trimAngka(p.getMaksDiskon()) : "");
        kuotaField.setText(p.getKuota() != null ? String.valueOf(p.getKuota()) : "");
        mulaiField.setText(p.getTanggalMulai() != null ? p.getTanggalMulai().format(FMT_DT) : "");
        selesaiField.setText(p.getTanggalSelesai() != null ? p.getTanggalSelesai().format(FMT_DT) : "");
        statusCombo.setSelectedItem(p.getStatusPromo());
    }

    private Promo bacaForm() {
        String kode = kodeField.getText().trim().toUpperCase();
        String nama = namaField.getText().trim();
        if (kode.isEmpty() || nama.isEmpty()) {
            tampilkanPesan("Kode promo dan nama promo wajib diisi.");
            return null;
        }

        double nilai;
        double minBeli;
        Double maksDiskon = null;
        Integer kuota = null;
        LocalDateTime mulai;
        LocalDateTime selesai;

        try {
            nilai = Double.parseDouble(nilaiField.getText().trim());
            minBeli = minBeliField.getText().trim().isEmpty() ? 0 : Double.parseDouble(minBeliField.getText().trim());
            if (!maksDiskonField.getText().trim().isEmpty()) {
                maksDiskon = Double.parseDouble(maksDiskonField.getText().trim());
            }
            if (!kuotaField.getText().trim().isEmpty()) {
                kuota = Integer.parseInt(kuotaField.getText().trim());
            }
        } catch (NumberFormatException e) {
            tampilkanPesan("Nilai diskon, min pembelian, maks diskon, dan kuota harus berupa angka.");
            return null;
        }

        try {
            mulai = LocalDateTime.parse(mulaiField.getText().trim(), FMT_DT);
            selesai = LocalDateTime.parse(selesaiField.getText().trim(), FMT_DT);
        } catch (DateTimeParseException e) {
            tampilkanPesan("Format tanggal harus: yyyy-MM-dd HH:mm:ss\nContoh: " + LocalDateTime.now().format(FMT_DT));
            return null;
        }

        if (!selesai.isAfter(mulai)) {
            tampilkanPesan("Tanggal selesai harus lebih besar dari tanggal mulai.");
            return null;
        }

        Promo p = new Promo();
        p.setKodePromo(kode);
        p.setNamaPromo(nama);
        p.setJenisDiskon((String) jenisCombo.getSelectedItem());
        p.setNilaiDiskon(nilai);
        p.setMinPembelian(minBeli);
        p.setMaksDiskon(maksDiskon);
        p.setKuota(kuota);
        p.setTanggalMulai(mulai);
        p.setTanggalSelesai(selesai);
        p.setStatusPromo((String) statusCombo.getSelectedItem());
        return p;
    }

    private void simpanPromoBaru() {
        Promo p = bacaForm();
        if (p == null) {
            return;
        }
        if (modeDatabase) {
            try {
                promoDAO.insert(p);
                muatDataPromo();
                resetForm();
                tampilkanPesan("Promo " + p.getKodePromo() + " berhasil ditambahkan.");
            } catch (SQLException e) {
                tampilkanPesan("Gagal menambahkan promo: " + e.getMessage());
            }
        } else {
            p.setIdPromo(PromoDemoStore.nextId());
            dataDemo.add(0, p);
            muatDataPromo();
            resetForm();
            tampilkanPesan("Promo " + p.getKodePromo() + " ditambahkan (mode demo).");
        }
    }

    private void ubahPromo() {
        if (selectedPromoId < 0) {
            tampilkanPesan("Pilih dulu promo di tabel yang ingin diubah.");
            return;
        }
        Promo p = bacaForm();
        if (p == null) {
            return;
        }
        p.setIdPromo(selectedPromoId);

        if (modeDatabase) {
            try {
                promoDAO.update(p);
                muatDataPromo();
                tampilkanPesan("Promo " + p.getKodePromo() + " berhasil diperbarui.");
            } catch (SQLException e) {
                tampilkanPesan("Gagal memperbarui promo: " + e.getMessage());
            }
        } else {
            for (int i = 0; i < dataDemo.size(); i++) {
                if (dataDemo.get(i).getIdPromo() == selectedPromoId) {
                    dataDemo.set(i, p);
                    break;
                }
            }
            muatDataPromo();
            tampilkanPesan("Promo " + p.getKodePromo() + " diperbarui (mode demo).");
        }
    }

    private void hapusPromo() {
        if (selectedPromoId < 0) {
            tampilkanPesan("Pilih dulu promo di tabel yang ingin dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus promo terpilih?",
                "Konfirmasi Hapus Promo",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        if (modeDatabase) {
            try {
                promoDAO.delete(selectedPromoId);
                muatDataPromo();
                resetForm();
                tampilkanPesan("Promo berhasil dihapus.");
            } catch (SQLException e) {
                tampilkanPesan("Gagal menghapus promo: " + e.getMessage());
            }
        } else {
            dataDemo.removeIf(item -> item.getIdPromo() == selectedPromoId);
            muatDataPromo();
            resetForm();
            tampilkanPesan("Promo dihapus (mode demo).");
        }
    }

    private void resetForm() {
        selectedPromoId = -1;
        kodeField.setText("");
        namaField.setText("");
        jenisCombo.setSelectedItem("persen");
        nilaiField.setText("15");
        minBeliField.setText("100000");
        maksDiskonField.setText("");
        kuotaField.setText("20");
        LocalDateTime now = LocalDateTime.now();
        mulaiField.setText(now.format(FMT_DT));
        selesaiField.setText(now.plusHours(2).format(FMT_DT));
        statusCombo.setSelectedItem("aktif");
        tabelPromo.clearSelection();
    }

    private void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "BloomSpace - Kelola Promo", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String trimAngka(double value) {
        return value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private static List<Promo> buatDataDemo() {
        List<Promo> list = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        list.add(new Promo(1, "BLOOM15", "Promo Musim Bunga", "persen", 15, 100000, 50000.0, 25,
                now.minusHours(1), now.plusHours(2).plusMinutes(15), "aktif"));
        list.add(new Promo(2, "HEMAT25K", "Potongan Buket Custom", "nominal", 25000, 200000, null, 10,
                now.minusMinutes(10), now.plusSeconds(35), "aktif"));
        list.add(new Promo(3, "WISUDA10", "Promo Wisuda Lalu", "persen", 10, 150000, 30000.0, 0,
                now.minusDays(5), now.minusDays(1), "habis"));
        return list;
    }
}
