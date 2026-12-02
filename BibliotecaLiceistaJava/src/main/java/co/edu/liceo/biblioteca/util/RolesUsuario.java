package co.edu.liceo.biblioteca.util;

/**
 * Nombres de los roles tal como están en la columna {@code NombreTipo} de la tabla {@code TipoUsuario}.
 * Si en la base de datos se escriben distinto, solo se cambian aquí.
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class RolesUsuario {

    public static final String ADMINISTRADOR = "Administrador";
    public static final String BIBLIOTECARIO = "Bibliotecario";
    public static final String ALUMNO = "Alumno";
    public static final String DOCENTE = "Docente";

    private RolesUsuario() {
    }
}
