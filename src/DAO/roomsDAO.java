package DAO;

import connection.DBConnection;
import model.rooms;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class roomsDAO {

    // --- 1. THÊM MỚI ---
    public boolean insert(rooms r) {
        String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, status) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, r.getRoomNumber());
            ps.setString(2, r.getRoomType());
            ps.setBigDecimal(3, r.getPricePerNight());
            ps.setString(4, r.getStatus());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- roomsDAO.java: PHIÊN BẢN MỚI NHẤT (FIX LỖI KHÔNG HIỆN TÊN TỪ GUI) ---
// --- 2. LẤY TẤT CẢ (Đã sửa SQL chuẩn theo ảnh database) ---
    public List<rooms> getAll() {
        List<rooms> list = new ArrayList<>();
        Connection c = DBConnection.getConnection();

        if (c == null) return list;

        // LƯU Ý: Kiểm tra kỹ xem bảng 'rooms' của bạn là 'room_id' hay chỉ là 'id'
        // Ở dưới tôi đang dùng 'r.room_id', nếu lỗi hãy đổi thành 'r.id'
        String sql = "SELECT r.*, " +
                "(SELECT g.full_name " +
                " FROM bookings b " +
                " JOIN guests g ON b.guest_id = g.guest_id " +
                " WHERE b.room_id = r.room_id " + // <-- Nếu bảng rooms dùng cột 'id', sửa chỗ này thành: b.room_id = r.id
                " ORDER BY b.booking_id DESC LIMIT 1) AS guest_name " +
                "FROM rooms r " +
                "ORDER BY r.room_number ASC";

        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToRoom(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- 3. LẤY THEO ID (Copy logic y hệt getAll để lấy được tên) ---
    public rooms getById(int roomId) {
        String sql = "SELECT r.*, " +
                "(SELECT g.full_name " +
                " FROM bookings b " +
                " JOIN guests g ON b.guest_id = g.guest_id " +
                " WHERE b.room_id = r.room_id " +
                " ORDER BY b.booking_id DESC LIMIT 1) AS guest_name " +
                "FROM rooms r WHERE r.room_id = ?"; // <-- Kiểm tra 'room_id' hay 'id'

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- HÀM MAP DỮ LIỆU (Sửa để tránh lỗi nếu thiếu cột) ---
    private rooms mapResultSetToRoom(ResultSet rs) throws SQLException {
        rooms r = new rooms();

        // Kiểm tra xem bảng rooms của bạn dùng 'room_id' hay 'id'
        // Nếu chạy dòng dưới bị lỗi, hãy thử: r.setRoomId(rs.getInt("id"));
        try { r.setRoomId(rs.getInt("room_id")); } catch (Exception e) { r.setRoomId(rs.getInt("id")); }

        r.setRoomNumber(rs.getString("room_number"));
        r.setRoomType(rs.getString("room_type"));
        r.setPricePerNight(rs.getBigDecimal("price_per_night"));
        r.setStatus(rs.getString("status"));

        // Lấy tên khách (An toàn: nếu không có cột guest_name cũng không lỗi)
        try {
            r.setGuestName(rs.getString("guest_name"));
        } catch (SQLException e) {
            r.setGuestName(null);
        }

        // --- QUAN TRỌNG: BỎ stay_info NẾU DB KHÔNG CÓ ---
        // Dòng này gây lỗi nếu bảng rooms không có cột 'stay_info'
        // r.setStayInfo(rs.getString("stay_info"));

        return r;
    }
    // --- 4. CẬP NHẬT ---
    public boolean update(rooms r) {
        String sql = "UPDATE rooms SET room_number=?, room_type=?, price_per_night=?, status=? WHERE room_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, r.getRoomNumber());
            ps.setString(2, r.getRoomType());
            ps.setBigDecimal(3, r.getPricePerNight());
            ps.setString(4, r.getStatus());
            ps.setInt(5, r.getRoomId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 5. CẬP NHẬT TRẠNG THÁI ---
    public boolean updateStatus(int roomId, String status) {
        String sql = "UPDATE rooms SET status=? WHERE room_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 6. XÓA ---
    public boolean delete(int roomId) {
        String sql = "DELETE FROM rooms WHERE room_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
