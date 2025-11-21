package org.example.proyecto_pasteleria;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {
    @FXML
    private Label lblUsuario;

    @FXML
    private AnchorPane panelCentral;

    @FXML
    private Button btnDashboard;
    @FXML
    private Button btnVentas;
    @FXML
    private Button btnCompras;
    @FXML
    private Button btnAlmacen; // renamed from btnAlmacén
    @FXML
    private Button btnProductos;
    @FXML
    private Button btnProveedores;
    @FXML
    private Button btnClientes;
    @FXML
    private Button btnUsuarios;
    @FXML
    private Button btnPedidos;
    @FXML
    private Button btnCerrarSesion;

    private String rolUsuario;
    private String correoUsuario;

    @FXML
    public void initialize() {
        // Mostrar dashboard por defecto
        cargarVista("dashboard.fxml");
    }

    public void setUsuarioLogueado(LoginRegisterController.UserData userData) {
        if (lblUsuario != null) {
            lblUsuario.setText("Hola, " + userData.getNombre());
        }
        this.rolUsuario = userData.getRol();
        this.correoUsuario = userData.getCorreo();
        configurarPermisos();
    }

    private void configurarPermisos() {
        // Ocultar todos los botones primero
        btnDashboard.setVisible(false);
        btnVentas.setVisible(false);
        btnCompras.setVisible(false);
        btnAlmacen.setVisible(false);
        btnProductos.setVisible(false);
        btnProveedores.setVisible(false);
        btnClientes.setVisible(false);
        btnUsuarios.setVisible(false);
        btnPedidos.setVisible(false);

        // Configurar según el rol
        switch (rolUsuario) {
            case "admin":
                // Manuel: Dashboard, ventas, compras, almacén
                btnDashboard.setVisible(true);
                btnVentas.setVisible(true);
                btnCompras.setVisible(true);
                btnAlmacen.setVisible(true);
                btnProductos.setVisible(true);
                btnProveedores.setVisible(true);
                break;

            case "cajero":
                // Arles: Clientes, usuarios, login e interfaz para clientes
                btnClientes.setVisible(true);
                btnUsuarios.setVisible(true);
                btnPedidos.setVisible(true);
                break;

            case "repartidor":
                btnPedidos.setVisible(true);
                break;

            case "cliente":
                // Solo interfaz de pedidos para clientes
                btnPedidos.setVisible(true);
                break;
        }
    }

    @FXML
    public void mostrarDashboard() {
        cargarVista("dashboard.fxml");
    }

    @FXML
    public void mostrarVentas() {
        cargarVista("ventas.fxml");
    }

    @FXML
    public void mostrarCompras() {
        cargarVista("compras.fxml");
    }

    @FXML
    public void mostrarAlmacen() {
        cargarVista("almacen.fxml");
    }

    @FXML
    public void mostrarProductos() {
        cargarVista("productos.fxml");
    }

    @FXML
    public void mostrarProveedores() {
        cargarVista("proveedores.fxml");
    }

    @FXML
    public void mostrarClientes() {
        cargarVista("clientes.fxml");
    }

    @FXML
    public void mostrarUsuarios() {
        cargarVista("usuarios.fxml");
    }

    @FXML
    public void mostrarGestionPedidos() {
        cargarVista("pedidos.fxml");
    }

    private void cargarVista(String fxml) {
        try {
            // Use absolute resource path so FXMLLoader has a Location set
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/proyecto_pasteleria/" + fxml));
            AnchorPane vista = loader.load();

            panelCentral.getChildren().clear();
            panelCentral.getChildren().add(vista);

            AnchorPane.setTopAnchor(vista, 0.0);
            AnchorPane.setBottomAnchor(vista, 0.0);
            AnchorPane.setLeftAnchor(vista, 0.0);
            AnchorPane.setRightAnchor(vista, 0.0);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error al cargar la vista: " + fxml);
        }
    }

    @FXML
    private void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/proyecto_pasteleria/login-register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) panelCentral.getScene().getWindow();
            // Reemplazar el contenido del Scene por la vista de login-register
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
