/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controlador;

import alerta.PopUps;
import dao.Dao;
import dao.DaoImplementsMySQL;
import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import modelo.Usuario;
import util.HiloModificar;

/**
 *
 * @author juanm
 */
public class ExamenController {

    @FXML
    private ComboBox<String> cmbUsuarios;

    @FXML
    private RadioButton rbMasculino;
    @FXML
    private RadioButton rbFemenino;
    @FXML
    private RadioButton rbOtro;
    @FXML
    private ToggleGroup tgGenero;

    @FXML
    private Button btnGuardar;

    private Dao dao = new DaoImplementsMySQL();
    private List<Usuario> listaUsuarios;
    private Usuario usuarioSeleccionado;

    @FXML
    public void initialize() {

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                Stage stage = (Stage) cmbUsuarios.getScene().getWindow();
                stage.setTitle("ExamenEB1_Marcos_Serrano");
            }
        });

        cargarUsuarios();

        cmbUsuarios.valueProperty().addListener(new javafx.beans.value.ChangeListener<String>() {
            @Override
            public void changed(javafx.beans.value.ObservableValue<? extends String> observable,
                    String oldValue,
                    String newValue) {
                if (newValue != null) {
                    seleccionarUsuarioPorNombre(newValue);
                }
            }
        });
    }

    private void cargarUsuarios() {
        try {

            listaUsuarios = dao.obtenerListaUsuarios();

            ObservableList<String> nombres = FXCollections.observableArrayList();
            for (Usuario user : listaUsuarios) {
                nombres.add(user.getNombre() + " " + user.getApellido());
            }

            cmbUsuarios.setItems(nombres);

        } catch (Exception e) {
            e.printStackTrace();
            PopUps.notificar("Error", "No se pudieron cargar los usuarios: " + e.getMessage());
        }
    }

    private void seleccionarUsuarioPorNombre(String nombreCompleto) {
        for (Usuario user : listaUsuarios) {
            String nombre = user.getNombre() + " " + user.getApellido();
            if (nombre.equals(nombreCompleto)) {
                usuarioSeleccionado = user;
                actualizarRadioButtons(user.getGenero());
                break;
            }
        }
    }

    private void actualizarRadioButtons(String genero) {
        if (genero == null) {
            return;
        }

        switch (genero.toLowerCase()) {
            case "masculino":
                rbMasculino.setSelected(true);
                break;
            case "femenino":
                rbFemenino.setSelected(true);
                break;
            case "otro":
                rbOtro.setSelected(true);
                break;
            default:
                tgGenero.selectToggle(null);
        }
    }

    @FXML
    private void handleGuardar() {
        if (usuarioSeleccionado == null) {
            PopUps.notificar("Error", "Debes seleccionar un usuario primero");
            return;
        }

        RadioButton seleccionado = (RadioButton) tgGenero.getSelectedToggle();
        if (seleccionado == null) {
            PopUps.notificar("Error", "Debes seleccionar un género");
            return;
        }

        usuarioSeleccionado.setGenero(seleccionado.getText());
        btnGuardar.setDisable(true);

        
        HiloModificar hiloModificar = new HiloModificar(dao, usuarioSeleccionado,this);
        Thread hilo = new Thread(hiloModificar);
        hilo.setDaemon(true);
        hilo.start();
    }


    public void onModificacionExitosa(Usuario usuario) {
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                PopUps.notificar("Éxito", "Usuario actualizado correctamente");
                btnGuardar.setDisable(false);
            }
        });
    }

    public void onModificacionFallida(Usuario usuario) {
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                PopUps.notificar("Error", "No se pudo actualizar el usuario");
                btnGuardar.setDisable(false);
            }
        });
    }

    public void onErrorModificacion(String mensaje) {
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                PopUps.notificar("Error", mensaje);
                btnGuardar.setDisable(false);
            }
        });
    }

    public void mostrarAlerta(String _Éxito, String usuario_modificado_correctamente) {
        PopUps.notificar("Usuario modificado", "El usuario ha sido modificado correctamente.");
    }
}
