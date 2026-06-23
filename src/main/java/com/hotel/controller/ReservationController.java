package com.hotel.controller;

import com.hotel.dao.GuestDAO;
import com.hotel.dao.GuestDAOImpl;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.ReservationDAOImpl;
import com.hotel.dao.RoomDAO;
import com.hotel.dao.RoomDAOImpl;
import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import com.hotel.services.ReservationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ReservationController {

    @FXML
    private ComboBox<Guest> guestComboBox;

    @FXML
    private ComboBox<Room> roomComboBox;

    @FXML
    private DatePicker checkInDatePicker;

    @FXML
    private ComboBox<Reservation> activeReservationComboBox;

    @FXML
    private DatePicker checkOutDatePicker;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Reservation> reservationTable;

    @FXML
    private TableColumn<Reservation, Integer> idColumn;

    @FXML
    private TableColumn<Reservation, String> guestColumn;

    @FXML
    private TableColumn<Reservation, String> roomColumn;

    @FXML
    private TableColumn<Reservation, String> checkInColumn;

    @FXML
    private TableColumn<Reservation, String> checkOutColumn;

    @FXML
    private TableColumn<Reservation, String> totalColumn;

    @FXML
    private TableColumn<Reservation, String> statusColumn;

    private final GuestDAO guestDAO = new GuestDAOImpl();
    private final RoomDAO roomDAO = new RoomDAOImpl();
    private final ReservationDAO reservationDAO = new ReservationDAOImpl();
    private final ReservationService reservationService = new ReservationService();

    @FXML
    public void initialize() {
        configureTable();
        loadComboBoxes();
        loadReservations();

        checkInDatePicker.setValue(LocalDate.now());
        checkOutDatePicker.setValue(LocalDate.now().plusDays(1));
    }

    private void configureTable() {
        idColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));

        guestColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getGuest().getName())
        );

        roomColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getRoom().getNumber())
        );

        checkInColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getCheckInDate()))
        );

        checkOutColumn.setCellValueFactory(cellData -> {
            if (cellData.getValue().getCheckOutDate() == null) {
                return new SimpleStringProperty("-");
            }

            return new SimpleStringProperty(String.valueOf(cellData.getValue().getCheckOutDate()));
        });

        totalColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty("R$ " + cellData.getValue().getTotalAmount())
        );

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus())
        );
    }

    private void loadComboBoxes() {
        guestComboBox.setItems(FXCollections.observableArrayList(guestDAO.listAll()));
        roomComboBox.setItems(FXCollections.observableArrayList(roomDAO.listAvailableRooms()));
        activeReservationComboBox.setItems(FXCollections.observableArrayList(reservationDAO.listActiveReservations()));
    }

    private void loadReservations() {
        reservationTable.setItems(FXCollections.observableArrayList(reservationDAO.listAll()));
    }

    @FXML
    private void handleCheckIn() {
        try {
            Guest guest = guestComboBox.getValue();
            Room room = roomComboBox.getValue();
            LocalDate checkInDate = checkInDatePicker.getValue();

            if (guest == null) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Select a guest.");
                return;
            }

            if (room == null) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Select an available room.");
                return;
            }

            if (checkInDate == null) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Select check-in date.");
                return;
            }

            Reservation reservation = new Reservation();
            reservation.setGuest(guest);
            reservation.setRoom(room);
            reservation.setCheckInDate(checkInDate);
            reservation.setStatus("Active");

            reservationService.performCheckIn(reservation);

            showAlert(Alert.AlertType.INFORMATION, "Success", "Check-in performed successfully.");

            clearCheckInFields();
            refreshScreen();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCheckOut() {
        try {
            Reservation reservation = activeReservationComboBox.getValue();
            LocalDate checkOutDate = checkOutDatePicker.getValue();

            if (reservation == null) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Select an active reservation.");
                return;
            }

            if (checkOutDate == null) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Select check-out date.");
                return;
            }

            reservationService.performCheckOut(reservation, checkOutDate);

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Check-out performed successfully. Total: R$ " + reservation.getTotalAmount()
            );

            clearCheckOutFields();
            refreshScreen();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        String guestName = searchField.getText();

        if (guestName == null || guestName.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Type a guest name to search.");
            return;
        }

        reservationTable.setItems(
                FXCollections.observableArrayList(reservationDAO.searchByGuestName(guestName))
        );
    }

    @FXML
    private void handleListAll() {
        searchField.clear();
        loadReservations();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) reservationTable.getScene().getWindow();
            stage.setTitle("Hotel Management System - Dashboard");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not return to dashboard.");
            e.printStackTrace();
        }
    }

    private void refreshScreen() {
        loadComboBoxes();
        loadReservations();
    }

    private void clearCheckInFields() {
        guestComboBox.setValue(null);
        roomComboBox.setValue(null);
        checkInDatePicker.setValue(LocalDate.now());
    }

    private void clearCheckOutFields() {
        activeReservationComboBox.setValue(null);
        checkOutDatePicker.setValue(LocalDate.now().plusDays(1));
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}