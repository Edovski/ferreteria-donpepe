package pe.utp.ferreteria.dto;

import java.io.Serializable;

/** Patrón DTO: un cliente. El id 1 es "CLIENTES VARIOS" (venta sin datos del comprador). */
public class ClienteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idCliente;
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombre;
    private String telefono;

    public ClienteDTO() {
    }

    /** Para EL: ${cli.documento} → "DNI 45678912" */
    public String getDocumento() {
        return tipoDocumento + " " + numeroDocumento;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
