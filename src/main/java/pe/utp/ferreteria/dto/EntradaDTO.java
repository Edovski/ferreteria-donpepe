package pe.utp.ferreteria.dto;

import jakarta.json.bind.annotation.JsonbTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón DTO: entrada de mercadería (cabecera + detalles). Mientras se arma en la pantalla sirve de
 * "borrador" (como el CarritoDTO de las ventas); al registrarse recibe su id y su fecha.
 */
public class EntradaDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int idEntrada;
    private int idProveedor;
    private String rucProveedor;
    private String razonSocialProveedor;
    private int idUsuario;
    private String nombreUsuario;
    private String nroDocumento;
    private LocalDateTime fecha;
    private BigDecimal total = BigDecimal.ZERO;
    private List<DetalleEntradaDTO> detalles = new ArrayList<>();

    public EntradaDTO() {
    }

    @JsonbTransient
    public boolean isVacia() {
        return detalles.isEmpty();
    }

    /** Suma de unidades que ingresan al almacén. */
    public int getTotalUnidades() {
        return detalles.stream().mapToInt(DetalleEntradaDTO::getCantidad).sum();
    }

    public DetalleEntradaDTO buscarDetalle(int idProducto) {
        return detalles.stream().filter(d -> d.getIdProducto() == idProducto).findFirst().orElse(null);
    }

    @JsonbTransient
    public String getFechaTexto() {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA);
    }

    // ---- Getters y setters

    public int getIdEntrada() {
        return idEntrada;
    }

    public void setIdEntrada(int idEntrada) {
        this.idEntrada = idEntrada;
    }

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getRucProveedor() {
        return rucProveedor;
    }

    public void setRucProveedor(String rucProveedor) {
        this.rucProveedor = rucProveedor;
    }

    public String getRazonSocialProveedor() {
        return razonSocialProveedor;
    }

    public void setRazonSocialProveedor(String razonSocialProveedor) {
        this.razonSocialProveedor = razonSocialProveedor;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNroDocumento() {
        return nroDocumento;
    }

    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleEntradaDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleEntradaDTO> detalles) {
        this.detalles = detalles;
    }
}
