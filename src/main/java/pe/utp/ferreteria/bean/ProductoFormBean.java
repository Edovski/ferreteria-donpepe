package pe.utp.ferreteria.bean;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Managed Bean del formulario de producto: inventario/producto.xhtml?id=3 (editar) o sin id (nuevo).
 *
 * JSF Page Navigation: <f:viewParam name="id"> copia el parámetro de la URL en {@link #id} y
 * <f:viewAction> llama a {@link #cargar()} antes de mostrar la página. guardar() devuelve el resultado
 * "listaProductos", que faces-config.xml convierte en un redirect a la lista (regla de navegación).
 */
@Named
@ViewScoped
public class ProductoFormBean extends BeanBase {

    private static final long serialVersionUID = 1L;
    private static final int STOCK_MINIMO_POR_DEFECTO = 5;

    @Inject
    private InventarioFacade inventario;

    private Integer id;
    private ProductoDTO producto;
    private List<CategoriaDTO> categorias;

    /** f:viewAction: se ejecuta en la fase Invoke Application de la petición GET. */
    public String cargar() {
        categorias = inventario.listarCategoriasActivas();
        if (id == null || id == 0) {
            producto = new ProductoDTO();
            producto.setUnidadMedida("UNIDAD");
            producto.setStock(0);
            producto.setStockMinimo(STOCK_MINIMO_POR_DEFECTO);
            return null;                                   // null = se queda en la misma vista
        }
        try {
            producto = inventario.obtenerProducto(id);
            return null;
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
            mantenerMensajes();
            return "listaProductos";
        }
    }

    public String guardar() {
        boolean esNuevo = producto.getIdProducto() == 0;
        try {
            inventario.guardarProducto(producto);
            exito(esNuevo ? "producto.registrado" : "producto.actualizado", producto.getCodigo());
            if (producto.getPrecioVenta().compareTo(producto.getPrecioCompra()) < 0) {
                aviso("producto.avisoPrecio");
            }
            mantenerMensajes();
            return "listaProductos";                       // regla de navegación (faces-config.xml)
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
            return null;                                   // se queda en el formulario con lo escrito
        }
    }

    public boolean isNuevo() {
        return producto == null || producto.getIdProducto() == 0;
    }

    // ---- Getters y setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public ProductoDTO getProducto() {
        return producto;
    }

    public List<CategoriaDTO> getCategorias() {
        return categorias;
    }
}
