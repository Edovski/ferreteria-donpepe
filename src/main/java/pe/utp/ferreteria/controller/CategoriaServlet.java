package pe.utp.ferreteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.facade.impl.InventarioFacadeImpl;
import pe.utp.ferreteria.util.ParametroUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Controlador (MVC) del módulo Categorías (Administrador y Encargado de inventario).
 * Despacha según "accion": GET listar / nuevo / editar · POST guardar / cambiarEstado (PRG + mensaje flash).
 */
@WebServlet("/categorias")
public class CategoriaServlet extends HttpServlet {

    private static final String VISTA_LISTA = "/WEB-INF/views/categoria/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/categoria/formulario.jsp";

    private InventarioFacade facade;

    @Override
    public void init() {
        facade = new InventarioFacadeImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = ParametroUtil.texto(request, "accion");
        switch (accion == null ? "listar" : accion) {
            case "listar" -> {
                request.setAttribute("categorias", facade.listarCategorias());
                request.getRequestDispatcher(VISTA_LISTA).forward(request, response);
            }
            case "nuevo" -> mostrarFormulario(request, response, new CategoriaDTO(), null);
            case "editar" -> {
                try {
                    CategoriaDTO categoria = facade.obtenerCategoria(ParametroUtil.entero(request, "id", 0));
                    mostrarFormulario(request, response, categoria, null);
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
        CategoriaDTO categoria = new CategoriaDTO();
        categoria.setIdCategoria(ParametroUtil.entero(request, "idCategoria", 0));
        categoria.setNombre(ParametroUtil.texto(request, "nombre"));
        categoria.setDescripcion(ParametroUtil.texto(request, "descripcion"));
        boolean esNueva = categoria.getIdCategoria() == 0;

        try {
            facade.guardarCategoria(categoria);
            flash(request, "mensajeExito", "Categoría " + categoria.getNombre()
                    + (esNueva ? " registrada correctamente." : " actualizada correctamente."));
            redirigirALista(request, response);
        } catch (ReglaNegocioException e) {
            mostrarFormulario(request, response, categoria, e.getMessage());
        }
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = ParametroUtil.entero(request, "id", 0);
        String estado = ParametroUtil.texto(request, "estado");
        try {
            facade.cambiarEstadoCategoria(id, estado);
            CategoriaDTO categoria = facade.obtenerCategoria(id);
            flash(request, "mensajeExito", "Categoría " + categoria.getNombre()
                    + ("ACTIVO".equals(estado) ? " activada." : " desactivada."));
        } catch (ReglaNegocioException e) {
            flash(request, "mensajeError", e.getMessage());
        }
        redirigirALista(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   CategoriaDTO categoria, String error) throws ServletException, IOException {
        request.setAttribute("categoria", categoria);
        if (error != null) {
            request.setAttribute("error", error);
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void flash(HttpServletRequest request, String tipo, String mensaje) {
        request.getSession().setAttribute(tipo, mensaje);
    }

    private void redirigirALista(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/categorias");
    }
}
