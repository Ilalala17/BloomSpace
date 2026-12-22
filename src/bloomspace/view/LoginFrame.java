package bloomspace.view;

import bloomspace.dao.AdminDAO;
import bloomspace.dao.UserDAO;
import bloomspace.model.Admin;
import bloomspace.model.User;
import bloomspace.util.SesiLogin;
import bloomspace.view.admin.DashboardAdminFrame;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Halaman Login terpadu BloomSpace untuk User (Customer) dan Admin (Florist).
 * Bernuansa Soft Pink estetik yang serasi dengan MenuUtamaFrame.
 *
 * Akun demo sementara (sebelum AdminDAO / CustomerDAO terhubung ke database):
 * - User  : user@bloomspace.com (atau "salsa") | Password: user123
 * - Admin : admin (atau "admin@bloomspace.com") | Password: admin123
 */
public class LoginFrame extends JFrame {

    public enum Role {
        USER,
        ADMIN
    }

    // ================= PALET WARNA SOFT PINK ESTETIK =================
    private static final Color BG_BLUSH        = new Color(255, 245, 247); // #FFF5F7
    private static final Color CARD_WHITE      = new Color(255, 255, 255); // #FFFFFF
    private static final Color PINK_TINT       = new Color(252, 231, 236); // #FCE7EC
    private static final Color PINK_HERO_START = new Color(255, 240, 244); // #FFF0F4
    private static final Color PINK_HERO_END   = new Color(251, 224, 232); // #FBE0E8
    private static final Color PINK_BORDER     = new Color(243, 206, 217); // #F3CED9
    private static final Color ROSE_PRIMARY    = new Color(217, 124, 147); // #D97C93
    private static final Color ROSE_HOVER      = new Color(199, 102, 126); // #C7667E
    private static final Color ROSE_DEEP       = new Color(143, 74, 92);   // #8F4A5C
    private static final Color TEXT_BODY       = new Color(98, 73, 80);    // #624950
    private static final Color TEXT_MUTED      = new Color(156, 126, 134); // #9C7E86
    private static final Color ERROR_ROSE      = new Color(184, 62, 85);   // #B83E55
    private static final Color INPUT_BG        = new Color(255, 250, 252); // #FFFAFC

    // ================= TIPOGRAFI =================
    private static final Font FONT_BRAND    = new Font("Georgia", Font.BOLD, 24);
    private static final Font FONT_HEADING  = new Font("Georgia", Font.BOLD, 26);
    private static final Font FONT_SUB      = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_LABEL    = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_INPUT    = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_BTN      = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_SMALL    = new Font("SansSerif", Font.PLAIN, 11);

    // ================= PENYIMPANAN AKUN DEMO SEMENTARA =================
    private static final Map<String, String[]> DEMO_USERS = new HashMap<>();
    private static final Map<String, String[]> DEMO_ADMINS = new HashMap<>();

    static {
        // key -> {password, displayName}
        DEMO_USERS.put("user@bloomspace.com", new String[]{"user123", "Salsa"});
        DEMO_USERS.put("salsa", new String[]{"user123", "Salsa"});
        DEMO_ADMINS.put("admin", new String[]{"admin123", "Admin Florist"});
        DEMO_ADMINS.put("admin@bloomspace.com", new String[]{"admin123", "Admin Florist"});
    }

    private Role activeRole;
    private final MenuUtamaFrame parentHome;

    // UI Components
    private RoundedButton tabUserBtn;
    private RoundedButton tabAdminBtn;
    private JLabel roleHeading;
    private JLabel roleSubtitle;
    private JLabel identifierLabel;
    private JLabel demoHintLabel;
    private JLabel errorLabel;
    private JTextField identifierField;
    private JPasswordField passwordField;
    private JButton togglePassBtn;
    private RoundedButton loginBtn;
    private JPanel registerRow;
    private boolean passwordVisible = false;

    public LoginFrame() {
        this(Role.USER, null);
    }

    public LoginFrame(Role initialRole) {
        this(initialRole, null);
    }

    public LoginFrame(Role initialRole, MenuUtamaFrame parentHome) {
        this.activeRole = initialRole != null ? initialRole : Role.USER;
        this.parentHome = parentHome;

        setTitle("BloomSpace - Masuk Akun");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 620);
        setMinimumSize(new Dimension(880, 580));
        setLocationRelativeTo(parentHome);
        getContentPane().setBackground(BG_BLUSH);
        setLayout(new GridBagLayout());

