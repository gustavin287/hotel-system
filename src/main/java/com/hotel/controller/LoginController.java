package com.hotel.controller;

import com.hotel.services.LoginService;
import com.hotel.utils.AlertUtils;
import com.hotel.utils.ValidationUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private final LoginService loginService = new LoginService();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (ValidationUtils.isEmpty(username)) {
            AlertUtils.showWarning("Validation", "Username is required.");
            return;
        }

        if (ValidationUtils.isEmpty(password)) {
            AlertUtils.showWarning("Validation", "Password is required.");
            return;
        }

        boolean logged = loginService.login(username, password);

        if (logged) {
            openDashboard();
        } else {
            AlertUtils.showError("Login failed", "Invalid username or password.");
        }
    }

    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/dashboard.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Hotel Management System - Dashboard");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open dashboard.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}