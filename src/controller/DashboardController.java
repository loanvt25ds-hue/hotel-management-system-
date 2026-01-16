package controller;

import DAO.roomsDAO;
import model.rooms;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import DAO.bookingsDAO;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import connection.DBConnection; // Import class kết nối của bạn
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;
public class DashboardController implements Initializable {

    // --- CÁC THÀNH PHẦN FXML ---
    @FXML private StackPane contentArea;
    @FXML private VBox vboxRoomMap;
    @FXML private FlowPane flowPaneRooms;
    @FXML private Button btnStatistic;

    // --- LOGIC DỮ LIỆU ---
    private roomsDAO roomDAO = new roomsDAO();
    private bookingsDAO bookingDAO = new bookingsDAO();
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        checkPermissions();
        loadRoomData();
    }

    // ================= 1. XỬ LÝ MENU (CHUYỂN CẢNH) =================

    @FXML
    private void handleShowRoomMap(ActionEvent event) {
        contentArea.getChildren().removeIf(node -> node != vboxRoomMap);
        vboxRoomMap.setVisible(true);
        loadRoomData();
    }

    @FXML
    private void handleShowEmployeeManagement(ActionEvent event) {
        loadExternalView("/View/EmployeeForm.fxml");
    }

    @FXML
    private void handleStatistic(ActionEvent event) {
        loadExternalView("/View/Statistic.fxml");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadExternalView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            vboxRoomMap.setVisible(false);
            contentArea.getChildren().removeIf(node -> node != vboxRoomMap);
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Không tìm thấy file: " + fxmlPath);
        }
    }

    // ================= 2. XỬ LÝ LOGIC PHÒNG (ROOM MAP) =================

    private void loadRoomData() {
        if (flowPaneRooms == null) return;
        flowPaneRooms.getChildren().clear();
        List<rooms> list = roomDAO.getAll();
        if (list != null) {
            for (rooms room : list) {
                flowPaneRooms.getChildren().add(createRoomCard(room));
            }
        }
    }

    private VBox createRoomCard(rooms room) {
        VBox card = new VBox();
        card.setPrefSize(190, 130);
        String style = "-fx-padding: 20; -fx-background-radius: 15; -fx-cursor: hand; -fx-alignment: center;";

        // 1. Xử lý màu sắc
        String s = room.getStatus();
        String color;

        // Chuẩn hóa chuỗi để so sánh dễ hơn
        String statusCheck = (s != null) ? s.toLowerCase() : "";

        switch (statusCheck) {
            case "available": case "trống":
                color = "#2ecc71"; // Xanh lá
                break;
            case "booked": case "đặt trước":
                color = "#f39c12"; // Vàng cam
                break;
            case "occupied": case "có khách": case "checkedin":
                color = "#e74c3c"; // Đỏ
                break;
            case "cleaning": case "dọn dẹp": case "bẩn":
                color = "#95a5a6"; // Xám (Màu cho Cleaning)
                break;
            default:
                color = "#95a5a6"; // Mặc định xám
        }

        card.setStyle(style + "-fx-background-color:" + color + "; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        // 2. Hiển thị thông tin
        Label name = new Label("P." + room.getRoomNumber());
        name.setStyle("-fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 24px;");

        Label statusLabel = new Label(s);
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        // Lấy tên khách (chỉ hiện khi có khách)
        String guestNameText = "---";
        if (statusCheck.equals("occupied") || statusCheck.equals("có khách") || statusCheck.equals("checkedin")) {
            guestNameText = bookingDAO.getGuestNameByRoomNumber(String.valueOf(room.getRoomNumber()));
            if (guestNameText == null || guestNameText.isEmpty()) guestNameText = "---";
        }
        Label guest = new Label(guestNameText);
        guest.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-style: italic; -fx-font-weight: bold;");

        card.getChildren().addAll(name, statusLabel, guest);

        // Hiệu ứng chuột
        card.setOnMouseEntered(e -> card.setOpacity(0.85));
        card.setOnMouseExited(e -> card.setOpacity(1.0));

        // ============================================================
        // 3. XỬ LÝ SỰ KIỆN CLICK (QUAN TRỌNG NHẤT)
        // ============================================================
        card.setOnMouseClicked(e -> {

            // --- TRƯỜNG HỢP 1: PHÒNG ĐANG DỌN DẸP (CLEANING) ---
            if (statusCheck.equals("cleaning") || statusCheck.equals("dọn dẹp")) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Xác nhận dọn phòng");
                alert.setHeaderText(null);
                alert.setContentText("Xác nhận phòng " + room.getRoomNumber() + " đã sạch sẽ và sẵn sàng đón khách?");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    // Update DB thành Available
                    updateRoomStatus(String.valueOf(room.getRoomNumber()), "Available");
                    // Load lại giao diện ngay lập tức
                    loadRoomData();
                }
            }

            // --- TRƯỜNG HỢP 2: ĐẶT PHÒNG HOẶC CHECK-IN ---
            else if (statusCheck.equals("available") || statusCheck.equals("trống") ||
                    statusCheck.equals("booked") || statusCheck.equals("đặt trước")) {
                openPopup("/View/bookings.fxml", "Đặt phòng / Check-in", room);
            }

            // --- TRƯỜNG HỢP 3: THANH TOÁN / TRẢ PHÒNG ---
            else {
                openPopup("/View/detailview.fxml", "Chi tiết & Thanh toán", room);
            }
        });

        return card;
    }

    // ================= 3. HÀM OPEN POPUP (Đã sửa lỗi) =================
    private void openPopup(String path, String title, rooms room) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Object controller = loader.getController();

            // --- TRƯỜNG HỢP 1: BOOKING CONTROLLER (Đặt phòng / Nhận phòng) ---
            if (controller instanceof BookingController) {
                BookingController bc = (BookingController) controller;

                // Nếu phòng đang BOOKED -> Load dữ liệu khách cũ
                if ("Booked".equalsIgnoreCase(room.getStatus()) || "Đặt trước".equalsIgnoreCase(room.getStatus())) {
                    bc.loadBookingInfoForCheckIn(room.getRoomNumber());
                }
                // Nếu phòng TRỐNG -> Chỉ set số phòng
                else {
                    bc.setRoomNumber(room.getRoomNumber());
                }
            }
            // --- TRƯỜNG HỢP 2: DETAIL CONTROLLER (Thanh toán / Trả phòng) ---
            else if (controller instanceof DetailController) {
                DetailController dc = (DetailController) controller;
                dc.setRoomDetail(room);
            }

            // --- HIỂN THỊ CỬA SỔ ---
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); // Chặn cửa sổ cha

            // Khi đóng popup -> Load lại màu sắc phòng
            stage.setOnHidden(e -> loadRoomData());

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Lỗi khi mở file FXML: " + path);
        }
    }
    // Hàm cập nhật trạng thái phòng nhanh
    private void updateRoomStatus(String roomNumber, String newStatus) {
        String sql = "UPDATE rooms SET status = ? WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, roomNumber);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText("Không thể cập nhật trạng thái phòng: " + e.getMessage());
            alert.show();
        }
    }
    // ================= 4. PHÂN QUYỀN =================
    private void checkPermissions() {
        if (LoginController.currentUser != null && !"Admin".equalsIgnoreCase(LoginController.currentUser.getRole())) {
            if (btnStatistic != null) btnStatistic.setVisible(false);
        }
    }
}