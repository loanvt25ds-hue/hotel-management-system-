package application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

public class BookingChartApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        Button weeklyBtn = new Button("Thống kê theo tuần");
        Button monthlyBtn = new Button("Thống kê theo tháng");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Thống kê đặt phòng");
        xAxis.setLabel("Thời gian");
        yAxis.setLabel("Số lượng đặt phòng");

        // Khi nhấn nút tuần
        weeklyBtn.setOnAction(e -> {
            chart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Theo tuần");
            Map<String, Integer> data = BookingStatistics.getWeeklyBooking();
            data.forEach((label, total) -> series.getData().add(new XYChart.Data<>(label, total)));
            chart.getData().add(series);
        });

        // Khi nhấn nút tháng
        monthlyBtn.setOnAction(e -> {
            chart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Theo tháng");
            Map<String, Integer> data = BookingStatistics.getMonthlyBooking();
            data.forEach((label, total) -> series.getData().add(new XYChart.Data<>(label, total)));
            chart.getData().add(series);
        });

        VBox root = new VBox(10, weeklyBtn, monthlyBtn, chart);
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Thống kê khách sạn");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// Lớp BookingStatistics giả lập dữ liệu
class BookingStatistics {

    // Dữ liệu tuần (giả lập)
    public static Map<String, Integer> getWeeklyBooking() {
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("Tuần 1", 12);
        data.put("Tuần 2", 18);
        data.put("Tuần 3", 7);
        data.put("Tuần 4", 15);
        return data;
    }

    // Dữ liệu tháng (giả lập)
    public static Map<String, Integer> getMonthlyBooking() {
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("Tháng 1", 45);
        data.put("Tháng 2", 60);
        data.put("Tháng 3", 30);
        data.put("Tháng 4", 50);
        return data;
    }
}