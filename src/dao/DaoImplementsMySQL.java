/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

import alerta.PopUps;
import exceptions.PoolSaturadoException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import modelo.*;
import pool.ConnectionPool;

/**
 *
 * @author juanm, ander, alex, aingeru
 */
public class DaoImplementsMySQL implements Dao {

    private static final int HOLD_TIME_SECONDS;

    // Carga la variable de retención desde el config.properties
    static {
        int holdTime = 30; // valor por defecto
        try (InputStream input = DBConfig.class.getResourceAsStream("/resources/config.properties")) {
            if (input != null) {
                Properties props = new Properties();
                props.load(input);
                holdTime = Integer.parseInt(props.getProperty("db.holdTimeSeconds", "30"));
            }
        } catch (Exception e) {
            System.err.println("⚠️ No se pudo leer holdTimeSeconds, usando valor por defecto (30s).");
        }
        HOLD_TIME_SECONDS = holdTime;
    }

    /**
     * Verifica credenciales del usuario o admin y devuelve el objeto
     * correspondiente.
     *
     * @param email correo del perfil
     * @param contrasena contraseña del perfil
     * @return objeto Perfil (Usuario o Admin) o null si no se encuentra
     */
    @Override
    public Perfil login(String email, String contrasena) {
        Connection conn = null;
        Perfil perfil = null;

        try {
            conn = DBConfig.getConnection();
            String sqlPerfil = "SELECT * FROM perfil WHERE email = ? AND contrasena = ?";
            PreparedStatement psPerfil = conn.prepareStatement(sqlPerfil);
            psPerfil.setString(1, email);
            psPerfil.setString(2, contrasena);

            ResultSet rsPerfil = psPerfil.executeQuery();

            if (rsPerfil.next()) {
                int id = rsPerfil.getInt("id");
                String nombre = rsPerfil.getString("nombre");
                String apellido = rsPerfil.getString("apellido");
                String telefono = rsPerfil.getString("telefono");

                // ──────────────────────────────────────────────
                // Verificar si es Usuario
                // ──────────────────────────────────────────────
                String sqlUsuario = "SELECT genero FROM usuario WHERE id = ?";
                PreparedStatement psUsuario = conn.prepareStatement(sqlUsuario);
                psUsuario.setInt(1, id);
                ResultSet rsUsuario = psUsuario.executeQuery();
                if (rsUsuario.next()) {
                    String genero = rsUsuario.getString("genero");
                    perfil = new Usuario(id, email, contrasena, nombre, apellido, telefono, genero);
                } else {
                    // ──────────────────────────────────────────────
                    // Verificar si es Admin
                    // ──────────────────────────────────────────────
                    String sqlAdmin = "SELECT cuenta_corriente FROM admin WHERE id = ?";
                    PreparedStatement psAdmin = conn.prepareStatement(sqlAdmin);
                    psAdmin.setInt(1, id);
                    ResultSet rsAdmin = psAdmin.executeQuery();

                    if (rsAdmin.next()) {
                        double cuentaCorriente = rsAdmin.getDouble("cuenta_corriente");
                        perfil = new Admin(id, email, contrasena, nombre, apellido, telefono, cuentaCorriente);
                    }
                    rsAdmin.close();
                    psAdmin.close();
                }

                rsUsuario.close();
                psUsuario.close();
            }

            rsPerfil.close();
            psPerfil.close();

            /*// Mantener la conexión abierta durante X segundos (para pruebas)
            System.out.println("⏳ Reteniendo conexión durante " + HOLD_TIME_SECONDS + " segundos para pruebas...");
            Thread.sleep(HOLD_TIME_SECONDS * 1000);*/
            
        } catch (PoolSaturadoException e) {
            // 🔹 ESTO ES LO QUE FALTABA: Capturamos la excepción específica del Pool
            System.err.println("⚠️ Pool saturado: " + e.getMessage());
            javafx.application.Platform.runLater(() -> {
                PopUps.notificar("Pool de conexiones saturado", 
                        "No hay conexiones disponibles.\n"
                        + "Por favor, espera unos segundos e intenta nuevamente.");
            });
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConfig.releaseConnection(conn);
            System.out.println("✅ Conexión liberada correctamente.");
        }

        return perfil;

    }

