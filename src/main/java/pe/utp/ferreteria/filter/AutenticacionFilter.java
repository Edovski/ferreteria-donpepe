package pe.utp.ferreteria.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import pe.utp.ferreteria.dto.UsuarioDTO;

/**
 * Control de acceso (sección 13 de la especificación). Se ejecuta antes que cualquier Servlet:
 * 1. Las rutas públicas pasan sin sesión.
 * 2. Sin usuario en sesión → redirect a /login.
 * 3. Con usuario: revisa que su rol pueda usar el módulo; si no → error 403.
 */
public class AutenticacionFilter implements Filter {

    /** Única página JSF de inventario que también puede ver el Vendedor (solo consulta). */
    private static final String VISTA_PRODUCTOS = "/inventario/productos.xhtml";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String ruta = request.getRequestURI().substring(request.getContextPath().length());

        if (esPublica(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sesion = request.getSession(false);
        UsuarioDTO usuario = sesion == null ? null : (UsuarioDTO) sesion.getAttribute("usuarioLogueado");
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!tienePermiso(usuario, ruta)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Páginas privadas: que el navegador no las guarde (al salir, "Atrás" no muestra datos).
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }

    /**
     * Públicas: login, archivos estáticos, recursos de JSF (jakarta.faces.resource, p. ej. faces.js para AJAX)
     * y la API REST, que tiene su propia seguridad sin sesión (api.ApiKeyFilter).
     */
    private boolean esPublica(String ruta) {
        return ruta.equals("/login") || ruta.startsWith("/assets/") || ruta.equals("/favicon.ico")
                || ruta.startsWith("/jakarta.faces.resource/") || ruta.startsWith("/api/");
    }

    private boolean tienePermiso(UsuarioDTO u, String ruta) {
        if (esModulo(ruta, "/usuarios")) {
            return u.isAdministrador();
        }
        if (esModulo(ruta, "/ventas")) {
            return u.isAdministrador() || u.isVendedor();
        }
        if (ruta.startsWith("/inventario/")) {
            // Páginas JSF de inventario: el Vendedor solo puede ver la lista de productos. Las acciones
            // de esa página (dar de baja) se vuelven a validar en el Managed Bean (ProductoBean).
            return ruta.equals(VISTA_PRODUCTOS) || u.isAdministrador() || u.isEncargadoInventario();
        }
        return true; // /inicio, /logout y el resto: cualquier usuario con sesión
    }

    private boolean esModulo(String ruta, String modulo) {
        return ruta.equals(modulo) || ruta.startsWith(modulo + "/");
    }
}
