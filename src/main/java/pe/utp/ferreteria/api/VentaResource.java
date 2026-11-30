package pe.utp.ferreteria.api;

import jakarta.enterprise.context.RequestScoped;
import jakarta.servlet.ServletContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.utp.ferreteria.dto.VentaDTO;
import pe.utp.ferreteria.facade.VentaFacade;
import pe.utp.ferreteria.facade.impl.VentaFacadeImpl;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Recurso REST de ventas, solo lectura (requiere X-API-Key). Útil, por ejemplo, para un sistema contable.
 *   GET /ventas?desde=2026-11-01&amp;hasta=2026-11-30   ventas del periodo (por defecto, el día de hoy)
 *   GET /ventas/{id}                                 una venta con su detalle            200 / 404
 * Las ventas se registran solo desde la aplicación web (la API no crea ventas).
 */
@Path("ventas")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class VentaResource {

    @Context
    private ServletContext contexto;

    @GET
    public List<VentaDTO> listar(@QueryParam("desde") String desde, @QueryParam("hasta") String hasta)
            throws ReglaNegocioException {
        LocalDate fin = Fechas.leer(hasta, LocalDate.now());
        LocalDate inicio = Fechas.leer(desde, fin);
        return fachada().listarVentas(inicio, fin);
    }

    @GET
    @Path("{id}")
    public VentaDTO obtener(@PathParam("id") int id) {
        try {
            return fachada().obtenerVenta(id);
        } catch (ReglaNegocioException e) {
            throw new RecursoNoEncontradoException(e.getCodigo(), e.getMessage());
        }
    }

    /** La tasa del IGV y la serie vienen de web.xml (atributos de aplicación que carga AppContextListener). */
    private VentaFacade fachada() {
        return new VentaFacadeImpl((BigDecimal) contexto.getAttribute("tasaIgv"),
                (String) contexto.getAttribute("serieComprobante"));
    }
}
