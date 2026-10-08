package pe.utp.ferreteria.facade;

import java.util.List;
import pe.utp.ferreteria.dto.RolDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (interfaz): gestión de usuarios (solo Administrador).
 * La implementación está en facade.impl.UsuarioFacadeImpl. Errores con código "USU".
 */
public interface UsuarioFacade {

    List<UsuarioDTO> listarUsuarios();

    List<RolDTO> listarRoles();

    UsuarioDTO obtenerUsuario(int id) throws ReglaNegocioException;

    /**
     * idUsuario 0 = registrar (clave obligatoria); si no = actualizar (clave vacía = no se cambia).
     * Devuelve el id del usuario guardado.
     */
    int guardarUsuario(UsuarioDTO u, String clave, String claveRepetida) throws ReglaNegocioException;

    /** Activa o desactiva un usuario. idUsuarioLogueado evita que alguien se desactive a sí mismo. */
    void cambiarEstadoUsuario(int id, String estado, int idUsuarioLogueado) throws ReglaNegocioException;
}
