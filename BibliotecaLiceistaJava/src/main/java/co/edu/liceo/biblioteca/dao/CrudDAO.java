package co.edu.liceo.biblioteca.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato común de las operaciones CRUD que implementa cada clase DAO.
 *
 * <ul>
 *   <li><b>C</b>reate  → {@link #insertar(Object)}</li>
 *   <li><b>R</b>ead    → {@link #consultarTodos()} y {@link #consultarPorId(int)}</li>
 *   <li><b>U</b>pdate  → {@link #actualizar(Object)}</li>
 *   <li><b>D</b>elete  → {@link #eliminar(int)}</li>
 * </ul>
 *
 * @param <T> clase del modelo que maneja el DAO
 * @author Laura Daniela Roballo Herrera
 */
public interface CrudDAO<T> {

    /** Inserta el registro y devuelve el identificador generado por la base de datos. */
    int insertar(T entidad) throws SQLException;

    /** Consulta todos los registros de la tabla. */
    List<T> consultarTodos() throws SQLException;

    /** Consulta un registro por su llave primaria; devuelve {@code null} si no existe. */
    T consultarPorId(int id) throws SQLException;

    /** Actualiza el registro; devuelve {@code true} si se modificó alguna fila. */
    boolean actualizar(T entidad) throws SQLException;

    /** Elimina el registro; devuelve {@code true} si se borró alguna fila. */
    boolean eliminar(int id) throws SQLException;
}
