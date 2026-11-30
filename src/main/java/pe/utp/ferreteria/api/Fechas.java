package pe.utp.ferreteria.api;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import pe.utp.ferreteria.util.ReglaNegocioException;

/** Lee fechas de los parámetros de la API en formato ISO 8601 (aaaa-mm-dd). */
final class Fechas {

    private Fechas() {
    }

    static LocalDate leer(String texto, LocalDate porDefecto) throws ReglaNegocioException {
        if (texto == null || texto.isBlank()) {
            return porDefecto;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("API", "Fecha no válida: " + texto + ". Use el formato aaaa-mm-dd.");
        }
    }
}
