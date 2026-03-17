/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import controlador.MainAdminController;
import dao.Dao;
import java.util.List;
import javafx.application.Platform;
import modelo.Usuario;

/**
 * Hilo encargado de cargar la lista de usuarios desde la base de datos
 * utilizando el objeto {@link Dao}.  
 * <p>
 * Este hilo se ejecuta en segundo plano para evitar bloquear la interfaz
 * gráfica mientras se obtienen los datos.  
 * Una vez que los usuarios son recuperados, se actualiza la tabla del
 * {@link MainAdminController} en el hilo de la interfaz mediante
 * {@code Platform.runLater()}.
 * </p>
 * 
 * @author juanm
 */
public class HiloCargarUsuarios implements Runnable {

    private Dao dao;
    private MainAdminController controller;
    
     /**
     * Constructor del hilo que recibe la capa de acceso a datos y el controlador
     * principal de administración.
     *
     * @param dao instancia de {@link Dao} usada para obtener los usuarios
     * @param controller controlador principal que gestionará la actualización de la tabla
     */
    public HiloCargarUsuarios(Dao dao, MainAdminController controller) {
        this.dao = dao;
        this.controller = controller;
    }
    
    /**
     * Método principal del hilo.  
     * Obtiene la lista de usuarios desde la base de datos y la envía al
     * controlador para que actualice la interfaz.  
     * Si ocurre un error, muestra un mensaje de error a través del controlador.
     * 
     * <p><b>Nota:</b> este método no lanza excepciones, ya que todas se gestionan internamente.</p>
     */
    @Override
    public void run() {
        try {
            List<Usuario> usuarios = dao.obtenerListaUsuarios();

            Platform.runLater(() -> controller.actualizarTablaUsuarios(usuarios));

        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() -> controller.mostrarErrorCarga(e.getMessage()));
        }

    }

}
