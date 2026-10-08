package pe.utp.ferreteria.dao.impl;

import java.math.BigDecimal;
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
import pe.utp.ferreteria.dao.VentaDAO;
import pe.utp.ferreteria.dto.DetalleVentaDTO;
import pe.utp.ferreteria.dto.VentaDTO;

/**
 * Patrón DAO (implementación JDBC para MySQL). Solo SQL: la transacción la controla VentaFacade.
 */
public class VentaDAOImpl implements VentaDAO {

    private static final String SELECT_VENTA =
            "SELECT v.id_venta, v.numero_comprobante, v.id_cliente, c.nombre AS nombre_cliente, "
            + "CONCAT(c.tipo_documento, ' ', c.numero_documento) AS documento_cliente, v.id_usuario, "
            + "CONCAT(u.nombres, ' ', u.apellidos) AS nombre_vendedor, v.fecha, v.subtotal, v.igv, v.total, v.estado "
            + "FROM venta v JOIN cliente c ON c.id_cliente = v.id_cliente JOIN usuario u ON u.id_usuario = v.id_usuario ";

    // ---------------------------------------------------------------- transaccionales

    @Override
    public int insertar(Connection cn, VentaDTO v) throws SQLException {
        String sql = "INSERT INTO venta (id_cliente, id_usuario, subtotal, igv, total) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getIdCliente());
            ps.setInt(2, v.getIdUsuario());
            ps.setBigDecimal(3, v.getSubtotal());
            ps.setBigDecimal(4, v.getIgv());
            ps.setBigDecimal(5, v.getTotal());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    @Override
    public void asignarComprobante(Connection cn, int idVenta, String numero) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE venta SET numero_comprobante = ? WHERE id_venta = ?")) {
            ps.setString(1, numero);
            ps.setInt(2, idVenta);
            ps.executeUpdate();
        }
    }

    @Override
    public void insertarDetalle(Connection cn, int idVenta, DetalleVentaDTO d) throws SQLException {
        String sql = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.setInt(2, d.getIdProducto());
            ps.setInt(3, d.getCantidad());
            ps.setBigDecimal(4, d.getPrecioUnitario());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    // ---------------------------------------------------------------- consultas

    @Override
    public List<VentaDTO> listar(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = SELECT_VENTA + "WHERE DATE(v.fecha) BETWEEN ? AND ? ORDER BY v.fecha DESC, v.id_venta DESC";
        List<VentaDTO> lista = new ArrayList<>();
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
    public Optional<VentaDTO> buscarPorIdConDetalle(int idVenta) throws SQLException {
        String sqlDetalle = "SELECT d.id_detalle_venta, d.id_venta, d.id_producto, p.codigo, p.nombre, d.cantidad, "
                + "d.precio_unitario, d.subtotal FROM detalle_venta d JOIN producto p ON p.id_producto = d.id_producto "
                + "WHERE d.id_venta = ? ORDER BY d.id_detalle_venta";
        try (Connection cn = ConexionBD.getInstancia().getConexion()) {
            VentaDTO venta;
            try (PreparedStatement ps = cn.prepareStatement(SELECT_VENTA + "WHERE v.id_venta = ?")) {
                ps.setInt(1, idVenta);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    venta = mapear(rs);
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(sqlDetalle)) {
                ps.setInt(1, idVenta);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        DetalleVentaDTO d = new DetalleVentaDTO();
                        d.setIdDetalleVenta(rs.getInt("id_detalle_venta"));
                        d.setIdVenta(rs.getInt("id_venta"));
                        d.setIdProducto(rs.getInt("id_producto"));
                        d.setCodigoProducto(rs.getString("codigo"));
                        d.setNombreProducto(rs.getString("nombre"));
                        d.setCantidad(rs.getInt("cantidad"));
                        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                        d.setSubtotal(rs.getBigDecimal("subtotal"));
                        venta.getDetalles().add(d);
                    }
                }
            }
            return Optional.of(venta);
        }
    }

    @Override
    public int contarVentasDelDia() throws SQLException {
        String sql = "SELECT COUNT(*) FROM venta WHERE DATE(fecha) = CURDATE() AND estado = 'CONFIRMADA'";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public BigDecimal montoVentasDelDia() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM venta WHERE DATE(fecha) = CURDATE() AND estado = 'CONFIRMADA'";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    private VentaDTO mapear(ResultSet rs) throws SQLException {
        VentaDTO v = new VentaDTO();
        v.setIdVenta(rs.getInt("id_venta"));
        v.setNumeroComprobante(rs.getString("numero_comprobante"));
        v.setIdCliente(rs.getInt("id_cliente"));
        v.setNombreCliente(rs.getString("nombre_cliente"));
        v.setDocumentoCliente(rs.getString("documento_cliente"));
        v.setIdUsuario(rs.getInt("id_usuario"));
        v.setNombreVendedor(rs.getString("nombre_vendedor"));
        v.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        v.setSubtotal(rs.getBigDecimal("subtotal"));
        v.setIgv(rs.getBigDecimal("igv"));
        v.setTotal(rs.getBigDecimal("total"));
        v.setEstado(rs.getString("estado"));
        return v;
    }
}
