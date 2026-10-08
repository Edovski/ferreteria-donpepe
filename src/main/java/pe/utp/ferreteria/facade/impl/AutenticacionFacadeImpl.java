package pe.utp.ferreteria.facade.impl;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.dao.UsuarioDAO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.facade.AutenticacionFacade;
import pe.utp.ferreteria.factory.DAOFactory;
import pe.utp.ferreteria.util.PasswordUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (implementación): reglas del login. Obtiene su DAO con DAOFactory (Factory Method)
 * y no conoce nada de jakarta.servlet.
 */
public class AutenticacionFacadeImpl implements AutenticacionFacade {

    private static final Logger LOG = Logger.getLogger(AutenticacionFacadeImpl.class.getName());

    private final UsuarioDAO usuarioDAO = DAOFactory.crearUsuarioDAO();

    @Override
    public UsuarioDTO iniciarSesion(String username, String password) throws ReglaNegocioException {
        if (estaVacio(username) || estaVacio(password)) {
            throw new ReglaNegocioException("AUT", "Ingrese usuario y contraseña.");
        }
        try {
            // Mismo mensaje si el usuario no existe o si la clave es incorrecta (no da pistas a un atacante).
            return usuarioDAO.buscarPorCredenciales(username.trim(), PasswordUtil.sha256(password))
                    .orElseThrow(() -> new ReglaNegocioException("AUT", "Usuario o contraseña incorrectos."));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error al buscar el usuario " + username, e);
            throw new RuntimeException("Error al acceder a la base de datos", e);
        }
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
