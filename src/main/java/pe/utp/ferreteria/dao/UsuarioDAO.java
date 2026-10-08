package pe.utp.ferreteria.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.utp.ferreteria.dto.RolDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;

/**
 * Patrón DAO (interfaz): QUÉ operaciones de datos hay sobre las tablas usuario y rol, sin decir CÓMO.
 * La implementación JDBC está en dao.impl.UsuarioDAOImpl y la crea DAOFactory.
 * La contraseña nunca viaja dentro del DTO: se pasa aparte como hash.
 */
public interface UsuarioDAO {

    // ---- Login

    /** Usuario ACTIVO con ese username y hash de contraseña; vacío si no existe. */
    Optional<UsuarioDTO> buscarPorCredenciales(String username, String passwordHash) throws SQLException;

    // ---- Gestión de usuarios (CRUD)

    /** Todos los usuarios con el nombre de su rol, ordenados por apellidos y nombres. */
    List<UsuarioDTO> listar() throws SQLException;

    Optional<UsuarioDTO> buscarPorId(int id) throws SQLException;

    /** true si otro usuario ya usa ese username (excluirId = null al registrar). */
    boolean existeUsername(String username, Integer excluirId) throws SQLException;

    /** Inserta el usuario y devuelve el id generado. */
    int insertar(UsuarioDTO u, String passwordHash) throws SQLException;

    /** Actualiza nombres, apellidos, username y rol (NO la clave ni el estado). */
    boolean actualizar(UsuarioDTO u) throws SQLException;

    boolean cambiarClave(int id, String passwordHash) throws SQLException;

    /** ACTIVO / INACTIVO. Nunca DELETE: las ventas guardan quién las hizo. */
    boolean cambiarEstado(int id, String estado) throws SQLException;

    int contarAdministradoresActivos() throws SQLException;

    List<RolDTO> listarRoles() throws SQLException;
}
