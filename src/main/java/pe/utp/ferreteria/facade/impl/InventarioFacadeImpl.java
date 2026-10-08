package pe.utp.ferreteria.facade.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.dao.CategoriaDAO;
import pe.utp.ferreteria.dao.ProductoDAO;
import pe.utp.ferreteria.dao.VentaDAO;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.ResumenInicioDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.factory.DAOFactory;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (implementación): reglas de negocio del inventario. Obtiene sus DAO con DAOFactory
 * (Factory Method) y no conoce nada de jakarta.servlet.
 */
public class InventarioFacadeImpl implements InventarioFacade {

    private static final Logger LOG = Logger.getLogger(InventarioFacadeImpl.class.getName());

    /** Máximo que cabe en DECIMAL(10,2). */
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("99999999.99");

    private final CategoriaDAO categoriaDAO = DAOFactory.crearCategoriaDAO();
    private final ProductoDAO productoDAO = DAOFactory.crearProductoDAO();
    private final VentaDAO ventaDAO = DAOFactory.crearVentaDAO();

    // ---------------------------------------------------------------- Categorías

    @Override
    public List<CategoriaDTO> listarCategorias() {
        try {
            return categoriaDAO.listar();
        } catch (SQLException e) {
            throw errorBD("listar categorías", e);
        }
    }

    @Override
    public List<CategoriaDTO> listarCategoriasActivas() {
        try {
            return categoriaDAO.listarActivas();
        } catch (SQLException e) {
            throw errorBD("listar categorías activas", e);
        }
    }

    @Override
    public CategoriaDTO obtenerCategoria(int id) throws ReglaNegocioException {
        try {
            return categoriaDAO.buscarPorId(id)
                    .orElseThrow(() -> new ReglaNegocioException("CAT", "La categoría no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar la categoría " + id, e);
        }
    }

    @Override
    public void guardarCategoria(CategoriaDTO c) throws ReglaNegocioException {
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new ReglaNegocioException("CAT", "Ingrese el nombre de la categoría.");
        }
        if (c.getNombre().length() > 60 || (c.getDescripcion() != null && c.getDescripcion().length() > 200)) {
            throw new ReglaNegocioException("CAT", "El nombre admite hasta 60 caracteres y la descripción hasta 200.");
        }
        boolean esNueva = c.getIdCategoria() == 0;
        try {
            if (categoriaDAO.existeNombre(c.getNombre(), esNueva ? null : c.getIdCategoria())) {
                throw new ReglaNegocioException("CAT", "Ya existe una categoría con ese nombre.");
            }
            if (esNueva) {
                c.setIdCategoria(categoriaDAO.insertar(c));
            } else {
                obtenerCategoria(c.getIdCategoria());   // comprueba que exista
                categoriaDAO.actualizar(c);
            }
        } catch (SQLException e) {
            throw errorBD("guardar la categoría " + c.getNombre(), e);
        }
    }

    @Override
    public void cambiarEstadoCategoria(int id, String estado) throws ReglaNegocioException {
        if (!"ACTIVO".equals(estado) && !"INACTIVO".equals(estado)) {
            throw new ReglaNegocioException("CAT", "Estado no válido.");
        }
        obtenerCategoria(id);
        try {
            categoriaDAO.cambiarEstado(id, estado);
        } catch (SQLException e) {
            throw errorBD("cambiar el estado de la categoría " + id, e);
        }
    }

    // ---------------------------------------------------------------- Productos

    @Override
    public List<ProductoDTO> listarProductos(String filtro) {
        try {
            return productoDAO.listar(filtro, false);
        } catch (SQLException e) {
            throw errorBD("listar productos", e);
        }
    }

