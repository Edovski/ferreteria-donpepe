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
import pe.utp.ferreteria.dao.UsuarioDAO;
import pe.utp.ferreteria.dto.RolDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.util.Roles;

/**
 * Patrón DAO (implementación JDBC para MySQL). Solo hace SQL: sin reglas de negocio.
 * Siempre PreparedStatement con "?" (evita inyección SQL) y try-with-resources (cierra la conexión).
 */
public class UsuarioDAOImpl implements UsuarioDAO {

    /** Columnas comunes: nunca se lee password_hash hacia el DTO. */
    private static final String SELECT_USUARIO =
            "SELECT u.id_usuario, u.nombres, u.apellidos, u.username, u.id_rol, r.nombre AS nombre_rol, "
            + "u.estado, u.fecha_registro "
            + "FROM usuario u JOIN rol r ON r.id_rol = u.id_rol ";

    @Override
    public Optional<UsuarioDTO> buscarPorCredenciales(String username, String passwordHash) throws SQLException {
        String sql = SELECT_USUARIO + "WHERE u.username = ? AND u.password_hash = ? AND u.estado = 'ACTIVO'";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<UsuarioDTO> listar() throws SQLException {
        String sql = SELECT_USUARIO + "ORDER BY u.apellidos, u.nombres";
        List<UsuarioDTO> lista = new ArrayList<>();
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
    public Optional<UsuarioDTO> buscarPorId(int id) throws SQLException {
        String sql = SELECT_USUARIO + "WHERE u.id_usuario = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public boolean existeUsername(String username, Integer excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario WHERE username = ? AND (? IS NULL OR id_usuario <> ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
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
    public int insertar(UsuarioDTO u, String passwordHash) throws SQLException {
        String sql = "INSERT INTO usuario (nombres, apellidos, username, password_hash, id_rol) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombres());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getUsername());
            ps.setString(4, passwordHash);
            ps.setInt(5, u.getIdRol());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    @Override
    public boolean actualizar(UsuarioDTO u) throws SQLException {
        String sql = "UPDATE usuario SET nombres = ?, apellidos = ?, username = ?, id_rol = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombres());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getUsername());
            ps.setInt(4, u.getIdRol());
            ps.setInt(5, u.getIdUsuario());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean cambiarClave(int id, String passwordHash) throws SQLException {
        String sql = "UPDATE usuario SET password_hash = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean cambiarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE usuario SET estado = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public int contarAdministradoresActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario u JOIN rol r ON r.id_rol = u.id_rol "
                + "WHERE r.nombre = ? AND u.estado = 'ACTIVO'";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, Roles.ADMINISTRADOR);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public List<RolDTO> listarRoles() throws SQLException {
        String sql = "SELECT id_rol, nombre, descripcion FROM rol ORDER BY id_rol";
        List<RolDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RolDTO r = new RolDTO();
                r.setIdRol(rs.getInt("id_rol"));
                r.setNombre(rs.getString("nombre"));
                r.setDescripcion(rs.getString("descripcion"));
                lista.add(r);
            }
        }
        return lista;
    }

    /** Convierte la fila actual del ResultSet en un UsuarioDTO. */
    private UsuarioDTO mapear(ResultSet rs) throws SQLException {
        UsuarioDTO u = new UsuarioDTO();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setUsername(rs.getString("username"));
        u.setIdRol(rs.getInt("id_rol"));
        u.setNombreRol(rs.getString("nombre_rol"));
        u.setEstado(rs.getString("estado"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        u.setFechaRegistro(fecha == null ? null : fecha.toLocalDateTime());
        return u;
    }
}
