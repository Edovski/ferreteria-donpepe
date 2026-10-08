package pe.utp.ferreteria.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.UsuarioDAO;
import pe.utp.ferreteria.dto.UsuarioDTO;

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
