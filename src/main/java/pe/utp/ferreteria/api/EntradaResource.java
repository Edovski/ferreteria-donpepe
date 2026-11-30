package pe.utp.ferreteria.api;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.time.LocalDate;
import java.util.List;
import pe.utp.ferreteria.dto.EntradaDTO;
import pe.utp.ferreteria.dto.ProveedorDTO;
import pe.utp.ferreteria.facade.EntradaFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Recursos REST de abastecimiento (requieren X-API-Key):
 *   GET /entradas?desde=2026-11-01&amp;hasta=2026-11-30   entradas de mercadería del periodo (por defecto, 30 días)
 *   GET /entradas/{id}                                 una entrada con su detalle            200 / 404
 *   GET /entradas/proveedores                          proveedores registrados
 */
@Path("entradas")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class EntradaResource {

    @Inject
    private EntradaFacade entradas;

    @GET
    public List<EntradaDTO> listar(@QueryParam("desde") String desde, @QueryParam("hasta") String hasta)
            throws ReglaNegocioException {
        LocalDate fin = Fechas.leer(hasta, LocalDate.now());
        LocalDate inicio = Fechas.leer(desde, fin.minusDays(30));
        return entradas.listarEntradas(inicio, fin);
    }

    @GET
    @Path("{id: \\d+}")
    public EntradaDTO obtener(@PathParam("id") int id) {
        try {
            return entradas.obtenerEntrada(id);
        } catch (ReglaNegocioException e) {
            throw new RecursoNoEncontradoException(e.getCodigo(), e.getMessage());
        }
    }

    @GET
    @Path("proveedores")
    public List<ProveedorDTO> proveedores() {
        return entradas.listarProveedores();
    }
}
