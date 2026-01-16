package controller;

import application.MainApp;
import DAO.usersDAO; // Import DAO để gọi hàm login
import model.users;  // Import Model users
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    // Biến static lưu trữ người dùng hiện tại (Session)
    public static users currentUser;

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> roleBox;

    @FXML
    public void initialize() {
        if (roleBox != null) {
            // Danh sách quyền phải khớp với Database (chú ý chữ hoa/thường)
            roleBox.setItems(FXCollections.observableArrayList("Admin", "Staff"));
            roleBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        // 1. Kiểm tra các thành phần giao diện có bị null không (tránh NullPointerException)
        if (txtUsername == null || txtPassword == null || roleBox == null) {
            System.err.println("LỖI: Các thành phần UI chưa được kết nối fx:id trong SceneBuilder!");
            return;
        }

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String selectedRole = roleBox.getValue(); // Quyền người dùng chọn trên giao diện

        // 2. Kiểm tra nhập liệu trống
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ tài khoản/mật khẩu!");
            return;
        }

        // 3. GỌI DATABASE KIỂM TRA (Thay thế đoạn code cứng cũ)
        usersDAO dao = new usersDAO();
        users userFromDB = dao.login(username, password);

        if (userFromDB != null) {
            // Đăng nhập thành công (User/Pass đúng).
            // Bây giờ kiểm tra xem Quyền (Role) họ chọn có khớp với trong DB không?

            // So sánh role trong DB (userFromDB.getRole()) với role trên ComboBox (selectedRole)
            if (userFromDB.getRole().equalsIgnoreCase(selectedRole)) {

                // --- ĐÚNG HẾT: LƯU SESSION VÀ CHUYỂN CẢNH ---
                currentUser = userFromDB; // Lưu toàn bộ thông tin user lấy từ DB

                System.out.println("-> Đăng nhập thành công: " + currentUser.getFullName());
                MainApp.showDashboardView(); // Chuyển sang trang chủ

            } else {
                showAlert("Sai quyền truy cập",
                        "Tài khoản này là '" + userFromDB.getRole() +
                                "' chứ không phải '" + selectedRole + "'. Vui lòng chọn lại!");
            }
        } else {
            showAlert("Đăng nhập thất bại", "Sai tên tài khoản hoặc mật khẩu!");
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
