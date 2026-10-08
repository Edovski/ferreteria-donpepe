package pe.utp.ferreteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.facade.AutenticacionFacade;
import pe.utp.ferreteria.facade.impl.AutenticacionFacadeImpl;
import pe.utp.ferreteria.util.ParametroUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Controlador (MVC) del login. Solo habla con la Fachada: nunca con el DAO ni con JDBC.
 * GET muestra el formulario; POST valida y guarda el usuario en la SESIÓN (atributo usuarioLogueado).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/login.jsp";

    private AutenticacionFacade facade;

    @Override
    public void init() {
        facade = new AutenticacionFacadeImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute("usuarioLogueado") != null) {
            response.sendRedirect(request.getContextPath() + "/inicio");
            return;
        }
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = ParametroUtil.texto(request, "username");
        String password = request.getParameter("password");   // la clave no se recorta: un espacio también cuenta

        try {
            UsuarioDTO usuario = facade.iniciarSesion(username, password);

            // Nuevo id de sesión al iniciar sesión (evita el robo de sesión por "session fixation").
            HttpSession sesion = request.getSession();
            request.changeSessionId();
            sesion.setAttribute("usuarioLogueado", usuario);

            // PRG: después de un POST exitoso, siempre redirect.
            response.sendRedirect(request.getContextPath() + "/inicio");
        } catch (ReglaNegocioException e) {
            // Error de validación: atributo de REQUEST y forward al formulario con el usuario escrito.
            request.setAttribute("error", e.getMessage());
            request.setAttribute("username", username);
            request.getRequestDispatcher(VISTA).forward(request, response);
        }
    }
}
