package pe.utp.ferreteria.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.ProductoDTO;

/**
 * Patrón DAO (interfaz): operaciones de datos sobre la tabla producto.
 * La implementación JDBC está en dao.impl.ProductoDAOImpl y la crea DAOFactory.
 */
public interface ProductoDAO {

    /**
     * Productos con el nombre de su categoría, ordenados por nombre.
     * filtro null o vacío = todos; si no, busca en código o nombre. soloActivos = sin los dados de baja.
     */
    List<ProductoDTO> listar(String filtro, boolean soloActivos) throws SQLException;

    Optional<ProductoDTO> buscarPorId(int id) throws SQLException;

    Optional<ProductoDTO> buscarPorCodigo(String codigo) throws SQLException;

    /** RN01: true si otro producto ya usa ese código (excluirId = null al registrar). */
    boolean existeCodigo(String codigo, Integer excluirId) throws SQLException;

    /** Inserta el producto y devuelve el id generado. */
    int insertar(ProductoDTO p) throws SQLException;

    /** Actualiza los datos del producto (NO cambia el estado). */
    boolean actualizar(ProductoDTO p) throws SQLException;

    /** Baja lógica: estado = 'BAJA'. Nunca DELETE (las ventas antiguas lo referencian). */
    boolean darDeBaja(int id) throws SQLException;

    /** RN09: productos activos con stock menor o igual al mínimo. */
    List<ProductoDTO> listarStockBajo() throws SQLException;

    int contarActivos() throws SQLException;

    /**
     * Transaccional (recibe la conexión de la Fachada, no la abre ni la cierra).
     * Valida y descuenta en una sola sentencia; false = no había stock suficiente (RN06).
     */
    boolean descontarStock(Connection cn, int idProducto, int cantidad) throws SQLException;

    /**
     * Transaccional (RN04): suma la cantidad que ingresa al almacén. Solo productos ACTIVOS;
     * false = el producto no existe o está dado de baja.
     */
    boolean aumentarStock(Connection cn, int idProducto, int cantidad) throws SQLException;
}
