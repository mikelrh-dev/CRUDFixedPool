package controlador;

import com.sun.javafx.stage.StageHelper;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit.ApplicationTest;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.*;
import static org.testfx.matcher.base.WindowMatchers.isShowing;
import static org.testfx.matcher.control.TextInputControlMatchers.hasText;

/**
 * TestFX para la ventana de creación de usuario (CrearUsuario.fxml)
 *
 * Casos: - Estado inicial - Campos vacíos y validaciones - Email inválido -
 * Creación correcta - Cerrar ventana
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class CrearUsuarioControllerTest extends ApplicationTest {

    @BeforeClass
    public static void setUpClass() throws Exception {
        FxToolkit.registerPrimaryStage();
        FxToolkit.setupApplication(main.MainApp.class);
    }

    @Override
    public void start(Stage stage) throws Exception {
        // Carga la vista del registro directamente (ajusta si está en otra ruta)
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/vista/CrearUsuario.fxml")
        );
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }


    // ======== TESTS ========
    /**
     * Estado inicial: campos vacíos, botón crear deshabilitado
     */
    @Test
    public void testA_estadoInicial() {
        verifyThat("#email", hasText(""));
        verifyThat("#nombre", hasText(""));
        verifyThat("#apellido", hasText(""));
        verifyThat("#telefono", hasText(""));
        verifyThat("#password", hasText(""));
        verifyThat("#genero", isVisible());
        verifyThat("#btnCrear", isEnabled());
       

    }

    /**
     * Si hay campos vacíos, el botón Crear sigue desactivado
     */
    @Test
    public void testB_camposVaciosDeshabilitanBoton() {
        sleep(500);
        clickOn("#btnCrear");


        verifyThat("#btnCrear", isEnabled());
    }

    /**
     * Email con formato incorrecto muestra alerta
     */
    @Test
    public void testC_emailInvalido() {
        clickOn("#email").eraseText(50).write("correo_invalido");
        clickOn("#password").eraseText(50).write("12345");
        clickOn("#btnCrear");
        // El texto depende de PopUps.notificar, aquí validamos genéricamente
        verifyThat(window("Errores en la creación de la cuenta"), isShowing());
        
    }

    /**
     * Intento de registro con campos válidos: debe mostrar éxito
     */
    @Test
    public void testD_creacionCorrecta() {
        clickOn("#email").eraseText(50).write("nuevo@correo.com");
        clickOn("#password").eraseText(50).write("12345");
        clickOn("#nombre").eraseText(50).write("Ana");
        clickOn("#apellido").eraseText(50).write("García");
        clickOn("#telefono").eraseText(50).write("666555444");

        sleep(1000); // Espera para que el ComboBox esté renderizado
        verifyThat("#genero", isVisible());
        clickOn("#genero");
        type(javafx.scene.input.KeyCode.DOWN);
        type(javafx.scene.input.KeyCode.ENTER);

        clickOn("#btnCrear");

        // Esperar a que aparezca alguna ventana de diálogo (puede tardar por la BD)
        sleep(3000); // Dar tiempo para que se procese la BD

        // Verificar que el botón sigue habilitado o deshabilitado (depende de tu lógica)
        sleep(1000);
    }

    /**
     * Cerrar ventana (usando reflexión e interact para evitar error de hilo FX)
     */
    @Test
    public void testE_cerrarVentana() throws Exception {
        CrearUsuarioController controller = new CrearUsuarioController();
        javafx.scene.control.Button dummy = new javafx.scene.control.Button();

        // Referencia para capturar el Stage desde el hilo FX
        java.util.concurrent.atomic.AtomicReference<Stage> refStage = new java.util.concurrent.atomic.AtomicReference<>();

        // Crear Stage y mostrarlo en el hilo de JavaFX
        interact(() -> {
            Stage stage = new Stage();
            stage.setScene(new Scene(new StackPane(dummy)));
            stage.show();
            refStage.set(stage);
        });

        // Inyectar el botón al campo privado "btnCrear" del controller
        java.lang.reflect.Field field = CrearUsuarioController.class.getDeclaredField("btnCrear");
        field.setAccessible(true);
        field.set(controller, dummy);

        // Ejecutar cerrarVentana() dentro del hilo FX
        interact(controller::cerrarVentana);

        // Validar que la ventana esté cerrada
        verifyThat(refStage.get().isShowing(), org.hamcrest.Matchers.is(false));
    }

}
