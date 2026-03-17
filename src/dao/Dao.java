/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

import java.sql.SQLException;
import java.util.List;
import modelo.Perfil;
import modelo.Usuario;

/**
 * Interfaz que define las operaciones de acceso a datos (DAO) para la aplicación.
 * 
 * <p>Contiene los métodos necesarios para la autenticación, creación, modificación,
 * eliminación y obtención de usuarios desde la base de datos.</p>
 * 
 * @author juanm
 */
public interface Dao {
     /**
     * Verifica las credenciales del usuario para iniciar sesión.
     * 
     * @param email correo electrónico del usuario
     * @param password contraseña asociada al usuario
     * @return un objeto {@code Perfil} con los datos del usuario si las credenciales son válidas,
     *         o {@code null} si no coinciden
     */
    public Perfil login(String email, String password);
    
    /**
     * Obtiene la lista completa de usuarios registrados en el sistema.
     * 
     * @return una lista de objetos {@code Usuario} que representan a todos los usuarios
     *         almacenados en la base de datos
     */
    public List<Usuario> obtenerListaUsuarios();
    
    /**
     * Crea un nuevo usuario en la base de datos.
     * 
     * @param usuario objeto {@code Usuario} con los datos a registrar
     * @return {@code true} si el usuario fue creado correctamente, {@code false} en caso contrario
     */
    public boolean crearUsuario(Usuario usuario);
    
    /**
     * Elimina un usuario de la base de datos según su identificador.
     * 
     * @param id identificador único del usuario a eliminar
     * @return {@code true} si la eliminación fue exitosa, {@code false} si falló
     */
    public boolean eliminarUsuario(int id);
    
    /**
     * Modifica los datos de un usuario existente en la base de datos.
     * 
     * @param usuModificar objeto {@code Usuario} con la información actualizada
     * @throws SQLException si ocurre un error al ejecutar la actualización en la base de datos
     */
    public void modificarUsuario(Usuario usuModificar) throws SQLException;

}
