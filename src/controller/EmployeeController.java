package controller;

import DAO.usersDAO;
import model.users;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class EmployeeController {

    // --- 1. KHAI BÁO CÁC BIẾN ---
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private ComboBox<String> cbRole;
    @FXML private TextField txtPosition;

    @FXML private RadioButton rbFullTime;
    @FXML private RadioButton rbPartTime;
    @FXML private ToggleGroup workTypeGroup;

    private usersDAO dao = new usersDAO();

    // --- 2. HÀM XỬ LÝ NÚT LƯU ---
    @FXML
    private void handleSaveEmployee() {
        // Kiểm tra dữ liệu nhập
        if (txtUsername.getText().isEmpty() || txtPassword.getText().isEmpty() || cbRole.getValue() == null) {
            showAlert("Lỗi", "Vui lòng nhập Username, Password và chọn Vai trò!");
            return;
        }

        // Tạo đối tượng users
        users u = new users();
        u.setUsername(txtUsername.getText());
        u.setPassword(txtPassword.getText());
        u.setFullName(txtFullName.getText());
        u.setRole(cbRole.getValue());

        // --- LƯU Ý QUAN TRỌNG ---
        // Nếu file model/users.java và Database chưa có Email/Phone thì tạm thời comment lại
        // để tránh lỗi SQL hoặc lỗi biên dịch.
        // u.setEmail(txtEmail.getText());
        // u.setPhone(txtPhone.getText());

        // Gọi DAO để lưu vào database
        if (dao.addUser(u)) {
            showAlert("Thành công", "Đã thêm nhân viên mới!");

            // --- SỬA LỖI Ở ĐÂY ---
            // Thay vì đóng cửa sổ (bị văng app), ta gọi hàm quay về Dashboard
            returnToDashboard();
        } else {
            showAlert("Thất bại", "Không thể thêm (Có thể trùng Username).");
        }
    }

    // --- 3. HÀM XỬ LÝ NÚT HỦY ---
    @FXML
    private void handleCancel() {
        // Khi hủy cũng quay về Dashboard thay vì đóng app
        returnToDashboard();
    }

    // --- 4. HÀM CHUYỂN CẢNH VỀ DASHBOARD (AN TOÀN) ---
    private void returnToDashboard() {
        try {
            // Xác định đường dẫn file Dashboard
            // Hãy chắc chắn file Dashboard.fxml nằm trong thư mục /View/
            String path = "/View/Dashboard.fxml";
            var resource = getClass().getResource(path);

            if (resource == null) {
                showAlert("Lỗi nghiêm trọng", "Không tìm thấy file: " + path + "\nKiểm tra lại thư mục View!");
                return;
            }

            // Nạp file Dashboard
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            // Lấy Stage hiện tại và thay thế Scene
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải giao diện chính: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}