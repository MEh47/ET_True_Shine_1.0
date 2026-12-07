package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        URL fxmlUrl = getClass().getResource("/Vistas/Principal-view.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException(
                    "No se encontró /Vistas/Principal-view.fxml en el classpath. " +
                            "Verifica que exista en src/main/java/Vistas/Principal-view.fxml y haz Rebuild Project."
            );
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setTitle("True Shine — Sistema de Gestión");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}