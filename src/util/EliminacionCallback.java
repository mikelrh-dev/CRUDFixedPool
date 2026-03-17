/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import modelo.Usuario;

/**
 * Interfaz que define los métodos de callback utilizados durante el proceso de
 * eliminación de usuarios.
 * <p>
 * Su propósito es permitir la comunicación entre los hilos que ejecutan la
 * eliminación ({@code HiloEliminar}) y los controladores que manejan la
 * interfaz gráfica. De esta forma, los resultados (éxito, fallo o error)
 * pueden notificarse adecuadamente en el hilo de la interfaz.
 * </p>
 * 
 * @author juanm
 */
public interface EliminacionCallback {
    
    /**
     * Se ejecuta cuando la eliminación del usuario ha sido completada
     * exitosamente en la base de datos.
     *
     * @param usuario el usuario que fue eliminado correctamente
     */
    void onEliminacionExitosa(Usuario usuario);
    
    /**
     * Se ejecuta cuando la eliminación del usuario falla por motivos de
     * conexión, permisos o restricciones.
     *
     * @param usuario el usuario cuya eliminación no se pudo completar
     */
    void onEliminacionFallida(Usuario usuario);
    
    /**
     * Se ejecuta cuando ocurre un error inesperado o de conexión durante el
     * proceso de eliminación.
     *
     * @param mensaje descripción del error ocurrido
     */
    void onErrorEliminacion(String mensaje);

}
