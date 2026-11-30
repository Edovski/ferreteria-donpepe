package pe.utp.ferreteria.dto;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import jakarta.json.bind.annotation.JsonbTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Patrón DTO: un producto del inventario. Dinero en BigDecimal (nunca double).
 * stock y stockMinimo son Integer (no int) para distinguir "campo vacío" (null) de cero en el formulario (RN02).
 */
@JsonbPropertyOrder({"idProducto", "codigo", "nombre", "idCategoria", "nombreCategoria", "marca", "unidadMedida",
        "precioVenta", "stock", "stockMinimo", "stockBajo", "estado", "fechaRegistro"})
public class ProductoDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int idProducto;
    private String codigo;
    private String nombre;
    private int idCategoria;
    private String nombreCategoria;
    private String marca;
    private String unidadMedida;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private Integer stock;
    private Integer stockMinimo;
    private String estado;
    private LocalDateTime fechaRegistro;

    public ProductoDTO() {
    }

    /** RN09: stock en el mínimo o por debajo. Para EL: ${p.stockBajo} */
    public boolean isStockBajo() {
        return stock != null && stockMinimo != null && stock <= stockMinimo;
    }

    /** RN10: un producto dado de baja no se vende. Para EL: ${p.activo} */
    @JsonbTransient
    public boolean isActivo() {
        return "ACTIVO".equals(estado);
    }

    /** Fecha de registro como texto (fmt:formatDate no acepta LocalDateTime). */
    @JsonbTransient
    public String getFechaTexto() {
        return fechaRegistro == null ? "" : fechaRegistro.format(FORMATO_FECHA);
    }

    // ---- Getters y setters

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    /** API REST: el costo es dato interno, no se publica en el JSON (sí se recibe al crear o editar). */
    @JsonbTransient
    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
