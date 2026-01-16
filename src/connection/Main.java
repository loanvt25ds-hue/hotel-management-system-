package connection;

import DAO.usersDAO;
import DAO.roomsDAO;
import model.users;
import model.rooms;
import java.math.BigDecimal;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== BẮT ĐẦU TEST KẾT NỐI ===");

        /* ================== TEST USERS ================== */
        System.out.println("\n--- 1. Kiểm tra USERS ---");
        usersDAO userDAO = new usersDAO();

        // [QUAN TRỌNG] Đã sửa getAll() thành getAllUsers() để khớp với DAO
        List<users> list = userDAO.getAllUsers();

        if (list.isEmpty()) {
            System.out.println("⚠️ Danh sách user đang trống!");
        } else {
            System.out.println("📋 Danh sách hiện có:");
            for (users u : list) {
                System.out.println(
                        "ID: " + u.getUserId() + " | " +
                                "User: " + u.getUsername() + " | " +
                                "Name: " + u.getFullName() + " | " +
                                "Role: " + u.getRole()
                );
            }
        }

        /* ================== TEST ROOMS ================== */
        System.out.println("\n--- 2. Kiểm tra ROOMS ---");
        try {
            roomsDAO roomDAO = new roomsDAO();

            // Tạo phòng giả lập để test thêm mới
            rooms r = new rooms();
            r.setRoomNumber("TEST-01"); // Đổi tên để tránh trùng lặp khi chạy nhiều lần
            r.setRoomType("DELUXE");
            r.setPricePerNight(new BigDecimal("1200000"));
            r.setStatus("AVAILABLE");

            // Thử thêm phòng (Cần đảm bảo roomsDAO có hàm insert)
            // roomDAO.insert(r);
            // System.out.println("✔ Đã thử lệnh Insert Room (Bỏ comment dòng trên để chạy thật)");

            System.out.println("📋 Danh sách rooms:");
            // Lưu ý: Nếu roomsDAO của bạn tên hàm là getAllRooms thì hãy sửa lại dòng dưới
            List<rooms> roomList = roomDAO.getAll();

            for (rooms room : roomList) {
                System.out.println(room.getRoomId() + " - " + room.getRoomNumber() + " [" + room.getStatus() + "]");
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi phần Rooms (có thể do chưa viết xong roomsDAO): " + e.getMessage());
        }

        System.out.println("\n=== KẾT THÚC TEST ===");
    }
}