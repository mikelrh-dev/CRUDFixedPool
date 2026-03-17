package util;

import controlador.CrearUsuarioController;
import dao.Dao;
import javafx.application.Platform;
import modelo.DBConfig;
import modelo.Usuario;

/**
 * Hilo encargado de gestionar la creación de un nuevo usuario en la base de datos.  
 * <p>
 * Este hilo se ejecuta en segundo plano para no bloquear la interfaz de usuario mientras se realiza la operación
 * de inserción en la base de datos.  
 * Una vez completada la creación, se notifica al {@link CrearUsuarioController} para mostrar el resultado
 * y cerrar la ventana tras un tiempo de retención definido en {@link DBConfig}.
 * </p>
 * 
 * @author juanm
 */
public class HiloCrear implements Runnable {

    private final Dao dao;
    private final CrearUsuarioController controller;
    private final Usuario usuario;
    
    /**
     * Constructor del hilo para la creación de usuarios.
     *
     * @param dao instancia del objeto {@link Dao} encargado del acceso a datos
     * @param aThis controlador de la ventana de creación de usuario
     * @param usuario objeto {@link Usuario} que se desea registrar en la base de datos
     */
    public HiloCrear(Dao dao, CrearUsuarioController aThis, Usuario usuario) {
        this.dao = dao;
        this.controller = aThis;
        this.usuario = usuario;
    }
    
    /**
     * Método principal del hilo.  
     * Ejecuta el proceso de creación del usuario y muestra los resultados en la interfaz gráfica.
     * Si la operación es exitosa:
     * <ul>
     *   <li>Muestra un mensaje de confirmación con los detalles del usuario.</li>
     *   <li>Retiene la conexión por el tiempo configurado en {@link DBConfig}.</li>
     *   <li>Cierra automáticamente la ventana tras la retención.</li>
     * </ul>
     * Si la creación falla, se reactivará el botón de creación para permitir un nuevo intento.
     * <p><b>Nota:</b> este método no lanza excepciones, ya que todas se gestionan internamente.</p>
     */
    @Override
    public void run() {
        int holdTime = DBConfig.getHoldTimeSeconds();
        boolean exito = dao.crearUsuario(usuario);

        Platform.runLater(() -> {
            if (exito) {
                controller.mostrarAlerta("✅ Usuario creado exitosamente",
                        "Usuario: " + usuario.getEmail() + "\n"
                        + "Creado correctamente en la base de datos.\n\n"
                        + "🔄 Conexión retenida " + holdTime + " segundos para pruebas.\n\n"
                        + "La ventana se cerrará automáticamente después.\n\n"
                        + "💡 Puedes abrir otra ventana de registro desde el login.");
            } else {
                controller.habilitarBotonCrear(); // Método que tú defines en el controlador
            }
        });

        // Esperar el tiempo de retención y cerrar ventana
        if (exito) {
            try {
                Thread.sleep(holdTime * 1000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            Platform.runLater(() -> controller.cerrarVentana());
        }
    }
}
