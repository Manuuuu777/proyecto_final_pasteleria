package org.example.proyecto_pasteleria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("login-register.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        stage.setTitle("Pastelería - Acceso Clientes");
        scene.getStylesheets().add(getClass().getResource("/estilos/estilos.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }
}