    /**
     * Obtiene la lista completa de usuarios almacenados en la base de datos.
     * Realiza una consulta JOIN entre las tablas {@code perfil} y
     * {@code usuario} para recuperar todos los datos asociados a cada usuario
     * registrado.
     *
     * @return una lista de objetos {@link Usuario} con la información de todos
     * los usuarios.
     */
    public List<Usuario> obtenerListaUsuarios() {
        List<Usuario> listaUsuarios = new ArrayList<>();
        Connection conn = null;

        try {
            conn = DBConfig.getConnection();
            String sqlListaUsu = "SELECT p.id, p.email, p.nombre ,p.contrasena, p.apellido, p.telefono, u.genero FROM perfil p  JOIN usuario u ON p.id = u.id ";
            PreparedStatement ps = conn.prepareStatement(sqlListaUsu);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("contrasena"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("telefono"),
                        rs.getString("genero")
                );
                listaUsuarios.add(usuario);
            }

            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (PoolSaturadoException e) {
            System.err.println("⚠️ Pool saturado: " + e.getMessage());
            javafx.application.Platform.runLater(() -> {
                PopUps.notificar("Pool de conexiones saturado",
                        "No hay conexiones disponibles.\n"
                        + "Por favor, espera unos segundos e intenta nuevamente.");
            });
        } finally {
            DBConfig.releaseConnection(conn);
            System.out.println("✅ Conexión liberada correctamente.");
        }

        return listaUsuarios;
    }

