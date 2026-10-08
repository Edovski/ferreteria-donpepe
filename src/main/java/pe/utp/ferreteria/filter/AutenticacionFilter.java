package pe.utp.ferreteria.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Control de acceso: sesión iniciada y permisos por rol (sección 13 de la especificación).
 * Fase 1: solo deja pasar todas las peticiones. Las reglas se implementan en la Fase 2 (login).
 */
public class AutenticacionFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        chain.doFilter(request, response);
    }
}
