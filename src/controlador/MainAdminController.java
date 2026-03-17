package controlador;

import dao.Dao;
import dao.DaoImplementsMySQL;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.Admin;
import modelo.Usuario;
import alerta.PopUps;
import java.io.IOException;

import java.util.List;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import util.EliminacionCallback;
import util.HiloCargarUsuarios;
import util.HiloEliminar;

/**
 * Controlador JavaFX para la interfaz principal del administrador.
 *
 * <p>
 * Gestiona la visualización y administración de usuarios dentro del panel de
 * administración. Permite al administrador visualizar la lista de usuarios,
 * modificar o eliminar registros, y cerrar sesión.</p>
 *
 * <p>
 * Implementa la interfaz {@code EliminacionCallback} para manejar la
 * confirmación y actualización de la interfaz tras operaciones de
 * eliminación.</p>
 *
 * @author juanm
 * @author ander
 */
public class MainAdminController implements EliminacionCallback {

    private Admin admin;
    private Dao dao = new DaoImplementsMySQL();

    @FXML
    private TableView<Usuario> tablaUsuarios;
    @FXML
    private TableColumn<Usuario, String> colEmail;
    @FXML
    private TableColumn<Usuario, String> colNombre;
    @FXML
    private TableColumn<Usuario, String> colApellido;
    @FXML
    private TableColumn<Usuario, String> colTelefono;
    @FXML
    private TableColumn<Usuario, String> colGenero;

    @FXML
    private Button btnEliminar, btnCerrar, btnModificar;

    private ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();
    @FXML
    private GridPane root;

    /**
     * Establece el administrador actual y configura los eventos de la interfaz.
     *
     * <p>
     * Asigna el objeto {@code Admin} logueado, carga la lista de usuarios y
     * define las acciones de los botones principales del panel de
     * administración.</p>
     *
     * <p>
     * Desarrollado por: juanm y Ander</p>
     *
     * @param admin el objeto {@code Admin} autenticado que ha iniciado sesión
     */
    public void setAdmin(Admin admin) {
        this.admin = admin;
        System.out.println("Admin logueado: " + admin.getNombre());
        cargarUsuarios();

        btnEliminar.setOnAction(e -> eliminarUsuario());
        btnCerrar.setOnAction(e -> cerrarSesion());
        btnModificar.setOnAction(e -> modificarUsuario());
    }

    /**
     * Inicializa los componentes de la tabla de usuarios.
     *
     * <p>
     * Asocia las columnas del {@code TableView} con las propiedades de la clase
     * {@code Usuario} y configura las columnas visibles en la tabla.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     */
    public void initialize() {
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
    }

    /**
     * Carga los usuarios desde la base de datos en un hilo separado.
     *
     * <p>
     * Ejecuta el {@code HiloCargarUsuarios} en segundo plano para evitar
     * bloquear la interfaz gráfica mientras se obtienen los datos.</p>
     *
     * <p>
     * Desarrollado por: juanm y Ander</p>
     */
    private void cargarUsuarios() {
        Thread hilo = new Thread(new HiloCargarUsuarios(dao, this));
        hilo.setDaemon(true);
        hilo.start();
    }

    /**
     * Actualiza el contenido de la tabla de usuarios con los datos cargados.
     *
     * <p>
     * Recibe una lista de usuarios desde un hilo o proceso externo y refresca
     * el {@code TableView} con la información actualizada.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     *
     * @param usuarios lista de objetos {@code Usuario} a mostrar en la tabla
     */
    public void actualizarTablaUsuarios(List<Usuario> usuarios) {
        listaUsuarios.setAll(usuarios);
        tablaUsuarios.setItems(listaUsuarios);
    }

    /**
     * Muestra un mensaje de error si ocurre un problema al cargar los usuarios.
     *
     * <p>
     * Utiliza la clase {@code PopUps} para mostrar una notificación informativa
     * con el mensaje de error recibido.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     *
     * @param mensaje texto descriptivo del error ocurrido
     */
    public void mostrarErrorCarga(String mensaje) {
        PopUps.notificar("Error al cargar usuarios", mensaje);
    }

