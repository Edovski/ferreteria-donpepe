package pe.utp.ferreteria.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import pe.utp.ferreteria.dto.UsuarioDTO;

/**
 * Clase base de los Managed Beans de JSF. Reúne lo que todos necesitan:
 * - textos del Resource Bundle "msg" (i18n/mensajes*.properties) según el idioma de la vista;
 * - mensajes para h:messages (FacesMessage) que sobreviven a un redirect (Flash scope);
 * - el usuario que inició sesión (lo guardó LoginServlet en la sesión HTTP: JSF y Servlets la comparten).
 */
public abstract class BeanBase implements Serializable {

    private static final long serialVersionUID = 1L;

    protected FacesContext contexto() {
        return FacesContext.getCurrentInstance();
    }

    protected ExternalContext externo() {
        return contexto().getExternalContext();
    }

    /** Texto del Resource Bundle (registrado en faces-config.xml con var = "msg"). */
    protected String texto(String clave, Object... argumentos) {
        ResourceBundle bundle = contexto().getApplication().getResourceBundle(contexto(), "msg");
        try {
            String patron = bundle.getString(clave);
            return argumentos.length == 0 ? patron : MessageFormat.format(patron, argumentos);
        } catch (MissingResourceException e) {
            return "???" + clave + "???";
        }
    }

    protected void exito(String clave, Object... argumentos) {
        agregar(FacesMessage.SEVERITY_INFO, texto(clave, argumentos));
    }

    protected void aviso(String clave, Object... argumentos) {
        agregar(FacesMessage.SEVERITY_WARN, texto(clave, argumentos));
    }

    /** Errores de las Fachadas (ReglaNegocioException): su mensaje ya viene redactado. */
    protected void error(String mensaje) {
        agregar(FacesMessage.SEVERITY_ERROR, mensaje);
    }

    private void agregar(FacesMessage.Severity severidad, String mensaje) {
        contexto().addMessage(null, new FacesMessage(severidad, mensaje, null));
    }

    /** Patrón Post/Redirect/Get en JSF: los mensajes viajan en el Flash y se muestran tras el redirect. */
    protected void mantenerMensajes() {
        externo().getFlash().setKeepMessages(true);
    }

    protected UsuarioDTO usuarioActual() {
        return (UsuarioDTO) externo().getSessionMap().get("usuarioLogueado");
    }

    /** Administrador o Encargado de inventario (el Vendedor solo consulta). */
    public boolean isPuedeEditarInventario() {
        UsuarioDTO u = usuarioActual();
        return u != null && (u.isAdministrador() || u.isEncargadoInventario());
    }
}
