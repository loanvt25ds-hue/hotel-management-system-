package connection;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hotel_management?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    // Trả về kết nối mới mỗi lần gọi
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");  // Nạp driver MySQL
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Kết nối thành công tới database: hotel_management");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Thiếu thư viện MySQL JDBC Driver!");
        } catch (SQLException e) {
            System.err.println("❌ Kết nối thất bại!");
            System.err.println("Chi tiết: " + e.getMessage());
        }
        return conn;
    }

    // Test kết nối độc lập
    public static void main(String[] args) {
        System.out.println("🔄 Đang thử kết nối...");
        try (Connection c = getConnection()) {
            if (c != null && !c.isClosed()) {
                System.out.println("✅ Đã đóng kết nối an toàn.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
}

