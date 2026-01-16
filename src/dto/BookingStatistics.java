package dto;

import java.sql.*;
import java.util.*;
import connection.DBConnection;

public class BookingStatistics {

    public static Map<String, Integer> getWeeklyBooking() {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = "SELECT YEAR(check_in) AS year, WEEK(check_in) AS week, COUNT(*) AS total " +
                "FROM bookings GROUP BY year, week ORDER BY year, week";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String label = "Week " + rs.getInt("week") + " (" + rs.getInt("year") + ")";
                data.put(label, rs.getInt("total"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }

    public static Map<String, Integer> getMonthlyBooking() {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = "SELECT YEAR(check_in) AS year, MONTH(check_in) AS month, COUNT(*) AS total " +
                "FROM bookings GROUP BY year, month ORDER BY year, month";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String label = "Month " + rs.getInt("month") + " (" + rs.getInt("year") + ")";
                data.put(label, rs.getInt("total"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return data;
    }
}
