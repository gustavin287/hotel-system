package com.hotel.controller;

import com.hotel.dao.RoomDAO;
import com.hotel.dao.RoomDAOImpl;
import com.hotel.model.Room;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;

public class DashboardController {

    @FXML
    private Label totalRoomsLabel;

    @FXML
    private Label availableRoomsLabel;

    @FXML
    private Label occupiedRoomsLabel;

    @FXML
    private PieChart occupancyChart;

    private final RoomDAO roomDAO = new RoomDAOImpl();

    @FXML
    public void initialize() {
        loadDashboardData();
    }

    private void loadDashboardData() {
        List<Room> rooms = roomDAO.listAll();

        int totalRooms = rooms.size();

        int availableRooms = 0;
        int occupiedRooms = 0;

        for (Room room : rooms) {
            if ("Available".equals(room.getStatus())) {
                availableRooms++;
            } else if ("Occupied".equals(room.getStatus())) {
                occupiedRooms++;
            }
        }

        totalRoomsLabel.setText("Total rooms: " + totalRooms);
        availableRoomsLabel.setText("Available rooms: " + availableRooms);
        occupiedRoomsLabel.setText("Occupied rooms: " + occupiedRooms);

        PieChart.Data availableData = new PieChart.Data("Available", availableRooms);
        PieChart.Data occupiedData = new PieChart.Data("Occupied", occupiedRooms);

        occupancyChart.setData(FXCollections.observableArrayList(
                availableData,
                occupiedData
        ));

        occupancyChart.setTitle("Room Occupancy");
    }

    @FXML
    private void openGuestsScreen() {
        openScreen("/view/guests.fxml", "Hotel Management System - Guests");
    }

    @FXML
    private void openRoomsScreen() {
        openScreen("/view/rooms.fxml", "Hotel Management System - Rooms");
    }

    @FXML
    private void openReservationsScreen() {
        openScreen("/view/reservations.fxml", "Hotel Management System - Reservations");
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }

    private void openScreen(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) Window.getWindows()
                    .stream()
                    .filter(Window::isShowing)
                    .findFirst()
                    .orElse(null);

            if (stage != null) {
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Could not open screen.");
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}