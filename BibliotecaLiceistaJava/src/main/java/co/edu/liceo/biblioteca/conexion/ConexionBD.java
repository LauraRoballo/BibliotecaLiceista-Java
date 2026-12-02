package co.edu.liceo.biblioteca.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexión con la base de datos SQL Server por medio de JDBC.
 *
 * <p>Lee los datos de conexión del archivo {@code db.properties}, registra el
 * driver JDBC de Microsoft y entrega objetos {@link Connection} nuevos a las
 * clases DAO. Cada DAO cierra su conexión con <i>try-with-resources</i>.</p>
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "db.properties";

    private static final String URL;
    private static final String USUARIO;
    private static final String CONTRASENIA;

    // Bloque estático: se ejecuta una sola vez, cuando la clase se carga en memoria
    static {
        Properties propiedades = cargarPropiedades();
        URL = propiedades.getProperty("db.url");
        USUARIO = propiedades.getProperty("db.usuario", "");
        CONTRASENIA = propiedades.getProperty("db.contrasenia", "");

        try {
            // Registro explícito del driver JDBC (paso 1 de JDBC)
            Class.forName(propiedades.getProperty("db.driver"));
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException(
                    "No se encontró el driver JDBC de SQL Server. Verifique la dependencia mssql-jdbc.", error);
        }
    }

    /** Clase de utilidad: no se crean instancias. */
    private ConexionBD() {
    }

    /**
     * Abre una nueva conexión con la base de datos (paso 2 de JDBC).
     *
     * @return conexión abierta; quien la recibe es responsable de cerrarla
     * @throws SQLException si el servidor no responde o las credenciales son incorrectas
     */
    public static Connection obtenerConexion() throws SQLException {
        if (USUARIO.isBlank()) {
            return DriverManager.getConnection(URL);           // autenticación de Windows
        }
        return DriverManager.getConnection(URL, USUARIO, CONTRASENIA);
    }

    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();
        try (InputStream flujoEntrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (flujoEntrada == null) {
                throw new IllegalStateException("No se encontró el archivo " + ARCHIVO_CONFIGURACION);
            }
            try (Reader lector = new InputStreamReader(flujoEntrada, StandardCharsets.UTF_8)) {
                propiedades.load(lector);
            }
        } catch (IOException error) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO_CONFIGURACION, error);
        }
        return propiedades;
    }
}
