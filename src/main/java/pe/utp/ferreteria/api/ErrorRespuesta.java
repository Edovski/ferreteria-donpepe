package pe.utp.ferreteria.api;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.time.LocalDateTime;

/**
 * Cuerpo JSON de TODAS las respuestas de error de la API (formato uniforme, buena práctica REST):
 * { "estado": 404, "error": "Not Found", "codigo": "PRD", "mensaje": "El producto no existe.", ... }
 */
@JsonbPropertyOrder({"estado", "error", "codigo", "mensaje", "ruta", "fecha"})
public class ErrorRespuesta {

    private int estado;
    private String error;
    private String codigo;
    private String mensaje;
    private String ruta;
    private String fecha = LocalDateTime.now().withNano(0).toString();

    public ErrorRespuesta() {
    }

    public ErrorRespuesta(int estado, String error, String codigo, String mensaje, String ruta) {
        this.estado = estado;
        this.error = error;
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.ruta = ruta;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}
