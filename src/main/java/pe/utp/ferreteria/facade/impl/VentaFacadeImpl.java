package pe.utp.ferreteria.facade.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.ClienteDAO;
import pe.utp.ferreteria.dao.ProductoDAO;
import pe.utp.ferreteria.dao.VentaDAO;
import pe.utp.ferreteria.dto.CarritoDTO;
import pe.utp.ferreteria.dto.ClienteDTO;
import pe.utp.ferreteria.dto.DetalleVentaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.dto.VentaDTO;
import pe.utp.ferreteria.facade.VentaFacade;
import pe.utp.ferreteria.factory.DAOFactory;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (implementación) del proceso de venta. Obtiene sus DAO con DAOFactory (Factory Method).
 * La tasa del IGV y la serie del comprobante vienen del web.xml (las recibe por el constructor).
 */
public class VentaFacadeImpl implements VentaFacade {

    private static final Logger LOG = Logger.getLogger(VentaFacadeImpl.class.getName());

    private final BigDecimal tasaIgv;
    private final String serieComprobante;

    private final ProductoDAO productoDAO = DAOFactory.crearProductoDAO();
    private final ClienteDAO clienteDAO = DAOFactory.crearClienteDAO();
    private final VentaDAO ventaDAO = DAOFactory.crearVentaDAO();

    public VentaFacadeImpl(BigDecimal tasaIgv, String serieComprobante) {
        this.tasaIgv = tasaIgv;
        this.serieComprobante = serieComprobante;
    }

    @Override
    public List<ProductoDTO> buscarProductosParaVenta(String filtro) {
        try {
            return productoDAO.listar(filtro, true).stream()
                    .filter(p -> p.getStock() > 0)
                    .toList();
        } catch (SQLException e) {
            throw errorBD("buscar productos para la venta", e);
        }
    }

    @Override
    public List<ClienteDTO> listarClientes() {
        try {
            return clienteDAO.listar();
        } catch (SQLException e) {
            throw errorBD("listar clientes", e);
        }
    }

    @Override
    public void agregarAlCarrito(CarritoDTO carrito, int idProducto, int cantidad) throws ReglaNegocioException {
        // RN12: cantidad válida
        if (cantidad <= 0) {
            throw new ReglaNegocioException("RN12", "La cantidad debe ser mayor que cero.");
        }
        ProductoDTO producto;
        try {
            producto = productoDAO.buscarPorId(idProducto).orElse(null);
        } catch (SQLException e) {
            throw errorBD("buscar el producto " + idProducto, e);
        }
        // RN10: producto dado de baja
        if (producto == null || !producto.isActivo()) {
            throw new ReglaNegocioException("RN10", "El producto no está disponible para la venta.");
        }
        // RN06: control de stock (sumando lo que ya está en el carrito)
        DetalleVentaDTO item = carrito.buscarItem(idProducto);
        int cantidadTotal = cantidad + (item == null ? 0 : item.getCantidad());
        if (cantidadTotal > producto.getStock()) {
            throw new ReglaNegocioException("RN06", "Stock insuficiente: solo hay " + producto.getStock()
                    + " unidades de " + producto.getNombre() + ".");
        }

        if (item == null) {
            item = new DetalleVentaDTO();
            item.setIdProducto(producto.getIdProducto());
            item.setCodigoProducto(producto.getCodigo());
            item.setNombreProducto(producto.getNombre());
            carrito.getItems().add(item);
        }
        item.setCantidad(cantidadTotal);
        item.setPrecioUnitario(producto.getPrecioVenta());   // precio del momento en que se vende
        item.recalcularSubtotal();
        calcularTotales(carrito);
    }

    @Override
    public void quitarDelCarrito(CarritoDTO carrito, int idProducto) {
        carrito.getItems().removeIf(i -> i.getIdProducto() == idProducto);
        calcularTotales(carrito);
    }

