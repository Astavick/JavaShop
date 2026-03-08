import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class LoginScreen {

    private FirebaseAuth auth = new FirebaseAuth();
    private JFrame frame;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginBtn;
    private JButton registerBtn;
    private JButton googleBtn;

    private static final String API_KEY = "AIzaSyBO-jWoCHE7pMa2AJs9NnNc97d6uW7QTwo";

    public LoginScreen() {
        frame = new JFrame("JavaShop — Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 580);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setLayout(new BorderLayout());

        // ── TOP BANNER ────────────────────────────────────────
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(30, 39, 97));
        banner.setPreferredSize(new Dimension(420, 110));
        banner.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel logo = new JLabel("🛒 JavaShop");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Sign in to your account");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(202, 220, 252));

        banner.add(logo, BorderLayout.CENTER);
        banner.add(tagline, BorderLayout.SOUTH);

        // ── FORM PANEL ────────────────────────────────────────
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(25, 35, 20, 35));

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(new Color(30, 39, 97));
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        emailField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passLabel.setForeground(new Color(30, 39, 97));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(231, 76, 60));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginBtn = new JButton("Sign In");
        loginBtn.setBackground(new Color(30, 39, 97));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel divider = new JPanel(new BorderLayout());
        divider.setBackground(Color.WHITE);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel orLabel = new JLabel("── or ──", SwingConstants.CENTER);
        orLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        orLabel.setForeground(new Color(180, 180, 200));
        divider.add(orLabel, BorderLayout.CENTER);

        googleBtn = new JButton("🔵  Continue with Google");
        googleBtn.setBackground(Color.WHITE);
        googleBtn.setForeground(new Color(60, 60, 60));
        googleBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        googleBtn.setFocusPainted(false);
        googleBtn.setBorder(new LineBorder(new Color(200, 200, 220), 1));
        googleBtn.setOpaque(true);
        googleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        googleBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        googleBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        googleBtn.addActionListener(e -> openGoogleSignIn());

        registerBtn = new JButton("Create New Account");
        registerBtn.setBackground(new Color(245, 247, 255));
        registerBtn.setForeground(new Color(30, 39, 97));
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setFocusPainted(false);
        registerBtn.setBorder(new LineBorder(new Color(30, 39, 97), 1));
        registerBtn.setOpaque(true);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.addActionListener(e -> showRegisterDialog());

        passwordField.addActionListener(e -> doLogin());
        loginBtn.addActionListener(e -> doLogin());

        form.add(emailLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(emailField);
        form.add(Box.createVerticalStrut(14));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(8));
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(10));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(12));
        form.add(divider);
        form.add(Box.createVerticalStrut(12));
        form.add(googleBtn);
        form.add(Box.createVerticalStrut(10));
        form.add(registerBtn);

        // ── FOOTER ───────────────────────────────────────────
        JPanel footer = new JPanel();
        footer.setBackground(new Color(245, 247, 255));
        footer.setBorder(new EmptyBorder(10, 0, 10, 0));
        JLabel footerText = new JLabel("JavaShop © 2026 — Group CAT 1");
        footerText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerText.setForeground(new Color(150, 150, 170));
        footer.add(footerText);

        frame.add(banner, BorderLayout.NORTH);
        frame.add(form, BorderLayout.CENTER);
        frame.add(footer, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    // ── Email/Password Login ──────────────────────────────────
    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter email and password.");
            return;
        }

        loginBtn.setText("Signing in...");
        loginBtn.setEnabled(false);
        statusLabel.setText(" ");

        new Thread(() -> {
            String result = auth.login(email, password);
            SwingUtilities.invokeLater(() -> {
                loginBtn.setText("Sign In");
                loginBtn.setEnabled(true);
                if (result.equals("fail")) {
                    statusLabel.setText("Invalid email or password. Try again.");
                } else {
                    frame.dispose();
                    FirebaseDB db = new FirebaseDB(auth.getIdToken());
                    new ShopGUI(db, email, result.equals("admin"));
                }
            });
        }).start();
    }

    // ── Register New Account ──────────────────────────────────
    private void showRegisterDialog() {
        JDialog dialog = new JDialog(frame, "Create Account", true);
        dialog.setSize(380, 380);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 39, 97));
        header.setPreferredSize(new Dimension(380, 55));
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel headerLabel = new JLabel("🛒  Create New Account");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        headerLabel.setForeground(Color.WHITE);
        header.add(headerLabel, BorderLayout.CENTER);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));
        panel.setBackground(Color.WHITE);

        JTextField regEmail = new JTextField();
        regEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regEmail.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        regEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        regEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField regPass = new JPasswordField();
        regPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regPass.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        regPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        regPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField regConfirm = new JPasswordField();
        regConfirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regConfirm.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 220), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        regConfirm.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        regConfirm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel regStatus = new JLabel(" ");
        regStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        regStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton createBtn = new JButton("Create Account");
        createBtn.setBackground(new Color(30, 39, 97));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setOpaque(true);
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        createBtn.addActionListener(e -> {
            String email = regEmail.getText().trim();
            String pass = new String(regPass.getPassword());
            String confirm = new String(regConfirm.getPassword());

            if (email.isEmpty() || pass.isEmpty()) {
                regStatus.setForeground(new Color(231, 76, 60));
                regStatus.setText("✗ Fill in all fields.");
                return;
            }
            if (!pass.equals(confirm)) {
                regStatus.setForeground(new Color(231, 76, 60));
                regStatus.setText("✗ Passwords do not match.");
                return;
            }
            if (pass.length() < 6) {
                regStatus.setForeground(new Color(231, 76, 60));
                regStatus.setText("✗ Password must be at least 6 characters.");
                return;
            }

            createBtn.setText("Creating...");
            createBtn.setEnabled(false);

            new Thread(() -> {
                String result = registerUser(email, pass);
                SwingUtilities.invokeLater(() -> {
                    createBtn.setText("Create Account");
                    createBtn.setEnabled(true);
                    if (result.equals("success")) {
                        regStatus.setForeground(new Color(46, 204, 113));
                        regStatus.setText("✓ Account created! You can now sign in.");
                        emailField.setText(email);
                    } else {
                        regStatus.setForeground(new Color(231, 76, 60));
                        regStatus.setText("✗ " + result);
                    }
                });
            }).start();
        });

        JLabel emailL = new JLabel("Email Address:");
        emailL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailL.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passL = new JLabel("Password (min 6 characters):");
        passL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passL.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel confirmL = new JLabel("Confirm Password:");
        confirmL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        confirmL.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(emailL);
        panel.add(Box.createVerticalStrut(5));
        panel.add(regEmail);
        panel.add(Box.createVerticalStrut(12));
        panel.add(passL);
        panel.add(Box.createVerticalStrut(5));
        panel.add(regPass);
        panel.add(Box.createVerticalStrut(12));
        panel.add(confirmL);
        panel.add(Box.createVerticalStrut(5));
        panel.add(regConfirm);
        panel.add(Box.createVerticalStrut(10));
        panel.add(regStatus);
        panel.add(Box.createVerticalStrut(10));
        panel.add(createBtn);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    // ── Register via Firebase REST API ────────────────────────
    private String registerUser(String email, String password) {
        try {
            String url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + API_KEY;
            String payload = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\",\"returnSecureToken\":true}";

            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            if (code == 200) {
                return "success";
            } else {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line);
                String error = response.toString();
                if (error.contains("EMAIL_EXISTS")) return "Email already registered.";
                if (error.contains("INVALID_EMAIL")) return "Invalid email address.";
                if (error.contains("WEAK_PASSWORD")) return "Password is too weak.";
                return "Registration failed. Try again.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Connection error.";
        }
    }

    // ── Google Sign-In ────────────────────────────────────────
    private void openGoogleSignIn() {
        JOptionPane.showMessageDialog(frame,
            "Google Sign-In is available on our web version.\n" +
            "Please use email and password to sign in,\n" +
            "or create a new account below.",
            "Google Sign-In",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginScreen());
    }
}