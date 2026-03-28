package chatapp.ui;

import chatapp.dao.MessageDAO;
import chatapp.dao.UserDAO;
import chatapp.model.Message;
import chatapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Giao diện chính Chat Online
 * - Bên trái: danh sách phòng chat + online users
 * - Giữa: cửa sổ chat
 * - Bên phải: quản lý người dùng (CRUD)
 */
public class ChatMainForm extends JFrame {

    private User currentUser;
    private int  currentRoomID = 1;

    // ── DAO ──
    private MessageDAO messageDAO = new MessageDAO();
    private UserDAO    userDAO    = new UserDAO();

    // ── Socket ──
    private Socket       socket;
    private PrintWriter  socketOut;
    private BufferedReader socketIn;

    // ── Chat UI ──
    private JPanel    chatPanel;
    private JScrollPane chatScroll;
    private JTextField  txtMessage;
    private JTextField  txtSearch;
    private JList<String> userList;
    private DefaultListModel<String> userListModel = new DefaultListModel<>();

    // ── User Mgmt UI ──
    private JTable     userTable;
    private javax.swing.table.DefaultTableModel tableModel;
    private JTextField tfName, tfEmail, tfUname, tfPass;
    private int selectedUserID = -1;

    private static final Color BG_DARK    = new Color(0x0d1117);
    private static final Color BG_PANEL   = new Color(0x161b22);
    private static final Color BG_INPUT   = new Color(0x21262d);
    private static final Color ACCENT     = new Color(0x00d4ff);
    private static final Color TEXT_MAIN  = new Color(0xe6edf3);
    private static final Color TEXT_MUTED = new Color(0x8b949e);
    private static final Color GREEN      = new Color(0x3fb950);

