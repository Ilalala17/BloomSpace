package bloomspace.view.customer;

import bloomspace.model.ItemKeranjang;
import bloomspace.model.Keranjang;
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman keranjang belanja customer.
 * Menampilkan daftar item buket jadi dan custom beserta jumlah, harga satuan,
 * subtotal, total belanja, serta tombol ubah jumlah, hapus, dan checkout.
 */
public class KeranjangFrame extends JFrame {

    private final Keranjang keranjang = SesiKeranjang.get();
    private final JPanel panelDaftar = new PanelScrollable();
    private final JLabel labelTotal = new JLabel();
    private final JLabel labelJumlah = new JLabel();
    private TombolBulat tombolCheckout;

    public KeranjangFrame() {
        setTitle("BloomSpace - Keranjang Belanja");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 780);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "keranjang"), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);
        muatUlang();
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(0, 14));
        konten.setBackground(TemaBloom.BG_BLUSH);
        konten.setBorder(new EmptyBorder(22, 36, 22, 36));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel judul = TemaBloom.buatLabel("Keranjang Belanja", TemaBloom.FONT_HEADING,
                TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = TemaBloom.buatLabel(
                "Periksa kembali buket pilihanmu, ubah jumlah, atau hapus item sebelum checkout.",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        konten.add(header, BorderLayout.NORTH);

        panelDaftar.setLayout(new BoxLayout(panelDaftar, BoxLayout.Y_AXIS));
        panelDaftar.setBackground(TemaBloom.BG_BLUSH);
        panelDaftar.setBorder(new EmptyBorder(2, 0, 2, 6));
        JScrollPane scroll = new JScrollPane(panelDaftar);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaBloom.BG_BLUSH);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        konten.add(scroll, BorderLayout.CENTER);

        PanelBulat footer = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        footer.setLayout(new BorderLayout(16, 0));
        footer.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel infoTotal = new JPanel();
        infoTotal.setLayout(new BoxLayout(infoTotal, BoxLayout.Y_AXIS));
        infoTotal.setOpaque(false);
        labelJumlah.setFont(TemaBloom.FONT_SMALL);
        labelJumlah.setForeground(TemaBloom.TEXT_MUTED);
        labelTotal.setFont(new Font("SansSerif", Font.BOLD, 22));
        labelTotal.setForeground(TemaBloom.ROSE_DEEP);
        infoTotal.add(labelJumlah);
        infoTotal.add(Box.createVerticalStrut(2));
        infoTotal.add(labelTotal);
        footer.add(infoTotal, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        aksi.setOpaque(false);
        TombolBulat tombolKosongkan = new TombolBulat("Kosongkan", TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 20);
        tombolKosongkan.addActionListener(e -> {
            if (keranjang.isEmpty()) {
                return;
            }
            int pilihan = JOptionPane.showConfirmDialog(this,
                    "Hapus semua item dari keranjang?", "Kosongkan Keranjang",
                    JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION) {
                keranjang.kosongkanKeranjang();
                muatUlang();
            }
        });
        tombolCheckout = new TombolBulat("Checkout", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 20);
        tombolCheckout.addActionListener(e -> {
            if (!SesiLogin.wajibLogin(this, null, "melakukan checkout")) {
                return;
            }
            if (!keranjang.isEmpty()) {
                new CheckoutFrame().setVisible(true);
                dispose();
            }
        });
        aksi.add(tombolKosongkan);
        aksi.add(tombolCheckout);
        footer.add(aksi, BorderLayout.EAST);
        konten.add(footer, BorderLayout.SOUTH);

        return konten;
    }

    private void muatUlang() {
        panelDaftar.removeAll();
        if (keranjang.isEmpty()) {
            panelDaftar.add(buatPanelKosong());
        } else {
            List<ItemKeranjang> items = new ArrayList<>(keranjang.getDaftarItem());
            for (ItemKeranjang item : items) {
                panelDaftar.add(buatBarisItem(item));
                panelDaftar.add(Box.createVerticalStrut(12));
            }
        }
        perbaruiTotal();
        panelDaftar.revalidate();
        panelDaftar.repaint();
    }

    private JPanel buatPanelKosong() {
        PanelBulat panel = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(44, 40, 44, 40));
        panel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul = TemaBloom.buatLabel("Keranjang masih kosong",
                new Font("Georgia", Font.BOLD, 20), TemaBloom.ROSE_DEEP);
        judul.setAlignmentX(CENTER_ALIGNMENT);
        JLabel pesan = TemaBloom.buatLabel(
                "Pilih buket siap kirim di katalog atau rangkai buket custom kesukaanmu.",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        pesan.setAlignmentX(CENTER_ALIGNMENT);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        tombol.setOpaque(false);
        tombol.setAlignmentX(CENTER_ALIGNMENT);
        TombolBulat keKatalog = new TombolBulat("Jelajahi Katalog", TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER, Color.WHITE, 20);
        keKatalog.addActionListener(e -> {
            new KatalogFrame().setVisible(true);
            dispose();
        });
        TombolBulat keCustom = new TombolBulat("Rangkai Custom", TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 20);
        keCustom.addActionListener(e -> {
            new CustomBouquetFrame().setVisible(true);
            dispose();
        });
        tombol.add(keKatalog);
        tombol.add(keCustom);

        panel.add(judul);
        panel.add(Box.createVerticalStrut(8));
        panel.add(pesan);
        panel.add(Box.createVerticalStrut(18));
        panel.add(tombol);
        return panel;
    }

    private JPanel buatBarisItem(ItemKeranjang item) {
        PanelBulat baris = new PanelBulat(18, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        baris.setLayout(new BorderLayout(14, 0));
        baris.setBorder(new EmptyBorder(10, 12, 10, 14));
        baris.setPreferredSize(new Dimension(960, 118));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        baris.setAlignmentX(LEFT_ALIGNMENT);

        PanelGambar foto = new PanelGambar(item.getFotoPath(), 12,
                item.isCustom() ? "Custom" : item.getNamaItem());
        foto.setPreferredSize(new Dimension(90, 90));
        baris.add(foto, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel jenis = TemaBloom.buatLabel(
                item.isCustom() ? "CUSTOM BOUQUET" : "BUKET SIAP PILIH",
                new Font("SansSerif", Font.BOLD, 10), TemaBloom.ROSE_PRIMARY);
        jenis.setAlignmentX(LEFT_ALIGNMENT);
        JLabel nama = TemaBloom.buatLabel(item.getNamaItem(),
                new Font("Georgia", Font.BOLD, 15), TemaBloom.ROSE_DEEP);
        nama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel harga = TemaBloom.buatLabel(
                TemaBloom.formatRupiah(item.getHargaSatuan()) + " / item",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        harga.setAlignmentX(LEFT_ALIGNMENT);
        info.add(jenis);
        info.add(Box.createVerticalStrut(2));
        info.add(nama);
        info.add(Box.createVerticalStrut(2));
        info.add(harga);

        String keterangan = item.getKeterangan() == null ? "" : item.getKeterangan();
        if (!keterangan.isBlank()) {
            JLabel ket = new JLabel("<html><div style='width:420px;'>"
                    + TemaBloom.escapeHtml(ringkasTeks(keterangan, 165)) + "</div></html>");
            ket.setFont(TemaBloom.FONT_SMALL);
            ket.setForeground(TemaBloom.TEXT_BODY);
            ket.setAlignmentX(LEFT_ALIGNMENT);
            ket.setToolTipText(keterangan);
            info.add(Box.createVerticalStrut(3));
            info.add(ket);
        }
        baris.add(info, BorderLayout.CENTER);

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setOpaque(false);
        kanan.setPreferredSize(new Dimension(185, 94));

        JLabel labelSubtotal = TemaBloom.buatLabel(TemaBloom.formatRupiah(item.getSubtotal()),
                new Font("SansSerif", Font.BOLD, 15), TemaBloom.ROSE_DEEP);
        labelSubtotal.setAlignmentX(RIGHT_ALIGNMENT);

        JPanel barisQty = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        barisQty.setOpaque(false);
        barisQty.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel labelQty = TemaBloom.buatLabel("Jumlah", TemaBloom.FONT_SMALL,
                TemaBloom.TEXT_MUTED);
        int maksimal = Math.max(1, item.getStokTersedia());
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(item.getJumlah(), 1, maksimal, 1));
        spinner.setFont(TemaBloom.FONT_BODY);
        spinner.setPreferredSize(new Dimension(64, 30));
        if (maksimal <= 1) {
            spinner.setEnabled(false);
        }
        spinner.addChangeListener(e -> {
            int jumlahBaru = (Integer) spinner.getValue();
            keranjang.ubahJumlah(item, jumlahBaru);
            labelSubtotal.setText(TemaBloom.formatRupiah(item.getSubtotal()));
            perbaruiTotal();
        });
        barisQty.add(labelQty);
        barisQty.add(spinner);

        JPanel barisHapus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barisHapus.setOpaque(false);
        barisHapus.setAlignmentX(RIGHT_ALIGNMENT);
        TombolBulat tombolHapus = new TombolBulat("Hapus", TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT, TemaBloom.RED_FG, TemaBloom.PINK_BORDER, 16);
        tombolHapus.setFont(TemaBloom.FONT_BOLD_SM);
        tombolHapus.addActionListener(e -> {
            keranjang.hapusItem(item);
            muatUlang();
        });
        barisHapus.add(tombolHapus);

        kanan.add(labelSubtotal);
        kanan.add(Box.createVerticalStrut(8));
        kanan.add(barisQty);
        kanan.add(Box.createVerticalStrut(6));
        kanan.add(barisHapus);
        baris.add(kanan, BorderLayout.EAST);
        return baris;
    }

    private void perbaruiTotal() {
        double subtotal = keranjang.hitungTotal();
        double potongan = 0;
        String infoPromo = "";
        bloomspace.model.Promo p = SesiLogin.getPromoDiklaim();
        if (p != null && !p.isHabis()) {
            potongan = p.hitungDiskon(subtotal);
            if (potongan > 0) {
                infoPromo = "  |  Promo " + p.getKodePromo() + ": - " + TemaBloom.formatRupiah(potongan);
            } else if (subtotal > 0 && subtotal < p.getMinPembelian()) {
                infoPromo = "  |  Min. beli " + TemaBloom.formatRupiah(p.getMinPembelian())
                        + " utk " + p.getKodePromo();
            }
        }
        double total = Math.max(0, subtotal - potongan);
        labelTotal.setText(TemaBloom.formatRupiah(total));
        labelJumlah.setText("Total " + keranjang.jumlahItem() + " item" + infoPromo);
        if (tombolCheckout != null) {
            tombolCheckout.setEnabled(!keranjang.isEmpty());
        }
    }

    private String ringkasTeks(String teks, int maksimal) {
        if (teks == null) {
            return "";
        }
        String bersih = teks.replaceAll("\\s+", " ").trim();
        if (bersih.length() <= maksimal) {
            return bersih;
        }
        return bersih.substring(0, maksimal) + "...";
    }
}
