package pe.utp.ferreteria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón DTO: carrito de la venta en curso. Vive en la SESIÓN (atributo "carrito") hasta que se confirma
 * o se cancela. Los totales los calcula VentaFacade.calcularTotales (RN07).
 */
public class CarritoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<DetalleVentaDTO> items = new ArrayList<>();
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal igv = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;

    /** Para EL: ${sessionScope.carrito.vacio} */
    public boolean isVacio() {
        return items.isEmpty();
    }

    /** Número de productos distintos en el carrito. */
    public int getCantidadItems() {
        return items.size();
    }

    /** La línea del producto, o null si aún no está en el carrito. */
    public DetalleVentaDTO buscarItem(int idProducto) {
        return items.stream().filter(i -> i.getIdProducto() == idProducto).findFirst().orElse(null);
    }

    public List<DetalleVentaDTO> getItems() {
        return items;
    }

    public void setItems(List<DetalleVentaDTO> items) {
        this.items = items;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getIgv() {
        return igv;
    }

    public void setIgv(BigDecimal igv) {
        this.igv = igv;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