    /**
     * Gestiona el proceso completo de eliminación de un usuario.
     *
     * <p>
     * Solicita confirmaciones de seguridad al administrador antes de proceder
     * con la eliminación definitiva, y ejecuta un hilo {@code HiloEliminar}
     * para realizar la operación en segundo plano.</p>
     *
     * <p>
     * Desarrollado por: juanm y Ander</p>
     */
    private void eliminarUsuario() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            PopUps.notificar("Selecciona un usuario", "Por favor, selecciona un usuario para eliminar.");
            return;
        }

        // Confirmaciones previas (todo esto sigue en el hilo de la UI)
        if (!PopUps.confirmarSiNo("Confirmar eliminación",
                "¿Estás seguro de que quieres eliminar al usuario " + seleccionado.getNombre() + "?")) {
            return;
        }

        TextInputDialog dialogPassword = new TextInputDialog();
        dialogPassword.setTitle("Verificar identidad del Administrador");
        dialogPassword.setHeaderText("Por seguridad, confirma tu contraseña de administrador:");
        dialogPassword.setContentText("Contraseña:");
        dialogPassword.getEditor().setPromptText("Ingresa tu contraseña");

        Optional<String> passwordIngresada = dialogPassword.showAndWait();

        if (!passwordIngresada.isPresent()) {
            PopUps.notificar("Cancelado", "Operación cancelada.");
            return;
        }

        if (!passwordIngresada.get().equals(admin.getContrasena())) {
            PopUps.notificar("Error", "Contraseña incorrecta. Operación cancelada por seguridad.");
            return;
        }

        if (!PopUps.confirmarEscribiendo("Confirmación final",
                "Esta acción eliminará permanentemente al usuario " + seleccionado.getNombre())) {
            return;
        }

        // Aquí lanzamos el hilo de eliminación
        HiloEliminar eliminar = new HiloEliminar(dao, seleccionado, this);
        Thread hilo = new Thread(eliminar);
        hilo.setDaemon(true);
        hilo.start();
    }

    /**
     * Callback ejecutado cuando la eliminación de un usuario fue exitosa.
     *
     * <p>
     * Elimina al usuario de la lista visible y muestra una notificación de
     * éxito.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     *
     * @param usuario el objeto {@code Usuario} que fue eliminado
     */
    @Override
    public void onEliminacionExitosa(Usuario usuario) {
        listaUsuarios.remove(usuario);
        PopUps.notificar("Usuario eliminado", "El usuario ha sido eliminado correctamente.");
    }

    /**
     * Callback ejecutado cuando la eliminación de un usuario falla.
     *
     * <p>
     * Muestra una notificación informando que el proceso de eliminación no se
     * completó.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     *
     * @param usuario el objeto {@code Usuario} que no se pudo eliminar
     */
    @Override
    public void onEliminacionFallida(Usuario usuario) {
        PopUps.notificar("Error", "No se pudo eliminar al usuario " + usuario.getNombre());
    }

    /**
     * Callback ejecutado cuando ocurre un error de conexión durante la
     * eliminación.
     *
     * <p>
     * Notifica al administrador sobre el problema ocurrido en la operación.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     *
     * @param mensaje descripción del error ocurrido
     */
    @Override
    public void onErrorEliminacion(String mensaje) {
        PopUps.notificar("Error de conexión", "Ocurrió un problema al eliminar el usuario:\n" + mensaje);
    }

    /**
     * Cierra la sesión actual del administrador y vuelve a la ventana de login.
     *
     * <p>
     * Solicita confirmación al usuario antes de cerrar la sesión y carga la
     * vista {@code Login.fxml} si se confirma la acción.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     */
    private void cerrarSesion() {
        boolean confirmar = PopUps.confirmarSiNo("Cerrar sesión", "¿Seguro que quieres cerrar sesión?");
        if (confirmar) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
                Scene scene = new Scene(loader.load());

                Stage stage = (Stage) btnCerrar.getScene().getWindow(); // obtienes la ventana actual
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
     * Abre una ventana para modificar los datos del usuario seleccionado.
     *
     * <p>
     * Carga la vista {@code Main.fxml}, pasa el usuario seleccionado al
     * controlador y, al finalizar, actualiza la tabla de usuarios.</p>
     *
     * <p>
     * Desarrollado por: Ander</p>
     */
    private void modificarUsuario() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            PopUps.notificar("Selecciona un usuario", "Por favor, selecciona un usuario para modificar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Main.fxml"));
            Scene scene = new Scene(loader.load());

            MainController controller = loader.getController();
            controller.setUsuario(seleccionado, true); // Pasa el usuario seleccionado

            Stage stage = new Stage();
            // ⭐ AGREGAR ICONO ⭐
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/vista/iconoCorsu.png")));
            stage.setTitle("Modificar Usuario");
            stage.setMinWidth(800);
            stage.setMinHeight(700);

            stage.setScene(scene);
            stage.showAndWait(); // Espera hasta cerrar la ventana

            stage.centerOnScreen();

            // Recarga la tabla después de modificar
            cargarUsuarios();

        } catch (Exception e) {
            e.printStackTrace();
            PopUps.notificar("Error", "No se pudo abrir el formulario de modificación.");
        }
    }

}
