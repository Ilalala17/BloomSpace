package bloomspace.view.customer;

import bloomspace.dao.AksesorisDAO;
import bloomspace.dao.BungaDAO;
import bloomspace.dao.PembungkusDAO;
import bloomspace.dao.WarnaPembungkusDAO;
import bloomspace.model.Aksesoris;
import bloomspace.model.BuketCustom;
import bloomspace.model.Bunga;
import bloomspace.model.ItemKeranjang;
import bloomspace.model.Pembungkus;
import bloomspace.model.WarnaPembungkus;
import bloomspace.util.FotoProduk;
import bloomspace.util.SesiKeranjang;
import bloomspace.util.SesiLogin;
import bloomspace.view.component.BilahNavigasi;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.PanelGambar;
import bloomspace.view.component.PanelScrollable;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Halaman Custom Bouquet untuk customer.
 * Customer memilih jenis dan jumlah bunga, ukuran, wrapping, warna wrapping,
 * serta kartu ucapan; total harga dihitung otomatis oleh BuketCustom.hitungHarga()
 * berdasarkan harga dari tabel bunga, pembungkus, dan aksesoris.
 */
public class CustomBouquetFrame extends JFrame {

    private final List<Bunga> daftarBunga = new ArrayList<>();
    private final List<Pembungkus> daftarPembungkus = new ArrayList<>();
    private final List<WarnaPembungkus> daftarWarna = new ArrayList<>();
    private final List<Aksesoris> daftarKartu = new ArrayList<>();

    private final Map<Integer, Bunga> petaBunga = new LinkedHashMap<>();
    private final Map<Integer, JSpinner> spinnerBunga = new LinkedHashMap<>();

    private JComboBox<String> comboUkuran;
    private JComboBox<Pembungkus> comboPembungkus;
    private JComboBox<WarnaPembungkus> comboWarna;
    private JComboBox<Aksesoris> comboKartu;
    private JTextArea areaPesan;
    private JLabel labelSubtotalBunga;
    private JLabel labelBiayaPembungkus;
    private JLabel labelBiayaKartu;
    private JLabel labelTotal;

    private final BuketCustom buketCustom = new BuketCustom();

