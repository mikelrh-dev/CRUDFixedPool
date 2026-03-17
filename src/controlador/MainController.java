package controlador;

import alerta.PopUps;
import dao.Dao;
import dao.DaoImplementsMySQL;
import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Usuario;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import util.EliminacionCallback;
import util.HiloEliminar;
import util.HiloModificar;

/**
 * Controlador JavaFX para la interfaz principal del usuario.
 * <p>
 * Gestiona la visualización del perfil de usuario modificar o eliminar
 * registros, y cerrar sesión.</p>
 *
 * <p>
 * Implementa la interfaz {@code EliminacionCallback} para manejar la
 * confirmación y actualización de la interfaz tras operaciones de
 * eliminación.</p>
 *
 * @author juanm
 * @author aengeru
 */
public class MainController implements EliminacionCallback {

    @FXML
    Button btnModificar;
    @FXML
    private Button btnCerrar;
    @FXML
    private Button btnEliminar;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtPassword;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellido;
    @FXML
    private TextField txtTelefono;
    @FXML
    private ComboBox<String> genero;
    @FXML
    private GridPane root;

    /**
     * Inicializa los componentes de la interfaz.
     *
     * <p>
     * Este método se ejecuta automáticamente al cargar la vista FXML y se
     * encarga de inicializar el contenido del {@code ComboBox} de género.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     */
    public void initialize() {
        inicializarComboBox();
    }

    private boolean esAdmin = false;
    private Usuario usuario;
    private Dao dao = new DaoImplementsMySQL();

    /**
     * Inicializa el {@code ComboBox} de género con las opciones disponibles.
     *
     * <p>
     * Agrega las opciones "Masculino", "Femenino" y "Otro" al selector de
     * género.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     */
    public void inicializarComboBox() {
        genero.getSelectionModel().select(-1);
        genero.getItems().add("Masculino");
        genero.getItems().add("Femenino");
        genero.getItems().add("Otro");
    }

    /**
     * Establece el usuario actual y configura el modo de visualización.
     *
     * <p>
     * Recibe un objeto {@code Usuario} y un indicador que determina si el
     * formulario se está abriendo desde el panel de administración o por un
     * usuario común.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     *
     * @param usuario el objeto {@code Usuario} cuyos datos serán mostrados y
     * modificados
     * @param esAdminView {@code true} si el formulario fue abierto por un
     * administrador, {@code false} si es un usuario común
     */
    public void setUsuario(Usuario usuario, boolean esAdminView) {
        this.usuario = usuario;
        this.esAdmin = esAdminView;

        // Cargar datos
        txtEmail.setText(usuario.getEmail());
        txtNombre.setText(usuario.getNombre());
        txtApellido.setText(usuario.getApellido());
        txtTelefono.setText(usuario.getTelefono());
        genero.setValue(usuario.getGenero());
        txtPassword.setText(usuario.getContrasena());

        configurarBotonesSegunModo();
    }

    /**
     * Configura el texto y la visibilidad de los botones según el modo actual.
     *
     * <p>
     * Si el formulario se abre en modo administrador, se ocultan los botones de
     * eliminación y cierre de sesión. En caso contrario, se ajustan las
     * etiquetas para un uso estándar del usuario.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     */
    private void configurarBotonesSegunModo() {
        if (esAdmin) {
            btnModificar.setText("Editar Usuario");
            btnEliminar.setVisible(false);
            btnEliminar.setManaged(false);
            btnCerrar.setVisible(false);
            btnCerrar.setManaged(false);
        } else {
            btnModificar.setText("Modificar");
            btnCerrar.setText("Cerrar sesión");
        }

        // Configurar acciones
        btnModificar.setOnAction(e -> modificarUsuario(usuario));
        btnCerrar.setOnAction(e -> cerrarSesion());
        btnEliminar.setOnAction(e -> eliminarUsuario());

    }

