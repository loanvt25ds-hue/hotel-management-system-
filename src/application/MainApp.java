package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // --- CHỌN MÀN HÌNH MUỐN CHẠY ĐẦU TIÊN TẠI ĐÂY ---

        // Cách 1: Chạy quy trình chuẩn (Đăng nhập -> Dashboard)
        showLoginView();

        // Cách 2: Test nhanh màn hình Thống kê (Bỏ comment dòng dưới, comment dòng trên)
        // showStatisticView();
    }

    /**
     * 1. Hiển thị màn hình Đăng Nhập
     */
    public static void showLoginView() {
        try {
            // Lưu ý: Kiểm tra kỹ tên thư mục là 'view' hay 'View' trong dự án của bạn
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1000, 600);
            // Nếu có file CSS thì mở comment dòng dưới
            // scene.getStylesheets().add(MainApp.class.getResource("/css/login.css").toExternalForm());

            primaryStage.setTitle("Hotel Management - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("Lỗi khi tải màn hình Login:");
            e.printStackTrace();
        }
    }

    /**
     * 2. Hiển thị màn hình Dashboard (Chính)
     */
    public static void showDashboardView() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/Dashboard.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1200, 700);
            // scene.getStylesheets().add(MainApp.class.getResource("/css/dashboard.css").toExternalForm());

            primaryStage.setTitle("Hotel Management System");
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true); // Phóng to toàn màn hình
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("Lỗi khi tải màn hình Dashboard:");
            e.printStackTrace();
        }
    }

    /**
     * 3. Hiển thị màn hình Thống Kê (MỚI THÊM)
     */
    public static void showStatisticView() {
        try {
            // Đảm bảo file Statistic.fxml nằm đúng thư mục /view/
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/Statistic.fxml"));
            Parent root = loader.load();

            // Nếu muốn mở cửa sổ riêng thay vì đè lên cửa sổ cũ -> Tạo Stage mới
            // Ở đây tôi dùng cách đè lên cửa sổ chính (primaryStage)
            Scene scene = new Scene(root, 1000, 700);

            primaryStage.setTitle("Thống Kê Doanh Thu");
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("Lỗi khi tải màn hình Statistic:");
            System.err.println("Kiểm tra xem file Statistic.fxml có nằm trong thư mục src/view/ chưa?");
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}