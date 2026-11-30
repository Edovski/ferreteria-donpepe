# Ferretería "Don Pepe" — Sistema Web de Inventario y Ventas con API REST

Proyecto del curso **Desarrollo Web Integrado** (UTP, sección 42877) — **Proyecto Final**.
Docente: Christiam Giovanni Calero Solano.

Integrantes: Ed Emanuel Álvarez Carrera · José Ricardo Céspedes Ramírez · Jubal Cruz Albino · Lizeth Crespín Díaz

## Qué hace

| Módulo | Tecnología de la vista | Funciones | Roles |
|---|---|---|---|
| Autenticación | Servlet + JSP | Login (SHA-256), sesión, menú según rol, cerrar sesión | Todos |
| Inicio | Servlet + JSP | Productos activos, stock bajo, ventas y monto del día | Todos |
| Usuarios | Servlet + JSP | Registrar, editar, activar/desactivar | Administrador |
| Productos | **JSF** | Lista con búsqueda AJAX y paginación, registrar, editar, dar de baja, alerta de stock mínimo | Administrador, Encargado (el Vendedor solo consulta) |
| Categorías | **JSF** | Registrar, editar, activar/desactivar | Administrador, Encargado |
| Proveedores | **JSF** | Registrar, editar, activar/desactivar (RUC único) | Administrador, Encargado |
| Entradas de mercadería | **JSF** | Armar la entrada por AJAX y registrarla en una transacción que **aumenta el stock** (RN04) | Administrador, Encargado |
| Ventas | Servlet + JSP | Carrito, IGV, confirmación transaccional que descuenta stock, boleta, listado | Administrador, Vendedor |
| **API REST** | JAX-RS + JSON | Consulta externa de productos, precios y stock (RN15); CRUD con clave | Sistemas externos |

Las 15 reglas de negocio del primer avance quedan implementadas.

## Tecnologías

JDK 21 · **Jakarta EE 10** (Servlet 6.0, JSP 3.1, EL 5.0, JSTL 3.0, **Faces 4.0**, **CDI 4.0**, **RESTful Web Services 3.1**,
**JSON Binding 3.0**) · **Eclipse GlassFish 7.1** · MySQL 8 (`mysql-connector-j` 26.7.0) · Maven · Bootstrap 5.3.8 ·
SweetAlert2 · Git/GitHub

**Patrones:** MVC, DAO, DTO, Façade, Factory Method (`DAOFactory`), Singleton (`ConexionBD`), Front Controller
(`FacesServlet` y un Servlet por módulo), Post/Redirect/Get, **Composite View** (plantilla Facelets),
**Inyección de dependencias** (CDI), **Observer** (`PhaseListener`), **Exception Mapper** y filtros de la API REST.

## Requisitos

| Programa | Versión |
|---|---|
| JDK | 21 |
| Apache Maven | 3.9 o superior (NetBeans y VS Code ya lo traen integrado) |
| MySQL Server + Workbench | 8.x |
| Eclipse GlassFish | 7.1.x (Full Platform) — https://glassfish.org/download |
| IDE | Apache NetBeans (recomendado con GlassFish) o VS Code |

## Cómo ejecutarlo

### 1. Crear la base de datos
Ejecutar completo `database/ferreteria_donpepe.sql` en MySQL Workbench (rayo ⚡) o en consola:
```
mysql -u root -p --default-character-set=utf8mb4 < database/ferreteria_donpepe.sql
```
> Ejecutarlo de nuevo **borra y recrea** la base: sirve para dejarla limpia antes de la demo.

### 2. Configurar la conexión
Copiar `src/main/resources/db.properties.example` como `db.properties` y poner la clave de MySQL
(`db.clave=...`). Ese archivo no se sube a GitHub.

### 3. Compilar
```
mvn clean package
```
Genera `target/ferreteria-donpepe.war`.

### 4. Desplegar en GlassFish 7.1
**Con NetBeans:** *Tools → Servers → Add Server → GlassFish Server* (elegir la carpeta `glassfish7`), luego en el
proyecto *Properties → Run → Server: GlassFish* y **Run**.

**Con la consola:**
```
glassfish7\bin\asadmin start-domain
glassfish7\bin\asadmin deploy --force=true target\ferreteria-donpepe.war
```
Abrir **http://localhost:8080/ferreteria-donpepe/** · Consola de administración: http://localhost:4848

