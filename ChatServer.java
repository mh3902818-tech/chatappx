package chatapp.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Server Socket cho Chat realtime
 * Chạy server này trước, sau đó chạy client
 */
public class ChatServer {

    private static final int PORT = 9999;
    private static Map<String, PrintWriter> clients = new ConcurrentHashMap<>();
    private static List<String> onlineUsers = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        System.out.println("🚀 Chat Server khởi động trên cổng " + PORT);
        ServerSocket serverSocket = new ServerSocket(PORT);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("✅ Kết nối mới: " + clientSocket.getInetAddress());
            new Thread(new ClientHandler(clientSocket)).start();
        }
    }

    // ────────────────────────────────────────
    // Xử lý mỗi client trong 1 thread riêng
    // ────────────────────────────────────────
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try {
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream(),  "UTF-8"));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

                // Bước 1: Nhận username từ client
                username = in.readLine();
                clients.put(username, out);
                onlineUsers.add(username);
                System.out.println("👤 " + username + " đã tham gia chat.");

                // Thông báo cho tất cả
                broadcast("SYSTEM|" + username + " đã vào phòng chat.", null);
                broadcastUserList();

                // Bước 2: Lắng nghe tin nhắn
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("[" + username + "]: " + line);

                    if (line.startsWith("MSG|")) {
                        // Định dạng: MSG|roomID|content
                        broadcast("MSG|" + username + "|" + line.substring(4), username);
                    } else if (line.startsWith("PRIVATE|")) {
                        // Định dạng: PRIVATE|targetUser|content
                        String[] parts = line.split("\\|", 3);
                        sendPrivate(parts[1], "PRIVATE|" + username + "|" + parts[2]);
                    }
                }
            } catch (IOException e) {
                System.err.println("❌ Lỗi client " + username + ": " + e.getMessage());
            } finally {
                disconnect();
            }
        }

        // Gửi tin nhắn cho tất cả (trừ người gửi nếu cần)
        void broadcast(String message, String excludeUser) {
            for (Map.Entry<String, PrintWriter> entry : clients.entrySet()) {
                if (excludeUser == null || !entry.getKey().equals(excludeUser)) {
                    entry.getValue().println(message);
                }
            }
        }

        // Gửi tin nhắn riêng tư
        void sendPrivate(String targetUser, String message) {
            PrintWriter targetOut = clients.get(targetUser);
            if (targetOut != null) {
                targetOut.println(message);
                out.println(message); // gửi lại cho chính người gửi
            } else {
                out.println("SYSTEM|Người dùng " + targetUser + " không online.");
            }
        }

        // Gửi danh sách online
        void broadcastUserList() {
            String userList = "USERS|" + String.join(",", onlineUsers);
            for (PrintWriter pw : clients.values()) {
                pw.println(userList);
            }
        }

        void disconnect() {
            if (username != null) {
                clients.remove(username);
                onlineUsers.remove(username);
                broadcast("SYSTEM|" + username + " đã rời phòng chat.", null);
                broadcastUserList();
            }
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }
}
