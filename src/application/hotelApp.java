package application;


import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.rooms;

import java.math.BigDecimal;

    public class hotelApp extends Application {

        private TableView<rooms> tableView;
        private ObservableList<rooms> roomList;

        public static void main(String[] args) {
            launch(args);
        }

        @Override
        public void start(Stage primaryStage) {

            // 1️⃣ Tạo TableView và cột
            tableView = new TableView<>();

            TableColumn<rooms, String> colRoomNumber = new TableColumn<>("Room Number");
            colRoomNumber.setCellValueFactory(cellData -> cellData.getValue().roomNumberProperty());

            TableColumn<rooms, String> colGuestName = new TableColumn<>("Guest Name");
            colGuestName.setCellValueFactory(cellData -> cellData.getValue().guestNameProperty());

            TableColumn<rooms, String> colStatus = new TableColumn<>("Status");
            colStatus.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

            TableColumn<rooms, String> colStayInfo = new TableColumn<>("Stay Info");
            colStayInfo.setCellValueFactory(cellData -> cellData.getValue().stayInfoProperty());

            tableView.getColumns().addAll(colRoomNumber, colGuestName, colStatus, colStayInfo);

            // 2️⃣ Dữ liệu mẫu
            roomList = FXCollections.observableArrayList(
                    new rooms(1, "101", "Single", new BigDecimal("100"), "Available", "", ""),
                    new rooms(2, "102", "Double", new BigDecimal("150"), "Available", "", ""),
                    new rooms(3, "103", "Suite", new BigDecimal("300"), "Available", "", "")
            );

            tableView.setItems(roomList);

            // 3️⃣ Tạo Button check-in/check-out
            Button checkInButton = new Button("Check-in");
            Button checkOutButton = new Button("Check-out");

            checkInButton.setOnAction(e -> {
                rooms selected = tableView.getSelectionModel().getSelectedItem();
                if (selected != null && selected.getStatus().equals("Available")) {
                    selected.setGuestName("Nguyen Van A"); // vd nhập tên khách
                    selected.setStayInfo("2 nights");
                    selected.setStatus("Occupied");
                    tableView.refresh();
                }
            });

            checkOutButton.setOnAction(e -> {
                rooms selected = tableView.getSelectionModel().getSelectedItem();
                if (selected != null && selected.getStatus().equals("Occupied")) {
                    selected.setGuestName("");
                    selected.setStayInfo("");
                    selected.setStatus("Available");
                    tableView.refresh();
                }
            });

            HBox buttons = new HBox(10, checkInButton, checkOutButton);
            VBox root = new VBox(10, tableView, buttons);

            Scene scene = new Scene(root, 600, 400);
            primaryStage.setTitle("Hotel Room Management");
            primaryStage.setScene(scene);
            primaryStage.show();
        }
    }


