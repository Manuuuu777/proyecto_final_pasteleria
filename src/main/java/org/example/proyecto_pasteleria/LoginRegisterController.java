package org.example.proyecto_pasteleria;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginRegisterController {

    @FXML
    private TextField loginEmailField;

    @FXML
    private PasswordField loginPasswordField;

    @FXML
    private Button btnLogin;

    @FXML
    private Label loginMessageLabel;

    @FXML
    private TextField registerNameField;

    @FXML
    private TextField registerEmailField;

    @FXML
    private TextField registerPhoneField;

    @FXML
    private PasswordField registerPasswordField;

    @FXML
    private Button btnRegister;

    @FXML
    private Label registerMessageLabel;

    @FXML
    protected void onLoginClick() {
        String email = loginEmailField.getText();
        String password = loginPasswordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            loginMessageLabel.setText("Por favor, complete todos los campos.");
            return;
        }

        String nombreUsuario = validateLogin(email, password);
        if (nombreUsuario != null) {
            loginMessageLabel.setStyle("-fx-text-fill: green;");
            loginMessageLabel.setText("¡Inicio de sesión exitoso!");
            abrirPanelPrincipal(nombreUsuario);
        } else {
            loginMessageLabel.setStyle("-fx-text-fill: red;");
            loginMessageLabel.setText("Credenciales incorrectas.");
        }
    }

    @FXML
    protected void onRegisterClick() {
        String name = registerNameField.getText();
        String email = registerEmailField.getText();
        String phone = registerPhoneField.getText();
        String password = registerPasswordField.getText();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            registerMessageLabel.setText("Por favor, complete los campos obligatorios.");
            return;
        }

        if (registerUser(name, email, phone, password)) {
            registerMessageLabel.setStyle("-fx-text-fill: green;");
            registerMessageLabel.setText("¡Cuenta creada exitosamente!");

            abrirPanelPrincipal(name);
        } else {
            registerMessageLabel.setStyle("-fx-text-fill: red;");
            registerMessageLabel.setText("Error al registrar. El email podría estar en uso.");
        }
    }

    private void abrirPanelPrincipal(String nombreUsuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Parent root = loader.load();

            HelloController controller = loader.getController();
            controller.setUsuarioLogueado(nombreUsuario);

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Pastelería - Panel Principal");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String validateLogin(String email, String password) {
        String query = "SELECT nombre FROM usuarios WHERE email = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (conn == null) return null;

            pstmt.setString(1, email);
            pstmt.setString(2, SecurityUtil.hashPassword(password));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean registerUser(String name, String email, String phone, String password) {
        String query = "INSERT INTO usuarios (nombre, email, telefono, password) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (conn == null) return false;

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, SecurityUtil.hashPassword(password));

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
