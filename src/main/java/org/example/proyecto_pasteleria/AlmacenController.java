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

public class AlmacenController {

    @FXML
    private TableView<Producto> tableProductos;
    @FXML
    private TableColumn<Producto, Integer> colIdProducto;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, String> colTipo;
    @FXML
    private TableColumn<Producto, String> colSabor;
    @FXML
    private TableColumn<Producto, Double> colPrecioBase;
    @FXML
    private TableColumn<Producto, Integer> colStock;

    private ObservableList<Producto> productosList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarProductos();
    }

    private void configurarTabla() {
        colIdProducto.setCellValueFactory(data -> data.getValue().idProductoProperty().asObject());
        colNombre.setCellValueFactory(data -> data.getValue().nombreProperty());
        colTipo.setCellValueFactory(data -> data.getValue().tipoProperty());
        colSabor.setCellValueFactory(data -> data.getValue().saborProperty());
        colPrecioBase.setCellValueFactory(data -> data.getValue().precioBaseProperty().asObject());
        colStock.setCellValueFactory(data -> data.getValue().stockProperty().asObject());

        // Colorear filas con stock bajo
        tableProductos.setRowFactory(tv -> new TableRow<Producto>() {
            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getStock() < 5) {
                    setStyle("-fx-background-color: #ffe6e6;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    @FXML
    private void actualizarStock() {
        Producto selected = tableProductos.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Advertencia");
            alert.setHeaderText(null);
            alert.setContentText("Por favor, seleccione un producto");
            alert.showAndWait();
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getStock()));
        dialog.setTitle("Actualizar Stock");
        dialog.setHeaderText("Producto: " + selected.getNombre());
        dialog.setContentText("Nuevo stock:");

        dialog.showAndWait().ifPresent(nuevoStock -> {
            try {
                int stock = Integer.parseInt(nuevoStock);
                actualizarStockEnDB(selected.getIdProducto(), stock);
                cargarProductos();
            } catch (NumberFormatException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Por favor ingrese un número válido");
                alert.showAndWait();
            }
        });
    }

    private void actualizarStockEnDB(int idProducto, int nuevoStock) {
        String query = "UPDATE productos SET stock = ? WHERE id_producto = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, nuevoStock);
            pstmt.setInt(2, idProducto);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void nuevoProducto() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Nuevo Producto");
        alert.setHeaderText(null);
        alert.setContentText("Función de nuevo producto - Por implementar");
        alert.showAndWait();
    }

    private void cargarProductos() {
        productosList.clear();

        String query = "SELECT id_producto, nombre, tipo, sabor, precio_base, stock " +
                "FROM productos " +
                "ORDER BY stock ASC, nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getString("tipo"),
                        rs.getString("sabor"),
                        rs.getDouble("precio_base"),
                        rs.getInt("stock")
                );
                productosList.add(producto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tableProductos.setItems(productosList);
    }

    public static class Producto {
        private final SimpleIntegerProperty idProducto;
        private final SimpleStringProperty nombre;
        private final SimpleStringProperty tipo;
        private final SimpleStringProperty sabor;
        private final SimpleDoubleProperty precioBase;
        private final SimpleIntegerProperty stock;

        public Producto(int idProducto, String nombre, String tipo, String sabor, double precioBase, int stock) {
            this.idProducto = new SimpleIntegerProperty(idProducto);
            this.nombre = new SimpleStringProperty(nombre);
            this.tipo = new SimpleStringProperty(tipo);
            this.sabor = new SimpleStringProperty(sabor);
            this.precioBase = new SimpleDoubleProperty(precioBase);
            this.stock = new SimpleIntegerProperty(stock);
        }

        public SimpleIntegerProperty idProductoProperty() { return idProducto; }
        public SimpleStringProperty nombreProperty() { return nombre; }
        public SimpleStringProperty tipoProperty() { return tipo; }
        public SimpleStringProperty saborProperty() { return sabor; }
        public SimpleDoubleProperty precioBaseProperty() { return precioBase; }
        public SimpleIntegerProperty stockProperty() { return stock; }

        public int getIdProducto() { return idProducto.get(); }
        public String getNombre() { return nombre.get(); }
        public int getStock() { return stock.get(); }
    }
}
