package pe.utp.ferreteria.facade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.utp.ferreteria.dto.EntradaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.ProveedorDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (interfaz): proveedores y entradas de mercadería (RN04). Por dentro coordina
 * ProveedorDAO, ProductoDAO y EntradaDAO y maneja la transacción que aumenta el stock.
 * La implementación está en facade.impl.EntradaFacadeImpl. La usan los Managed Beans de JSF y la API REST.
 */
public interface EntradaFacade {

    // ---- Proveedores (errores con código "PRV")

    List<ProveedorDTO> listarProveedores();

    List<ProveedorDTO> listarProveedoresActivos();

    ProveedorDTO obtenerProveedor(int id) throws ReglaNegocioException;

    /** idProveedor 0 = registrar; si no = actualizar. RUC de 11 dígitos y único. */
    void guardarProveedor(ProveedorDTO p) throws ReglaNegocioException;

    /** ACTIVO / INACTIVO. */
    void cambiarEstadoProveedor(int id, String estado) throws ReglaNegocioException;

    // ---- Entradas de mercadería

    /** Productos ACTIVOS (con o sin stock) que pueden recibir mercadería. filtro = código o nombre. */
    List<ProductoDTO> buscarProductosParaEntrada(String filtro);

    /** Agrega un producto al borrador (RN12 cantidad, RN11 costo, RN10 activo); si ya está, suma la cantidad. */
    void agregarDetalle(EntradaDTO borrador, int idProducto, int cantidad, BigDecimal costoUnitario)
            throws ReglaNegocioException;

    void quitarDetalle(EntradaDTO borrador, int idProducto);

    /** total = Σ subtotales (los costos de compra no se separan en IGV en este módulo). */
    void calcularTotal(EntradaDTO borrador);

    /** Transacción JDBC (RN04): registra la entrada y AUMENTA el stock de cada producto. Todo o nada. */
    EntradaDTO registrarEntrada(EntradaDTO borrador, UsuarioDTO usuario) throws ReglaNegocioException;

    List<EntradaDTO> listarEntradas(LocalDate desde, LocalDate hasta);

    EntradaDTO obtenerEntrada(int idEntrada) throws ReglaNegocioException;
}
