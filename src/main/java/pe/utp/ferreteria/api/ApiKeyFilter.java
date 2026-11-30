package pe.utp.ferreteria.api;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Seguridad de la API REST (filtro de JAX-RS, se ejecuta antes de cada recurso).
 *
 * - GET de /productos y /categorias: público, es la consulta externa de precios y stock (RN15).
 * - Todo lo demás (POST, PUT, DELETE y las consultas de /ventas y /entradas): exige la cabecera
 *   X-API-Key con la clave del context-param "api.clave" de web.xml. Sin ella responde 401 Unauthorized.
 *
 * La API no usa la sesión HTTP (es "stateless", buena práctica REST): cada petición trae su credencial.
 */
@Provider
public class ApiKeyFilter implements ContainerRequestFilter {

    public static final String CABECERA = "X-API-Key";

    @Context
    private ServletContext contexto;

    @Override
    public void filter(ContainerRequestContext peticion) {
        if (HttpMethod.OPTIONS.equals(peticion.getMethod()) || esConsultaPublica(peticion)) {
            return;
        }
        String claveEsperada = contexto.getInitParameter("api.clave");
        String claveRecibida = peticion.getHeaderString(CABECERA);
        if (claveEsperada == null || claveRecibida == null || !iguales(claveEsperada, claveRecibida)) {
            ErrorRespuesta error = new ErrorRespuesta(401, "Unauthorized", "API",
                    "Falta la cabecera " + CABECERA + " o la clave no es correcta.",
                    "/" + peticion.getUriInfo().getPath());
            peticion.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .header("WWW-Authenticate", "ApiKey header=\"" + CABECERA + "\"")
                    .type(MediaType.APPLICATION_JSON).entity(error).build());
        }
    }

    private boolean esConsultaPublica(ContainerRequestContext peticion) {
        String ruta = peticion.getUriInfo().getPath();
        return HttpMethod.GET.equals(peticion.getMethod())
                && (ruta.startsWith("productos") || ruta.startsWith("categorias"));
    }

    /** Comparación en tiempo constante (no revela por cuántos caracteres falló la clave). */
    private boolean iguales(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
