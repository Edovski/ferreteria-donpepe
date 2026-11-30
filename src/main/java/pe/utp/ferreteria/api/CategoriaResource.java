package pe.utp.ferreteria.api;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Recurso REST /api/v1/categorias (solo lectura, público).
 *
 *   GET /categorias                    todas las categorías
 *   GET /categorias/{id}               una categoría                      200 / 404
 *   GET /categorias/{id}/productos     sub-recurso: productos de la categoría (convención REST de anidar)
 */
@Path("categorias")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class CategoriaResource {

    @Inject
    private InventarioFacade inventario;

    @GET
    public List<CategoriaDTO> listar() {
        return inventario.listarCategorias();
    }

    @GET
    @Path("{id}")
    public CategoriaDTO obtener(@PathParam("id") int id) {
        return buscar(id);
    }

    @GET
    @Path("{id}/productos")
    public List<ProductoDTO> productos(@PathParam("id") int id) {
        buscar(id);
        return inventario.listarProductos(null).stream()
                .filter(p -> p.getIdCategoria() == id)
                .toList();
    }

    private CategoriaDTO buscar(int id) {
        try {
            return inventario.obtenerCategoria(id);
        } catch (ReglaNegocioException e) {
            throw new RecursoNoEncontradoException(e.getCodigo(), e.getMessage());
        }
    }
}