### 5. (Opcional) Pool de conexiones del servidor (JNDI)
1. Copiar `mysql-connector-j-26.7.0.jar` a `glassfish7/glassfish/domains/domain1/lib/` y reiniciar el dominio.
2. Crear el pool y el recurso (cambiar usuario y clave):
```
asadmin create-jdbc-connection-pool --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource --restype javax.sql.DataSource --property "user=root:password=TU_CLAVE:serverName=localhost:portNumber=3306:databaseName=ferreteria_donpepe:useSSL=false:allowPublicKeyRetrieval=true:serverTimezone=America/Lima" FerreteriaPool
asadmin ping-connection-pool FerreteriaPool
asadmin create-jdbc-resource --connectionpoolid FerreteriaPool jdbc/ferreteria
```
3. Agregar `db.jndi=jdbc/ferreteria` en `db.properties`. Si el recurso no existe, la aplicación sigue usando `db.url`.

## Usuarios de prueba

| Usuario | Clave | Rol |
|---|---|---|
| admin | admin123 | Administrador |
| inventario | inv123 | Encargado de inventario |
| vendedor | vend123 | Vendedor |

## API REST (`/api/v1`)

| Método y ruta | Descripción | Clave | Respuestas |
|---|---|---|---|
| `GET /productos?q=&categoria=&estado=&stockBajo=` | Lista y filtra productos | No | 200 |
| `GET /productos/{id}` | Un producto | No | 200, 404 |
| `POST /productos` | Crea un producto | Sí | 201 + `Location`, 400, 409 |
| `PUT /productos/{id}` | Actualiza un producto | Sí | 200, 400, 404, 409 |
| `DELETE /productos/{id}` | Baja lógica | Sí | 204, 404 |
| `GET /categorias` · `/categorias/{id}` · `/categorias/{id}/productos` | Categorías y sus productos | No | 200, 404 |
| `GET /entradas?desde=&hasta=` · `/entradas/{id}` · `/entradas/proveedores` | Abastecimiento | Sí | 200, 404 |
| `GET /ventas?desde=&hasta=` · `/ventas/{id}` | Ventas (solo lectura) | Sí | 200, 404 |

La clave se envía en la cabecera `X-API-Key` (valor en `web.xml`, `api.clave`; por defecto `donpepe-2026`).
Ejemplos listos para probar en `docs/API_REST.md` (curl y Postman).

## Estructura del código

```
src/main/java/pe/utp/ferreteria/
├── config/      ConexionBD (Singleton + JNDI), AppContextListener, FachadaProducer (CDI)
├── dto/         Usuario, Rol, Categoria, Producto, Cliente, Venta, DetalleVenta, Carrito, ResumenInicio,
│                Proveedor, Entrada, DetalleEntrada
├── dao/         interfaces DAO        └── impl/  implementaciones JDBC
├── factory/     DAOFactory (Factory Method)
├── facade/      interfaces Façade     └── impl/  reglas de negocio y transacciones
├── controller/  Servlets (login, inicio, usuarios, ventas)
├── bean/        Managed Beans de JSF (CDI) y CicloVidaListener
├── api/         Recursos REST (JAX-RS), ApiKeyFilter, CorsFilter, ErrorApiMapper
├── filter/      CodificacionFilter (UTF-8), AutenticacionFilter (sesión y rol)
└── util/        PasswordUtil, Roles, ReglaNegocioException, ParametroUtil
src/main/resources/i18n/   mensajes.properties (es) · mensajes_en.properties (en)   ← JSF Resource Bundles
src/main/webapp/
├── inventario/  páginas JSF (.xhtml): productos, producto, categorias, proveedores, entradas, entrada-nueva, entrada
├── assets/      css · js (SweetAlert y validaciones) · img
└── WEB-INF/     web.xml · faces-config.xml · beans.xml · glassfish-web.xml
                 plantillas/ (Facelets: plantilla, menú, mensajes) · views/ (JSP con JSTL y EL)
```

Flujos de una petición:
- **JSP:** Navegador → Filtros → Servlet → Fachada → DAOFactory → DAO → MySQL → DTO → JSP
- **JSF:** Navegador → Filtros → FacesServlet → Managed Bean (`@Inject` Fachada) → … → Facelets
- **REST:** Cliente → ApiKeyFilter → Recurso JAX-RS (`@Inject` Fachada) → … → DTO → JSON (JSON-B)

## Documentación

- `docs/ESPECIFICACION_TECNICA.md` — diseño del código y checklist de pruebas (la sección 20 resume el proyecto final)
- `docs/API_REST.md` — guía de la API con ejemplos
- `docs/img/` — diagramas (ER, arquitectura, clases y secuencias) · `docs/uml/` — fuentes PlantUML de los diagramas de clases
