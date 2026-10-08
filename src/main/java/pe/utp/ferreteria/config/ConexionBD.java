package pe.utp.ferreteria.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Patrón SINGLETON: una sola instancia que guarda la configuración de la conexión (leída de db.properties).
 *
 * Importante: el Singleton es el "configurador", NO una conexión compartida. Cada llamada a
 * getConexion() entrega una conexión NUEVA, porque en una aplicación web varios usuarios trabajan
 * a la vez. Quien pide la conexión la cierra (try-with-resources).
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "db.properties";

    private static ConexionBD instancia;

    private final String url;
    private final String usuario;
    private final String clave;
    private final String tipoBD;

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

        url = obligatorio(props, "db.url");
        usuario = obligatorio(props, "db.usuario");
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
        return DriverManager.getConnection(url, usuario, clave);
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
