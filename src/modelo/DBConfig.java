/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modelo;

import exceptions.PoolSaturadoException;
import java.sql.Connection;
import java.sql.SQLException;

import pool.ConnectionPool;

/**
 *
 * @author juanm
 */
public class DBConfig {

    /**
     * Obtiene una conexión del pool.
     *
     * @return e java.sql.SQLException
     * @throws java.sql.SQLException
     * @throws exceptions.PoolSaturadoException
     */
    public static Connection getConnection() throws SQLException, PoolSaturadoException {
        try {
            return ConnectionPool.getConnection();
        } catch (SQLException e) {
            if (e.getMessage().contains("Timeout waiting for idle object")) {
                throw new PoolSaturadoException("No hay conexiones disponibles en el pool (timeout).");
            }
            throw e; // otros errores SQL normales
        }
    }

    public static void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();  // Esto no cierra realmente la conexión, la devuelve al pool ✅
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Cierra la conexión (la devuelve al pool automáticamente).
     */
    public static void closeConnection(Connection conn) {
        ConnectionPool.closeConnection(conn);
    }

    /**
     * Retiene la conexión durante un tiempo determinado (solo para pruebas).
     */
    public static void holdConnection(int seconds) {
        ConnectionPool.holdConnection(seconds);
    }

    /**
     * Obtiene el valor de db.holdTimeSeconds desde configClase.properties.
     */
    public static int getHoldTimeSeconds() {
        try (java.io.InputStream input = DBConfig.class.getClassLoader().getResourceAsStream("configClase.properties")) {
            if (input == null) {
                System.err.println("⚠️ No se encontró el archivo configClase.properties en resources/");
                return 30; // Valor por defecto
            }

            java.util.Properties props = new java.util.Properties();
            props.load(input);

            String value = props.getProperty("db.holdTimeSeconds", "30");
            return Integer.parseInt(value);

        } catch (Exception e) {
            System.err.println("⚠️ Error al leer db.holdTimeSeconds: " + e.getMessage());
            return 30; // Valor por defecto si hay error
        }
    }

}
