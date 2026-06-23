package com.hotel.controller;

import com.hotel.dao.RoomDAO;
import com.hotel.dao.RoomDAOImpl;
import com.hotel.model.Room;
import com.hotel.utils.AlertUtils;
import com.hotel.utils.DuplicateRoomNumberException;
import com.hotel.utils.ValidationUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class RoomController {

    @FXML
    private TextField numberField;

    @FXML
    private ComboBox<String> typeComboBox;

    @FXML
    private TextField dailyRateField;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private TableView<Room> roomTable;

    @FXML
    private TableColumn<Room, Integer> idColumn;

    @FXML
    private TableColumn<Room, String> numberColumn;

    @FXML
    private TableColumn<Room, String> typeColumn;

    @FXML
    private TableColumn<Room, Double> dailyRateColumn;

    @FXML
    private TableColumn<Room, String> statusColumn;

    private final RoomDAO roomDAO = new RoomDAOImpl();

    private ObservableList<Room> roomList;

    @FXML
    public void initialize() {
        configureComboBoxes();
        configureTable();
        loadRooms();

        roomTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selectedRoom) -> {
                    if (selectedRoom != null) {
                        fillFields(selectedRoom);
                    }
                }
        );
    }

    private void configureComboBoxes() {
        typeComboBox.setItems(FXCollections.observableArrayList(
                "Single",
                "Double",
                "Luxury"
        ));

        statusComboBox.setItems(FXCollections.observableArrayList(
                "Available",
                "Occupied"
        ));

        statusComboBox.setValue("Available");
    }

    private void configureTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        dailyRateColumn.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadRooms() {
        roomList = FXCollections.observableArrayList(roomDAO.listAll());
        roomTable.setItems(roomList);
    }

    @FXML
    private void handleInsert() {
        try {
            if (!validateFields()) {
                return;
            }

            Room room = new Room(
                    numberField.getText(),
                    typeComboBox.getValue(),
                    Double.parseDouble(dailyRateField.getText()),
                    statusComboBox.getValue()
            );

            roomDAO.insert(room);

            AlertUtils.showInfo("Success", "Room inserted successfully.");

            clearFields();
            loadRooms();

        } catch (DuplicateRoomNumberException e) {
            AlertUtils.showWarning("Room already registered", "This room number is already registered.");

        } catch (NumberFormatException e) {
            AlertUtils.showError("Error", "Daily rate must be a valid number.");

        } catch (Exception e) {
            AlertUtils.showError("Error", "Could not insert room.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdate() {
        try {
            Room selectedRoom = roomTable.getSelectionModel().getSelectedItem();

            if (selectedRoom == null) {
                AlertUtils.showWarning("Warning", "Select a room to update.");
                return;
            }

            if (!validateFields()) {
                return;
            }

            selectedRoom.setNumber(numberField.getText());
            selectedRoom.setType(typeComboBox.getValue());
            selectedRoom.setDailyRate(Double.parseDouble(dailyRateField.getText()));
            selectedRoom.setStatus(statusComboBox.getValue());

            roomDAO.update(selectedRoom);

            AlertUtils.showInfo("Success", "Room updated successfully.");

            clearFields();
            loadRooms();

        } catch (DuplicateRoomNumberException e) {
            AlertUtils.showWarning("Room already registered", "This room number is already registered.");

        } catch (NumberFormatException e) {
            AlertUtils.showError("Error", "Daily rate must be a valid number.");

        } catch (Exception e) {
            AlertUtils.showError("Error", "Could not update room.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        try {
            Room selectedRoom = roomTable.getSelectionModel().getSelectedItem();

            if (selectedRoom == null) {
                showAlert(Alert.AlertType.WARNING, "Warning", "Select a room to delete.");
                return;
            }

            roomDAO.delete(selectedRoom.getId());

            showAlert(Alert.AlertType.INFORMATION, "Success", "Room deleted successfully.");

            clearFields();
            loadRooms();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not delete room.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
        roomTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) roomTable.getScene().getWindow();
            stage.setTitle("Hotel Management System - Dashboard");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not return to dashboard.");
            e.printStackTrace();
        }
    }

    private boolean validateFields() {
        if (ValidationUtils.isEmpty(numberField.getText())) {
            AlertUtils.showWarning("Validation", "Room number is required.");
            return false;
        }

        if (!numberField.getText().matches("[0-9]+")) {
            AlertUtils.showWarning("Validation", "Room number must contain only numbers.");
            return false;
        }

        if (typeComboBox.getValue() == null) {
            AlertUtils.showWarning("Validation", "Room type is required.");
            return false;
        }

        if (!ValidationUtils.isPositiveDouble(dailyRateField.getText())) {
            AlertUtils.showWarning("Validation", "Daily rate must be a valid number greater than zero.");
            return false;
        }

        if (statusComboBox.getValue() == null) {
            AlertUtils.showWarning("Validation", "Room status is required.");
            return false;
        }

        return true;
    }

    private void fillFields(Room room) {
        numberField.setText(room.getNumber());
        typeComboBox.setValue(room.getType());
        dailyRateField.setText(String.valueOf(room.getDailyRate()));
        statusComboBox.setValue(room.getStatus());
    }

    private void clearFields() {
        numberField.clear();
        typeComboBox.setValue(null);
        dailyRateField.clear();
        statusComboBox.setValue("Available");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}