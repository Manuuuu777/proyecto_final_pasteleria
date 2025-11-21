package org.example.proyecto_pasteleria;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardController {

    @FXML
    private Label lblVentasDia;
    @FXML
    private Label lblPedidosDia;
    @FXML
    private Label lblVentasMes;
    @FXML
    private Label lblPedidosMes;
    @FXML
    private Label lblStockBajo;
    @FXML
    private Label lblPedidosPendientes;

    @FXML
    public void initialize() {
        cargarDatos();
    }

    private void cargarDatos() {
        cargarVentasDia();
        cargarVentasMes();
        cargarStockBajo();
        cargarPedidosPendientes();
    }

    private void cargarVentasDia() {
        String query = "SELECT COUNT(*) as total_pedidos, COALESCE(SUM(total), 0) as total_ventas " +
                "FROM historial_ventas " +
                "WHERE DATE(fecha_venta) = CURRENT_DATE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                double total = rs.getDouble("total_ventas");
                int pedidos = rs.getInt("total_pedidos");
                lblVentasDia.setText(String.format("$%.2f", total));
                lblPedidosDia.setText(pedidos + " pedidos");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarVentasMes() {
        String query = "SELECT COUNT(*) as total_pedidos, COALESCE(SUM(total), 0) as total_ventas " +
                "FROM historial_ventas " +
                "WHERE DATE_TRUNC('month', fecha_venta) = DATE_TRUNC('month', CURRENT_DATE)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                double total = rs.getDouble("total_ventas");
                int pedidos = rs.getInt("total_pedidos");
                lblVentasMes.setText(String.format("$%.2f", total));
                lblPedidosMes.setText(pedidos + " pedidos");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarStockBajo() {
        String query = "SELECT COUNT(*) as total FROM productos WHERE stock < 5";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                int total = rs.getInt("total");
                lblStockBajo.setText(String.valueOf(total));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarPedidosPendientes() {
        String query = "SELECT COUNT(*) as total FROM pedidos WHERE estado = 'En preparación'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                int total = rs.getInt("total");
                lblPedidosPendientes.setText(String.valueOf(total));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
