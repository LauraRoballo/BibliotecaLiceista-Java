package co.edu.liceo.biblioteca.dao;

import co.edu.liceo.biblioteca.conexion.ConexionBD;
import co.edu.liceo.biblioteca.modelo.Libro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla {@code Libro} usando JDBC.
 *
 * <p>Todas las sentencias usan {@link PreparedStatement} con parámetros {@code ?}
 * para evitar inyección SQL, y cierran conexión, sentencia y resultado con
 * <i>try-with-resources</i>.</p>
 *
 * @author Laura Daniela Roballo Herrera
 */
public class LibroDAO implements CrudDAO<Libro> {

    private static final String CONSULTA_BASE =
            "SELECT l.IDLibro, l.Titulo, l.ISBN, l.Edicion, l.AnioPublicacion, l.Descripcion, "
            + "       l.IDEditorial, l.IDCategoria, l.IDEstadoLibro, "
            + "       e.NombreEditorial, c.NombreCategoria, el.NombreEstado "
            + "FROM Libro l "
            + "INNER JOIN Editorial e ON e.IDEditorial = l.IDEditorial "
            + "INNER JOIN Categoria c ON c.IDCategoria = l.IDCategoria "
            + "INNER JOIN EstadoLibro el ON el.IDEstadoLibro = l.IDEstadoLibro";

    private static final String SQL_INSERTAR =
            "INSERT INTO Libro (Titulo, ISBN, Edicion, AnioPublicacion, Descripcion, "
            + "IDEditorial, IDCategoria, IDEstadoLibro) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE Libro SET Titulo = ?, ISBN = ?, Edicion = ?, AnioPublicacion = ?, Descripcion = ?, "
            + "IDEditorial = ?, IDCategoria = ?, IDEstadoLibro = ? WHERE IDLibro = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM Libro WHERE IDLibro = ?";

    private static final String SQL_CONTAR = "SELECT COUNT(*) FROM Libro";

    // ---------- INSERTAR (Create) ----------
    @Override
    public int insertar(Libro libro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(sentencia, libro);
            sentencia.executeUpdate();

            try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                return llavesGeneradas.next() ? llavesGeneradas.getInt(1) : 0;
            }
        }
    }

    // ---------- CONSULTAR TODOS (Read) ----------
    @Override
    public List<Libro> consultarTodos() throws SQLException {
        String sql = CONSULTA_BASE + " ORDER BY l.Titulo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            return leerLista(resultado);
        }
    }

    // ---------- CONSULTAR POR TÍTULO O ISBN (Read - búsqueda) ----------
    public List<Libro> consultarPorTituloOIsbn(String textoBusqueda) throws SQLException {
        String sql = CONSULTA_BASE + " WHERE l.Titulo LIKE ? OR l.ISBN LIKE ? ORDER BY l.Titulo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            String patronBusqueda = "%" + textoBusqueda + "%";
            sentencia.setString(1, patronBusqueda);
            sentencia.setString(2, patronBusqueda);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return leerLista(resultado);
            }
        }
    }

    // ---------- CONSULTAR POR ID (Read) ----------
    @Override
    public Libro consultarPorId(int idLibro) throws SQLException {
        String sql = CONSULTA_BASE + " WHERE l.IDLibro = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idLibro);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapearLibro(resultado) : null;
            }
        }
    }

    // ---------- ACTUALIZAR (Update) ----------
    @Override
    public boolean actualizar(Libro libro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarParametros(sentencia, libro);
            sentencia.setInt(9, libro.getIdLibro());
            return sentencia.executeUpdate() > 0;
        }
    }

    // ---------- ELIMINAR (Delete) ----------
    @Override
    public boolean eliminar(int idLibro) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idLibro);
            return sentencia.executeUpdate() > 0;
        }
    }

    /** Cantidad de libros registrados (tarjeta del Dashboard). */
    public int contar() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next() ? resultado.getInt(1) : 0;
        }
    }

    // ---------- MÉTODOS PRIVADOS DE APOYO ----------
    private void asignarParametros(PreparedStatement sentencia, Libro libro) throws SQLException {
        sentencia.setString(1, libro.getTitulo());
        asignarTextoOpcional(sentencia, 2, libro.getIsbn());
        asignarTextoOpcional(sentencia, 3, libro.getEdicion());
        if (libro.getAnioPublicacion() == null) {
            sentencia.setNull(4, Types.INTEGER);
        } else {
            sentencia.setInt(4, libro.getAnioPublicacion());
        }
        asignarTextoOpcional(sentencia, 5, libro.getDescripcion());
        sentencia.setInt(6, libro.getIdEditorial());
        sentencia.setInt(7, libro.getIdCategoria());
        sentencia.setInt(8, libro.getIdEstadoLibro());
    }

    private void asignarTextoOpcional(PreparedStatement sentencia, int posicion, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            sentencia.setNull(posicion, Types.NVARCHAR);
        } else {
            sentencia.setString(posicion, valor.trim());
        }
    }

    private List<Libro> leerLista(ResultSet resultado) throws SQLException {
        List<Libro> listaLibros = new ArrayList<>();
        while (resultado.next()) {
            listaLibros.add(mapearLibro(resultado));
        }
        return listaLibros;
    }

    private Libro mapearLibro(ResultSet resultado) throws SQLException {
        Libro libro = new Libro();
        libro.setIdLibro(resultado.getInt("IDLibro"));
        libro.setTitulo(resultado.getString("Titulo"));
        libro.setIsbn(resultado.getString("ISBN"));
        libro.setEdicion(resultado.getString("Edicion"));
        int anioPublicacion = resultado.getInt("AnioPublicacion");
        libro.setAnioPublicacion(resultado.wasNull() ? null : anioPublicacion);
        libro.setDescripcion(resultado.getString("Descripcion"));
        libro.setIdEditorial(resultado.getInt("IDEditorial"));
        libro.setIdCategoria(resultado.getInt("IDCategoria"));
        libro.setIdEstadoLibro(resultado.getInt("IDEstadoLibro"));
        libro.setNombreEditorial(resultado.getString("NombreEditorial"));
        libro.setNombreCategoria(resultado.getString("NombreCategoria"));
        libro.setNombreEstadoLibro(resultado.getString("NombreEstado"));
        return libro;
    }
}
