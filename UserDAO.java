package chatapp.dao;

import chatapp.model.User;
import chatapp.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý CRUD cho bảng Users
 */
public class UserDAO {

    // ────────────────────────────────────────
    // THÊM người dùng
    // ────────────────────────────────────────
    public boolean addUser(User user) {
        String sql = "INSERT INTO Users (Username, Password, FullName, Email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm user: " + e.getMessage());
            return false;
        }
    }

    // ────────────────────────────────────────
    // SỬA thông tin người dùng
    // ────────────────────────────────────────
    public boolean updateUser(User user) {
        String sql = "UPDATE Users SET FullName=?, Email=?, Password=? WHERE UserID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setInt   (4, user.getUserID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi sửa user: " + e.getMessage());
            return false;
        }
    }

    // ────────────────────────────────────────
    // XÓA người dùng (soft delete)
    // ────────────────────────────────────────
    public boolean deleteUser(int userID) {
        String sql = "UPDATE Users SET IsActive=0 WHERE UserID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi xóa user: " + e.getMessage());
            return false;
        }
    }

    // ────────────────────────────────────────
    // TÌM KIẾM người dùng theo tên
    // ────────────────────────────────────────
    public List<User> searchUsers(String keyword) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM Users WHERE IsActive=1 AND "
                   + "(Username LIKE ? OR FullName LIKE ? OR Email LIKE ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapUser(rs));
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tìm user: " + e.getMessage());
        }
        return list;
    }

    // ────────────────────────────────────────
    // LẤY TẤT CẢ người dùng
    // ────────────────────────────────────────
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM Users WHERE IsActive=1 ORDER BY FullName";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapUser(rs));
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách user: " + e.getMessage());
        }
        return list;
    }

    // ────────────────────────────────────────
    // LẤY người dùng theo ID
    // ────────────────────────────────────────
    public User getUserByID(int userID) {
        String sql = "SELECT * FROM Users WHERE UserID=? AND IsActive=1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy user: " + e.getMessage());
        }
        return null;
    }

    // ────────────────────────────────────────
    // ĐĂNG NHẬP
    // ────────────────────────────────────────
    public User login(String username, String password) {
        String sql = "SELECT * FROM Users WHERE Username=? AND Password=? AND IsActive=1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        } catch (SQLException e) {
            System.err.println("❌ Lỗi đăng nhập: " + e.getMessage());
        }
        return null;
    }

    // ────────────────────────────────────────
    // CẬP NHẬT trạng thái online/offline
    // ────────────────────────────────────────
    public void updateStatus(int userID, String status) {
        String sql = "UPDATE Users SET Status=? WHERE UserID=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt   (2, userID);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Lỗi cập nhật status: " + e.getMessage());
        }
    }

    // ────────────────────────────────────────
    // KIỂM TRA username đã tồn tại chưa
    // ────────────────────────────────────────
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Username=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper: map ResultSet → User
    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserID  (rs.getInt   ("UserID"));
        u.setUsername(rs.getString("Username"));
        u.setPassword(rs.getString("Password"));
        u.setFullName(rs.getString("FullName"));
        u.setEmail   (rs.getString("Email"));
        u.setAvatar  (rs.getString("Avatar"));
        u.setStatus  (rs.getString("Status"));
        return u;
    }
}
