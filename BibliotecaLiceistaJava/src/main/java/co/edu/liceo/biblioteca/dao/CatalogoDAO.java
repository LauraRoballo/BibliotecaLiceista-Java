package co.edu.liceo.biblioteca.dao;

import co.edu.liceo.biblioteca.conexion.ConexionBD;
import co.edu.liceo.biblioteca.modelo.Categoria;
import co.edu.liceo.biblioteca.modelo.Editorial;
import co.edu.liceo.biblioteca.modelo.EstadoLibro;
import co.edu.liceo.biblioteca.modelo.TipoUsuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas de las tablas de apoyo que llenan las listas desplegables de los formularios:
 * {@code Editorial}, {@code Categoria}, {@code EstadoLibro} y {@code TipoUsuario}.
 *
 * @author Laura Daniela Roballo Herrera
 */
public class CatalogoDAO {

    private static final String SQL_EDITORIALES =
            "SELECT IDEditorial, NombreEditorial FROM Editorial ORDER BY NombreEditorial";
    private static final String SQL_CATEGORIAS =
            "SELECT IDCategoria, NombreCategoria, Descripcion FROM Categoria ORDER BY NombreCategoria";
    private static final String SQL_ESTADOS_LIBRO =
            "SELECT IDEstadoLibro, NombreEstado, Descripcion FROM EstadoLibro ORDER BY NombreEstado";
    private static final String SQL_TIPOS_USUARIO =
            "SELECT IDTipoUsuario, NombreTipo, MaxLibros FROM TipoUsuario ORDER BY NombreTipo";

    public List<Editorial> consultarEditoriales() throws SQLException {
        List<Editorial> listaEditoriales = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_EDITORIALES);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                listaEditoriales.add(new Editorial(
                        resultado.getInt("IDEditorial"),
                        resultado.getString("NombreEditorial")));
            }
        }
        return listaEditoriales;
    }

    public List<Categoria> consultarCategorias() throws SQLException {
        List<Categoria> listaCategorias = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CATEGORIAS);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                listaCategorias.add(new Categoria(
                        resultado.getInt("IDCategoria"),
                        resultado.getString("NombreCategoria"),
                        resultado.getString("Descripcion")));
            }
        }
        return listaCategorias;
    }

    public List<EstadoLibro> consultarEstadosLibro() throws SQLException {
        List<EstadoLibro> listaEstados = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ESTADOS_LIBRO);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                listaEstados.add(new EstadoLibro(
                        resultado.getInt("IDEstadoLibro"),
                        resultado.getString("NombreEstado"),
                        resultado.getString("Descripcion")));
            }
        }
        return listaEstados;
    }

    public List<TipoUsuario> consultarTiposUsuario() throws SQLException {
        List<TipoUsuario> listaTipos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_TIPOS_USUARIO);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                listaTipos.add(new TipoUsuario(
                        resultado.getInt("IDTipoUsuario"),
                        resultado.getString("NombreTipo"),
                        resultado.getInt("MaxLibros")));
            }
        }
        return listaTipos;
    }
}
