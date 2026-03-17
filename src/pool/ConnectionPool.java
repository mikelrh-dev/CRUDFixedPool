package pool;

import java.io.InputStream;
import org.apache.commons.dbcp2.BasicDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase encargada de la gestión del pool de conexiones a la base de datos.
 * <p>
 * Utiliza la librería {@link org.apache.commons.dbcp2.BasicDataSource} para 
 * crear y administrar un conjunto de conexiones reutilizables, mejorando el 
 * rendimiento y evitando la sobrecarga de crear y cerrar conexiones constantemente.
 * </p>
 * 
 * <p>
 * La configuración se carga desde el archivo <b>configClase.properties</b>
 * ubicado en el directorio <code>resources/</code>.
 * </p>
 * 
 * @author juanm
 */
public class ConnectionPool {
    /** Fuente de datos (pool de conexiones) gestionada por Apache DBCP. */
    private static BasicDataSource dataSource;

    static {
        try {
            Properties props = new Properties();
            InputStream input = ConnectionPool.class.getClassLoader().getResourceAsStream("configClase.properties");
            if (input == null) {
                throw new RuntimeException("❌ No se encontró configClase.properties en resources/");
            }
            props.load(input);

            // Configuración del pool
            dataSource = new BasicDataSource();
            dataSource.setDriverClassName(props.getProperty("db.driver"));
            dataSource.setUrl(props.getProperty("db.url"));
            dataSource.setUsername(props.getProperty("db.user"));
            dataSource.setPassword(props.getProperty("db.password"));

            // Configuración del pool (solo desde el archivo .properties)
            int initialSize = Integer.parseInt(props.getProperty("db.initialSize"));
            int maxTotal = Integer.parseInt(props.getProperty("db.maxTotal"));
            int maxIdle = Integer.parseInt(props.getProperty("db.maxIdle"));
            int minIdle = Integer.parseInt(props.getProperty("db.minIdle"));

            dataSource.setInitialSize(initialSize);
            dataSource.setMaxTotal(maxTotal);
            dataSource.setMaxIdle(maxIdle);
            dataSource.setMinIdle(minIdle);
            dataSource.setMaxWait(java.time.Duration.ofMillis(10000));

            System.out.println("\n╔══════════════════════════════════════════════════════════╗");
            System.out.println("║          ✅ CONNECTION POOL INICIALIZADO                                                       ║");
            System.out.println("╠══════════════════════════════════════════════════════════╣");
            System.out.println("║  📊 Configuración del Pool:                                                                    ║");
            System.out.println("║  • Conexiones iniciales: " + initialSize + "                                                  ║");
            System.out.println("║  • Máximo de conexiones: " + maxTotal + "                                                      ║");
            System.out.println("║  • Máximo inactivas: " + maxIdle + "                                                           ║");
            System.out.println("║  • Mínimo inactivas: " + minIdle + "                                                          ║");
            System.out.println("╚══════════════════════════════════════════════════════════╝\n");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("❌ Error al inicializar el pool de conexiones", e);
        }
    }

     /**
     * Obtiene una conexión activa del pool.
     *
     * @return una conexión disponible del {@link BasicDataSource}
     * @throws SQLException si ocurre un error al obtener la conexión
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = dataSource.getConnection();

        // Mostrar estadísticas del pool
        System.out.println("📊 Estado del Pool:");
        System.out.println("   • Conexiones activas: " + dataSource.getNumActive());
        System.out.println("   • Conexiones inactivas: " + dataSource.getNumIdle());
        System.out.println("   • Total conexiones: " + (dataSource.getNumActive() + dataSource.getNumIdle()) + "/" + dataSource.getMaxTotal());

        return conn;
    }

    /**
     * Cierra una conexión (devolviéndola al pool).
     * <p>
     * No destruye la conexión, simplemente la marca como disponible para ser reutilizada.
     * </p>
     *
     * @param conn conexión a devolver al pool
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close(); // 🔹 Devuelve la conexión al pool automáticamente

                System.out.println("📊 Conexión devuelta al pool:");
                System.out.println("   • Conexiones activas: " + dataSource.getNumActive());
                System.out.println("   • Conexiones inactivas: " + dataSource.getNumIdle());

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

     /**
     * Mantiene una conexión abierta durante un número determinado de segundos.
     * <p>
     * Este método puede ser útil para pruebas o simulaciones de retención de recursos.
     * </p>
     *
     * @param seconds número de segundos que se mantendrá la conexión abierta
     */
    public static void holdConnection(int seconds) {
        try {
            System.out.println("⏳ Manteniendo conexión abierta durante " + seconds + " segundos...");
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Imprime las estadísticas actuales del pool de conexiones en la consola.
     * <p>
     * Incluye el número de conexiones activas, inactivas y el total configurado.
     * </p>
     */
    public static void printPoolStats() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║              📊 ESTADÍSTICAS DEL POOL                    ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.println("║  Conexiones activas: " + dataSource.getNumActive() + "/" + dataSource.getMaxTotal() + "                          ║");
        System.out.println("║  Conexiones inactivas: " + dataSource.getNumIdle() + "                             ║");
        System.out.println("║  Conexiones totales: " + (dataSource.getNumActive() + dataSource.getNumIdle()) + "                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
    }
}
