package application;

    import DAO.bookingsDAO;
import model.bookings;

    public class testSQL {
        public static void main(String[] args) {
            // Thay số này bằng ID thực tế của phòng đang màu đỏ trong Database của bạn
            int testRoomId = 2;

            System.out.println("--- ĐANG KIỂM TRA TRUY VẤN DATABASE ---");
            bookingsDAO dao = new bookingsDAO();
            bookings result = dao.getBookingByRoomId(testRoomId);

            if (result != null) {
                System.out.println("✅ THÀNH CÔNG!");
                System.out.println("Tên khách hàng: " + result.getGuestName());
                System.out.println("Mã đặt phòng: " + result.getBookingId());
                System.out.println("Số tiền: " + result.getTotalAmount());
            } else {
                System.out.println("❌ THẤT BẠI: Không tìm thấy dữ liệu hoặc lỗi SQL.");
                System.out.println("Gợi ý: Kiểm tra lại cột 'status' trong DB có đúng là 'Occupied' không?");
            }
        }
    }

