package controller;

import DAO.invoicesDAO;
import connection.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.invoices;
import model.InvoiceItem;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class InvoiceController {

    @FXML private TableView<invoices> tableInvoices;
    @FXML private TableColumn<invoices, Integer> colInvoiceId;
    @FXML private TableColumn<invoices, String> colGuestName;
    @FXML private TableColumn<invoices, String> colRoomNumber;
    @FXML private TableColumn<invoices, BigDecimal> colTotalAmount;
    @FXML private TableColumn<invoices, Date> colCreatedDate;

    @FXML private Label lblGuestName;
    @FXML private Label lblRoomNumber;
    @FXML private Label lblGrandTotal;
    @FXML private Label lblStayDuration;
    @FXML private Label lblInvoiceDate;

    // Các Label chi tiết khác
    @FXML private Label lblCustomerName;
    @FXML private Label lblRoomName;
    @FXML private Label lblCheckIn;
    @FXML private Label lblCheckOut;
    @FXML private Label lblTotalAmount;

    @FXML private TextArea txtNotes;
    @FXML private ListView<String> listServicesUsed;

    private final ObservableList<invoices> invoiceList = FXCollections.observableArrayList();
    private final invoicesDAO dao = new invoicesDAO();

    @FXML
    public void initialize() {
        if (tableInvoices != null) {
            colInvoiceId.setCellValueFactory(new PropertyValueFactory<>("invoiceId"));
            colGuestName.setCellValueFactory(new PropertyValueFactory<>("guestName"));
            colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
            colTotalAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
            colCreatedDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

            tableInvoices.getSelectionModel().selectedItemProperty()
                    .addListener((obs, oldVal, newVal) -> showInvoiceDetail(newVal));

            loadData();
            setupContextMenu();
        }
    }

    // --- PHẦN XỬ LÝ IN HÓA ĐƠN (ĐÃ FIX) ---
    @FXML
    private void handlePrintInvoice(ActionEvent event) {
        invoices selectedInv = tableInvoices.getSelectionModel().getSelectedItem();
        if (selectedInv == null) {
            showAlert("Thông báo", "Vui lòng chọn hóa đơn để in!");
            return;
        }

        // 1. Tính số đêm
        long nights = calculateStayNights(selectedInv.getCreatedAt());

        // 2. Lấy giá phòng
        double roomPrice = getRoomPriceFromDB(selectedInv.getRoomNumber());
        if(roomPrice == 0) roomPrice = 300000; // Giá mặc định

        // Tính tổng tiền phòng
        double totalRoomPrice = nights * roomPrice;

        // 3. Tạo danh sách item để in
        ObservableList<InvoiceItem> printItems = FXCollections.observableArrayList();

        // Thêm dòng tiền phòng (Đủ 4 tham số: Tên, SL, Giá, Tổng)
        printItems.add(new InvoiceItem("Tiền phòng (" + nights + " đêm)", (int) nights, roomPrice, totalRoomPrice));

        // 4. Lấy dịch vụ từ DB
        String sql = "SELECT service_name, quantity, unit_price FROM serviceorders WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedInv.getBookingId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String sName = rs.getString("service_name");
                int sQty = rs.getInt("quantity");
                double sPrice = rs.getDouble("unit_price");
                double sTotal = sQty * sPrice; // Tính thành tiền

                // Thêm dịch vụ (Đủ 4 tham số)
                printItems.add(new InvoiceItem(sName, sQty, sPrice, sTotal));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // 5. Mở cửa sổ xem trước
        showPrintPreview(selectedInv, printItems);
    }

    private void showPrintPreview(invoices inv, ObservableList<InvoiceItem> items) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/View/print_invoice.fxml"));
            Parent root = loader.load();

            PrintInvoiceController controller = loader.getController();

            // Tính lại tổng cộng cuối cùng để hiển thị
            double finalTotal = items.stream().mapToDouble(InvoiceItem::getSubTotal).sum();
            DecimalFormat df = new DecimalFormat("#,### VNĐ");

            // Truyền dữ liệu sang form in
            controller.setInvoiceData(inv.getGuestName(), inv.getRoomNumber(), df.format(finalTotal), items);

            Stage stage = new Stage();
            stage.setTitle("Hóa đơn thanh toán");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không tìm thấy file in: " + e.getMessage());
        }
    }

    // --- PHẦN XỬ LÝ THÊM DỊCH VỤ (ĐÃ BỔ SUNG TỪ CODE CŨ) ---
    @FXML
    private void handleAddService(ActionEvent event) {
        invoices inv = tableInvoices.getSelectionModel().getSelectedItem();
        if (inv == null) {
            showAlert("Thông báo", "Vui lòng chọn hóa đơn!");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm dịch vụ");

        // Danh sách dịch vụ mẫu
        ChoiceBox<String> cb = new ChoiceBox<>(FXCollections.observableArrayList(
                "Nước suối - 10000", "Mì ly - 15000", "Coca - 20000",
                "Bò húc (Redbull) - 20000", "Snack khoai tây - 15000",
                "Khăn lạnh - 5000", "Bàn chải + Kem - 10000",
                "Dịch vụ giặt ủi - 50000", "Thuê xe máy (ngày) - 150000", "Bia Heniken - 25000"
        ));
        cb.getSelectionModel().selectFirst();

        TextField qty = new TextField("1");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.add(new Label("Dịch vụ:"), 0, 0); grid.add(cb, 1, 0);
        grid.add(new Label("Số lượng:"), 0, 1); grid.add(qty, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> rs = dialog.showAndWait();
        if (rs.isPresent() && rs.get() == ButtonType.OK) {
            try {
                String[] parts = cb.getValue().split(" - ");
                String serviceName = parts[0];
                double price = Double.parseDouble(parts[1]);
                int quantity = Integer.parseInt(qty.getText());

                // Lưu vào DB
                saveServiceToDatabase(inv.getBookingId(), serviceName, price, quantity);

                // Load lại dữ liệu để hiển thị
                loadData();
                showInvoiceDetail(inv); // Refresh chi tiết hóa đơn

            } catch (Exception e) {
                showAlert("Lỗi", "Dữ liệu nhập không hợp lệ");
            }
        }
    }

    private void saveServiceToDatabase(int bookingId, String name, double price, int qty) {
        String insert = "INSERT INTO serviceorders (booking_id, service_name, unit_price, quantity, total_price, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
        String update = "UPDATE bookings SET total_amount = total_amount + ? WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(insert);
                 PreparedStatement ps2 = conn.prepareStatement(update)) {

                double totalServicePrice = price * qty;

                // Insert order
                ps1.setInt(1, bookingId);
                ps1.setString(2, name);
                ps1.setDouble(3, price);
                ps1.setInt(4, qty);
                ps1.setDouble(5, totalServicePrice);
                ps1.executeUpdate();

                // Update booking total
                ps2.setDouble(1, totalServicePrice);
                ps2.setInt(2, bookingId);
                ps2.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- CÁC HÀM HỖ TRỢ KHÁC ---
    private void setupContextMenu() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem deleteItem = new MenuItem("Xóa dịch vụ này");
        deleteItem.setOnAction(event -> {
            String selected = listServicesUsed.getSelectionModel().getSelectedItem();
            invoices inv = tableInvoices.getSelectionModel().getSelectedItem();
            if (selected != null && inv != null) {
                try {
                    int orderId = Integer.parseInt(selected.split(" - ")[0].replace("#", ""));
                    String priceStr = selected.split(": ")[1].replace(" VNĐ", "").replace(",", "").replace(".", "");
                    double priceToSubtract = Double.parseDouble(priceStr);
                    deleteService(orderId, inv.getBookingId(), priceToSubtract);
                    loadServiceDetails(inv.getBookingId());
                    // Cập nhật lại tổng tiền hiển thị
                    showInvoiceDetail(inv);
                } catch (Exception e) { showAlert("Lỗi", "Không thể xóa dịch vụ."); }
            }
        });
        contextMenu.getItems().add(deleteItem);
        listServicesUsed.setContextMenu(contextMenu);
    }

    private long calculateStayNights(Date checkIn) {
        if (checkIn == null) return 1;
        long diff = System.currentTimeMillis() - checkIn.getTime();
        long nights = diff / (24 * 3600000);
        return (nights <= 0) ? 1 : nights;
    }

    private double getRoomPriceFromDB(String roomNumber) {
        double price = 0;
        String sql = "SELECT price_per_night FROM rooms WHERE room_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) price = rs.getDouble("price_per_night");
        } catch (SQLException e) { e.printStackTrace(); }
        return price;
    }

    private void loadData() {
        if (invoiceList == null) return;
        invoiceList.clear();
        List<invoices> data = dao.getAll();
        if (data != null) invoiceList.addAll(data);
        if (tableInvoices != null) tableInvoices.setItems(invoiceList);
    }

    private void showInvoiceDetail(invoices inv) {
        if (inv == null) { clearDetail(); return; }
        if (lblGuestName != null) lblGuestName.setText(inv.getGuestName());
        if (lblRoomNumber != null) lblRoomNumber.setText(inv.getRoomNumber());
        if (lblStayDuration != null) lblStayDuration.setText(calculateDuration(inv.getCreatedAt()));

        int bId = inv.getBookingId();
        double realTotal = 0;
        String sql = "SELECT total_amount FROM bookings WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) realTotal = rs.getDouble("total_amount");
        } catch (SQLException e) { e.printStackTrace(); }

        if (lblGrandTotal != null) lblGrandTotal.setText(String.format("%,.0f VNĐ", realTotal));
        loadServiceDetails(bId);
    }

    private void clearDetail() {
        if (lblGuestName != null) lblGuestName.setText("");
        if (lblRoomNumber != null) lblRoomNumber.setText("");
        if (lblGrandTotal != null) lblGrandTotal.setText("0 VNĐ");
        if (listServicesUsed != null) listServicesUsed.setItems(FXCollections.observableArrayList());
    }

    private void loadServiceDetails(int bookingId) {
        if (listServicesUsed == null) return;
        ObservableList<String> services = FXCollections.observableArrayList();
        String sql = "SELECT order_id, service_name, quantity, total_price FROM serviceorders WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                services.add(String.format("#%d - %s (x%d): %,.0f VNĐ",
                        rs.getInt("order_id"), rs.getString("service_name"),
                        rs.getInt("quantity"), rs.getDouble("total_price")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        listServicesUsed.setItems(services);
    }

    public void deleteService(int orderId, int bookingId, double totalServicePrice) {
        String deleteSql = "DELETE FROM serviceorders WHERE order_id = ?";
        String updateSql = "UPDATE bookings SET total_amount = total_amount - ? WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psDelete = conn.prepareStatement(deleteSql);
                 PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psDelete.setInt(1, orderId);
                psDelete.executeUpdate();
                psUpdate.setDouble(1, totalServicePrice);
                psUpdate.setInt(2, bookingId);
                psUpdate.executeUpdate();
                conn.commit();
                showAlert("Thành công", "Đã xóa dịch vụ.");
                loadData();
            } catch (SQLException e) { conn.rollback(); e.printStackTrace(); }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- Các hàm xử lý giao diện khác ---
    @FXML private void handleRefresh(ActionEvent e) { loadData(); }
    @FXML private void handleExportPDF() { showAlert("Thông báo", "Chức năng PDF sẽ bổ sung sau"); }
    @FXML private void handleSearch(ActionEvent event) { }

    private String calculateDuration(Date checkIn) {
        if (checkIn == null) return "---";
        long diff = System.currentTimeMillis() - checkIn.getTime();
        long days = diff / (24 * 3600000);
        long hours = (diff / 3600000) % 24;
        return days > 0 ? days + " ngày " + hours + " giờ" : hours + " giờ";
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}