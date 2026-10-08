package pe.utp.ferreteria.facade;

import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (interfaz): punto único del Servlet para iniciar sesión.
 * La implementación está en facade.impl.AutenticacionFacadeImpl.
 */
public interface AutenticacionFacade {

    /**
     * Valida usuario y contraseña. Devuelve el usuario (sin contraseña) o lanza
     * ReglaNegocioException("AUT", ...) si los datos faltan o no son correctos.
     */
    UsuarioDTO iniciarSesion(String username, String password) throws ReglaNegocioException;
}
