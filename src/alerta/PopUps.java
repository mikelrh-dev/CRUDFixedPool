/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package alerta;

import java.util.Optional;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

/**
 *
 * @author ander
 */
public class PopUps {

    /**
     * Muestra un cuadro de diálogo de confirmación con las opciones "Sí" y
     * "No".
     *
     * @param titulo El título de la ventana de confirmación.
     * @param mensaje El mensaje que se mostrará al usuario.
     * @return {@code true} si el usuario selecciona "Sí"; {@code false} en caso
     * contrario.
     */
    public static boolean confirmarSiNo(String titulo, String mensaje) {
        if (Platform.isFxApplicationThread()) {
            return confirmarSiNoInterno(titulo, mensaje);
        } else {
            final boolean[] resultado = {false};
            final Object lock = new Object();

            Platform.runLater(() -> {
                resultado[0] = confirmarSiNoInterno(titulo, mensaje);
                synchronized (lock) {
                    lock.notify();
                }
            });

            synchronized (lock) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            return resultado[0];
        }
    }

    /**
     * Muestra un cuadro de diálogo de confirmación de tipo JavaFX con las
     * opciones "Sí" y "No".
     *
     * @param titulo El título de la ventana de confirmación.
     * @param mensaje El mensaje que se mostrará al usuario.
     * @return {@code true} si el usuario selecciona "Sí"; {@code false} si
     * selecciona "No" o cierra el cuadro de diálogo.
     */
    private static boolean confirmarSiNoInterno(String titulo, String mensaje) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle(titulo);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(mensaje);

        ButtonType botonSi = new ButtonType("Sí");
        ButtonType botonNo = new ButtonType("No");
        confirmacion.getButtonTypes().setAll(botonSi, botonNo);

        Optional<ButtonType> result = confirmacion.showAndWait();
        return result.isPresent() && result.get() == botonSi;
    }

    /**
     * Muestra un cuadro de confirmación en el que el usuario debe escribir un
     * texto para validar su respuesta.
     *
     * <p>
     * Si el método no se ejecuta en el hilo de la aplicación JavaFX, se encarga
     * de invocar la confirmación en el hilo correcto.</p>
     *
     * @param titulo El título de la ventana de confirmación.
     * @param mensaje El mensaje que se mostrará al usuario con las
     * instrucciones.
     * @return {@code true} si el usuario escribe el texto requerido y confirma;
     * {@code false} en caso contrario.
     */
    public static boolean confirmarEscribiendo(String titulo, String mensaje) {
        if (Platform.isFxApplicationThread()) {
            return confirmarEscribiendoInterno(titulo, mensaje);
        } else {
            final boolean[] resultado = {false};
            final Object lock = new Object();

            Platform.runLater(() -> {
                resultado[0] = confirmarEscribiendoInterno(titulo, mensaje);
                synchronized (lock) {
                    lock.notify();
                }
            });

            synchronized (lock) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            return resultado[0];
        }
    }

    /**
     * Muestra un cuadro de diálogo de confirmación en el que el usuario debe
     * escribir la palabra {@code "CONFIRMO"} para validar su acción.
     *
     * @param titulo El título de la ventana de confirmación.
     * @param mensaje El mensaje que se mostrará al usuario antes de solicitar
     * la confirmación.
     * @return {@code true} si el usuario escribe {@code "CONFIRMO"} (sin
     * distinguir mayúsculas o minúsculas); {@code false} si ingresa otro texto
     * o cierra el cuadro de diálogo.
     */
    private static boolean confirmarEscribiendoInterno(String titulo, String mensaje) {
        TextInputDialog confir = new TextInputDialog();
        confir.setTitle(titulo);
        confir.setHeaderText(null);
        confir.setContentText(mensaje + "\nEscribe 'CONFIRMO' para continuar:");

        Optional<String> result = confir.showAndWait();
        return result.isPresent() && result.get().equalsIgnoreCase("CONFIRMO");
    }

    /**
     * Muestra un cuadro de notificación con un mensaje informativo para el
     * usuario.
     *
     * <p>
     * Si el método no se ejecuta en el hilo de la aplicación JavaFX, realiza la
     * notificación en el hilo correcto mediante
     * {@link Platform#runLater(Runnable)}.</p>
     *
     * @param titulo El título de la ventana de notificación.
     * @param mensaje El mensaje que se mostrará al usuario.
     */
    public static void notificar(String titulo, String mensaje) {
        if (Platform.isFxApplicationThread()) {
            notificarInterno(titulo, mensaje);
        } else {
            Platform.runLater(() -> {
                notificarInterno(titulo, mensaje);
            });
        }
    }

    /**
     * Muestra un cuadro de diálogo informativo con el mensaje especificado.
     *
     * @param titulo El título de la ventana de la alerta.
     * @param mensaje El mensaje informativo que se mostrará al usuario.
     */
    private static void notificarInterno(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
