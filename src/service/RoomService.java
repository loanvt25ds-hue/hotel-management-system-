package service;

import DAO.roomsDAO;
import DAO.serviceodersDAO;
import DAO.bookingsDAO;
import DAO.invoicesDAO;
import model.rooms;
import model.serviceoders;
import model.invoices;
import java.math.BigDecimal;
import java.util.List;

public class RoomService {
    // FIX LỖI 1: Chỉ khai báo các DAO một lần duy nhất ở đầu Class
    private roomsDAO rDao = new roomsDAO();
    private serviceodersDAO sDao = new serviceodersDAO();
    private bookingsDAO bDao = new bookingsDAO();
    private invoicesDAO iDao = new invoicesDAO();

    public BigDecimal calculateTotal(int roomId, int nights) {
        // 1. Lấy thông tin phòng
        rooms room = rDao.getById(roomId);

        // FIX LỖI 2: Sửa getprice_per_night() thành getPricePerNight() (Viết hoa đúng chuẩn CamelCase)
        BigDecimal roomTotal = room.getPricePerNight().multiply(new BigDecimal(nights));

        // 2. Lấy danh sách dịch vụ
        // FIX LỖI 3: Đổi getOrdersByRoom sang getAllByBookingId (vì dịch vụ đi theo lượt đặt phòng)
        // Lưu ý: Bạn cần lấy bookingId hiện tại của phòng này trước
        int currentBookingId = bDao.getActiveBookingByRoomId(roomId);
        List<serviceoders> orders = sDao.getAllByBookingId(currentBookingId);

        BigDecimal serviceTotal = orders.stream()
                .map(serviceoders::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return roomTotal.add(serviceTotal);
    }

    public void processCheckout(int bookingId, int roomId) {
        // 1. Cập nhật hóa đơn
        invoices inv = new invoices();
        inv.setBookingId(bookingId);
        inv.setPaymentStatus("Paid");
        iDao.insert(inv);

        // FIX LỖI 4 & 5: Đảm bảo các hàm updateStatus tồn tại trong DAO tương ứng
        // 2. Cập nhật trạng thái Booking
        bDao.updateStatus(bookingId, "CheckedOut");

        // 3. Giải phóng phòng
        rDao.updateStatus(roomId, "Cleaning");
    }
}