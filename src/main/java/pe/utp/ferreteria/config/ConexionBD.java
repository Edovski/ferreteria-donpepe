package pe.utp.ferreteria.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Patrón SINGLETON: una sola instancia que guarda la configuración de la conexión (leída de db.properties).
 *
 * Importante: el Singleton es el "configurador", NO una conexión compartida. Cada llamada a
 * getConexion() entrega una conexión NUEVA, porque en una aplicación web varios usuarios trabajan
 * a la vez. Quien pide la conexión la cierra (try-with-resources).
 *
 * Despliegue en GlassFish (consideraciones de despliegue): si db.properties trae db.jndi (por ejemplo,
 * jdbc/ferreteria), las conexiones salen del POOL DE CONEXIONES del servidor (un DataSource buscado por
 * JNDI), que reutiliza conexiones abiertas y es más rápido. Si no, se usa DriverManager como en los
 * laboratorios. Las capas superiores (DAO, Fachadas) no cambian en ningún caso.
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "db.properties";

    private static final Logger LOG = Logger.getLogger(ConexionBD.class.getName());

    private static ConexionBD instancia;

    private final String url;
    private final String usuario;
    private final String clave;
    private final String tipoBD;
    private final DataSource dataSource;   // null = DriverManager

    private ConexionBD() {
        Properties props = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIG)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró db.properties en src/main/resources. "
                        + "Copie db.properties.example como db.properties y ponga su clave de MySQL.");
            }
            props.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties.", e);
        }

        dataSource = buscarDataSource(props.getProperty("db.jndi"));
        url = dataSource != null ? null : obligatorio(props, "db.url");
        usuario = dataSource != null ? null : obligatorio(props, "db.usuario");
        clave = props.getProperty("db.clave", "");
        tipoBD = props.getProperty("db.tipo", "mysql").trim().toLowerCase();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver de MySQL (mysql-connector-j).", e);
        }
    }

    /** Devuelve la única instancia (la crea la primera vez). */
    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /** Devuelve una conexión NUEVA cada vez. Quien la pide la cierra (try-with-resources). */
    public Connection getConexion() throws SQLException {
        return dataSource != null ? dataSource.getConnection() : DriverManager.getConnection(url, usuario, clave);
    }

    /** true si las conexiones vienen del pool del servidor (JNDI). */
    public boolean isUsaPoolDelServidor() {
        return dataSource != null;
    }

    private static DataSource buscarDataSource(String nombreJndi) {
        if (nombreJndi == null || nombreJndi.isBlank()) {
            return null;
        }
        try {
            DataSource ds = (DataSource) new InitialContext().lookup(nombreJndi.trim());
            LOG.info("Conexiones desde el pool del servidor: " + nombreJndi);
            return ds;
        } catch (NamingException e) {
            LOG.warning("No se encontró el recurso JNDI " + nombreJndi + "; se usará DriverManager (db.url).");
            return null;
        }
    }

    /** Valor de db.tipo ("mysql" si no está definido). Lo usa DAOFactory. */
    public String getTipoBD() {
        return tipoBD;
    }

    private static String obligatorio(Properties props, String clave) {
        String valor = props.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la propiedad " + clave + " en db.properties.");
        }
        return valor.trim();
    }
}
