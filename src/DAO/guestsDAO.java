package DAO;

import connection.DBConnection;
import model.guests;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class guestsDAO {

    // --- 1. THÊM MỚI (CREATE) ---
    public boolean insert(guests g) {
        // Giả định tên cột trong DB của bạn là: full_name, phone_number, id_card_number
        String sql = "INSERT INTO Guests(full_name, phone_number, id_card_number) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, g.getFullName());
            ps.setString(2, g.getPhoneNumber());
            ps.setString(3, g.getIdCardNumber());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 2. LẤY TẤT CẢ (READ ALL) ---
    public List<guests> findAll() {
        List<guests> list = new ArrayList<>();
        String sql = "SELECT * FROM Guests ORDER BY guest_id DESC";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToGuest(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- 3. LẤY THEO ID (READ ONE) ---
    public guests getById(int guestId) {
        String sql = "SELECT * FROM Guests WHERE guest_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, guestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToGuest(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- 4. CẬP NHẬT (UPDATE) ---
    public boolean update(guests g) {
        // Chỉnh sửa lại SQL để khớp với database của bạn (đã loại bỏ các cột thừa như email, address nếu model không có)
        String sql = """
            UPDATE Guests SET
                full_name = ?,
                phone_number = ?,
                id_card_number = ?
            WHERE guest_id = ?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, g.getFullName());
            ps.setString(2, g.getPhoneNumber());
            ps.setString(3, g.getIdCardNumber());
            ps.setInt(4, g.getGuestId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 5. XÓA (DELETE) ---
    public boolean delete(int guestId) {
        String sql = "DELETE FROM Guests WHERE guest_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, guestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- HÀM PHỤ TRỢ (Để code sạch và dễ bảo trì) ---
    private guests mapResultSetToGuest(ResultSet rs) throws SQLException {
        guests g = new guests();
        g.setGuestId(rs.getInt("guest_id"));
        g.setFullName(rs.getString("full_name"));
        g.setPhoneNumber(rs.getString("phone_number")); // Phải trùng khớp với DB
        g.setIdCardNumber(rs.getString("id_card_number")); // Phải trùng khớp với DB
        return g;
    }
}

