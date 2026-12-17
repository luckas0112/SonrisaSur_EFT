package cl.duoc.sonrisasur.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los parámetros de conexión con MySQL.
 * Ninguna otra clase del proyecto conoce la URL, el usuario ni la contraseña.
 */
public class ConexionBD {

    // sonrisasur es el nombre de la base de datos (se crea con db/sonrisasur.sql).
    private static final String URL =
            "jdbc:mysql://localhost:3306/sonrisasur?useSSL=false&serverTimezone=UTC";

    private static final String USUARIO = "root";

    // Cambia este valor por la contraseña de tu MySQL.
    private static final String CONTRASENA = "Duoc.2026";

    /** Abre y devuelve una conexión con MySQL. */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    /** Cierra una conexión. Si es null o ya está cerrada, no hace nada. */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // No hay nada más que hacer si el cierre falla.
            }
        }
    }
}
