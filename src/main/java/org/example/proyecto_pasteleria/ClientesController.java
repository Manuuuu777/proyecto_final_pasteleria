package org.example.proyecto_pasteleria;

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

public class ClientesController {

    @FXML
    private TableView<Cliente> tableClientes;
    @FXML
    private TableColumn<Cliente, Integer> colIdCliente;
    @FXML
    private TableColumn<Cliente, String> colNombre;
    @FXML
    private TableColumn<Cliente, String> colCorreo;
    @FXML
    private TableColumn<Cliente, String> colTelefono;
    @FXML
    private TableColumn<Cliente, String> colFechaRegistro;
    @FXML
    private TableColumn<Cliente, Integer> colPedidos;
    @FXML
    private TextField txtBuscar;

    private ObservableList<Cliente> clientesList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarClientes(null);
    }

    private void configurarTabla() {
        colIdCliente.setCellValueFactory(data -> data.getValue().idClienteProperty().asObject());
        colNombre.setCellValueFactory(data -> data.getValue().nombreProperty());
        colCorreo.setCellValueFactory(data -> data.getValue().correoProperty());
        colTelefono.setCellValueFactory(data -> data.getValue().telefonoProperty());
        colFechaRegistro.setCellValueFactory(data -> data.getValue().fechaRegistroProperty());
        colPedidos.setCellValueFactory(data -> data.getValue().totalPedidosProperty().asObject());
    }

    @FXML
    private void buscarCliente() {
        String busqueda = txtBuscar.getText().trim();
        cargarClientes(busqueda.isEmpty() ? null : busqueda);
    }

    private void cargarClientes(String busqueda) {
        clientesList.clear();

        String query = "SELECT u.id_usuario, u.nombre, u.correo, u.telefono, u.fecha_registro, " +
                "COUNT(p.id_pedido) as total_pedidos " +
                "FROM usuarios u " +
                "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                "LEFT JOIN pedidos p ON u.id_usuario = p.id_usuario " +
                "WHERE r.nombre = 'cliente' ";

        if (busqueda != null) {
            query += "AND (u.nombre ILIKE ? OR u.correo ILIKE ?) ";
        }

        query += "GROUP BY u.id_usuario, u.nombre, u.correo, u.telefono, u.fecha_registro " +
                "ORDER BY u.nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (busqueda != null) {
                String likeBusqueda = "%" + busqueda + "%";
                pstmt.setString(1, likeBusqueda);
                pstmt.setString(2, likeBusqueda);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = new Cliente(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("telefono") != null ? rs.getString("telefono") : "N/A",
                            rs.getDate("fecha_registro").toString(),
                            rs.getInt("total_pedidos")
                    );
                    clientesList.add(cliente);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tableClientes.setItems(clientesList);
    }

    public static class Cliente {
        private final SimpleIntegerProperty idCliente;
        private final SimpleStringProperty nombre;
        private final SimpleStringProperty correo;
        private final SimpleStringProperty telefono;
        private final SimpleStringProperty fechaRegistro;
        private final SimpleIntegerProperty totalPedidos;

        public Cliente(int idCliente, String nombre, String correo, String telefono, String fechaRegistro, int totalPedidos) {
            this.idCliente = new SimpleIntegerProperty(idCliente);
            this.nombre = new SimpleStringProperty(nombre);
            this.correo = new SimpleStringProperty(correo);
            this.telefono = new SimpleStringProperty(telefono);
            this.fechaRegistro = new SimpleStringProperty(fechaRegistro);
            this.totalPedidos = new SimpleIntegerProperty(totalPedidos);
        }

        public SimpleIntegerProperty idClienteProperty() { return idCliente; }
        public SimpleStringProperty nombreProperty() { return nombre; }
        public SimpleStringProperty correoProperty() { return correo; }
        public SimpleStringProperty telefonoProperty() { return telefono; }
        public SimpleStringProperty fechaRegistroProperty() { return fechaRegistro; }
        public SimpleIntegerProperty totalPedidosProperty() { return totalPedidos; }
    }
}
