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
import pe.utp.ferreteria.dao.CategoriaDAO;
import pe.utp.ferreteria.dto.CategoriaDTO;

/**
 * Patrón DAO (implementación JDBC para MySQL). Solo hace SQL: sin reglas de negocio.
 * Siempre PreparedStatement con "?" y try-with-resources.
 */
public class CategoriaDAOImpl implements CategoriaDAO {

    private static final String SELECT_CATEGORIA =
            "SELECT id_categoria, nombre, descripcion, estado FROM categoria ";

    @Override
    public List<CategoriaDTO> listar() throws SQLException {
        return consultar(SELECT_CATEGORIA + "ORDER BY nombre");
    }

    @Override
    public List<CategoriaDTO> listarActivas() throws SQLException {
        return consultar(SELECT_CATEGORIA + "WHERE estado = 'ACTIVO' ORDER BY nombre");
    }

    @Override
    public Optional<CategoriaDTO> buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_CATEGORIA + "WHERE id_categoria = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public boolean existeNombre(String nombre, Integer excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM categoria WHERE nombre = ? AND (? IS NULL OR id_categoria <> ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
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
    public int insertar(CategoriaDTO c) throws SQLException {
        String sql = "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    @Override
    public boolean actualizar(CategoriaDTO c) throws SQLException {
        String sql = "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id_categoria = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setInt(3, c.getIdCategoria());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean cambiarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE categoria SET estado = ? WHERE id_categoria = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    private List<CategoriaDTO> consultar(String sql) throws SQLException {
        List<CategoriaDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Convierte la fila actual del ResultSet en un CategoriaDTO. */
    private CategoriaDTO mapear(ResultSet rs) throws SQLException {
        CategoriaDTO c = new CategoriaDTO();
        c.setIdCategoria(rs.getInt("id_categoria"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setEstado(rs.getString("estado"));
        return c;
    }
}
