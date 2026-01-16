package DAO;

import connection.DBConnection;
import javafx.scene.chart.XYChart;
import model.invoices;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class invoicesDAO {

    // --- 1. LẤY TẤT CẢ (READ ALL) ---
    public List<invoices> getAll() {
        List<invoices> list = new ArrayList<>();
        // Sửa i.bookingId thành i.booking_id
        String sql = "SELECT DISTINCT i.*, g.full_name AS guestName, r.room_number AS roomNumber " +
                "FROM invoices i " +
                "JOIN bookings b ON i.booking_id = b.booking_id " +
                "JOIN guests g ON b.guest_id = g.guest_id " +
                "JOIN rooms r ON b.room_id = r.room_id";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                invoices inv = new invoices();
                inv.setInvoiceId(rs.getInt("invoice_id"));
                inv.setBookingId(rs.getInt("booking_id"));
                inv.setTotalAmount(rs.getBigDecimal("total_amount"));
                inv.setPaymentStatus(rs.getString("payment_status"));
                // Truyền dữ liệu JOIN vào Model
                inv.setGuestName(rs.getString("guestName"));
                inv.setRoomNumber(rs.getString("roomNumber"));
                list.add(inv);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    // --- 2. THÊM MỚI (CREATE) ---
    public boolean insert(invoices i) {
        String sql = """
            INSERT INTO invoices (booking_id, total_amount, payment_status, created_at)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, i.getBookingId());
            ps.setBigDecimal(2, i.getTotalAmount());
            ps.setString(3, i.getPaymentStatus());

            // Sử dụng Timestamp cho ngày tạo hóa đơn
            ps.setTimestamp(4, new Timestamp(System.currentTimeMillis()));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error inserting invoice: " + e.getMessage());
            return false;
        }
    }

    // --- 3. CẬP NHẬT (UPDATE) ---
    public boolean update(invoices i) {
        String sql = """
            UPDATE invoices SET
                booking_id = ?,
                total_amount = ?,
                payment_status = ?
            WHERE invoice_id = ?
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, i.getBookingId());
            ps.setBigDecimal(2, i.getTotalAmount());
            ps.setString(3, i.getPaymentStatus());
            ps.setInt(4, i.getInvoiceId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 4. XÓA (DELETE) ---
    public boolean delete(int invoiceId) {
        String sql = "DELETE FROM invoices WHERE invoice_id = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 5. LẤY THEO ID (Bổ sung cho lộ trình) ---
    public invoices getById(int invoiceId) {
        String sql = "SELECT * FROM invoices WHERE invoice_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }



    // --- HÀM PHỤ TRỢ ĐỂ MAP DỮ LIỆU ---
    private invoices mapResultSetToInvoice(ResultSet rs) throws SQLException {
        invoices inv = new invoices();
        inv.setInvoiceId(rs.getInt("invoice_id"));
        inv.setBookingId(rs.getInt("booking_id"));
        inv.setTotalAmount(rs.getBigDecimal("total_amount"));
        inv.setPaymentStatus(rs.getString("payment_status"));
        // Nếu model invoices có trường createdAt, hãy set vào đây:
        // inv.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return inv;
    }

}