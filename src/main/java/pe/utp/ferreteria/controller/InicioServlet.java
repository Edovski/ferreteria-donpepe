package pe.utp.ferreteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.facade.impl.InventarioFacadeImpl;

/** Panel de inicio: pide el resumen a la Fachada y lo pone en el request (atributo "resumen"). */
@WebServlet("/inicio")
public class InicioServlet extends HttpServlet {

    private InventarioFacade facade;

    @Override
    public void init() {
        facade = new InventarioFacadeImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("resumen", facade.obtenerResumenInicio());
        request.getRequestDispatcher("/WEB-INF/views/inicio.jsp").forward(request, response);
    }
}
