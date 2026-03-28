package chatapp.ui;

import chatapp.dao.UserDAO;
import chatapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterForm extends JDialog {

    private JTextField txtUsername, txtFullName, txtEmail;
    private JPasswordField txtPassword, txtConfirm;
    private JButton btnRegister, btnCancel;
    private UserDAO userDAO = new UserDAO();

    public RegisterForm(JFrame parent) {
        super(parent, "📝 Đăng Ký Tài Khoản", true);
        setSize(420, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x1a1a2e),0,getHeight(),new Color(0x16213e)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30,50,30,50));

        JLabel lblTitle = new JLabel("Tạo tài khoản mới", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(0x00d4ff));
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);

        txtUsername = createTF(); txtFullName = createTF();
        txtEmail    = createTF(); txtPassword = createPF();
        txtConfirm  = createPF();

        btnRegister = createBtn("ĐĂNG KÝ", new Color(0x00d4ff), Color.BLACK);
        btnCancel   = createBtn("HỦY",     new Color(0x0f3460), new Color(0x00d4ff));

        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(20));
        addField(panel, "Tên đăng nhập *", txtUsername);
        addField(panel, "Họ và tên *",     txtFullName);
        addField(panel, "Email",           txtEmail);
        addField(panel, "Mật khẩu *",      txtPassword);
        addField(panel, "Xác nhận mật khẩu *", txtConfirm);
        panel.add(Box.createVerticalStrut(15));
        panel.add(btnRegister);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnCancel);

        setContentPane(panel);

        btnRegister.addActionListener(e -> doRegister());
        btnCancel.addActionListener(e -> dispose());
    }

    private void doRegister() {
        String username = txtUsername.getText().trim();
        String fullName = txtFullName.getText().trim();
        String email    = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirm  = new String(txtConfirm.getPassword()).trim();

        if (username.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin bắt buộc (*)!");
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!");
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 6 ký tự!");
            return;
        }
        if (userDAO.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);

        if (userDAO.addUser(user)) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công! 🎉");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Đăng ký thất bại, vui lòng thử lại!");
        }
    }

    private void addField(JPanel p, String label, JComponent comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(0x8892b0));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        comp.setAlignmentX(LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(comp);
        p.add(Box.createVerticalStrut(10));
    }

    private JTextField createTF() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(new Color(0x0f3460));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(new Color(0x00d4ff));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x00d4ff), 1),
            new EmptyBorder(8,10,8,10)));
        return tf;
    }

    private JPasswordField createPF() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setBackground(new Color(0x0f3460));
        pf.setForeground(Color.WHITE);
        pf.setCaretColor(new Color(0x00d4ff));
        pf.setEchoChar('●');
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x00d4ff), 1),
            new EmptyBorder(8,10,8,10)));
        return pf;
    }

    private JButton createBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                              (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