    public ChatMainForm(User user) {
        this.currentUser = user;
        setTitle("💬 Chat Online  ─  " + user.getFullName());
        setSize(1200, 750);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        connectSocket();
        loadMessages(currentRoomID);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { logout(); }
        });
    }

    // ════════════════════════════════════════════════════════════════
    //  BUILD UI
    // ════════════════════════════════════════════════════════════════
    private void initUI() {
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildLeftPanel(), BorderLayout.WEST);
        add(buildChatArea(),  BorderLayout.CENTER);
        add(buildRightPanel(),BorderLayout.EAST);
    }

    // ── Top Bar ──
    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setBorder(new MatteBorder(0,0,1,0, new Color(0x30363d)));
        p.setPreferredSize(new Dimension(0, 55));

        JLabel lbl = new JLabel("  💬  Chat Online", SwingConstants.LEFT);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(ACCENT);

        JLabel user = new JLabel("👤 " + currentUser.getFullName() + "  🟢 online  ", SwingConstants.RIGHT);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        user.setForeground(TEXT_MUTED);

        JButton btnLogout = new JButton("Đăng xuất");
        styleSmallBtn(btnLogout, new Color(0xda3633));
        btnLogout.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        right.setOpaque(false);
        right.add(user);
        right.add(btnLogout);

        p.add(lbl,   BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    // ── Left Panel: Online Users ──
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setPreferredSize(new Dimension(200, 0));
        p.setBorder(new MatteBorder(0,0,0,1, new Color(0x30363d)));

        JLabel lbl = new JLabel("  🌐 Online Users");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(ACCENT);
        lbl.setBorder(new EmptyBorder(15,10,10,10));

        userList = new JList<>(userListModel);
        userList.setBackground(BG_PANEL);
        userList.setForeground(TEXT_MAIN);
        userList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userList.setSelectionBackground(BG_INPUT);
        userList.setSelectionForeground(ACCENT);
        userList.setBorder(new EmptyBorder(5,10,5,5));

        JScrollPane scroll = new JScrollPane(userList);
        scroll.setOpaque(false);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PANEL);

        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ── Center: Chat Area ──
    private JPanel buildChatArea() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_DARK);

        // Chat messages panel
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(BG_DARK);
        chatPanel.setBorder(new EmptyBorder(10,10,10,10));

        chatScroll = new JScrollPane(chatPanel);
        chatScroll.setOpaque(false);
        chatScroll.setBorder(null);
        chatScroll.getViewport().setBackground(BG_DARK);
        chatScroll.getVerticalScrollBar().setBackground(BG_DARK);

        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout(5,0));
        searchBar.setBackground(BG_PANEL);
        searchBar.setBorder(new EmptyBorder(8,10,8,10));

        txtSearch = new JTextField();
        styleInputField(txtSearch);
        txtSearch.setToolTipText("Tìm kiếm tin nhắn...");

        JButton btnSearch = new JButton("🔍");
        styleSmallBtn(btnSearch, ACCENT);
        btnSearch.addActionListener(e -> searchMessages());

        searchBar.add(txtSearch,  BorderLayout.CENTER);
        searchBar.add(btnSearch,  BorderLayout.EAST);

        // Input area
        JPanel inputArea = new JPanel(new BorderLayout(8,0));
        inputArea.setBackground(BG_PANEL);
        inputArea.setBorder(new EmptyBorder(10,10,10,10));

        txtMessage = new JTextField();
        styleInputField(txtMessage);
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) sendMessage();
            }
        });

        JButton btnSend = new JButton("Gửi ➤");
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSend.setBackground(ACCENT);
        btnSend.setForeground(Color.BLACK);
        btnSend.setOpaque(true);
        btnSend.setBorderPainted(false);
        btnSend.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSend.addActionListener(e -> sendMessage());

        inputArea.add(txtMessage, BorderLayout.CENTER);
        inputArea.add(btnSend,    BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG_PANEL);
        bottom.add(searchBar, BorderLayout.NORTH);
        bottom.add(inputArea, BorderLayout.SOUTH);

        p.add(chatScroll, BorderLayout.CENTER);
        p.add(bottom,     BorderLayout.SOUTH);
        return p;
    }

    // ── Right Panel: Quản lý người dùng (CRUD) ──
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setPreferredSize(new Dimension(300, 0));
        p.setBorder(new MatteBorder(0,1,0,0, new Color(0x30363d)));

        JLabel lbl = new JLabel("  👥 Quản Lý Người Dùng");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(ACCENT);
        lbl.setBorder(new EmptyBorder(15,10,10,10));

        // Form nhập liệu
        JPanel form = new JPanel(new GridLayout(0,1,4,4));
        form.setBackground(BG_PANEL);
        form.setBorder(new EmptyBorder(5,10,5,10));

        tfUname = createFormField("Tên đăng nhập");
        tfPass  = createFormField("Mật khẩu");
        tfName  = createFormField("Họ và tên");
        tfEmail = createFormField("Email");

        form.add(new JLabel("Tên đăng nhập:") {{ setForeground(TEXT_MUTED); setFont(new Font("Segoe UI",Font.PLAIN,12)); }});
        form.add(tfUname);
        form.add(new JLabel("Mật khẩu:") {{ setForeground(TEXT_MUTED); setFont(new Font("Segoe UI",Font.PLAIN,12)); }});
        form.add(tfPass);
        form.add(new JLabel("Họ và tên:") {{ setForeground(TEXT_MUTED); setFont(new Font("Segoe UI",Font.PLAIN,12)); }});
        form.add(tfName);
        form.add(new JLabel("Email:") {{ setForeground(TEXT_MUTED); setFont(new Font("Segoe UI",Font.PLAIN,12)); }});
        form.add(tfEmail);

        // Buttons CRUD
        JPanel btnPanel = new JPanel(new GridLayout(2,2,5,5));
        btnPanel.setBackground(BG_PANEL);
        btnPanel.setBorder(new EmptyBorder(5,10,5,10));

        JButton btnAdd  = new JButton("➕ Thêm");
        JButton btnEdit = new JButton("✏️ Sửa");
        JButton btnDel  = new JButton("🗑 Xóa");
        JButton btnFind = new JButton("🔍 Tìm");

        styleSmallBtn(btnAdd,  GREEN);
        styleSmallBtn(btnEdit, new Color(0xd29922));
        styleSmallBtn(btnDel,  new Color(0xda3633));
        styleSmallBtn(btnFind, ACCENT);

        btnAdd.addActionListener(e  -> addUser());
        btnEdit.addActionListener(e -> editUser());
        btnDel.addActionListener(e  -> deleteUser());
        btnFind.addActionListener(e -> findUser());

        btnPanel.add(btnAdd); btnPanel.add(btnEdit);
        btnPanel.add(btnDel); btnPanel.add(btnFind);

        // Table danh sách user
        String[] cols = {"ID", "Username", "Họ tên", "Status"};
        tableModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(tableModel);
        userTable.setBackground(BG_DARK);
        userTable.setForeground(TEXT_MAIN);
        userTable.setSelectionBackground(BG_INPUT);
        userTable.setSelectionForeground(ACCENT);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userTable.getTableHeader().setBackground(BG_INPUT);
        userTable.getTableHeader().setForeground(TEXT_MUTED);
        userTable.setGridColor(new Color(0x30363d));
        userTable.setRowHeight(28);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(60);

        // Click chọn row → điền vào form
        userTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { fillFormFromTable(); }
        });

        JScrollPane tableScroll = new JScrollPane(userTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(0x30363d)));
        tableScroll.getViewport().setBackground(BG_DARK);

        p.add(lbl,         BorderLayout.NORTH);
        p.add(form,        BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(BG_PANEL);
        south.add(btnPanel,    BorderLayout.NORTH);
        south.add(tableScroll, BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        south.setPreferredSize(new Dimension(0,300));

        loadUserTable("");
        return p;
    }

    // ════════════════════════════════════════════════════════════════
    //  CHAT OPERATIONS
    // ════════════════════════════════════════════════════════════════
    private void sendMessage() {
        String content = txtMessage.getText().trim();
        if (content.isEmpty()) return;

        Message msg = new Message(currentRoomID, currentUser.getUserID(), content);
        if (messageDAO.sendMessage(msg)) {
            addChatBubble(currentUser.getFullName(), content, true);
            txtMessage.setText("");
            if (socketOut != null) socketOut.println("MSG|" + currentRoomID + "|" + currentUser.getFullName() + ": " + content);
        }
    }

    private void loadMessages(int roomID) {
        chatPanel.removeAll();
        List<Message> messages = messageDAO.getMessagesByRoom(roomID);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm dd/MM");
        for (Message m : messages) {
            boolean isMe = m.getSenderID() == currentUser.getUserID();
            addChatBubble(m.getSenderFullName(),
                m.getContent() + (m.getSentAt() != null ? "\n" + m.getSentAt().format(fmt) : ""),
                isMe);
        }
        scrollToBottom();
    }

    private void addChatBubble(String sender, String content, boolean isMe) {
        JPanel bubble = new JPanel(new BorderLayout(0,2));
        bubble.setOpaque(false);
        bubble.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel lblSender = new JLabel(isMe ? "Bạn" : sender);
        lblSender.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSender.setForeground(isMe ? ACCENT : GREEN);

        JTextArea txtArea = new JTextArea(content);
        txtArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtArea.setForeground(TEXT_MAIN);
        txtArea.setBackground(isMe ? new Color(0x1f3a5f) : BG_INPUT);
        txtArea.setBorder(new EmptyBorder(8,12,8,12));
        txtArea.setEditable(false);
        txtArea.setLineWrap(true);
        txtArea.setWrapStyleWord(true);
        txtArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(isMe ? ACCENT.darker() : new Color(0x30363d), 1),
            new EmptyBorder(6,10,6,10)));

        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new FlowLayout(isMe ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        txtArea.setMaximumSize(new Dimension(350, Integer.MAX_VALUE));
        wrapper.add(txtArea);

        bubble.add(lblSender, isMe ? BorderLayout.EAST : BorderLayout.WEST);
        bubble.add(wrapper,   BorderLayout.CENTER);
        bubble.setBorder(new EmptyBorder(3,5,3,5));

        chatPanel.add(bubble);
        chatPanel.revalidate();
        chatPanel.repaint();
        SwingUtilities.invokeLater(this::scrollToBottom);
    }

    private void searchMessages() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { loadMessages(currentRoomID); return; }

        chatPanel.removeAll();
        List<Message> results = messageDAO.searchMessages(currentRoomID, kw);
        if (results.isEmpty()) {
            JLabel lbl = new JLabel("Không tìm thấy tin nhắn nào chứa: \"" + kw + "\"");
            lbl.setForeground(TEXT_MUTED);
            lbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            chatPanel.add(lbl);
        } else {
            for (Message m : results) addChatBubble(m.getSenderFullName(), m.getContent(), m.getSenderID()==currentUser.getUserID());
        }
        chatPanel.revalidate(); chatPanel.repaint();
    }

    private void scrollToBottom() {
        JScrollBar sb = chatScroll.getVerticalScrollBar();
        sb.setValue(sb.getMaximum());
    }

    // ════════════════════════════════════════════════════════════════
    //  USER CRUD OPERATIONS
    // ════════════════════════════════════════════════════════════════
    private void addUser() {
        if (!validateForm()) return;
        if (userDAO.isUsernameExists(tfUname.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!"); return;
        }
        User u = new User();
        u.setUsername(tfUname.getText().trim());
        u.setPassword(tfPass.getText().trim());
        u.setFullName(tfName.getText().trim());
        u.setEmail   (tfEmail.getText().trim());
        if (userDAO.addUser(u)) {
            JOptionPane.showMessageDialog(this, "✅ Thêm người dùng thành công!");
            clearForm(); loadUserTable("");
        } else JOptionPane.showMessageDialog(this, "❌ Thêm thất bại!");
    }

    private void editUser() {
        if (selectedUserID == -1) { JOptionPane.showMessageDialog(this,"Chọn người dùng cần sửa!"); return; }
        if (!validateForm()) return;
        User u = new User();
        u.setUserID  (selectedUserID);
        u.setFullName(tfName.getText().trim());
        u.setEmail   (tfEmail.getText().trim());
        u.setPassword(tfPass.getText().trim());
        if (userDAO.updateUser(u)) {
            JOptionPane.showMessageDialog(this, "✅ Cập nhật thành công!");
            clearForm(); loadUserTable("");
        } else JOptionPane.showMessageDialog(this, "❌ Cập nhật thất bại!");
    }

    private void deleteUser() {
        if (selectedUserID == -1) { JOptionPane.showMessageDialog(this,"Chọn người dùng cần xóa!"); return; }
        if (selectedUserID == currentUser.getUserID()) { JOptionPane.showMessageDialog(this,"Không thể xóa tài khoản đang đăng nhập!"); return; }
        int confirm = JOptionPane.showConfirmDialog(this,"Bạn có chắc muốn xóa người dùng này?","Xác nhận",JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(selectedUserID)) {
                JOptionPane.showMessageDialog(this,"✅ Xóa thành công!");
                clearForm(); loadUserTable("");
            } else JOptionPane.showMessageDialog(this,"❌ Xóa thất bại!");
        }
    }

    private void findUser() {
        String kw = tfName.getText().trim().isEmpty() ? tfUname.getText().trim() : tfName.getText().trim();
        loadUserTable(kw);
    }

    private void loadUserTable(String keyword) {
        tableModel.setRowCount(0);
        List<User> users = keyword.isEmpty() ? userDAO.getAllUsers() : userDAO.searchUsers(keyword);
        for (User u : users) {
            tableModel.addRow(new Object[]{
                u.getUserID(), u.getUsername(), u.getFullName(),
                "online".equals(u.getStatus()) ? "🟢" : "⚫"
            });
        }
    }

    private void fillFormFromTable() {
        int row = userTable.getSelectedRow();
        if (row < 0) return;
        selectedUserID = (int) tableModel.getValueAt(row, 0);
        User u = userDAO.getUserByID(selectedUserID);
        if (u != null) {
            tfUname.setText(u.getUsername());
            tfPass.setText(u.getPassword());
            tfName.setText(u.getFullName());
            tfEmail.setText(u.getEmail() != null ? u.getEmail() : "");
        }
    }

    private boolean validateForm() {
        if (tfUname.getText().trim().isEmpty() || tfName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,"Vui lòng nhập đầy đủ thông tin!"); return false;
        }
        return true;
    }

    private void clearForm() {
        tfUname.setText(""); tfPass.setText("");
        tfName.setText(""); tfEmail.setText("");
        selectedUserID = -1;
    }

    // ════════════════════════════════════════════════════════════════
    //  SOCKET (Realtime Chat)
    // ════════════════════════════════════════════════════════════════
    private void connectSocket() {
        new Thread(() -> {
            try {
                socket    = new Socket("localhost", 9999);
                socketOut = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(),"UTF-8"),true);
                socketIn  = new BufferedReader(new InputStreamReader(socket.getInputStream(),"UTF-8"));
                socketOut.println(currentUser.getUsername());

                String line;
                while ((line = socketIn.readLine()) != null) {
                    final String msg = line;
                    SwingUtilities.invokeLater(() -> handleSocketMessage(msg));
                }
            } catch (IOException e) {
                System.out.println("⚠️ Socket không kết nối được (chế độ offline). " + e.getMessage());
            }
        }).start();
    }

    private void handleSocketMessage(String msg) {
        if (msg.startsWith("MSG|")) {
            String content = msg.substring(4);
            addChatBubble("Người khác", content, false);
        } else if (msg.startsWith("SYSTEM|")) {
            JLabel lbl = new JLabel("  ℹ️  " + msg.substring(7));
            lbl.setForeground(TEXT_MUTED);
            lbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            lbl.setAlignmentX(CENTER_ALIGNMENT);
            chatPanel.add(lbl);
        } else if (msg.startsWith("USERS|")) {
            userListModel.clear();
            for (String u : msg.substring(6).split(",")) {
                if (!u.isEmpty()) userListModel.addElement("🟢 " + u);
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════
    private JTextField createFormField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_MAIN);
        tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x30363d), 1),
            new EmptyBorder(5,8,5,8)));
        tf.setToolTipText(placeholder);
        return tf;
    }

    private void styleInputField(JTextField tf) {
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_MAIN);
        tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x30363d), 1),
            new EmptyBorder(8,12,8,12)));
    }

    private void styleSmallBtn(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
    }

    private void logout() {
        userDAO.updateStatus(currentUser.getUserID(), "offline");
        if (socketOut != null) socketOut.println("QUIT");
        try { if (socket != null) socket.close(); } catch (IOException e) { e.printStackTrace(); }
        new LoginForm().setVisible(true);
        dispose();
    }
}
