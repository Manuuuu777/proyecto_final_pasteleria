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

public class ComprasController {

    @FXML
    private TableView<Compra> tableCompras;
    @FXML
    private TableColumn<Compra, Integer> colIdCompra;
    @FXML
    private TableColumn<Compra, String> colFecha;
    @FXML
    private TableColumn<Compra, String> colProveedor;
    @FXML
    private TableColumn<Compra, String> colProducto;
    @FXML
    private TableColumn<Compra, Integer> colCantidad;
    @FXML
    private TableColumn<Compra, Double> colPrecioUnitario;

    private ObservableList<Compra> comprasList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarCompras();
    }

    private void configurarTabla() {
        colIdCompra.setCellValueFactory(data -> data.getValue().idCompraProperty().asObject());
        colFecha.setCellValueFactory(data -> data.getValue().fechaProperty());
        colProveedor.setCellValueFactory(data -> data.getValue().proveedorProperty());
        colProducto.setCellValueFactory(data -> data.getValue().productoProperty());
        colCantidad.setCellValueFactory(data -> data.getValue().cantidadProperty().asObject());
        colPrecioUnitario.setCellValueFactory(data -> data.getValue().precioUnitarioProperty().asObject());
    }

    @FXML
    private void nuevaCompra() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Nueva Compra");
        alert.setHeaderText(null);
        alert.setContentText("Función de nueva compra - Por implementar");
        alert.showAndWait();
    }

    private void cargarCompras() {
        comprasList.clear();

        String query = "SELECT hc.id_compra, hc.fecha_compra, pr.nombre as proveedor, " +
                "p.nombre as producto, hc.cantidad, hc.precio_unitario " +
                "FROM historial_compras hc " +
                "INNER JOIN proveedores pr ON hc.id_proveedor = pr.id_proveedor " +
                "INNER JOIN productos p ON hc.id_producto = p.id_producto " +
                "ORDER BY hc.fecha_compra DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Compra compra = new Compra(
                        rs.getInt("id_compra"),
                        rs.getDate("fecha_compra").toString(),
                        rs.getString("proveedor"),
                        rs.getString("producto"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario")
                );
                comprasList.add(compra);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tableCompras.setItems(comprasList);
    }

    public static class Compra {
        private final SimpleIntegerProperty idCompra;
        private final SimpleStringProperty fecha;
        private final SimpleStringProperty proveedor;
        private final SimpleStringProperty producto;
        private final SimpleIntegerProperty cantidad;
        private final SimpleDoubleProperty precioUnitario;

        public Compra(int idCompra, String fecha, String proveedor, String producto, int cantidad, double precioUnitario) {
            this.idCompra = new SimpleIntegerProperty(idCompra);
            this.fecha = new SimpleStringProperty(fecha);
            this.proveedor = new SimpleStringProperty(proveedor);
            this.producto = new SimpleStringProperty(producto);
            this.cantidad = new SimpleIntegerProperty(cantidad);
            this.precioUnitario = new SimpleDoubleProperty(precioUnitario);
        }

        public SimpleIntegerProperty idCompraProperty() { return idCompra; }
        public SimpleStringProperty fechaProperty() { return fecha; }
        public SimpleStringProperty proveedorProperty() { return proveedor; }
        public SimpleStringProperty productoProperty() { return producto; }
        public SimpleIntegerProperty cantidadProperty() { return cantidad; }
        public SimpleDoubleProperty precioUnitarioProperty() { return precioUnitario; }
    }
}
