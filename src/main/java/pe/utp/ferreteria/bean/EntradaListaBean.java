package pe.utp.ferreteria.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.utp.ferreteria.dto.EntradaDTO;
import pe.utp.ferreteria.facade.EntradaFacade;

/** Managed Bean de inventario/entradas.xhtml: entradas de mercadería filtradas por fechas (últimos 30 días). */
@Named
@ViewScoped
public class EntradaListaBean extends BeanBase {

    private static final long serialVersionUID = 1L;

    @Inject
    private EntradaFacade entradas;

    private LocalDate desde = LocalDate.now().minusDays(30);
    private LocalDate hasta = LocalDate.now();
    private List<EntradaDTO> lista;

    @PostConstruct
    public void filtrar() {
        if (desde == null) {
            desde = LocalDate.now().minusDays(30);
        }
        if (hasta == null) {
            hasta = LocalDate.now();
        }
        lista = entradas.listarEntradas(desde, hasta);
    }

    public BigDecimal getMontoTotal() {
        return lista.stream().map(EntradaDTO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public LocalDate getDesde() {
        return desde;
    }

    public void setDesde(LocalDate desde) {
        this.desde = desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public void setHasta(LocalDate hasta) {
        this.hasta = hasta;
    }

    public List<EntradaDTO> getLista() {
        return lista;
    }
}
