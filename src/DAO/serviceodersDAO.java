package DAO;

import connection.DBConnection;
import model.serviceoders;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class serviceodersDAO {

    // --- 1. THÊM MỚI (CREATE) ---
    public boolean insert(serviceoders s) {
        String sql = """
            INSERT INTO ServiceOrders (booking_id, service_name, unit_price, quantity, total_price)
            VALUES (?, ?, ?, ?, ?)
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, s.getBookingId());
            ps.setString(2, s.getServiceName());
            ps.setBigDecimal(3, s.getUnitPrice());
            ps.setInt(4, s.getQuantity());
            ps.setBigDecimal(5, s.getTotalPrice());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 2. CẬP NHẬT (UPDATE) ---
    public boolean update(serviceoders s) {
        String sql = """
            UPDATE ServiceOrders SET
                booking_id = ?, service_name = ?, unit_price = ?,
                quantity = ?, total_price = ?, created_at = ?
            WHERE order_id = ?
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, s.getBookingId());
            ps.setString(2, s.getServiceName());
            ps.setBigDecimal(3, s.getUnitPrice());
            ps.setInt(4, s.getQuantity());
            ps.setBigDecimal(5, s.getTotalPrice());
            // Xử lý null cho CreatedAt
            ps.setTimestamp(6, s.getCreatedAt() != null ? new Timestamp(s.getCreatedAt().getTime()) : new Timestamp(System.currentTimeMillis()));
            ps.setInt(7, s.getOrderId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 3. XÓA (DELETE) ---
    public boolean delete(int orderId) {
        String sql = "DELETE FROM ServiceOrders WHERE order_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 4. LẤY TẤT CẢ THEO MÃ ĐẶT PHÒNG (READ BY BOOKING) ---
    public List<serviceoders> getAllByBookingId(int bookingId) {
        List<serviceoders> list = new ArrayList<>();
        String sql = "SELECT * FROM ServiceOrders WHERE booking_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToServiceOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- 5. LẤY TẤT CẢ ĐƠN DỊCH VỤ (READ ALL) ---
    public List<serviceoders> getAll() {
        List<serviceoders> list = new ArrayList<>();
        String sql = "SELECT * FROM ServiceOrders ORDER BY created_at DESC";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToServiceOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- HÀM PHỤ TRỢ MAPPING ---
    private serviceoders mapResultSetToServiceOrder(ResultSet rs) throws SQLException {
        serviceoders s = new serviceoders();
        s.setOrderId(rs.getInt("order_id"));
        s.setBookingId(rs.getInt("booking_id"));
        s.setServiceName(rs.getString("service_name"));
        s.setUnitPrice(rs.getBigDecimal("unit_price"));
        s.setQuantity(rs.getInt("quantity"));
        s.setTotalPrice(rs.getBigDecimal("total_price"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
    private void saveServiceToDatabase(int bookingId, String name, double price, int qty) {
        String sql = "INSERT INTO serviceorders (booking_id, service_name, unit_price, quantity, total_price, created_at) "
                + "VALUES (?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            pstmt.setString(2, name);
            pstmt.setDouble(3, price);
            pstmt.setInt(4, qty);
            pstmt.setDouble(5, price * qty);

            pstmt.executeUpdate();
            System.out.println("Đã thêm dịch vụ thành công!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}