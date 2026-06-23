package com.hotel.controller;

import com.hotel.dao.GuestDAO;
import com.hotel.dao.GuestDAOImpl;
import com.hotel.model.Guest;
import com.hotel.utils.DuplicateCpfException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import com.hotel.utils.AlertUtils;
import com.hotel.utils.ValidationUtils;

public class GuestController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField cpfField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TableView<Guest> guestTable;

    @FXML
    private TableColumn<Guest, Integer> idColumn;

    @FXML
    private TableColumn<Guest, String> nameColumn;

    @FXML
    private TableColumn<Guest, String> cpfColumn;

    @FXML
    private TableColumn<Guest, String> phoneColumn;

    @FXML
    private TableColumn<Guest, String> emailColumn;

    private final GuestDAO guestDAO = new GuestDAOImpl();

    private ObservableList<Guest> guestList;

    @FXML
    public void initialize() {
        configureTable();
        loadGuests();

        guestTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selectedGuest) -> {
                    if (selectedGuest != null) {
                        fillFields(selectedGuest);
                    }
                }
        );
    }

    private void configureTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        cpfColumn.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
    }

    private void loadGuests() {
        guestList = FXCollections.observableArrayList(guestDAO.listAll());
        guestTable.setItems(guestList);
    }

    @FXML
    private void handleInsert() {
        try {
            if (!validateFields()) {
                return;
            }

            Guest guest = new Guest(
                    nameField.getText(),
                    cpfField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );

            guestDAO.insert(guest);

            AlertUtils.showInfo("Success", "Guest inserted successfully.");

            clearFields();
            loadGuests();

        } catch (DuplicateCpfException e) {
            AlertUtils.showWarning("CPF already registered", "This CPF is already registered.");

        } catch (Exception e) {
            AlertUtils.showError("Error", "Could not insert guest.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdate() {
        try {
            Guest selectedGuest = guestTable.getSelectionModel().getSelectedItem();

            if (selectedGuest == null) {
                AlertUtils.showWarning("Warning", "Select a guest to update.");
                return;
            }

            if (!validateFields()) {
                return;
            }

            selectedGuest.setName(nameField.getText());
            selectedGuest.setCpf(cpfField.getText());
            selectedGuest.setPhone(phoneField.getText());
            selectedGuest.setEmail(emailField.getText());

            guestDAO.update(selectedGuest);

            AlertUtils.showInfo("Success", "Guest updated successfully.");

            clearFields();
            loadGuests();

        } catch (DuplicateCpfException e) {
            AlertUtils.showWarning("CPF already registered", "This CPF is already registered.");

        } catch (Exception e) {
            AlertUtils.showError("Error", "Could not update guest.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        try {
            Guest selectedGuest = guestTable.getSelectionModel().getSelectedItem();

            if (selectedGuest == null) {
                showAlert(Alert.AlertType.WARNING, "Warning", "Select a guest to delete.");
                return;
            }

            guestDAO.delete(selectedGuest.getId());

            showAlert(Alert.AlertType.INFORMATION, "Success", "Guest deleted successfully.");

            clearFields();
            loadGuests();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not delete guest.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
        guestTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) guestTable.getScene().getWindow();
            stage.setTitle("Hotel Management System - Dashboard");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not return to dashboard.");
            e.printStackTrace();
        }
    }

    private boolean validateFields() {
        if (ValidationUtils.isEmpty(nameField.getText())) {
            AlertUtils.showWarning("Validation", "Name is required.");
            return false;
        }

        if (!ValidationUtils.isValidCpf(cpfField.getText())) {
            AlertUtils.showWarning("Validation", "CPF is invalid.");
            return false;
        }

        if (ValidationUtils.isEmpty(phoneField.getText())) {
            AlertUtils.showWarning("Validation", "Phone is required.");
            return false;
        }

        if (!ValidationUtils.isValidEmail(emailField.getText())) {
            AlertUtils.showWarning("Validation", "Type a valid email.");
            return false;
        }

        return true;
    }

    private void fillFields(Guest guest) {
        nameField.setText(guest.getName());
        cpfField.setText(guest.getCpf());
        phoneField.setText(guest.getPhone());
        emailField.setText(guest.getEmail());
    }

    private void clearFields() {
        nameField.clear();
        cpfField.clear();
        phoneField.clear();
        emailField.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}