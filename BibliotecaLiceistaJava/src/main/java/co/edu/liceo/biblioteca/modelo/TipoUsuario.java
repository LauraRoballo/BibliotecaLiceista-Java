package co.edu.liceo.biblioteca.modelo;

/**
 * Rol de un usuario (Administrador, Bibliotecario, Alumno, Docente).
 * Representa la tabla {@code TipoUsuario}.
 *
 * @author Laura Daniela Roballo Herrera
 */
public class TipoUsuario {

    private int idTipoUsuario;
    private String nombreTipo;
    private int maxLibros;

    public TipoUsuario() {
    }

    public TipoUsuario(int idTipoUsuario, String nombreTipo, int maxLibros) {
        this.idTipoUsuario = idTipoUsuario;
        this.nombreTipo = nombreTipo;
        this.maxLibros = maxLibros;
    }

    public int getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(int idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public int getMaxLibros() {
        return maxLibros;
    }

    public void setMaxLibros(int maxLibros) {
        this.maxLibros = maxLibros;
    }
}
