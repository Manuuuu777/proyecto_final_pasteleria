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

        UserData userData = validateLogin(email, password);
        if (userData != null) {
            loginMessageLabel.setStyle("-fx-text-fill: green;");
            loginMessageLabel.setText("¡Inicio de sesión exitoso!");
            abrirPanelPrincipal(userData);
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

            UserData userData = new UserData(name, "cliente", email);
            abrirPanelPrincipal(userData);
        } else {
            registerMessageLabel.setStyle("-fx-text-fill: red;");
            registerMessageLabel.setText("Error al registrar. El email podría estar en uso.");
        }
    }

    private void abrirPanelPrincipal(UserData userData) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Parent root = loader.load();

            HelloController controller = loader.getController();
            controller.setUsuarioLogueado(userData);

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Pastelería - Panel Principal");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private UserData validateLogin(String email, String password) {
        String query = "SELECT u.nombre, u.correo, r.nombre as rol " +
                "FROM usuarios u " +
                "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                "WHERE u.correo = ? AND u.contrasena = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (conn == null) return null;

            pstmt.setString(1, email);
            pstmt.setString(2, SecurityUtil.hashPassword(password));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String nombre = rs.getString("nombre");
                    String rol = rs.getString("rol");
                    String correo = rs.getString("correo");
                    return new UserData(nombre, rol, correo);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean registerUser(String name, String email, String phone, String password) {
        String query = "INSERT INTO usuarios (nombre, usuario, correo, telefono, contrasena, id_rol) " +
                "VALUES (?, ?, ?, ?, ?, 4)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (conn == null) return false;

            String usuario = email.split("@")[0];

            pstmt.setString(1, name);
            pstmt.setString(2, usuario);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);
            pstmt.setString(5, SecurityUtil.hashPassword(password));

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static class UserData {
        private final String nombre;
        private final String rol;
        private final String correo;

        public UserData(String nombre, String rol, String correo) {
            this.nombre = nombre;
            this.rol = rol;
            this.correo = correo;
        }

        public String getNombre() {
            return nombre;
        }

        public String getRol() {
            return rol;
        }

        public String getCorreo() {
            return correo;
        }
    }
}
