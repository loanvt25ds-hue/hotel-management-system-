
package controller;

import DAO.roomsDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.rooms;
import java.math.BigDecimal;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import java.sql.*;
import connection.DBConnection;
import javafx.scene.control.TextField; // Import thêm cái này nếu chưa có
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import javafx.stage.Stage;
public class RoomController {

        @FXML
        private TextField txtGuestName;  // Ô nhập tên khách

        @FXML
        private TextField txtPhone;      // Ô nhập số điện thoại

        // ... (Các code khác của bạn giữ nguyên)
    @FXML
    private Label lblRoomNumber;
    @FXML
    private TableView<rooms> tableRooms;
    @FXML
    private TableColumn<rooms, Integer> colId;
    @FXML
    private TableColumn<rooms, String> colNumber;
    @FXML
    private TableColumn<rooms, String> colType;
    @FXML
    private TableColumn<rooms, BigDecimal> colPrice;
    @FXML
    private TableColumn<rooms, String> colStatus;
    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtRoomNumber, txtPrice;
    @FXML
    private ComboBox<String> cbRoomType, cbStatus, cbFilterStatus;

    private roomsDAO dao = new roomsDAO();
    private rooms selectedRoom;
    // Thêm các dòng này vào phần khai báo biến của Controller
    @FXML
    private Label lblGuestName;
    @FXML
    private Label lblBookingId;
    @FXML
    private Label lblCheckInDate;
    @FXML
    private Label lblTotalPrice;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cbRoomType.setItems(FXCollections.observableArrayList("Single", "Double", "Suite", "VIP"));
        cbStatus.setItems(FXCollections.observableArrayList("Available", "Occupied", "Cleaning"));
        cbFilterStatus.setItems(FXCollections.observableArrayList("All", "Available", "Occupied", "Cleaning"));
        cbFilterStatus.setValue("All");

