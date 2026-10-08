package pe.utp.ferreteria.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import java.math.BigDecimal;
import java.util.logging.Logger;

/**
 * Se ejecuta una vez al iniciar la aplicación. Lee los context-param de web.xml y los guarda como
 * ATRIBUTOS DE APLICACIÓN (applicationScope), para que las JSP los muestren con EL
 * (${applicationScope.nombreEmpresa}) y los Servlets los usen (tasa del IGV, serie del comprobante).
 * Se registra en web.xml (etiqueta listener).
 */
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppContextListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();

        contexto.setAttribute("nombreEmpresa", contexto.getInitParameter("empresa.nombre"));
        contexto.setAttribute("rucEmpresa", contexto.getInitParameter("empresa.ruc"));
        contexto.setAttribute("tasaIgv", new BigDecimal(contexto.getInitParameter("igv.tasa")));
        contexto.setAttribute("serieComprobante", contexto.getInitParameter("comprobante.serie"));

        LOG.info("Aplicación iniciada: " + contexto.getAttribute("nombreEmpresa"));
    }
}
