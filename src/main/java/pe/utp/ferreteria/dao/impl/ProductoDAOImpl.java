package pe.utp.ferreteria.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.ProductoDAO;
import pe.utp.ferreteria.dto.ProductoDTO;

/**
 * Patrón DAO (implementación JDBC para MySQL). Solo hace SQL: sin reglas de negocio.
 * Siempre PreparedStatement con "?" (el texto del buscador nunca se concatena) y try-with-resources.
 */
public class ProductoDAOImpl implements ProductoDAO {

    private static final String SELECT_PRODUCTO =
            "SELECT p.id_producto, p.codigo, p.nombre, p.id_categoria, c.nombre AS nombre_categoria, p.marca, "
            + "p.unidad_medida, p.precio_compra, p.precio_venta, p.stock, p.stock_minimo, p.estado, p.fecha_registro "
            + "FROM producto p JOIN categoria c ON c.id_categoria = p.id_categoria ";

    @Override
    public List<ProductoDTO> listar(String filtro, boolean soloActivos) throws SQLException {
        boolean hayFiltro = filtro != null && !filtro.isBlank();
        StringBuilder sql = new StringBuilder(SELECT_PRODUCTO).append("WHERE 1 = 1 ");
        if (soloActivos) {
            sql.append("AND p.estado = 'ACTIVO' ");
        }
        if (hayFiltro) {
            sql.append("AND (p.codigo LIKE ? OR p.nombre LIKE ?) ");
        }
        sql.append("ORDER BY p.nombre");

        List<ProductoDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            if (hayFiltro) {
                String patron = "%" + filtro.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public Optional<ProductoDTO> buscarPorId(int id) throws SQLException {
        return buscarUno("WHERE p.id_producto = ?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<ProductoDTO> buscarPorCodigo(String codigo) throws SQLException {
        return buscarUno("WHERE p.codigo = ?", ps -> ps.setString(1, codigo));
    }

    @Override
    public boolean existeCodigo(String codigo, Integer excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM producto WHERE codigo = ? AND (? IS NULL OR id_producto <> ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (excluirId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(2, excluirId);
                ps.setInt(3, excluirId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public int insertar(ProductoDTO p) throws SQLException {
        String sql = "INSERT INTO producto (codigo, nombre, id_categoria, marca, unidad_medida, precio_compra, "
                + "precio_venta, stock, stock_minimo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarDatos(ps, p);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    @Override
    public boolean actualizar(ProductoDTO p) throws SQLException {
        String sql = "UPDATE producto SET codigo = ?, nombre = ?, id_categoria = ?, marca = ?, unidad_medida = ?, "
                + "precio_compra = ?, precio_venta = ?, stock = ?, stock_minimo = ? WHERE id_producto = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarDatos(ps, p);
            ps.setInt(10, p.getIdProducto());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean darDeBaja(int id) throws SQLException {
        String sql = "UPDATE producto SET estado = 'BAJA' WHERE id_producto = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<ProductoDTO> listarStockBajo() throws SQLException {
        String sql = SELECT_PRODUCTO + "WHERE p.estado = 'ACTIVO' AND p.stock <= p.stock_minimo ORDER BY p.stock, p.nombre";
        List<ProductoDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public int contarActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM producto WHERE estado = 'ACTIVO'";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public boolean descontarStock(Connection cn, int idProducto, int cantidad) throws SQLException {
        // Valida y descuenta a la vez: segura aunque dos vendedores vendan el mismo producto al mismo tiempo.
        String sql = "UPDATE producto SET stock = stock - ? WHERE id_producto = ? AND estado = 'ACTIVO' AND stock >= ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {   // la conexión NO se cierra aquí
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean aumentarStock(Connection cn, int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE producto SET stock = stock + ? WHERE id_producto = ? AND estado = 'ACTIVO'";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {   // la conexión NO se cierra aquí
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- apoyo

    @FunctionalInterface
    private interface Parametros {
        void asignar(PreparedStatement ps) throws SQLException;
    }

    private Optional<ProductoDTO> buscarUno(String condicion, Parametros parametros) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_PRODUCTO + condicion)) {
            parametros.asignar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /** Parámetros 1 a 9 comunes a INSERT y UPDATE. */
    private void asignarDatos(PreparedStatement ps, ProductoDTO p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getNombre());
        ps.setInt(3, p.getIdCategoria());
        ps.setString(4, p.getMarca());
        ps.setString(5, p.getUnidadMedida());
        ps.setBigDecimal(6, p.getPrecioCompra());
        ps.setBigDecimal(7, p.getPrecioVenta());
        ps.setInt(8, p.getStock());
        ps.setInt(9, p.getStockMinimo());
    }

    /** Convierte la fila actual del ResultSet en un ProductoDTO. */
    private ProductoDTO mapear(ResultSet rs) throws SQLException {
        ProductoDTO p = new ProductoDTO();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setNombreCategoria(rs.getString("nombre_categoria"));
        p.setMarca(rs.getString("marca"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setStock(rs.getInt("stock"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setEstado(rs.getString("estado"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        p.setFechaRegistro(fecha == null ? null : fecha.toLocalDateTime());
        return p;
    }
}
