package controller;

import connection.DBConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class BookingController {

    // --- 1. KHAI BÁO CÁC BIẾN FXML ---
    @FXML
    private Label lblRoomNumber;
    @FXML
    private TextField txtGuestName;
    @FXML
    private TextField txtPhone;
    @FXML
    private DatePicker dpCheckIn;
    @FXML
    private DatePicker dpCheckOut;
    @FXML
    private Button btnBook;
    @FXML
    private Button btnCheckInNow;

    private String currentRoomNumber;

    // --- 2. HÀM NHẬN SỐ PHÒNG TỪ DASHBOARD ---
    public void setRoomNumber(String roomNumber) {
        this.currentRoomNumber = roomNumber;
        if (lblRoomNumber != null) {
            lblRoomNumber.setText("Phòng: " + roomNumber);
        }
        // Mặc định ngày check-in là hôm nay
        if (dpCheckIn != null && dpCheckIn.getValue() == null) {
            dpCheckIn.setValue(LocalDate.now());
        }
    }

    // --- 3. HÀM LOAD DỮ LIỆU KHÁCH CŨ (Dùng khi phòng đang có khách đặt trước) ---
    public void loadBookingInfoForCheckIn(String roomNumber) {
        setRoomNumber(roomNumber);

        String sql = "SELECT g.full_name, g.phone_number, b.check_in, b.check_out " +
                "FROM bookings b " +
                "JOIN guests g ON b.guest_id = g.guest_id " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "WHERE r.room_number = ? AND b.status = 'Pending' " +
                "ORDER BY b.booking_id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                txtGuestName.setText(rs.getString("full_name"));
                txtPhone.setText(rs.getString("phone_number"));

                if (rs.getDate("check_in") != null)
                    dpCheckIn.setValue(rs.getDate("check_in").toLocalDate());

                if (rs.getDate("check_out") != null)
                    dpCheckOut.setValue(rs.getDate("check_out").toLocalDate());

                if (btnBook != null) btnBook.setDisable(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- 4. SỰ KIỆN NÚT BẤM ---
    @FXML
    private void handleBookingOnly(ActionEvent event) {
        if (validateInput()) {
            // Đặt trước: Lưu booking trạng thái 'Pending', Cập nhật phòng trạng thái 'Booked' (Màu cam)
            processTransaction("Pending", "Booked");
        }
    }

    @FXML
    private void handleCheckInNow(ActionEvent event) {
        if (validateInput()) {
            // Nhận phòng ngay: Lưu booking trạng thái 'CheckedIn', Cập nhật phòng trạng thái 'Occupied' (Màu đỏ)
            processTransaction("CheckedIn", "Occupied");
        }
    }

    // --- 5. HÀM XỬ LÝ GIAO DỊCH (TRANSACTION) ---
    private void processTransaction(String bookingStatus, String roomStatus) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            conn.setAutoCommit(false); // Bắt đầu Transaction

            // --- BƯỚC A: LẤY ID PHÒNG THỰC TẾ TỪ DATABASE (Fix lỗi Foreign Key) ---
            String roomNameText = lblRoomNumber.getText().replace("Phòng: ", "").trim();
            int roomId = getActualRoomId(roomNameText, conn);

            if (roomId == -1) {
                throw new SQLException("Lỗi: Không tìm thấy ID cho số phòng " + roomNameText);
            }

            // --- BƯỚC B: THÊM KHÁCH HÀNG (BẢNG GUESTS) ---
            String sqlGuest = "INSERT INTO guests (full_name, phone_number) VALUES (?, ?)";
            int guestId = 0;

            try (PreparedStatement psGuest = conn.prepareStatement(sqlGuest, Statement.RETURN_GENERATED_KEYS)) {
                psGuest.setString(1, txtGuestName.getText());
                psGuest.setString(2, txtPhone.getText());
                psGuest.executeUpdate();

                try (ResultSet rs = psGuest.getGeneratedKeys()) {
                    if (rs.next()) {
                        guestId = rs.getInt(1);
                    }
                }
            }

            if (guestId == 0) throw new SQLException("Lỗi: Không tạo được ID khách hàng.");

            // --- BƯỚC C: THÊM ĐẶT PHÒNG (BẢNG BOOKINGS) ---
            String sqlBooking = "INSERT INTO bookings (guest_id, room_id, user_id, check_in, check_out, room_price, total_amount, payment_status, status, booking_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

            try (PreparedStatement psBooking = conn.prepareStatement(sqlBooking)) {
                psBooking.setInt(1, guestId);
                psBooking.setInt(2, roomId);
                psBooking.setInt(3, 1); // Lưu ý: Đảm bảo bảng users có ID = 1

                psBooking.setDate(4, java.sql.Date.valueOf(dpCheckIn.getValue()));

                // Xử lý ngày check-out (Nếu không chọn mặc định +1 ngày)
                java.sql.Date checkOutDate = (dpCheckOut.getValue() != null)
                        ? java.sql.Date.valueOf(dpCheckOut.getValue())
                        : java.sql.Date.valueOf(dpCheckIn.getValue().plusDays(1));
                psBooking.setDate(5, checkOutDate);

                psBooking.setDouble(6, 0.0);
                psBooking.setDouble(7, 0.0);
                psBooking.setString(8, "Unpaid");
                psBooking.setString(9, bookingStatus);

                psBooking.executeUpdate();
            }

            // --- BƯỚC D: CẬP NHẬT TRẠNG THÁI PHÒNG (BẢNG ROOMS) ---
            updateRoomStatus(roomId, roomStatus, conn);

            conn.commit(); // Xác nhận lưu tất cả vào DB
            showAlert("Thành công", "Giao dịch thành công! Trạng thái phòng: " + roomStatus);
            closeWindow();

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            showAlert("Lỗi Giao Dịch", "Chi tiết lỗi: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // --- CÁC HÀM PHỤ TRỢ ---

    // Hàm update trạng thái phòng (Dùng chung connection của transaction)
    private void updateRoomStatus(int roomId, String status, Connection conn) throws SQLException {
        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomId);
            ps.executeUpdate();
        }
    }

    // Hàm lấy ID phòng từ số phòng (Ví dụ "P.101" -> 1)
    private int getActualRoomId(String roomNumber, Connection conn) throws SQLException {
        String sql = "SELECT room_id FROM rooms WHERE room_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("room_id");
                }
            }
        }
        return -1;
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) txtGuestName.getScene().getWindow();
        stage.close();
    }

    private boolean validateInput() {
        if (txtGuestName.getText().isEmpty() || txtPhone.getText().isEmpty()) {
            showAlert("Thiếu thông tin", "Vui lòng nhập tên và số điện thoại!");
            return false;
        }
        if (dpCheckIn.getValue() == null) {
            showAlert("Thiếu thông tin", "Vui lòng chọn ngày Check-in!");
            return false;
        }
        return true;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.show();
    }
}