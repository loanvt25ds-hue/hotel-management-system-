
    package controller;

import DAO.guestsDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.guests;
import javafx.event.ActionEvent;

    public class GuestsController {
        @FXML private TableView<guests> tableGuests;
        @FXML private TableColumn<guests, Integer> colId;
        @FXML private TableColumn<guests, String> colName, colPhone, colIdCard;

        @FXML private TextField txtFullName, txtPhoneNumber, txtIdCard, txtSearch;

        private guestsDAO dao = new guestsDAO();
        private guests selectedGuest;

        @FXML
        public void initialize() {
            // 1. Map cột với model guests
            colId.setCellValueFactory(new PropertyValueFactory<>("guestId"));
            colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
            colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
            colIdCard.setCellValueFactory(new PropertyValueFactory<>("idCardNumber"));

            // 2. Lắng nghe sự kiện click dòng trên bảng
            tableGuests.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedGuest = newVal;
                    txtFullName.setText(newVal.getFullName());
                    txtPhoneNumber.setText(newVal.getPhoneNumber());
                    txtIdCard.setText(newVal.getIdCardNumber());
                }
            });

            loadData();
        }

        private void loadData() {
            ObservableList<guests> list = FXCollections.observableArrayList(dao.findAll());
            tableGuests.setItems(list);
        }

        @FXML
        private void handleInsert() {
            guests g = new guests();
            g.setFullName(txtFullName.getText());
            g.setPhoneNumber(txtPhoneNumber.getText());
            g.setIdCardNumber(txtIdCard.getText());

            dao.insert(g);
            loadData();
            handleReset();
        }

        @FXML
        private void handleUpdate() {
            if (selectedGuest == null) return;
            selectedGuest.setFullName(txtFullName.getText());
            selectedGuest.setPhoneNumber(txtPhoneNumber.getText());
            selectedGuest.setIdCardNumber(txtIdCard.getText());

            dao.update(selectedGuest);
            loadData();
        }

        @FXML
        private void handleDelete() {
            if (selectedGuest != null) {
                dao.delete(selectedGuest.getGuestId());
                loadData();
                handleReset();
            }
        }
        @FXML
        private void handleReset() {
            txtFullName.clear();
            txtPhoneNumber.clear();
            txtIdCard.clear();
            selectedGuest = null;
            tableGuests.getSelectionModel().clearSelection();

        }
    }

