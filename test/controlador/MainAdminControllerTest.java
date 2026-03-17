package controlador;

import com.sun.javafx.stage.StageHelper;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import modelo.Admin;
import modelo.Usuario;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit.ApplicationTest;

public class MainAdminControllerTest extends ApplicationTest {

    private MainAdminController controller;
    private Admin adminMock;
    private Usuario usuarioMock;

    @Override
    public void start(Stage stage) {
        controller = new MainAdminController();

        // Inicializamos todos los campos privados por reflexión
        setPrivateField(controller, "tablaUsuarios", new TableView<Usuario>());
        setPrivateField(controller, "colEmail", new TableColumn<Usuario, String>("Email"));
        setPrivateField(controller, "colNombre", new TableColumn<Usuario, String>("Nombre"));
        setPrivateField(controller, "colApellido", new TableColumn<Usuario, String>("Apellido"));
        setPrivateField(controller, "colTelefono", new TableColumn<Usuario, String>("Teléfono"));
        setPrivateField(controller, "colGenero", new TableColumn<Usuario, String>("Género"));

        setPrivateField(controller, "btnEliminar", new Button("Eliminar"));
        setPrivateField(controller, "btnCerrar", new Button("Cerrar"));
        setPrivateField(controller, "btnModificar", new Button("Modificar"));

        // Crear una escena mínima
        StackPane root = new StackPane((Button) getPrivateField(controller, "btnCerrar", Button.class));
        stage.setScene(new Scene(root, 400, 300));
        stage.show();

        // Simular objetos de prueba
        adminMock = new Admin(1, "admin@mail.com", "1234", "Juan", "Gómez", "123456", 1000);
        usuarioMock = new Usuario(1, "user@mail.com", "1234", "Carlos", "Pérez", "55555", "Masculino");
    }

    // --- Utilidades de reflexión ---
    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar el campo: " + fieldName, e);
        }
    }

    private <T> T getPrivateField(Object target, String fieldName, Class<T> type) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return type.cast(field.get(target));
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener el campo: " + fieldName, e);
        }
    }

    // ---  TESTS ---
    @Test
    public void testA_initialize_configuraColumnas() {
        interact(() -> controller.initialize());

        TableColumn<Usuario, ?> colEmail = getPrivateField(controller, "colEmail", TableColumn.class);
        TableColumn<Usuario, ?> colNombre = getPrivateField(controller, "colNombre", TableColumn.class);

        assertNotNull(colEmail);
        assertNotNull(colNombre);
        assertEquals("Email", colEmail.getText());
        assertEquals("Nombre", colNombre.getText());
    }

    @Test
    public void testB_setAdmin_asignaAdminYEventos() {
        interact(() -> controller.setAdmin(adminMock));

        assertNotNull(getPrivateField(controller, "btnEliminar", Button.class).getOnAction());
        assertNotNull(getPrivateField(controller, "btnCerrar", Button.class).getOnAction());
        assertNotNull(getPrivateField(controller, "btnModificar", Button.class).getOnAction());
    }

    @Test
    public void testC_actualizarTablaUsuarios() {
        TableView<Usuario> tabla = getPrivateField(controller, "tablaUsuarios", TableView.class);
        List<Usuario> lista = new ArrayList<>();
        lista.add(usuarioMock);

        interact(() -> controller.actualizarTablaUsuarios(lista));

        assertEquals(1, tabla.getItems().size());
        assertEquals("user@mail.com", tabla.getItems().get(0).getEmail());
    }

    @Test
    public void testD_mostrarErrorCarga_noLanzaExcepcion() {
        interact(() -> controller.mostrarErrorCarga("Error simulado"));
    }

    @Test
    public void testE_onEliminacionExitosa_remueveUsuario() throws Exception {
        Usuario user = new Usuario();
        user.setEmail("test@example.com");
        user.setNombre("Juan");
        user.setApellido("Pérez");
        user.setContrasena("1234");
        user.setTelefono("123456789");
        user.setGenero("Masculino");

        Field listaField = MainAdminController.class.getDeclaredField("listaUsuarios");
        listaField.setAccessible(true);
        ObservableList<Usuario> lista = (ObservableList<Usuario>) listaField.get(controller);
        lista.add(user);

        interact(() -> controller.onEliminacionExitosa(user));

        assertFalse("El usuario debería haberse eliminado de la lista", lista.contains(user));
    }

    @Test
    public void testF_onEliminacionFallida_y_onErrorEliminacion_noLanzanError() {
        interact(() -> {
            controller.onEliminacionFallida(usuarioMock);
            controller.onErrorEliminacion("Error de prueba");
        });
    }

    @Test
    public void testG_refrescarUsuarios_noLanzaError() {
        interact(() -> controller.actualizarTablaUsuarios(new ArrayList<>()));
    }

    @Test
    public void testCerrarSesion_noLanzaExcepcion() throws Exception {
        Method cerrarSesion = MainAdminController.class.getDeclaredMethod("cerrarSesion");
        cerrarSesion.setAccessible(true);

        interact(() -> {
            try {
                cerrarSesion.invoke(controller);
            } catch (Exception e) {
                fail("cerrarSesion lanzó excepción: " + e.getMessage());
            }
        });
    }
}
