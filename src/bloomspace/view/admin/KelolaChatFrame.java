package bloomspace.view.admin;

import bloomspace.dao.ChatDAO;
import bloomspace.model.PengajuanChat;
import bloomspace.model.PesanChat;
import bloomspace.util.ChatDemoStore;
import bloomspace.view.component.PanelBulat;
import bloomspace.view.component.TemaBloom;
import bloomspace.view.component.TombolBulat;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Inbox Chat Admin untuk menangani `pengajuan_chat` dari customer.
 * Menampilkan topik, catatan, request warna (`meminta_warna`), request bunga
 * (`meminta_bunga`), bubble obrolan (`pesan_chat`), form balas, dan tombol Tandai Selesai.
 */
public class KelolaChatFrame extends JFrame {

    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final ChatDAO chatDAO = new ChatDAO();
    private final List<PengajuanChat> daftarSesi = new ArrayList<>();

    private boolean modeDatabase = true;
    private PengajuanChat sesiAktif;
    private Timer autoRefreshTimer;

    private JLabel infoModeLabel;
    private JPanel daftarSesiPanel;
    private JLabel headerTopikLabel;
    private JLabel headerInfoLabel;
    private JPanel requestTagsPanel;
    private JPanel bubblePanel;
    private JScrollPane bubbleScroll;
    private JTextField balasanField;
    private TombolBulat selesaiBtn;

