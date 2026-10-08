package pe.utp.ferreteria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Patrón DTO: datos del panel de inicio (4 tarjetas + tabla de productos con stock bajo). */
public class ResumenInicioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productosActivos;
    private int productosStockBajo;
    private int ventasHoy;
    private BigDecimal montoVentasHoy = BigDecimal.ZERO;
    private List<ProductoDTO> listaStockBajo = new ArrayList<>();

    public ResumenInicioDTO() {
    }

    public int getProductosActivos() {
        return productosActivos;
    }

    public void setProductosActivos(int productosActivos) {
        this.productosActivos = productosActivos;
    }

    public int getProductosStockBajo() {
        return productosStockBajo;
    }

    public void setProductosStockBajo(int productosStockBajo) {
        this.productosStockBajo = productosStockBajo;
    }

    public int getVentasHoy() {
        return ventasHoy;
    }

    public void setVentasHoy(int ventasHoy) {
        this.ventasHoy = ventasHoy;
    }

    public BigDecimal getMontoVentasHoy() {
        return montoVentasHoy;
    }

    public void setMontoVentasHoy(BigDecimal montoVentasHoy) {
        this.montoVentasHoy = montoVentasHoy;
    }

    public List<ProductoDTO> getListaStockBajo() {
        return listaStockBajo;
    }

    public void setListaStockBajo(List<ProductoDTO> listaStockBajo) {
        this.listaStockBajo = listaStockBajo;
    }
}