    /**
     * Inicia el proceso de modificación de los datos de un usuario.
     *
     * <p>
     * Actualiza los valores del objeto {@code Usuario} con los datos
     * introducidos en los campos del formulario y ejecuta un hilo
     * {@code HiloModificar} para realizar la operación en segundo plano.</p>
     *
     * <p>
     * Desarrollado por: juanm y aingeru</p>
     *
     * @param usuModificar el objeto {@code Usuario} a modificar
     */
    private void modificarUsuario(Usuario usuModificar) {
        usuModificar.setEmail(txtEmail.getText());
        usuModificar.setNombre(txtNombre.getText());
        usuModificar.setApellido(txtApellido.getText());
        usuModificar.setTelefono(txtTelefono.getText());
        usuModificar.setGenero(genero.getValue());
        usuModificar.setContrasena(txtPassword.getText());

        HiloModificar hiloModificar = new HiloModificar(dao, usuModificar, this);
        Thread hilo = new Thread(hiloModificar);
        hilo.setDaemon(true);
        hilo.start();

        if (esAdmin) {
            cerrarSesionForzadamenteAdmin();
        }

    }

    /**
     * Cierra la sesión del usuario actual y vuelve a la ventana de login.
     *
     * <p>
     * Solicita confirmación al usuario antes de cerrar sesión y, si se acepta,
     * carga la vista {@code Login.fxml} para reiniciar la aplicación.</p>
     *
     * <p>
     * Desarrollado por: aingeru </p>
     */
    private void cerrarSesion() {
        boolean confirmar = PopUps.confirmarSiNo("Cerrar sesión", "¿Seguro que quieres cerrar sesión?");
        if (confirmar) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
                Scene scene = new Scene(loader.load());

                Stage stage = (Stage) btnCerrar.getScene().getWindow(); // obtienes la ventana actual
                // ⭐ AGREGAR ICONO ⭐
                stage.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));
                stage.setTitle("Login");
                stage.setMinWidth(500);
                stage.setMinHeight(300);

                stage.setScene(scene);
                stage.show();

                stage.centerOnScreen();

            } catch (IOException e) {
                PopUps.notificar("Error", "No se pudo volver al login.");
            }
        }
    }

    /**
     * Gestiona todo el proceso de eliminación de la cuenta del usuario.
     *
     * <p>
     * Incluye confirmaciones de seguridad, verificación de contraseña y una
     * confirmación final escrita antes de ejecutar el hilo {@code HiloEliminar}
     * que borra definitivamente al usuario de la base de datos.</p>
     *
     * <p>
     * Desarrollado por: juanm y aingeru</p>
     */
    private void eliminarUsuario() {
        try {
            // Confirmación inicial
            Alert alertConfirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            alertConfirmacion.setTitle("Confirmar eliminación");
            alertConfirmacion.setHeaderText("¿Estás seguro de que quieres eliminar tu cuenta?");
            alertConfirmacion.setContentText("Esta acción no se puede deshacer.");
            Optional<ButtonType> respuesta = alertConfirmacion.showAndWait();

            if (!respuesta.isPresent() || respuesta.get() != ButtonType.OK) {
                PopUps.notificar("Cancelado", "Operación cancelada.");
                return;
            }

            // Verificar contraseña
            TextInputDialog dialogPassword = new TextInputDialog();
            dialogPassword.setTitle("Verificar identidad");
            dialogPassword.setHeaderText("Por seguridad, confirma tu contraseña:");
            dialogPassword.setContentText("Contraseña:");
            Optional<String> passwordIngresada = dialogPassword.showAndWait();

            if (!passwordIngresada.isPresent()
                    || !passwordIngresada.get().equals(usuario.getContrasena())) {
                PopUps.notificar("Error", "Contraseña incorrecta. Operación cancelada.");
                return;
            }

            //  Confirmación final escribiendo "ELIMINAR"
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Confirmación final");
            dialog.setHeaderText("¡ÚLTIMA ADVERTENCIA!");
            dialog.setContentText("Escribe 'ELIMINAR' para borrar tu cuenta permanentemente:");
            Optional<String> resultado = dialog.showAndWait();

            if (!resultado.isPresent() || !resultado.get().equalsIgnoreCase("ELIMINAR")) {
                PopUps.notificar("Cancelado", "No se eliminó el usuario.");
                return;
            }

            // Lanzar el hilo de eliminación
            if (btnEliminar != null) {
                btnEliminar.setDisable(true); // 🔒 evita doble clic
            }
            HiloEliminar eliminar = new HiloEliminar(dao, usuario, this);
            Thread hilo = new Thread(eliminar);
            hilo.setDaemon(true);
            hilo.start();

        } catch (Exception ex) {
            ex.printStackTrace();
            PopUps.notificar("Error", "Ocurrió un problema al iniciar la eliminación.");
        }
    }

    /**
     * Callback ejecutado cuando la eliminación del usuario se completa con
     * éxito.
     *
     * <p>
     * Muestra una notificación de confirmación y cierra la sesión del usuario
     * eliminado.</p>
     *
     * <p>
     * Desarrollado por: juanm y aingeru</p>
     *
     * @param usuario el objeto {@code Usuario} que fue eliminado correctamente
     */
    @Override
    public void onEliminacionExitosa(Usuario usuario) {
        PopUps.notificar("Eliminado", "Tu cuenta ha sido eliminada correctamente.");
        cerrarSesionForzadamente();
    }

    /**
     * Callback ejecutado cuando la eliminación del usuario falla.
     *
     * <p>
     * Muestra una notificación de error y vuelve a habilitar el botón de
     * eliminación en caso de que haya sido desactivado.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     *
     * @param usuario el objeto {@code Usuario} que no se pudo eliminar
     */
    @Override
    public void onEliminacionFallida(Usuario usuario) {
        PopUps.notificar("Error", "No se pudo eliminar tu cuenta.");
        if (btnEliminar != null) {
            btnEliminar.setDisable(false);
        }
    }

    /**
     * Callback ejecutado cuando ocurre un error inesperado durante la
     * eliminación.
     *
     * <p>
     * Notifica al usuario del problema ocurrido y restaura la interfaz si es
     * necesario.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     *
     * @param mensaje texto descriptivo del error ocurrido
     */
    @Override
    public void onErrorEliminacion(String mensaje) {
        PopUps.notificar("Error", "Ocurrió un problema al eliminar la cuenta:\n" + mensaje);
        if (btnEliminar != null) {
            btnEliminar.setDisable(false);
        }
    }

    /**
     * Cierra la sesión del usuario de manera forzada y recarga la vista de
     * login.
     *
     * <p>
     * Este método se utiliza cuando la eliminación o modificación requiere
     * finalizar la sesión actual inmediatamente.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     */
    private void cerrarSesionForzadamente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) btnCerrar.getScene().getWindow();
            //  AGREGAR ICONO 
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));

            stage.setTitle("Login");
            stage.setMinWidth(500);
            stage.setMinHeight(300);

            stage.setScene(scene);
            stage.show();

            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            PopUps.notificar("Error", "No se pudo cerrar la sesión correctamente.");
        }

    }

    /**
     * Cierra la ventana actual del administrador sin recargar vistas.
     *
     * <p>
     * Se usa cuando un administrador edita un usuario y necesita cerrar la
     * ventana emergente al finalizar el proceso.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     */
    public void cerrarSesionForzadamenteAdmin() {
        try {
            Stage stage = (Stage) btnCerrar.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
            PopUps.notificar("Error", "No se pudo cerrar la sesión correctamente.");
        }

    }

    /**
     * Muestra una alerta informativa simple con un título y mensaje.
     *
     * <p>
     * Utiliza el componente {@code Alert} de JavaFX para mostrar mensajes de
     * información.</p>
     *
     * <p>
     * Desarrollado por: aingeru</p>
     *
     * @param titulo el título de la alerta
     * @param mensaje el contenido del mensaje a mostrar
     */
    public void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
