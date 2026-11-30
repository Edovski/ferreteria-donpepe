package pe.utp.ferreteria.dto;

import jakarta.json.bind.annotation.JsonbTransient;
import java.io.Serializable;

/** Patrón DTO: una categoría de productos (Herramientas manuales, Electricidad, ...). */
public class CategoriaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idCategoria;
    private String nombre;
    private String descripcion;
    private String estado;

    public CategoriaDTO() {
    }

    /** Para EL: ${cat.activa} */
    @JsonbTransient
    public boolean isActiva() {
        return "ACTIVO".equals(estado);
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
