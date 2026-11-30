package pe.utp.ferreteria.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Managed Bean de inventario/categorias.xhtml: lista (h:dataTable) y formulario en la misma página.
 * Los botones de la tabla pasan la fila al método con EL de métodos: #{categoriaBean.editar(c)}.
 */
@Named
@ViewScoped
public class CategoriaBean extends BeanBase {

    private static final long serialVersionUID = 1L;

    @Inject
    private InventarioFacade inventario;

    private List<CategoriaDTO> categorias;
    private CategoriaDTO categoria;          // la que se está registrando o editando

    @PostConstruct
    public void iniciar() {
        categorias = inventario.listarCategorias();
        nueva();
    }

    public void nueva() {
        categoria = new CategoriaDTO();
    }

    public void editar(CategoriaDTO c) {
        // Copia: si el usuario cancela, la fila de la tabla no cambia.
        categoria = new CategoriaDTO();
        categoria.setIdCategoria(c.getIdCategoria());
        categoria.setNombre(c.getNombre());
        categoria.setDescripcion(c.getDescripcion());
        categoria.setEstado(c.getEstado());
    }

    public void guardar() {
        boolean esNueva = categoria.getIdCategoria() == 0;
        try {
            inventario.guardarCategoria(categoria);
            exito(esNueva ? "categoria.registrada" : "categoria.actualizada", categoria.getNombre());
            iniciar();
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        }
    }

    public void cambiarEstado(CategoriaDTO c) {
        String nuevoEstado = c.isActiva() ? "INACTIVO" : "ACTIVO";
        try {
            inventario.cambiarEstadoCategoria(c.getIdCategoria(), nuevoEstado);
            exito(c.isActiva() ? "categoria.desactivada" : "categoria.activada", c.getNombre());
            iniciar();
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        }
    }

    public boolean isEditando() {
        return categoria != null && categoria.getIdCategoria() != 0;
    }

    public List<CategoriaDTO> getCategorias() {
        return categorias;
    }

    public CategoriaDTO getCategoria() {
        return categoria;
    }
}
