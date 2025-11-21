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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class VentasController {

    @FXML
    private TableView<Venta> tableVentas;
    @FXML
    private TableColumn<Venta, Integer> colIdVenta;
    @FXML
    private TableColumn<Venta, String> colFecha;
    @FXML
    private TableColumn<Venta, String> colCliente;
    @FXML
    private TableColumn<Venta, Double> colTotal;
    @FXML
    private TableColumn<Venta, String> colMetodoPago;
    @FXML
    private TableColumn<Venta, String> colEstado;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Button btnFiltrar;
    @FXML
    private Button btnLimpiar;
    @FXML
    private Label lblTotalVentas;

    private ObservableList<Venta> ventasList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarVentas(null);
    }

    private void configurarTabla() {
        colIdVenta.setCellValueFactory(data -> data.getValue().idVentaProperty().asObject());
        colFecha.setCellValueFactory(data -> data.getValue().fechaProperty());
        colCliente.setCellValueFactory(data -> data.getValue().clienteProperty());
        colTotal.setCellValueFactory(data -> data.getValue().totalProperty().asObject());
        colMetodoPago.setCellValueFactory(data -> data.getValue().metodoPagoProperty());
        colEstado.setCellValueFactory(data -> data.getValue().estadoProperty());
    }

    @FXML
    private void filtrarVentas() {
        LocalDate fecha = datePicker.getValue();
        if (fecha != null) {
            cargarVentas(fecha);
        }
    }

    @FXML
    private void limpiarFiltro() {
        datePicker.setValue(null);
        cargarVentas(null);
    }

    private void cargarVentas(LocalDate fecha) {
        ventasList.clear();
        double totalGeneral = 0.0;

        String query = "SELECT hv.id_venta, hv.fecha_venta, u.nombre as cliente, hv.total, " +
                "mp.nombre as metodo_pago, p.estado " +
                "FROM historial_ventas hv " +
                "INNER JOIN pedidos p ON hv.id_pedido = p.id_pedido " +
                "INNER JOIN usuarios u ON p.id_usuario = u.id_usuario " +
                "INNER JOIN metodos_pago mp ON hv.id_metodo_pago = mp.id_metodo_pago ";

        if (fecha != null) {
            query += "WHERE DATE(hv.fecha_venta) = ? ";
        }

        query += "ORDER BY hv.fecha_venta DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (fecha != null) {
                pstmt.setDate(1, java.sql.Date.valueOf(fecha));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Venta venta = new Venta(
                            rs.getInt("id_venta"),
                            rs.getTimestamp("fecha_venta").toLocalDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                            rs.getString("cliente"),
                            rs.getDouble("total"),
                            rs.getString("metodo_pago"),
                            rs.getString("estado")
                    );
                    ventasList.add(venta);
                    totalGeneral += venta.getTotal();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tableVentas.setItems(ventasList);
        lblTotalVentas.setText(String.format("$%.2f", totalGeneral));
    }

    public static class Venta {
        private final SimpleIntegerProperty idVenta;
        private final SimpleStringProperty fecha;
        private final SimpleStringProperty cliente;
        private final SimpleDoubleProperty total;
        private final SimpleStringProperty metodoPago;
        private final SimpleStringProperty estado;

        public Venta(int idVenta, String fecha, String cliente, double total, String metodoPago, String estado) {
            this.idVenta = new SimpleIntegerProperty(idVenta);
            this.fecha = new SimpleStringProperty(fecha);
            this.cliente = new SimpleStringProperty(cliente);
            this.total = new SimpleDoubleProperty(total);
            this.metodoPago = new SimpleStringProperty(metodoPago);
            this.estado = new SimpleStringProperty(estado);
        }

        public SimpleIntegerProperty idVentaProperty() { return idVenta; }
        public SimpleStringProperty fechaProperty() { return fecha; }
        public SimpleStringProperty clienteProperty() { return cliente; }
        public SimpleDoubleProperty totalProperty() { return total; }
        public SimpleStringProperty metodoPagoProperty() { return metodoPago; }
        public SimpleStringProperty estadoProperty() { return estado; }

        public int getIdVenta() { return idVenta.get(); }
        public String getFecha() { return fecha.get(); }
        public String getCliente() { return cliente.get(); }
        public double getTotal() { return total.get(); }
        public String getMetodoPago() { return metodoPago.get(); }
        public String getEstado() { return estado.get(); }
    }
}
