package DAO;

import connection.DBConnection;
import dto.RevenueDTO;
import dto.TopServiceDTO;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class StatisticDAO {

    // --- 1. TỔNG DOANH THU (SUM) ---
    public BigDecimal getTotalRevenue() {
        // Lưu ý: Đảm bảo bảng invoices của bạn có cột payment_status
        String sql = "SELECT SUM(total_amount) FROM invoices WHERE payment_status = 'Paid'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                return (total != null) ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    // --- 2. DOANH THU THEO NGÀY (CHART DATA) ---
    public List<RevenueDTO> revenueByDate() {
        List<RevenueDTO> list = new ArrayList<>();
        // Lưu ý: Sử dụng created_at hoặc payment_date tùy vào cấu trúc DB của bạn
        String sql = """
            SELECT DATE(created_at) AS report_date, SUM(total_amount) AS daily_revenue
            FROM invoices
            WHERE payment_status = 'Paid'
            GROUP BY DATE(created_at)
            ORDER BY report_date ASC
            LIMIT 30
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new RevenueDTO(
                        rs.getString("report_date"),
                        rs.getBigDecimal("daily_revenue")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- 3. TOP 5 DỊCH VỤ (PIE CHART) ---
    public List<TopServiceDTO> topServices() {
        List<TopServiceDTO> list = new ArrayList<>();
        String sql = """
            SELECT service_name, SUM(total_price) AS total_sales
            FROM ServiceOrders
            GROUP BY service_name
            ORDER BY total_sales DESC
            LIMIT 5
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new TopServiceDTO(
                        rs.getString("service_name"),
                        rs.getBigDecimal("total_sales")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- 4. ĐẾM PHÒNG TRỐNG (KPI CARD) ---
    public int countAvailableRooms() {
        String sql = "SELECT COUNT(*) FROM rooms WHERE status = 'Available'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
