package pe.utp.ferreteria.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.ProveedorDTO;

/**
 * Patrón DAO (interfaz): operaciones de datos sobre la tabla proveedor.
 * La implementación JDBC está en dao.impl.ProveedorDAOImpl y la crea DAOFactory.
 */
public interface ProveedorDAO {

    /** Todos los proveedores, ordenados por razón social. */
    List<ProveedorDTO> listar() throws SQLException;

    /** Solo los ACTIVOS (para el combo de la nueva entrada). */
    List<ProveedorDTO> listarActivos() throws SQLException;

    Optional<ProveedorDTO> buscarPorId(int id) throws SQLException;

    /** true si otro proveedor ya usa ese RUC (excluirId = null al registrar). */
    boolean existeRuc(String ruc, Integer excluirId) throws SQLException;

    /** Inserta el proveedor y devuelve el id generado. */
    int insertar(ProveedorDTO p) throws SQLException;

    /** Actualiza los datos (NO el estado). */
    boolean actualizar(ProveedorDTO p) throws SQLException;

    /** ACTIVO / INACTIVO (nunca DELETE: las entradas lo referencian). */
    boolean cambiarEstado(int id, String estado) throws SQLException;
}
