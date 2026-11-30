package pe.utp.ferreteria.api;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.stream.Stream;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Recurso REST /api/v1/productos (RN15: consulta externa de productos, precios y stock en JSON).
 *
 *   GET    /productos                     lista (filtros: q, categoria, estado, stockBajo)   200
 *   GET    /productos/{id}                un producto                                         200 / 404
 *   POST   /productos                     crea (X-API-Key)                                    201 + Location / 400 / 409
 *   PUT    /productos/{id}                actualiza (X-API-Key)                               200 / 400 / 404 / 409
 *   DELETE /productos/{id}                baja lógica (X-API-Key)                             204 / 404
 *
 * Es un Controlador más: igual que los Servlets y los Managed Beans, solo habla con la Fachada
 * (inyectada por CDI). Las reglas de negocio no se repiten aquí.
 */
@Path("productos")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @Inject
    private InventarioFacade inventario;

    @Context
    private UriInfo uriInfo;

    @GET
    public List<ProductoDTO> listar(@QueryParam("q") String q,
                                    @QueryParam("categoria") Integer idCategoria,
                                    @QueryParam("estado") String estado,
                                    @QueryParam("stockBajo") @DefaultValue("false") boolean stockBajo) {
        Stream<ProductoDTO> productos = inventario.listarProductos(q).stream();
        if (idCategoria != null) {
            productos = productos.filter(p -> p.getIdCategoria() == idCategoria);
        }
        if (estado != null && !estado.isBlank()) {
            productos = productos.filter(p -> estado.equalsIgnoreCase(p.getEstado()));
        }
        if (stockBajo) {
            productos = productos.filter(p -> p.isActivo() && p.isStockBajo());
        }
        return productos.toList();
    }

    @GET
    @Path("{id}")
    public ProductoDTO obtener(@PathParam("id") int id) {
        return buscar(id);
    }

    @POST
    public Response crear(ProductoDTO producto) throws ReglaNegocioException {
        exigirCuerpo(producto);
        producto.setIdProducto(0);                         // el id lo genera la base de datos
        inventario.guardarProducto(producto);
        URI ubicacion = uriInfo.getAbsolutePathBuilder().path(String.valueOf(producto.getIdProducto())).build();
        return Response.created(ubicacion).entity(buscar(producto.getIdProducto())).build();
    }

    @PUT
    @Path("{id}")
    public ProductoDTO actualizar(@PathParam("id") int id, ProductoDTO producto) throws ReglaNegocioException {
        exigirCuerpo(producto);
        buscar(id);                                        // 404 si no existe
        producto.setIdProducto(id);                        // manda el id de la URL, no el del JSON
        inventario.guardarProducto(producto);
        return buscar(id);
    }

    @DELETE
    @Path("{id}")
    public Response darDeBaja(@PathParam("id") int id) throws ReglaNegocioException {
        buscar(id);
        inventario.darDeBajaProducto(id);
        return Response.noContent().build();
    }

    private ProductoDTO buscar(int id) {
        try {
            return inventario.obtenerProducto(id);
        } catch (ReglaNegocioException e) {
            throw new RecursoNoEncontradoException(e.getCodigo(), e.getMessage());
        }
    }

    static void exigirCuerpo(Object cuerpo) throws ReglaNegocioException {
        if (cuerpo == null) {
            throw new ReglaNegocioException("API", "Envíe los datos en formato JSON en el cuerpo de la petición.");
        }
    }
}
