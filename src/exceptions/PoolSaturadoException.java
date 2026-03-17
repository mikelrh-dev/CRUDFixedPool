/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package exceptions;

/**
 * Excepción personalizada que se lanza cuando el pool de conexiones alcanza su límite máximo
 * y no puede proporcionar más conexiones activas a los clientes.
 * <p>
 * Esta excepción permite manejar de forma controlada los escenarios en los que todas
 * las conexiones del {@link pool.ConnectionPool} están en uso, evitando bloqueos y 
 * ofreciendo mensajes claros al usuario o administrador.
 * </p>
 *
 * @author juanm
 */
public class PoolSaturadoException extends Exception {
    
    /**
     * Crea una nueva instancia de {@code PoolSaturadoException} con un mensaje descriptivo.
     *
     * @param mensaje descripción detallada del motivo por el cual el pool se encuentra saturado.
     */
    public PoolSaturadoException(String mensaje) {
        super(mensaje);
    }
}
