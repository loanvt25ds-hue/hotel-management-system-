package service;

import DAO.invoicesDAO;
import model.invoices;
import dto.PaymentDTO;
import java.math.BigDecimal;

public class PaymentService {
    private invoicesDAO invDAO = new invoicesDAO();

    /**
     * Xử lý thanh toán dựa trên thông tin từ DTO
     */
    public boolean processPayment(PaymentDTO paymentInfo) {
        try {
            // 1. Logic giả lập kết nối (Momo/VNPay/Tiền mặt)
            System.out.println("Đang kết nối cổng thanh toán cho đơn hàng: " + paymentInfo.getBookingId());

            // 2. Tạo đối tượng hóa đơn từ dữ liệu DTO
            invoices newInvoice = new invoices();
            newInvoice.setBookingId(paymentInfo.getBookingId());
            newInvoice.setTotalAmount(paymentInfo.getAmount());
            newInvoice.setPaymentStatus("Paid");

            // 3. Lưu vào Database thông qua DAO
            // Lưu ý: Đảm bảo invoicesDAO đã có hàm insert(invoices i)
            invDAO.insert(newInvoice);

            return true; // Trả về true nếu thành công
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