        RoundedPanel shell = new RoundedPanel(28, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        shell.setLayout(new GridBagLayout());
        shell.setPreferredSize(new Dimension(860, 520));
        shell.setBorder(new EmptyBorder(16, 16, 16, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.46;
        gbc.insets = new Insets(0, 0, 0, 12);
        shell.add(createLeftVisualPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.54;
        gbc.insets = new Insets(0, 12, 0, 0);
        shell.add(createRightFormPanel(), gbc);

        add(shell);

        applyRoleUI(this.activeRole);
    }

    // ================= PANEL KIRI (VISUAL SOFT PINK + FOTO) =================
    private JPanel createLeftVisualPanel() {
        RoundedPanel left = new RoundedPanel(22, PINK_HERO_START, PINK_HERO_END, PINK_BORDER);
        left.setLayout(new BorderLayout(0, 14));
        left.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Brand Header
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.add(new FlowerEmblem(34));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel title = new JLabel("BloomSpace");
        title.setFont(FONT_BRAND);
        title.setForeground(ROSE_DEEP);

        JLabel sub = new JLabel("Florist & Custom Bouquet");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 10));
        sub.setForeground(TEXT_MUTED);

        brandText.add(title);
        brandText.add(sub);
        brandRow.add(brandText);
        left.add(brandRow, BorderLayout.NORTH);

        // Center Photo
        RoundedPanel photoFrame = new RoundedPanel(20, CARD_WHITE, CARD_WHITE, PINK_BORDER);
        photoFrame.setLayout(new BorderLayout());
        photoFrame.setBorder(new EmptyBorder(8, 8, 8, 8));

        RoundedImagePanel img = new RoundedImagePanel("Assets/Bouquet-jadi/lily-rose.jpeg", 14);
        photoFrame.add(img, BorderLayout.CENTER);
        left.add(photoFrame, BorderLayout.CENTER);

        // Bottom Quote
        JPanel quotePanel = new JPanel();
        quotePanel.setLayout(new BoxLayout(quotePanel, BoxLayout.Y_AXIS));
        quotePanel.setOpaque(false);

        JLabel quoteTitle = new JLabel("Rangkai kebahagiaan dalam setiap kelopak.");
        quoteTitle.setFont(new Font("Georgia", Font.BOLD, 14));
        quoteTitle.setForeground(ROSE_DEEP);

        JLabel quoteSub = new JLabel("<html><div style='width:300px;'>Masuk sebagai customer untuk memesan buket favorit, atau sebagai admin untuk mengelola katalog dan pesanan toko.</div></html>");
        quoteSub.setFont(FONT_SMALL);
        quoteSub.setForeground(TEXT_BODY);

        quotePanel.add(quoteTitle);
        quotePanel.add(Box.createVerticalStrut(4));
        quotePanel.add(quoteSub);
        left.add(quotePanel, BorderLayout.SOUTH);

        return left;
    }

    // ================= PANEL KANAN (FORM LOGIN USER / ADMIN) =================
    private JPanel createRightFormPanel() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(10, 22, 12, 22));

