package controller;

import DAO.bookingsDAO;
import model.rooms;
import model.bookings;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.Node; // Quan trọng: Phải có cái này
import javafx.event.ActionEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import DAO.roomsDAO;

public class DetailController {

    @FXML
    private Label lblRoomName, lblCustomer, lblBookingId, lblCheckIn, lblTotalAmount, lblStayDuration;
    @FXML
    private Button btnCheckOut;

    private rooms currentRoom;
    private bookings activeBooking;

    public void setRoomDetail(rooms room) {
        if (room == null) return;
        this.currentRoom = room;

        lblRoomName.setText("Chi tiết phòng - " + room.getRoomNumber());

        bookingsDAO dao = new bookingsDAO();
        this.activeBooking = dao.getBookingByRoomId(room.getRoomId());

        if (activeBooking != null) {
            lblCustomer.setText(activeBooking.getGuestName() != null ? activeBooking.getGuestName() : "Khách lẻ");
            lblBookingId.setText("Mã DP: " + activeBooking.getBookingId());
            if (activeBooking.getCheckIn() != null) {
                SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                lblCheckIn.setText(formatter.format(activeBooking.getCheckIn()));

                // 1. Tính toán khoảng cách thời gian thực tế
                long diffInMillies = Math.abs(new Date().getTime() - activeBooking.getCheckIn().getTime());
                double diffInHours = (double) diffInMillies / (1000 * 60 * 60);

                // 2. Logic tính số đêm: Sử dụng Math.ceil để làm tròn lên
                // Ví dụ: Ở 1.2 ngày (khoảng 29 giờ) sẽ được tính là 2 đêm
                int numberOfNights = (int) Math.ceil(diffInHours / 24.0);

                // Đảm bảo nếu khách vừa vào (dưới 1 giờ) vẫn tính tối thiểu 1 đêm
                if (numberOfNights == 0) numberOfNights = 1;

                // Hiển thị số đêm lưu trú
                lblStayDuration.setText(numberOfNights + " đêm");

                // 3. Tính toán tổng tiền dựa trên đơn giá (pricePerNight)
                // Lưu ý: Đối tượng currentRoom phải được gán giá trị trước đó từ hàm setRoomDetail
                double pricePerNight = (currentRoom != null) ? currentRoom.getPricePerNight().doubleValue() : 0.0;
                double totalAmount = numberOfNights * pricePerNight;

                // Cập nhật nhãn hiển thị tổng tiền
                lblTotalAmount.setText(String.format("%,.0f VNĐ", totalAmount));

            } else {
                lblCheckIn.setText("Chưa có dữ liệu ngày");
                lblStayDuration.setText("--");
                lblTotalAmount.setText("0 VNĐ");
            }

            if (btnCheckOut != null) btnCheckOut.setDisable(false);
        } else {

            resetFields();

        }

    }

    private void resetFields() {
        lblCustomer.setText("N/A");
        lblBookingId.setText("Trống");
        lblCheckIn.setText("--");
        lblStayDuration.setText("--");
        lblTotalAmount.setText("0 VNĐ");
        if (btnCheckOut != null) btnCheckOut.setDisable(true);
    }

    @FXML
    private void handleCheckout(ActionEvent event) {
        if (activeBooking == null || currentRoom == null) {
            System.err.println("❌ Không có thông tin đặt phòng để thanh toán!");
            return;
        }

        try {
            // 1. Lấy dữ liệu thanh toán cuối cùng
            // Tính lại số đêm và tổng tiền một lần nữa để đảm bảo chính xác
            long diffInMillies = Math.abs(new Date().getTime() - activeBooking.getCheckIn().getTime());
            double diffInHours = (double) diffInMillies / (1000 * 60 * 60);
            int numberOfNights = (int) Math.ceil(diffInHours / 24.0);
            if (numberOfNights == 0) numberOfNights = 1;

            double pricePerNight = currentRoom.getPricePerNight().doubleValue();
            double finalTotal = numberOfNights * pricePerNight;

            // 2. Cập nhật Database thông qua DAO
            bookingsDAO bDao = new bookingsDAO();
            roomsDAO rDao = new roomsDAO();

            // Cập nhật trạng thái Booking thành 'CheckedOut' và lưu tổng tiền
            // Lưu ý: Bạn cần import java.math.BigDecimal
            boolean isUpdated = bDao.checkoutBooking(activeBooking.getBookingId(), new java.math.BigDecimal(finalTotal));

            if (isUpdated) {
                // Chuyển trạng thái phòng về 'Available' (Trống) hoặc 'Cleaning' (Dọn dẹp)
                rDao.updateStatus(currentRoom.getRoomId(), "Available");

                // 3. Mở giao diện Hóa đơn (Invoices)
                java.net.URL location = getClass().getResource("/View/invoices.fxml");
                if (location == null) {
                    System.err.println("❌ Không tìm thấy file invoices.fxml");
                    return;
                }

                FXMLLoader loader = new FXMLLoader(location);
                Parent root = loader.load();

                // Nếu bạn muốn truyền dữ liệu sang InvoiceController
                // InvoiceController controller = loader.getController();
                // controller.setInvoiceData(activeBooking, finalTotal);

                Stage stage = new Stage();
                stage.setTitle("Hóa đơn thanh toán");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setScene(new Scene(root));
                stage.show();

                // 4. Đóng cửa sổ chi tiết hiện tại
                handleClose(event);
            } else {
                System.err.println("❌ Cập nhật trạng thái trả phòng thất bại!");
            }

        } catch (IOException e) {
            System.err.println("❌ Lỗi load giao diện hóa đơn!");
            e.printStackTrace();
        }
    }


    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
