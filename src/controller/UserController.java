package controller;

import DAO.usersDAO;
import model.users;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class UserController {

    // Khai báo các thành phần giao diện
    @FXML private TableView<users> tblUsers;
    @FXML private TableColumn<users, Integer> colId;
    @FXML private TableColumn<users, String> colUsername;
    @FXML private TableColumn<users, String> colFullName;
    @FXML private TableColumn<users, String> colRole;

    @FXML private TextField txtUsername, txtFullName;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbRole;

    private usersDAO dao = new usersDAO();
    private users selectedUser;

    @FXML
    public void initialize() {
        // 1. Kết nối cột
        colId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        // 2. ComboBox
        cbRole.setItems(FXCollections.observableArrayList("Admin", "Staff", "Manager"));

        // 3. Sự kiện click bảng
        tblUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedUser = newVal;
                txtUsername.setText(newVal.getUsername());
                txtFullName.setText(newVal.getFullName());
                cbRole.setValue(newVal.getRole());
                txtPassword.clear();
            }
        });

        loadData();
    }

    @FXML
    private void handleCancel() {
        // Khi nhấn Hủy, ta sẽ Reset lại form cho trống (tái sử dụng hàm handleReset)
        handleReset();
    }
    private void loadData() {
        // Đảm bảo gọi đúng getAllUsers() (số nhiều, viết hoa U)
        ObservableList<users> list = FXCollections.observableArrayList(dao.getAllUsers());
        tblUsers.setItems(list);
    }

    // --- CÁC HÀM XỬ LÝ SỰ KIỆN ---

    @FXML
    private void handleInsert() {
        if (txtUsername.getText().isEmpty() || txtPassword.getText().isEmpty() || cbRole.getValue() == null) {
            showAlert("Cảnh báo", "Vui lòng nhập đầy đủ Username, Password và Role!");
            return;
        }

        users u = new users();
        u.setUsername(txtUsername.getText());
        u.setPassword(txtPassword.getText());
        u.setFullName(txtFullName.getText());
        u.setRole(cbRole.getValue());

        // Mặc định email/phone rỗng để tránh lỗi null khi insert vào DB (nếu giao diện này không có nhập)
        u.setEmail("");
        u.setPhone("");

        // [SỬA LỖI QUAN TRỌNG]: Đổi dao.insert(u) thành dao.addUser(u)
        if (dao.addUser(u)) {
            showAlert("Thành công", "Đã thêm người dùng mới!");
            loadData();
            handleReset();
        } else {
            showAlert("Lỗi", "Thêm thất bại (Có thể trùng Username).");
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedUser == null) {
            showAlert("Lỗi", "Vui lòng chọn người dùng cần cập nhật!");
            return;
        }

        selectedUser.setUsername(txtUsername.getText());
        selectedUser.setFullName(txtFullName.getText());
        selectedUser.setRole(cbRole.getValue());

        if (!txtPassword.getText().isEmpty()) {
            selectedUser.setPassword(txtPassword.getText());
        }

        if (dao.update(selectedUser)) {
            showAlert("Thành công", "Đã cập nhật thông tin!");
            loadData();
            tblUsers.refresh();
        } else {
            showAlert("Lỗi", "Cập nhật thất bại.");
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedUser == null) {
            showAlert("Lỗi", "Vui lòng chọn người dùng cần xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xóa user: " + selectedUser.getUsername() + "?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (dao.delete(selectedUser.getUserId())) {
                showAlert("Thành công", "Đã xóa người dùng!");
                loadData();
                handleReset();
            } else {
                showAlert("Lỗi", "Xóa thất bại.");
            }
        }
    }

    @FXML
    private void handleReset() {
        txtUsername.clear();
        txtPassword.clear();
        txtFullName.clear();
        cbRole.setValue(null);
        selectedUser = null;
        tblUsers.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}