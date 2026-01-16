package controller;

import model.rooms;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

public class MainController {

    @FXML
    private StackPane mainContent; // Vùng chứa nội dung bên phải menu

    /**
     * Hàm dùng chung để tải giao diện vào vùng mainContent
     * Giúp code sạch hơn và dễ bảo trì
     */
    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            // Xóa nội dung cũ và hiển thị nội dung mới
            mainContent.getChildren().clear();
            mainContent.getChildren().add(view);

            System.out.println("Đã tải màn hình: " + fxmlPath);
        } catch (IOException e) {
            System.err.println("Lỗi: Không tìm thấy file FXML tại " + fxmlPath);
            e.printStackTrace();
        }
    }

    /**
     * Nhấn nút "Khách hàng" trên Menu
     */
    @FXML
    private void handleShowGuests() {
        try {
            // Tải file FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/guests.fxml"));
            Parent guestView = loader.load();

            // Hiển thị vào vùng chứa chính
            if (mainContent != null) {
                mainContent.getChildren().clear();
                mainContent.getChildren().add(guestView);
                System.out.println("Chuyển màn hình thành công!");
            } else {
                System.err.println("Lỗi: mainContent chưa được định nghĩa trong FXML chính!");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Nhấn nút "Sơ đồ phòng" trên Menu
     */
    @FXML
    private void handleShowRoomMap() {
        // Thay 'RoomMapView.fxml' bằng tên file sơ đồ phòng thực tế của bạn
        loadView("/view/RoomMapView.fxml");
    }

    /**
     * Xử lý khi click vào một phòng cụ thể (Mở cửa sổ chi tiết)
     */
    @FXML
    private void handleRoomClick(MouseEvent event) {
        try {
            // Lưu ý: Java phân biệt chữ hoa chữ thường (View vs view)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detailview.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Chi tiết phòng");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            System.err.println("Không tìm thấy file detailview.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
