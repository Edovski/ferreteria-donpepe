package pe.utp.ferreteria.bean;

import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseEvent;
import jakarta.faces.event.PhaseId;
import jakarta.faces.event.PhaseListener;
import java.util.logging.Logger;

/**
 * CICLO DE VIDA DE JSF: escucha las 6 fases de cada petición y las escribe en el log del servidor:
 * 1 Restore View · 2 Apply Request Values · 3 Process Validations · 4 Update Model Values ·
 * 5 Invoke Application · 6 Render Response.
 *
 * Patrón Observer: JSF avisa a los PhaseListener registrados en faces-config.xml antes y después de cada fase.
 * Se activa con el context-param ferreteria.LOG_CICLO_VIDA = true (web.xml); útil para la exposición.
 */
public class CicloVidaListener implements PhaseListener {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(CicloVidaListener.class.getName());

    @Override
    public PhaseId getPhaseId() {
        return PhaseId.ANY_PHASE;
    }

    @Override
    public void beforePhase(PhaseEvent evento) {
        if (activo(evento.getFacesContext())) {
            LOG.info(() -> "[JSF] >> " + evento.getPhaseId() + "  vista=" + vista(evento.getFacesContext()));
        }
    }

    @Override
    public void afterPhase(PhaseEvent evento) {
        if (activo(evento.getFacesContext())) {
            LOG.info(() -> "[JSF] << " + evento.getPhaseId());
        }
    }

    private boolean activo(FacesContext contexto) {
        return "true".equalsIgnoreCase(contexto.getExternalContext().getInitParameter("ferreteria.LOG_CICLO_VIDA"));
    }

    private String vista(FacesContext contexto) {
        return contexto.getViewRoot() == null ? "(aún no creada)" : contexto.getViewRoot().getViewId();
    }
}
