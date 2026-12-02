package co.edu.liceo.biblioteca.modelo;

/**
 * Editorial de un libro. Representa la tabla {@code Editorial}.
 *
 * @author Laura Daniela Roballo Herrera
 */
public class Editorial {

    private int idEditorial;
    private String nombreEditorial;

    public Editorial() {
    }

    public Editorial(int idEditorial, String nombreEditorial) {
        this.idEditorial = idEditorial;
        this.nombreEditorial = nombreEditorial;
    }

    public int getIdEditorial() {
        return idEditorial;
    }

    public void setIdEditorial(int idEditorial) {
        this.idEditorial = idEditorial;
    }

    public String getNombreEditorial() {
        return nombreEditorial;
    }

    public void setNombreEditorial(String nombreEditorial) {
        this.nombreEditorial = nombreEditorial;
    }
}
