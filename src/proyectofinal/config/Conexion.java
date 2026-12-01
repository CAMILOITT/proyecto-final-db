package proyectofinal.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {

    private static Connection conexion;

    private Conexion() {
    }

    public static synchronized Connection get() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection("jdbc:postgresql://localhost:5432/comercial", "admin", "admin");
        }
        return conexion;
    }
}