    @Override
    public void calcularTotales(CarritoDTO carrito) {
        // Los precios de venta YA incluyen IGV (como en una boleta): se separa el IGV del total.
        BigDecimal total = carrito.getItems().stream()
                .map(DetalleVentaDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        // Indicar la escala (2) evita la ArithmeticException de las divisiones con decimales infinitos.
        BigDecimal subtotal = total.divide(BigDecimal.ONE.add(tasaIgv), 2, RoundingMode.HALF_UP);
        carrito.setTotal(total);
        carrito.setSubtotal(subtotal);
        carrito.setIgv(total.subtract(subtotal));
    }

    @Override
    public VentaDTO confirmarVenta(CarritoDTO carrito, int idCliente, UsuarioDTO vendedor) throws ReglaNegocioException {
        // RN13: la venta debe tener productos
        if (carrito == null || carrito.isVacio()) {
            throw new ReglaNegocioException("RN13", "La venta debe tener al menos un producto.");
        }
        try {
            if (clienteDAO.buscarPorId(idCliente).isEmpty()) {
                throw new ReglaNegocioException("VEN", "Seleccione un cliente válido.");
            }
        } catch (SQLException e) {
            throw errorBD("buscar el cliente " + idCliente, e);
        }
        calcularTotales(carrito);   // RN07

        VentaDTO venta = new VentaDTO();
        venta.setIdCliente(idCliente);
        venta.setIdUsuario(vendedor.getIdUsuario());
        venta.setSubtotal(carrito.getSubtotal());
        venta.setIgv(carrito.getIgv());
        venta.setTotal(carrito.getTotal());

        // ---- TRANSACCIÓN JDBC: todo o nada (RN14)
        Connection cn = null;
        int idVenta;
        try {
            cn = ConexionBD.getInstancia().getConexion();
            cn.setAutoCommit(false);                                   // inicia la transacción

            idVenta = ventaDAO.insertar(cn, venta);                    // 1. cabecera
            String numero = serieComprobante + "-" + String.format("%08d", idVenta);
            ventaDAO.asignarComprobante(cn, idVenta, numero);          // 2. B001-00000002

            for (DetalleVentaDTO item : carrito.getItems()) {          // 3. por cada producto
                // RN05 / RN08: descuenta el stock; false = otro vendedor se llevó el stock (RN06)
                if (!productoDAO.descontarStock(cn, item.getIdProducto(), item.getCantidad())) {
                    throw new ReglaNegocioException("RN06", mensajeSinStock(item));
                }
                ventaDAO.insertarDetalle(cn, idVenta, item);
            }

            cn.commit();                                               // 4. confirma toda la venta
        } catch (ReglaNegocioException | RuntimeException e) {
            deshacer(cn);                                              // RN14: el stock solo baja si todo salió bien
            throw e;
        } catch (SQLException e) {
            deshacer(cn);
            throw errorBD("confirmar la venta", e);
        } finally {
            cerrar(cn);
        }
        return obtenerVenta(idVenta);
    }

    @Override
    public List<VentaDTO> listarVentas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {          // si el usuario invierte las fechas, se ordenan
            LocalDate temporal = desde;
            desde = hasta;
            hasta = temporal;
        }
        try {
            return ventaDAO.listar(desde, hasta);
        } catch (SQLException e) {
            throw errorBD("listar ventas", e);
        }
    }

    @Override
    public VentaDTO obtenerVenta(int idVenta) throws ReglaNegocioException {
        try {
            return ventaDAO.buscarPorIdConDetalle(idVenta)
                    .orElseThrow(() -> new ReglaNegocioException("VEN", "La venta no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar la venta " + idVenta, e);
        }
    }

    // ---------------------------------------------------------------- apoyo de la transacción

    private String mensajeSinStock(DetalleVentaDTO item) {
        try {
            int stock = productoDAO.buscarPorId(item.getIdProducto()).map(ProductoDTO::getStock).orElse(0);
            return "Stock insuficiente: solo hay " + stock + " unidades de " + item.getNombreProducto() + ".";
        } catch (SQLException e) {
            return "Stock insuficiente de " + item.getNombreProducto() + ".";
        }
    }

    private void deshacer(Connection cn) {
        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "No se pudo hacer rollback de la venta", e);
            }
        }
    }

    private void cerrar(Connection cn) {
        if (cn != null) {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "No se pudo cerrar la conexión", e);
            }
        }
    }

    private static RuntimeException errorBD(String operacion, SQLException e) {
        LOG.log(Level.SEVERE, "Error al " + operacion, e);
        return new RuntimeException("Error al acceder a la base de datos", e);
    }
}
