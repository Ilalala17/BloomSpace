package bloomspace.view.customer;

import bloomspace.dao.BungaDAO;
import bloomspace.dao.ChatDAO;
import bloomspace.dao.UserDAO;
import bloomspace.dao.WarnaPembungkusDAO;
import bloomspace.model.Bunga;
import bloomspace.model.PengajuanChat;
import bloomspace.model.PesanChat;
import bloomspace.model.User;
import bloomspace.model.WarnaPembungkus;
import bloomspace.util.ChatDemoStore;
import bloomspace.util.KoneksiDatabase;
import bloomspace.util.SesiLogin;
import bloomspace.view.component.BilahNavigasi;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Halaman Chat Admin untuk Customer sesuai ERD:
 * - `pengajuan_chat` (sesi konsultasi)
 * - `pesan_chat` (bubble obrolan user <-> admin)
 * - `meminta_warna` (pilihan warna pembungkus)
 * - `meminta_bunga` (pilihan jenis bunga & jumlah tangkai)
 */
public class ChatAdminFrame extends JFrame {

    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final ChatDAO chatDAO = new ChatDAO();
    private final List<PengajuanChat> daftarSesi = new ArrayList<>();

    private boolean modeDatabase = true;
    private int currentUserId = 1;
    private PengajuanChat sesiAktif;
    private Timer autoRefreshTimer;

    private JLabel infoModeLabel;
    private JPanel daftarSesiPanel;
    private JLabel headerTopikLabel;
    private JLabel headerInfoLabel;
    private JPanel requestTagsPanel;
    private JPanel bubblePanel;
    private JScrollPane bubbleScroll;
    private JTextField inputPesanField;
    private TombolBulat kirimBtn;

    public ChatAdminFrame() {
        setTitle("BloomSpace - Chat Admin Florist");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1160, 740);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(BilahNavigasi.buat(this, "chat"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setBackground(TemaBloom.BG_BLUSH);
        body.setBorder(new EmptyBorder(18, 28, 22, 28));

        body.add(buatPanelKiri(), BorderLayout.WEST);
        body.add(buatPanelObrolan(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        muatSesiChat(true);

        autoRefreshTimer = new Timer(3000, e -> {
            if (sesiAktif != null) {
                muatPesanSesiAktif(false);
            }
        });
        autoRefreshTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                autoRefreshTimer.stop();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                autoRefreshTimer.stop();
            }
        });
    }

