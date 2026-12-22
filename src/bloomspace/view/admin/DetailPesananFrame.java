package bloomspace.view.admin;

import bloomspace.dao.PembayaranDAO;
import bloomspace.dao.PesananDAO;
import bloomspace.dao.PesananDAO.RingkasanPesanan;
import bloomspace.dao.RiwayatStatusPesananDAO;
import bloomspace.model.Pesanan;
import bloomspace.model.RiwayatStatusPesanan;
import bloomspace.model.StatusPesanan;
import bloomspace.util.PesananDemoStore;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Admin untuk melihat detail satu pesanan dan memperbarui statusnya.
 * Setiap perubahan status otomatis disimpan ke tabel `riwayat_pesanan`
 * dan langsung ditampilkan pada panel timeline riwayat.
 */
public class DetailPesananFrame extends JFrame {

    private static final SimpleDateFormat FMT_DATE = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_Lokal = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final RingkasanPesanan ringkasan;
    private final boolean modeDatabase;
    private final Runnable onStatusUpdated;
    private final PesananDAO pesananDAO = new PesananDAO();
    private final RiwayatStatusPesananDAO riwayatDAO = new RiwayatStatusPesananDAO();
    private final List<RiwayatStatusPesanan> demoRiwayat = new ArrayList<>();

    private JLabel statusBadgeLabel;
    private JComboBox<StatusPesanan> statusCombo;
    private JTextArea keteranganArea;
    private JPanel timelinePanel;

    public DetailPesananFrame(RingkasanPesanan ringkasan) {
        this(ringkasan, true, null);
    }

