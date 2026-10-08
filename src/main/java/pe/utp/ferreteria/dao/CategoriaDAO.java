package pe.utp.ferreteria.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.CategoriaDTO;

/**
 * Patrón DAO (interfaz): operaciones de datos sobre la tabla categoria.
 * La implementación JDBC está en dao.impl.CategoriaDAOImpl y la crea DAOFactory.
 */
public interface CategoriaDAO {

    /** Todas las categorías, ordenadas por nombre. */
    List<CategoriaDTO> listar() throws SQLException;

    /** Solo las ACTIVAS (para el select del formulario de productos). */
    List<CategoriaDTO> listarActivas() throws SQLException;

    Optional<CategoriaDTO> buscarPorId(int id) throws SQLException;

    /** true si otra categoría ya usa ese nombre (excluirId = null al registrar). */
    boolean existeNombre(String nombre, Integer excluirId) throws SQLException;

    /** Inserta la categoría y devuelve el id generado. */
    int insertar(CategoriaDTO c) throws SQLException;

    /** Actualiza nombre y descripción (NO el estado). */
    boolean actualizar(CategoriaDTO c) throws SQLException;

    /** ACTIVO / INACTIVO (nunca DELETE: los productos la referencian). */
    boolean cambiarEstado(int id, String estado) throws SQLException;
}
