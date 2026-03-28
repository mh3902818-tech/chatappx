package chatapp.ui;

import chatapp.dao.UserDAO;
import chatapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnRegister;
    private UserDAO userDAO = new UserDAO();

    public LoginForm() {
        setTitle("💬 Chat Online - Đăng Nhập");
        setSize(420, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        // Panel chính với gradient
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x1a1a2e),
                                                     0, getHeight(), new Color(0x16213e));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(40, 50, 40, 50));

        // ── Logo / Header ──
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblIcon = new JLabel("💬", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));

        JLabel lblTitle = new JLabel("Chat Online", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(0x00d4ff));

        JLabel lblSub = new JLabel("Đăng nhập để tiếp tục", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(0x8892b0));

        headerPanel.add(lblIcon,  BorderLayout.NORTH);
        headerPanel.add(lblTitle, BorderLayout.CENTER);
        headerPanel.add(lblSub,   BorderLayout.SOUTH);

        // ── Form ──
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        txtUsername = createTextField("👤  Tên đăng nhập");
        txtPassword = new JPasswordField();
        stylePasswordField(txtPassword, "🔒  Mật khẩu");

        btnLogin    = createButton("ĐĂNG NHẬP",  new Color(0x00d4ff), Color.BLACK);
        btnRegister = createButton("ĐĂNG KÝ",    new Color(0x0f3460), new Color(0x00d4ff));

        formPanel.add(createLabel("Tên đăng nhập"));
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtUsername);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(createLabel("Mật khẩu"));
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtPassword);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(btnLogin);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(btnRegister);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel,   BorderLayout.CENTER);
        setContentPane(mainPanel);

        // ── Events ──
        btnLogin.addActionListener(e -> doLogin());
        btnRegister.addActionListener(e -> openRegister());

        // Enter để login
        KeyAdapter enterKey = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        };
        txtUsername.addKeyListener(enterKey);
        txtPassword.addKeyListener(enterKey);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        User user = userDAO.login(username, password);
        if (user != null) {
            userDAO.updateStatus(user.getUserID(), "online");
            JOptionPane.showMessageDialog(this,
                "Chào mừng " + user.getFullName() + "! 🎉",
                "Đăng nhập thành công", JOptionPane.INFORMATION_MESSAGE);
            new ChatMainForm(user).setVisible(true);
            dispose();
        } else {
            showError("Tên đăng nhập hoặc mật khẩu không đúng!");
        }
    }

    private void openRegister() {
        new RegisterForm(this).setVisible(true);
    }

    // ── Helpers tạo UI ──
    private JTextField createTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(0x4a5568));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                }
            }
        };
        styleTextField(tf);
        return tf;
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setBackground(new Color(0x0f3460));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(new Color(0x00d4ff));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x00d4ff, true), 1),
            new EmptyBorder(10, 12, 10, 12)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    }

    private void stylePasswordField(JPasswordField pf, String placeholder) {
        styleTextField(pf);
        pf.setEchoChar('●');
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(0x8892b0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(fg);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception e) { e.printStackTrace(); }
            new LoginForm().setVisible(true);
        });
    }
}