        tableRooms.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedRoom = newVal;
                txtRoomNumber.setText(newVal.getRoomNumber());
                cbRoomType.setValue(newVal.getRoomType());
                txtPrice.setText(newVal.getPricePerNight().toString());
                cbStatus.setValue(newVal.getStatus());
            }
        });

        loadData();
    }
    public void loadPendingBooking(String roomNumber) {
        // Truy vấn lấy booking gần nhất có trạng thái 'Pending' hoặc 'Booked' của phòng này
        String sql = "SELECT guest_name, phone FROM bookings " +
                "WHERE room_number = ? AND (status = 'Pending' OR status = 'Booked') " +
                "ORDER BY booking_id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Giả sử textfield tên khách là txtGuestName, sđt là txtPhone
                if(txtGuestName != null) txtGuestName.setText(rs.getString("guest_name"));
                if(txtPhone != null) txtPhone.setText(rs.getString("phone"));

                // Gợi ý: Có thể disable nút "Đặt trước", chỉ hiện nút "Nhận phòng"
                // btnBooking.setDisable(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void loadData() {
        tableRooms.setItems(FXCollections.observableArrayList(dao.getAll()));
    }

    // --- CÁC HÀM XỬ LÝ DIALOG ĐẶT PHÒNG ---

    // FIX: Đổi 'Room' thành 'rooms' để khớp với Model của bạn
    public void openAddGuestDialog(rooms room) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Đặt phòng: " + room.getRoomNumber());
        dialog.setHeaderText("Nhập thông tin khách hàng mới");

        TextField txtName = new TextField();
        txtName.setPromptText("Tên khách hàng");
        TextField txtPhone = new TextField();
        txtPhone.setPromptText("Số điện thoại");
        TextField txtIDCard = new TextField();
        txtIDCard.setPromptText("Số CCCD");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        grid.add(new Label("Tên khách:"), 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(new Label("Số điện thoại:"), 0, 1);
        grid.add(txtPhone, 1, 1);
        grid.add(new Label("CCCD:"), 0, 2);
        grid.add(txtIDCard, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String name = txtName.getText();
                String phone = txtPhone.getText();
                String idCard = txtIDCard.getText();

                if (!name.isEmpty()) {
                    // FIX: Sử dụng room.getRoomId() thay vì getId()
                    saveNewBooking(room.getRoomId(), name, phone, idCard);
                    loadData(); // Cập nhật lại bảng
                }
            }
        });
    }
    public void setRoomData(rooms room) {
        this.selectedRoom = room;

        // Hiển thị số phòng lên giao diện để người dùng biết đang check-in phòng nào
        if (lblRoomNumber != null) {
            lblRoomNumber.setText(room.getRoomNumber());
        }
    }
    @FXML
    private void handleSave() {
        try {
            rooms r = new rooms();
            r.setRoomNumber(txtRoomNumber.getText());
            r.setRoomType(cbRoomType.getValue());
            r.setPricePerNight(new BigDecimal(txtPrice.getText()));
            r.setStatus(cbStatus.getValue());
            if (dao.insert(r)) {
                loadData();
                handleReset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        // Logic tìm kiếm phòng
        String keyword = txtSearch.getText();
        System.out.println("Đang tìm kiếm với từ khóa: " + keyword);
        // Bạn có thể gọi dao.search(keyword) tại đây nếu đã viết trong DAO
    }

    @FXML
    private void handleUpdate() {
        if (selectedRoom == null) return;
        try {
            selectedRoom.setRoomNumber(txtRoomNumber.getText());
            selectedRoom.setRoomType(cbRoomType.getValue());
            selectedRoom.setPricePerNight(new BigDecimal(txtPrice.getText()));
            selectedRoom.setStatus(cbStatus.getValue());
            if (dao.update(selectedRoom)) {
                loadData();
                handleReset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        // Tạm thời để trống hoặc viết logic xóa phòng tại đây
        System.out.println("Nút Xóa đã được nhấn nhưng chưa có logic xử lý.");
    }

    public void loadRoomDetails(int roomId) {
        // 1. Khai báo câu lệnh SQL bạn vừa hỏi
        String sql = "SELECT g.full_name, b.booking_id, b.booking_date " +
                "FROM bookings b " +
                "JOIN guests g ON b.guest_id = g.guest_id " +
                "WHERE b.room_id = ? AND b.status = 'Occupied' " +
                "ORDER BY b.booking_date DESC LIMIT 1";

        try (Connection conn = connection.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // 2. Đổ dữ liệu từ Database vào các Label trên giao diện
                String name = rs.getString("full_name");
                int bookingId = rs.getInt("booking_id");
                Timestamp date = rs.getTimestamp("booking_date");

                // Giả sử bạn có các Label tương ứng trên UI:
                lblGuestName.setText(name);         // Thay cho chữ N/A
                lblBookingId.setText("Mã: " + bookingId); // Thay cho chữ Trống
                lblCheckInDate.setText(date.toString());
            } else {
                // Nếu không tìm thấy ai đang ở phòng này
                lblGuestName.setText("N/A");
                lblBookingId.setText("Trống");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleReset() {
        txtRoomNumber.clear();
        txtPrice.clear();
        cbRoomType.setValue(null);
        cbStatus.setValue(null);
        selectedRoom = null;
    }

    public void setRoom(rooms room) {
        this.selectedRoom = room;
        if (room != null) {
            // Điền thông tin lên giao diện quản lý (nếu có)
            txtRoomNumber.setText(room.getRoomNumber());
            cbRoomType.setValue(room.getRoomType());
            txtPrice.setText(room.getPricePerNight().toString());
            cbStatus.setValue(room.getStatus());

            // CHÍNH SỬA TẠI ĐÂY: Nếu click từ Dashboard vào ô trống
            if ("Available".equalsIgnoreCase(room.getStatus())) {
                // Sử dụng Platform.runLater để đảm bảo giao diện đã load xong mới hiện Dialog
                javafx.application.Platform.runLater(() -> {
                    openAddGuestDialog(room);
                });
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void saveNewBooking(int roomId, String name, String phone, String idCard) {
        // 1. Thêm đầy đủ các cột mà Database đang yêu cầu (dựa trên các lỗi Warning bạn chụp)
        String sqlInsertGuest = "INSERT INTO guests (full_name, phone_number, id_card_number) VALUES (?, ?, ?)";

        // Cập nhật: Thêm user_id, check_in, room_price để tránh lỗi "doesn't have a default value"
        String sqlInsertBooking = "INSERT INTO bookings (room_id, guest_id, booking_date, status, user_id, check_in) " +
                "VALUES (?, ?, NOW(), 'Occupied', 1, NOW())";

        String sqlUpdateRoom = "UPDATE rooms SET status = 'Occupied' WHERE room_id = ?";

        Connection conn = null;
        try {
            conn = connection.DBConnection.getConnection();
            conn.setAutoCommit(false);

            int guestId = -1;
            // Lưu khách hàng
            try (PreparedStatement psGuest = conn.prepareStatement(sqlInsertGuest, Statement.RETURN_GENERATED_KEYS)) {
                psGuest.setString(1, name);
                psGuest.setString(2, phone);
                psGuest.setString(3, idCard);
                psGuest.executeUpdate();
                ResultSet rs = psGuest.getGeneratedKeys();
                if (rs.next()) guestId = rs.getInt(1);
            }

            if (guestId != -1) {
                // QUAN TRỌNG: Lưu vào bảng bookings
                try (PreparedStatement psBooking = conn.prepareStatement(sqlInsertBooking)) {
                    psBooking.setInt(1, roomId);
                    psBooking.setInt(2, guestId);
                    psBooking.executeUpdate();
                }

                // Cập nhật trạng thái phòng
                try (PreparedStatement psRoom = conn.prepareStatement(sqlUpdateRoom)) {
                    psRoom.setInt(1, roomId);
                    psRoom.executeUpdate();
                }

                conn.commit();
                // Sau khi commit thành công, dữ liệu mới thực sự có trong DB
                System.out.println("Đã lưu vào bookings thành công cho phòng: " + roomId);
            }
        } catch (SQLException e) {
            if (conn != null) try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        }
    }
}