package controlador;

import alerta.PopUps;
import dao.Dao;
import dao.DaoImplementsMySQL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import modelo.Usuario;
import util.HiloCrear;

/**
 * Controlador JavaFX para la vista de creación de usuarios.
 *
 * <p>
 * Gestiona los campos de entrada, la visibilidad de la contraseña y la lógica
 * de interacción con el objeto {@link Usuario} y la capa de datos
 * {@link Dao}.</p>
 *
 * @author juanm
 * @author alex
 */
public class CrearUsuarioController {

    private Dao dao = new DaoImplementsMySQL();
    private Usuario usuario;

    @FXML
    private TextField email, pass, nombre, apellido, telefono;

    @FXML
    private CheckBox chkPass;

    @FXML
    private ComboBox<String> genero;

    @FXML
    private PasswordField password;

    @FXML
    private Button btnCrear;


    @FXML
    private GridPane root;

    /**
     * Muestra u oculta la contraseña según el estado del checkbox.
     * <p>
     * desarrollado por: Alex<p>
     */
    @FXML
    private void verPasswd() {
        if (chkPass.isSelected()) {
            password.setVisible(false);
            pass.setVisible(true);
            pass.setText(password.getText());
        } else {
            pass.setVisible(false);
            password.setVisible(true);
            password.setText(pass.getText());
        }
    }

    public void mostrarAlerta(String titulo, String mensaje) {
        PopUps.notificar(titulo, mensaje);
    }

    public void habilitarBotonCrear() {
        btnCrear.setDisable(false);
    }

    public void cerrarVentana() {
        Stage stage = (Stage) btnCrear.getScene().getWindow();
        stage.close();
    }

    /**
     * Inicia el proceso de creación de un nuevo usuario en un hilo separado.
     *
     * <p>
     * Si los campos del formulario son válidos, se deshabilita el botón de
     * creación para evitar múltiples clics y se ejecuta un nuevo hilo con una
     * instancia de {@link HiloCrear}.</p>
     */
    @FXML
    private void crearcuenta() {
        if (camposValidos()) {
            // Deshabilitar el botón para evitar doble clic
            if (btnCrear != null) {
                btnCrear.setDisable(true);
            }
            HiloCrear hiloCrear = new HiloCrear(dao, this, usuario);
            Thread hilo = new Thread(hiloCrear);
            hilo.start();

        }
    }

    /**
     * Inicializa el controlador después de cargar el archivo FXML.
     *
     * <p>
     * Este método se ejecuta automáticamente por JavaFX y configura los
     * elementos iniciales de la interfaz, como el contenido del
     * {@code ComboBox}.</p>
     *
     */
    public void initialize() {
        inicializarComboBox();
    }

    /**
     * Inicializa el {@code ComboBox} de género con las opciones disponibles.
     *
     * <p>
     * Se limpia la selección actual y se agregan las opciones:
     * {@code "Masculino"}, {@code "Femenino"} y {@code "Otro"}.</p>
     *
     */
    public void inicializarComboBox() {
        genero.getSelectionModel().select(-1);
        genero.getItems().add("Masculino");
        genero.getItems().add("Femenino");
        genero.getItems().add("Otro");
    }

    /**
     * Valida los campos del formulario de creación de usuario.
     *
     * <p>
     * Comprueba que todos los campos obligatorios estén completos y sean
     * válidos: correo electrónico, nombre, apellido, teléfono, género y
     * contraseña.</p>
     *
     * <p>
     * Si existen errores, muestra una alerta con los mensajes correspondientes
     * y devuelve {@code false}. Si todos los datos son válidos, crea un nuevo
     * objeto {@link Usuario} con la información introducida y devuelve
     * {@code true}.</p>
     *
     * @return {@code true} si todos los campos son válidos; {@code false} en
     * caso contrario.
     */
    private boolean camposValidos() {
        StringBuilder errores = new StringBuilder();

        if (!emailValido()) {
            errores.append("-El campo de email es inválido o está vacío.\n");
        }
        if (apellido.getText().isEmpty()) {
            errores.append("-El campo de apellido está vacío.\n");
        }
        if (nombre.getText().isEmpty()) {
            errores.append("-El campo de nombre está vacío.\n");
        }
        if (!telefonoValido()) {
            errores.append("-El teléfono no es válido.\n");
        }
        if (genero.getValue() == null) {
            errores.append("-El campo de género no ha sido seleccionado.\n");
        }
        if (password.getText().isEmpty()) {
            errores.append("-El campo de contraseña está vacío.\n");
        }

        if (errores.length() > 0) {
            mostrarAlerta("Errores en la creación de la cuenta", errores.toString());
            return false;
        }

        usuario = new Usuario(
                0,
                email.getText(),
                password.getText(),
                nombre.getText(),
                apellido.getText(),
                telefono.getText(),
                genero.getValue().toString()
        );
        return true;
    }

    /**
     * Verifica si el campo de correo electrónico contiene un valor válido.
     *
     * <p>
     * Comprueba que el campo no esté vacío y que incluya el carácter
     * {@code '@'}.</p>
     *
     * @return {@code true} si el correo electrónico no está vacío y contiene {@code '@'};
     *         {@code false} en caso contrario.
     */
    private boolean emailValido() {
        return !email.getText().isEmpty() && email.getText().contains("@");
    }

    /**
     * Verifica si el campo de teléfono contiene un número válido.
     *
     * <p>
     * Comprueba que el campo no esté vacío y que contenga exactamente nueve
     * dígitos numéricos ({@code 0-9}).</p>
     *
     * @return {@code true} si el número de teléfono tiene exactamente nueve
     * dígitos; {@code false} en caso contrario.
     */
    private boolean telefonoValido() {
        return !telefono.getText().isEmpty() && telefono.getText().matches("\\d{9}");
    }

    

}
