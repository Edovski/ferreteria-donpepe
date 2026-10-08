package pe.utp.ferreteria.facade;

import java.util.List;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.ResumenInicioDTO;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (interfaz): punto único de los Servlets hacia el inventario (categorías, productos y
 * resumen del panel de inicio). La implementación está en facade.impl.InventarioFacadeImpl.
 */
public interface InventarioFacade {

    // ---- Categorías

    List<CategoriaDTO> listarCategorias();

    List<CategoriaDTO> listarCategoriasActivas();

    CategoriaDTO obtenerCategoria(int id) throws ReglaNegocioException;

    /** idCategoria 0 = registrar; si no = actualizar. */
    void guardarCategoria(CategoriaDTO c) throws ReglaNegocioException;

    /** ACTIVO / INACTIVO. */
    void cambiarEstadoCategoria(int id, String estado) throws ReglaNegocioException;

    // ---- Productos

    /** Todos los productos (incluye los dados de baja). filtro = código o nombre; null = todos. */
    List<ProductoDTO> listarProductos(String filtro);

    ProductoDTO obtenerProducto(int id) throws ReglaNegocioException;

    /** idProducto 0 = registrar; si no = actualizar. Valida RN02, RN01, RN11, RN03 y categoría activa. */
    void guardarProducto(ProductoDTO p) throws ReglaNegocioException;

    /** Baja lógica (estado = 'BAJA'). */
    void darDeBajaProducto(int id) throws ReglaNegocioException;

    // ---- Panel de inicio

    /** Une dos subsistemas (productos y ventas) en un solo resumen: el Servlet no sabe de dónde sale cada dato. */
    ResumenInicioDTO obtenerResumenInicio();
}
