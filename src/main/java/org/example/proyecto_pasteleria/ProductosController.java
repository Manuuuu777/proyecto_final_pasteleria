package org.example.proyecto_pasteleria;

import javafx.beans.property.SimpleDoubleProperty;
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

public class ProductosController {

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
    @FXML
    private TextField txtBuscar;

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
    }

    @FXML
    private void buscarProducto() {
        String busqueda = txtBuscar.getText().trim();
        if (busqueda.isEmpty()) {
            cargarProductos();
            return;
        }

        productosList.clear();
        String query = "SELECT id_producto, nombre, tipo, sabor, precio_base, stock " +
                "FROM productos " +
                "WHERE LOWER(nombre) LIKE LOWER(?) OR LOWER(tipo) LIKE LOWER(?) OR LOWER(sabor) LIKE LOWER(?) " +
                "ORDER BY nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            String searchPattern = "%" + busqueda + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            ResultSet rs = pstmt.executeQuery();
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
            mostrarError("Error al buscar productos: " + e.getMessage());
        }

        tableProductos.setItems(productosList);
    }

    @FXML
    private void nuevoProducto() {
        Dialog<Producto> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Producto");
        dialog.setHeaderText("Ingrese los datos del nuevo producto");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del producto");
        ComboBox<String> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll("Pastel", "Torta", "Cupcake", "Galleta", "Pan");
        cmbTipo.setPromptText("Seleccione tipo");
        TextField txtSabor = new TextField();
        txtSabor.setPromptText("Sabor");
        TextField txtPrecio = new TextField();
        txtPrecio.setPromptText("Precio base");
        TextField txtStock = new TextField();
        txtStock.setPromptText("Stock inicial");
        txtStock.setText("0");

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Tipo:"), 0, 1);
        grid.add(cmbTipo, 1, 1);
        grid.add(new Label("Sabor:"), 0, 2);
        grid.add(txtSabor, 1, 2);
        grid.add(new Label("Precio Base:"), 0, 3);
        grid.add(txtPrecio, 1, 3);
        grid.add(new Label("Stock:"), 0, 4);
        grid.add(txtStock, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnGuardar) {
                try {
                    return new Producto(
                            0,
                            txtNombre.getText(),
                            cmbTipo.getValue(),
                            txtSabor.getText(),
                            Double.parseDouble(txtPrecio.getText()),
                            Integer.parseInt(txtStock.getText())
                    );
                } catch (NumberFormatException e) {
                    mostrarError("Por favor ingrese valores numéricos válidos");
                    return null;
                }
            }
            return null;
        });

        Optional<Producto> result = dialog.showAndWait();
        result.ifPresent(producto -> {
            if (guardarProducto(producto)) {
                cargarProductos();
                mostrarInfo("Producto creado exitosamente");
            }
        });
    }

    @FXML
    private void editarProducto() {
        Producto selected = tableProductos.getSelectionModel().getSelectedItem();
        if (selected == null) {
            mostrarAdvertencia("Por favor, seleccione un producto para editar");
            return;
        }

        Dialog<Producto> dialog = new Dialog<>();
        dialog.setTitle("Editar Producto");
        dialog.setHeaderText("Modifique los datos del producto");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtNombre = new TextField(selected.getNombre());
        ComboBox<String> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll("Pastel", "Torta", "Cupcake", "Galleta", "Pan");
        cmbTipo.setValue(selected.getTipo());
        TextField txtSabor = new TextField(selected.getSabor());
        TextField txtPrecio = new TextField(String.valueOf(selected.getPrecioBase()));
        TextField txtStock = new TextField(String.valueOf(selected.getStock()));

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Tipo:"), 0, 1);
        grid.add(cmbTipo, 1, 1);
        grid.add(new Label("Sabor:"), 0, 2);
        grid.add(txtSabor, 1, 2);
        grid.add(new Label("Precio Base:"), 0, 3);
        grid.add(txtPrecio, 1, 3);
        grid.add(new Label("Stock:"), 0, 4);
        grid.add(txtStock, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnGuardar) {
                try {
                    return new Producto(
                            selected.getIdProducto(),
                            txtNombre.getText(),
                            cmbTipo.getValue(),
                            txtSabor.getText(),
                            Double.parseDouble(txtPrecio.getText()),
                            Integer.parseInt(txtStock.getText())
                    );
                } catch (NumberFormatException e) {
                    mostrarError("Por favor ingrese valores numéricos válidos");
                    return null;
                }
            }
            return null;
        });

        Optional<Producto> result = dialog.showAndWait();
        result.ifPresent(producto -> {
            if (actualizarProducto(producto)) {
                cargarProductos();
                mostrarInfo("Producto actualizado exitosamente");
            }
        });
    }

    @FXML
    private void eliminarProducto() {
        Producto selected = tableProductos.getSelectionModel().getSelectedItem();
        if (selected == null) {
            mostrarAdvertencia("Por favor, seleccione un producto para eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar este producto?");
        confirmacion.setContentText(selected.getNombre());

        Optional<ButtonType> result = confirmacion.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (eliminarProductoDB(selected.getIdProducto())) {
                cargarProductos();
                mostrarInfo("Producto eliminado exitosamente");
            }
        }
    }

    private boolean guardarProducto(Producto producto) {
        String query = "INSERT INTO productos (nombre, tipo, sabor, precio_base, stock) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, producto.getNombre());
            pstmt.setString(2, producto.getTipo());
            pstmt.setString(3, producto.getSabor());
            pstmt.setDouble(4, producto.getPrecioBase());
            pstmt.setInt(5, producto.getStock());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al guardar producto: " + e.getMessage());
            return false;
        }
    }

    private boolean actualizarProducto(Producto producto) {
        String query = "UPDATE productos SET nombre = ?, tipo = ?, sabor = ?, precio_base = ?, stock = ? WHERE id_producto = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, producto.getNombre());
            pstmt.setString(2, producto.getTipo());
            pstmt.setString(3, producto.getSabor());
            pstmt.setDouble(4, producto.getPrecioBase());
            pstmt.setInt(5, producto.getStock());
            pstmt.setInt(6, producto.getIdProducto());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    private boolean eliminarProductoDB(int idProducto) {
        String query = "DELETE FROM productos WHERE id_producto = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, idProducto);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }

    private void cargarProductos() {
        productosList.clear();

        String query = "SELECT id_producto, nombre, tipo, sabor, precio_base, stock " +
                "FROM productos " +
                "ORDER BY nombre ASC";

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
            mostrarError("Error al cargar productos: " + e.getMessage());
        }

        tableProductos.setItems(productosList);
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
        public String getTipo() { return tipo.get(); }
        public String getSabor() { return sabor.get(); }
        public double getPrecioBase() { return precioBase.get(); }
        public int getStock() { return stock.get(); }
    }
}
