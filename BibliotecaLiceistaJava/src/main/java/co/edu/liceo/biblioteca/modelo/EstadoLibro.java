package co.edu.liceo.biblioteca.modelo;

/**
 * Estado de un libro en el catálogo (Disponible, Prestado, Reservado, En reparación...).
 * Representa la tabla {@code EstadoLibro}.
 *
 * @author Laura Daniela Roballo Herrera
 */
public class EstadoLibro {

    private int idEstadoLibro;
    private String nombreEstado;
    private String descripcion;

    public EstadoLibro() {
    }

    public EstadoLibro(int idEstadoLibro, String nombreEstado, String descripcion) {
        this.idEstadoLibro = idEstadoLibro;
        this.nombreEstado = nombreEstado;
        this.descripcion = descripcion;
    }

    public int getIdEstadoLibro() {
        return idEstadoLibro;
    }

    public void setIdEstadoLibro(int idEstadoLibro) {
        this.idEstadoLibro = idEstadoLibro;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
