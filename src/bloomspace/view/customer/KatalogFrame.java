package bloomspace.view.customer;

import bloomspace.dao.BuketJadiDAO;
import bloomspace.model.BuketJadi;
import bloomspace.util.FotoProduk;
import bloomspace.view.component.BilahNavigasi;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.PanelGambar;
import bloomspace.view.component.PanelScrollable;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman katalog buket untuk customer.
 * Menampilkan daftar buket siap pilih dari tabel buket_jadi beserta foto,
 * komposisi, harga, dan status stok, serta pencarian dan tombol ke halaman detail.
 */
public class KatalogFrame extends JFrame {

    private final List<BuketJadi> semuaBuket = new ArrayList<>();
    private final JPanel panelGrid = new PanelScrollable();
    private final JLabel labelStatus = new JLabel("Memuat katalog...");
    private final JTextField fieldCari = TemaBloom.buatTextField("Cari nama buket...");

    public KatalogFrame() {
        setTitle("BloomSpace - Katalog Buket");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1180, 820);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "katalog"), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);
        muatKatalog();
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(0, 16));
        konten.setBackground(TemaBloom.BG_BLUSH);
        konten.setBorder(new EmptyBorder(22, 36, 22, 36));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel judulPanel = new JPanel();
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));
        judulPanel.setOpaque(false);
        JLabel judul = TemaBloom.buatLabel("Katalog Buket", TemaBloom.FONT_HEADING, TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = TemaBloom.buatLabel(
                "Pilih rangkaian buket siap kirim yang sudah dirangkai segar untukmu.",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        judulPanel.add(judul);
        judulPanel.add(Box.createVerticalStrut(4));
        judulPanel.add(sub);
        header.add(judulPanel, BorderLayout.WEST);

        TombolBulat tombolCustom = new TombolBulat("Rangkai Buket Custom", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 20);
        tombolCustom.addActionListener(e -> {
            new CustomBouquetFrame().setVisible(true);
            dispose();
        });
        JPanel kananHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        kananHeader.setOpaque(false);
        kananHeader.add(tombolCustom);
        header.add(kananHeader, BorderLayout.EAST);
        konten.add(header, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cariPanel.setOpaque(false);
        JLabel labelCari = TemaBloom.buatLabel("Cari buket:", TemaBloom.FONT_BOLD_SM, TemaBloom.TEXT_BODY);
        fieldCari.setPreferredSize(new Dimension(290, 34));
        fieldCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterDanTampilkan();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterDanTampilkan();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterDanTampilkan();
            }
        });
        TombolBulat tombolMuat = new TombolBulat("Muat Ulang", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 18);
        tombolMuat.setFont(TemaBloom.FONT_BOLD_SM);
        tombolMuat.addActionListener(e -> muatKatalog());
        cariPanel.add(labelCari);
        cariPanel.add(fieldCari);
        cariPanel.add(tombolMuat);
        toolbar.add(cariPanel, BorderLayout.WEST);

        labelStatus.setFont(TemaBloom.FONT_SMALL);
        labelStatus.setForeground(TemaBloom.TEXT_MUTED);
        labelStatus.setHorizontalAlignment(SwingConstants.RIGHT);
        toolbar.add(labelStatus, BorderLayout.EAST);

        panelGrid.setBackground(TemaBloom.BG_BLUSH);
        panelGrid.setBorder(new EmptyBorder(4, 0, 12, 0));
        JScrollPane scroll = new JScrollPane(panelGrid);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaBloom.BG_BLUSH);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.add(toolbar, BorderLayout.NORTH);
        isi.add(scroll, BorderLayout.CENTER);
        konten.add(isi, BorderLayout.CENTER);
        return konten;
    }

    private void muatKatalog() {
        labelStatus.setForeground(TemaBloom.TEXT_MUTED);
        labelStatus.setText("Memuat katalog...");
        try {
            List<BuketJadi> hasil = new BuketJadiDAO().findAll();
            semuaBuket.clear();
            semuaBuket.addAll(hasil);
            filterDanTampilkan();
        } catch (SQLException e) {
            semuaBuket.clear();
            tampilkanPesanError(e.getMessage());
        }
    }

    private void filterDanTampilkan() {
        panelGrid.removeAll();
        String kataKunci = fieldCari.getText() == null ? "" : fieldCari.getText().trim().toLowerCase();
        List<BuketJadi> hasil = new ArrayList<>();
        for (BuketJadi buket : semuaBuket) {
            String nama = buket.getNamaBuket() == null ? "" : buket.getNamaBuket().toLowerCase();
            String deskripsi = buket.getDeskripsi() == null ? "" : buket.getDeskripsi().toLowerCase();
            if (kataKunci.isEmpty() || nama.contains(kataKunci) || deskripsi.contains(kataKunci)) {
                hasil.add(buket);
            }
        }

        if (hasil.isEmpty()) {
            panelGrid.setLayout(new GridLayout(0, 1, 0, 0));
            String pesan = semuaBuket.isEmpty()
                    ? "Belum ada buket yang tersedia di katalog."
                    : "Tidak ada buket yang cocok dengan pencarian \"" + fieldCari.getText().trim() + "\".";
            panelGrid.add(buatPesanKosong(pesan));
            labelStatus.setText("Menampilkan 0 buket");
        } else {
            panelGrid.setLayout(new GridLayout(0, 3, 20, 20));
            for (BuketJadi buket : hasil) {
                panelGrid.add(buatKartuBuket(buket));
            }
            labelStatus.setText("Menampilkan " + hasil.size() + " dari " + semuaBuket.size() + " buket");
        }
        panelGrid.revalidate();
        panelGrid.repaint();
    }

    private PanelBulat buatPesanKosong(String pesan) {
        PanelBulat panel = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(40, 30, 40, 30));
        JLabel label = TemaBloom.buatLabel(pesan, TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void tampilkanPesanError(String detail) {
        panelGrid.removeAll();
        panelGrid.setLayout(new GridLayout(0, 1, 0, 0));

        PanelBulat panel = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(36, 40, 36, 40));

        JLabel judul = TemaBloom.buatLabel("Katalog belum dapat dimuat", TemaBloom.FONT_SECTION,
                TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel pesan = TemaBloom.buatLabel(
                "Pastikan MySQL/XAMPP sudah berjalan dan database bloomspace tersedia. Detail: " + detail,
                TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        pesan.setAlignmentX(CENTER_ALIGNMENT);
        TombolBulat coba = new TombolBulat("Coba Lagi", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, 20);
        coba.setAlignmentX(CENTER_ALIGNMENT);
        coba.addActionListener(e -> muatKatalog());

        panel.add(judul);
        panel.add(Box.createVerticalStrut(8));
        panel.add(pesan);
        panel.add(Box.createVerticalStrut(18));
        panel.add(coba);
        panelGrid.add(panel);
        labelStatus.setForeground(TemaBloom.RED_FG);
        labelStatus.setText("Gagal memuat data dari database.");
        panelGrid.revalidate();
        panelGrid.repaint();
    }

    private JPanel buatKartuBuket(BuketJadi buket) {
        PanelBulat kartu = new PanelBulat(22, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.setBorder(new EmptyBorder(12, 12, 14, 12));
        kartu.setPreferredSize(new Dimension(330, 392));

        PanelGambar foto = new PanelGambar(FotoProduk.fotoBuket(buket), 16, buket.getNamaBuket());
        foto.setPreferredSize(new Dimension(306, 170));
        kartu.add(foto, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 4, 0, 4));

        JPanel statusRow = new JPanel(new BorderLayout());
        statusRow.setOpaque(false);
        boolean tersedia = buket.cekStok() > 0;
        statusRow.add(buatBadge(tersedia ? "TERSEDIA" : "HABIS",
                tersedia ? TemaBloom.PINK_TINT : TemaBloom.RED_BG,
                tersedia ? TemaBloom.ROSE_DEEP : TemaBloom.RED_FG), BorderLayout.WEST);
        JLabel stok = TemaBloom.buatLabel("Stok: " + buket.cekStok(), TemaBloom.FONT_SMALL,
                tersedia ? TemaBloom.TEXT_MUTED : TemaBloom.RED_FG);
        statusRow.add(stok, BorderLayout.EAST);
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        statusRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nama = TemaBloom.buatLabel(buket.getNamaBuket(), TemaBloom.FONT_CARD_TITLE,
                TemaBloom.ROSE_DEEP);
        nama.setAlignmentX(LEFT_ALIGNMENT);

        JLabel komposisi = TemaBloom.buatLabel(
                "<html><div style='width:255px; line-height:1.35;'>"
                        + TemaBloom.escapeHtml(buket.getDeskripsi()) + "</div></html>",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_BODY);
        komposisi.setAlignmentX(LEFT_ALIGNMENT);
        komposisi.setToolTipText(buket.getDeskripsi());

        body.add(statusRow);
        body.add(Box.createVerticalStrut(7));
        body.add(nama);
        body.add(Box.createVerticalStrut(4));
        body.add(komposisi);
        body.add(Box.createVerticalGlue());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel harga = TemaBloom.buatLabel(TemaBloom.formatRupiah(buket.getHarga()),
                new Font("SansSerif", Font.BOLD, 14), TemaBloom.ROSE_DEEP);
        footer.add(harga, BorderLayout.WEST);

        TombolBulat tombolDetail = new TombolBulat("Lihat Detail", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 18);
        tombolDetail.setFont(TemaBloom.FONT_BOLD_SM);
        tombolDetail.setPreferredSize(new Dimension(100, 32));
        tombolDetail.addActionListener(e -> {
            new DetailProdukFrame(buket.getIdBuket()).setVisible(true);
            dispose();
        });
        footer.add(tombolDetail, BorderLayout.EAST);

        body.add(Box.createVerticalStrut(10));
        body.add(footer);
        kartu.add(body, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatBadge(String teks, Color bg, Color fg) {
        PanelBulat badge = new PanelBulat(16, bg, null);
        badge.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(fg);
        badge.add(label);
        return badge;
    }
}
