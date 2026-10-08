package pe.utp.ferreteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.facade.UsuarioFacade;
import pe.utp.ferreteria.facade.impl.UsuarioFacadeImpl;
import pe.utp.ferreteria.util.ParametroUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Controlador (MVC) del módulo Usuarios (solo Administrador; lo controla AutenticacionFilter).
 * Un Servlet por módulo que despacha según el parámetro "accion" (como el switch de los laboratorios).
 * GET muestra pantallas; POST cambia datos y siempre termina en redirect (PRG) con mensaje flash.
 */
@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

    private static final String VISTA_LISTA = "/WEB-INF/views/usuario/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/usuario/formulario.jsp";

    private UsuarioFacade facade;

    @Override
    public void init() {
        facade = new UsuarioFacadeImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = ParametroUtil.texto(request, "accion");
        switch (accion == null ? "listar" : accion) {
            case "listar" -> {
                request.setAttribute("usuarios", facade.listarUsuarios());
                request.getRequestDispatcher(VISTA_LISTA).forward(request, response);
            }
            case "nuevo" -> {
                UsuarioDTO nuevo = new UsuarioDTO();
                nuevo.setEstado("ACTIVO");
                mostrarFormulario(request, response, nuevo, null);
            }
            case "editar" -> {
                try {
                    UsuarioDTO usuario = facade.obtenerUsuario(ParametroUtil.entero(request, "id", 0));
                    mostrarFormulario(request, response, usuario, null);
                } catch (ReglaNegocioException e) {
                    flash(request, "mensajeError", e.getMessage());
                    redirigirALista(request, response);
                }
            }
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = ParametroUtil.texto(request, "accion");
        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("cambiarEstado".equals(accion)) {
            cambiarEstado(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioDTO usuario = new UsuarioDTO();
        usuario.setIdUsuario(ParametroUtil.entero(request, "idUsuario", 0));
        usuario.setNombres(ParametroUtil.texto(request, "nombres"));
        usuario.setApellidos(ParametroUtil.texto(request, "apellidos"));
        usuario.setUsername(ParametroUtil.texto(request, "username"));
        usuario.setIdRol(ParametroUtil.entero(request, "idRol", 0));
        String clave = request.getParameter("clave");
        String claveRepetida = request.getParameter("claveRepetida");
        boolean esNuevo = usuario.getIdUsuario() == 0;

        try {
            int id = facade.guardarUsuario(usuario, clave, claveRepetida);
            actualizarSesionSiEsElMismo(request, id);
            flash(request, "mensajeExito", esNuevo
                    ? "Usuario " + usuario.getUsername() + " registrado correctamente."
                    : "Usuario " + usuario.getUsername() + " actualizado correctamente.");
            redirigirALista(request, response);
        } catch (ReglaNegocioException e) {
            // Error de validación: se vuelve al formulario con lo que escribió (nunca con la clave).
            mostrarFormulario(request, response, usuario, e.getMessage());
        }
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = ParametroUtil.entero(request, "id", 0);
        String estado = ParametroUtil.texto(request, "estado");
        UsuarioDTO logueado = (UsuarioDTO) request.getSession().getAttribute("usuarioLogueado");
        try {
            facade.cambiarEstadoUsuario(id, estado, logueado.getIdUsuario());
            UsuarioDTO usuario = facade.obtenerUsuario(id);
            flash(request, "mensajeExito", "Usuario " + usuario.getUsername()
                    + ("ACTIVO".equals(estado) ? " activado." : " desactivado."));
        } catch (ReglaNegocioException e) {
            flash(request, "mensajeError", e.getMessage());
        }
        redirigirALista(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   UsuarioDTO usuario, String error) throws ServletException, IOException {
        request.setAttribute("usuario", usuario);
        request.setAttribute("roles", facade.listarRoles());
        if (error != null) {
            request.setAttribute("error", error);
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    /** Si el administrador se editó a sí mismo, refresca sus datos en la sesión (nombre, rol). */
    private void actualizarSesionSiEsElMismo(HttpServletRequest request, int idGuardado) {
        HttpSession sesion = request.getSession();
        UsuarioDTO logueado = (UsuarioDTO) sesion.getAttribute("usuarioLogueado");
        if (logueado != null && logueado.getIdUsuario() == idGuardado) {
            try {
                sesion.setAttribute("usuarioLogueado", facade.obtenerUsuario(idGuardado));
            } catch (ReglaNegocioException e) {
                // No debería ocurrir: el usuario se acaba de guardar.
            }
        }
    }

    private void flash(HttpServletRequest request, String tipo, String mensaje) {
        request.getSession().setAttribute(tipo, mensaje);
    }

    private void redirigirALista(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/usuarios");
    }
}
