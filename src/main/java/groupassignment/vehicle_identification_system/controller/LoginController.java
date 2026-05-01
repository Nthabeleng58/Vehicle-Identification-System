package groupassignment.vehicle_identification_system.controller;

import groupassignment.vehicle_identification_system.dao.UserDAO;
import groupassignment.vehicle_identification_system.model.AuthUser;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserDAO dao = new UserDAO();

    @FXML
    public void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Username and Password cannot be empty!");
            return;
        }

        AuthUser user = dao.loginUser(username, password);

        if (user != null) {
            try {
                System.out.println("Login successful for: " + username + " with role: " + user.getRole());

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/groupassignment/vehicle_identification_system/dashboard.fxml")
                );

                Scene scene = new Scene(loader.load());

                DashboardController controller = loader.getController();
                controller.setUserRole(user.getRole());

                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - Dashboard");
                stage.setMaximized(true);
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to load Dashboard: " + e.getMessage());
            }

        } else {
            showAlert("Error", "Invalid username or password!");
        }
    }

    @FXML
    public void goToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/groupassignment/vehicle_identification_system/register.fxml")
            );
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 450, 450));
            stage.setTitle("Vehicle Identification System - Register");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load Registration: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}