        // Top back link
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton backBtn = new JButton("<- Kembali ke Beranda");
        backBtn.setFont(FONT_SMALL);
        backBtn.setForeground(TEXT_MUTED);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                backBtn.setForeground(ROSE_DEEP);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                backBtn.setForeground(TEXT_MUTED);
            }
        });
        backBtn.addActionListener(e -> dispose());
        topRow.add(backBtn, BorderLayout.WEST);

        // Role Segmented Switcher
        RoundedPanel tabContainer = new RoundedPanel(20, PINK_TINT, PINK_TINT, PINK_BORDER);
        tabContainer.setLayout(new GridLayout(1, 2, 6, 0));
        tabContainer.setBorder(new EmptyBorder(4, 4, 4, 4));
        tabContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tabContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        tabUserBtn = new RoundedButton("User / Customer", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 16);
        tabAdminBtn = new RoundedButton("Admin / Florist", PINK_TINT, CARD_WHITE, ROSE_DEEP, null, 16);

        tabUserBtn.addActionListener(e -> applyRoleUI(Role.USER));
        tabAdminBtn.addActionListener(e -> applyRoleUI(Role.ADMIN));

        tabContainer.add(tabUserBtn);
        tabContainer.add(tabAdminBtn);

        // Heading
        roleHeading = new JLabel("Selamat Datang");
        roleHeading.setFont(FONT_HEADING);
        roleHeading.setForeground(ROSE_DEEP);
        roleHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        roleSubtitle = new JLabel("Masuk untuk memesan buket pilihanmu.");
        roleSubtitle.setFont(FONT_SUB);
        roleSubtitle.setForeground(TEXT_MUTED);
        roleSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Identifier Input
        identifierLabel = new JLabel("Email atau Username");
        identifierLabel.setFont(FONT_LABEL);
        identifierLabel.setForeground(ROSE_DEEP);
        identifierLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        identifierField = createStyledTextField();
        identifierField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password Input + Toggle Show/Hide
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(FONT_LABEL);
        passwordLabel.setForeground(ROSE_DEEP);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel passWrap = new RoundedPanel(14, INPUT_BG, INPUT_BG, PINK_BORDER);
        passWrap.setLayout(new BorderLayout(4, 0));
        passWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passWrap.setPreferredSize(new Dimension(360, 42));
        passWrap.setBorder(new EmptyBorder(0, 12, 0, 8));
        passWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(FONT_INPUT);
        passwordField.setForeground(TEXT_BODY);
        passwordField.setCaretColor(ROSE_DEEP);
        passwordField.setOpaque(false);
        passwordField.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        passwordField.addActionListener(e -> handleLogin());

        togglePassBtn = new JButton("Lihat");
        togglePassBtn.setFont(FONT_SMALL);
        togglePassBtn.setForeground(ROSE_PRIMARY);
        togglePassBtn.setContentAreaFilled(false);
        togglePassBtn.setBorderPainted(false);
        togglePassBtn.setFocusPainted(false);
        togglePassBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        togglePassBtn.addActionListener(e -> togglePasswordVisibility());

        passWrap.add(passwordField, BorderLayout.CENTER);
        passWrap.add(togglePassBtn, BorderLayout.EAST);

        // Error Label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(FONT_SMALL);
        errorLabel.setForeground(ERROR_ROSE);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login Button
        loginBtn = new RoundedButton("Masuk sebagai User", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 20);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setPreferredSize(new Dimension(360, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        // Demo Credentials Box
        RoundedPanel hintBox = new RoundedPanel(14, PINK_TINT, PINK_TINT, PINK_BORDER);
        hintBox.setLayout(new BorderLayout());
        hintBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        hintBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        hintBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        demoHintLabel = new JLabel("");
        demoHintLabel.setFont(FONT_SMALL);
        demoHintLabel.setForeground(ROSE_DEEP);
        hintBox.add(demoHintLabel, BorderLayout.CENTER);

        // Register link (User tab only)
        registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        registerRow.setOpaque(false);
        registerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel askReg = new JLabel("Belum punya akun?");
        askReg.setFont(FONT_SMALL);
        askReg.setForeground(TEXT_MUTED);

        JButton regBtn = new JButton("Daftar sekarang");
        regBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        regBtn.setForeground(ROSE_PRIMARY);
        regBtn.setContentAreaFilled(false);
        regBtn.setBorderPainted(false);
        regBtn.setFocusPainted(false);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regBtn.addActionListener(e -> openRegisterDialog());

        registerRow.add(askReg);
        registerRow.add(regBtn);

        // Assemble
        right.add(topRow);
        right.add(Box.createVerticalStrut(16));
        right.add(tabContainer);
        right.add(Box.createVerticalStrut(24));
        right.add(roleHeading);
        right.add(Box.createVerticalStrut(4));
        right.add(roleSubtitle);
        right.add(Box.createVerticalStrut(20));
        right.add(identifierLabel);
        right.add(Box.createVerticalStrut(6));
        right.add(identifierField);
        right.add(Box.createVerticalStrut(14));
        right.add(passwordLabel);
        right.add(Box.createVerticalStrut(6));
        right.add(passWrap);
        right.add(Box.createVerticalStrut(6));
        right.add(errorLabel);
        right.add(Box.createVerticalStrut(8));
        right.add(loginBtn);
        right.add(Box.createVerticalStrut(16));
        right.add(hintBox);
        right.add(Box.createVerticalStrut(12));
        right.add(registerRow);
        right.add(Box.createVerticalGlue());

        return right;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Shape round = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(INPUT_BG);
                g2.fill(round);
                g2.setColor(isFocusOwner() ? ROSE_PRIMARY : PINK_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(round);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_BODY);
        field.setCaretColor(ROSE_DEEP);
        field.setBorder(new EmptyBorder(10, 12, 10, 12));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(360, 42));
        field.addActionListener(e -> passwordField.requestFocusInWindow());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
        return field;
    }

    private void applyRoleUI(Role role) {
        this.activeRole = role;
        errorLabel.setText(" ");

        if (role == Role.USER) {
            tabUserBtn.setStyle(ROSE_PRIMARY, ROSE_HOVER, Color.WHITE);
            tabAdminBtn.setStyle(PINK_TINT, CARD_WHITE, ROSE_DEEP);

            roleHeading.setText("Selamat Datang Kembali");
            roleSubtitle.setText("Masuk sebagai customer untuk memesan buket favoritmu.");
            identifierLabel.setText("Email atau Username");
            loginBtn.setText("Masuk sebagai User");
            demoHintLabel.setText("<html><b>Akun Demo User:</b> user@bloomspace.com  |  Password: user123</html>");
            registerRow.setVisible(true);
        } else {
            tabAdminBtn.setStyle(ROSE_PRIMARY, ROSE_HOVER, Color.WHITE);
            tabUserBtn.setStyle(PINK_TINT, CARD_WHITE, ROSE_DEEP);

            roleHeading.setText("Portal Admin Florist");
            roleSubtitle.setText("Kelola katalog buket, stok bunga, promo, dan pesanan.");
            identifierLabel.setText("Username / Email Admin");
            loginBtn.setText("Masuk sebagai Admin");
            demoHintLabel.setText("<html><b>Akun Demo Admin:</b> admin  |  Password: admin123</html>");
            registerRow.setVisible(false);
        }

        revalidate();
        repaint();
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        passwordField.setEchoChar(passwordVisible ? (char) 0 : '\u2022');
        togglePassBtn.setText(passwordVisible ? "Sembunyi" : "Lihat");
    }

    private void handleLogin() {
        String id = identifierField.getText().trim().toLowerCase();
        String pass = new String(passwordField.getPassword());

        if (id.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Email/username dan password wajib diisi.");
            return;
        }

        if (activeRole == Role.USER) {
            String displayName = null;
            int idUser = 0;
            try {
                User uDb = new UserDAO().login(id, pass);
                if (uDb != null) {
                    displayName = uDb.getNamaUser();
                    idUser = uDb.getIdUser();
                } else {
                    String[] demo = DEMO_USERS.get(id);
                    if (demo != null && demo[0].equals(pass)) {
                        displayName = demo[1];
                    }
                }
            } catch (Exception e) {
                String[] demo = DEMO_USERS.get(id);
                if (demo != null && demo[0].equals(pass)) {
                    displayName = demo[1];
                }
            }

            if (displayName == null) {
                errorLabel.setText("Email/username atau password user tidak sesuai.");
                return;
            }

            SesiLogin.login(idUser, displayName, "USER");
            errorLabel.setText(" ");
            JOptionPane.showMessageDialog(
                this,
                "Halo, " + displayName + "! Selamat berbelanja buket cantik di BloomSpace.",
                "Login Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

            if (parentHome != null) {
                parentHome.setLoggedInUser(displayName, "USER");
            }
            dispose();
        } else {
            String adminName = null;
            int idAdmin = 0;
            try {
                AdminDAO adminDAO = new AdminDAO();
                Admin aDb = adminDAO.login(id, pass);
                if (aDb != null) {
                    adminName = aDb.getNamaAdmin();
                    idAdmin = aDb.getIdAdmin();
                } else if (!adminDAO.adaAdminDiDatabase()) {
                    String[] demo = DEMO_ADMINS.get(id);
                    if (demo != null && demo[0].equals(pass)) {
                        adminName = demo[1];
                    }
                }
            } catch (Exception e) {
                String[] demo = DEMO_ADMINS.get(id);
                if (demo != null && demo[0].equals(pass)) {
                    adminName = demo[1];
                }
            }

            if (adminName == null) {
                errorLabel.setText("Username atau password admin tidak sesuai.");
                return;
            }

            SesiLogin.login(idAdmin, adminName, "ADMIN");
            errorLabel.setText(" ");
            new DashboardAdminFrame(adminName).setVisible(true);
            dispose();
        }
    }

    // ================= DIALOG DAFTAR AKUN USER =================
    private void openRegisterDialog() {
        JDialog dlg = new JDialog(this, "Daftar Akun Customer", true);
        dlg.setSize(400, 420);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_BLUSH);
        dlg.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_BLUSH);
        panel.setBorder(new EmptyBorder(24, 28, 22, 28));

        JLabel title = new JLabel("Buat Akun BloomSpace");
        title.setFont(new Font("Georgia", Font.BOLD, 20));
        title.setForeground(ROSE_DEEP);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Isi data singkat untuk mulai memesan buket.");
        sub.setFont(FONT_SMALL);
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField namaField = createStyledTextField();
        namaField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField emailField = createStyledTextField();
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField regPassField = new JPasswordField();
        regPassField.setFont(FONT_INPUT);
        regPassField.setForeground(TEXT_BODY);
        regPassField.setBackground(INPUT_BG);
        regPassField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PINK_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        regPassField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        regPassField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel regError = new JLabel(" ");
        regError.setFont(FONT_SMALL);
        regError.setForeground(ERROR_ROSE);
        regError.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton submit = new RoundedButton("Daftar Akun", ROSE_PRIMARY, ROSE_HOVER, Color.WHITE, null, 18);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(e -> {
            String nama = namaField.getText().trim();
            String email = emailField.getText().trim().toLowerCase();
            String pass = new String(regPassField.getPassword());

            if (nama.isEmpty() || email.isEmpty() || pass.length() < 4) {
                regError.setText("Lengkapi semua field (password min. 4 karakter).");
                return;
            }
            try {
                new UserDAO().register(nama, email, pass);
            } catch (java.sql.SQLException ex) {
                if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("terdaftar")) {
                    regError.setText("Email sudah terdaftar di database.");
                    return;
                }
                // Bila MySQL belum aktif, simpan ke akun demo sementara
            }
            DEMO_USERS.put(email, new String[]{pass, nama});
            identifierField.setText(email);
            passwordField.setText(pass);
            dlg.dispose();
            JOptionPane.showMessageDialog(
                this,
                "Akun " + nama + " berhasil dibuat! Silakan klik Masuk sebagai User.",
                "Registrasi Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(18));
        panel.add(makeFieldLabel("Nama Lengkap"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(namaField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFieldLabel("Email"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(emailField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFieldLabel("Password"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(regPassField);
        panel.add(Box.createVerticalStrut(6));
        panel.add(regError);
        panel.add(Box.createVerticalStrut(8));
        panel.add(submit);

        dlg.add(panel, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(ROSE_DEEP);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private static BufferedImage loadAssetImage(String relativePath) {
        String[] candidates = {
            relativePath,
            "BloomSpace/" + relativePath,
            "../" + relativePath
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                try {
                    return ImageIO.read(f);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    // ================= KOMPONEN CUSTOM SWING =================
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color colorStart;
        private final Color colorEnd;
        private final Color borderColor;

        RoundedPanel(int radius, Color colorStart, Color colorEnd, Color borderColor) {
            this.radius = radius;
            this.colorStart = colorStart;
            this.colorEnd = colorEnd;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape round = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, radius, radius);

            if (colorStart.equals(colorEnd)) {
                g2.setColor(colorStart);
            } else {
                g2.setPaint(new GradientPaint(0, 0, colorStart, w, h, colorEnd));
            }
            g2.fill(round);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private final Color borderColor;
        private final int radius;
        private boolean hovered = false;

        RoundedButton(String text, Color normalBg, Color hoverBg, Color fg, Color borderColor, int radius) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;
            this.radius = radius;

            setFont(FONT_BTN);
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setStyle(Color normalBg, Color hoverBg, Color fg) {
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Shape round = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(hovered ? hoverBg : normalBg);
            g2.fill(round);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedImagePanel extends JPanel {
        private final BufferedImage image;
        private final int radius;

        RoundedImagePanel(String assetPath, int radius) {
            this.image = loadAssetImage(assetPath);
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w, h, radius, radius);
            g2.setClip(clip);

            if (image != null) {
                double scaleX = (double) w / image.getWidth();
                double scaleY = (double) h / image.getHeight();
                double scale = Math.max(scaleX, scaleY);
                int drawW = (int) Math.round(image.getWidth() * scale);
                int drawH = (int) Math.round(image.getHeight() * scale);
                int drawX = (w - drawW) / 2;
                int drawY = (h - drawH) / 2;
                g2.drawImage(image, drawX, drawY, drawW, drawH, null);
            } else {
                g2.setPaint(new GradientPaint(0, 0, PINK_TINT, w, h, PINK_HERO_END));
                g2.fillRect(0, 0, w, h);
            }

            g2.dispose();
        }
    }

    private static class FlowerEmblem extends JComponent {
        private final int size;

        FlowerEmblem(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double cx = getWidth() / 2.0;
            double cy = getHeight() / 2.0;
            double r = size * 0.44;

            g2.setColor(PINK_TINT);
            g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

            g2.setColor(ROSE_PRIMARY);
            double petalR = size * 0.14;
            double dist = size * 0.17;
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(i * 72 - 90);
                double px = cx + Math.cos(angle) * dist;
                double py = cy + Math.sin(angle) * dist;
                g2.fill(new Ellipse2D.Double(px - petalR, py - petalR, petalR * 2, petalR * 2));
            }

            g2.setColor(new Color(255, 240, 244));
            double cR = size * 0.09;
            g2.fill(new Ellipse2D.Double(cx - cR, cy - cR, cR * 2, cR * 2));
            g2.dispose();
        }
    }
}
