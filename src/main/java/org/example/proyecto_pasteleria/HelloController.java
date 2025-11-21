package org.example.proyecto_pasteleria;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class HelloController {
    @FXML
    private Label welcomeText;

    @FXML
    private Label lblUsuario;

    public void setUsuarioLogueado(String nombre) {
        if (lblUsuario != null) {
            lblUsuario.setText("Hola, " + nombre);
        }
    }

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    @FXML
    private AnchorPane panelCentral;

    public void mostrarGestionPedidos() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("pedidos.fxml"));
            AnchorPane vistaPedidos = loader.load();

            panelCentral.getChildren().clear(); // Limpia contenido anterior
            panelCentral.getChildren().add(vistaPedidos);

            // Ajusta la vista al tamaño del panel
            AnchorPane.setTopAnchor(vistaPedidos, 0.0);
            AnchorPane.setBottomAnchor(vistaPedidos, 0.0);
            AnchorPane.setLeftAnchor(vistaPedidos, 0.0);
            AnchorPane.setRightAnchor(vistaPedidos, 0.0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
