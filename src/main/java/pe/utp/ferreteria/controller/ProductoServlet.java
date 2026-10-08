package pe.utp.ferreteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.facade.impl.InventarioFacadeImpl;
import pe.utp.ferreteria.util.ParametroUtil;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Controlador (MVC) del módulo Productos. Todos ven la lista; registrar, editar y dar de baja solo
 * Administrador y Encargado de inventario (lo controla AutenticacionFilter).
 *
 * Servlet Parameters: init-param "stockMinimoPorDefecto" (declarado en @WebInitParam y leído en init())
 * es el valor inicial del campo "stock mínimo" al crear un producto.
 */
@WebServlet(urlPatterns = "/productos",
        initParams = @WebInitParam(name = "stockMinimoPorDefecto", value = "5"))
public class ProductoServlet extends HttpServlet {

    private static final String VISTA_LISTA = "/WEB-INF/views/producto/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/producto/formulario.jsp";

    private InventarioFacade facade;
    private int stockMinimoPorDefecto;

    /** Ciclo de vida del Servlet: se ejecuta una sola vez, antes de la primera petición. */
    @Override
    public void init() {
        facade = new InventarioFacadeImpl();
        stockMinimoPorDefecto = Integer.parseInt(getInitParameter("stockMinimoPorDefecto"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = ParametroUtil.texto(request, "accion");
        switch (accion == null ? "listar" : accion) {
            case "listar" -> {
                String q = ParametroUtil.texto(request, "q");
                request.setAttribute("q", q);
                request.setAttribute("productos", facade.listarProductos(q));
                request.getRequestDispatcher(VISTA_LISTA).forward(request, response);
            }
            case "nuevo" -> {
                ProductoDTO nuevo = new ProductoDTO();
                nuevo.setUnidadMedida("UNIDAD");
                nuevo.setStockMinimo(stockMinimoPorDefecto);
                mostrarFormulario(request, response, nuevo, null);
            }
            case "editar" -> {
                try {
                    ProductoDTO producto = facade.obtenerProducto(ParametroUtil.entero(request, "id", 0));
                    mostrarFormulario(request, response, producto, null);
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
        } else if ("baja".equals(accion)) {
            darDeBaja(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProductoDTO p = new ProductoDTO();
        p.setIdProducto(ParametroUtil.entero(request, "idProducto", 0));
        p.setCodigo(ParametroUtil.texto(request, "codigo"));
        p.setNombre(ParametroUtil.texto(request, "nombre"));
        p.setIdCategoria(ParametroUtil.entero(request, "idCategoria", 0));
        p.setMarca(ParametroUtil.texto(request, "marca"));
        p.setUnidadMedida(ParametroUtil.texto(request, "unidadMedida"));
        p.setPrecioCompra(ParametroUtil.decimal(request, "precioCompra"));
        p.setPrecioVenta(ParametroUtil.decimal(request, "precioVenta"));
        p.setStock(ParametroUtil.enteroOpcional(request, "stock"));
        Integer stockMinimo = ParametroUtil.enteroOpcional(request, "stockMinimo");
        p.setStockMinimo(stockMinimo == null ? stockMinimoPorDefecto : stockMinimo);
        boolean esNuevo = p.getIdProducto() == 0;

        try {
            facade.guardarProducto(p);
            flash(request, "mensajeExito", "Producto " + p.getCodigo()
                    + (esNuevo ? " registrado correctamente." : " actualizado correctamente."));
            // Aviso que NO bloquea: vender por debajo del costo puede ser un error de digitación.
            if (p.getPrecioVenta().compareTo(p.getPrecioCompra()) < 0) {
                flash(request, "mensajeAviso", "El precio de venta es menor que el de compra.");
            }
            redirigirALista(request, response);
        } catch (ReglaNegocioException e) {
            mostrarFormulario(request, response, p, e.getMessage());
        }
    }

    private void darDeBaja(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = ParametroUtil.entero(request, "id", 0);
        try {
            facade.darDeBajaProducto(id);
            ProductoDTO producto = facade.obtenerProducto(id);
            flash(request, "mensajeExito", "Producto " + producto.getCodigo() + " dado de baja.");
        } catch (ReglaNegocioException e) {
            flash(request, "mensajeError", e.getMessage());
        }
        redirigirALista(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   ProductoDTO producto, String error) throws ServletException, IOException {
        request.setAttribute("producto", producto);
        request.setAttribute("categorias", facade.listarCategoriasActivas());
        if (error != null) {
            request.setAttribute("error", error);
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void flash(HttpServletRequest request, String tipo, String mensaje) {
        request.getSession().setAttribute(tipo, mensaje);
    }

    private void redirigirALista(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/productos");
    }
}
