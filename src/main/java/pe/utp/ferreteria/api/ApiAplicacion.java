package pe.utp.ferreteria.api;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activa la API REST (Jakarta RESTful Web Services / JAX-RS) bajo la ruta /api/v1.
 * GlassFish descubre solos los recursos (@Path) y los proveedores (@Provider) del paquete.
 *
 * Convenciones (RESTful APIs Conventions & Best Practices):
 * - Versión en la URL (v1): un cambio incompatible futuro sería /api/v2 sin romper a los clientes.
 * - Recursos con sustantivos en plural (/productos, /categorias) y el verbo lo da el método HTTP:
 *   GET consulta, POST crea, PUT reemplaza, DELETE elimina (aquí: baja lógica).
 * - Respuestas en JSON y códigos HTTP con significado: 200, 201 + Location, 204, 400, 401, 404, 409, 500.
 */
@ApplicationPath("api/v1")
public class ApiAplicacion extends Application {
}
