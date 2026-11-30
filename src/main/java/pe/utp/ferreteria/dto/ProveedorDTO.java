package pe.utp.ferreteria.dto;

import jakarta.json.bind.annotation.JsonbTransient;
import java.io.Serializable;

/** Patrón DTO: datos de un proveedor (tabla proveedor). Lo usan el módulo de entradas (JSF) y la API REST. */
public class ProveedorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idProveedor;
    private String ruc;
    private String razonSocial;
    private String telefono;
    private String email;
    private String direccion;
    private String estado;

    public ProveedorDTO() {
    }

    @JsonbTransient
    public boolean isActivo() {
        return "ACTIVO".equals(estado);
    }

    // ---- Getters y setters

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
