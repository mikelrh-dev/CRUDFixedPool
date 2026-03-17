/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo;

/**
 * Clase abstracta que representa un perfil genérico dentro del sistema.
 * <p>
 * Sirve como clase base para {@link Usuario} y {@link Admin}, proporcionando
 * los atributos y métodos comunes a ambos tipos de perfiles.
 * </p>
 * 
 * Contiene información personal y de autenticación como:
 * <ul>
 *   <li>ID único</li>
 *   <li>Email y contraseña</li>
 *   <li>Nombre y apellido</li>
 *   <li>Teléfono de contacto</li>
 * </ul>
 * 
 * @author juanm
 */
public abstract class Perfil {

    protected int id;
    protected String email;
    protected String contrasena;
    protected String nombre;
    protected String apellido;
    protected String telefono;
    
    /**
     * Constructor vacío de la clase {@code Perfil}.
     * <p>
     * Requerido por JavaFX y frameworks de persistencia.
     * </p>
     */
    public Perfil() {
    }
    
    /**
     * Constructor con parámetros que inicializa todos los campos del perfil.
     *
     * @param id          identificador único del perfil
     * @param email       correo electrónico o nombre de usuario
     * @param contrasena  contraseña del perfil
     * @param nombre      nombre del usuario
     * @param apellido    apellido del usuario
     * @param telefono    número de teléfono de contacto
     */
    public Perfil(int id, String email, String contrasena, String nombre, String apellido, String telefono) {
        this.id = id;
        this.email = email;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
    }

    /// Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Devuelve el email del perfil como alias de {@link #getEmail()}.
     * <p>
     * Este método existe para compatibilidad con controladores o vistas que
     * utilicen el término "username".
     * </p>
     *
     * @return el correo electrónico del perfil
     */
    public String getUsername() {
        return email;
    }
    
    /**
     * Asigna un nuevo nombre de usuario (alias de {@link #setEmail(String)}).
     *
     * @param username nuevo nombre de usuario o email
     */
    public void setUsername(String username) {
        this.email = username;
    }
    
    /**
     * Devuelve una representación en texto del objeto {@code Perfil}.
     *
     * @return cadena con los datos principales del perfil
     */
    @Override
    public String toString() {
        return "Perfil{"
                + "id=" + id
                + ", email='" + email + '\''
                + ", nombre='" + nombre + '\''
                + ", apellido='" + apellido + '\''
                + ", telefono='" + telefono + '\''
                + "'contrasena ='" + contrasena + '\''
                + '}';
    }
}
