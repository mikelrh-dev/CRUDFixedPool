package controlador;

import alerta.PopUps;
import dao.Dao;
import dao.DaoImplementsMySQL;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import modelo.Admin;
import modelo.Usuario;
import util.HiloLogin;

/**
 * Controlador JavaFX para la ventana de inicio de sesión.
 *
 * @author juanm
 *
 * <p>
 * Gestiona la autenticación de usuarios y la apertura de la ventana de registro
 * en caso de que el usuario desee crear una nueva cuenta.</p>
 *
 */
public class LoginController {

    @FXML
    private TextField usuarioField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private GridPane root;

    private Dao dao = new DaoImplementsMySQL();
    @FXML
    private TextField pass;
    @FXML
    private CheckBox chkPass;
    @FXML
    private Button btnIrExamen;

    /**
     * Abre una nueva ventana para el registro de usuarios.
     *
     * <p>
     * Carga la vista {@code CrearUsuario.fxml} y muestra una nueva escena donde
     * el usuario puede crear una cuenta. Si ocurre un error al cargar la vista,
     * se muestra una alerta informativa.</p>
     *
     */
    @FXML
    private void abrirVentanaCrearUsuario() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/CrearUsuario.fxml"));
            Scene scene = new Scene(loader.load());
            Stage nuevaVentana = new Stage();

            nuevaVentana.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));
            nuevaVentana.setTitle("Registro de Usuario");
            nuevaVentana.setMinWidth(800);
            nuevaVentana.setMinHeight(700);

            nuevaVentana.setScene(scene);
            nuevaVentana.show();

            nuevaVentana.centerOnScreen();

            System.out.println("🪟 Nueva ventana de registro abierta");
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo abrir la ventana de registro.");
        }
    }

    /**
     * Gestiona el proceso de inicio de sesión del usuario.
     *
     * <p>
     * Valida que los campos de usuario y contraseña no estén vacíos y, si son
     * válidos, inicia un hilo de conexión para realizar la verificación del
     * login en segundo plano.</p>
     *
     */
    @FXML
    private void handleLogin() {
        String email = usuarioField.getText().trim();
        String contrasena = passwordField.getText().trim();

        if (contrasena.isEmpty()) {
            contrasena = pass.getText();
        }

        if (email.isEmpty() || contrasena.isEmpty()) {
            mostrarAlerta("Campos vacíos", "Por favor, complete usuario y contraseña.");
            return;
        }

        // ⭐ Crear hilo de conexión para LOGIN
        // Pasamos "this" para que el hilo pueda llamar a los métodos del controlador
        HiloLogin hiloLogin = new HiloLogin(email, contrasena, dao, this);
        Thread hilo = new Thread(hiloLogin);
        hilo.start();
    }

    /**
     * Muestra una alerta informativa con un título y un mensaje.
     *
     * <p>
     * Se utiliza para notificar al usuario sobre errores o mensajes
     * informativos desde distintos hilos o controladores.</p>
     *
     * @param titulo el título de la ventana de alerta
     * @param mensaje el contenido del mensaje a mostrar
     */
    public void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setResizable(false);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    /**
     * Abre la ventana principal del usuario tras un inicio de sesión exitoso.
     *
     * <p>
     * Carga la vista {@code Main.fxml}, asigna el usuario al controlador
     * correspondiente y muestra la interfaz principal del usuario.</p>
     *
     * @param usuario el objeto {@code Usuario} autenticado que se pasa al
     * controlador principal
     */
    public void abrirVentanaPrincipal(Usuario usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Main.fxml"));
            Scene scene = new Scene(loader.load());

            MainController mainController = loader.getController();
            mainController.setUsuario(usuario, false);

            Stage nuevaVentana = new Stage();

            nuevaVentana.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));
            nuevaVentana.setTitle("Panel de Usuario - " + usuario.getEmail());
            nuevaVentana.setMinWidth(800);
            nuevaVentana.setMinHeight(700);

            nuevaVentana.setScene(scene);
            nuevaVentana.show();

            nuevaVentana.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana principal.");
        }
    }

    /**
     * Abre la ventana principal del administrador tras un inicio de sesión
     * exitoso.
     *
     * <p>
     * Carga la vista {@code MainAdmin.fxml}, asigna el administrador al
     * controlador correspondiente y muestra la interfaz principal de
     * administración.</p>
     *
     * @param admin el objeto {@code Admin} autenticado que se pasa al
     * controlador principal de administración
     */
    public void abrirVentanaAdmin(Admin admin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/MainAdmin.fxml"));
            Scene scene = new Scene(loader.load());

            MainAdminController adminController = loader.getController();
            adminController.setAdmin(admin);

            Stage nuevaVentana = new Stage();
            nuevaVentana.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));
            nuevaVentana.setMinWidth(800);
            nuevaVentana.setMinHeight(700);
            nuevaVentana.setTitle("Panel de Administración - " + admin.getEmail());

            nuevaVentana.setScene(scene);
            nuevaVentana.show();

            nuevaVentana.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de administrador.");
        }
    }

    /**
     * Alterna la visibilidad de la contraseña entre texto visible y campo
     * protegido.
     *
     * <p>
     * Permite al usuario visualizar u ocultar la contraseña escrita mediante el
     * uso del {@code CheckBox} de mostrar contraseña.</p>
     *
     */
    @FXML
    private void verPasswd() {
        if (chkPass.isSelected()) {
            passwordField.setVisible(false);
            pass.setVisible(true);
            pass.setText(passwordField.getText());
        } else {
            pass.setVisible(false);
            passwordField.setVisible(true);
            passwordField.setText(pass.getText());
        }
    }
    
    @FXML
private void irAExamen() {
    try {
        System.out.println("Intentando cargar vista del examen...");
        
        
        if (btnIrExamen == null) {
            System.err.println(" btnIrExamen es null");
            PopUps.notificar("Error", "Error interno: botón no inicializado");
            return;
        }
        
        
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Vista_Examen.fxml"));
        Parent root = loader.load();
        
        
        Stage stage = null;
        
        if (btnIrExamen.getScene() != null && btnIrExamen.getScene().getWindow() != null) {
            stage = (Stage) btnIrExamen.getScene().getWindow();
        } else {
            
            stage = (Stage) usuarioField.getScene().getWindow();
        }
        
        if (stage == null) {
            
            PopUps.notificar("Error", "No se pudo obtener la ventana actual");
            return;
        }
        
        // Cambiar la escena
        stage.setScene(new Scene(root));
        stage.setTitle("ExamenEB1_Marcos_Serrano");
        stage.centerOnScreen();
        
        System.out.println("Vista del examen cargada correctamente");
        
    } catch (Exception e) {
        e.printStackTrace();
        PopUps.notificar("Error", "No se pudo abrir la vista del examen: " + e.getMessage());
    }
}
}