    public DetailPesananFrame(RingkasanPesanan ringkasan, boolean modeDatabase, Runnable onStatusUpdated) {
        this.ringkasan = ringkasan;
        this.modeDatabase = modeDatabase;
        this.onStatusUpdated = onStatusUpdated;

        Pesanan p = ringkasan.getPesanan();
        setTitle("BloomSpace Admin - Detail Pesanan #" + p.getIdPesanan());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(780, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(TemaBloom.BG_BLUSH);
        body.setBorder(new EmptyBorder(20, 26, 24, 26));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.48;
        gbc.insets = new Insets(0, 0, 0, 12);
        body.add(buatPanelKiri(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.52;
        gbc.insets = new Insets(0, 12, 0, 0);
        body.add(buatPanelRiwayat(), gbc);

        add(body, BorderLayout.CENTER);

        siapkanDemoRiwayat();
        muatRiwayat();
    }

    private JPanel buatHeader() {
        Pesanan p = ringkasan.getPesanan();
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(TemaBloom.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBloom.PINK_BORDER),
                new EmptyBorder(14, 26, 14, 26)
        ));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel title = TemaBloom.buatLabel("Detail Pesanan #" + p.getIdPesanan(),
                new Font("Georgia", Font.BOLD, 21), TemaBloom.ROSE_DEEP);
        JLabel sub = TemaBloom.buatLabel("Customer: " + ringkasan.getNamaUser() + "  |  " + ringkasan.getNoHp(),
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(sub);
        header.add(left, BorderLayout.WEST);

        statusBadgeLabel = TemaBloom.buatLabel(formatLabelStatus(p.getStatusPesanan()),
                TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        statusBadgeLabel.setOpaque(true);
        statusBadgeLabel.setBackground(TemaBloom.PINK_TINT);
        statusBadgeLabel.setBorder(new EmptyBorder(6, 14, 6, 14));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);
        right.add(statusBadgeLabel);

        TombolBulat tutupBtn = new TombolBulat("Tutup", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        tutupBtn.setPreferredSize(new Dimension(80, 32));
        tutupBtn.addActionListener(e -> dispose());
        right.add(tutupBtn);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelKiri() {
        Pesanan p = ringkasan.getPesanan();
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        // Info Pesanan Card
        PanelBulat infoCard = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoCard.add(TemaBloom.buatLabel("Informasi Pesanan", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP));
        infoCard.add(Box.createVerticalStrut(10));
        infoCard.add(barisInfo("Nama Customer", ringkasan.getNamaUser()));
        infoCard.add(barisInfo("No. Telepon", ringkasan.getNoHp()));
        infoCard.add(barisInfo("Email", ringkasan.getEmail()));
        infoCard.add(barisInfo("Kategori", p.getKategoriPesanan() != null ? p.getKategoriPesanan() : "-"));
        infoCard.add(barisInfo("Tanggal Pesan", p.getTanggalPesanan() != null ? FMT_DATE.format(p.getTanggalPesanan()) : "-"));
        infoCard.add(barisInfo("Pembayaran", p.getMetodePembayaran() != null ? p.getMetodePembayaran() : "-"));
        infoCard.add(barisInfo("Total Harga", TemaBloom.formatRupiah(p.getTotalHarga())));
        infoCard.add(barisInfo("Catatan", (p.getCatatan() == null || p.getCatatan().isBlank()) ? "-" : p.getCatatan()));

        // Form Update Status Card
        PanelBulat formCard = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        formCard.add(TemaBloom.buatLabel("Update Status Pesanan", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP));
        formCard.add(Box.createVerticalStrut(10));

        JLabel lblStatus = TemaBloom.buatLabel("Pilih Status Terbaru", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusCombo = new JComboBox<>(StatusPesanan.values());
        statusCombo.setSelectedItem(StatusPesanan.dariDatabase(p.getStatusPesanan()));
        statusCombo.setFont(TemaBloom.FONT_BODY);
        statusCombo.setBackground(TemaBloom.INPUT_BG);
        statusCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        statusCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKet = TemaBloom.buatLabel("Keterangan Perubahan", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        lblKet.setAlignmentX(Component.LEFT_ALIGNMENT);

        keteranganArea = new JTextArea(3, 20);
        keteranganArea.setFont(TemaBloom.FONT_BODY);
        keteranganArea.setForeground(TemaBloom.TEXT_BODY);
        keteranganArea.setBackground(TemaBloom.INPUT_BG);
        keteranganArea.setLineWrap(true);
        keteranganArea.setWrapStyleWord(true);
        keteranganArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane ketScroll = new JScrollPane(keteranganArea);
        ketScroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        ketScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        ketScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        TombolBulat simpanBtn = new TombolBulat("Simpan Perubahan Status", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 18);
        simpanBtn.setPreferredSize(new Dimension(220, 40));
        simpanBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        simpanBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        simpanBtn.addActionListener(e -> simpanStatusBaru());

        TombolBulat verifBtn = new TombolBulat("Konfirmasi Pembayaran", TemaBloom.GREEN_BG, new Color(200, 232, 210),
                TemaBloom.GREEN_FG, TemaBloom.PINK_BORDER, 18);
        verifBtn.setPreferredSize(new Dimension(220, 38));
        verifBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        verifBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        verifBtn.addActionListener(e -> konfirmasiPembayaran());

        formCard.add(lblStatus);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(statusCombo);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(lblKet);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(ketScroll);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(simpanBtn);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(verifBtn);

        col.add(infoCard);
        col.add(Box.createVerticalStrut(16));
        col.add(formCard);
        col.add(Box.createVerticalGlue());
        return col;
    }

    private JPanel buatPanelRiwayat() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        card.add(TemaBloom.buatLabel("Riwayat Perubahan Status", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP),
                BorderLayout.NORTH);

        timelinePanel = new JPanel();
        timelinePanel.setLayout(new BoxLayout(timelinePanel, BoxLayout.Y_AXIS));
        timelinePanel.setBackground(TemaBloom.CARD_WHITE);

        JScrollPane scroll = new JScrollPane(timelinePanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel barisInfo(String label, String nilai) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel l = TemaBloom.buatLabel(label, TemaBloom.FONT_BOLD_SM, TemaBloom.TEXT_MUTED);
        JLabel v = TemaBloom.buatLabel(nilai, TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    private void siapkanDemoRiwayat() {
        Pesanan p = ringkasan.getPesanan();
        demoRiwayat.add(new RiwayatStatusPesanan(
                p.getIdPesanan(), null, StatusPesanan.MENUNGGU.keDatabase(), p.getTotalHarga(),
                "Pesanan berhasil dibuat oleh pelanggan."
        ));
        if (!"menunggu".equalsIgnoreCase(p.getStatusPesanan())) {
            demoRiwayat.add(new RiwayatStatusPesanan(
                    p.getIdPesanan(), StatusPesanan.MENUNGGU.keDatabase(), p.getStatusPesanan(), p.getTotalHarga(),
                    "Status pesanan diperbarui oleh admin."
            ));
        }
    }

    private void muatRiwayat() {
        timelinePanel.removeAll();
        List<RiwayatStatusPesanan> list;

        if (modeDatabase) {
            try {
                list = riwayatDAO.getByPesanan(ringkasan.getPesanan().getIdPesanan());
            } catch (SQLException e) {
                list = PesananDemoStore.getRiwayat(ringkasan.getPesanan().getIdPesanan());
            }
        } else {
            list = PesananDemoStore.getRiwayat(ringkasan.getPesanan().getIdPesanan());
        }

        if (list.isEmpty()) {
            timelinePanel.add(TemaBloom.buatLabel("Belum ada riwayat perubahan status.",
                    TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED));
        } else {
            for (RiwayatStatusPesanan r : list) {
                timelinePanel.add(buatItemTimeline(r));
                timelinePanel.add(Box.createVerticalStrut(10));
            }
        }

        timelinePanel.revalidate();
        timelinePanel.repaint();
    }

    private JPanel buatItemTimeline(RiwayatStatusPesanan r) {
        PanelBulat item = new PanelBulat(14, TemaBloom.INPUT_BG, TemaBloom.PINK_BORDER);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBorder(new EmptyBorder(10, 14, 10, 14));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        String transisi = (r.getStatusSebelumnya() == null || r.getStatusSebelumnya().isBlank())
                ? formatLabelStatus(r.getStatusTerbaru())
                : formatLabelStatus(r.getStatusSebelumnya()) + "  ->  " + formatLabelStatus(r.getStatusTerbaru());

        String waktu = r.getWaktuPerubahan() != null ? r.getWaktuPerubahan().format(FMT_Lokal) : "-";

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(TemaBloom.buatLabel(transisi, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP), BorderLayout.WEST);
        top.add(TemaBloom.buatLabel(waktu, TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED), BorderLayout.EAST);

        JLabel ket = TemaBloom.buatLabel(
                "<html><div style='width:320px;'>" + TemaBloom.escapeHtml(r.getKeterangan()) + "</div></html>",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY);

        item.add(top);
        item.add(Box.createVerticalStrut(4));
        item.add(ket);
        return item;
    }

    private void simpanStatusBaru() {
        StatusPesanan statusBaru = (StatusPesanan) statusCombo.getSelectedItem();
        String ket = keteranganArea.getText().trim();
        if (statusBaru == null) {
            return;
        }
        if (ket.isEmpty()) {
            ket = "Status diperbarui oleh admin menjadi " + formatLabelStatus(statusBaru.keDatabase()) + ".";
        }

        Pesanan p = ringkasan.getPesanan();
        String statusLama = p.getStatusPesanan();

        if (modeDatabase) {
            try {
                pesananDAO.updateStatus(p.getIdPesanan(), statusBaru, ket);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan perubahan status: " + e.getMessage(),
                        "Error Database", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            PesananDemoStore.updateStatus(p.getIdPesanan(), statusBaru, ket);
        }

        p.setStatusPesanan(statusBaru.keDatabase());
        statusBadgeLabel.setText(formatLabelStatus(statusBaru.keDatabase()));
        keteranganArea.setText("");
        muatRiwayat();

        if (onStatusUpdated != null) {
            onStatusUpdated.run();
        }
        JOptionPane.showMessageDialog(this,
                "Status pesanan #" + p.getIdPesanan() + " berhasil diperbarui & riwayat tercatat.",
                "BloomSpace Admin", JOptionPane.INFORMATION_MESSAGE);
    }

    private void konfirmasiPembayaran() {
        Pesanan p = ringkasan.getPesanan();
        String ket = "Pembayaran telah diverifikasi & dikonfirmasi oleh admin.";
        if (modeDatabase) {
            try {
                new PembayaranDAO().verifikasiPembayaran(p.getIdPesanan());
                pesananDAO.updateStatus(p.getIdPesanan(), StatusPesanan.DIVERIFIKASI, ket);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mengonfirmasi pembayaran: " + e.getMessage(),
                        "Error Database", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            PesananDemoStore.updateStatus(p.getIdPesanan(), StatusPesanan.DIVERIFIKASI, ket);
        }
        p.setStatusPesanan(StatusPesanan.DIVERIFIKASI.keDatabase());
        statusCombo.setSelectedItem(StatusPesanan.DIVERIFIKASI);
        statusBadgeLabel.setText(formatLabelStatus(p.getStatusPesanan()));
        muatRiwayat();
        if (onStatusUpdated != null) {
            onStatusUpdated.run();
        }
        JOptionPane.showMessageDialog(this,
                "Pembayaran pesanan #" + p.getIdPesanan() + " berhasil dikonfirmasi!",
                "Konfirmasi Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String formatLabelStatus(String statusDb) {
        if (statusDb == null || statusDb.isBlank()) {
            return "-";
        }
        String lower = statusDb.trim().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
