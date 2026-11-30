package pe.utp.ferreteria.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Managed Bean (CDI) de la lista de productos: inventario/productos.xhtml.
 *
 * - @Named: la vista lo usa como #{productoBean}.
 * - @ViewScoped: vive mientras el usuario se quede en la misma página (búsqueda y paginación por AJAX).
 * - JSF Data Table: h:dataTable con los atributos first y rows para paginar de 10 en 10.
 */
@Named
@ViewScoped
public class ProductoBean extends BeanBase {

    private static final long serialVersionUID = 1L;
    public static final int FILAS_POR_PAGINA = 10;

    @Inject
    private InventarioFacade inventario;

    private String filtro;
    private List<ProductoDTO> productos;
    private int primero;   // índice de la primera fila que muestra la tabla (atributo first)

    /** Ciclo de vida del bean: se ejecuta una vez, después de la inyección de dependencias. */
    @PostConstruct
    public void iniciar() {
        buscar();
    }

    /** Lo llama el f:ajax del buscador (y el botón Buscar). */
    public void buscar() {
        productos = inventario.listarProductos(filtro);
        primero = 0;
    }

    public void limpiar() {
        filtro = null;
        buscar();
    }

    public void darDeBaja(ProductoDTO p) {
        if (!isPuedeEditarInventario()) {          // el Vendedor no ve el botón, pero se valida igual
            error(texto("error.sinPermiso"));
            return;
        }
        try {
            inventario.darDeBajaProducto(p.getIdProducto());
            exito("producto.baja.ok", p.getCodigo());
            buscar();
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        }
    }

    // ---- Paginación de la h:dataTable

    public void paginaAnterior() {
        primero = Math.max(0, primero - FILAS_POR_PAGINA);
    }

    public void paginaSiguiente() {
        if (primero + FILAS_POR_PAGINA < getTotal()) {
            primero += FILAS_POR_PAGINA;
        }
    }

    public boolean isHayAnterior() {
        return primero > 0;
    }

    public boolean isHaySiguiente() {
        return primero + FILAS_POR_PAGINA < getTotal();
    }

    public int getPaginaActual() {
        return primero / FILAS_POR_PAGINA + 1;
    }

    public int getTotalPaginas() {
        return Math.max(1, (getTotal() + FILAS_POR_PAGINA - 1) / FILAS_POR_PAGINA);
    }

    public int getTotal() {
        return productos == null ? 0 : productos.size();
    }

    public long getTotalStockBajo() {
        return productos == null ? 0 : productos.stream().filter(p -> p.isActivo() && p.isStockBajo()).count();
    }

    public int getFilasPorPagina() {
        return FILAS_POR_PAGINA;
    }

    // ---- Getters y setters

    public String getFiltro() {
        return filtro;
    }

    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    public List<ProductoDTO> getProductos() {
        return productos;
    }

    public int getPrimero() {
        return primero;
    }
}
