/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo;

/**
 * Clase que representa a un usuario del sistema.
 * <p>
 * Hereda de {@link Perfil} y añade un atributo adicional para indicar el
 * género del usuario.
 * </p>
 * 
 * Contiene la información personal básica necesaria para la autenticación
 * y gestión del perfil dentro del sistema.
 * 
 * @author juanm
 */
public class Usuario extends Perfil {

    private String genero;
    private String estado;
    
    /**
     * Constructor vacío de la clase {@code Usuario}.
     * <p>
     * Requerido por JavaFX y frameworks de persistencia.
     * </p>
     */
    public Usuario() {
        super();
    }
    
    /**
     * Constructor que inicializa todos los atributos de un usuario.
     *
     * @param id          identificador único del usuario
     * @param email       correo electrónico o nombre de usuario
     * @param contrasena  contraseña del usuario
     * @param nombre      nombre del usuario
     * @param apellido    apellido del usuario
     * @param telefono    número de teléfono del usuario
     * @param genero      género del usuario
     */
    public Usuario(int id, String email, String contrasena, String nombre, String apellido, String telefono, String genero) {
        super(id, email, contrasena, nombre, apellido, telefono);
        this.genero = genero;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }
    
    /**
     * Devuelve una representación en texto del objeto {@code Usuario},
     * incluyendo los datos heredados de {@link Perfil}.
     *
     * @return cadena con los datos del usuario
     */
    @Override
    public String toString() {
        return super.toString() + ", genero='" + genero + '\'' + '}';
    }
}
