package controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.InvoiceItem; // Import đúng Model của bạn
import model.rooms;     // Nếu cần truyền object Room

import java.net.URL;
import java.util.ResourceBundle;

public class PrintInvoiceController implements Initializable {

    // Các Label hiển thị thông tin chung
    @FXML private Label printGuestName;
    @FXML private Label printRoomNum;
    @FXML private Label printStayNights;
    @FXML private Label printGrandTotal;

    // Bảng hiển thị dịch vụ / phòng
    @FXML private TableView<InvoiceItem> printTable;
    @FXML private TableColumn<InvoiceItem, String> colDesc;
    @FXML private TableColumn<InvoiceItem, Integer> colQty;
    @FXML private TableColumn<InvoiceItem, Double> colPrice;
    @FXML private TableColumn<InvoiceItem, Double> colSubTotal;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Cấu hình cột bảng khớp với Model InvoiceItem
        // Đảm bảo trong class InvoiceItem có các hàm: getDescription, getQuantity, getUnitPrice, getSubTotal
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colSubTotal.setCellValueFactory(new PropertyValueFactory<>("subTotal"));
    }

    /**
     * Hàm nhận dữ liệu từ màn hình chính (InvoiceController) truyền sang
     */
    public void setInvoiceData(String guestName, String roomNumber, String totalAmount, ObservableList<InvoiceItem> items) {
        // 1. Gán thông tin chung
        printGuestName.setText(guestName);
        printRoomNum.setText(roomNumber);
        printGrandTotal.setText(totalAmount);

        // Có thể tính số đêm ở đây hoặc truyền vào nếu muốn, tạm thời để trống hoặc set cứng
        // printStayNights.setText("...");

        // 2. Đổ danh sách vào bảng
        printTable.setItems(items);
    }
}