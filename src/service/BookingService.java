package service;

import DAO.bookingsDAO;
import DAO.invoicesDAO;
import model.bookings;
import model.invoices;
import java.math.BigDecimal;

public class BookingService {
    private bookingsDAO bDao = new bookingsDAO();
    private invoicesDAO iDao = new invoicesDAO();

    /**
     * Hoàn tất quá trình thanh toán
     */
    public void completePayment(int bookingId, BigDecimal totalAmount) {
        // 1. Cập nhật trạng thái trong Entity bookings
        bookings booking = bDao.getById(bookingId);
        if (booking != null) {
            booking.setPaymentStatus("Paid");
            booking.setStatus("CheckedOut");
            bDao.update(booking); // Lưu vào DB
        }

        // 2. Tạo hóa đơn mới bằng Entity invoices
        invoices invoice = new invoices(bookingId, totalAmount, "Paid");
        iDao.insert(invoice); // Lưu vào DB
    }
}
