package co.edu.liceo.biblioteca.dao;

import co.edu.liceo.biblioteca.conexion.ConexionBD;
import co.edu.liceo.biblioteca.modelo.Usuario;
import co.edu.liceo.biblioteca.util.CifradorContrasenia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla {@code Usuario} usando JDBC.
 *
 * <p>La contraseña nunca se guarda en texto plano: se cifra con
 * {@link CifradorContrasenia} antes del INSERT.</p>
 *
 * @author Laura Daniela Roballo Herrera
 */
public class UsuarioDAO implements CrudDAO<Usuario> {

    private static final String CONSULTA_BASE =
            "SELECT u.IDUsuario, u.Nombre, u.Apellido, u.Correo, u.Telefono, "
            + "       u.FechaRegistro, u.IDTipoUsuario, t.NombreTipo, u.Contrasenia "
            + "FROM Usuario u "
            + "INNER JOIN TipoUsuario t ON t.IDTipoUsuario = u.IDTipoUsuario";

    private static final String SQL_INSERTAR =
            "INSERT INTO Usuario (Nombre, Apellido, Correo, Telefono, FechaRegistro, IDTipoUsuario, Contrasenia) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    // No modifica la contraseña: se cambia en un proceso aparte (recuperación de contraseña)
    private static final String SQL_ACTUALIZAR =
            "UPDATE Usuario SET Nombre = ?, Apellido = ?, Correo = ?, Telefono = ?, IDTipoUsuario = ? "
            + "WHERE IDUsuario = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM Usuario WHERE IDUsuario = ?";

    private static final String SQL_CONTAR = "SELECT COUNT(*) FROM Usuario";

    // ---------- INSERTAR (Create) ----------
    @Override
    public int insertar(Usuario usuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellido());
            sentencia.setString(3, usuario.getCorreo());
            asignarTelefono(sentencia, 4, usuario.getTelefono());
            sentencia.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            sentencia.setInt(6, usuario.getIdTipoUsuario());
            sentencia.setString(7, CifradorContrasenia.cifrar(usuario.getContrasenia()));   // se guarda cifrada
            sentencia.executeUpdate();

            try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                return llavesGeneradas.next() ? llavesGeneradas.getInt(1) : 0;
            }
        }
    }

    // ---------- CONSULTAR TODOS (Read) ----------
    @Override
    public List<Usuario> consultarTodos() throws SQLException {
        String sql = CONSULTA_BASE + " ORDER BY u.Nombre, u.Apellido";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            return leerLista(resultado);
        }
    }

    // ---------- CONSULTAR POR NOMBRE O CORREO (Read - búsqueda) ----------
    public List<Usuario> consultarPorNombreOCorreo(String textoBusqueda) throws SQLException {
        String sql = CONSULTA_BASE
                + " WHERE (u.Nombre + ' ' + u.Apellido) LIKE ? OR u.Correo LIKE ?"
                + " ORDER BY u.Nombre, u.Apellido";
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
    public Usuario consultarPorId(int idUsuario) throws SQLException {
        String sql = CONSULTA_BASE + " WHERE u.IDUsuario = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapearUsuario(resultado) : null;
            }
        }
    }

    // ---------- CONSULTAR POR CORREO (Login y validación de duplicados) ----------
    public Usuario consultarPorCorreo(String correo) throws SQLException {
        String sql = CONSULTA_BASE + " WHERE u.Correo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapearUsuario(resultado) : null;
            }
        }
    }

    // ---------- ACTUALIZAR (Update) ----------
    @Override
    public boolean actualizar(Usuario usuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellido());
            sentencia.setString(3, usuario.getCorreo());
            asignarTelefono(sentencia, 4, usuario.getTelefono());
            sentencia.setInt(5, usuario.getIdTipoUsuario());
            sentencia.setInt(6, usuario.getIdUsuario());
            return sentencia.executeUpdate() > 0;
        }
    }

    // ---------- ELIMINAR (Delete) ----------
    @Override
    public boolean eliminar(int idUsuario) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idUsuario);
            return sentencia.executeUpdate() > 0;
        }
    }

    /** Cantidad de usuarios registrados (tarjeta del Dashboard). */
    public int contar() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next() ? resultado.getInt(1) : 0;
        }
    }

    // ---------- MÉTODOS PRIVADOS DE APOYO ----------
    private void asignarTelefono(PreparedStatement sentencia, int posicion, String telefono) throws SQLException {
        if (telefono == null || telefono.isBlank()) {
            sentencia.setNull(posicion, Types.NVARCHAR);
        } else {
            sentencia.setString(posicion, telefono.trim());
        }
    }

    private List<Usuario> leerLista(ResultSet resultado) throws SQLException {
        List<Usuario> listaUsuarios = new ArrayList<>();
        while (resultado.next()) {
            listaUsuarios.add(mapearUsuario(resultado));
        }
        return listaUsuarios;
    }

    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("IDUsuario"));
        usuario.setNombre(resultado.getString("Nombre"));
        usuario.setApellido(resultado.getString("Apellido"));
        usuario.setCorreo(resultado.getString("Correo"));
        usuario.setTelefono(resultado.getString("Telefono"));
        Timestamp fechaRegistro = resultado.getTimestamp("FechaRegistro");
        usuario.setFechaRegistro(fechaRegistro == null ? null : fechaRegistro.toLocalDateTime());
        usuario.setIdTipoUsuario(resultado.getInt("IDTipoUsuario"));
        usuario.setNombreTipoUsuario(resultado.getString("NombreTipo"));
        usuario.setContrasenia(resultado.getString("Contrasenia"));
        return usuario;
    }
}
