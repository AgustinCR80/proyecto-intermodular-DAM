package com.lavadero.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        try {
            // Carga la parte gráfica en el FMXLoader
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/lavadero/login.fxml")
            );
            Parent root = loader.load();

            // Crea la escena y le asocia la parte gráfica
            Scene scene = new Scene(root);

            // Pone el título en la ventana
            stage.setTitle("Gestión Lavadero");

            // Pone la escena en la ventana
            stage.setScene(scene);

            stage.setMinWidth(800);
            stage.setMinHeight(600);

            // Ajusta el tamaño a cualquier tipo de monitor
            stage.setMaximized(true);

            // Muestra la ventana
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {

        launch();
    }
}//ENDCLASS