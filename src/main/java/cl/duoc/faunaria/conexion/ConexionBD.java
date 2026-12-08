package cl.duoc.faunaria.conexion;

import cl.duoc.faunaria.dao.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/faunaria";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private ConexionBD() {

    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
