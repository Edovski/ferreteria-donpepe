package pe.utp.ferreteria.config;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import java.math.BigDecimal;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.logging.Level;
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

    /**
     * Al detener o redesplegar la aplicación: libera el driver de MySQL y su hilo de limpieza,
     * para que Tomcat no avise de fugas de memoria.
     */
    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        ClassLoader cargadorApp = Thread.currentThread().getContextClassLoader();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == cargadorApp) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    LOG.log(Level.WARNING, "No se pudo liberar el driver " + driver, e);
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }
}
