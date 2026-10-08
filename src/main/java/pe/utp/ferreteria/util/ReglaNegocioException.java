package pe.utp.ferreteria.util;

/**
 * Error de regla de negocio (RN01, RN06, AUT, USU...). La lanzan las Fachadas y el Servlet muestra
 * el mensaje al usuario.
 */
public class ReglaNegocioException extends Exception {

    private final String codigo;

    public ReglaNegocioException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