    private JPanel buatPanelKiri() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 14, 16, 14));
        card.setPreferredSize(new Dimension(300, 0));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JPanel titleCol = new JPanel();
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        titleCol.setOpaque(false);
        titleCol.add(TemaBloom.buatLabel("Chat Konsultasi", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP));
        infoModeLabel = TemaBloom.buatLabel("Memuat...", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        titleCol.add(infoModeLabel);
        top.add(titleCol, BorderLayout.CENTER);

        TombolBulat baruBtn = new TombolBulat("+ Baru", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 16);
        baruBtn.setPreferredSize(new Dimension(80, 32));
        baruBtn.setFont(TemaBloom.FONT_BOLD_SM);
        baruBtn.addActionListener(e -> bukaDialogChatBaru());
        top.add(baruBtn, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);

        daftarSesiPanel = new JPanel();
        daftarSesiPanel.setLayout(new BoxLayout(daftarSesiPanel, BoxLayout.Y_AXIS));
        daftarSesiPanel.setBackground(TemaBloom.CARD_WHITE);

        JScrollPane scroll = new JScrollPane(daftarSesiPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(TemaBloom.CARD_WHITE);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private JPanel buatPanelObrolan() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Header obrolan
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBloom.PINK_BORDER),
                new EmptyBorder(0, 0, 10, 0)
        ));

        headerTopikLabel = TemaBloom.buatLabel("Pilih atau buat sesi chat baru",
                new Font("Georgia", Font.BOLD, 18), TemaBloom.ROSE_DEEP);
        headerInfoLabel = TemaBloom.buatLabel("Diskusikan warna wrapping, bunga pilihan, atau request khusus dengan admin florist.",
                TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        requestTagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        requestTagsPanel.setOpaque(false);

        header.add(headerTopikLabel);
        header.add(Box.createVerticalStrut(2));
        header.add(headerInfoLabel);
        header.add(requestTagsPanel);
        card.add(header, BorderLayout.NORTH);

        // Area bubble chat
        bubblePanel = new JPanel();
        bubblePanel.setLayout(new BoxLayout(bubblePanel, BoxLayout.Y_AXIS));
        bubblePanel.setBackground(TemaBloom.BG_BLUSH);
        bubblePanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        bubbleScroll = new JScrollPane(bubblePanel);
        bubbleScroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        bubbleScroll.getViewport().setBackground(TemaBloom.BG_BLUSH);
        bubbleScroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(bubbleScroll, BorderLayout.CENTER);

        // Input pesan bawah
        JPanel inputBar = new JPanel(new BorderLayout(10, 0));
        inputBar.setOpaque(false);

        inputPesanField = TemaBloom.buatTextField("Ketik pesan untuk admin florist...");
        inputPesanField.setPreferredSize(new Dimension(0, 42));
        inputPesanField.addActionListener(e -> kirimPesanSekarang());

        kirimBtn = new TombolBulat("Kirim", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 18);
        kirimBtn.setPreferredSize(new Dimension(102, 42));
        kirimBtn.addActionListener(e -> kirimPesanSekarang());

        inputBar.add(inputPesanField, BorderLayout.CENTER);
        inputBar.add(kirimBtn, BorderLayout.EAST);
        card.add(inputBar, BorderLayout.SOUTH);

        return card;
    }

    private void muatSesiChat(boolean pilihPertama) {
        daftarSesi.clear();
        String namaUser = SesiLogin.isLoggedIn() ? SesiLogin.getNama() : "Salsa";

        try {
            User u = new User();
            u.setNamaUser(namaUser);
            u.setEmail(namaUser.toLowerCase().replace(" ", "") + "@bloomspace.com");
            u.setPassword("user123");
            try (Connection conn = KoneksiDatabase.getConnection()) {
                User saved = new UserDAO().findOrCreate(conn, u);
                currentUserId = saved.getIdUser();
            }
            daftarSesi.addAll(chatDAO.getPengajuanByUser(currentUserId));
            modeDatabase = true;
            infoModeLabel.setText("Terhubung ke MySQL");
        } catch (SQLException e) {
            modeDatabase = false;
            daftarSesi.addAll(ChatDemoStore.getByUser(namaUser));
            infoModeLabel.setText("Mode demo (tanpa MySQL)");
        }

        renderDaftarSesi();

        if (pilihPertama && !daftarSesi.isEmpty()) {
            pilihSesi(daftarSesi.get(0));
        } else if (sesiAktif == null) {
            renderBubbleKosong("Belum ada sesi chat. Klik \"+ Baru\" untuk mulai konsultasi dengan admin!");
        }
    }

    private void renderDaftarSesi() {
        daftarSesiPanel.removeAll();
        if (daftarSesi.isEmpty()) {
            JLabel kosong = TemaBloom.buatLabel("Belum ada riwayat chat.", TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
            kosong.setBorder(new EmptyBorder(12, 8, 12, 8));
            daftarSesiPanel.add(kosong);
        } else {
            for (PengajuanChat c : daftarSesi) {
                boolean aktif = sesiAktif != null && sesiAktif.getIdChat() == c.getIdChat();
                PanelBulat item = new PanelBulat(14,
                        aktif ? TemaBloom.PINK_TINT : TemaBloom.INPUT_BG,
                        aktif ? TemaBloom.ROSE_PRIMARY : TemaBloom.PINK_BORDER);
                item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
                item.setBorder(new EmptyBorder(10, 12, 10, 12));
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
                item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                JLabel topik = TemaBloom.buatLabel(c.getTopikChat(), TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
                JLabel meta = TemaBloom.buatLabel(
                        formatStatus(c.getStatusChat()) + "  |  " + c.getTanggalPengajuan().format(FMT_WAKTU),
                        TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);

                item.add(topik);
                item.add(Box.createVerticalStrut(3));
                item.add(meta);

                item.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        pilihSesi(c);
                    }
                });

                daftarSesiPanel.add(item);
                daftarSesiPanel.add(Box.createVerticalStrut(8));
            }
        }
        daftarSesiPanel.revalidate();
        daftarSesiPanel.repaint();
    }

    private void pilihSesi(PengajuanChat c) {
        this.sesiAktif = c;
        headerTopikLabel.setText(c.getTopikChat());
        String cat = (c.getCatatanTambahan() == null || c.getCatatanTambahan().isBlank())
                ? "Tidak ada catatan tambahan." : c.getCatatanTambahan();
        headerInfoLabel.setText("Status: " + formatStatus(c.getStatusChat()) + "  |  Catatan: " + cat);

        requestTagsPanel.removeAll();
        for (String w : c.getWarnaDiminta()) {
            requestTagsPanel.add(buatTag("Warna: " + w));
        }
        for (String b : c.getBungaDiminta()) {
            requestTagsPanel.add(buatTag("Bunga: " + b));
        }
        requestTagsPanel.revalidate();
        requestTagsPanel.repaint();

        renderDaftarSesi();
        muatPesanSesiAktif(true);
    }

    private void muatPesanSesiAktif(boolean scrollKeBawah) {
        if (sesiAktif == null) {
            return;
        }
        List<PesanChat> pesan;
        if (modeDatabase) {
            try {
                pesan = chatDAO.getPesanByChat(sesiAktif.getIdChat());
                chatDAO.tandaiDibaca(sesiAktif.getIdChat(), "admin");
            } catch (SQLException e) {
                pesan = sesiAktif.getDaftarPesan();
            }
        } else {
            pesan = sesiAktif.getDaftarPesan();
        }

        bubblePanel.removeAll();
        if (pesan.isEmpty()) {
            renderBubbleKosong("Belum ada pesan di sesi ini. Kirim pesan pertamamu di bawah!");
        } else {
            for (PesanChat m : pesan) {
                bubblePanel.add(buatBubble(m));
                bubblePanel.add(Box.createVerticalStrut(8));
            }
        }
        bubblePanel.revalidate();
        bubblePanel.repaint();

        if (scrollKeBawah) {
            SwingUtilities.invokeLater(() -> {
                JScrollBar bar = bubbleScroll.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            });
        }
    }

    private JPanel buatBubble(PesanChat m) {
        boolean saya = !m.isDariAdmin();
        JPanel row = new JPanel(new FlowLayout(saya ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        PanelBulat bubble = new PanelBulat(16,
                saya ? TemaBloom.PINK_TINT : TemaBloom.CARD_WHITE,
                TemaBloom.PINK_BORDER);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel sender = TemaBloom.buatLabel(saya ? "Kamu" : "Admin Florist",
                TemaBloom.FONT_SMALL, TemaBloom.ROSE_PRIMARY);
        JLabel teks = TemaBloom.buatLabel(
                "<html><div style='width:360px; padding-right:6px;'>" + TemaBloom.escapeHtml(m.getIsiPesan()) + "</div></html>",
                TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY);
        JLabel waktu = TemaBloom.buatLabel(m.getWaktuKirim().format(FMT_WAKTU),
                new Font("SansSerif", Font.PLAIN, 10), TemaBloom.TEXT_MUTED);

        bubble.add(sender);
        bubble.add(Box.createVerticalStrut(2));
        bubble.add(teks);
        bubble.add(Box.createVerticalStrut(3));
        bubble.add(waktu);
        row.add(bubble);
        return row;
    }

    private void renderBubbleKosong(String pesan) {
        bubblePanel.removeAll();
        JLabel lbl = TemaBloom.buatLabel(pesan, TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        bubblePanel.add(Box.createVerticalGlue());
        bubblePanel.add(lbl);
        bubblePanel.add(Box.createVerticalGlue());
        bubblePanel.revalidate();
        bubblePanel.repaint();
    }

    private void kirimPesanSekarang() {
        String isi = inputPesanField.getText().trim();
        if (isi.isEmpty()) {
            return;
        }
        if (sesiAktif == null) {
            bukaDialogChatBaru();
            return;
        }
        if (modeDatabase) {
            try {
                chatDAO.kirimPesan(sesiAktif.getIdChat(), isi, "user", null);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal mengirim pesan: " + e.getMessage(),
                        "Chat Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            ChatDemoStore.kirimPesan(sesiAktif.getIdChat(), isi, "user");
        }
        inputPesanField.setText("");
        muatPesanSesiAktif(true);
    }

    private void bukaDialogChatBaru() {
        JDialog dlg = new JDialog(this, "Pengajuan Chat Baru", true);
        dlg.setSize(480, 580);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(TemaBloom.BG_BLUSH);
        dlg.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(TemaBloom.BG_BLUSH);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = TemaBloom.buatLabel("Ajukan Konsultasi Buket",
                new Font("Georgia", Font.BOLD, 20), TemaBloom.ROSE_DEEP);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(12));

        JTextField topikField = TemaBloom.buatTextField("Contoh: Buket Ulang Tahun Soft Pink");
        tambahBarisDialog(panel, "Topik Chat *", topikField);

        JTextArea catatanArea = new JTextArea(2, 20);
        catatanArea.setFont(TemaBloom.FONT_BODY);
        catatanArea.setLineWrap(true);
        catatanArea.setWrapStyleWord(true);
        catatanArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane catScroll = new JScrollPane(catatanArea);
        catScroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        tambahBarisDialog(panel, "Catatan Tambahan", catScroll);

        // Pilihan Warna Pembungkus (`meminta_warna`)
        List<WarnaPembungkus> daftarWarna = muatDaftarWarna();
        JPanel warnaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        warnaPanel.setOpaque(false);
        warnaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        Map<JCheckBox, WarnaPembungkus> mapWarna = new LinkedHashMap<>();
        for (WarnaPembungkus w : daftarWarna) {
            JCheckBox cb = new JCheckBox(w.getNamaWarna());
            cb.setOpaque(false);
            cb.setFont(TemaBloom.FONT_SMALL);
            cb.setForeground(TemaBloom.TEXT_BODY);
            mapWarna.put(cb, w);
            warnaPanel.add(cb);
        }
        panel.add(TemaBloom.buatLabel("Request Warna Pembungkus (opsional)", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP));
        panel.add(warnaPanel);
        panel.add(Box.createVerticalStrut(8));

        // Pilihan Bunga (`meminta_bunga`)
        List<Bunga> daftarBunga = muatDaftarBunga();
        JComboBox<String> bungaCombo = new JComboBox<>();
        bungaCombo.addItem("- Tanpa request bunga -");
        for (Bunga b : daftarBunga) {
            bungaCombo.addItem(b.getTipeBunga() + " " + b.getWarnaBunga());
        }
        bungaCombo.setFont(TemaBloom.FONT_BODY);
        JSpinner jmlSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 50, 1));
        JPanel bungaRow = new JPanel(new BorderLayout(8, 0));
        bungaRow.setOpaque(false);
        bungaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        bungaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        bungaRow.add(bungaCombo, BorderLayout.CENTER);
        bungaRow.add(jmlSpinner, BorderLayout.EAST);
        panel.add(TemaBloom.buatLabel("Request Bunga & Jumlah Tangkai (opsional)", TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP));
        panel.add(Box.createVerticalStrut(4));
        panel.add(bungaRow);
        panel.add(Box.createVerticalStrut(10));

        JTextArea pesanArea = new JTextArea(3, 20);
        pesanArea.setFont(TemaBloom.FONT_BODY);
        pesanArea.setLineWrap(true);
        pesanArea.setWrapStyleWord(true);
        pesanArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane pScroll = new JScrollPane(pesanArea);
        pScroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        tambahBarisDialog(panel, "Pesan Pertama *", pScroll);

        TombolBulat buatBtn = new TombolBulat("Mulai Chat dengan Admin", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 18);
        buatBtn.setPreferredSize(new Dimension(220, 40));
        buatBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buatBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        buatBtn.addActionListener(e -> {
            String topik = topikField.getText().trim();
            String catatan = catatanArea.getText().trim();
            String pesanAwal = pesanArea.getText().trim();
            if (topik.isEmpty() || pesanAwal.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Topik chat dan pesan pertama wajib diisi.");
                return;
            }

            List<Integer> idWarnas = new ArrayList<>();
            List<String> namaWarnas = new ArrayList<>();
            for (Map.Entry<JCheckBox, WarnaPembungkus> en : mapWarna.entrySet()) {
                if (en.getKey().isSelected()) {
                    idWarnas.add(en.getValue().getIdWarna());
                    namaWarnas.add(en.getValue().getNamaWarna());
                }
            }

            Map<Integer, Integer> mapBunga = new LinkedHashMap<>();
            List<String> namaBungas = new ArrayList<>();
            int idxBunga = bungaCombo.getSelectedIndex();
            if (idxBunga > 0 && idxBunga - 1 < daftarBunga.size()) {
                Bunga b = daftarBunga.get(idxBunga - 1);
                int jml = (int) jmlSpinner.getValue();
                mapBunga.put(b.getIdBunga(), jml);
                namaBungas.add(b.getTipeBunga() + " " + b.getWarnaBunga() + " (" + jml + " tangkai)");
            }

            if (modeDatabase) {
                try {
                    chatDAO.buatPengajuan(currentUserId, topik, catatan, idWarnas, mapBunga, pesanAwal);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dlg, "Gagal membuat chat: " + ex.getMessage());
                    return;
                }
            } else {
                String namaUser = SesiLogin.isLoggedIn() ? SesiLogin.getNama() : "Salsa";
                ChatDemoStore.tambahPengajuan(namaUser, topik, catatan, namaWarnas, namaBungas, pesanAwal);
            }
            dlg.dispose();
            muatSesiChat(true);
        });

        panel.add(Box.createVerticalStrut(6));
        panel.add(buatBtn);
        dlg.add(new JScrollPane(panel), BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void tambahBarisDialog(JPanel parent, String label, JComponent comp) {
        JLabel lbl = TemaBloom.buatLabel(label, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp instanceof JScrollPane ? 70 : 36));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        parent.add(comp);
        parent.add(Box.createVerticalStrut(10));
    }

    private List<WarnaPembungkus> muatDaftarWarna() {
        try {
            return new WarnaPembungkusDAO().findAll();
        } catch (Exception e) {
            List<WarnaPembungkus> demo = new ArrayList<>();
            demo.add(new WarnaPembungkus(1, "Soft Pink", "#F8BBD0"));
            demo.add(new WarnaPembungkus(2, "Putih", "#FFFFFF"));
            demo.add(new WarnaPembungkus(3, "Krem", "#F5E6D3"));
            demo.add(new WarnaPembungkus(4, "Lavender", "#D1C4E9"));
            return demo;
        }
    }

    private List<Bunga> muatDaftarBunga() {
        try {
            return new BungaDAO().findAll();
        } catch (Exception e) {
            List<Bunga> demo = new ArrayList<>();
            demo.add(new Bunga(1, "Mawar", "Pink", 12000, 40));
            demo.add(new Bunga(2, "Tulip", "Pink", 18000, 25));
            demo.add(new Bunga(3, "Lily", "Pink", 22000, 18));
            demo.add(new Bunga(4, "Sunflower", "Kuning", 15000, 20));
            return demo;
        }
    }

    private JLabel buatTag(String text) {
        JLabel lbl = TemaBloom.buatLabel(text, TemaBloom.FONT_SMALL, TemaBloom.ROSE_DEEP);
        lbl.setOpaque(true);
        lbl.setBackground(TemaBloom.PINK_TINT);
        lbl.setBorder(new EmptyBorder(3, 8, 3, 8));
        return lbl;
    }

    private static String formatStatus(String st) {
        if (st == null || st.isBlank()) {
            return "Baru";
        }
        String l = st.trim().toLowerCase();
        return Character.toUpperCase(l.charAt(0)) + l.substring(1);
    }
}
