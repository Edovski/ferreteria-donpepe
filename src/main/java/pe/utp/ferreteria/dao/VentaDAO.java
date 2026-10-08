package pe.utp.ferreteria.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.DetalleVentaDTO;
import pe.utp.ferreteria.dto.VentaDTO;

/**
 * Patrón DAO (interfaz): operaciones sobre venta y detalle_venta. Implementación: dao.impl.VentaDAOImpl.
 * Los métodos que reciben "Connection cn" NO abren ni cierran la conexión: participan en la transacción
 * que maneja VentaFacade (commit / rollback).
 */
public interface VentaDAO {

    // ---- Transaccionales (usan la conexión de la Fachada)

    /** Inserta la cabecera (numero_comprobante NULL) y devuelve el id generado. */
    int insertar(Connection cn, VentaDTO v) throws SQLException;

    void asignarComprobante(Connection cn, int idVenta, String numero) throws SQLException;

    void insertarDetalle(Connection cn, int idVenta, DetalleVentaDTO d) throws SQLException;

    // ---- Consultas

    /** Ventas entre dos fechas (sin detalles), las más recientes primero. */
    List<VentaDTO> listar(LocalDate desde, LocalDate hasta) throws SQLException;

    /** Cabecera + lista de detalles. */
    Optional<VentaDTO> buscarPorIdConDetalle(int idVenta) throws SQLException;

    /** Ventas CONFIRMADAS de hoy. */
    int contarVentasDelDia() throws SQLException;

    /** Suma del total de las ventas CONFIRMADAS de hoy (0 si no hay). */
    BigDecimal montoVentasDelDia() throws SQLException;
}
