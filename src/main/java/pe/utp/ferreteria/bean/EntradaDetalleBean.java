package pe.utp.ferreteria.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.utp.ferreteria.dto.EntradaDTO;
import pe.utp.ferreteria.facade.EntradaFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Managed Bean de inventario/entrada.xhtml?id=N (detalle de una entrada). @RequestScoped: solo muestra
 * datos, no necesita recordar nada entre peticiones.
 */
@Named
@RequestScoped
public class EntradaDetalleBean extends BeanBase {

    private static final long serialVersionUID = 1L;

    @Inject
    private EntradaFacade entradas;

    private Integer id;
    private EntradaDTO entrada;

    public String cargar() {
        try {
            entrada = entradas.obtenerEntrada(id == null ? 0 : id);
            return null;
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
            mantenerMensajes();
            return "listaEntradas";
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public EntradaDTO getEntrada() {
        return entrada;
    }
}
