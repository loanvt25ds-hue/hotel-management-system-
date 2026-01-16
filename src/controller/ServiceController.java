package controller;

import DAO.serviceodersDAO;
import DAO.bookingsDAO;
import model.serviceoders;
import model.rooms;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;

public class ServiceController {

    // --- CÁC THÀNH PHẦN GIAO DIỆN (UI COMPONENTS) ---
    @FXML private TableView<serviceoders> tblService;
    @FXML private TableColumn<serviceoders, String> colName;
    @FXML private TableColumn<serviceoders, BigDecimal> colPrice;
    @FXML private TableColumn<serviceoders, Integer> colQuantity;
    @FXML private TableColumn<serviceoders, BigDecimal> colTotal;
    @FXML private TextField txtServiceName, txtUnitPrice, txtQuantity;
    @FXML private Label lblRoomInfo, lblTotalServiceBill;

    // --- BIẾN DỮ LIỆU (DATA VARIABLES) ---
    private serviceodersDAO dao = new serviceodersDAO();
    private rooms currentRoom;
    private int currentBookingId = -1;
    private ObservableList<serviceoders> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Cấu hình các cột bảng
        colName.setCellValueFactory(new PropertyValueFactory<>("serviceName"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        // Sự kiện chọn dòng trên bảng
        tblService.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtServiceName.setText(newSelection.getServiceName());
                txtUnitPrice.setText(newSelection.getUnitPrice().toString());
                txtQuantity.setText(String.valueOf(newSelection.getQuantity()));
            }
        });
    }

    /**
     * Nhận dữ liệu phòng từ Dashboard và xác định lượt đặt phòng
     */
    public void setRoomData(rooms room) {
        this.currentRoom = room;

        bookingsDAO bookingDAO = new bookingsDAO();
        // Cần đảm bảo hàm này đã được viết trong bookingsDAO
        this.currentBookingId = bookingDAO.getActiveBookingByRoomId(room.getRoomId());

        if (this.currentBookingId <= 0) {
            lblRoomInfo.setText("Phòng: " + room.getRoomNumber() + " (TRỐNG - Không thể thêm dịch vụ)");
            lblRoomInfo.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            this.currentBookingId = -1;
        } else {
            lblRoomInfo.setText("Phòng: " + room.getRoomNumber() + " (Đang sử dụng)");
            lblRoomInfo.setStyle("-fx-text-fill: #2c3e50;");
        }

        loadData();
    }

    private void loadData() {
        if (currentBookingId == -1) {
            masterData.clear();
            tblService.setItems(masterData);
            lblTotalServiceBill.setText("Tổng cộng: 0 VNĐ");
            return;
        }

        List<serviceoders> list = dao.getAllByBookingId(currentBookingId);
        masterData = FXCollections.observableArrayList(list);
        tblService.setItems(masterData);
        calculateTotal();
    }

    private void calculateTotal() {
        BigDecimal total = masterData.stream()
                .map(serviceoders::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotalServiceBill.setText("Tổng cộng: " + total.toString() + " VNĐ");
    }

    // --- CÁC HÀM XỬ LÝ SỰ KIỆN (EVENT HANDLERS) ---
    @FXML
    private void handleAddService(ActionEvent event) {
        handleInsert(); // Gọi lại hàm insert đã viết bên dưới
    }

    @FXML
    private void handleCheckout(ActionEvent event) {
        System.out.println("Đang thực hiện trả phòng...");
        // Viết thêm logic thanh toán tại đây
    }

    @FXML
    private void handleInsert() {
        if (!validateInput()) return;

        try {
            serviceoders s = new serviceoders();
            s.setBookingId(currentBookingId);
            s.setServiceName(txtServiceName.getText());
            s.setUnitPrice(new BigDecimal(txtUnitPrice.getText()));
            s.setQuantity(Integer.parseInt(txtQuantity.getText()));
            s.setTotalPrice(s.getUnitPrice().multiply(new BigDecimal(s.getQuantity())));

            if (dao.insert(s)) {
                showAlert("Thành công", "Đã thêm dịch vụ!");
                loadData();
                clearFields();
            }
        } catch (Exception e) {
            showAlert("Lỗi", "Không thể thêm dịch vụ. Lỗi: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        serviceoders selected = tblService.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Cảnh báo", "Vui lòng chọn một dịch vụ trong bảng để sửa!");
            return;
        }
        if (!validateInput()) return;

        try {
            selected.setServiceName(txtServiceName.getText());
            selected.setUnitPrice(new BigDecimal(txtUnitPrice.getText()));
            selected.setQuantity(Integer.parseInt(txtQuantity.getText()));
            selected.setTotalPrice(selected.getUnitPrice().multiply(new BigDecimal(selected.getQuantity())));

            if (dao.update(selected)) {
                tblService.refresh();
                calculateTotal();
                showAlert("Thành công", "Đã cập nhật dịch vụ!");
            }
        } catch (Exception e) {
            showAlert("Lỗi", "Lỗi cập nhật: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        serviceoders selected = tblService.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Xóa dịch vụ này?");
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (dao.delete(selected.getOrderId())) {
                    loadData();
                    clearFields();
                }
            }
        }
    }

    private boolean validateInput() {
        if (currentBookingId == -1) {
            showAlert("Lỗi", "Phòng trống, không có lượt đặt phòng để thêm dịch vụ!");
            return false;
        }
        if (txtServiceName.getText().isEmpty() || txtUnitPrice.getText().isEmpty() || txtQuantity.getText().isEmpty()) {
            showAlert("Cảnh báo", "Vui lòng nhập đầy đủ thông tin!");
            return false;
        }
        try {
            new BigDecimal(txtUnitPrice.getText());
            Integer.parseInt(txtQuantity.getText());
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Giá và Số lượng phải là số!");
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtServiceName.clear();
        txtUnitPrice.clear();
        txtQuantity.clear();
        tblService.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
} // Kết thúc class tại đây