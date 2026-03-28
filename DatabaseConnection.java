package chatapp.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kết nối SQL Server
 * Thay SERVER_NAME và DATABASE_NAME theo máy của bạn
 */
public class DatabaseConnection {

    // ⚠️ THAY ĐỔI THÔNG TIN KẾT NỐI TẠI ĐÂY
    private static final String SERVER   = "localhost";       // hoặc tên máy chủ SQL Server
    private static final String DATABASE = "ChatAppDB";
    private static final String USERNAME = "sa";              // tài khoản SQL Server
    private static final String PASSWORD = "123456";  // mật khẩu SQL Server

    // Chuỗi kết nối SQL Server (dùng SQL Authentication)
    private static final String URL =
        "jdbc:sqlserver://" + SERVER + ":1433;"
        + "databaseName=" + DATABASE + ";"
        + "user=" + USERNAME + ";"
        + "password=" + PASSWORD + ";"
        + "encrypt=false;"
        + "trustServerCertificate=true;";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                connection = DriverManager.getConnection(URL);
                System.out.println("✅ Kết nối SQL Server thành công!");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("❌ Không tìm thấy JDBC Driver. Hãy thêm mssql-jdbc vào project!", e);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔌 Đã đóng kết nối database.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Test kết nối
    public static void main(String[] args) {
        try {
            Connection conn = getConnection();
            System.out.println("Kết nối thành công: " + conn);
        } catch (SQLException e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
}
