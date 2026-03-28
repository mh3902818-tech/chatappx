package chatapp.dao;

import chatapp.model.Message;
import chatapp.model.ChatRoom;
import chatapp.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý CRUD cho tin nhắn và phòng chat
 */
public class MessageDAO {

    // ────────────────────────────────────────
    // GỬI (THÊM) tin nhắn mới
    // ────────────────────────────────────────
    public boolean sendMessage(Message msg) {
        String sql = "INSERT INTO Messages (RoomID, SenderID, Content, MessageType) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, msg.getRoomID());
            ps.setInt   (2, msg.getSenderID());
            ps.setString(3, msg.getContent());
            ps.setString(4, msg.getMessageType() != null ? msg.getMessageType() : "text");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi gửi tin nhắn: " + e.getMessage());
            return false;
        }
    }

    // ────────────────────────────────────────
    // SỬA nội dung tin nhắn
    // ────────────────────────────────────────
    public boolean updateMessage(int messageID, String newContent) {
        String sql = "UPDATE Messages SET Content=? WHERE MessageID=? AND IsDeleted=0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newContent);
            ps.setInt   (2, messageID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi sửa tin nhắn: " + e.getMessage());
            return false;
        }
    }

    // ────────────────────────────────────────
    // XÓA tin nhắn (soft delete)
    // ────────────────────────────────────────
    public boolean deleteMessage(int messageID) {
        String sql = "UPDATE Messages SET IsDeleted=1 WHERE MessageID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, messageID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa tin nhắn: " + e.getMessage());
            return false;
        }
    }

    // ────────────────────────────────────────
    // LẤY tin nhắn theo phòng
    // ────────────────────────────────────────
    public List<Message> getMessagesByRoom(int roomID) {
        List<Message> list = new ArrayList<>();
        String sql = "SELECT m.*, u.Username, u.FullName "
                   + "FROM Messages m JOIN Users u ON m.SenderID=u.UserID "
                   + "WHERE m.RoomID=? AND m.IsDeleted=0 ORDER BY m.SentAt ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Message msg = new Message();
                msg.setMessageID      (rs.getInt      ("MessageID"));
                msg.setRoomID         (rs.getInt      ("RoomID"));
                msg.setSenderID       (rs.getInt      ("SenderID"));
                msg.setContent        (rs.getString   ("Content"));
                msg.setMessageType    (rs.getString   ("MessageType"));
                msg.setSenderUsername (rs.getString   ("Username"));
                msg.setSenderFullName (rs.getString   ("FullName"));
                Timestamp ts = rs.getTimestamp("SentAt");
                if (ts != null) msg.setSentAt(ts.toLocalDateTime());
                list.add(msg);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy tin nhắn: " + e.getMessage());
        }
        return list;
    }

    // ────────────────────────────────────────
    // TÌM KIẾM tin nhắn trong phòng
    // ────────────────────────────────────────
    public List<Message> searchMessages(int roomID, String keyword) {
        List<Message> list = new ArrayList<>();
        String sql = "SELECT m.*, u.Username, u.FullName "
                   + "FROM Messages m JOIN Users u ON m.SenderID=u.UserID "
                   + "WHERE m.RoomID=? AND m.IsDeleted=0 AND m.Content LIKE ? "
                   + "ORDER BY m.SentAt DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, roomID);
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Message msg = new Message();
                msg.setMessageID      (rs.getInt   ("MessageID"));
                msg.setContent        (rs.getString("Content"));
                msg.setSenderUsername (rs.getString("Username"));
                msg.setSenderFullName (rs.getString("FullName"));
                Timestamp ts = rs.getTimestamp("SentAt");
                if (ts != null) msg.setSentAt(ts.toLocalDateTime());
                list.add(msg);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm tin nhắn: " + e.getMessage());
        }
        return list;
    }
}


// ============================================================
// ChatRoomDAO - CRUD phòng chat
// ============================================================
class ChatRoomDAO {

    public boolean createRoom(ChatRoom room) {
        String sql = "INSERT INTO ChatRooms (RoomName, Description, CreatedBy) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, room.getRoomName());
            ps.setString(2, room.getDescription());
            ps.setInt   (3, room.getCreatedBy());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) room.setRoomID(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tạo phòng: " + e.getMessage());
        }
        return false;
    }

    public boolean updateRoom(ChatRoom room) {
        String sql = "UPDATE ChatRooms SET RoomName=?, Description=? WHERE RoomID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getRoomName());
            ps.setString(2, room.getDescription());
            ps.setInt   (3, room.getRoomID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi sửa phòng: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteRoom(int roomID) {
        String sql = "UPDATE ChatRooms SET IsActive=0 WHERE RoomID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa phòng: " + e.getMessage());
            return false;
        }
    }

    public List<ChatRoom> getAllRooms() {
        List<ChatRoom> list = new ArrayList<>();
        String sql = "SELECT * FROM ChatRooms WHERE IsActive=1 ORDER BY RoomName";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ChatRoom r = new ChatRoom();
                r.setRoomID     (rs.getInt   ("RoomID"));
                r.setRoomName   (rs.getString("RoomName"));
                r.setDescription(rs.getString("Description"));
                r.setCreatedBy  (rs.getInt   ("CreatedBy"));
                list.add(r);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách phòng: " + e.getMessage());
        }
        return list;
    }

    public List<ChatRoom> searchRooms(String keyword) {
        List<ChatRoom> list = new ArrayList<>();
        String sql = "SELECT * FROM ChatRooms WHERE IsActive=1 AND RoomName LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ChatRoom r = new ChatRoom();
                r.setRoomID  (rs.getInt   ("RoomID"));
                r.setRoomName(rs.getString("RoomName"));
                list.add(r);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm phòng: " + e.getMessage());
        }
        return list;
    }

    public void addMember(int roomID, int userID) {
        String sql = "IF NOT EXISTS (SELECT 1 FROM RoomMembers WHERE RoomID=? AND UserID=?) "
                   + "INSERT INTO RoomMembers (RoomID, UserID) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomID); ps.setInt(2, userID);
            ps.setInt(3, roomID); ps.setInt(4, userID);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm thành viên: " + e.getMessage());
        }
    }
}
