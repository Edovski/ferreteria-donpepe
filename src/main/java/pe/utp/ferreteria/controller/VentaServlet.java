package pe.utp.ferreteria.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import pe.utp.ferreteria.dto.CarritoDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.dto.VentaDTO;
import pe.utp.ferreteria.facade.VentaFacade;
import pe.utp.ferreteria.facade.impl.VentaFacadeImpl;
import pe.utp.ferreteria.util.ParametroUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Controlador (MVC) del módulo Ventas (Administrador y Vendedor).
 * GET: nueva (def.) / listar / comprobante · POST: agregar / quitar / cancelar / confirmar (PRG).
 * El carrito vive en la SESIÓN (atributo "carrito").
 */
@WebServlet("/ventas")
public class VentaServlet extends HttpServlet {

    private static final String VISTA_NUEVA = "/WEB-INF/views/venta/nueva.jsp";
    private static final String VISTA_LISTA = "/WEB-INF/views/venta/listar.jsp";
    private static final String VISTA_COMPROBANTE = "/WEB-INF/views/venta/comprobante.jsp";

    private VentaFacade facade;

    /** La tasa del IGV y la serie vienen del web.xml (atributos de aplicación que dejó AppContextListener). */
    @Override
    public void init() {
        ServletContext contexto = getServletContext();
        BigDecimal tasaIgv = (BigDecimal) contexto.getAttribute("tasaIgv");
        String serie = (String) contexto.getAttribute("serieComprobante");
        facade = new VentaFacadeImpl(tasaIgv, serie);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = ParametroUtil.texto(request, "accion");
        switch (accion == null ? "nueva" : accion) {
            case "nueva" -> {
                String q = ParametroUtil.texto(request, "q");
                obtenerCarrito(request.getSession());   // asegura que exista para la vista
                request.setAttribute("q", q);
                request.setAttribute("resultados", facade.buscarProductosParaVenta(q));
                request.setAttribute("clientes", facade.listarClientes());
                request.getRequestDispatcher(VISTA_NUEVA).forward(request, response);
            }
            case "listar" -> {
                LocalDate hoy = LocalDate.now();
                LocalDate desde = ParametroUtil.fecha(request, "desde", hoy);
                LocalDate hasta = ParametroUtil.fecha(request, "hasta", hoy);
                request.setAttribute("desde", desde);
                request.setAttribute("hasta", hasta);
                request.setAttribute("ventas", facade.listarVentas(desde, hasta));
                request.getRequestDispatcher(VISTA_LISTA).forward(request, response);
            }
            case "comprobante" -> {
                try {
                    request.setAttribute("venta", facade.obtenerVenta(ParametroUtil.entero(request, "id", 0)));
                    request.getRequestDispatcher(VISTA_COMPROBANTE).forward(request, response);
                } catch (ReglaNegocioException e) {
                    flash(request, "mensajeError", e.getMessage());
                    response.sendRedirect(request.getContextPath() + "/ventas?accion=listar");
                }
            }
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession sesion = request.getSession();
        CarritoDTO carrito = obtenerCarrito(sesion);
        String accion = ParametroUtil.texto(request, "accion");
        String destino = request.getContextPath() + "/ventas";

        try {
            switch (accion == null ? "" : accion) {
                case "agregar" -> {
                    facade.agregarAlCarrito(carrito,
                            ParametroUtil.entero(request, "idProducto", 0),
                            ParametroUtil.entero(request, "cantidad", 0));
                    destino += conBusqueda(ParametroUtil.texto(request, "q"));
                }
                case "quitar" -> facade.quitarDelCarrito(carrito, ParametroUtil.entero(request, "idProducto", 0));
                case "cancelar" -> {
                    sesion.removeAttribute("carrito");
                    flash(request, "mensajeAviso", "Venta cancelada: el carrito quedó vacío.");
                }
                case "confirmar" -> {
                    UsuarioDTO vendedor = (UsuarioDTO) sesion.getAttribute("usuarioLogueado");
                    VentaDTO venta = facade.confirmarVenta(carrito,
                            ParametroUtil.entero(request, "idCliente", 0), vendedor);
                    sesion.removeAttribute("carrito");   // la venta ya está en la BD
                    flash(request, "mensajeExito", "Venta " + venta.getNumeroComprobante() + " registrada correctamente.");
                    destino += "?accion=comprobante&id=" + venta.getIdVenta();
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
        } catch (ReglaNegocioException e) {
            flash(request, "mensajeError", e.getMessage());
            if ("agregar".equals(accion)) {
                destino += conBusqueda(ParametroUtil.texto(request, "q"));
            }
        }
        response.sendRedirect(destino);   // PRG: siempre redirect después de un POST
    }

    /** Devuelve el carrito de la sesión; lo crea la primera vez. */
    private CarritoDTO obtenerCarrito(HttpSession sesion) {
        CarritoDTO carrito = (CarritoDTO) sesion.getAttribute("carrito");
        if (carrito == null) {
            carrito = new CarritoDTO();
            sesion.setAttribute("carrito", carrito);
        }
        return carrito;
    }

    /** Mantiene la búsqueda del vendedor después de agregar un producto. */
    private String conBusqueda(String q) {
        return q == null ? "" : "?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8);
    }

    private void flash(HttpServletRequest request, String tipo, String mensaje) {
        request.getSession().setAttribute(tipo, mensaje);
    }
}