    public KelolaChatFrame() {
        setTitle("BloomSpace Admin - Inbox Chat Customer");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(TemaBloom.BG_BLUSH);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setBackground(TemaBloom.BG_BLUSH);
        body.setBorder(new EmptyBorder(18, 28, 22, 28));

        body.add(buatPanelKiri(), BorderLayout.WEST);
        body.add(buatPanelObrolan(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        muatSemuaSesi(true);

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
        left.add(TemaBloom.buatLabel("Inbox Chat Customer", new Font("Georgia", Font.BOLD, 22), TemaBloom.ROSE_DEEP));
        infoModeLabel = TemaBloom.buatLabel("Memuat pesan masuk...", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        left.add(Box.createVerticalStrut(2));
        left.add(infoModeLabel);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        TombolBulat refreshBtn = new TombolBulat("Muat Ulang", TemaBloom.CARD_WHITE, TemaBloom.PINK_TINT,
                TemaBloom.ROSE_DEEP, TemaBloom.PINK_BORDER, 18);
        refreshBtn.setPreferredSize(new Dimension(110, 34));
        refreshBtn.addActionListener(e -> muatSemuaSesi(false));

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

    private JPanel buatPanelKiri() {
        PanelBulat card = new PanelBulat(20, TemaBloom.CARD_WHITE, TemaBloom.PINK_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 14, 16, 14));
        card.setPreferredSize(new Dimension(320, 0));

        card.add(TemaBloom.buatLabel("Daftar Pengajuan Chat", TemaBloom.FONT_SECTION, TemaBloom.ROSE_DEEP),
                BorderLayout.NORTH);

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

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBloom.PINK_BORDER),
                new EmptyBorder(0, 0, 10, 0)
        ));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        headerTopikLabel = TemaBloom.buatLabel("Pilih sesi chat di sebelah kiri",
                new Font("Georgia", Font.BOLD, 18), TemaBloom.ROSE_DEEP);
        headerInfoLabel = TemaBloom.buatLabel(" ", TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);
        requestTagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        requestTagsPanel.setOpaque(false);
        left.add(headerTopikLabel);
        left.add(Box.createVerticalStrut(2));
        left.add(headerInfoLabel);
        left.add(requestTagsPanel);
        header.add(left, BorderLayout.CENTER);

        selesaiBtn = new TombolBulat("Tandai Selesai", TemaBloom.GREEN_BG, new Color(200, 232, 210),
                TemaBloom.GREEN_FG, TemaBloom.PINK_BORDER, 16);
        selesaiBtn.setPreferredSize(new Dimension(126, 34));
        selesaiBtn.setFont(TemaBloom.FONT_BOLD_SM);
        selesaiBtn.addActionListener(e -> tandaiSelesai());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(selesaiBtn);
        header.add(btnWrap, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        bubblePanel = new JPanel();
        bubblePanel.setLayout(new BoxLayout(bubblePanel, BoxLayout.Y_AXIS));
        bubblePanel.setBackground(TemaBloom.BG_BLUSH);
        bubblePanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        bubbleScroll = new JScrollPane(bubblePanel);
        bubbleScroll.setBorder(BorderFactory.createLineBorder(TemaBloom.PINK_BORDER, 1, true));
        bubbleScroll.getViewport().setBackground(TemaBloom.BG_BLUSH);
        bubbleScroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(bubbleScroll, BorderLayout.CENTER);

        JPanel inputBar = new JPanel(new BorderLayout(10, 0));
        inputBar.setOpaque(false);

        balasanField = TemaBloom.buatTextField("Ketik balasan admin untuk customer...");
        balasanField.setPreferredSize(new Dimension(0, 42));
        balasanField.addActionListener(e -> kirimBalasan());

        TombolBulat kirimBtn = new TombolBulat("Kirim Balasan", TemaBloom.ROSE_PRIMARY, TemaBloom.ROSE_HOVER,
                Color.WHITE, null, 18);
        kirimBtn.setPreferredSize(new Dimension(128, 42));
        kirimBtn.addActionListener(e -> kirimBalasan());

        inputBar.add(balasanField, BorderLayout.CENTER);
        inputBar.add(kirimBtn, BorderLayout.EAST);
        card.add(inputBar, BorderLayout.SOUTH);

        return card;
    }

    private void muatSemuaSesi(boolean pilihPertama) {
        daftarSesi.clear();
        try {
            daftarSesi.addAll(chatDAO.getSemuaPengajuan());
            modeDatabase = true;
            infoModeLabel.setText("Terhubung ke database MySQL (" + daftarSesi.size() + " sesi chat).");
        } catch (SQLException e) {
            modeDatabase = false;
            daftarSesi.addAll(ChatDemoStore.getAll());
            infoModeLabel.setText("Mode demo (MySQL belum aktif) - sinkron dengan Chat Customer.");
        }

        renderDaftarSesi();

        if (pilihPertama && !daftarSesi.isEmpty()) {
            pilihSesi(daftarSesi.get(0));
        } else if (sesiAktif != null) {
            for (PengajuanChat c : daftarSesi) {
                if (c.getIdChat() == sesiAktif.getIdChat()) {
                    pilihSesi(c);
                    return;
                }
            }
        }
    }

    private void renderDaftarSesi() {
        daftarSesiPanel.removeAll();
        if (daftarSesi.isEmpty()) {
            daftarSesiPanel.add(TemaBloom.buatLabel("Belum ada chat masuk dari customer.",
                    TemaBloom.FONT_BODY, TemaBloom.TEXT_MUTED));
        } else {
            for (PengajuanChat c : daftarSesi) {
                boolean aktif = sesiAktif != null && sesiAktif.getIdChat() == c.getIdChat();
                PanelBulat item = new PanelBulat(14,
                        aktif ? TemaBloom.PINK_TINT : TemaBloom.INPUT_BG,
                        aktif ? TemaBloom.ROSE_PRIMARY : TemaBloom.PINK_BORDER);
                item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
                item.setBorder(new EmptyBorder(10, 12, 10, 12));
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
                item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                String judul = c.getNamaUser() + (c.getBelumDibaca() > 0 ? "  (" + c.getBelumDibaca() + " baru)" : "");
                JLabel nama = TemaBloom.buatLabel(judul, TemaBloom.FONT_BOLD_SM, TemaBloom.ROSE_DEEP);
                JLabel topik = TemaBloom.buatLabel(c.getTopikChat(), TemaBloom.FONT_BODY, TemaBloom.TEXT_BODY);
                JLabel meta = TemaBloom.buatLabel(
                        formatStatus(c.getStatusChat()) + "  |  " + c.getTanggalPengajuan().format(FMT_WAKTU),
                        TemaBloom.FONT_SMALL, TemaBloom.TEXT_MUTED);

                item.add(nama);
                item.add(Box.createVerticalStrut(2));
                item.add(topik);
                item.add(Box.createVerticalStrut(2));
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
                ? "-" : c.getCatatanTambahan();
        headerInfoLabel.setText("Dari: " + c.getNamaUser() + "  |  Status: "
                + formatStatus(c.getStatusChat()) + "  |  Catatan: " + cat);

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
                chatDAO.tandaiDibaca(sesiAktif.getIdChat(), "user");
                sesiAktif.setBelumDibaca(0);
            } catch (SQLException e) {
                pesan = sesiAktif.getDaftarPesan();
            }
        } else {
            pesan = sesiAktif.getDaftarPesan();
        }

        bubblePanel.removeAll();
        for (PesanChat m : pesan) {
            bubblePanel.add(buatBubble(m));
            bubblePanel.add(Box.createVerticalStrut(8));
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
        boolean dariAdmin = m.isDariAdmin();
        JPanel row = new JPanel(new FlowLayout(dariAdmin ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        PanelBulat bubble = new PanelBulat(16,
                dariAdmin ? TemaBloom.PINK_TINT : TemaBloom.CARD_WHITE,
                TemaBloom.PINK_BORDER);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel sender = TemaBloom.buatLabel(dariAdmin ? "Admin (Kamu)" : sesiAktif.getNamaUser(),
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

    private void kirimBalasan() {
        if (sesiAktif == null) {
            return;
        }
        String isi = balasanField.getText().trim();
        if (isi.isEmpty()) {
            return;
        }
        if (modeDatabase) {
            try {
                chatDAO.kirimPesan(sesiAktif.getIdChat(), isi, "admin", null);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal mengirim balasan: " + e.getMessage());
                return;
            }
        } else {
            ChatDemoStore.kirimPesan(sesiAktif.getIdChat(), isi, "admin");
        }
        sesiAktif.setStatusChat("dibalas");
        balasanField.setText("");
        muatPesanSesiAktif(true);
        renderDaftarSesi();
    }

    private void tandaiSelesai() {
        if (sesiAktif == null) {
            return;
        }
        if (modeDatabase) {
            try {
                chatDAO.ubahStatusChat(sesiAktif.getIdChat(), "selesai");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui status: " + e.getMessage());
                return;
            }
        } else {
            ChatDemoStore.ubahStatus(sesiAktif.getIdChat(), "selesai");
        }
        sesiAktif.setStatusChat("selesai");
        pilihSesi(sesiAktif);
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
