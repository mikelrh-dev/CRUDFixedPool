/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.image.Image;

/**
 * Clase principal de la aplicación JavaFX.
 * <p>
 * Se encarga de inicializar la interfaz gráfica cargando la vista del login y
 * configurando la ventana principal (icono, título, tamaño mínimo, etc.).
 * </p>
 * 
 * @author juanm
 */
public class MainApp extends Application {
    
    /**
     * Método de inicio de la aplicación JavaFX.
     * <p>
     * Carga la vista del archivo {@code Login.fxml}, establece los parámetros de la
     * ventana principal (como el icono y dimensiones mínimas) y muestra la escena.
     * </p>
     *
     * @param stage la ventana principal (primary stage) de la aplicación.
     */
    @Override
    public void start(Stage stage) {
        try {
            // Cargar la vista del login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
            Scene scene = new Scene(loader.load(getClass().getResourceAsStream("/vista/Login.fxml")));
            //  AGREGAR ICONO A LA VENTANA 
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));
            stage.setTitle("Login");

            stage.setMinWidth(500);
            stage.setMinHeight(300);

            stage.setScene(scene);
            stage.show();

            stage.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Método principal que lanza la aplicación JavaFX.
     *
     * @param args argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        launch(args); // Lanza la aplicación JavaFX
    }
}
