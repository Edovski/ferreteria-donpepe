package pe.utp.ferreteria.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.ProveedorDAO;
import pe.utp.ferreteria.dto.ProveedorDTO;

/**
 * Patrón DAO (implementación JDBC para MySQL). Solo hace SQL: sin reglas de negocio.
 * Siempre PreparedStatement con "?" y try-with-resources.
 */
public class ProveedorDAOImpl implements ProveedorDAO {

    private static final String SELECT_PROVEEDOR =
            "SELECT id_proveedor, ruc, razon_social, telefono, email, direccion, estado FROM proveedor ";

    @Override
    public List<ProveedorDTO> listar() throws SQLException {
        return consultar(SELECT_PROVEEDOR + "ORDER BY razon_social");
    }

    @Override
    public List<ProveedorDTO> listarActivos() throws SQLException {
        return consultar(SELECT_PROVEEDOR + "WHERE estado = 'ACTIVO' ORDER BY razon_social");
    }

    @Override
    public Optional<ProveedorDTO> buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_PROVEEDOR + "WHERE id_proveedor = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public boolean existeRuc(String ruc, Integer excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM proveedor WHERE ruc = ? AND (? IS NULL OR id_proveedor <> ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, ruc);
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
    public int insertar(ProveedorDTO p) throws SQLException {
        String sql = "INSERT INTO proveedor (ruc, razon_social, telefono, email, direccion) VALUES (?, ?, ?, ?, ?)";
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
    public boolean actualizar(ProveedorDTO p) throws SQLException {
        String sql = "UPDATE proveedor SET ruc = ?, razon_social = ?, telefono = ?, email = ?, direccion = ? "
                + "WHERE id_proveedor = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarDatos(ps, p);
            ps.setInt(6, p.getIdProveedor());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean cambiarEstado(int id, String estado) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement("UPDATE proveedor SET estado = ? WHERE id_proveedor = ?")) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    // ---------------------------------------------------------------- apoyo

    private List<ProveedorDTO> consultar(String sql) throws SQLException {
        List<ProveedorDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private void asignarDatos(PreparedStatement ps, ProveedorDTO p) throws SQLException {
        ps.setString(1, p.getRuc());
        ps.setString(2, p.getRazonSocial());
        ps.setString(3, p.getTelefono());
        ps.setString(4, p.getEmail());
        ps.setString(5, p.getDireccion());
    }

    private ProveedorDTO mapear(ResultSet rs) throws SQLException {
        ProveedorDTO p = new ProveedorDTO();
        p.setIdProveedor(rs.getInt("id_proveedor"));
        p.setRuc(rs.getString("ruc"));
        p.setRazonSocial(rs.getString("razon_social"));
        p.setTelefono(rs.getString("telefono"));
        p.setEmail(rs.getString("email"));
        p.setDireccion(rs.getString("direccion"));
        p.setEstado(rs.getString("estado"));
        return p;
    }
}
