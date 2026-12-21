package bloomspace.view.admin;

import bloomspace.dao.PesananDAO;
import bloomspace.dao.PesananDAO.RingkasanPesanan;
import bloomspace.model.Pesanan;
import bloomspace.model.StatusPesanan;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Halaman Admin untuk melihat daftar pesanan pelanggan (Orang 4: Promo & Track Order).
 * Dilengkapi filter status dan tombol untuk membuka DetailPesananFrame
 * guna memperbarui status pesanan serta menyimpan riwayat perubahannya.
 */
public class KelolaPesananFrame extends JFrame {

    private static final SimpleDateFormat FMT_TGL = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private final PesananDAO pesananDAO = new PesananDAO();
    private final List<RingkasanPesanan> daftarPesanan = new ArrayList<>();
    private final List<RingkasanPesanan> dataDemo = buatDataDemo();

    private boolean modeDatabase = true;
    private JLabel infoModeLabel;
    private JComboBox<String> filterCombo;
    private JTable tabelPesanan;
    private DefaultTableModel tableModel;

    public KelolaPesananFrame() {
        setTitle("BloomSpace Admin - Daftar Pesanan");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1160, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(TemaBloom.BG_BLUSH);
        body.setBorder(new EmptyBorder(20, 28, 24, 28));

        body.add(buatToolbarFilter(), BorderLayout.NORTH);
        body.add(buatPanelTabel(), BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);

        muatPesanan();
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
        JLabel title = TemaBloom.buatLabel("Daftar Pesanan Pelanggan", TemaBloom.FONT_HEADING, TemaBloom.ROSE_DEEP);
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        infoModeLabel = TemaBloom.buatLabel("Memuat pesanan...", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(infoModeLabel);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        TombolBulat refreshBtn = new TombolBulat("Muat Ulang", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 18);
        refreshBtn.setPreferredSize(new Dimension(110, 34));
        refreshBtn.addActionListener(e -> muatPesanan());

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

    private JPanel buatToolbarFilter() {
        PanelBulat bar = new PanelBulat(18, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(TemaBloom.buatLabel("Filter Status:", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP));

        filterCombo = new JComboBox<>(new String[]{
                "semua",
                StatusPesanan.MENUNGGU.keDatabase(),
                StatusPesanan.DIVERIFIKASI.keDatabase(),
                StatusPesanan.DIPROSES.keDatabase(),
                StatusPesanan.SELESAI.keDatabase(),
                StatusPesanan.DITOLAK.keDatabase()
        });
        filterCombo.setFont(TemaBloom.FONT_BODY);
        filterCombo.setBackground(TemaBloom.INPUT_BG);
        filterCombo.setForeground(TemaBloom.TEXT_BODY);
        filterCombo.setPreferredSize(new Dimension(160, 32));
        filterCombo.addActionListener(e -> muatPesanan());
        left.add(filterCombo);
        bar.add(left, BorderLayout.WEST);

        TombolBulat bukaDetailBtn = new TombolBulat("Detail & Update Status", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 18);
        bukaDetailBtn.setPreferredSize(new Dimension(186, 36));
        bukaDetailBtn.addActionListener(e -> bukaDetailTerpilih());
        bar.add(bukaDetailBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buatPanelTabel() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] kolom = {"ID Pesanan", "Customer", "No. HP", "Kategori", "Tanggal Pesan", "Total Harga", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPesanan = new JTable(tableModel);
        tabelPesanan.setRowHeight(34);
        tabelPesanan.setFont(TemaBloom.FONT_BODY);
        tabelPesanan.setForeground(TemaBloom.TEXT_BODY);
        tabelPesanan.setSelectionBackground(TemaBloom.PINK_TINT);
        tabelPesanan.setSelectionForeground(TemaBloom.ROSE_DEEP);
        tabelPesanan.setGridColor(new Color(246, 226, 232));
        tabelPesanan.getTableHeader().setFont(TemaBloom.FONT_BOLD_SM);
        tabelPesanan.getTableHeader().setBackground(TemaBloom.PINK_TINT);
        tabelPesanan.getTableHeader().setForeground(TemaBloom.ROSE_DEEP);
        tabelPesanan.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tabelPesanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabelPesanan.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(TemaBloom.FONT_BOLD_SM);
                String st = value != null ? value.toString().toLowerCase() : "";
                if (!isSelected) {
                    if ("selesai".equals(st)) {
                        lbl.setBackground(TemaBloom.GREEN_BG);
                        lbl.setForeground(TemaBloom.GREEN_FG);
                    } else if ("ditolak".equals(st)) {
                        lbl.setBackground(TemaBloom.RED_BG);
                        lbl.setForeground(TemaBloom.RED_FG);
                    } else {
                        lbl.setBackground(TemaBloom.PINK_TINT);
                        lbl.setForeground(TemaBloom.ROSE_DEEP);
                    }
                }
                return lbl;
            }
        });

        tabelPesanan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    bukaDetailTerpilih();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabelPesanan);
        scroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        scroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void muatPesanan() {
        String filter = (String) filterCombo.getSelectedItem();
        daftarPesanan.clear();

        try {
            daftarPesanan.addAll(pesananDAO.getAll(filter));
            modeDatabase = true;
            infoModeLabel.setText("Terhubung ke database MySQL (" + daftarPesanan.size() + " pesanan ditampilkan).");
        } catch (SQLException e) {
            modeDatabase = false;
            for (RingkasanPesanan rp : dataDemo) {
                if ("semua".equalsIgnoreCase(filter)
                        || filter.equalsIgnoreCase(rp.getPesanan().getStatusPesanan())) {
                    daftarPesanan.add(rp);
                }
            }
            infoModeLabel.setText("Mode demo (MySQL belum aktif) - double click pesanan untuk lihat & ubah status.");
        }

        tableModel.setRowCount(0);
        for (RingkasanPesanan rp : daftarPesanan) {
            Pesanan p = rp.getPesanan();
            String tgl = p.getTanggalPesanan() != null ? FMT_TGL.format(p.getTanggalPesanan()) : "-";
            tableModel.addRow(new Object[]{
                    "#" + p.getIdPesanan(),
                    rp.getNamaUser(),
                    rp.getNoHp(),
                    p.getKategoriPesanan() != null ? p.getKategoriPesanan() : "-",
                    tgl,
                    TemaBloom.formatRupiah(p.getTotalHarga()),
                    p.getStatusPesanan()
            });
        }
    }

    private void bukaDetailTerpilih() {
        int row = tabelPesanan.getSelectedRow();
        if (row < 0 || row >= daftarPesanan.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih dulu salah satu pesanan pada tabel.",
                    "BloomSpace Admin",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        RingkasanPesanan terpilih = daftarPesanan.get(row);
        new DetailPesananFrame(terpilih, modeDatabase, this::muatPesanan).setVisible(true);
    }

    private static List<RingkasanPesanan> buatDataDemo() {
        List<RingkasanPesanan> list = new ArrayList<>();

        Pesanan p1 = new Pesanan();
        p1.setIdPesanan(1001);
        p1.setKategoriPesanan("Buket Jadi");
        p1.setTanggalPesanan(new Date(System.currentTimeMillis() - 7200_000L));
        p1.setTotalHarga(185000);
        p1.setStatusPesanan(StatusPesanan.DIPROSES.keDatabase());
        p1.setMetodePembayaran("Transfer Bank");
        p1.setCatatan("Kartu ucapan: Selamat ulang tahun ya!");
        list.add(new RingkasanPesanan(p1, "Salsa", "081234567890", "salsa@bloomspace.com"));

        Pesanan p2 = new Pesanan();
        p2.setIdPesanan(1002);
        p2.setKategoriPesanan("Custom Bouquet");
        p2.setTanggalPesanan(new Date(System.currentTimeMillis() - 3600_000L));
        p2.setTotalHarga(260000);
        p2.setStatusPesanan(StatusPesanan.MENUNGGU.keDatabase());
        p2.setMetodePembayaran("QRIS");
        p2.setCatatan("Wrapping soft pink pita satin putih.");
        list.add(new RingkasanPesanan(p2, "Nadia", "082198765432", "nadia@mail.com"));

        Pesanan p3 = new Pesanan();
        p3.setIdPesanan(1003);
        p3.setKategoriPesanan("Buket Jadi");
        p3.setTanggalPesanan(new Date(System.currentTimeMillis() - 86400_000L));
        p3.setTotalHarga(215000);
        p3.setStatusPesanan(StatusPesanan.SELESAI.keDatabase());
        p3.setMetodePembayaran("E-Wallet");
        p3.setCatatan("Ambil di toko jam 15.00.");
        list.add(new RingkasanPesanan(p3, "Rani", "085711223344", "rani@mail.com"));

        return list;
    }
}
