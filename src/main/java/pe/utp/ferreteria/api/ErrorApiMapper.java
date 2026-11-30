package pe.utp.ferreteria.api;

import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * ExceptionMapper de JAX-RS: convierte CUALQUIER excepción en una respuesta JSON con el código HTTP correcto.
 * Así los recursos solo lanzan excepciones y no repiten el armado de errores (manejo centralizado).
 *
 *   ReglaNegocioException RN01 (código duplicado) ...... 409 Conflict
 *   ReglaNegocioException (resto de reglas) ............ 400 Bad Request
 *   RecursoNoEncontradoException ....................... 404 Not Found
 *   JSON mal escrito (ProcessingException, JsonbException) 400 Bad Request
 *   WebApplicationException (ruta inexistente...) ...... su propio código (404, 405, 415...)
 *   Cualquier otro error ............................... 500 Internal Server Error (sin detalles internos)
 */
@Provider
public class ErrorApiMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(ErrorApiMapper.class.getName());

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Exception e) {
        Response.Status estado;
        String codigo;
        String mensaje;

        if (e instanceof ReglaNegocioException rn) {
            estado = "RN01".equals(rn.getCodigo()) ? Response.Status.CONFLICT : Response.Status.BAD_REQUEST;
            codigo = rn.getCodigo();
            mensaje = rn.getMessage();
        } else if (e instanceof RecursoNoEncontradoException nf) {
            estado = Response.Status.NOT_FOUND;
            codigo = nf.getCodigo();
            mensaje = nf.getMessage();
        } else if (e instanceof ProcessingException || e instanceof JsonbException) {
            estado = Response.Status.BAD_REQUEST;
            codigo = "JSON";
            mensaje = "El cuerpo de la petición no es un JSON válido para este recurso.";
        } else if (e instanceof WebApplicationException wae) {
            Response.StatusType tipo = wae.getResponse().getStatusInfo();
            estado = Response.Status.fromStatusCode(tipo.getStatusCode());
            if (estado == null) {
                estado = Response.Status.BAD_REQUEST;
            }
            codigo = "HTTP";
            mensaje = estado == Response.Status.BAD_REQUEST
                    ? "La petición no es válida. Revise el JSON y los parámetros enviados."
                    : tipo.getReasonPhrase();
        } else {
            LOG.log(Level.SEVERE, "Error no controlado en la API REST", e);
            estado = Response.Status.INTERNAL_SERVER_ERROR;
            codigo = "SRV";
            mensaje = "Ocurrió un error interno. Intente nuevamente.";
        }

        String ruta = uriInfo == null ? null : "/" + uriInfo.getPath();
        ErrorRespuesta cuerpo = new ErrorRespuesta(estado.getStatusCode(), estado.getReasonPhrase(), codigo, mensaje, ruta);
        return Response.status(estado).type(MediaType.APPLICATION_JSON).entity(cuerpo).build();
    }
}
