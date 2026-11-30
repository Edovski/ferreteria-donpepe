package pe.utp.ferreteria.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.math.BigDecimal;
import java.util.List;
import pe.utp.ferreteria.dto.DetalleEntradaDTO;
import pe.utp.ferreteria.dto.EntradaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.ProveedorDTO;
import pe.utp.ferreteria.facade.EntradaFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Managed Bean de inventario/entrada-nueva.xhtml (RN04). El borrador de la entrada vive en el
 * @ViewScoped: agregar y quitar productos se hace por AJAX (f:ajax), sin recargar la página.
 * Al registrar, la regla de navegación "verEntrada" redirige al detalle con ?id= de la entrada.
 */
@Named
@ViewScoped
public class EntradaNuevaBean extends BeanBase {

    private static final long serialVersionUID = 1L;

    @Inject
    private EntradaFacade entradas;

    private EntradaDTO borrador;
    private List<ProveedorDTO> proveedores;

    // Panel "Agregar producto"
    private String filtro;
    private List<ProductoDTO> resultados;
    private Integer idProducto;
    private Integer cantidad = 1;
    private BigDecimal costo;

    private int idRegistrada;   // id de la entrada guardada (parámetro del redirect)

    @PostConstruct
    public void iniciar() {
        borrador = new EntradaDTO();
        proveedores = entradas.listarProveedoresActivos();
        buscarProductos();
    }

    public void buscarProductos() {
        resultados = entradas.buscarProductosParaEntrada(filtro);
    }

    /** f:ajax event="change" del combo de productos: propone el último precio de compra como costo. */
    public void seleccionarProducto() {
        costo = resultados.stream()
                .filter(p -> idProducto != null && p.getIdProducto() == idProducto)
                .map(ProductoDTO::getPrecioCompra)
                .findFirst().orElse(null);
    }

    public void agregar() {
        if (idProducto == null) {
            error(texto("entrada.seleccioneProducto"));
            return;
        }
        try {
            entradas.agregarDetalle(borrador, idProducto, cantidad == null ? 0 : cantidad, costo);
            idProducto = null;
            cantidad = 1;
            costo = null;
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        }
    }

    public void quitar(DetalleEntradaDTO d) {
        entradas.quitarDetalle(borrador, d.getIdProducto());
    }

    public String registrar() {
        try {
            EntradaDTO registrada = entradas.registrarEntrada(borrador, usuarioActual());
            idRegistrada = registrada.getIdEntrada();
            exito("entrada.registrada", registrada.getIdEntrada(), registrada.getTotalUnidades());
            mantenerMensajes();
            return "verEntrada";        // faces-config.xml: redirect a entrada.xhtml?id=#{entradaNuevaBean.idRegistrada}
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
            return null;
        }
    }

    // ---- Getters y setters

    public EntradaDTO getBorrador() {
        return borrador;
    }

    public List<ProveedorDTO> getProveedores() {
        return proveedores;
    }

    public String getFiltro() {
        return filtro;
    }

    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    public List<ProductoDTO> getResultados() {
        return resultados;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public int getIdRegistrada() {
        return idRegistrada;
    }
}
