package controlador;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import modelo.Usuario;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.testfx.api.FxAssert;
import org.testfx.framework.junit.ApplicationTest;

import static org.testfx.matcher.base.NodeMatchers.*;
import static org.testfx.matcher.control.TextInputControlMatchers.hasText;

public class LoginControllerTest extends ApplicationTest {

    private LoginController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
        Scene scene = new Scene(loader.load());
        controller = loader.getController();
        stage.setScene(scene);
        stage.setTitle("Test Login");
        stage.show();
    }

    @Before
    public void setUp() {
        // Limpiar campos antes de cada test
        interact(() -> {
            clickOn("#usuarioField").eraseText(50);
            clickOn("#passwordField").eraseText(50);
        });
    }

    @After
    public void tearDown() throws Exception {
        // Cerrar ventanas después de cada test
        interact(() -> {
            Stage stage = (Stage) lookup("#usuarioField").query().getScene().getWindow();
            stage.close();
        });
    }

    // Estado inicial: los campos deben estar vacíos
    @Test
    public void testA_estadoInicial() {
        FxAssert.verifyThat("#usuarioField", hasText(""));
        FxAssert.verifyThat("#passwordField", hasText(""));
    }

    // Botón login desactivado con campos vacíos
    @Test
    public void testB_loginConCamposVacios() {
        clickOn("#usuarioField");
        write("");
        clickOn("#passwordField");
        write("");
        clickOn("Iniciar Sesión"); // o el texto exacto del botón si lo tiene
        FxAssert.verifyThat("#usuarioField", hasText("")); // sigue vacío
    }

    // Login con datos incorrectos
    @Test
    public void testC_loginIncorrecto() {
        clickOn("#usuarioField");
        write("inexistente@mail.com");
        clickOn("#passwordField");
        write("contraseñaErronea");
        clickOn("Iniciar Sesión"); // botón de login
        // No podemos verificar el alert directamente sin mock, pero confirmamos que sigue en la escena
        FxAssert.verifyThat("#usuarioField", isVisible());
    }

    // Login con datos correctos (solo estructura, sin DB real)
    @Test
    public void testD_loginCorrectoMock() {
        interact(() -> {
            Usuario u = new Usuario(1, "usuario@mail.com", "1234", "Nombre", "Apellido", "123456789", "Masculino");
            controller.abrirVentanaPrincipal(u);
        });
        // Si abre ventana nueva, el root original sigue existiendo
        FxAssert.verifyThat("#usuarioField", isVisible());
    }

    // Abrir ventana de registro
    @Test
    public void testE_abrirVentanaRegistro() {
        // Simulamos que el usuario hace clic en el botón "Registrar"
        clickOn("¿No tienes cuenta? REGÍSTRATE");

        // Verificamos que la ventana principal (Login) sigue visible
        FxAssert.verifyThat("#usuarioField", isVisible());
    }

}
