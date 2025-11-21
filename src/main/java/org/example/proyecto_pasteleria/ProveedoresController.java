package org.example.proyecto_pasteleria;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ProveedoresController {

    @FXML
    private TableView<Proveedor> tableProveedores;
    @FXML
    private TableColumn<Proveedor, Integer> colIdProveedor;
    @FXML
    private TableColumn<Proveedor, String> colNombre;
    @FXML
    private TableColumn<Proveedor, String> colContacto;
    @FXML
    private TableColumn<Proveedor, String> colTelefono;
    @FXML
    private TableColumn<Proveedor, String> colCorreo;
    @FXML
    private TableColumn<Proveedor, String> colDireccion;
    @FXML
    private TableColumn<Proveedor, String> colActivo;
    @FXML
    private TextField txtBuscar;

    private ObservableList<Proveedor> proveedoresList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarProveedores();
    }

    private void configurarTabla() {
        colIdProveedor.setCellValueFactory(data -> data.getValue().idProveedorProperty().asObject());
        colNombre.setCellValueFactory(data -> data.getValue().nombreProperty());
        colContacto.setCellValueFactory(data -> data.getValue().contactoProperty());
        colTelefono.setCellValueFactory(data -> data.getValue().telefonoProperty());
        colCorreo.setCellValueFactory(data -> data.getValue().correoProperty());
        colDireccion.setCellValueFactory(data -> data.getValue().direccionProperty());
        colActivo.setCellValueFactory(data -> data.getValue().activoStrProperty());
    }

    @FXML
    private void buscarProveedor() {
        String busqueda = txtBuscar.getText().trim();
        if (busqueda.isEmpty()) {
            cargarProveedores();
            return;
        }

        proveedoresList.clear();
        String query = "SELECT id_proveedor, nombre, contacto, telefono, correo, direccion, activo " +
                "FROM proveedores " +
                "WHERE LOWER(nombre) LIKE LOWER(?) OR LOWER(contacto) LIKE LOWER(?) " +
                "ORDER BY nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            String searchPattern = "%" + busqueda + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Proveedor proveedor = new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("nombre"),
                        rs.getString("contacto"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("direccion"),
                        rs.getBoolean("activo")
                );
                proveedoresList.add(proveedor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al buscar proveedores: " + e.getMessage());
        }

        tableProveedores.setItems(proveedoresList);
    }

    @FXML
    private void nuevoProveedor() {
        Dialog<Proveedor> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Proveedor");
        dialog.setHeaderText("Ingrese los datos del nuevo proveedor");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del proveedor");
        TextField txtContacto = new TextField();
        txtContacto.setPromptText("Persona de contacto");
        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Teléfono");
        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("Correo electrónico");
        TextField txtDireccion = new TextField();
        txtDireccion.setPromptText("Dirección");

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Contacto:"), 0, 1);
        grid.add(txtContacto, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2);
        grid.add(txtTelefono, 1, 2);
        grid.add(new Label("Correo:"), 0, 3);
        grid.add(txtCorreo, 1, 3);
        grid.add(new Label("Dirección:"), 0, 4);
        grid.add(txtDireccion, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnGuardar) {
                return new Proveedor(
                        0,
                        txtNombre.getText(),
                        txtContacto.getText(),
                        txtTelefono.getText(),
                        txtCorreo.getText(),
                        txtDireccion.getText(),
                        true // Por defecto activo
                );
            }
            return null;
        });

        Optional<Proveedor> result = dialog.showAndWait();
        result.ifPresent(proveedor -> {
            if (guardarProveedor(proveedor)) {
                cargarProveedores();
                mostrarInfo("Proveedor creado exitosamente");
            }
        });
    }

    @FXML
    private void editarProveedor() {
        Proveedor selected = tableProveedores.getSelectionModel().getSelectedItem();
        if (selected == null) {
            mostrarAdvertencia("Por favor, seleccione un proveedor para editar");
            return;
        }

        Dialog<Proveedor> dialog = new Dialog<>();
        dialog.setTitle("Editar Proveedor");
        dialog.setHeaderText("Modifique los datos del proveedor");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField(selected.getNombre());
        TextField txtContacto = new TextField(selected.getContacto());
        TextField txtTelefono = new TextField(selected.getTelefono());
        TextField txtCorreo = new TextField(selected.getCorreo());
        TextField txtDireccion = new TextField(selected.getDireccion());
        CheckBox chkActivo = new CheckBox();
        chkActivo.setSelected(selected.isActivo());

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Contacto:"), 0, 1);
        grid.add(txtContacto, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2);
        grid.add(txtTelefono, 1, 2);
        grid.add(new Label("Correo:"), 0, 3);
        grid.add(txtCorreo, 1, 3);
        grid.add(new Label("Dirección:"), 0, 4);
        grid.add(txtDireccion, 1, 4);
        grid.add(new Label("Activo:"), 0, 5);
        grid.add(chkActivo, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnGuardar) {
                return new Proveedor(
                        selected.getIdProveedor(),
                        txtNombre.getText(),
                        txtContacto.getText(),
                        txtTelefono.getText(),
                        txtCorreo.getText(),
                        txtDireccion.getText(),
                        chkActivo.isSelected()
                );
            }
            return null;
        });

        Optional<Proveedor> result = dialog.showAndWait();
        result.ifPresent(proveedor -> {
            if (actualizarProveedor(proveedor)) {
                cargarProveedores();
                mostrarInfo("Proveedor actualizado exitosamente");
            }
        });
    }

    @FXML
    private void eliminarProveedor() {
        Proveedor selected = tableProveedores.getSelectionModel().getSelectedItem();
        if (selected == null) {
            mostrarAdvertencia("Por favor, seleccione un proveedor para eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar este proveedor?");
        confirmacion.setContentText(selected.getNombre());

        Optional<ButtonType> result = confirmacion.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (eliminarProveedorDB(selected.getIdProveedor())) {
                cargarProveedores();
                mostrarInfo("Proveedor eliminado exitosamente");
            }
        }
    }

    private boolean guardarProveedor(Proveedor proveedor) {
        String query = "INSERT INTO proveedores (nombre, contacto, telefono, correo, direccion, activo) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, proveedor.getNombre());
            pstmt.setString(2, proveedor.getContacto());
            pstmt.setString(3, proveedor.getTelefono());
            pstmt.setString(4, proveedor.getCorreo());
            pstmt.setString(5, proveedor.getDireccion());
            pstmt.setBoolean(6, proveedor.isActivo());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al guardar proveedor: " + e.getMessage());
            return false;
        }
    }

    private boolean actualizarProveedor(Proveedor proveedor) {
        String query = "UPDATE proveedores SET nombre = ?, contacto = ?, telefono = ?, correo = ?, direccion = ?, activo = ? WHERE id_proveedor = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, proveedor.getNombre());
            pstmt.setString(2, proveedor.getContacto());
            pstmt.setString(3, proveedor.getTelefono());
            pstmt.setString(4, proveedor.getCorreo());
            pstmt.setString(5, proveedor.getDireccion());
            pstmt.setBoolean(6, proveedor.isActivo());
            pstmt.setInt(7, proveedor.getIdProveedor());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al actualizar proveedor: " + e.getMessage());
            return false;
        }
    }

    private boolean eliminarProveedorDB(int idProveedor) {
        String query = "DELETE FROM proveedores WHERE id_proveedor = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, idProveedor);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al eliminar proveedor: " + e.getMessage());
            return false;
        }
    }

    private void cargarProveedores() {
        proveedoresList.clear();

        String query = "SELECT id_proveedor, nombre, contacto, telefono, correo, direccion, activo " +
                "FROM proveedores " +
                "ORDER BY nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Proveedor proveedor = new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("nombre"),
                        rs.getString("contacto"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("direccion"),
                        rs.getBoolean("activo")
                );
                proveedoresList.add(proveedor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al cargar proveedores: " + e.getMessage());
        }

        tableProveedores.setItems(proveedoresList);
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarAdvertencia(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Advertencia");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static class Proveedor {
        private final SimpleIntegerProperty idProveedor;
        private final SimpleStringProperty nombre;
        private final SimpleStringProperty contacto;
        private final SimpleStringProperty telefono;
        private final SimpleStringProperty correo;
        private final SimpleStringProperty direccion;
        private final SimpleBooleanProperty activo;

        public Proveedor(int idProveedor, String nombre, String contacto, String telefono, String correo, String direccion, boolean activo) {
            this.idProveedor = new SimpleIntegerProperty(idProveedor);
            this.nombre = new SimpleStringProperty(nombre);
            this.contacto = new SimpleStringProperty(contacto);
            this.telefono = new SimpleStringProperty(telefono);
            this.correo = new SimpleStringProperty(correo);
            this.direccion = new SimpleStringProperty(direccion);
            this.activo = new SimpleBooleanProperty(activo);
        }

        public SimpleIntegerProperty idProveedorProperty() { return idProveedor; }
        public SimpleStringProperty nombreProperty() { return nombre; }
        public SimpleStringProperty contactoProperty() { return contacto; }
        public SimpleStringProperty telefonoProperty() { return telefono; }
        public SimpleStringProperty correoProperty() { return correo; }
        public SimpleStringProperty direccionProperty() { return direccion; }
        public SimpleBooleanProperty activoProperty() { return activo; }
        public SimpleStringProperty activoStrProperty() {
            return new SimpleStringProperty(activo.get() ? "Activo" : "Inactivo");
        }

        public int getIdProveedor() { return idProveedor.get(); }
        public String getNombre() { return nombre.get(); }
        public String getContacto() { return contacto.get(); }
        public String getTelefono() { return telefono.get(); }
        public String getCorreo() { return correo.get(); }
        public String getDireccion() { return direccion.get(); }
        public boolean isActivo() { return activo.get(); }
    }
}
