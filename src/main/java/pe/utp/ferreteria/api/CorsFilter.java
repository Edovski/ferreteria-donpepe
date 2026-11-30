package pe.utp.ferreteria.api;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

/**
 * CORS: permite que una página web de otro dominio (por ejemplo, la tienda en línea o un catálogo)
 * consulte la API desde el navegador con fetch(). Se agrega a todas las respuestas de /api.
 */
@Provider
public class CorsFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext peticion, ContainerResponseContext respuesta) {
        respuesta.getHeaders().putSingle("Access-Control-Allow-Origin", "*");
        respuesta.getHeaders().putSingle("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        respuesta.getHeaders().putSingle("Access-Control-Allow-Headers", "Content-Type, " + ApiKeyFilter.CABECERA);
    }
}
