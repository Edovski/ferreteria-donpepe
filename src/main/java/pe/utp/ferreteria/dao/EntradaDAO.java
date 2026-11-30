package pe.utp.ferreteria.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.DetalleEntradaDTO;
import pe.utp.ferreteria.dto.EntradaDTO;

/**
 * Patrón DAO (interfaz): operaciones sobre entrada y detalle_entrada. Implementación: dao.impl.EntradaDAOImpl.
 * Los métodos que reciben "Connection cn" participan en la transacción que maneja EntradaFacade.
 */
public interface EntradaDAO {

    // ---- Transaccionales (usan la conexión de la Fachada)

    /** Inserta la cabecera y devuelve el id generado. */
    int insertar(Connection cn, EntradaDTO e) throws SQLException;

    void insertarDetalle(Connection cn, int idEntrada, DetalleEntradaDTO d) throws SQLException;

    // ---- Consultas

    /** Entradas entre dos fechas (sin detalles), las más recientes primero. */
    List<EntradaDTO> listar(LocalDate desde, LocalDate hasta) throws SQLException;

    /** Cabecera + lista de detalles. */
    Optional<EntradaDTO> buscarPorIdConDetalle(int idEntrada) throws SQLException;
}
