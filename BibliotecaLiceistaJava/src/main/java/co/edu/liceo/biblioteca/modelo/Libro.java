package co.edu.liceo.biblioteca.modelo;

/**
 * Libro del catálogo de la biblioteca. Representa la tabla {@code Libro}.
 *
 * @author Laura Daniela Roballo Herrera
 */
public class Libro {

    private int idLibro;
    private String titulo;
    private String isbn;
    private String edicion;
    private Integer anioPublicacion;      // Integer porque la columna admite NULL
    private String descripcion;
    private int idEditorial;
    private int idCategoria;
    private int idEstadoLibro;

    // No son columnas de la tabla Libro: se llenan con los JOIN para mostrar los nombres
    private String nombreEditorial;
    private String nombreCategoria;
    private String nombreEstadoLibro;

    public Libro() {
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        this.idLibro = idLibro;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getIdEditorial() {
        return idEditorial;
    }

    public void setIdEditorial(int idEditorial) {
        this.idEditorial = idEditorial;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public int getIdEstadoLibro() {
        return idEstadoLibro;
    }

    public void setIdEstadoLibro(int idEstadoLibro) {
        this.idEstadoLibro = idEstadoLibro;
    }

    public String getNombreEditorial() {
        return nombreEditorial;
    }

    public void setNombreEditorial(String nombreEditorial) {
        this.nombreEditorial = nombreEditorial;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getNombreEstadoLibro() {
        return nombreEstadoLibro;
    }

    public void setNombreEstadoLibro(String nombreEstadoLibro) {
        this.nombreEstadoLibro = nombreEstadoLibro;
    }
}
