package pe.utp.ferreteria.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.EntradaDAO;
import pe.utp.ferreteria.dto.DetalleEntradaDTO;
import pe.utp.ferreteria.dto.EntradaDTO;

/**
 * Patrón DAO (implementación JDBC para MySQL). Solo SQL: la transacción la controla EntradaFacade.
 */
public class EntradaDAOImpl implements EntradaDAO {

    private static final String SELECT_ENTRADA =
            "SELECT e.id_entrada, e.id_proveedor, pr.ruc, pr.razon_social, e.id_usuario, "
            + "CONCAT(u.nombres, ' ', u.apellidos) AS nombre_usuario, e.nro_documento, e.fecha, e.total "
            + "FROM entrada e JOIN proveedor pr ON pr.id_proveedor = e.id_proveedor "
            + "JOIN usuario u ON u.id_usuario = e.id_usuario ";

    // ---------------------------------------------------------------- transaccionales

    @Override
    public int insertar(Connection cn, EntradaDTO e) throws SQLException {
        String sql = "INSERT INTO entrada (id_proveedor, id_usuario, nro_documento, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getIdProveedor());
            ps.setInt(2, e.getIdUsuario());
            ps.setString(3, e.getNroDocumento());
            ps.setBigDecimal(4, e.getTotal());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    @Override
    public void insertarDetalle(Connection cn, int idEntrada, DetalleEntradaDTO d) throws SQLException {
        String sql = "INSERT INTO detalle_entrada (id_entrada, id_producto, cantidad, costo_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEntrada);
            ps.setInt(2, d.getIdProducto());
            ps.setInt(3, d.getCantidad());
            ps.setBigDecimal(4, d.getCostoUnitario());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    // ---------------------------------------------------------------- consultas

    @Override
    public List<EntradaDTO> listar(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = SELECT_ENTRADA + "WHERE DATE(e.fecha) BETWEEN ? AND ? ORDER BY e.fecha DESC, e.id_entrada DESC";
        List<EntradaDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setObject(1, desde);
            ps.setObject(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public Optional<EntradaDTO> buscarPorIdConDetalle(int idEntrada) throws SQLException {
        String sqlDetalle = "SELECT d.id_detalle_entrada, d.id_entrada, d.id_producto, p.codigo, p.nombre, d.cantidad, "
                + "d.costo_unitario, d.subtotal FROM detalle_entrada d JOIN producto p ON p.id_producto = d.id_producto "
                + "WHERE d.id_entrada = ? ORDER BY d.id_detalle_entrada";
        try (Connection cn = ConexionBD.getInstancia().getConexion()) {
            EntradaDTO entrada;
            try (PreparedStatement ps = cn.prepareStatement(SELECT_ENTRADA + "WHERE e.id_entrada = ?")) {
                ps.setInt(1, idEntrada);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    entrada = mapear(rs);
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(sqlDetalle)) {
                ps.setInt(1, idEntrada);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        DetalleEntradaDTO d = new DetalleEntradaDTO();
                        d.setIdDetalleEntrada(rs.getInt("id_detalle_entrada"));
                        d.setIdEntrada(rs.getInt("id_entrada"));
                        d.setIdProducto(rs.getInt("id_producto"));
                        d.setCodigoProducto(rs.getString("codigo"));
                        d.setNombreProducto(rs.getString("nombre"));
                        d.setCantidad(rs.getInt("cantidad"));
                        d.setCostoUnitario(rs.getBigDecimal("costo_unitario"));
                        d.setSubtotal(rs.getBigDecimal("subtotal"));
                        entrada.getDetalles().add(d);
                    }
                }
            }
            return Optional.of(entrada);
        }
    }

    private EntradaDTO mapear(ResultSet rs) throws SQLException {
        EntradaDTO e = new EntradaDTO();
        e.setIdEntrada(rs.getInt("id_entrada"));
        e.setIdProveedor(rs.getInt("id_proveedor"));
        e.setRucProveedor(rs.getString("ruc"));
        e.setRazonSocialProveedor(rs.getString("razon_social"));
        e.setIdUsuario(rs.getInt("id_usuario"));
        e.setNombreUsuario(rs.getString("nombre_usuario"));
        e.setNroDocumento(rs.getString("nro_documento"));
        e.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        e.setTotal(rs.getBigDecimal("total"));
        return e;
    }
}
