package DAO;

import connection.DBConnection;
import model.bookings;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
public class bookingsDAO {

// File: BookingDAO.java

    public String getCurrentGuestName(int roomId) {
        String guestName = "---";

        // Câu lệnh SQL chuẩn
        String sql = "SELECT g.full_name FROM bookings b " +
                "JOIN guests g ON b.guest_id = g.guest_id " +
                "WHERE b.room_id = ? AND b.status = 'CheckedIn' " +
                "ORDER BY b.booking_id DESC LIMIT 1";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, roomId);

            // --- DÒNG DEBUG QUAN TRỌNG ---
            // System.out.println("Đang tìm khách cho Room ID: " + roomId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                guestName = rs.getString("full_name");
                // System.out.println("-> Tìm thấy: " + guestName);
            } else {
                // System.out.println("-> Không tìm thấy ai (RS rỗng)");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return guestName;
    }
    public boolean checkoutBooking(int bookingId, BigDecimal totalAmount) {
        // Cập nhật trạng thái thành 'CheckedOut', set ngày checkout là hiện tại và lưu tổng tiền
        String sql = "UPDATE bookings SET status = 'CheckedOut', check_out = NOW(), total_amount = ?, payment_status = 'Paid' WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, totalAmount);
            ps.setInt(2, bookingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // --- HÀM MỚI: Dùng cho Dashboard (tìm bằng Số phòng dạng String "101") ---
    public String getGuestNameByRoomNumber(String roomNumber) {
        String guestName = "---";

        // Lưu ý: Tôi dùng JOIN rooms r để đảm bảo lấy đúng số phòng
        // Status: Kiểm tra cả 'CheckedIn' và 'Occupied' để chắc chắn bắt được khách đang ở
        String sql = "SELECT g.full_name " +
                "FROM bookings b " +
                "JOIN guests g ON b.guest_id = g.guest_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "WHERE r.room_number = ? " +
                "AND b.status IN ('CheckedIn', 'Occupied') " +
                "ORDER BY b.booking_id DESC LIMIT 1";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, roomNumber);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                guestName = rs.getString("full_name");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return guestName;
    }
    public bookings getBookingByRoomId(int roomId) {
        Connection c = DBConnection.getConnection();
        bookings b = null;

        // --- GIẢI THÍCH SQL MỚI ---
        // 1. IFNULL(g.full_name, 'Khách vãng lai'): Nếu không tìm thấy tên, tự hiện 'Khách vãng lai'
        // 2. COALESCE(b.check_in, b.booking_date, NOW()): Nếu check_in bị NULL, lấy ngày tạo đơn. Nếu ngày tạo đơn NULL, lấy giờ hiện tại.
        // 3. TIMESTAMPDIFF: Tự tính số ngày khách đã ở để ra tiền.
        String sql = "SELECT b.*, " +
                "IFNULL(g.full_name, 'Khách vãng lai') AS guest_name_fixed, " +
                "r.price_per_night, " +
                "COALESCE(b.check_in, b.booking_date, NOW()) AS real_check_in, " +
                "TIMESTAMPDIFF(DAY, COALESCE(b.check_in, b.booking_date, NOW()), NOW()) AS days_stayed " +
                "FROM bookings b " +
                "LEFT JOIN guests g ON b.guest_id = g.guest_id " + // Dùng LEFT JOIN để lỡ mất khách thì vẫn hiện booking
                "JOIN rooms r ON b.room_id = r.room_id " +
                "WHERE b.room_id = ? " +
                "AND b.status NOT IN ('Cancelled', 'CheckedOut') " +
                "ORDER BY b.booking_id DESC LIMIT 1";

        try {
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                b = new bookings();
                b.setBookingId(rs.getInt("booking_id"));
                b.setGuestId(rs.getInt("guest_id"));
                b.setRoomId(rs.getInt("room_id"));

                // Lấy tên đã được xử lý (không bao giờ sợ null)
                b.setGuestName(rs.getString("guest_name_fixed"));

                BigDecimal price = rs.getBigDecimal("price_per_night");
                b.setRoomPrice(price);

                // Xử lý ngày check-in (Đã vá lỗi NULL bằng SQL)
                java.sql.Timestamp tsIn = rs.getTimestamp("real_check_in");
                b.setCheckIn(new java.util.Date(tsIn.getTime()));

                // Xử lý ngày check-out
                java.sql.Timestamp tsOut = rs.getTimestamp("check_out");
                if (tsOut != null) b.setCheckOut(new java.util.Date(tsOut.getTime()));

                // TÍNH TIỀN TỰ ĐỘNG (FIX LỖI 0 VNĐ)
                BigDecimal dbTotal = rs.getBigDecimal("total_amount");
                // Nếu database lưu 0 đồng hoặc null -> Tự tính lại
                if (dbTotal == null || dbTotal.compareTo(BigDecimal.ZERO) == 0) {
                    long days = rs.getLong("days_stayed");
                    if (days < 1) days = 1; // Ở ít nhất 1 ngày

                    // Tiền = Giá phòng * Số ngày
                    if (price != null) {
                        b.setTotalAmount(price.multiply(new BigDecimal(days)));
                    }
                } else {
                    b.setTotalAmount(dbTotal);
                }

                b.setStatus(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return b;
    }

    public int getActiveBookingId(String roomNumber) {
        // Chỉ lấy những booking có trạng thái là 'Confirmed' hoặc 'Checked-in'
        // và chưa thanh toán (payment_status = 'Unpaid' hoặc null)
        String sql = "SELECT booking_id FROM bookings " +
                "WHERE room_number = ? AND payment_status IS NULL OR payment_status = 'Unpaid' " +
                "ORDER BY booking_id DESC LIMIT 1";

        Connection conn = DBConnection.getConnection();
        if (conn == null) return -1;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("booking_id");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy Booking ID: " + e.getMessage());
        }

        // Nếu trả về -1 nghĩa là phòng này đang trống hoặc không có thông tin đặt phòng
        return -1;
    }
    public int getActiveBookingByRoomId(int roomId) {
        String sql = "SELECT booking_id FROM bookings WHERE room_id = ? AND status = 'CheckedIn' LIMIT 1";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("booking_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Trả về -1 nếu không tìm thấy booking nào đang hoạt động
    }

    // --- CÁC THAO TÁC CƠ BẢN (CRUD) ---

    public void updateStatus(int id, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean insert(bookings b) {
        String sql = "INSERT INTO Bookings (guest_id, room_id, user_id, check_in, check_out, room_price, total_amount, payment_status, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getGuestId());
            ps.setInt(2, b.getRoomId());
            ps.setInt(3, b.getUserId());
            ps.setTimestamp(4, b.getCheckIn() != null ? new Timestamp(b.getCheckIn().getTime()) : null);
            ps.setTimestamp(5, b.getCheckOut() != null ? new Timestamp(b.getCheckOut().getTime()) : null);
            ps.setBigDecimal(6, b.getRoomPrice());
            ps.setBigDecimal(7, b.getTotalAmount());
            ps.setString(8, b.getPaymentStatus());
            ps.setString(9, b.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(bookings b) {
        String sql = "UPDATE Bookings SET guest_id = ?, room_id = ?, user_id = ?, check_in = ?, check_out = ?, " +
                "room_price = ?, total_amount = ?, payment_status = ?, status = ? WHERE booking_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getGuestId());
            ps.setInt(2, b.getRoomId());
            ps.setInt(3, b.getUserId());
            ps.setTimestamp(4, b.getCheckIn() != null ? new Timestamp(b.getCheckIn().getTime()) : null);
            ps.setTimestamp(5, b.getCheckOut() != null ? new Timestamp(b.getCheckOut().getTime()) : null);
            ps.setBigDecimal(6, b.getRoomPrice());
            ps.setBigDecimal(7, b.getTotalAmount());
            ps.setString(8, b.getPaymentStatus());
            ps.setString(9, b.getStatus());
            ps.setInt(10, b.getBookingId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<bookings> getAllBookings() {
        List<bookings> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToBooking(rs));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public bookings getById(int bookingId) {
        String sql = "SELECT * FROM Bookings WHERE booking_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBooking(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // --- HÀM TRỢ GIÚP (HELPER) ---

    private bookings mapResultSetToBooking(ResultSet rs) throws SQLException {
        bookings b = new bookings();
        b.setBookingId(rs.getInt("booking_id"));
        b.setGuestId(rs.getInt("guest_id"));
        b.setRoomId(rs.getInt("room_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setCheckIn(rs.getTimestamp("check_in"));
        b.setCheckOut(rs.getTimestamp("check_out"));
        b.setRoomPrice(rs.getBigDecimal("room_price"));
        b.setTotalAmount(rs.getBigDecimal("total_amount"));
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setStatus(rs.getString("status"));
        return b;
    }
}