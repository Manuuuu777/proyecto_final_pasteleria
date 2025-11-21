package org.example.proyecto_pasteleria;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuariosController {

    @FXML
    private TableView<Usuario> tableUsuarios;
    @FXML
    private TableColumn<Usuario, Integer> colIdUsuario;
    @FXML
    private TableColumn<Usuario, String> colNombre;
    @FXML
    private TableColumn<Usuario, String> colUsuario;
    @FXML
    private TableColumn<Usuario, String> colCorreo;
    @FXML
    private TableColumn<Usuario, String> colRol;
    @FXML
    private TableColumn<Usuario, String> colSueldo;
    @FXML
    private TableColumn<Usuario, String> colFechaRegistro;

    private ObservableList<Usuario> usuariosList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarUsuarios();
    }

    private void configurarTabla() {
        colIdUsuario.setCellValueFactory(data -> data.getValue().idUsuarioProperty().asObject());
        colNombre.setCellValueFactory(data -> data.getValue().nombreProperty());
        colUsuario.setCellValueFactory(data -> data.getValue().usuarioProperty());
        colCorreo.setCellValueFactory(data -> data.getValue().correoProperty());
        colRol.setCellValueFactory(data -> data.getValue().rolProperty());
        colSueldo.setCellValueFactory(data -> data.getValue().sueldoProperty());
        colFechaRegistro.setCellValueFactory(data -> data.getValue().fechaRegistroProperty());
    }

    @FXML
    private void nuevoUsuario() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Nuevo Usuario");
        alert.setHeaderText(null);
        alert.setContentText("Función de nuevo usuario - Por implementar");
        alert.showAndWait();
    }

    private void cargarUsuarios() {
        usuariosList.clear();

        String query = "SELECT u.id_usuario, u.nombre, u.usuario, u.correo, r.nombre as rol, " +
                "u.sueldo, u.fecha_registro " +
                "FROM usuarios u " +
                "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                "WHERE r.nombre != 'cliente' " +
                "ORDER BY u.nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                double sueldo = rs.getDouble("sueldo");
                String sueldoStr = rs.wasNull() ? "N/A" : String.format("$%.2f", sueldo);

                Usuario usuario = new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getString("correo"),
                        rs.getString("rol"),
                        sueldoStr,
                        rs.getDate("fecha_registro").toString()
                );
                usuariosList.add(usuario);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tableUsuarios.setItems(usuariosList);
    }

    public static class Usuario {
        private final SimpleIntegerProperty idUsuario;
        private final SimpleStringProperty nombre;
        private final SimpleStringProperty usuario;
        private final SimpleStringProperty correo;
        private final SimpleStringProperty rol;
        private final SimpleStringProperty sueldo;
        private final SimpleStringProperty fechaRegistro;

        public Usuario(int idUsuario, String nombre, String usuario, String correo, String rol, String sueldo, String fechaRegistro) {
            this.idUsuario = new SimpleIntegerProperty(idUsuario);
            this.nombre = new SimpleStringProperty(nombre);
            this.usuario = new SimpleStringProperty(usuario);
            this.correo = new SimpleStringProperty(correo);
            this.rol = new SimpleStringProperty(rol);
            this.sueldo = new SimpleStringProperty(sueldo);
            this.fechaRegistro = new SimpleStringProperty(fechaRegistro);
        }

        public SimpleIntegerProperty idUsuarioProperty() { return idUsuario; }
        public SimpleStringProperty nombreProperty() { return nombre; }
        public SimpleStringProperty usuarioProperty() { return usuario; }
        public SimpleStringProperty correoProperty() { return correo; }
        public SimpleStringProperty rolProperty() { return rol; }
        public SimpleStringProperty sueldoProperty() { return sueldo; }
        public SimpleStringProperty fechaRegistroProperty() { return fechaRegistro; }
    }
}
