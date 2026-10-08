package pe.utp.ferreteria.facade.impl;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.dao.UsuarioDAO;
import pe.utp.ferreteria.dto.RolDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.facade.UsuarioFacade;
import pe.utp.ferreteria.factory.DAOFactory;
import pe.utp.ferreteria.util.PasswordUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;
import pe.utp.ferreteria.util.Roles;

/**
 * Patrón FAÇADE (implementación): reglas de la gestión de usuarios (tabla USU de la sección 11).
 * Obtiene su DAO con DAOFactory (Factory Method) y no conoce nada de jakarta.servlet.
 */
public class UsuarioFacadeImpl implements UsuarioFacade {

    private static final Logger LOG = Logger.getLogger(UsuarioFacadeImpl.class.getName());
    private static final String CODIGO = "USU";
    private static final int CLAVE_MINIMA = 6;

    private final UsuarioDAO usuarioDAO = DAOFactory.crearUsuarioDAO();

    @Override
    public List<UsuarioDTO> listarUsuarios() {
        try {
            return usuarioDAO.listar();
        } catch (SQLException e) {
            throw errorBD("listar usuarios", e);
        }
    }

    @Override
    public List<RolDTO> listarRoles() {
        try {
            return usuarioDAO.listarRoles();
        } catch (SQLException e) {
            throw errorBD("listar roles", e);
        }
    }

    @Override
    public UsuarioDTO obtenerUsuario(int id) throws ReglaNegocioException {
        try {
            return usuarioDAO.buscarPorId(id)
                    .orElseThrow(() -> new ReglaNegocioException(CODIGO, "El usuario no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar el usuario " + id, e);
        }
    }

    @Override
    public int guardarUsuario(UsuarioDTO u, String clave, String claveRepetida) throws ReglaNegocioException {
        boolean esNuevo = u.getIdUsuario() == 0;
        boolean cambiaClave = clave != null && !clave.isEmpty();

        if (vacio(u.getNombres()) || vacio(u.getApellidos()) || vacio(u.getUsername()) || u.getIdRol() <= 0) {
            throw new ReglaNegocioException(CODIGO, "Complete todos los campos obligatorios.");
        }
        if (u.getNombres().length() > 80 || u.getApellidos().length() > 80 || u.getUsername().length() > 30) {
            throw new ReglaNegocioException(CODIGO,
                    "Nombres y apellidos admiten hasta 80 caracteres; el usuario, hasta 30.");
        }
        try {
            if (usuarioDAO.existeUsername(u.getUsername(), esNuevo ? null : u.getIdUsuario())) {
                throw new ReglaNegocioException(CODIGO,
                        "Ya existe un usuario con el nombre de usuario " + u.getUsername() + ".");
            }
            if (esNuevo && !cambiaClave) {
                throw new ReglaNegocioException(CODIGO, "Ingrese una contraseña.");
            }
            if (cambiaClave && clave.length() < CLAVE_MINIMA) {
                throw new ReglaNegocioException(CODIGO,
                        "La contraseña debe tener al menos " + CLAVE_MINIMA + " caracteres.");
            }
            if (cambiaClave && !clave.equals(claveRepetida)) {
                throw new ReglaNegocioException(CODIGO, "Las contraseñas no coinciden.");
            }
            RolDTO rol = buscarRol(u.getIdRol());

            if (esNuevo) {
                return usuarioDAO.insertar(u, PasswordUtil.sha256(clave));
            }

            UsuarioDTO actual = obtenerUsuario(u.getIdUsuario());
            boolean pierdeRolAdmin = actual.isAdministrador() && actual.isActivo()
                    && !Roles.ADMINISTRADOR.equals(rol.getNombre());
            if (pierdeRolAdmin && usuarioDAO.contarAdministradoresActivos() <= 1) {
                throw new ReglaNegocioException(CODIGO, "Debe quedar al menos un administrador activo.");
            }
            usuarioDAO.actualizar(u);
            if (cambiaClave) {
                usuarioDAO.cambiarClave(u.getIdUsuario(), PasswordUtil.sha256(clave));
            }
            return u.getIdUsuario();
        } catch (SQLException e) {
            throw errorBD("guardar el usuario " + u.getUsername(), e);
        }
    }

    @Override
    public void cambiarEstadoUsuario(int id, String estado, int idUsuarioLogueado) throws ReglaNegocioException {
        if (!"ACTIVO".equals(estado) && !"INACTIVO".equals(estado)) {
            throw new ReglaNegocioException(CODIGO, "Estado no válido.");
        }
        UsuarioDTO usuario = obtenerUsuario(id);
        try {
            if ("INACTIVO".equals(estado)) {
                if (id == idUsuarioLogueado) {
                    throw new ReglaNegocioException(CODIGO, "No puede desactivar su propio usuario.");
                }
                if (usuario.isAdministrador() && usuario.isActivo()
                        && usuarioDAO.contarAdministradoresActivos() <= 1) {
                    throw new ReglaNegocioException(CODIGO, "Debe quedar al menos un administrador activo.");
                }
            }
            usuarioDAO.cambiarEstado(id, estado);
        } catch (SQLException e) {
            throw errorBD("cambiar el estado del usuario " + id, e);
        }
    }

    private RolDTO buscarRol(int idRol) throws SQLException, ReglaNegocioException {
        return usuarioDAO.listarRoles().stream()
                .filter(r -> r.getIdRol() == idRol)
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException(CODIGO, "Seleccione un rol válido."));
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static RuntimeException errorBD(String operacion, SQLException e) {
        LOG.log(Level.SEVERE, "Error al " + operacion, e);
        return new RuntimeException("Error al acceder a la base de datos", e);
    }
}