    public CustomBouquetFrame() {
        setTitle("BloomSpace - Custom Bouquet");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1240, 860);
        setMinimumSize(new Dimension(1060, 780));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "custom"), BorderLayout.NORTH);
        muatData();
    }

    private void muatData() {
        try {
            daftarBunga.addAll(new BungaDAO().findAll());
            daftarPembungkus.addAll(new PembungkusDAO().findAll());
            daftarWarna.addAll(new WarnaPembungkusDAO().findAll());
            daftarKartu.addAll(new AksesorisDAO().findByKategori("Kartu Ucapan"));

            for (Bunga bunga : daftarBunga) {
                petaBunga.put(bunga.getIdBunga(), bunga);
            }

            add(buatKonten(), BorderLayout.CENTER);
            revalidate();
            repaint();
            hitungUlang();
        } catch (SQLException e) {
            tampilkanError(e.getMessage());
        }
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(22, 0));
        konten.setBackground(TemaBloom.BG_BLUSH);
        konten.setBorder(new EmptyBorder(20, 30, 20, 30));

        konten.add(buatPanelBunga(), BorderLayout.CENTER);

        JPanel kananWrapper = new JPanel(new BorderLayout());
        kananWrapper.setOpaque(false);
        kananWrapper.setPreferredSize(new Dimension(430, 0));
        kananWrapper.add(buatPanelPilihan(), BorderLayout.CENTER);
        konten.add(kananWrapper, BorderLayout.EAST);
        return konten;
    }

    private JPanel buatPanelBunga() {
        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setOpaque(false);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel judul = TemaBloom.buatLabel("1. Pilih Bunga", TemaBloom.FONT_SECTION,
                TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = TemaBloom.buatLabel(
                "Tentukan jumlah tangkai setiap bunga. Isi 0 bila tidak dipilih; bunga berstok 0 tidak dapat dipilih.",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        kiri.add(header, BorderLayout.NORTH);

        JPanel daftar = new PanelScrollable();
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        daftar.setBackground(TemaBloom.BG_BLUSH);
        daftar.setBorder(new EmptyBorder(2, 0, 2, 6));
        for (Bunga bunga : daftarBunga) {
            daftar.add(buatBarisBunga(bunga));
            daftar.add(Box.createVerticalStrut(10));
        }

        if (daftarBunga.isEmpty()) {
            JLabel kosong = TemaBloom.buatLabel("Data bunga belum tersedia di database.",
                    TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
            daftar.add(kosong);
        }

        JScrollPane scroll = new JScrollPane(daftar);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaBloom.BG_BLUSH);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kiri.add(scroll, BorderLayout.CENTER);
        return kiri;
    }

    private JPanel buatBarisBunga(Bunga bunga) {
        PanelBulat baris = new PanelBulat(16, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        baris.setLayout(new BorderLayout(12, 0));
        baris.setBorder(new EmptyBorder(8, 10, 8, 12));
        baris.setPreferredSize(new Dimension(640, 80));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        baris.setAlignmentX(LEFT_ALIGNMENT);

        PanelGambar foto = new PanelGambar(FotoProduk.fotoBunga(bunga), 12, bunga.getTipeBunga());
        foto.setPreferredSize(new Dimension(62, 62));
        baris.add(foto, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel nama = TemaBloom.buatLabel(bunga.getTipeBunga() + " " + bunga.getWarnaBunga(),
                new Font("Georgia", Font.BOLD, 14), TemaBloom.ROSE_DEEP);
        nama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel detail = TemaBloom.buatLabel(
                TemaBloom.formatRupiah(bunga.hitungHarga()) + " / tangkai   |   Stok: " + bunga.cekStok(),
                TemaBloom.FONT_SMALL, bunga.cekStok() > 0 ? TemaBloom.TEXT_MUTED : TemaBloom.RED_FG);
        detail.setAlignmentX(LEFT_ALIGNMENT);
        info.add(Box.createVerticalGlue());
        info.add(nama);
        info.add(Box.createVerticalStrut(3));
        info.add(detail);
        info.add(Box.createVerticalGlue());
        baris.add(info, BorderLayout.CENTER);

        if (bunga.cekStok() > 0) {
            JPanel kendali = new JPanel();
            kendali.setLayout(new BoxLayout(kendali, BoxLayout.Y_AXIS));
            kendali.setOpaque(false);
            JLabel labelJumlah = TemaBloom.buatLabel("Jumlah", TemaBloom.FONT_SMALL,
                    TemaBloom.TEXT_MUTED);
            labelJumlah.setAlignmentX(CENTER_ALIGNMENT);
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, bunga.cekStok(), 1));
            spinner.setFont(TemaBloom.FONT_BODY);
            spinner.setPreferredSize(new Dimension(68, 30));
            spinner.setMaximumSize(new Dimension(68, 30));
            spinner.setAlignmentX(CENTER_ALIGNMENT);
            spinner.addChangeListener(e -> hitungUlang());
            spinnerBunga.put(bunga.getIdBunga(), spinner);
            kendali.add(Box.createVerticalGlue());
            kendali.add(labelJumlah);
            kendali.add(Box.createVerticalStrut(3));
            kendali.add(spinner);
            kendali.add(Box.createVerticalGlue());
            baris.add(kendali, BorderLayout.EAST);
        } else {
            JPanel kendali = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 20));
            kendali.setOpaque(false);
            kendali.add(buatPill("HABIS", TemaBloom.RED_BG, TemaBloom.RED_FG));
            baris.add(kendali, BorderLayout.EAST);
        }
        return baris;
    }

    private JPanel buatPanelPilihan() {
        PanelBulat panel = new PanelBulat(22, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel judul = TemaBloom.buatLabel("2. Lengkapi Buket", TemaBloom.FONT_SECTION,
                TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = TemaBloom.buatLabel("Total harga diperbarui otomatis dari pilihanmu.",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(judul);
        panel.add(Box.createVerticalStrut(4));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(12));

        comboUkuran = new JComboBox<>(new String[]{"Kecil", "Sedang", "Besar"});
        aturCombo(comboUkuran);
        tambahOpsi(panel, "Ukuran Buket", comboUkuran);

        comboPembungkus = new JComboBox<>();
        for (Pembungkus pembungkus : daftarPembungkus) {
            if (pembungkus.cekStok() > 0) {
                comboPembungkus.addItem(pembungkus);
            }
        }
        comboPembungkus.setRenderer(new RendererPembungkus());
        aturCombo(comboPembungkus);
        comboPembungkus.setEnabled(comboPembungkus.getItemCount() > 0);
        tambahOpsi(panel, "Wrapping / Pembungkus", comboPembungkus);

        comboWarna = new JComboBox<>();
        for (WarnaPembungkus warna : daftarWarna) {
            comboWarna.addItem(warna);
        }
        comboWarna.setRenderer(new RendererWarna());
        aturCombo(comboWarna);
        comboWarna.setEnabled(comboWarna.getItemCount() > 0);
        tambahOpsi(panel, "Warna Wrapping", comboWarna);

        comboKartu = new JComboBox<>();
        for (Aksesoris aksesoris : daftarKartu) {
            if (aksesoris.cekStok() > 0) {
                comboKartu.addItem(aksesoris);
            }
        }
        comboKartu.setRenderer(new RendererAksesoris());
        aturCombo(comboKartu);
        comboKartu.setEnabled(comboKartu.getItemCount() > 0);
        tambahOpsi(panel, "Kartu Ucapan", comboKartu);

        JLabel labelPesan = TemaBloom.buatLabel("Pesan pada Kartu Ucapan", TemaBloom.FONT_BOLD_SM,
                TemaBloom.TEXT_BODY);
        labelPesan.setAlignmentX(LEFT_ALIGNMENT);
        areaPesan = new JTextArea(3, 20);
        areaPesan.setLineWrap(true);
        areaPesan.setWrapStyleWord(true);
        areaPesan.setFont(TemaBloom.FONT_BODY);
        areaPesan.setForeground(TemaBloom.TEXT_BODY);
        areaPesan.setBackground(TemaBloom.INPUT_BG);
        areaPesan.setBorder(new EmptyBorder(6, 8, 6, 8));
        areaPesan.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                buketCustom.setCatatan(areaPesan.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                buketCustom.setCatatan(areaPesan.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                buketCustom.setCatatan(areaPesan.getText());
            }
        });
        JScrollPane scrollPesan = new JScrollPane(areaPesan);
        scrollPesan.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        scrollPesan.setAlignmentX(LEFT_ALIGNMENT);
        scrollPesan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        scrollPesan.setPreferredSize(new Dimension(380, 76));
        panel.add(labelPesan);
        panel.add(Box.createVerticalStrut(5));
        panel.add(scrollPesan);
        panel.add(Box.createVerticalStrut(12));

        labelSubtotalBunga = new JLabel(TemaBloom.formatRupiah(0));
        labelBiayaPembungkus = new JLabel(TemaBloom.formatRupiah(0));
        labelBiayaKartu = new JLabel(TemaBloom.formatRupiah(0));
        labelTotal = new JLabel(TemaBloom.formatRupiah(0));

        PanelBulat ringkasan = new PanelBulat(16, TemaBloom.INPUT_BG, TemaBloom.PINK_BORDER);
        ringkasan.setLayout(new BoxLayout(ringkasan, BoxLayout.Y_AXIS));
        ringkasan.setBorder(new EmptyBorder(12, 14, 12, 14));
        ringkasan.setAlignmentX(LEFT_ALIGNMENT);
        ringkasan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        ringkasan.add(buatBarisRingkasan("Subtotal bunga", labelSubtotalBunga, false));
        ringkasan.add(Box.createVerticalStrut(4));
        ringkasan.add(buatBarisRingkasan("Biaya pembungkus", labelBiayaPembungkus, false));
        ringkasan.add(Box.createVerticalStrut(4));
        ringkasan.add(buatBarisRingkasan("Biaya kartu ucapan", labelBiayaKartu, false));
        ringkasan.add(Box.createVerticalStrut(7));
        JPanel garis = new JPanel();
        garis.setBackground(TemaBloom.PINK_BORDER);
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        garis.setPreferredSize(new Dimension(10, 1));
        garis.setAlignmentX(LEFT_ALIGNMENT);
        ringkasan.add(garis);
        ringkasan.add(Box.createVerticalStrut(7));
        ringkasan.add(buatBarisRingkasan("Total Harga", labelTotal, true));
        panel.add(ringkasan);
        panel.add(Box.createVerticalStrut(12));

        panel.add(Box.createVerticalGlue());

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombolPanel.setOpaque(false);
        tombolPanel.setAlignmentX(LEFT_ALIGNMENT);
        TombolBulat tombolReset = new TombolBulat("Reset", TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 20);
        tombolReset.addActionListener(e -> resetPilihan());
        TombolBulat tombolTambah = new TombolBulat("Tambah ke Keranjang", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 20);
        tombolTambah.addActionListener(e -> tambahKeKeranjang());
        tombolPanel.add(tombolReset);
        tombolPanel.add(tombolTambah);
        panel.add(tombolPanel);

        comboUkuran.addActionListener(e -> hitungUlang());
        comboPembungkus.addActionListener(e -> hitungUlang());
        comboWarna.addActionListener(e -> hitungUlang());
        comboKartu.addActionListener(e -> hitungUlang());
        return panel;
    }

    private void aturCombo(JComboBox<?> combo) {
        combo.setFont(TemaBloom.FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TemaBloom.TEXT_BODY);
        combo.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        combo.setPreferredSize(new Dimension(380, 34));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        combo.setAlignmentX(LEFT_ALIGNMENT);
    }

    private void tambahOpsi(JPanel panel, String label, JComponent komponen) {
        JLabel lbl = TemaBloom.buatLabel(label, TemaBloom.FONT_BOLD_SM, TemaBloom.TEXT_BODY);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        komponen.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(komponen);
        panel.add(Box.createVerticalStrut(9));
    }

    private JPanel buatBarisRingkasan(String label, JLabel nilai, boolean total) {
        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setOpaque(false);
        JLabel kiri = TemaBloom.buatLabel(label,
                total ? new Font("SansSerif", Font.BOLD, 13) : TemaBloom.FONT_SMALL,
                total ? TemaBloom.ROSE_DEEP : TemaBloom.TEXT_BODY);
        nilai.setFont(total ? new Font("SansSerif", Font.BOLD, 17) : TemaBloom.FONT_BOLD_SM);
        nilai.setForeground(total ? TemaBloom.ROSE_DEEP : TemaBloom.ROSE_PRIMARY);
        nilai.setHorizontalAlignment(SwingConstants.RIGHT);
        baris.add(kiri, BorderLayout.WEST);
        baris.add(nilai, BorderLayout.EAST);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, total ? 28 : 20));
        baris.setAlignmentX(LEFT_ALIGNMENT);
        return baris;
    }

    private void hitungUlang() {
        if (labelTotal == null || comboUkuran == null || comboPembungkus == null
                || comboKartu == null || areaPesan == null) {
            return;
        }

        buketCustom.kosongkanPilihanBunga();
        double subtotalBunga = 0;
        for (Map.Entry<Integer, JSpinner> entry : spinnerBunga.entrySet()) {
            int jumlah = (Integer) entry.getValue().getValue();
            Bunga bunga = petaBunga.get(entry.getKey());
            if (bunga != null && jumlah > 0) {
                buketCustom.pilihBunga(bunga, jumlah);
                subtotalBunga += bunga.hitungHarga() * jumlah;
            }
        }

        Pembungkus pembungkus = comboPembungkus.getSelectedItem() instanceof Pembungkus
                ? (Pembungkus) comboPembungkus.getSelectedItem() : null;
        if (pembungkus != null && pembungkus.cekStok() > 0) {
            buketCustom.pilihPembungkus(pembungkus);
        }

        Aksesoris kartu = comboKartu.getSelectedItem() instanceof Aksesoris
                ? (Aksesoris) comboKartu.getSelectedItem() : null;
        if (kartu != null && kartu.cekStok() > 0) {
            buketCustom.pilihAksesoris(kartu);
        }

        WarnaPembungkus warna = comboWarna != null
                && comboWarna.getSelectedItem() instanceof WarnaPembungkus
                ? (WarnaPembungkus) comboWarna.getSelectedItem() : null;
        buketCustom.setWarnaPembungkus(warna);

        String ukuran = comboUkuran.getSelectedItem() == null
                ? "Sedang" : comboUkuran.getSelectedItem().toString();
        buketCustom.setUkuran(ukuran);
        buketCustom.setNamaBuket("Custom Bouquet " + ukuran);
        buketCustom.setCatatan(areaPesan.getText() == null ? "" : areaPesan.getText().trim());

        double total = buketCustom.hitungHarga();
        double biayaPembungkus = pembungkus == null ? 0 : pembungkus.getHarga();
        double biayaKartu = kartu == null ? 0 : kartu.hitungHarga();

        labelSubtotalBunga.setText(TemaBloom.formatRupiah(subtotalBunga));
        labelBiayaPembungkus.setText(TemaBloom.formatRupiah(biayaPembungkus));
        labelBiayaKartu.setText(TemaBloom.formatRupiah(biayaKartu));
        labelTotal.setText(TemaBloom.formatRupiah(total));
    }

    private void tambahKeKeranjang() {
        if (!SesiLogin.wajibLogin(this, null, "memesan custom bouquet")) {
            return;
        }
        hitungUlang();
        if (buketCustom.getDetailBunga().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu bunga dan jumlahnya terlebih dahulu.",
                    "Custom Bouquet", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ItemKeranjang item = ItemKeranjang.dariBuketCustom(buketCustom);
            SesiKeranjang.get().tambahItem(item);
            JOptionPane.showMessageDialog(this,
                    buketCustom.getNamaBuket() + " berhasil ditambahkan ke keranjang.\nTotal: "
                            + TemaBloom.formatRupiah(buketCustom.getTotalHarga()),
                    "Keranjang", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Custom Bouquet", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resetPilihan() {
        for (JSpinner spinner : spinnerBunga.values()) {
            spinner.setValue(0);
        }
        if (comboUkuran.getItemCount() > 0) {
            comboUkuran.setSelectedIndex(0);
        }
        if (comboPembungkus.getItemCount() > 0) {
            comboPembungkus.setSelectedIndex(0);
        }
        if (comboWarna.getItemCount() > 0) {
            comboWarna.setSelectedIndex(0);
        }
        if (comboKartu.getItemCount() > 0) {
            comboKartu.setSelectedIndex(0);
        }
        areaPesan.setText("");
        hitungUlang();
    }

    private JLabel buatPill(String teks, Color bg, Color fg) {
        JLabel label = new JLabel(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(fg);
        label.setOpaque(false);
        label.setBorder(new EmptyBorder(6, 12, 6, 12));
        return label;
    }

    private void tampilkanError(String detail) {
        JPanel konten = new JPanel(new BorderLayout());
        konten.setBackground(TemaBloom.BG_BLUSH);
        konten.setBorder(new EmptyBorder(40, 40, 40, 40));

        PanelBulat kartu = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(34, 40, 34, 40));

        JLabel judul = TemaBloom.buatLabel("Custom Bouquet belum dapat dimuat",
                TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel pesan = TemaBloom.buatLabel(
                "Pastikan MySQL/XAMPP berjalan dan tabel bunga, pembungkus, aksesoris tersedia. Detail: "
                        + detail, TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        pesan.setHorizontalAlignment(SwingConstants.CENTER);
        pesan.setAlignmentX(CENTER_ALIGNMENT);

        TombolBulat coba = new TombolBulat("Coba Lagi", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 20);
        coba.setAlignmentX(CENTER_ALIGNMENT);
        coba.addActionListener(e -> {
            new CustomBouquetFrame().setVisible(true);
            dispose();
        });

        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(pesan);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(coba);

        JPanel pembungkus = new JPanel(new java.awt.GridBagLayout());
        pembungkus.setOpaque(false);
        pembungkus.add(kartu);
        konten.add(pembungkus, BorderLayout.CENTER);
        add(konten, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private static class RendererPembungkus extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            if (value instanceof Pembungkus pembungkus) {
                label.setText(pembungkus.getJenisPembungkus()
                        + " - " + TemaBloom.formatRupiah(pembungkus.getHarga()));
            } else {
                label.setText("Tidak ada pembungkus tersedia");
            }
            label.setFont(TemaBloom.FONT_BODY);
            return label;
        }
    }

    private static class RendererAksesoris extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            if (value instanceof Aksesoris aksesoris) {
                label.setText(aksesoris.getNamaAksesoris()
                        + " - " + TemaBloom.formatRupiah(aksesoris.hitungHarga()));
            } else {
                label.setText("Tidak ada kartu ucapan tersedia");
            }
            label.setFont(TemaBloom.FONT_BODY);
            return label;
        }
    }

    private static class RendererWarna extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            if (value instanceof WarnaPembungkus warna) {
                label.setText(warna.getNamaWarna());
                label.setIcon(new IkonWarna(TemaBloom.parseWarnaHex(
                        warna.getKodeWarna(), TemaBloom.PINK_TINT)));
                label.setIconTextGap(8);
            } else {
                label.setText("Tidak ada warna tersedia");
                label.setIcon(null);
            }
            label.setFont(TemaBloom.FONT_BODY);
            return label;
        }
    }

    private static class IkonWarna implements Icon {

        private final Color warna;

        IkonWarna(Color warna) {
            this.warna = warna;
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillRoundRect(x, y, 14, 14, 6, 6);
            g2.setColor(TemaBloom.PINK_BORDER);
            g2.drawRoundRect(x, y, 13, 13, 6, 6);
            g2.dispose();
        }
    }
}
