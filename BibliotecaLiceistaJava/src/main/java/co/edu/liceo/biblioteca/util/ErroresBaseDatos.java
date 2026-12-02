package co.edu.liceo.biblioteca.util;

import java.sql.SQLException;

/**
 * Interpretación de los códigos de error que devuelve SQL Server por JDBC.
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class ErroresBaseDatos {

    /** Código 547 de SQL Server: conflicto con una restricción FOREIGN KEY. */
    private static final int CODIGO_LLAVE_FORANEA = 547;

    /** Códigos 2601 y 2627 de SQL Server: valor duplicado en un índice único. */
    private static final int CODIGO_INDICE_UNICO = 2601;
    private static final int CODIGO_LLAVE_UNICA = 2627;

    private ErroresBaseDatos() {
    }

    public static boolean esViolacionLlaveForanea(SQLException error) {
        return error.getErrorCode() == CODIGO_LLAVE_FORANEA;
    }

    public static boolean esValorDuplicado(SQLException error) {
        return error.getErrorCode() == CODIGO_INDICE_UNICO || error.getErrorCode() == CODIGO_LLAVE_UNICA;
    }
}