    @Override
    public ProductoDTO obtenerProducto(int id) throws ReglaNegocioException {
        try {
            return productoDAO.buscarPorId(id)
                    .orElseThrow(() -> new ReglaNegocioException("PRD", "El producto no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar el producto " + id, e);
        }
    }

    @Override
    public void guardarProducto(ProductoDTO p) throws ReglaNegocioException {
        // RN02: datos obligatorios
        if (vacio(p.getCodigo()) || vacio(p.getNombre()) || p.getIdCategoria() <= 0
                || p.getPrecioCompra() == null || p.getPrecioVenta() == null || p.getStock() == null) {
            throw new ReglaNegocioException("RN02", "Complete todos los campos obligatorios.");
        }
        p.setCodigo(p.getCodigo().trim().toUpperCase());
        p.setUnidadMedida(vacio(p.getUnidadMedida()) ? "UNIDAD" : p.getUnidadMedida().trim().toUpperCase());
        if (p.getStockMinimo() == null) {
            p.setStockMinimo(0);
        }
        if (p.getCodigo().length() > 20 || p.getNombre().length() > 120
                || (p.getMarca() != null && p.getMarca().length() > 60) || p.getUnidadMedida().length() > 20) {
            throw new ReglaNegocioException("RN02",
                    "Revise el largo de los campos: código 20, nombre 120, marca 60 y unidad 20 caracteres.");
        }
        boolean esNuevo = p.getIdProducto() == 0;
        try {
            // RN01: código único
            if (productoDAO.existeCodigo(p.getCodigo(), esNuevo ? null : p.getIdProducto())) {
                throw new ReglaNegocioException("RN01", "Ya existe un producto con el código " + p.getCodigo() + ".");
            }
            // RN11: precios válidos (dinero con 2 decimales, redondeo HALF_UP)
            p.setPrecioCompra(p.getPrecioCompra().setScale(2, RoundingMode.HALF_UP));
            p.setPrecioVenta(p.getPrecioVenta().setScale(2, RoundingMode.HALF_UP));
            if (p.getPrecioCompra().signum() <= 0 || p.getPrecioVenta().signum() <= 0) {
                throw new ReglaNegocioException("RN11", "Los precios deben ser mayores que cero.");
            }
            if (p.getPrecioCompra().compareTo(PRECIO_MAXIMO) > 0 || p.getPrecioVenta().compareTo(PRECIO_MAXIMO) > 0) {
                throw new ReglaNegocioException("RN11", "El precio es demasiado grande.");
            }
            // RN03: stock no negativo
            if (p.getStock() < 0 || p.getStockMinimo() < 0) {
                throw new ReglaNegocioException("RN03", "El stock no puede ser negativo.");
            }
            // La categoría debe existir y estar activa
            CategoriaDTO categoria = categoriaDAO.buscarPorId(p.getIdCategoria()).orElse(null);
            if (categoria == null || !categoria.isActiva()) {
                throw new ReglaNegocioException("CAT", "Seleccione una categoría válida.");
            }

            if (esNuevo) {
                p.setIdProducto(productoDAO.insertar(p));
            } else {
                obtenerProducto(p.getIdProducto());   // comprueba que exista
                productoDAO.actualizar(p);
            }
        } catch (SQLException e) {
            throw errorBD("guardar el producto " + p.getCodigo(), e);
        }
    }

    @Override
    public void darDeBajaProducto(int id) throws ReglaNegocioException {
        ProductoDTO producto = obtenerProducto(id);
        if (!producto.isActivo()) {
            throw new ReglaNegocioException("PRD", "El producto ya está dado de baja.");
        }
        try {
            productoDAO.darDeBaja(id);
        } catch (SQLException e) {
            throw errorBD("dar de baja el producto " + id, e);
        }
    }

    // ---------------------------------------------------------------- Panel de inicio

    @Override
    public ResumenInicioDTO obtenerResumenInicio() {
        try {
            ResumenInicioDTO resumen = new ResumenInicioDTO();
            List<ProductoDTO> stockBajo = productoDAO.listarStockBajo();   // RN09
            resumen.setProductosActivos(productoDAO.contarActivos());
            resumen.setListaStockBajo(stockBajo);
            resumen.setProductosStockBajo(stockBajo.size());
            resumen.setVentasHoy(ventaDAO.contarVentasDelDia());
            resumen.setMontoVentasHoy(ventaDAO.montoVentasDelDia());
            return resumen;
        } catch (SQLException e) {
            throw errorBD("obtener el resumen de inicio", e);
        }
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static RuntimeException errorBD(String operacion, SQLException e) {
        LOG.log(Level.SEVERE, "Error al " + operacion, e);
        return new RuntimeException("Error al acceder a la base de datos", e);
    }
}
