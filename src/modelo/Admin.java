/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo;

/**
 * Clase que representa a un administrador dentro del sistema.
 * <p>
 * Extiende de {@link Perfil} e incluye un atributo adicional que indica la
 * cantidad disponible en la cuenta corriente del administrador.
 * </p>
 *
 * @author juanm
 */
public class Admin extends Perfil {

    private double cuentaCorriente;
    
    /**
     * Constructor vacío de la clase {@code Admin}.
     * <p>
     * Invoca al constructor por defecto de la clase {@link Perfil}.
     * </p>
     */
    public Admin() {
        super();
    }
    
    /**
     * Constructor con parámetros para crear un objeto {@code Admin}.
     *
     * @param id              identificador único del administrador
     * @param email           correo electrónico del administrador
     * @param contrasena      contraseña de acceso
     * @param nombre          nombre del administrador
     * @param apellido        apellido del administrador
     * @param telefono        número de teléfono del administrador
     * @param cuentaCorriente saldo de la cuenta corriente del administrador
     */
    public Admin(int id, String email, String contrasena, String nombre, String apellido, String telefono, double cuentaCorriente) {
        super(id, email, contrasena, nombre, apellido, telefono);
        this.cuentaCorriente = cuentaCorriente;
    }
    
    /**
     * Obtiene el saldo actual de la cuenta corriente del administrador.
     *
     * @return el valor del saldo en la cuenta corriente
     */
    public double getCuentaCorriente() {
        return cuentaCorriente;
    }
    
    /**
     * Establece un nuevo valor para el saldo de la cuenta corriente.
     *
     * @param cuentaCorriente nuevo saldo a asignar
     */
    public void setCuentaCorriente(double cuentaCorriente) {
        this.cuentaCorriente = cuentaCorriente;
    }
    
    /**
     * Devuelve una representación en texto del objeto {@code Admin}.
     *
     * @return una cadena con los datos del administrador y su cuenta corriente
     */
    @Override
    public String toString() {
        return super.toString() + ", cuentaCorriente=" + cuentaCorriente + '}';
    }
}
