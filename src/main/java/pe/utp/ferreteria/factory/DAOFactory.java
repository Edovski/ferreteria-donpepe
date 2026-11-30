package pe.utp.ferreteria.factory;

import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.CategoriaDAO;
import pe.utp.ferreteria.dao.ClienteDAO;
import pe.utp.ferreteria.dao.EntradaDAO;
import pe.utp.ferreteria.dao.ProductoDAO;
import pe.utp.ferreteria.dao.ProveedorDAO;
import pe.utp.ferreteria.dao.UsuarioDAO;
import pe.utp.ferreteria.dao.VentaDAO;
import pe.utp.ferreteria.dao.impl.CategoriaDAOImpl;
import pe.utp.ferreteria.dao.impl.ClienteDAOImpl;
import pe.utp.ferreteria.dao.impl.EntradaDAOImpl;
import pe.utp.ferreteria.dao.impl.ProductoDAOImpl;
import pe.utp.ferreteria.dao.impl.ProveedorDAOImpl;
import pe.utp.ferreteria.dao.impl.UsuarioDAOImpl;
import pe.utp.ferreteria.dao.impl.VentaDAOImpl;

/**
 * Patrón FACTORY METHOD: es la ÚNICA clase que conoce las implementaciones de los DAO (dao.impl).
 * Las Fachadas le piden un DAO por su interfaz (por ejemplo, un ProductoDAO) y la fábrica decide cuál
 * crear según db.tipo (de db.properties).
 *
 * Si mañana el sistema pasa a PostgreSQL, solo se crea la nueva implementación y se agrega un
 * case "postgres" en cada método: las Fachadas, los Servlets y las JSP no cambian.
 *
 * Cada fase agrega aquí su método crearXxxDAO(), con esta forma:
 * <pre>
 * public static ProductoDAO crearProductoDAO() {
 *     return switch (TIPO_BD) {
 *         case "mysql" -> new ProductoDAOImpl();
 *         default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
 *     };
 * }
 * </pre>
 */
public final class DAOFactory {

    /** Tipo de base de datos configurado ("mysql"). */
    private static final String TIPO_BD = ConexionBD.getInstancia().getTipoBD();

    private DAOFactory() {
        // No se instancia: solo tiene métodos de fábrica estáticos.
    }

    /** Tipo de base de datos con el que trabaja la fábrica (útil para mostrarlo o probarlo). */
    public static String getTipoBD() {
        return TIPO_BD;
    }

    public static UsuarioDAO crearUsuarioDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new UsuarioDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }

    public static CategoriaDAO crearCategoriaDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new CategoriaDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }

    public static ProductoDAO crearProductoDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new ProductoDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }

    public static ClienteDAO crearClienteDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new ClienteDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }

    public static VentaDAO crearVentaDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new VentaDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }

    public static ProveedorDAO crearProveedorDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new ProveedorDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }

    public static EntradaDAO crearEntradaDAO() {
        return switch (TIPO_BD) {
            case "mysql" -> new EntradaDAOImpl();
            default -> throw new IllegalArgumentException("Base de datos no soportada: " + TIPO_BD);
        };
    }
}
