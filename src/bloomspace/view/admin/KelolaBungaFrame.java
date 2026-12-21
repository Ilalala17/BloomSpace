package bloomspace.view.admin;

import bloomspace.dao.BungaDAO;
import bloomspace.model.Bunga;
import bloomspace.util.FotoProduk;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.PanelGambar;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Admin untuk mengelola data jenis bunga, harga per tangkai,
 * stok, foto bunga, dan status ketersediaan (Tersedia / Habis).
 */
public class KelolaBungaFrame extends JFrame {

    private final BungaDAO bungaDAO = new BungaDAO();
    private final List<Bunga> daftarBunga = new ArrayList<>();
    private final List<Bunga> dataDemo = buatDataDemo();

    private boolean modeDatabase = true;
    private int selectedId = -1;
    private int nextDemoId = 100;

    private JLabel infoModeLabel;
    private JTable tabel;
    private DefaultTableModel tableModel;

    private JTextField tipeField;
    private JTextField warnaField;
    private JTextField hargaField;
    private JTextField stokField;
    private JLabel fotoNamaLabel;
    private PanelGambar previewPanel;

    public KelolaBungaFrame() {
        setTitle("BloomSpace Admin - Kelola Jenis & Stok Bunga");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1180, 730);
        setMinimumSize(new Dimension(1000, 620));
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
        left.add(TemaBloom.buatLabel("Kelola Jenis & Stok Bunga", new Font("Georgia", Font.BOLD, 22), TemaBloom.ROSE_DEEP));
        infoModeLabel = TemaBloom.buatLabel("Memuat data bunga...", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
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

        card.add(TemaBloom.buatLabel("Daftar Varian Bunga", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP),
                BorderLayout.NORTH);

        String[] kolom = {"ID", "Jenis Bunga", "Warna", "Harga / Tangkai", "Stok", "Status"};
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

        tabel.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(TemaBloom.FONT_BOLD_SM);
                String st = value != null ? value.toString() : "";
                if (!isSelected) {
                    if ("Tersedia".equalsIgnoreCase(st)) {
                        lbl.setBackground(TemaBloom.GREEN_BG);
                        lbl.setForeground(TemaBloom.GREEN_FG);
                    } else {
                        lbl.setBackground(TemaBloom.RED_BG);
                        lbl.setForeground(TemaBloom.RED_FG);
                    }
                }
                return lbl;
            }
        });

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
        card.setPreferredSize(new Dimension(340, 0));

        card.add(TemaBloom.buatLabel("Form & Foto Bunga", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP),
                BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        previewPanel = new PanelGambar(null, 14);
        previewPanel.setPreferredSize(new Dimension(290, 145));
        previewPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
        previewPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        fotoNamaLabel = TemaBloom.buatLabel("Belum ada foto dipilih", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        fotoNamaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        TombolBulat pilihFotoBtn = new TombolBulat("Pilih / Upload Foto", TemaBloom.PINK_TINT,
                TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        pilihFotoBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        pilihFotoBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        pilihFotoBtn.addActionListener(e -> pilihFoto());

        tipeField = TemaBloom.buatTextField("Contoh: Mawar, Tulip, Lily");
        warnaField = TemaBloom.buatTextField("Contoh: Pink, Putih, Merah");
        hargaField = TemaBloom.buatTextField("Contoh: 12000");
        stokField = TemaBloom.buatTextField("Isi 0 jika status Habis");

        form.add(previewPanel);
        form.add(Box.createVerticalStrut(6));
        form.add(fotoNamaLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(pilihFotoBtn);
        form.add(Box.createVerticalStrut(12));
        tambahField(form, "Jenis Bunga", tipeField);
        tambahField(form, "Warna Bunga", warnaField);
        tambahField(form, "Harga per Tangkai (Rp)", hargaField);
        tambahField(form, "Stok (0 = Habis)", stokField);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(formScroll, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new GridLayout(2, 2, 8, 8));
        aksi.setOpaque(false);

        TombolBulat tambahBtn = new TombolBulat("Tambah", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 16);
        tambahBtn.setPreferredSize(new Dimension(0, 36));
        tambahBtn.addActionListener(e -> tambahBunga());

        TombolBulat ubahBtn = new TombolBulat("Simpan Ubah", TemaBloom.PINK_TINT, TemaBloom.ROSE_PRIMARY,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 16);
        ubahBtn.setPreferredSize(new Dimension(0, 36));
        ubahBtn.addActionListener(e -> ubahBunga());

        TombolBulat hapusBtn = new TombolBulat("Hapus", TemaBloom.RED_BG, new Color(245, 200, 210),
                TemaBloom.RED_FG, TemaBloom.PINK_BORDER, 16);
        hapusBtn.setPreferredSize(new Dimension(0, 36));
        hapusBtn.addActionListener(e -> hapusBunga());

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
        daftarBunga.clear();
        try {
            daftarBunga.addAll(bungaDAO.findAll());
            modeDatabase = true;
            infoModeLabel.setText("Terhubung ke database MySQL (" + daftarBunga.size() + " varian bunga).");
        } catch (SQLException e) {
            modeDatabase = false;
            daftarBunga.addAll(dataDemo);
            infoModeLabel.setText("Mode demo (MySQL belum aktif) - perubahan tersimpan sementara di memori.");
        }

        tableModel.setRowCount(0);
        for (Bunga b : daftarBunga) {
            tableModel.addRow(new Object[]{
                    b.getIdBunga(),
                    b.getTipeBunga(),
                    b.getWarnaBunga(),
                    TemaBloom.formatRupiah(b.getHargaTangkai()),
                    b.cekStok(),
                    b.cekStok() > 0 ? "Tersedia" : "Habis"
            });
        }
    }

    private void isiFormDariTabel() {
        int row = tabel.getSelectedRow();
        if (row < 0 || row >= daftarBunga.size()) {
            return;
        }
        Bunga b = daftarBunga.get(row);
        selectedId = b.getIdBunga();
        tipeField.setText(b.getTipeBunga());
        warnaField.setText(b.getWarnaBunga());
        hargaField.setText(String.valueOf((long) b.getHargaTangkai()));
        stokField.setText(String.valueOf(b.cekStok()));
        String path = FotoProduk.fotoBunga(b);
        previewPanel.setGambar(path);
        fotoNamaLabel.setText(path != null ? path : "Foto default");
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Bunga");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            File file = chooser.getSelectedFile();
            previewPanel.setGambar(file.getAbsolutePath());
            fotoNamaLabel.setText("Dipilih: " + file.getName());
        }
    }

    private Bunga bacaForm() {
        String tipe = tipeField.getText().trim();
        String warna = warnaField.getText().trim();
        if (tipe.isEmpty() || warna.isEmpty()) {
            tampilkan("Jenis bunga dan warna wajib diisi.");
            return null;
        }
        try {
            double harga = Double.parseDouble(hargaField.getText().trim());
            int stok = Integer.parseInt(stokField.getText().trim());
            if (harga < 0 || stok < 0) {
                tampilkan("Harga dan stok tidak boleh negatif.");
                return null;
            }
            return new Bunga(selectedId, tipe, warna, harga, stok);
        } catch (NumberFormatException e) {
            tampilkan("Harga dan stok harus berupa angka.");
            return null;
        }
    }

    private void tambahBunga() {
        Bunga b = bacaForm();
        if (b == null) {
            return;
        }
        if (modeDatabase) {
            try {
                bungaDAO.insert(b);
                muatData();
                resetForm();
                tampilkan("Bunga " + b.getTipeBunga() + " " + b.getWarnaBunga() + " berhasil ditambahkan.");
            } catch (SQLException e) {
                tampilkan("Gagal menambah bunga: " + e.getMessage());
            }
        } else {
            b.setIdBunga(nextDemoId++);
            dataDemo.add(b);
            muatData();
            resetForm();
            tampilkan("Bunga ditambahkan (mode demo).");
        }
    }

    private void ubahBunga() {
        if (selectedId < 0) {
            tampilkan("Pilih dulu bunga di tabel yang ingin diubah.");
            return;
        }
        Bunga b = bacaForm();
        if (b == null) {
            return;
        }
        b.setIdBunga(selectedId);
        if (modeDatabase) {
            try {
                bungaDAO.update(b);
                muatData();
                tampilkan("Data bunga berhasil diperbarui.");
            } catch (SQLException e) {
                tampilkan("Gagal memperbarui bunga: " + e.getMessage());
            }
        } else {
            for (int i = 0; i < dataDemo.size(); i++) {
                if (dataDemo.get(i).getIdBunga() == selectedId) {
                    dataDemo.set(i, b);
                    break;
                }
            }
            muatData();
            tampilkan("Data bunga diperbarui (mode demo).");
        }
    }

    private void hapusBunga() {
        if (selectedId < 0) {
            tampilkan("Pilih dulu bunga di tabel yang ingin dihapus.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus varian bunga terpilih?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        if (modeDatabase) {
            try {
                bungaDAO.delete(selectedId);
                muatData();
                resetForm();
                tampilkan("Data bunga berhasil dihapus.");
            } catch (SQLException e) {
                tampilkan("Gagal menghapus bunga: " + e.getMessage());
            }
        } else {
            dataDemo.removeIf(item -> item.getIdBunga() == selectedId);
            muatData();
            resetForm();
            tampilkan("Data bunga dihapus (mode demo).");
        }
    }

    private void resetForm() {
        selectedId = -1;
        tipeField.setText("");
        warnaField.setText("");
        hargaField.setText("");
        stokField.setText("");
        previewPanel.setGambar(null);
        fotoNamaLabel.setText("Belum ada foto dipilih");
        tabel.clearSelection();
    }

    private void tampilkan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "BloomSpace - Kelola Bunga", JOptionPane.INFORMATION_MESSAGE);
    }

    private static List<Bunga> buatDataDemo() {
        List<Bunga> list = new ArrayList<>();
        list.add(new Bunga(1, "Mawar", "Pink", 12000, 40));
        list.add(new Bunga(2, "Mawar", "Merah", 12000, 35));
        list.add(new Bunga(3, "Tulip", "Pink", 18000, 25));
        list.add(new Bunga(4, "Tulip", "Biru", 18000, 0));
        list.add(new Bunga(5, "Lily", "Pink", 22000, 18));
        list.add(new Bunga(6, "Sunflower", "Kuning", 15000, 20));
        return list;
    }
}
