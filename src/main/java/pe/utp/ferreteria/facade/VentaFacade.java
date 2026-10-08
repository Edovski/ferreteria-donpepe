package pe.utp.ferreteria.facade;

import java.time.LocalDate;
import java.util.List;
import pe.utp.ferreteria.dto.CarritoDTO;
import pe.utp.ferreteria.dto.ClienteDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.dto.VentaDTO;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (interfaz): una sola puerta para todo el proceso de venta. Por dentro coordina
 * ProductoDAO, ClienteDAO y VentaDAO, el cálculo del IGV y la transacción JDBC.
 * La implementación está en facade.impl.VentaFacadeImpl.
 */
public interface VentaFacade {

    /** RN10: solo productos ACTIVOS y con stock. filtro = código o nombre; null = todos. */
    List<ProductoDTO> buscarProductosParaVenta(String filtro);

    List<ClienteDTO> listarClientes();

    /** Valida RN12, RN10 y RN06; si el producto ya está en el carrito, suma la cantidad. */
    void agregarAlCarrito(CarritoDTO carrito, int idProducto, int cantidad) throws ReglaNegocioException;

    void quitarDelCarrito(CarritoDTO carrito, int idProducto);

    /** RN07: total = Σ subtotales; subtotal = total / (1 + IGV); igv = total − subtotal. */
    void calcularTotales(CarritoDTO carrito);

    /** Transacción JDBC (RN05, RN06, RN08, RN13, RN14). Devuelve la venta registrada con su número. */
    VentaDTO confirmarVenta(CarritoDTO carrito, int idCliente, UsuarioDTO vendedor) throws ReglaNegocioException;

    List<VentaDTO> listarVentas(LocalDate desde, LocalDate hasta);

    VentaDTO obtenerVenta(int idVenta) throws ReglaNegocioException;
}
