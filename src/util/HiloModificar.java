/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import controlador.ExamenController;
import controlador.MainController;
import dao.Dao;
import java.sql.SQLException;
import modelo.Usuario;

/**
 * Hilo encargado de realizar la modificación de datos de un {@link Usuario}
 * en segundo plano, evitando que la interfaz gráfica (JavaFX) se bloquee durante
 * la operación con la base de datos.
 * <p>
 * Este hilo utiliza el método {@link Dao#modificarUsuario(Usuario)} para ejecutar
 * la actualización, y luego informa al {@link MainController} sobre el resultado
 * de la operación (éxito o error).
 * </p>
 * 
 * <p>Las acciones que modifican la interfaz se ejecutan dentro de
 * {@link javafx.application.Platform#runLater(Runnable)} para garantizar
 * que ocurran en el hilo de JavaFX.</p>
 * 
 * @author juanm
 */
public class HiloModificar implements Runnable {

    private final Dao dao;
    private final Usuario usuario;
    private MainController mainController;
    private ExamenController examenController;
    
    /**
     * Constructor del hilo de modificación para MainController.
     *
     * @param dao instancia del {@link Dao} para realizar la operación de actualización
     * @param usuario objeto {@link Usuario} con los datos actualizados
     * @param controller controlador {@link MainController} encargado de mostrar las alertas y manejar la UI
     */
    public HiloModificar(Dao dao, Usuario usuario, MainController controller) {
        this.dao = dao;
        this.usuario = usuario;
        this.mainController = controller;
        this.examenController = null;
    }
    
    /**
     * Constructor del hilo de modificación para ExamenController.
     *
     * @param dao instancia del {@link Dao} para realizar la operación de actualización
     * @param usuario objeto {@link Usuario} con los datos actualizados
     * @param controller controlador {@link ExamenController} encargado de mostrar las alertas y manejar la UI
     */
    public HiloModificar(Dao dao, Usuario usuario, ExamenController controller) {
        this.dao = dao;
        this.usuario = usuario;
        this.mainController = null;
        this.examenController = controller;  // ⭐ FIX: asignar el parámetro correcto
    }
    
     /**
     * Método principal del hilo.  
     * Ejecuta la modificación del usuario en segundo plano y notifica el resultado al controlador.
     * <ul>
     *   <li>Si la modificación es exitosa, muestra una alerta de confirmación.</li>
     *   <li>Si ocurre un error de tipo {@link SQLException}, muestra una alerta con el mensaje del error.</li>
     * </ul>
     * 
     * <p><b>Nota:</b> este método no lanza excepciones, ya que todas se gestionan internamente.</p>
     */
     @Override
    public void run() {
        try {
            dao.modificarUsuario(usuario);
            
            // Notificar éxito según el controlador que se esté usando
            javafx.application.Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    if (mainController != null) {
                        mainController.mostrarAlerta("✅ Éxito", "Usuario modificado correctamente.");
                    } else if (examenController != null) {
                        examenController.mostrarAlerta(" Éxito", "Usuario modificado correctamente.");
                    }
                }
            });
            
        } catch (SQLException e) {
            
            javafx.application.Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    if (mainController != null) {
                        mainController.mostrarAlerta(" Error al modificar", e.getMessage());
                    } else if (examenController != null) {
                        examenController.mostrarAlerta(" Error al modificar", e.getMessage());
                    }
                }
            });
        }
    }
}