    /**
     * Crea un nuevo usuario en la base de datos. Inserta los datos del perfil
     * en la tabla {@code perfil} y los datos adicionales en la tabla
     * {@code usuario}.
     *
     * También verifica que el correo electrónico no se encuentre ya registrado
     * antes de realizar la inserción. En caso de error o de email duplicado,
     * muestra una notificación.
     *
     * @param usuario el objeto {@link Usuario} con los datos del nuevo usuario
     * a crear.
     * @return {@code true} si el usuario se creó correctamente; {@code false}
     * en caso contrario.
     */
    @Override
    public boolean crearUsuario(Usuario usuario
    ) {
        Connection conn = null;
        PreparedStatement psPerfil = null;
        PreparedStatement psUsuario = null;
        ResultSet generatedKeys = null;

        // Identificador único para esta conexión (para logs)
        String conexionId = "CONEXIÓN-" + System.currentTimeMillis();

        boolean repetido = comprobarEmailRepetido(usuario);
        if (repetido) {
            PopUps.notificar("Error al crear usuario", "El email introducido ha sido usado anteriormente");
            return false;
        }

        try {
            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  🔵 " + conexionId + " - INICIANDO PROCESO DE REGISTRO");
            System.out.println("╚═══════════════════════════════════════════════════════════╝");

            try {
                conn = DBConfig.getConnection();
                System.out.println("✅ " + conexionId + " obtenida del pool");
                System.out.println("📝 Registrando usuario: " + usuario.getEmail());
            } catch (SQLException e) {
                System.err.println("\n╔═══════════════════════════════════════════════════════════╗");
                System.err.println("║  ❌ " + conexionId + " - NO SE PUDO OBTENER CONEXIÓN");
                System.err.println("║  El pool está completo y el tiempo de espera expiró");
                System.err.println("║  Conexiones máximas: " + e.getMessage());
                System.err.println("╚═══════════════════════════════════════════════════════════╝\n");

                PopUps.notificar("Pool de conexiones saturado",
                        "No hay conexiones disponibles en el pool.\n"
                        + "Todas las conexiones están ocupadas.\n"
                        + "Por favor, espera unos segundos e intenta nuevamente.");
                throw e; // Re-lanzar para que se capture en el catch exterior
            }

            conn.setAutoCommit(false);

            // 1. Insertar en tabla perfil
            String sqlPerfil = "INSERT INTO perfil (email, contrasena, nombre, apellido, telefono) VALUES (?, ?, ?, ?, ?)";
            psPerfil = conn.prepareStatement(sqlPerfil, Statement.RETURN_GENERATED_KEYS);
            psPerfil.setString(1, usuario.getEmail());
            psPerfil.setString(2, usuario.getContrasena());
            psPerfil.setString(3, usuario.getNombre());
            psPerfil.setString(4, usuario.getApellido());
            psPerfil.setString(5, usuario.getTelefono());

            int rowsInserted = psPerfil.executeUpdate();
            if (rowsInserted == 0) {
                throw new SQLException("No se pudo insertar el perfil.");
            }

            generatedKeys = psPerfil.getGeneratedKeys();
            if (generatedKeys.next()) {
                usuario.setId(generatedKeys.getInt(1));
            } else {
                throw new SQLException("No se pudo obtener el ID del nuevo perfil.");
            }

            // 2. Insertar en tabla usuario
            String sqlUsuario = "INSERT INTO usuario (id, genero) VALUES (?, ?)";
            psUsuario = conn.prepareStatement(sqlUsuario);
            psUsuario.setInt(1, usuario.getId());
            psUsuario.setString(2, usuario.getGenero());
            psUsuario.executeUpdate();

            // 3. COMMIT - El usuario ya está creado en la BD
            conn.commit();
            System.out.println("✅ Usuario creado correctamente con ID: " + usuario.getId());
            System.out.println("✅ COMMIT realizado - Usuario guardado en la base de datos");

            // 4. Cerrar los statements ahora que ya no los necesitamos
            if (generatedKeys != null) {
                generatedKeys.close();
            }
            if (psUsuario != null) {
                psUsuario.close();
            }
            if (psPerfil != null) {
                psPerfil.close();
            }

            // ⭐ AHORA HACEMOS LA RETENCIÓN - El usuario ya está creado
            // Esta parte NO afecta al resultado del método
            int holdTime = DBConfig.getHoldTimeSeconds();
            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  ⏳ " + conexionId + " - RETENIENDO CONEXIÓN");
            System.out.println("║  Tiempo de retención: " + holdTime + " segundos");
            System.out.println("║  El usuario YA está creado en la BD");
            System.out.println("║  Esta retención demuestra el funcionamiento del pool");
            System.out.println("║  Puedes abrir OTRA ventana de registro ahora mismo");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");
            ConnectionPool.holdConnection(holdTime);
            // Mostrar cuenta regresiva cada 5 segundos
            for (int i = holdTime; i > 0; i -= 5) {
                int tiempoRestante = Math.min(i, 5);
                System.out.println("⏱️  " + conexionId + " retenida - Faltan " + i + " segundos...");
                Thread.sleep(tiempoRestante * 1000L);
            }

            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  ✅ " + conexionId + " - TIEMPO DE RETENCIÓN COMPLETADO");
            System.out.println("║  La conexión será liberada y devuelta al pool");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

            // ⭐ Retornamos true - El usuario fue creado exitosamente
            return true;

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                    System.err.println("⚠️ " + conexionId + " - Rollback ejecutado debido a error");
                }
            } catch (SQLException rollbackEx) {
                System.err.println("❌ Error al hacer rollback: " + rollbackEx.getMessage());
            }
            e.printStackTrace();
            return false;

        } finally {
            // Cerrar recursos si no se cerraron antes
            try {
                if (generatedKeys != null && !generatedKeys.isClosed()) {
                    generatedKeys.close();
                }
                if (psUsuario != null && !psUsuario.isClosed()) {
                    psUsuario.close();
                }
                if (psPerfil != null && !psPerfil.isClosed()) {
                    psPerfil.close();
                }
            } catch (Exception ignored) {
            }

            // ⭐ Liberar la conexión al pool
            DBConfig.releaseConnection(conn);
            System.out.println("🔄 " + conexionId + " liberada y devuelta al pool\n");
        }
    }

    /**
     * Elimina un usuario de la base de datos en función de su identificador
     * único. Realiza la eliminación en cascada sobre la tabla {@code perfil},
     * lo cual implica también la eliminación de los registros asociados en
     * {@code usuario}.
     *
     * @param id identificador único del usuario a eliminar.
     * @return {@code true} si la eliminación se realizó correctamente;
     * {@code false} si no se encontró el usuario o ocurrió un error.
     */
    @Override
    public boolean eliminarUsuario(int id
    ) {
        boolean eliminado = false;
        Connection conn = null;
        String conexionId = "CONEXIÓN-" + System.currentTimeMillis();

        try {
            conn = DBConfig.getConnection();
            System.out.println("✅ " + conexionId + " obtenida del pool");
            System.out.println("📝 Eliminando usuario con id: " + id);

            String sqlEliminarPerfil = "DELETE FROM perfil WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sqlEliminarPerfil);
            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            eliminado = filas > 0;

            if (eliminado) {
                System.out.println("🗑️ Usuario con id " + id + " eliminado correctamente.");
            } else {
                System.out.println("⚠️ No se encontró ningún usuario con id " + id + ".");
            }

            // ⭐ Retención de conexión (PRUEBAS DE CONCURRENCIA)
            int holdTime = DBConfig.getHoldTimeSeconds();
            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  ⏳ " + conexionId + " - RETENIENDO CONEXIÓN");
            System.out.println("║  Tiempo de retención: " + holdTime + " segundos");
            System.out.println("║  La conexión permanecerá ocupada para simular carga.");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

            // Mantenemos ocupada la conexión
            ConnectionPool.holdConnection(holdTime);

            // (Opcional) cuenta regresiva visual cada 5 segundos
            for (int i = holdTime; i > 0; i -= 5) {
                int tiempoRestante = Math.min(i, 5);
                System.out.println("⏱️  " + conexionId + " retenida - Faltan " + i + " segundos...");
                Thread.sleep(tiempoRestante * 1000L);
            }

            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  ✅ " + conexionId + " - TIEMPO DE RETENCIÓN COMPLETADO");
            System.out.println("║  La conexión será liberada y devuelta al pool");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        } catch (SQLException e) {
            System.err.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.err.println("║  ❌ " + conexionId + " - ERROR SQL");
            System.err.println("║  Mensaje: " + e.getMessage());
            System.err.println("╚═══════════════════════════════════════════════════════════╝\n");

            PopUps.notificar("Error en la base de datos",
                    "No se pudo eliminar el usuario.\n\n" + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("⚠️ " + conexionId + " - Hilo interrumpido durante la retención.");
        } catch (PoolSaturadoException e) {
            System.err.println("⚠️ Pool saturado: " + e.getMessage());
            javafx.application.Platform.runLater(() -> {
                PopUps.notificar("Pool de conexiones saturado",
                        "No hay conexiones disponibles.\n"
                        + "Por favor, espera unos segundos e intenta nuevamente.");
            });
        } finally {
            // ✅ Liberamos la conexión al final, después de la retención
            DBConfig.releaseConnection(conn);
            System.out.println("✅ " + conexionId + " liberada y devuelta al pool.\n");
        }

        return eliminado;
    }

    /**
     * Verifica si el correo electrónico de un usuario ya está registrado en la
     * base de datos. Realiza una consulta en la tabla {@code perfil} para
     * comprobar la existencia del email.
     *
     * Este método se utiliza como validación previa antes de crear un nuevo
     * usuario, evitando duplicados en el campo de correo electrónico.
     *
     * @param usuario el objeto {@link Usuario} cuyo correo electrónico se desea
     * verificar.
     * @return {@code true} si el correo ya existe en la base de datos;
     * {@code false} si no está registrado.
     */
    private Boolean comprobarEmailRepetido(Usuario usuario) {
        boolean repetido = false;
        Connection conn = null;

        try {
            conn = DBConfig.getConnection();
            String sqlVerificarPerfil = "SELECT email from perfil WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sqlVerificarPerfil);
            ps.setString(1, usuario.getEmail());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                repetido = true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (PoolSaturadoException e) {
            System.err.println("⚠️ Pool saturado: " + e.getMessage());
            javafx.application.Platform.runLater(() -> {
                PopUps.notificar("Pool de conexiones saturado",
                        "No hay conexiones disponibles.\n"
                        + "Por favor, espera unos segundos e intenta nuevamente.");
            });
        } finally {
            DBConfig.releaseConnection(conn);
        }

        return repetido;
    }

    /**
     * Modifica la información de un usuario existente en la base de datos.
     * Actualiza los datos tanto en la tabla {@code perfil} como en
     * {@code usuario}, vinculadas por el campo {@code id}.
     *
     * En caso de error SQL o de intento de duplicar un email existente, se
     * lanza una excepción controlada.
     *
     * @param usuModificar el objeto {@link Usuario} con los nuevos datos a
     * actualizar.
     * @throws SQLException si ocurre un error al ejecutar la actualización o el
     * correo ya existe.
     */
    @Override
    public void modificarUsuario(Usuario usuModificar) throws SQLException {
        Connection conn = null;
        String conexionId = "CONEXIÓN-" + System.currentTimeMillis();

        try {
            conn = DBConfig.getConnection();
            System.out.println("✅ " + conexionId + " obtenida del pool");
            System.out.println("📝 Modificando usuario: " + usuModificar.toString());

            String sqlModUsu
                    = "UPDATE perfil p JOIN usuario u ON p.id = u.id "
                    + "SET p.email = ?, p.contrasena = ?, p.nombre = ?, p.apellido = ?, "
                    + "p.telefono = ?, u.genero = ? WHERE p.id = ?";

            PreparedStatement ps = conn.prepareStatement(sqlModUsu);
            ps.setString(1, usuModificar.getEmail());
            ps.setString(2, usuModificar.getContrasena());
            ps.setString(3, usuModificar.getNombre());
            ps.setString(4, usuModificar.getApellido());
            ps.setString(5, usuModificar.getTelefono());
            ps.setString(6, usuModificar.getGenero());
            ps.setInt(7, usuModificar.getId());

            int filasActualizadas = ps.executeUpdate();

            if (filasActualizadas > 0) {
                javafx.application.Platform.runLater(() -> {
                    PopUps.notificar("Usuario actualizado correctamente",
                            "El usuario ha sido actualizado correctamente.");
                });
            } else {
                System.out.println("⚠️ No se encontró el usuario con id=" + usuModificar.getId());
            }

            ps.close();

            // ⭐ Retención de conexión (para probar concurrencia)
            int holdTime = DBConfig.getHoldTimeSeconds();
            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  ⏳ " + conexionId + " - RETENIENDO CONEXIÓN");
            System.out.println("║  Tiempo de retención: " + holdTime + " segundos");
            System.out.println("║  La conexión permanecerá ocupada para simular carga.");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

            // Mantenemos la conexión ocupada
            ConnectionPool.holdConnection(holdTime);

            for (int i = holdTime; i > 0; i -= 5) {
                int tiempoRestante = Math.min(i, 5);
                System.out.println("⏱️  " + conexionId + " retenida - Faltan " + i + " segundos...");
                Thread.sleep(tiempoRestante * 1000L);
            }

            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  ✅ " + conexionId + " - TIEMPO DE RETENCIÓN COMPLETADO");
            System.out.println("║  La conexión será liberada y devuelta al pool");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        } catch (SQLException e) {
            System.err.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.err.println("║  ❌ " + conexionId + " - ERROR SQL");
            System.err.println("║  Mensaje: " + e.getMessage());
            System.err.println("╚═══════════════════════════════════════════════════════════╝\n");

            throw new SQLException("El Email existe o hubo un error al actualizar.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("⚠️ " + conexionId + " - Hilo interrumpido durante la retención.");
        } catch (PoolSaturadoException e) {
            System.err.println("⚠️ Pool saturado: " + e.getMessage());
            javafx.application.Platform.runLater(() -> {
                PopUps.notificar("Pool de conexiones saturado",
                        "No hay conexiones disponibles.\n"
                        + "Por favor, espera unos segundos e intenta nuevamente.");
            });
        } finally {
            // ✅ Liberar después de la retención
            DBConfig.releaseConnection(conn);
            System.out.println("✅ " + conexionId + " liberada y devuelta al pool.\n");
        }
    }
    /*
******************************nueva clase*********************************
package pool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Stack;

public class StackConnectionPool {
    private final String url;
    private final String username;
    private final String password;
    private final int maxPoolSize;
    private final Stack<Connection> availableConnections = new Stack<>();
    private int totalConnections = 0;

    public StackConnectionPool(String url, String username, String password, int maxPoolSize) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.maxPoolSize = maxPoolSize;
    }

    public synchronized Connection getConnection() throws SQLException {
        // 1. Si hay conexiones disponibles en el stack, usarlas
        if (!availableConnections.isEmpty()) {
            return availableConnections.pop();
        }
        
        // 2. Si podemos crear más conexiones, crear una nueva
        if (totalConnections < maxPoolSize) {
            Connection conn = DriverManager.getConnection(url, username, password);
            totalConnections++;
            return conn;
        }
        
        // 3. Si no hay conexiones disponibles y el pool está lleno, esperar
        try {
            this.wait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrumpido mientras se espera conexión", e);
        }
        
        // 4. Intentar nuevamente después de esperar
        return getConnection();
    }

    public synchronized void releaseConnection(Connection conn) {
        availableConnections.push(conn);
        this.notifyAll(); // Notificar a los hilos en espera
    }

    public synchronized void closeAll() throws SQLException {
        while (!availableConnections.isEmpty()) {
            Connection conn = availableConnections.pop();
            conn.close();
        }
        totalConnections = 0;
    }
    
    // Métodos para estadísticas (opcionales)
    public synchronized int getNumActive() {
        return totalConnections - availableConnections.size();
    }
    
    public synchronized int getNumIdle() {
        return availableConnections.size();
    }
    
    public int getMaxTotal() {
        return maxPoolSize;
    }
}
*************************modificar conection pool****************************************************************************
package pool;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionPool {
    private static StackConnectionPool dataSource;

    static {
        try {
            //  CONFIGURACIÓN MANUAL - Según paso 3
            String url = "jdbc:mysql://localhost:3306/perfiles";
            String username = "root"; 
            String password = "abcd*1234";
            int maxPoolSize = 10; // máximo de conexiones

            // Crear el pool con Stack - según paso 3
            dataSource = new StackConnectionPool(url, username, password, maxPoolSize);

            System.out.println("StackConnectionPool inicializado manualmente");

        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar el pool", e);
        }
    }

    // ADAPTAR obtención de conexiones - según paso 4
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    // ADAPTAR liberación de conexiones - según paso 4  
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            dataSource.releaseConnection(conn);
        }
    }

    //  OPCIONAL: Agregar validación - según paso 5
    private static boolean isConnectionValid(Connection conn) {
        try {
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    // Métodos auxiliares
    public static void printPoolStats() {
        System.out.println(" Pool Stats - Activas: " + dataSource.getNumActive() + 
                          ", Inactivas: " + dataSource.getNumIdle() +
                          ", Máximo: " + dataSource.getMaxTotal());
    }
}
***************************************************modificar DBConfig**********************************************************************************

package modelo;

import exceptions.PoolSaturadoException;
import java.sql.Connection;
import java.sql.SQLException;
import pool.ConnectionPool;

public class DBConfig {

    public static Connection getConnection() throws SQLException, PoolSaturadoException {
        try {
            return ConnectionPool.getConnection();
        } catch (SQLException e) {
            if (e.getMessage().contains("Timeout") || e.getMessage().contains("espera")) {
                throw new PoolSaturadoException("No hay conexiones disponibles en el pool");
            }
            throw e;
        }
    }

    // LIBERACIÓN MANUAL - según paso 4
    public static void releaseConnection(Connection conn) {
        ConnectionPool.closeConnection(conn);
    }

    public static void closeConnection(Connection conn) {
        ConnectionPool.closeConnection(conn);
    }

    // Tiempo fijo para pruebas
    public static int getHoldTimeSeconds() {
        return 30; // valor fijo
    }
}
*/

}
