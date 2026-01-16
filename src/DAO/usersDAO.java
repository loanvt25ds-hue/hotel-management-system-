package DAO;

import connection.DBConnection;
import model.users; // Đảm bảo class users của bạn đã có field email, phone
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class usersDAO {

    // --- 1. ĐĂNG NHẬP (LOGIN) ---
    // Giữ nguyên logic, nhưng lấy thêm email/phone từ DB lên nếu cần
    public users login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- 2. THÊM MỚI (CREATE) -> Đổi tên thành addUser cho khớp Controller ---
    public boolean addUser(users u) {
        // Bổ sung email và phone vào câu lệnh SQL
        String sql = "INSERT INTO users (username, password_hash, full_name, role, email, phone) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getRole());

            // Xử lý null cho email và phone (đề phòng lỗi nếu để trống)
            ps.setString(5, u.getEmail() != null ? u.getEmail() : "");
            ps.setString(6, u.getPhone() != null ? u.getPhone() : "");

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 3. LẤY TẤT CẢ (READ ALL) -> Đổi tên thành getAllUsers cho khớp Controller ---
    public List<users> getAllUsers() {
        List<users> list = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- 4. LẤY THEO ID (READ ONE) ---
    public users getById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- 5. CẬP NHẬT (UPDATE) ---
    public boolean update(users u) {
        // Bổ sung update cả email và phone
        String sql = """
            UPDATE users SET 
                username = ?, password_hash = ?, 
                full_name = ?, role = ?,
                email = ?, phone = ?
            WHERE user_id = ?
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPhone());
            ps.setInt(7, u.getUserId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 6. XÓA (DELETE) ---
    public boolean delete(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- HÀM PHỤ TRỢ MAPPING ---
    private users mapResultSetToUser(ResultSet rs) throws SQLException {
        // Cách này yêu cầu class users phải có constructor rỗng hoặc setter
        // Nếu class users của bạn chỉ có constructor đầy đủ tham số, hãy dùng cách bên dưới (comment)

        /* CÁCH 1: Dùng Setter (Nếu Model có Setter) */
        users u = new users();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setRole(rs.getString("role"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        return u;

        /* CÁCH 2: Dùng Constructor (Nếu Model không có setter - Khuyên dùng cách này cho an toàn)
        return new users(
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            rs.getString("role"),
            rs.getString("email"),
            rs.getString("phone")
        );
        */
    }
}