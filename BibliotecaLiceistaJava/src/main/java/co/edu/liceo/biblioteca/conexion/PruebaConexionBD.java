package co.edu.liceo.biblioteca.conexion;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Programa de consola para comprobar la conexión JDBC antes de desplegar la aplicación web.
 *
 * <p>Ejecución desde la carpeta del proyecto:
 * {@code mvn compile exec:java -Dexec.mainClass=co.edu.liceo.biblioteca.conexion.PruebaConexionBD}
 * o con "Run File" en NetBeans / "Run" en IntelliJ.</p>
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class PruebaConexionBD {

    private PruebaConexionBD() {
    }

    public static void main(String[] argumentos) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            DatabaseMetaData metadatos = conexion.getMetaData();
            System.out.println("Conexión JDBC exitosa.");
            System.out.println("Motor:  " + metadatos.getDatabaseProductName()
                    + " " + metadatos.getDatabaseProductVersion());
            System.out.println("Driver: " + metadatos.getDriverName() + " " + metadatos.getDriverVersion());
            System.out.println("Base de datos: " + conexion.getCatalog());
        } catch (SQLException error) {
            System.err.println("No fue posible conectarse: " + error.getMessage());
        }
    }
}
