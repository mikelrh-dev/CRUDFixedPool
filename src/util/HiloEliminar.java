/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import dao.Dao;
import javafx.application.Platform;
import modelo.Usuario;

/**
 * Hilo encargado de ejecutar la eliminación de un usuario desde la base de datos.  
 * <p>
 * Este hilo se ejecuta en segundo plano para no bloquear la interfaz gráfica mientras se realiza
 * la operación de eliminación.  
 * Una vez completado el proceso, utiliza un {@link EliminacionCallback} para notificar el resultado
 * (éxito, fallo o error) al hilo principal de la aplicación.
 * </p>
 * 
 * @author juanm
 */
public class HiloEliminar implements Runnable {

    private final Dao dao;
    private final Usuario usuario;
    private final EliminacionCallback callback;
    
    /**
     * Constructor del hilo de eliminación de usuario.
     *
     * @param dao instancia del {@link Dao} encargado de gestionar la conexión con la base de datos
     * @param usuario objeto {@link Usuario} que se desea eliminar
     * @param callback interfaz {@link EliminacionCallback} para manejar el resultado de la operación
     */
    public HiloEliminar(Dao dao, Usuario usuario, EliminacionCallback callback) {
        this.dao = dao;
        this.usuario = usuario;
        this.callback = callback;
    }
    
     /**
     * Método principal del hilo.  
     * Ejecuta la eliminación del usuario y notifica el resultado mediante el callback.
     * <ul>
     *   <li>Si la eliminación es exitosa, se llama a {@code onEliminacionExitosa(usuario)}.</li>
     *   <li>Si la eliminación falla, se llama a {@code onEliminacionFallida(usuario)}.</li>
     *   <li>Si ocurre una excepción, se invoca {@code onErrorEliminacion(mensaje)}.</li>
     * </ul>
     * Las notificaciones se realizan en el hilo de JavaFX utilizando {@link Platform#runLater(Runnable)}.
     * 
     * <p><b>Nota:</b> este método no lanza excepciones, ya que todas se gestionan internamente.</p>
     */
    @Override
    public void run() {
        try {
            boolean exito = dao.eliminarUsuario(usuario.getId());
            Platform.runLater(() -> {
                if (exito) {
                    callback.onEliminacionExitosa(usuario);
                } else {
                    callback.onEliminacionFallida(usuario);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() -> callback.onErrorEliminacion(e.getMessage()));
        }
    }

}
