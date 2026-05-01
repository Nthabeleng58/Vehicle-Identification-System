package groupassignment.vehicle_identification_system.controller;

import groupassignment.vehicle_identification_system.dao.UserDAO;
import groupassignment.vehicle_identification_system.model.AuthUser;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRole;

    private final UserDAO dao = new UserDAO();

    @FXML
    public void initialize() {
        cmbRole.getItems().addAll("Customer", "Police", "Admin");
        cmbRole.setValue("Customer");
    }

    @FXML
    public void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String role = cmbRole.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            showAlert("Error", "All fields are required!");
            return;
        }

        AuthUser user = new AuthUser(username, password, role);

        if (dao.registerUser(user)) {
            showAlert("Success", "Registration Successful!\nYou can now login.");
            goToLogin();
        } else {
            showAlert("Error", "Registration failed!\nTry a different username.");
        }
    }

    @FXML
    public void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/groupassignment/vehicle_identification_system/login.fxml")
            );
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 450, 380));
            stage.setTitle("Vehicle Identification System - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}