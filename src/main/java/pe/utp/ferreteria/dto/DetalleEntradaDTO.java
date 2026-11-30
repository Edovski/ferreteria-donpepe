package pe.utp.ferreteria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Patrón DTO: una línea de la entrada de mercadería: producto, cantidad, costo unitario y subtotal. */
public class DetalleEntradaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idDetalleEntrada;
    private int idEntrada;
    private int idProducto;
    private String codigoProducto;
    private String nombreProducto;
    private int cantidad;
    private BigDecimal costoUnitario;
    private BigDecimal subtotal;

    public DetalleEntradaDTO() {
    }

    /** subtotal = costoUnitario × cantidad (2 decimales). */
    public void recalcularSubtotal() {
        subtotal = costoUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    // ---- Getters y setters

    public int getIdDetalleEntrada() {
        return idDetalleEntrada;
    }

    public void setIdDetalleEntrada(int idDetalleEntrada) {
        this.idDetalleEntrada = idDetalleEntrada;
    }

    public int getIdEntrada() {
        return idEntrada;
    }

    public void setIdEntrada(int idEntrada) {
        this.idEntrada = idEntrada;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(BigDecimal costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
