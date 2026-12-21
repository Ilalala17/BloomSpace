package bloomspace.view.admin;

import bloomspace.dao.BuketJadiDAO;
import bloomspace.model.BuketJadi;
import bloomspace.util.FotoProduk;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.PanelGambar;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Admin untuk mengelola katalog buket jadi (CRUD + pilih foto).
 */
public class KelolaProdukFrame extends JFrame {

    private final BuketJadiDAO buketDAO = new BuketJadiDAO();
    private final List<BuketJadi> daftarBuket = new ArrayList<>();
    private final List<BuketJadi> dataDemo = buatDataDemo();

    private boolean modeDatabase = true;
    private int selectedId = -1;
    private int nextDemoId = 100;

    private JLabel infoModeLabel;
    private JTable tabel;
    private DefaultTableModel tableModel;

    private JTextField namaField;
    private JTextArea deskripsiArea;
    private JTextField hargaField;
    private JTextField stokField;
    private JLabel fotoNamaLabel;
    private PanelGambar previewPanel;

    public KelolaProdukFrame() {
        setTitle("BloomSpace Admin - Kelola Katalog Buket");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setBackground(TemaBloom.BG_BLUSH);
        body.setBorder(new EmptyBorder(20, 28, 24, 28));
        body.add(buatPanelTabel(), BorderLayout.CENTER);
        body.add(buatPanelForm(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        muatData();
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
        left.add(TemaBloom.buatLabel("Kelola Katalog Buket", new Font("Georgia", Font.BOLD, 22), TemaBloom.ROSE_DEEP));
        infoModeLabel = TemaBloom.buatLabel("Memuat katalog buket...", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        left.add(Box.createVerticalStrut(2));
        left.add(infoModeLabel);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        TombolBulat refreshBtn = new TombolBulat("Muat Ulang", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 18);
        refreshBtn.setPreferredSize(new Dimension(110, 34));
        refreshBtn.addActionListener(e -> muatData());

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

    private JPanel buatPanelTabel() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        card.add(TemaBloom.buatLabel("Daftar Buket Siap Pilih", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP),
                BorderLayout.NORTH);

        String[] kolom = {"ID", "Nama Buket", "Harga", "Stok", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(tableModel);
        tabel.setRowHeight(32);
        tabel.setFont(TemaBloom.FONT_BODY);
        tabel.setForeground(TemaBloom.TEXT_BODY);
        tabel.setSelectionBackground(TemaBloom.PINK_TINT);
        tabel.setSelectionForeground(TemaBloom.ROSE_DEEP);
        tabel.setGridColor(new Color(246, 226, 232));
        tabel.getTableHeader().setFont(TemaBloom.FONT_BOLD_SM);
        tabel.getTableHeader().setBackground(TemaBloom.PINK_TINT);
        tabel.getTableHeader().setForeground(TemaBloom.ROSE_DEEP);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        scroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelForm() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(350, 0));

        card.add(TemaBloom.buatLabel("Form & Foto Buket", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP),
                BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        previewPanel = new PanelGambar(null, 14);
        previewPanel.setPreferredSize(new Dimension(300, 150));
        previewPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        previewPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        fotoNamaLabel = TemaBloom.buatLabel("Belum ada foto dipilih", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        fotoNamaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        TombolBulat pilihFotoBtn = new TombolBulat("Pilih / Upload Foto", TemaBloom.PINK_TINT,
                TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        pilihFotoBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        pilihFotoBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        pilihFotoBtn.addActionListener(e -> pilihFoto());

        namaField = TemaBloom.buatTextField("Nama buket");
        deskripsiArea = new JTextArea(3, 20);
        deskripsiArea.setFont(TemaBloom.FONT_BODY);
        deskripsiArea.setForeground(TemaBloom.TEXT_BODY);
        deskripsiArea.setBackground(TemaBloom.INPUT_BG);
        deskripsiArea.setLineWrap(true);
        deskripsiArea.setWrapStyleWord(true);
        deskripsiArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane deskScroll = new JScrollPane(deskripsiArea);
        deskScroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        deskScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        deskScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        hargaField = TemaBloom.buatTextField("Contoh: 185000");
        stokField = TemaBloom.buatTextField("Contoh: 10");

        form.add(previewPanel);
        form.add(Box.createVerticalStrut(6));
        form.add(fotoNamaLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(pilihFotoBtn);
        form.add(Box.createVerticalStrut(12));
        tambahField(form, "Nama Buket", namaField);
        JLabel dLbl = TemaBloom.buatLabel("Deskripsi / Komposisi", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        dLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(dLbl);
        form.add(Box.createVerticalStrut(3));
        form.add(deskScroll);
        form.add(Box.createVerticalStrut(9));
        tambahField(form, "Harga (Rp)", hargaField);
        tambahField(form, "Stok", stokField);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(formScroll, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new GridLayout(2, 2, 8, 8));
        aksi.setOpaque(false);

        TombolBulat tambahBtn = new TombolBulat("Tambah", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 16);
        tambahBtn.setPreferredSize(new Dimension(0, 36));
        tambahBtn.addActionListener(e -> tambahBuket());

        TombolBulat ubahBtn = new TombolBulat("Simpan Ubah", TemaBloom.PINK_TINT, TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        ubahBtn.setPreferredSize(new Dimension(0, 36));
        ubahBtn.addActionListener(e -> ubahBuket());

        TombolBulat hapusBtn = new TombolBulat("Hapus", TemaBloom.RED_BG, new Color(245, 200, 210),
                TemaBloom.RED_FG, TemaBloom.PINK_BORDER, 16);
        hapusBtn.setPreferredSize(new Dimension(0, 36));
        hapusBtn.addActionListener(e -> hapusBuket());

        TombolBulat resetBtn = new TombolBulat("Reset", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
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

    private void tambahField(JPanel parent, String label, JComponent field) {
        JLabel lbl = TemaBloom.buatLabel(label, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(9));
    }

    private void muatData() {
        daftarBuket.clear();
        try {
            daftarBuket.addAll(buketDAO.findAll());
            modeDatabase = true;
            infoModeLabel.setText("Terhubung ke database MySQL (" + daftarBuket.size() + " buket).");
        } catch (SQLException e) {
            modeDatabase = false;
            daftarBuket.addAll(dataDemo);
            infoModeLabel.setText("Mode demo (MySQL belum aktif) - perubahan tersimpan sementara di memori.");
        }

        tableModel.setRowCount(0);
        for (BuketJadi b : daftarBuket) {
            tableModel.addRow(new Object[]{
                    b.getIdBuket(),
                    b.getNamaBuket(),
                    TemaBloom.formatRupiah(b.getHarga()),
                    b.cekStok(),
                    b.cekStok() > 0 ? "Tersedia" : "Habis"
            });
        }
    }

    private void isiFormDariTabel() {
        int row = tabel.getSelectedRow();
        if (row < 0 || row >= daftarBuket.size()) {
            return;
        }
        BuketJadi b = daftarBuket.get(row);
        selectedId = b.getIdBuket();
        namaField.setText(b.getNamaBuket());
        deskripsiArea.setText(b.getDeskripsi() != null ? b.getDeskripsi() : "");
        hargaField.setText(String.valueOf((long) b.getHarga()));
        stokField.setText(String.valueOf(b.cekStok()));
        String pathFoto = FotoProduk.fotoBuket(b);
        previewPanel.setGambar(pathFoto);
        fotoNamaLabel.setText(pathFoto != null ? pathFoto : "Foto default");
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Buket");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            File file = chooser.getSelectedFile();
            previewPanel.setGambar(file.getAbsolutePath());
            fotoNamaLabel.setText("Dipilih: " + file.getName());
        }
    }

    private BuketJadi bacaForm() {
        String nama = namaField.getText().trim();
        String deskripsi = deskripsiArea.getText().trim();
        if (nama.isEmpty()) {
            tampilkan("Nama buket wajib diisi.");
            return null;
        }
        try {
            double harga = Double.parseDouble(hargaField.getText().trim());
            int stok = Integer.parseInt(stokField.getText().trim());
            if (harga < 0 || stok < 0) {
                tampilkan("Harga dan stok tidak boleh negatif.");
                return null;
            }
            return new BuketJadi(selectedId, nama, deskripsi, harga, stok);
        } catch (NumberFormatException e) {
            tampilkan("Harga dan stok harus berupa angka.");
            return null;
        }
    }

    private void tambahBuket() {
        BuketJadi b = bacaForm();
        if (b == null) {
            return;
        }
        if (modeDatabase) {
            try {
                buketDAO.insert(b);
                muatData();
                resetForm();
                tampilkan("Buket " + b.getNamaBuket() + " berhasil ditambahkan.");
            } catch (SQLException e) {
                tampilkan("Gagal menambah buket: " + e.getMessage());
            }
        } else {
            b.setIdBuket(nextDemoId++);
            dataDemo.add(b);
            muatData();
            resetForm();
            tampilkan("Buket " + b.getNamaBuket() + " ditambahkan (mode demo).");
        }
    }

    private void ubahBuket() {
        if (selectedId < 0) {
            tampilkan("Pilih dulu buket di tabel yang ingin diubah.");
            return;
        }
        BuketJadi b = bacaForm();
        if (b == null) {
            return;
        }
        b.setIdBuket(selectedId);
        if (modeDatabase) {
            try {
                buketDAO.update(b);
                muatData();
                tampilkan("Buket " + b.getNamaBuket() + " berhasil diperbarui.");
            } catch (SQLException e) {
                tampilkan("Gagal memperbarui buket: " + e.getMessage());
            }
        } else {
            for (int i = 0; i < dataDemo.size(); i++) {
                if (dataDemo.get(i).getIdBuket() == selectedId) {
                    dataDemo.set(i, b);
                    break;
                }
            }
            muatData();
            tampilkan("Buket " + b.getNamaBuket() + " diperbarui (mode demo).");
        }
    }

    private void hapusBuket() {
        if (selectedId < 0) {
            tampilkan("Pilih dulu buket di tabel yang ingin dihapus.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus buket terpilih?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        if (modeDatabase) {
            try {
                buketDAO.delete(selectedId);
                muatData();
                resetForm();
                tampilkan("Buket berhasil dihapus.");
            } catch (SQLException e) {
                tampilkan("Gagal menghapus buket: " + e.getMessage());
            }
        } else {
            dataDemo.removeIf(item -> item.getIdBuket() == selectedId);
            muatData();
            resetForm();
            tampilkan("Buket dihapus (mode demo).");
        }
    }

    private void resetForm() {
        selectedId = -1;
        namaField.setText("");
        deskripsiArea.setText("");
        hargaField.setText("");
        stokField.setText("");
        previewPanel.setGambar(null);
        fotoNamaLabel.setText("Belum ada foto dipilih");
        tabel.clearSelection();
    }

    private void tampilkan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "BloomSpace - Kelola Buket", JOptionPane.INFORMATION_MESSAGE);
    }

    private static List<BuketJadi> buatDataDemo() {
        List<BuketJadi> list = new ArrayList<>();
        list.add(new BuketJadi(1, "Pink Rose Romance", "Mawar pink segar, baby breath, wrapping pastel.", 185000, 12));
        list.add(new BuketJadi(2, "Blush Tulip Garden", "Tulip pink pilihan, wrapping korea krem.", 215000, 8));
        list.add(new BuketJadi(3, "Soft Lily Serenity", "Lily pink harum dengan kertas korea lembut.", 235000, 6));
        list.add(new BuketJadi(4, "Lily & Rose Harmony", "Perpaduan lily putih dan mawar pink.", 260000, 5));
        list.add(new BuketJadi(5, "Lavender Dream", "Lavender segar dengan wrapping ungu lembut.", 210000, 0));
        return list;
    }
}
