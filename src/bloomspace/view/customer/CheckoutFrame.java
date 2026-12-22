
package bloomspace.view.customer;

import bloomspace.dao.PesananDAO;
import bloomspace.model.DetailPesanan;
import bloomspace.model.ItemKeranjang;
import bloomspace.model.Keranjang;
import bloomspace.model.MetodePembayaran;
import bloomspace.model.Pembayaran;
import bloomspace.model.Pesanan;
import bloomspace.model.Promo;
import bloomspace.model.StatusPesanan;
import bloomspace.model.User;
import bloomspace.util.SesiKeranjang;
import bloomspace.util.SesiLogin;
import bloomspace.view.component.BilahNavigasi;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CheckoutFrame extends JFrame {

    private final Keranjang keranjang = SesiKeranjang.get();

    private JTextField fieldNama;
    private JTextField fieldNoHp;
    private JTextArea areaAlamat;
    private JTextArea areaCatatan;

    private JComboBox<MetodePembayaran> comboPembayaran;
    private JComboBox<String> comboPengiriman;

    private JLabel labelSubtotal;
    private JLabel labelOngkir;
    private JLabel labelTotal;

    private TombolBulat tombolKonfirmasi;

    // Ongkir belum memiliki aturan tarif dari database.
    // Untuk sementara bernilai nol dan dapat disesuaikan nanti.
    private static final double ONGKIR_DIANTAR = 0;

    public CheckoutFrame() {
        setTitle("BloomSpace - Checkout");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 780);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);

        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "checkout"), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        perbaruiRingkasan();
    }

    private JPanel buatKonten() {
        JPanel utama = new JPanel(new BorderLayout(18, 0));
        utama.setBackground(TemaBloom.BG_BLUSH);
        utama.setBorder(new EmptyBorder(22, 36, 22, 36));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        JLabel judul = TemaBloom.buatLabel(
                "Checkout Pesanan",
                TemaBloom.FONT_HEADING,
                TemaBloom.ROSE_DEEP
        );
        JLabel subjudul = TemaBloom.buatLabel(
                "Lengkapi informasi berikut untuk menyelesaikan pesananmu.",
                TemaBloom.FONT_BODY,
                TemaBloom.TEXT_MUTED
        );

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(5));
        kiri.add(subjudul);
        kiri.add(Box.createVerticalStrut(18));

        kiri.add(buatFormPelanggan());
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(buatFormPengiriman());
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(buatFormPembayaran());

        JScrollPane scrollKiri = new JScrollPane(kiri);
        scrollKiri.setBorder(BorderFactory.createEmptyBorder());
        scrollKiri.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollKiri.getViewport().setBackground(TemaBloom.BG_BLUSH);
        scrollKiri.getVerticalScrollBar().setUnitIncrement(16);

        JPanel kanan = buatRingkasan();

        utama.add(scrollKiri, BorderLayout.CENTER);
        utama.add(kanan, BorderLayout.EAST);

        return utama;
    }

    private JPanel buatFormPelanggan() {
        PanelBulat panel = buatPanelForm();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(judulBagian("Informasi Pelanggan"));
        panel.add(Box.createVerticalStrut(14));

        panel.add(labelForm("Nama Lengkap"));
        fieldNama = TemaBloom.buatTextField("Masukkan nama lengkap");
        panel.add(fieldNama);

        panel.add(Box.createVerticalStrut(12));
        panel.add(labelForm("Nomor HP"));
        fieldNoHp = TemaBloom.buatTextField("Contoh: 081234567890");
        panel.add(fieldNoHp);

        return panel;
    }

    private JPanel buatFormPengiriman() {
        PanelBulat panel = buatPanelForm();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(judulBagian("Pengiriman Pesanan"));
        panel.add(Box.createVerticalStrut(14));

        panel.add(labelForm("Metode Pengiriman"));

        comboPengiriman = new JComboBox<>(
                new String[]{"Diantar", "Ambil Sendiri"}
        );
        comboPengiriman.setFont(TemaBloom.FONT_BODY);
        comboPengiriman.setBackground(TemaBloom.INPUT_BG);
        comboPengiriman.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        comboPengiriman.addActionListener(e -> {
            boolean diantar =
                    "Diantar".equals(comboPengiriman.getSelectedItem());

            areaAlamat.setEnabled(diantar);
            areaAlamat.setBackground(
                    diantar ? TemaBloom.INPUT_BG : TemaBloom.PINK_TINT
            );

            perbaruiRingkasan();
        });

        panel.add(comboPengiriman);
        panel.add(Box.createVerticalStrut(12));

        panel.add(labelForm("Alamat Pengiriman"));

        areaAlamat = new JTextArea(3, 20);
        areaAlamat.setFont(TemaBloom.FONT_BODY);
        areaAlamat.setLineWrap(true);
        areaAlamat.setWrapStyleWord(true);
        areaAlamat.setBackground(TemaBloom.INPUT_BG);
        areaAlamat.setForeground(TemaBloom.TEXT_BODY);
        areaAlamat.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollAlamat = new JScrollPane(areaAlamat);
        scrollAlamat.setBorder(
                BorderFactory.createLineBorder(
                        TemaBloom.PINK_BORDER, 1, true
                )
        );
        scrollAlamat.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 85)
        );

        panel.add(scrollAlamat);
        panel.add(Box.createVerticalStrut(12));

        panel.add(labelForm("Catatan Pesanan (Opsional)"));

        areaCatatan = new JTextArea(3, 20);
        areaCatatan.setFont(TemaBloom.FONT_BODY);
        areaCatatan.setLineWrap(true);
        areaCatatan.setWrapStyleWord(true);
        areaCatatan.setBackground(TemaBloom.INPUT_BG);
        areaCatatan.setForeground(TemaBloom.TEXT_BODY);
        areaCatatan.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollCatatan = new JScrollPane(areaCatatan);
        scrollCatatan.setBorder(
                BorderFactory.createLineBorder(
                        TemaBloom.PINK_BORDER, 1, true
                )
        );
        scrollCatatan.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 85)
        );

        panel.add(scrollCatatan);

        return panel;
    }

    private JPanel buatFormPembayaran() {
        PanelBulat panel = buatPanelForm();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(judulBagian("Metode Pembayaran"));
        panel.add(Box.createVerticalStrut(14));

        panel.add(labelForm("Pilih Metode Pembayaran"));

        comboPembayaran = new JComboBox<>(
                MetodePembayaran.values()
        );
        comboPembayaran.setFont(TemaBloom.FONT_BODY);
        comboPembayaran.setBackground(TemaBloom.INPUT_BG);
        comboPembayaran.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36)
        );

        panel.add(comboPembayaran);

        return panel;
    }

    private JPanel buatRingkasan() {
        PanelBulat panel = buatPanelForm();
        panel.setPreferredSize(new Dimension(315, 400));
        panel.setMaximumSize(new Dimension(315, Integer.MAX_VALUE));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(judulBagian("Ringkasan Pesanan"));
        panel.add(Box.createVerticalStrut(16));

        JPanel daftar = new JPanel();
        daftar.setOpaque(false);
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));

        for (ItemKeranjang item : keranjang.getDaftarItem()) {
            JLabel nama = TemaBloom.buatLabel(
                    item.getNamaItem(),
                    TemaBloom.FONT_BOLD_SM,
                    TemaBloom.TEXT_BODY
            );

            JLabel jumlah = TemaBloom.buatLabel(
                    item.getJumlah() + " x "
                            + TemaBloom.formatRupiah(item.getHargaSatuan()),
                    TemaBloom.FONT_SMALL,
                    TemaBloom.TEXT_MUTED
            );

            JLabel subtotalItem = TemaBloom.buatLabel(
                    TemaBloom.formatRupiah(item.getSubtotal()),
                    TemaBloom.FONT_BOLD_SM,
                    TemaBloom.ROSE_DEEP
            );

            nama.setAlignmentX(Component.LEFT_ALIGNMENT);
            jumlah.setAlignmentX(Component.LEFT_ALIGNMENT);
            subtotalItem.setAlignmentX(Component.LEFT_ALIGNMENT);

            daftar.add(nama);
            daftar.add(jumlah);
            daftar.add(subtotalItem);
            daftar.add(Box.createVerticalStrut(12));
        }

        JScrollPane scrollDaftar = new JScrollPane(daftar);
        scrollDaftar.setBorder(BorderFactory.createEmptyBorder());
        scrollDaftar.setPreferredSize(new Dimension(275, 250));
        scrollDaftar.setMaximumSize(new Dimension(275, 250));
        scrollDaftar.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        panel.add(scrollDaftar);
        panel.add(Box.createVerticalStrut(12));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(14));

        panel.add(Box.createVerticalStrut(10));
        JPanel promoRow = new JPanel(new BorderLayout(6, 0));
        promoRow.setOpaque(false);
        promoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        promoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JTextField inputKodePromo = TemaBloom.buatTextField("Kode promo (contoh: BLOOM20)");
        Promo promoSaatIni = SesiLogin.getPromoDiklaim();
        if (promoSaatIni != null) {
            inputKodePromo.setText(promoSaatIni.getKodePromo());
        }
        TombolBulat btnPakaiPromo = new TombolBulat("Pakai", TemaBloom.PINK_TINT,
                TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 14);
        btnPakaiPromo.setPreferredSize(new Dimension(72, 32));
        btnPakaiPromo.setFont(TemaBloom.FONT_BOLD_SM);
        btnPakaiPromo.addActionListener(e -> terapkanKodePromo(inputKodePromo.getText().trim()));
        promoRow.add(inputKodePromo, BorderLayout.CENTER);
        promoRow.add(btnPakaiPromo, BorderLayout.EAST);
        panel.add(labelForm("Kode Promo (opsional)"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(promoRow);
        panel.add(Box.createVerticalStrut(10));

        labelSubtotal = buatLabelRingkasan();
        labelOngkir = buatLabelRingkasan();
        JLabel labelPromo = buatLabelRingkasan();
        labelPromo.setName("labelPromo");
        labelPromo.setForeground(TemaBloom.GREEN_FG);
        labelTotal = TemaBloom.buatLabel(
                "",
                new Font("SansSerif", Font.BOLD, 21),
                TemaBloom.ROSE_DEEP
        );

        panel.add(barisRingkasan("Subtotal", labelSubtotal));
        panel.add(Box.createVerticalStrut(10));
        panel.add(barisRingkasan("Potongan Promo", labelPromo));
        panel.add(Box.createVerticalStrut(10));
        panel.add(barisRingkasan("Ongkir", labelOngkir));
        panel.add(Box.createVerticalStrut(12));
        panel.add(new JSeparator());
        panel.add(Box.createVerticalStrut(12));

        panel.add(TemaBloom.buatLabel(
                "Total Pembayaran",
                TemaBloom.FONT_BOLD_SM,
                TemaBloom.TEXT_MUTED
        ));
        panel.add(Box.createVerticalStrut(5));
        panel.add(labelTotal);

        panel.add(Box.createVerticalStrut(22));

        tombolKonfirmasi = new TombolBulat(
                "Konfirmasi Pesanan",
                TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_HOVER,
                Color.WHITE,
                20
        );
        tombolKonfirmasi.setFont(TemaBloom.FONT_BTN);
        tombolKonfirmasi.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolKonfirmasi.addActionListener(e -> konfirmasiPesanan());

        panel.add(tombolKonfirmasi);

        TombolBulat kembali = new TombolBulat(
                "Kembali ke Keranjang",
                TemaBloom.CARD_WHITE,
                TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP,
                TemaBloom.PINK_BORDER,
                20
        );
        kembali.setAlignmentX(Component.LEFT_ALIGNMENT);
        kembali.addActionListener(e -> {
            new KeranjangFrame().setVisible(true);
            dispose();
        });

        panel.add(Box.createVerticalStrut(9));
        panel.add(kembali);

        return panel;
    }

    private PanelBulat buatPanelForm() {
        PanelBulat panel = new PanelBulat(
                20,
                TemaBloom.CARD_WHITE,
                TemaBloom.PINK_BORDER
        );
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private JLabel judulBagian(String teks) {
        return TemaBloom.buatLabel(
                teks,
                TemaBloom.FONT_SECTION,
                TemaBloom.ROSE_DEEP
        );
    }

    private JLabel labelForm(String teks) {
        JLabel label = TemaBloom.buatLabel(
                teks,
                TemaBloom.FONT_BOLD_SM,
                TemaBloom.TEXT_BODY
        );
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel buatLabelRingkasan() {
        return TemaBloom.buatLabel(
                "",
                TemaBloom.FONT_BODY,
                TemaBloom.TEXT_BODY
        );
    }

    private JPanel barisRingkasan(String teks, JLabel nilai) {
        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);

        JLabel nama = TemaBloom.buatLabel(
                teks,
                TemaBloom.FONT_BODY,
                TemaBloom.TEXT_MUTED
        );

        baris.add(nama, BorderLayout.WEST);
        baris.add(nilai, BorderLayout.EAST);

        return baris;
    }

    private void terapkanKodePromo(String kodeInput) {
        if (kodeInput.isEmpty()) {
            SesiLogin.clearPromoDiklaim();
            perbaruiRingkasan();
            return;
        }
        Promo ditemukan = null;
        try {
            ditemukan = new bloomspace.dao.PromoDAO().findByKode(kodeInput);
        } catch (Exception ignored) {
            for (Promo p : bloomspace.util.PromoDemoStore.getAll()) {
                if (kodeInput.equalsIgnoreCase(p.getKodePromo())) {
                    ditemukan = p;
                    break;
                }
            }
        }
        if (ditemukan == null) {
            JOptionPane.showMessageDialog(this, "Kode promo \"" + kodeInput + "\" tidak ditemukan.",
                    "Kode Promo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ditemukan.isHabis() || !"aktif".equalsIgnoreCase(ditemukan.getStatusPromo())) {
            JOptionPane.showMessageDialog(this, "Promo \"" + ditemukan.getKodePromo() + "\" sudah habis atau nonaktif.",
                    "Promo Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double subtotal = keranjang.hitungTotal();
        if (subtotal < ditemukan.getMinPembelian()) {
            JOptionPane.showMessageDialog(this,
                    "Minimal pembelian untuk promo " + ditemukan.getKodePromo() + " adalah "
                            + TemaBloom.formatRupiah(ditemukan.getMinPembelian()) + ".",
                    "Belum Memenuhi Syarat", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SesiLogin.setPromoDiklaim(ditemukan);
        perbaruiRingkasan();
        JOptionPane.showMessageDialog(this,
                "Promo " + ditemukan.getKodePromo() + " berhasil diterapkan! Potongan: "
                        + TemaBloom.formatRupiah(ditemukan.hitungDiskon(subtotal)),
                "Promo Diterapkan", JOptionPane.INFORMATION_MESSAGE);
    }

    private double hitungPotonganPromo(double subtotal) {
        Promo promo = SesiLogin.getPromoDiklaim();
        if (promo == null || promo.isHabis()) {
            return 0;
        }
        return promo.hitungDiskon(subtotal);
    }

    private JLabel cariLabelPromo(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JLabel && "labelPromo".equals(c.getName())) {
                return (JLabel) c;
            }
            if (c instanceof Container) {
                JLabel found = cariLabelPromo((Container) c);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void perbaruiRingkasan() {
        double subtotal = keranjang.hitungTotal();
        double potonganPromo = hitungPotonganPromo(subtotal);

        boolean diantar = comboPengiriman != null
                && "Diantar".equals(comboPengiriman.getSelectedItem());

        double ongkir = diantar ? ONGKIR_DIANTAR : 0;
        double total = Math.max(0, subtotal - potonganPromo + ongkir);

        if (labelSubtotal != null) {
            labelSubtotal.setText(TemaBloom.formatRupiah(subtotal));
            JLabel lblPromo = cariLabelPromo(getContentPane());
            if (lblPromo != null) {
                Promo p = SesiLogin.getPromoDiklaim();
                lblPromo.setText(potonganPromo > 0 && p != null
                        ? "- " + TemaBloom.formatRupiah(potonganPromo) + " (" + p.getKodePromo() + ")"
                        : "Rp 0");
            }
            labelOngkir.setText(
                    ongkir == 0
                            ? "Dikonfirmasi admin"
                            : TemaBloom.formatRupiah(ongkir)
            );
            labelTotal.setText(TemaBloom.formatRupiah(total));
        }
    }

    private void konfirmasiPesanan() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Keranjang masih kosong.",
                    "Checkout",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nama = fieldNama.getText().trim();
        String noHp = fieldNoHp.getText().trim();
        String alamat = areaAlamat.getText().trim();

        boolean diantar =
                "Diantar".equals(comboPengiriman.getSelectedItem());

        if (nama.isBlank() || noHp.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama dan nomor HP wajib diisi.",
                    "Data Belum Lengkap",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (diantar && alamat.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Alamat pengiriman wajib diisi.",
                    "Data Belum Lengkap",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!noHp.matches("[0-9+\\- ]{8,20}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format nomor HP tidak valid.",
                    "Nomor HP",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah data pesanan sudah benar dan ingin dilanjutkan?",
                "Konfirmasi Pesanan",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        tombolKonfirmasi.setEnabled(false);
        tombolKonfirmasi.setText("Menyimpan...");

        try {
            User user = new User();
            user.setNamaUser(nama);
            user.setNoHp(noHp);
            user.setAlamat(diantar ? alamat : "Ambil sendiri");

            List<ItemKeranjang> daftarItem =
                    new ArrayList<>(keranjang.getDaftarItem());

            Pesanan pesanan = new Pesanan();

            boolean adaCustom = false;
            boolean adaBuketJadi = false;

            for (ItemKeranjang item : daftarItem) {
                DetailPesanan detail = new DetailPesanan();

                detail.setJenisItem(item.getJenisItem());
                detail.setNamaItem(item.getNamaItem());
                detail.setJumlah(item.getJumlah());
                detail.setHargaSatuan(item.getHargaSatuan());
                detail.setBiayaPembungkus(item.getBiayaPembungkus());
                detail.setBiayaAksesoris(item.getBiayaAksesoris());
                detail.setPotonganPromo(0);
                detail.hitungSubtotal();

                pesanan.tambahDetail(detail);

                if (item.isCustom()) {
                    adaCustom = true;
                } else {
                    adaBuketJadi = true;
                }
            }

            if (adaCustom && adaBuketJadi) {
                pesanan.setKategoriPesanan("CAMPURAN");
            } else if (adaCustom) {
                pesanan.setKategoriPesanan("CUSTOM");
            } else {
                pesanan.setKategoriPesanan("BUKET_JADI");
            }

            String catatan = "Metode pengiriman: "
                    + (diantar ? "Diantar" : "Ambil Sendiri");

            if (diantar) {
                catatan += "\nAlamat: " + alamat;
            }

            String catatanTambahan = areaCatatan.getText().trim();

            if (!catatanTambahan.isBlank()) {
                catatan += "\nCatatan: " + catatanTambahan;
            }

            pesanan.setCatatan(catatan);
            pesanan.setStatusPesanan(
                    StatusPesanan.MENUNGGU.keDatabase()
            );

            double subtotal = keranjang.hitungTotal();
            double potonganPromo = hitungPotonganPromo(subtotal);
            double ongkir = diantar ? ONGKIR_DIANTAR : 0;
            double totalAkhir = Math.max(0, subtotal - potonganPromo + ongkir);

            MetodePembayaran metode =
                    (MetodePembayaran) comboPembayaran.getSelectedItem();

            Pembayaran pembayaran = new Pembayaran();
            pembayaran.pilihMetodePembayaran(metode);
            pembayaran.setSubtotalProduk(subtotal);
            pembayaran.setOngkir(ongkir);
            pembayaran.setPotonganPromo(potonganPromo);
            pembayaran.setBiayaAksesoris(0);
            pembayaran.setBiayaPembungkus(0);
            pembayaran.setJumlahBayar(totalAkhir);

            int idPesanan = new PesananDAO().simpanCheckout(
                    user,
                    pesanan,
                    pembayaran,
                    daftarItem
            );

            keranjang.kosongkanKeranjang();

            String nomorPesanan = "BS-"
                    + new DecimalFormat("00000").format(idPesanan);

            Object[] opsi = {"Kembali ke Beranda", "Lacak Pesanan"};
            int pilihArah = JOptionPane.showOptionDialog(
                    this,
                    "Pesanan berhasil disimpan!\n\n"
                            + "Nomor Pesanan: " + nomorPesanan + "\n"
                            + "Nama: " + nama + "\n"
                            + (potonganPromo > 0 ? "Potongan Promo: - " + TemaBloom.formatRupiah(potonganPromo) + "\n" : "")
                            + "Total: "
                            + TemaBloom.formatRupiah(totalAkhir)
                            + "\n\nTerima kasih sudah memesan di BloomSpace.",
                    "Pesanan Berhasil",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    opsi,
                    opsi[0]
            );

            if (pilihArah == 1) {
                new TrackOrderFrame().setVisible(true);
            } else {
                new bloomspace.view.MenuUtamaFrame().setVisible(true);
            }
            dispose();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pesanan belum berhasil disimpan ke database.\n\n"
                            + "Pesan error: " + e.getMessage()
                            + "\n\nPeriksa koneksi MySQL dan struktur tabel.",
                    "Gagal Checkout",
                    JOptionPane.ERROR_MESSAGE
            );

            tombolKonfirmasi.setEnabled(true);
            tombolKonfirmasi.setText("Konfirmasi Pesanan");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan saat checkout:\n"
                            + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );

            tombolKonfirmasi.setEnabled(true);
            tombolKonfirmasi.setText("Konfirmasi Pesanan");
        }
    }
}
