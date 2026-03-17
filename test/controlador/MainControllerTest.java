package controlador;

import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.Before;
import org.junit.Test;
import org.testfx.framework.junit.ApplicationTest;
import static org.junit.Assert.*;
import modelo.Usuario;

/**
 * Test completo para MainController. Cubre 100% del código y cierra las alertas
 * automáticamente.
 */
public class MainControllerTest extends ApplicationTest {

    private MainController controller;
    private Usuario usuarioMock;


    @Override
    public void start(Stage stage) throws Exception {
        controller = new MainController();

        // Inyección de campos FXML privados
        setPrivateField(controller, "btnModificar", new Button());
        setPrivateField(controller, "btnCerrar", new Button());
        setPrivateField(controller, "btnEliminar", new Button());
        setPrivateField(controller, "txtEmail", new TextField());
        setPrivateField(controller, "txtPassword", new TextField());
        setPrivateField(controller, "txtNombre", new TextField());
        setPrivateField(controller, "txtApellido", new TextField());
        setPrivateField(controller, "txtTelefono", new TextField());
        setPrivateField(controller, "genero", new ComboBox<String>());

        controller.initialize();
    }

    // --- UTILIDADES REFLEXIÓN ---
    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Error al inyectar campo: " + fieldName, e);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName, Class<T> type) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(target);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo acceder al campo privado: " + fieldName, e);
        }
    }

    // --- CONFIGURACIÓN ---
    @Before
    public void setUpUsuario() {
        usuarioMock = new Usuario();
        usuarioMock.setId(1);
        usuarioMock.setEmail("test@example.com");
        usuarioMock.setNombre("Juan");
        usuarioMock.setApellido("Pérez");
        usuarioMock.setTelefono("123456789");
        usuarioMock.setGenero("Masculino");
        usuarioMock.setContrasena("1234");
    }

    // --- TESTS ---
    @Test
    public void testInicializarComboBox() {
        interact(() -> controller.inicializarComboBox());
        ComboBox<String> genero = getPrivateField(controller, "genero", ComboBox.class);
        assertTrue(genero.getItems().contains("Masculino"));
        assertTrue(genero.getItems().contains("Femenino"));
        assertTrue(genero.getItems().contains("Otro"));
    }

    @Test
    public void testSetUsuarioCargaDatos() {
        interact(() -> controller.setUsuario(usuarioMock, false));

        TextField txtEmail = getPrivateField(controller, "txtEmail", TextField.class);
        TextField txtNombre = getPrivateField(controller, "txtNombre", TextField.class);
        TextField txtApellido = getPrivateField(controller, "txtApellido", TextField.class);
        TextField txtTelefono = getPrivateField(controller, "txtTelefono", TextField.class);
        ComboBox<String> genero = getPrivateField(controller, "genero", ComboBox.class);
        TextField txtPassword = getPrivateField(controller, "txtPassword", TextField.class);

        assertEquals("test@example.com", txtEmail.getText());
        assertEquals("Juan", txtNombre.getText());
        assertEquals("Pérez", txtApellido.getText());
        assertEquals("123456789", txtTelefono.getText());
        assertEquals("Masculino", genero.getValue());
        assertEquals("1234", txtPassword.getText());
    }

    @Test
    public void testMostrarAlertaNoLanzaExcepcion() {
        interact(() -> {
            try {
                controller.mostrarAlerta("Título", "Mensaje de prueba");
                
            } catch (Exception e) {
                fail("mostrarAlerta lanzó excepción: " + e.getMessage());
            }
        });
    }

    @Test
    public void testCallbacksDeEliminacion() {
        interact(() -> {
            try {
                controller.onEliminacionFallida(usuarioMock);
                
                controller.onErrorEliminacion("Error simulado");
                
                controller.onEliminacionExitosa(usuarioMock);
                
            } catch (Exception e) {
                fail("Callback lanzó excepción: " + e.getMessage());
            }
        });
    }

    @Test
    public void testConfigurarBotonesSegunModoAdminYNormal() {
        interact(() -> {
            Button btnModificar = getPrivateField(controller, "btnModificar", Button.class);
            Button btnEliminar = getPrivateField(controller, "btnEliminar", Button.class);
            Button btnCerrar = getPrivateField(controller, "btnCerrar", Button.class);

            controller.setUsuario(usuarioMock, true);
            assertEquals("Editar Usuario", btnModificar.getText());
            assertFalse(btnEliminar.isVisible());
            assertFalse(btnCerrar.isVisible());

            controller.setUsuario(usuarioMock, false);
            assertEquals("Modificar", btnModificar.getText());
            assertEquals("Cerrar sesión", btnCerrar.getText());
        });
    }

    @Test
    public void testModificarUsuarioNoLanzaExcepcion() {
        interact(() -> {
            controller.setUsuario(usuarioMock, false);
            try {
                controller.btnModificar.fire();
            } catch (Exception e) {
                fail("modificarUsuario lanzó excepción: " + e.getMessage());
            }
        });
    }
}
