package pe.utp.ferreteria.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Locale;

/**
 * JSF RESOURCE BUNDLES: idioma de las vistas JSF. El <f:view locale="#{idiomaBean.locale}"> de la
 * plantilla elige entre i18n/mensajes.properties (español, por defecto) y i18n/mensajes_en.properties.
 * @SessionScoped: el idioma elegido se recuerda mientras dure la sesión.
 */
@Named
@SessionScoped
public class IdiomaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private Locale locale = Locale.forLanguageTag("es-PE");

    public Locale getLocale() {
        return locale;
    }

    public String getIdioma() {
        return locale.getLanguage();
    }

    /** Cambia el idioma y vuelve a la misma página (redirect para que la vista se construya de nuevo). */
    public String cambiar(String idioma) {
        locale = "en".equals(idioma) ? Locale.ENGLISH : Locale.forLanguageTag("es-PE");
        String vistaActual = FacesContext.getCurrentInstance().getViewRoot().getViewId();
        return vistaActual + "?faces-redirect=true&includeViewParams=true";
    }
}
