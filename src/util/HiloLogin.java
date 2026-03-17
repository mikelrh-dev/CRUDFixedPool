package util;

import controlador.LoginController;
import dao.Dao;
import javafx.application.Platform;
import modelo.Admin;
import modelo.Perfil;
import modelo.Usuario;

/**
 * Hilo encargado de gestionar el proceso de inicio de sesión (login) en segundo plano.
 * <p>
 * Este hilo ejecuta la autenticación del usuario utilizando el método {@link Dao#login(String, String)}
 * y, según el tipo de perfil obtenido ({@link Admin} o {@link Usuario}), notifica al
 * {@link LoginController} para abrir la ventana correspondiente.
 * </p>
 * <p>
 * Se utiliza {@link Platform#runLater(Runnable)} para asegurar que las operaciones sobre
 * la interfaz gráfica se ejecuten en el hilo de JavaFX.
 * </p>
 * 
 * @author juanm
 */
public class HiloLogin implements Runnable {

    private String email;
    private String contrasena;
    private Dao dao;
    private LoginController controller;
    
     /**
     * Constructor del hilo de login.
     *
     * @param email correo electrónico ingresado por el usuario
     * @param contrasena contraseña ingresada por el usuario
     * @param dao instancia del {@link Dao} utilizada para verificar las credenciales
     * @param controller controlador {@link LoginController} que gestiona las acciones en la vista de login
     */
    public HiloLogin(String email, String contrasena, Dao dao, LoginController controller) {
        this.email = email;
        this.contrasena = contrasena;
        this.dao = dao;
        this.controller = controller;
    }
    
    /**
     * Método principal del hilo.  
     * Ejecuta el proceso de autenticación de forma asíncrona para evitar bloquear la interfaz.
     * <ul>
     *   <li>Si las credenciales son incorrectas, muestra un mensaje de error.</li>
     *   <li>Si el perfil corresponde a un {@link Admin}, abre la ventana del administrador.</li>
     *   <li>Si el perfil corresponde a un {@link Usuario}, abre la ventana principal del usuario.</li>
     *   <li>Si ocurre una excepción, muestra una alerta con el error de conexión.</li>
     * </ul>
     * <p><b>Nota:</b> este método no lanza excepciones, ya que todas se gestionan internamente.</p>
     */
    @Override
    public void run() {
        try {
            Perfil perfil = dao.login(email, contrasena);

            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    if (perfil == null) {
                        controller.mostrarAlerta("Error", "Credenciales incorrectas.");
                    } else if (perfil instanceof Admin) {
                        controller.abrirVentanaAdmin((Admin) perfil);
                    } else if (perfil instanceof Usuario) {
                        controller.abrirVentanaPrincipal((Usuario) perfil);
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    controller.mostrarAlerta("Error de conexión",
                            "Ocurrió un problema al intentar conectarse:\n" + e.getMessage());
                }
            });
        }
    }
}
