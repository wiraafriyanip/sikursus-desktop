package view;

import dao.UserProfileDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.text.JTextComponent;
import model.User;
import model.UserProfile;
import util.UserSession;

/** Halaman profil untuk akun yang sedang login. */
public class UserProfileFrame extends JFrame {

    private static final Color NAVY = new Color(19, 48, 63);
    private static final Color TEAL = new Color(10, 151, 119);
    private static final Color BG = new Color(243, 247, 246);
    private static final Color MUTED = new Color(112, 132, 140);
    private static final Color LINE = new Color(218, 230, 228);
    private static final Color TEXT = new Color(35, 58, 68);
    private static final int MAX_PHOTO_BYTES = 2 * 1024 * 1024;

    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final DashboardFrame dashboard;
    private UserProfile currentProfile;
    private byte[] photoBytes;

    private JLabel lblAvatar;
    private JLabel lblAccountName;
    private JLabel lblRole;
    private JLabel lblAccountStatus;
    private JTextField txtNamaLengkap;
    private JTextField txtUsername;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;
    private JButton btnPilihFoto;
    private JButton btnHapusFoto;
    private JButton btnSimpanProfil;
    private JButton btnGantiPassword;

    public UserProfileFrame(DashboardFrame dashboard) {
        this.dashboard = dashboard;
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1080, 710);
        setLocationRelativeTo(dashboard);
        buildInterface();
        loadProfile();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel title = new JLabel("PROFIL SAYA");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JLabel subtitle = new JLabel(
                "Kelola informasi akun dan keamanan akses SIKURSUS");
        subtitle.setForeground(new Color(202, 224, 226));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BG);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel accountCard = buildAccountCard();
        JPanel rightColumn = new JPanel();
        rightColumn.setOpaque(false);
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel profileCard = buildProfileCard();
        JPanel passwordCard = buildPasswordCard();
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightColumn.add(profileCard);
        rightColumn.add(Box.createVerticalStrut(14));
        rightColumn.add(passwordCard);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.34;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 0, 16);
        content.add(accountCard, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.66;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(rightColumn, gbc);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        root.add(scrollPane, BorderLayout.CENTER);

        JLabel footer = new JLabel("SIKURSUS Desktop  •  Pengaturan Akun");
        footer.setForeground(MUTED);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 10));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildAccountCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        JLabel section = sectionTitle("INFORMASI AKUN");
        GridBagConstraints gbc = constraints(0, 0, 1.0, 0);
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(section, gbc);

        lblAvatar = new JLabel("FOTO PROFIL", SwingConstants.CENTER);
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(new Color(230, 242, 239));
        lblAvatar.setForeground(TEAL);
        lblAvatar.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblAvatar.setPreferredSize(new Dimension(150, 150));
        lblAvatar.setMinimumSize(new Dimension(150, 150));
        lblAvatar.setBorder(BorderFactory.createLineBorder(LINE));
        gbc = constraints(0, 1, 0, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(lblAvatar, gbc);

        btnPilihFoto = createButton("PILIH FOTO", TEAL, Color.WHITE);
        btnHapusFoto = createButton("HAPUS FOTO", new Color(238, 243, 244), NAVY);
        JPanel photoButtons = new JPanel();
        photoButtons.setOpaque(false);
        photoButtons.setLayout(new BoxLayout(photoButtons, BoxLayout.Y_AXIS));
        btnPilihFoto.setAlignmentX(CENTER_ALIGNMENT);
        btnHapusFoto.setAlignmentX(CENTER_ALIGNMENT);
        photoButtons.add(btnPilihFoto);
        photoButtons.add(Box.createVerticalStrut(8));
        photoButtons.add(btnHapusFoto);
        gbc = constraints(0, 2, 0, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(photoButtons, gbc);

        lblAccountName = new JLabel("-");
        lblAccountName.setForeground(NAVY);
        lblAccountName.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblAccountName.setHorizontalAlignment(SwingConstants.CENTER);
        gbc = constraints(0, 3, 1.0, 0);
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(lblAccountName, gbc);

        JLabel roleCaption = smallCaption("ROLE");
        gbc = constraints(0, 4, 1.0, 0);
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(roleCaption, gbc);

        lblRole = new JLabel("-");
        lblRole.setForeground(TEXT);
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRole.setHorizontalAlignment(SwingConstants.CENTER);
        gbc = constraints(0, 5, 1.0, 0);
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(lblRole, gbc);

        JLabel statusCaption = smallCaption("STATUS AKUN");
        gbc = constraints(0, 6, 1.0, 0);
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(statusCaption, gbc);

        lblAccountStatus = new JLabel("-");
        lblAccountStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblAccountStatus.setHorizontalAlignment(SwingConstants.CENTER);
        gbc = constraints(0, 7, 1.0, 0);
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lblAccountStatus, gbc);

        btnPilihFoto.addActionListener(e -> choosePhoto());
        btnHapusFoto.addActionListener(e -> removePhoto());
        return card;
    }

    private JPanel buildProfileCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = constraints(0, 0, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(sectionTitle("EDIT PROFIL"), gbc);

        JLabel hint = new JLabel(
                "Perbarui data pribadi akun yang sedang digunakan.");
        hint.setForeground(MUTED);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gbc = constraints(0, 1, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 17, 0);
        card.add(hint, gbc);

        txtNamaLengkap = createTextField();
        txtUsername = createTextField();
        txtEmail = createTextField();
        txtNoHp = createTextField();

        addField(card, "Nama Lengkap", txtNamaLengkap, 2);
        addField(card, "Username", txtUsername, 3);
        addField(card, "Email", txtEmail, 4);
        addField(card, "Nomor HP", txtNoHp, 5);

        btnSimpanProfil = createButton("SIMPAN PERUBAHAN", TEAL, Color.WHITE);
        gbc = constraints(0, 12, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(btnSimpanProfil, gbc);
        btnSimpanProfil.addActionListener(e -> saveProfile());

        return card;
    }

    private JPanel buildPasswordCard() {
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = constraints(0, 0, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(sectionTitle("GANTI PASSWORD"), gbc);

        JLabel hint = new JLabel(
                "Masukkan password lama untuk memverifikasi kepemilikan akun.");
        hint.setForeground(MUTED);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gbc = constraints(0, 1, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 17, 0);
        card.add(hint, gbc);

        txtPasswordLama = createPasswordField();
        txtPasswordBaru = createPasswordField();
        txtKonfirmasiPassword = createPasswordField();

        addField(card, "Password Lama", createPasswordInput(txtPasswordLama), 2);
        addField(card, "Password Baru", createPasswordInput(txtPasswordBaru), 3);
        addField(card, "Konfirmasi Password Baru",
                createPasswordInput(txtKonfirmasiPassword), 4);

        btnGantiPassword = createButton(
                "PERBARUI PASSWORD", new Color(45, 107, 132), Color.WHITE);
        gbc = constraints(0, 10, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(btnGantiPassword, gbc);
        btnGantiPassword.addActionListener(e -> changePassword());

        return card;
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private JLabel smallCaption(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(TEAL);
        field.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 5));
        field.setPreferredSize(new Dimension(280, 40));
        return field;
    }

    /**
     * Membungkus password field dengan tombol mata untuk tampil/sembunyikan.
     * Setiap field mempunyai status tampil/sembunyi yang independen.
     */
    private JPanel createPasswordInput(final JPasswordField field) {
        final char maskedEcho = field.getEchoChar();

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createLineBorder(
                new Color(198, 216, 214)));
        wrapper.setPreferredSize(new Dimension(320, 40));
        wrapper.setMinimumSize(new Dimension(220, 40));

        JToggleButton eyeButton = new JToggleButton(new EyeIcon(false));
        eyeButton.setPreferredSize(new Dimension(42, 38));
        eyeButton.setBackground(Color.WHITE);
        eyeButton.setOpaque(true);
        eyeButton.setContentAreaFilled(true);
        eyeButton.setBorderPainted(false);
        eyeButton.setFocusPainted(false);
        eyeButton.setToolTipText("Tampilkan password");
        eyeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eyeButton.getAccessibleContext().setAccessibleName("Tampilkan atau sembunyikan password");
        eyeButton.addActionListener(e -> {
            boolean visible = eyeButton.isSelected();
            field.setEchoChar(visible ? (char) 0 : maskedEcho);
            eyeButton.setIcon(new EyeIcon(visible));
            eyeButton.setToolTipText(
                    visible ? "Sembunyikan password" : "Tampilkan password");
            field.requestFocusInWindow();
        });

        wrapper.add(field, BorderLayout.CENTER);
        wrapper.add(eyeButton, BorderLayout.EAST);
        return wrapper;
    }

    private void styleField(JTextComponent field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(TEAL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(198, 216, 214)),
                BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        field.setPreferredSize(new Dimension(280, 40));
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);

        // Gunakan UI dasar Swing agar warna tombol mengikuti warna yang ditentukan.
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("SansSerif", Font.BOLD, 10));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setRolloverEnabled(false);

        return button;
    }

    private GridBagConstraints constraints(int x, int y, double weightX,
            double weightY) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = weightX;
        gbc.weighty = weightY;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addField(JPanel panel, String caption, JComponent input, int row) {
        JLabel label = new JLabel(caption);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));

        GridBagConstraints gbc = constraints(0, row * 2, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(label, gbc);

        gbc = constraints(0, row * 2 + 1, 1.0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(input, gbc);
    }

    private void loadProfile() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login kembali.",
                    "Session Berakhir", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            currentProfile = profileDAO.findByUserId(user.getIdUser());
            if (currentProfile == null) {
                JOptionPane.showMessageDialog(this,
                        "Data akun tidak ditemukan. Silakan login kembali.",
                        "Profil Tidak Ditemukan", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }

            txtNamaLengkap.setText(valueOrEmpty(currentProfile.getNamaLengkap()));
            txtUsername.setText(valueOrEmpty(currentProfile.getUsername()));
            txtEmail.setText(valueOrEmpty(currentProfile.getEmail()));
            txtNoHp.setText(valueOrEmpty(currentProfile.getNoHp()));
            photoBytes = currentProfile.getFotoProfil();
            lblAccountName.setText(valueOrFallback(
                    currentProfile.getNamaLengkap(), currentProfile.getUsername()));
            lblRole.setText(currentProfile.getRole());
            lblAccountStatus.setText(currentProfile.isAktif() ? "AKTIF" : "NONAKTIF");
            lblAccountStatus.setForeground(
                    currentProfile.isAktif() ? TEAL : new Color(190, 65, 65));
            updateAvatar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Profil gagal dimuat.\nPastikan database db_sikursus aktif.\n\n"
                    + "Detail: " + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            dispose();
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String valueOrFallback(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private void saveProfile() {
        if (currentProfile == null) return;

        String nama = txtNamaLengkap.getText().trim();
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            showValidation("Nama lengkap wajib diisi.", txtNamaLengkap);
            return;
        }
        if (nama.length() > 120) {
            showValidation("Nama lengkap maksimal 120 karakter.", txtNamaLengkap);
            return;
        }
        if (username.length() < 3 || username.length() > 50
                || username.matches(".*\\s+.*")) {
            showValidation("Username harus 3-50 karakter dan tidak boleh mengandung spasi.",
                    txtUsername);
            return;
        }
        if (email.length() > 150 || (!email.isEmpty() && !isValidEmail(email))) {
            showValidation("Format email tidak valid atau melebihi 150 karakter.",
                    txtEmail);
            return;
        }
        if (noHp.length() > 25 || (!noHp.isEmpty() && !isValidPhone(noHp))) {
            showValidation("Nomor HP harus berisi 8-15 digit dan hanya menggunakan angka, "
                    + "spasi, tanda +, tanda kurung, atau tanda hubung.", txtNoHp);
            return;
        }

        setBusy(true);
        try {
            boolean saved = profileDAO.updateProfile(
                    currentProfile.getIdUser(), username, nama, email, noHp, photoBytes);
            if (!saved) {
                JOptionPane.showMessageDialog(this,
                        "Perubahan profil tidak tersimpan. Data akun mungkin sudah tidak tersedia.",
                        "Gagal Menyimpan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            UserSession.setCurrentUser(new User(
                    currentProfile.getIdUser(), username,
                    currentProfile.getRole(), currentProfile.isAktif()));
            if (dashboard != null) dashboard.refreshSessionDisplay();

            JOptionPane.showMessageDialog(this,
                    "Perubahan profil berhasil disimpan.",
                    "Profil Diperbarui", JOptionPane.INFORMATION_MESSAGE);
            loadProfile();
        } catch (SQLException ex) {
            if ("23000".equals(ex.getSQLState())) {
                JOptionPane.showMessageDialog(this,
                        "Username tersebut sudah digunakan akun lain. Silakan pilih username berbeda.",
                        "Username Tidak Tersedia", JOptionPane.WARNING_MESSAGE);
            } else {
                showDatabaseError("Perubahan profil gagal disimpan.", ex);
            }
        } finally {
            setBusy(false);
        }
    }

    private boolean isValidEmail(String email) {
        int at = email.indexOf('@');
        return at > 0 && at == email.lastIndexOf('@')
                && at < email.length() - 3
                && email.indexOf('.', at) > at + 1
                && !email.contains(" ");
    }

    private boolean isValidPhone(String phone) {
        if (!phone.matches("[0-9+()\\- ]+")) return false;
        int digits = phone.replaceAll("\\D", "").length();
        return digits >= 8 && digits <= 15;
    }

    private void changePassword() {
        if (currentProfile == null) return;

        char[] oldPassword = txtPasswordLama.getPassword();
        char[] newPassword = txtPasswordBaru.getPassword();
        char[] confirmation = txtKonfirmasiPassword.getPassword();

        try {
            if (oldPassword.length == 0) {
                showValidation("Password lama wajib diisi.", txtPasswordLama);
                return;
            }
            if (newPassword.length == 0) {
                showValidation("Password baru wajib diisi.", txtPasswordBaru);
                return;
            }
            if (!Arrays.equals(newPassword, confirmation)) {
                showValidation("Konfirmasi password baru tidak sama.", txtKonfirmasiPassword);
                return;
            }
            if (Arrays.equals(oldPassword, newPassword)) {
                showValidation("Password baru tidak boleh sama dengan password lama.",
                        txtPasswordBaru);
                return;
            }

            setBusy(true);
            boolean changed = profileDAO.changePassword(
                    currentProfile.getIdUser(), oldPassword, newPassword);
            if (!changed) {
                JOptionPane.showMessageDialog(this,
                        "Password lama salah atau akun tidak aktif.",
                        "Ganti Password Gagal", JOptionPane.WARNING_MESSAGE);
                txtPasswordLama.setText("");
                txtPasswordLama.requestFocus();
                return;
            }

            txtPasswordLama.setText("");
            txtPasswordBaru.setText("");
            txtKonfirmasiPassword.setText("");
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diperbarui.\nSilakan logout dan login kembali "
                    + "menggunakan password baru untuk menguji perubahan.",
                    "Password Berhasil Diubah", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("Password gagal diperbarui.", ex);
        } finally {
            Arrays.fill(oldPassword, '\0');
            Arrays.fill(newPassword, '\0');
            Arrays.fill(confirmation, '\0');
            setBusy(false);
        }
    }

    private void showValidation(String message, JTextComponent field) {
        JOptionPane.showMessageDialog(this, message,
                "Periksa Kembali Data", JOptionPane.WARNING_MESSAGE);
        field.requestFocusInWindow();
    }

    private void showDatabaseError(String message, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                message + "\n\nDetail: " + ex.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }

    private void setBusy(boolean busy) {
        setCursor(Cursor.getPredefinedCursor(
                busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        btnSimpanProfil.setEnabled(!busy);
        btnGantiPassword.setEnabled(!busy);
        btnPilihFoto.setEnabled(!busy);
        btnHapusFoto.setEnabled(!busy);
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (file.length() > 8L * 1024L * 1024L) {
            JOptionPane.showMessageDialog(this,
                    "Ukuran file foto maksimal 8 MB.",
                    "Ukuran Foto Terlalu Besar", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            BufferedImage original = ImageIO.read(file);
            if (original == null) {
                JOptionPane.showMessageDialog(this,
                        "File yang dipilih bukan gambar JPG, JPEG, atau PNG yang valid.",
                        "Format Foto Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (original.getWidth() > 6000 || original.getHeight() > 6000) {
                JOptionPane.showMessageDialog(this,
                        "Resolusi foto terlalu besar. Gunakan gambar maksimal 6000 x 6000 piksel.",
                        "Resolusi Foto Tidak Didukung", JOptionPane.WARNING_MESSAGE);
                return;
            }

            BufferedImage resized = resizeImage(original, 512);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(resized, "png", output);
            byte[] data = output.toByteArray();
            if (data.length > MAX_PHOTO_BYTES) {
                JOptionPane.showMessageDialog(this,
                        "Ukuran foto setelah diproses melebihi 2 MB. Pilih gambar lain.",
                        "Foto Terlalu Besar", JOptionPane.WARNING_MESSAGE);
                return;
            }

            photoBytes = data;
            updateAvatar();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Foto tidak dapat dibaca.\n" + ex.getMessage(),
                    "Gagal Membuka Foto", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BufferedImage resizeImage(BufferedImage source, int maxDimension) {
        double scale = Math.min(1.0, (double) maxDimension
                / Math.max(source.getWidth(), source.getHeight()));
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));

        BufferedImage result = new BufferedImage(width, height,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = result.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawImage(source, 0, 0, width, height, null);
        graphics.dispose();
        return result;
    }

    private void removePhoto() {
        photoBytes = null;
        updateAvatar();
    }

    private void updateAvatar() {
        if (photoBytes == null || photoBytes.length == 0) {
            lblAvatar.setIcon(null);
            lblAvatar.setText("FOTO PROFIL");
            return;
        }
        try {
            BufferedImage image = ImageIO.read(
                    new java.io.ByteArrayInputStream(photoBytes));
            if (image == null) {
                lblAvatar.setIcon(null);
                lblAvatar.setText("FOTO PROFIL");
                return;
            }
            Image scaled = image.getScaledInstance(146, 146, Image.SCALE_SMOOTH);
            lblAvatar.setText("");
            lblAvatar.setIcon(new ImageIcon(scaled));
        } catch (IOException ex) {
            lblAvatar.setIcon(null);
            lblAvatar.setText("FOTO PROFIL");
        }
    }

    /** Ikon mata vektor sederhana agar tidak bergantung pada file gambar eksternal. */
    private static final class EyeIcon implements Icon {
        private final boolean visible;

        EyeIcon(boolean visible) {
            this.visible = visible;
        }

        @Override
        public int getIconWidth() {
            return 22;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(91, 116, 122));
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            Path2D eye = new Path2D.Double();
            eye.moveTo(x + 2, y + 9);
            eye.quadTo(x + 11, y - 1, x + 20, y + 9);
            eye.quadTo(x + 11, y + 19, x + 2, y + 9);
            g.draw(eye);
            g.drawOval(x + 8, y + 6, 6, 6);

            if (!visible) {
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g.drawLine(x + 3, y + 2, x + 19, y + 16);
            }
            g.dispose();
        }
    }

}
