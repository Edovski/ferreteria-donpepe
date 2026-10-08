package pe.utp.ferreteria.dao;

import java.sql.SQLException;
import java.util.Optional;
import pe.utp.ferreteria.dto.UsuarioDTO;

/**
 * Patrón DAO (interfaz): QUÉ operaciones de datos hay sobre la tabla usuario, sin decir CÓMO.
 * La implementación JDBC está en dao.impl.UsuarioDAOImpl y la crea DAOFactory.
 * (Los métodos del CRUD de usuarios se agregan en la Fase 3.)
 */
public interface UsuarioDAO {

    /** Usuario ACTIVO con ese username y hash de contraseña; vacío si no existe. */
    Optional<UsuarioDTO> buscarPorCredenciales(String username, String passwordHash) throws SQLException;
}
