package controller;

import connection.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;

public class StatisticController {

    @FXML
    private Label lblMonthRevenue; // Tổng doanh thu
    @FXML
    private Label lblInvoiceCount; // Số hóa đơn
    @FXML
    private BarChart<String, Number> revenueChart; // Biểu đồ

    @FXML
    public void initialize() {
        loadSummary();
        loadChartData();
    }

    // --- 1. SỬA LỖI TẠI ĐÂY (Load Tổng Quan) ---
    private void loadSummary() {
        // SỬA: created_at -> booking_date
        // SỬA: invoices -> bookings
        // SỬA: invoice_id -> booking_id
        String sql = "SELECT SUM(total_amount) as total, COUNT(booking_id) as count " +
                "FROM bookings " +
                "WHERE MONTH(booking_date) = MONTH(CURRENT_DATE()) " +
                "AND YEAR(booking_date) = YEAR(CURRENT_DATE()) " +
                "AND payment_status = 'Paid'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                double total = rs.getDouble("total");
                int count = rs.getInt("count");

                DecimalFormat df = new DecimalFormat("#,###");
                lblMonthRevenue.setText(df.format(total) + " VNĐ");
                lblInvoiceCount.setText(String.valueOf(count));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Lỗi loadSummary: Kiểm tra lại tên cột trong bảng bookings");
        }
    }

    // --- 2. SỬA LỖI TẠI ĐÂY (Load Biểu Đồ) ---
    // --- 2. LOAD BIỂU ĐỒ (Đã sửa lỗi hiển thị & Sắp xếp) ---
    private void loadChartData() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Doanh thu (VNĐ)");

        // SQL MỚI:
        // 1. Group theo Năm và Tháng để không bị gộp sai
        // 2. Order By theo Năm, Tháng để thời gian chạy đúng từ trái qua phải
        String sql = "SELECT " +
                "   DATE_FORMAT(booking_date, '%m/%Y') as month_label, " +
                "   SUM(total_amount) as total " +
                "FROM bookings " +
                "WHERE booking_date >= DATE_SUB(CURRENT_DATE(), INTERVAL 6 MONTH) " +
                "  AND payment_status = 'Paid' " +
                "GROUP BY YEAR(booking_date), MONTH(booking_date), DATE_FORMAT(booking_date, '%m/%Y') " +
                "ORDER BY YEAR(booking_date) ASC, MONTH(booking_date) ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            revenueChart.getData().clear(); // Xóa dữ liệu cũ

            boolean hasData = false;
            while (rs.next()) {
                String month = rs.getString("month_label");
                double total = rs.getDouble("total");

                // Debug: In ra console để kiểm tra có lấy được số không
                System.out.println("Tháng: " + month + " - Tiền: " + total);

                series.getData().add(new XYChart.Data<>(month, total));
                hasData = true;
            }

            // Chỉ thêm series nếu có dữ liệu để tránh lỗi hiển thị
            if (hasData) {
                revenueChart.getData().add(series);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Lỗi SQL Load Chart: " + e.getMessage());
        }
    }
}