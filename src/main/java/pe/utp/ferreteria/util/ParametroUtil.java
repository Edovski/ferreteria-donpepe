package pe.utp.ferreteria.util;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Lee parámetros del request (request.getParameter) y los convierte al tipo correcto.
 * Si el valor falta o no es válido devuelve null o el valor por defecto, y la Fachada decide
 * qué mensaje mostrar.
 */
public final class ParametroUtil {

    private ParametroUtil() {
    }

    /** Texto sin espacios al inicio ni al final; null si viene vacío. */
    public static String texto(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        if (valor == null) {
            return null;
        }
        valor = valor.trim();
        return valor.isEmpty() ? null : valor;
    }

    /** Número entero; porDefecto si falta o no es un número. */
    public static int entero(HttpServletRequest req, String nombre, int porDefecto) {
        String valor = texto(req, nombre);
        if (valor == null) {
            return porDefecto;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    /** Número entero que puede faltar; null si viene vacío o no es un número (para validar RN02). */
    public static Integer enteroOpcional(HttpServletRequest req, String nombre) {
        String valor = texto(req, nombre);
        if (valor == null) {
            return null;
        }
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Número decimal (dinero); null si falta o no es un número. Acepta coma o punto decimal. */
    public static BigDecimal decimal(HttpServletRequest req, String nombre) {
        String valor = texto(req, nombre);
        if (valor == null) {
            return null;
        }
        try {
            return new BigDecimal(valor.replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Fecha en formato aaaa-mm-dd (el de input type="date"); porDefecto si falta o no es válida. */
    public static LocalDate fecha(HttpServletRequest req, String nombre, LocalDate porDefecto) {
        String valor = texto(req, nombre);
        if (valor == null) {
            return porDefecto;
        }
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            return porDefecto;
        }
    }
}
