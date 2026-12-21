package bloomspace.view.customer;

import bloomspace.dao.BuketJadiDAO;
import bloomspace.model.BuketJadi;
import bloomspace.model.ItemKeranjang;
import bloomspace.util.FotoProduk;
import bloomspace.util.SesiKeranjang;
import bloomspace.util.SesiLogin;
import bloomspace.view.component.BilahNavigasi;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.PanelGambar;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/**
 * Halaman detail satu produk buket siap pilih.
 * Menampilkan foto, komposisi dari kolom deskripsi, harga, dan stok
 * yang diambil dari database berdasarkan id buket yang dipilih.
 */
public class DetailProdukFrame extends JFrame {

    private final int idBuket;

    public DetailProdukFrame(int idBuket) {
        this.idBuket = idBuket;
        setTitle("BloomSpace - Detail Buket");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1140, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "katalog"), BorderLayout.NORTH);
        muatDetail();
    }

    private void muatDetail() {
        try {
            BuketJadi buket = new BuketJadiDAO().findById(idBuket);
            if (buket == null) {
                tampilkanError("Buket tidak ditemukan di katalog.");
                return;
            }
            buket.tampilkanDetail();
            add(buatKonten(buket), BorderLayout.CENTER);
            revalidate();
            repaint();
        } catch (SQLException e) {
            tampilkanError("Gagal memuat detail buket dari database: " + e.getMessage());
        }
    }

    private JPanel buatKonten(BuketJadi buket) {
        JPanel konten = new JPanel(new GridBagLayout());
        konten.setBackground(TemaBloom.BG_BLUSH);
        konten.setBorder(new EmptyBorder(24, 36, 24, 36));

        PanelBulat kartu = new PanelBulat(24, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        kartu.setLayout(new BorderLayout(28, 0));
        kartu.setBorder(new EmptyBorder(22, 22, 22, 28));
        kartu.setPreferredSize(new Dimension(1040, 560));

        PanelGambar foto = new PanelGambar(FotoProduk.fotoBuket(buket), 20, buket.getNamaBuket());
        foto.setPreferredSize(new Dimension(430, 500));
        kartu.add(foto, BorderLayout.WEST);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JLabel kategori = buatPill("BUKET SIAP PILIH", TemaBloom.PINK_TINT, TemaBloom.ROSE_DEEP);
        kategori.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nama = new JLabel("<html><div style='width:470px;'>"
                + TemaBloom.escapeHtml(buket.getNamaBuket()) + "</div></html>");
        nama.setFont(TemaBloom.FONT_HEADING);
        nama.setForeground(TemaBloom.ROSE_DEEP);
        nama.setAlignmentX(LEFT_ALIGNMENT);

        JLabel harga = TemaBloom.buatLabel(TemaBloom.formatRupiah(buket.getHarga()),
                new Font("SansSerif", Font.BOLD, 25), TemaBloom.ROSE_PRIMARY);
        harga.setAlignmentX(LEFT_ALIGNMENT);

        boolean tersedia = buket.cekStok() > 0;
        JLabel stok = buatPill(
                tersedia ? "Stok tersedia: " + buket.cekStok() : "Stok habis",
                tersedia ? TemaBloom.GREEN_BG : TemaBloom.RED_BG,
                tersedia ? TemaBloom.GREEN_FG : TemaBloom.RED_FG);
        stok.setAlignmentX(LEFT_ALIGNMENT);

        JPanel garis = new JPanel();
        garis.setBackground(TemaBloom.PINK_BORDER);
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        garis.setPreferredSize(new Dimension(10, 1));
        garis.setAlignmentX(LEFT_ALIGNMENT);

        JLabel labelKomposisi = TemaBloom.buatLabel("Komposisi", TemaBloom.FONT_SECTION,
                TemaBloom.ROSE_DEEP);
        labelKomposisi.setAlignmentX(LEFT_ALIGNMENT);

        String deskripsi = buket.getDeskripsi() == null || buket.getDeskripsi().isBlank()
                ? "-" : buket.getDeskripsi();
        JLabel isiKomposisi = new JLabel("<html><div style='width:470px; line-height:1.55;'>"
                + TemaBloom.escapeHtml(deskripsi) + "</div></html>");
        isiKomposisi.setFont(TemaBloom.FONT_BODY);
        isiKomposisi.setForeground(TemaBloom.TEXT_BODY);
        isiKomposisi.setAlignmentX(LEFT_ALIGNMENT);

        JLabel catatan = TemaBloom.buatLabel(
                "Harga dan stok ditampilkan langsung dari database MySQL BloomSpace.",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        catatan.setAlignmentX(LEFT_ALIGNMENT);

        JPanel tombolPanel = new JPanel();
        tombolPanel.setLayout(new BoxLayout(tombolPanel, BoxLayout.Y_AXIS));
        tombolPanel.setOpaque(false);
        tombolPanel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel barisAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barisAtas.setOpaque(false);
        barisAtas.setAlignmentX(LEFT_ALIGNMENT);
        Color warnaTambah = tersedia ? TemaBloom.ROSE_PRIMARY : new Color(200, 190, 193);
        Color warnaHoverTambah = tersedia ? TemaBloom.ROSE_HOVER : warnaTambah;
        TombolBulat tombolTambah = new TombolBulat(
                tersedia ? "Tambah ke Keranjang" : "Stok Habis",
                warnaTambah, warnaHoverTambah, Color.WHITE, 20);
        tombolTambah.setEnabled(tersedia);
        tombolTambah.addActionListener(e -> tambahKeKeranjang(buket));

        TombolBulat tombolCustom = new TombolBulat("Rangkai Versi Custom", TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 20);
        tombolCustom.addActionListener(e -> {
            new CustomBouquetFrame().setVisible(true);
            dispose();
        });
        barisAtas.add(tombolTambah);
        barisAtas.add(tombolCustom);

        JPanel barisBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barisBawah.setOpaque(false);
        barisBawah.setAlignmentX(LEFT_ALIGNMENT);
        TombolBulat tombolKatalog = new TombolBulat("Kembali ke Katalog", TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 20);
        tombolKatalog.addActionListener(e -> {
            new KatalogFrame().setVisible(true);
            dispose();
        });
        barisBawah.add(tombolKatalog);

        tombolPanel.add(barisAtas);
        tombolPanel.add(Box.createVerticalStrut(8));
        tombolPanel.add(barisBawah);

        body.add(kategori);
        body.add(Box.createVerticalStrut(12));
        body.add(nama);
        body.add(Box.createVerticalStrut(10));
        body.add(harga);
        body.add(Box.createVerticalStrut(10));
        body.add(stok);
        body.add(Box.createVerticalStrut(16));
        body.add(garis);
        body.add(Box.createVerticalStrut(16));
        body.add(labelKomposisi);
        body.add(Box.createVerticalStrut(8));
        body.add(isiKomposisi);
        body.add(Box.createVerticalStrut(14));
        body.add(catatan);
        body.add(Box.createVerticalGlue());
        body.add(Box.createVerticalStrut(16));
        body.add(tombolPanel);

        kartu.add(body, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        konten.add(kartu, gbc);
        return konten;
    }

    private void tambahKeKeranjang(BuketJadi buket) {
        if (!SesiLogin.wajibLogin(this, null, "memesan buket")) {
            return;
        }
        if (buket.cekStok() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok buket ini sedang habis.",
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int sudahDiKeranjang = SesiKeranjang.get().jumlahUntukBuketJadi(buket.getIdBuket());
        if (sudahDiKeranjang + 1 > buket.cekStok()) {
            JOptionPane.showMessageDialog(this,
                    "Stok " + buket.getNamaBuket() + " tidak mencukupi. Tersisa "
                            + buket.cekStok() + " buket.",
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ItemKeranjang item = ItemKeranjang.dariBuketJadi(buket, 1);
        item.setFotoPath(FotoProduk.fotoBuket(buket));
        SesiKeranjang.get().tambahItem(item);
        JOptionPane.showMessageDialog(this,
                buket.getNamaBuket() + " berhasil ditambahkan ke keranjang.",
                "Keranjang", JOptionPane.INFORMATION_MESSAGE);
    }

    private JLabel buatPill(String teks, Color bg, Color fg) {
        JLabel label = new JLabel(teks) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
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

    private void tampilkanError(String pesan) {
        JPanel konten = new JPanel(new GridBagLayout());
        konten.setBackground(TemaBloom.BG_BLUSH);

        PanelBulat kartu = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(34, 40, 34, 40));

        JLabel judul = TemaBloom.buatLabel("Detail buket tidak dapat ditampilkan",
                TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel pesanLabel = TemaBloom.buatLabel(pesan, TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        pesanLabel.setHorizontalAlignment(SwingConstants.CENTER);
        pesanLabel.setAlignmentX(CENTER_ALIGNMENT);

        TombolBulat tombolKembali = new TombolBulat("Kembali ke Katalog", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 20);
        tombolKembali.setAlignmentX(CENTER_ALIGNMENT);
        tombolKembali.addActionListener(e -> {
            new KatalogFrame().setVisible(true);
            dispose();
        });

        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(pesanLabel);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(tombolKembali);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        konten.add(kartu, gbc);
        add(konten, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
