# Especificación técnica del código — Avance del Proyecto Final 2

**Proyecto:** Sistema Web de Gestión de Inventario y Control de Ventas — Ferretería "Don Pepe"
**Curso:** Desarrollo Web Integrado — Sección 42877 (UTP) · Docente: Christiam Giovanni Calero Solano
**Equipo:** Ed Emanuel Álvarez Carrera · José Ricardo Céspedes Ramírez · Jubal Cruz Albino · Lizeth Crespín Díaz

> Este documento es la **fuente única de verdad** del código. Todo lo que se programe
> debe respetar los nombres de paquetes, clases, métodos, URLs y tablas que aquí aparecen. El documento técnico
> (Word) y la presentación (PowerPoint) describen exactamente esto; si algo cambia en el código, se actualiza
> aquí primero.

---

## Índice

1. Alcance del Avance 2
2. Requisitos técnicos (exigidos por el docente)
3. Arquitectura
4. Patrones de diseño y dónde se aplican
5. Estructura de carpetas y paquetes
6. Base de datos (resumen)
7. Configuración: `pom.xml`, `web.xml`, `db.properties`
8. Capa `config`
9. Capa `dto`
10. Capa `dao` (interfaces e implementaciones JDBC)
11. Capa `facade`
12. Capa `controller` (Servlets) y mapa de URLs
13. Filtros y control de acceso por rol
14. Vistas JSP (JSTL + EL)
15. Reglas de negocio → dónde se validan
16. Temas de la Unidad 2 → dónde aparecen en el código
17. Pruebas manuales (checklist para la demo)
18. Lo que queda para el Avance 3

---

## 1. Alcance del Avance 2

Se implementan tres módulos funcionales sobre una arquitectura MVC por capas:

| Módulo | Qué hace | Roles con acceso |
|---|---|---|
| **Autenticación** | Login con usuario y contraseña (SHA-256), sesión, menú según rol, cierre de sesión | Todos |
| **Inventario** | CRUD de categorías; CRUD de productos (registrar, listar, buscar por código o nombre, editar, dar de baja); alerta de stock mínimo | Administrador, Encargado de inventario (el Vendedor solo consulta productos) |
| **Ventas** | Buscar productos, carrito en sesión, cálculo de subtotal/IGV/total, confirmación **transaccional** que descuenta stock, comprobante, listado de ventas | Administrador, Vendedor |
| **Inicio (panel)** | Resumen: productos activos, productos con stock bajo, ventas y monto del día | Todos |

**Fuera de este avance** (ver sección 18): proveedores y entradas de mercadería (RN04), gestión de usuarios,
API REST (RN15), reportes y despliegue en GlassFish. Las tablas de proveedores y entradas **ya existen** en la BD.

---

## 2. Requisitos técnicos (exigidos por el docente)

| Requisito | Cómo lo cumplimos |
|---|---|
| JDK 21 | `maven.compiler.release = 21` |
| Jakarta EE 10 | Servlet 6.0, Pages (JSP) 3.1, Expression Language 5.0, Standard Tag Library (JSTL) 3.0 — todas especificaciones de Jakarta EE 10. **Siempre `import jakarta.*`, nunca `javax.*`**. |
| Servidor distinto a Tomcat | **Eclipse GlassFish 7.1** (sustentación en el documento técnico). Para este avance se permite Tomcat → usamos **Apache Tomcat 10.1** (implementa exactamente Servlet 6.0 / JSP 3.1 / EL 5.0 = Jakarta EE 10). |
| MySQL 8 | Script `database/ferreteria_donpepe.sql` (probado en MySQL 8.0). Driver `com.mysql:mysql-connector-j:8.4.0`. |
| Git + GitHub | Repositorio del equipo, flujo de ramas en `docs/PLAN_DE_TRABAJO.md`. |
| Demo en NetBeans + Tomcat | El proyecto es **Maven**: se programa en VS Code y se abre igual en NetBeans (Archivo → Abrir proyecto) para la exposición. |

> **Tomcat no trae JSTL.** Por eso el `pom.xml` incluye la API e implementación de JSTL 3.0 con scope `compile`.

---

## 3. Arquitectura

Arquitectura **en capas** con patrón **MVC** (Modelo 2: Servlet = controlador, JSP = vista):

```
 Navegador (HTML + Bootstrap)
        │  HTTP GET/POST
        ▼
 ┌──────────────────────────────────────────────────────────────┐
 │ FILTROS  CodificacionFilter → AutenticacionFilter (sesión/rol)│
 ├──────────────────────────────────────────────────────────────┤
 │ CONTROLADOR (Servlets)   LoginServlet, ProductoServlet, ...   │  ← lee parámetros, guarda atributos,
 │                                                              │    hace forward a JSP o redirect
 ├──────────────────────────────────────────────────────────────┤
 │ FACHADA (Façade)   AutenticacionFacade, InventarioFacade,     │  ← reglas de negocio + transacciones
 │                    VentaFacade                                │
 ├──────────────────────────────────────────────────────────────┤
 │ ACCESO A DATOS (DAO)  interfaces + implementaciones JDBC      │  ← SQL con PreparedStatement
 ├──────────────────────────────────────────────────────────────┤
 │ ConexionBD (Singleton)  →  MySQL 8 (ferreteria_donpepe)       │
 └──────────────────────────────────────────────────────────────┘
        ▲                                   │
        │  VISTA: JSP en /WEB-INF/views con │  Los datos viajan entre capas como DTO
        └─ JSTL + EL (sin scriptlets) ◄─────┘  (ProductoDTO, VentaDTO, ...)
```

**Reglas de dependencia (obligatorias):**

- Un Servlet **solo** llama a una Fachada. Nunca a un DAO ni a JDBC.
- Una Fachada llama a uno o varios DAO. No conoce `HttpServletRequest` (no importa nada de `jakarta.servlet`).
- Un DAO solo hace SQL. No contiene reglas de negocio.
- Las JSP solo muestran datos con JSTL/EL. **Cero scriptlets** (`<% %>` prohibido).
- Las JSP viven en `/WEB-INF/views/` → el navegador no puede abrirlas directamente: siempre pasan por un Servlet (MVC estricto).

---

## 4. Patrones de diseño y dónde se aplican

| Patrón | Problema que resuelve | Dónde está en el código |
|---|---|---|
| **MVC** | Separar presentación, control y datos | `controller/*Servlet` (C), `WEB-INF/views/**/*.jsp` (V), `dto` + `facade` + `dao` (M) |
| **DAO** (Data Access Object) | Aislar el SQL del resto del sistema | Interfaces `dao/*DAO` + implementaciones `dao/impl/*DAOImpl` (JDBC) |
| **DTO** (Data Transfer Object) | Transportar datos entre capas en un solo objeto | `dto/*DTO` (POJO con getters/setters, sin lógica de BD) |
| **Façade** (Fachada) | Ofrecer una interfaz simple a un subsistema complejo (varios DAO + reglas + transacción) | `facade/AutenticacionFacade`, `facade/InventarioFacade`, `facade/VentaFacade` |
| **Singleton** (apoyo) | Una sola instancia que centraliza la configuración de conexión | `config/ConexionBD` |
| **Front Controller por módulo** (apoyo) | Un Servlet por módulo que despacha según el parámetro `accion` | `ProductoServlet?accion=listar|nuevo|editar|guardar|baja`, etc. |
| **PRG — Post/Redirect/Get** (apoyo) | Evitar reenvío de formularios al refrescar | Todo POST exitoso termina en `response.sendRedirect(...)` con mensaje flash en sesión |

**Pattern Driven Development:** cada funcionalidad se construye partiendo del patrón: (1) se define el DTO,
(2) la interfaz DAO, (3) su implementación JDBC, (4) el método de la Fachada con las reglas de negocio,
(5) el Servlet, (6) la JSP. Este es el orden de trabajo en cada fase del plan.

---

## 5. Estructura de carpetas y paquetes

Paquete base: **`pe.utp.ferreteria`** · `artifactId`: **`ferreteria-donpepe`** · contexto web: **`/ferreteria-donpepe`**

```
ferreteria-donpepe/
├── README.md
├── pom.xml
├── .gitignore
├── database/
│   └── ferreteria_donpepe.sql
├── docs/
│   ├── ESPECIFICACION_TECNICA.md   (este archivo)
│   ├── PLAN_DE_TRABAJO.md
│   └── img/ (diagramas)
└── src/main/
    ├── java/pe/utp/ferreteria/
    │   ├── config/
    │   │   ├── ConexionBD.java
    │   │   └── AppContextListener.java
    │   ├── dto/
    │   │   ├── UsuarioDTO.java
    │   │   ├── CategoriaDTO.java
    │   │   ├── ProductoDTO.java
    │   │   ├── ClienteDTO.java
    │   │   ├── DetalleVentaDTO.java
    │   │   ├── VentaDTO.java
    │   │   ├── CarritoDTO.java
    │   │   └── ResumenInicioDTO.java
    │   ├── dao/
    │   │   ├── UsuarioDAO.java
    │   │   ├── CategoriaDAO.java
    │   │   ├── ProductoDAO.java
    │   │   ├── ClienteDAO.java
    │   │   ├── VentaDAO.java
    │   │   └── impl/
    │   │       ├── UsuarioDAOImpl.java
    │   │       ├── CategoriaDAOImpl.java
    │   │       ├── ProductoDAOImpl.java
    │   │       ├── ClienteDAOImpl.java
    │   │       └── VentaDAOImpl.java
    │   ├── facade/
    │   │   ├── AutenticacionFacade.java
    │   │   ├── InventarioFacade.java
    │   │   └── VentaFacade.java
    │   ├── controller/
    │   │   ├── LoginServlet.java
    │   │   ├── LogoutServlet.java
    │   │   ├── InicioServlet.java
    │   │   ├── CategoriaServlet.java
    │   │   ├── ProductoServlet.java
    │   │   └── VentaServlet.java
    │   ├── filter/
    │   │   ├── CodificacionFilter.java
    │   │   └── AutenticacionFilter.java
    │   └── util/
    │       ├── PasswordUtil.java
    │       ├── Roles.java
    │       ├── ReglaNegocioException.java
    │       └── ParametroUtil.java
    ├── resources/
    │   ├── db.properties.example    (se sube a GitHub)
    │   └── db.properties            (NO se sube: cada integrante pone su clave)
    └── webapp/
        ├── index.jsp                (redirige a /inicio)
        ├── assets/css/estilos.css
        └── WEB-INF/
            ├── web.xml
            └── views/
                ├── comun/  encabezado.jspf · menu.jspf · mensajes.jspf · pie.jspf
                ├── login.jsp
                ├── inicio.jsp
                ├── categoria/  listar.jsp · formulario.jsp
                ├── producto/   listar.jsp · formulario.jsp
                ├── venta/      nueva.jsp · listar.jsp · comprobante.jsp
                └── error/      403.jsp · 404.jsp · 500.jsp
```

---

## 6. Base de datos (resumen)

Base `ferreteria_donpepe` (MySQL 8, InnoDB, utf8mb4). El script completo está en `database/ferreteria_donpepe.sql`
y **no se modifica sin avisar al equipo** (los DAO dependen de estos nombres).

| Tabla | Uso en Avance 2 | Columnas clave |
|---|---|---|
| `rol` | Sí | `id_rol`, `nombre` (ADMINISTRADOR, ENCARGADO_INVENTARIO, VENDEDOR) |
| `usuario` | Sí (login) | `id_usuario`, `username` (único), `password_hash` (SHA-256 hex, 64 caracteres), `id_rol`, `estado` (ACTIVO/INACTIVO) |
| `categoria` | Sí (CRUD) | `id_categoria`, `nombre` (único), `descripcion`, `estado` (ACTIVO/INACTIVO) |
| `producto` | Sí (CRUD) | `id_producto`, `codigo` (único), `nombre`, `id_categoria`, `marca`, `unidad_medida`, `precio_compra`, `precio_venta`, `stock`, `stock_minimo`, `estado` (ACTIVO/BAJA), `fecha_registro` |
| `cliente` | Sí (seleccionar en la venta) | `id_cliente`, `tipo_documento` (DNI/RUC/OTRO), `numero_documento` (único), `nombre`. El id 1 es **CLIENTES VARIOS**. |
| `venta` | Sí | `id_venta`, `numero_comprobante` (único, `B001-00000002`…), `id_cliente`, `id_usuario`, `fecha`, `subtotal`, `igv`, `total`, `estado` (CONFIRMADA/ANULADA) |
| `detalle_venta` | Sí | `id_detalle_venta`, `id_venta`, `id_producto`, `cantidad`, `precio_unitario`, `subtotal` |
| `proveedor`, `entrada`, `detalle_entrada` | Avance 3 | Ya creadas para el módulo de entradas de mercadería |
| Vista `v_productos_stock_bajo` | Opcional | Productos activos con `stock <= stock_minimo` |

Restricciones en BD que respaldan las reglas: `UNIQUE(codigo)` (RN01), `CHECK (stock >= 0)` (RN03),
`CHECK (precio_compra > 0)` y `CHECK (precio_venta > 0)` (RN11), `CHECK (cantidad > 0)` (RN12).
**Igual se validan en Java** (Fachada) para mostrar mensajes claros; la BD es la última barrera.

**Usuarios de prueba:** `admin / admin123` (Administrador) · `inventario / inv123` (Encargado) · `vendedor / vend123` (Vendedor).

**IGV:** los precios de venta **incluyen IGV** (como en una boleta). Para cada venta:
`total = Σ (cantidad × precio_unitario)` · `subtotal = total ÷ 1.18` (redondeo HALF_UP a 2 decimales) · `igv = total − subtotal`.
Ejemplo: total 69.40 → subtotal 58.81 → IGV 10.59. La tasa (0.18) se lee de `web.xml`, no va escrita en el código.

---

## 7. Configuración

### 7.1 `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>pe.utp</groupId>
    <artifactId>ferreteria-donpepe</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>war</packaging>
    <name>Ferreteria Don Pepe - Inventario y Ventas</name>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <failOnMissingWebXml>false</failOnMissingWebXml>
    </properties>

    <dependencies>
        <!-- Jakarta EE 10: las provee el servidor (Tomcat 10.1 / GlassFish 7) -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>6.0.0</version>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>jakarta.servlet.jsp</groupId>
            <artifactId>jakarta.servlet.jsp-api</artifactId>
            <version>3.1.1</version>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>jakarta.el</groupId>
            <artifactId>jakarta.el-api</artifactId>
            <version>5.0.1</version>
            <scope>provided</scope>
        </dependency>

        <!-- JSTL 3.0 (Jakarta EE 10). Tomcat NO la trae, por eso va en compile -->
        <dependency>
            <groupId>jakarta.servlet.jsp.jstl</groupId>
            <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
            <version>3.0.0</version>
        </dependency>
        <dependency>
            <groupId>org.glassfish.web</groupId>
            <artifactId>jakarta.servlet.jsp.jstl</artifactId>
            <version>3.0.1</version>
        </dependency>

        <!-- Driver MySQL 8 -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.4.0</version>
        </dependency>
    </dependencies>

    <build>
        <finalName>ferreteria-donpepe</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

> Si alguna versión no se descarga, se debe usar la versión estable más cercana de la **misma línea**
> (Servlet 6.0.x, JSP 3.1.x, EL 5.0.x, JSTL 3.0.x, Connector/J 8.x o 9.x) y anotarlo en el README.

### 7.2 `src/main/webapp/WEB-INF/web.xml` (Jakarta EE 10 → `web-app_6_0.xsd`)

Debe contener:

- `display-name`: Ferretería Don Pepe
- **Parámetros de contexto** (Servlet Parameters a nivel aplicación):
  - `empresa.nombre` = `Ferretería "Don Pepe"`
  - `empresa.ruc` = `20123456789`
  - `igv.tasa` = `0.18`
  - `comprobante.serie` = `B001`
- **Filtros declarados aquí (no con anotación) para garantizar el orden**:
  1. `CodificacionFilter` → `/*`
  2. `AutenticacionFilter` → `/*`
- `listener`: `pe.utp.ferreteria.config.AppContextListener` (o con `@WebListener`, cualquiera de los dos)
- `session-config` → `session-timeout` = 30 minutos
- `welcome-file-list` → `index.jsp`
- `error-page`: 403 → `/WEB-INF/views/error/403.jsp`, 404 → `/WEB-INF/views/error/404.jsp`, 500 → `/WEB-INF/views/error/500.jsp`

Los Servlets se registran con `@WebServlet` (anotación).

### 7.3 `src/main/resources/db.properties`

```properties
db.url=jdbc:mysql://localhost:3306/ferreteria_donpepe?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima&characterEncoding=UTF-8
db.usuario=root
db.clave=CAMBIAR_POR_TU_CLAVE
```

Se sube a GitHub **solo** `db.properties.example` (con `CAMBIAR_POR_TU_CLAVE`). `db.properties` va en `.gitignore`.

---

## 8. Capa `config`

### `ConexionBD` (Singleton)

```java
public final class ConexionBD {
    private static ConexionBD instancia;          // única instancia
    private final String url, usuario, clave;

    private ConexionBD() { /* lee db.properties del classpath; Class.forName("com.mysql.cj.jdbc.Driver") */ }

    public static synchronized ConexionBD getInstancia() { ... }

    /** Devuelve una conexión NUEVA cada vez. Quien la pide la cierra (try-with-resources). */
    public Connection getConexion() throws SQLException { return DriverManager.getConnection(url, usuario, clave); }
}
```

- **Importante:** el Singleton es el *configurador*, no una conexión compartida. En una aplicación web varios
  usuarios entran a la vez; compartir un solo `Connection` causaría errores. Cada operación abre y cierra la suya.
- Si `db.properties` no existe, lanzar `IllegalStateException` con mensaje en español: "No se encontró db.properties…".

### `AppContextListener` (`ServletContextListener`)

En `contextInitialized`: lee los `context-param` de `web.xml` y los guarda como **atributos de aplicación**:

| Atributo (applicationScope) | Tipo | Origen |
|---|---|---|
| `nombreEmpresa` | String | `empresa.nombre` |
| `rucEmpresa` | String | `empresa.ruc` |
| `tasaIgv` | BigDecimal | `igv.tasa` |
| `serieComprobante` | String | `comprobante.serie` |

Así las JSP muestran `${applicationScope.nombreEmpresa}` y `VentaServlet` obtiene la tasa del IGV.

---

## 9. Capa `dto`

POJOs con constructor vacío, getters y setters (para que EL los lea como `${producto.nombre}`). Dinero siempre en
`BigDecimal`, fechas en `LocalDateTime`. Implementan `Serializable` (los que van en sesión).

| DTO | Atributos | Métodos extra |
|---|---|---|
| `UsuarioDTO` | `idUsuario` int, `nombres`, `apellidos`, `username`, `idRol` int, `nombreRol`, `estado` | `getNombreCompleto()`, `isAdministrador()`, `isEncargadoInventario()`, `isVendedor()` (para usar en EL: `${sessionScope.usuarioLogueado.vendedor}`) |
| `CategoriaDTO` | `idCategoria`, `nombre`, `descripcion`, `estado` | `isActiva()` |
| `ProductoDTO` | `idProducto`, `codigo`, `nombre`, `idCategoria`, `nombreCategoria`, `marca`, `unidadMedida`, `precioCompra`, `precioVenta`, `stock` int, `stockMinimo` int, `estado`, `fechaRegistro` | `isStockBajo()` → `stock <= stockMinimo`; `isActivo()` |
| `ClienteDTO` | `idCliente`, `tipoDocumento`, `numeroDocumento`, `nombre`, `telefono` | — |
| `DetalleVentaDTO` | `idDetalleVenta`, `idVenta`, `idProducto`, `codigoProducto`, `nombreProducto`, `cantidad` int, `precioUnitario`, `subtotal` | `recalcularSubtotal()` → `precioUnitario × cantidad` |
| `VentaDTO` | `idVenta`, `numeroComprobante`, `idCliente`, `nombreCliente`, `documentoCliente`, `idUsuario`, `nombreVendedor`, `fecha`, `subtotal`, `igv`, `total`, `estado`, `List<DetalleVentaDTO> detalles` | — |
| `CarritoDTO` (en sesión) | `List<DetalleVentaDTO> items`, `subtotal`, `igv`, `total` | `isVacio()`, `getCantidadItems()`, `buscarItem(int idProducto)` |
| `ResumenInicioDTO` | `productosActivos` int, `productosStockBajo` int, `ventasHoy` int, `montoVentasHoy` BigDecimal, `List<ProductoDTO> listaStockBajo` | — |

**Nunca** poner la contraseña ni el hash en `UsuarioDTO` (se guarda en sesión).

---

## 10. Capa `dao`

Todas las implementaciones:

- Usan `ConexionBD.getInstancia().getConexion()` y **try-with-resources** (`Connection`, `PreparedStatement`, `ResultSet`).
- Usan **solo `PreparedStatement`** con `?` (nunca concatenar texto del usuario → evita inyección SQL).
- Tienen un método privado `mapear(ResultSet rs)` que convierte la fila en DTO.
- Lanzan `SQLException` hacia arriba (la Fachada decide qué hacer).
- Los métodos que reciben `Connection cn` **no** abren ni cierran la conexión: participan en la transacción de la Fachada.

### `UsuarioDAO`
```java
Optional<UsuarioDTO> buscarPorCredenciales(String username, String passwordHash) throws SQLException;
```
SQL: `SELECT u.*, r.nombre AS nombre_rol FROM usuario u JOIN rol r ON r.id_rol = u.id_rol
WHERE u.username = ? AND u.password_hash = ? AND u.estado = 'ACTIVO'`

### `CategoriaDAO`
```java
List<CategoriaDTO> listar() throws SQLException;                  // todas, ordenadas por nombre
List<CategoriaDTO> listarActivas() throws SQLException;           // para el <select> del producto
Optional<CategoriaDTO> buscarPorId(int id) throws SQLException;
boolean existeNombre(String nombre, Integer excluirId) throws SQLException; // excluirId = null al registrar
int insertar(CategoriaDTO c) throws SQLException;                 // devuelve id generado
boolean actualizar(CategoriaDTO c) throws SQLException;
boolean cambiarEstado(int id, String estado) throws SQLException; // ACTIVO / INACTIVO
```

### `ProductoDAO`
```java
List<ProductoDTO> listar(String filtro, boolean soloActivos) throws SQLException;
    // filtro null/vacío = todos; si no: WHERE (p.codigo LIKE ? OR p.nombre LIKE ?) con '%filtro%'
    // JOIN categoria para traer nombre_categoria; ORDER BY p.nombre
Optional<ProductoDTO> buscarPorId(int id) throws SQLException;
Optional<ProductoDTO> buscarPorCodigo(String codigo) throws SQLException;
boolean existeCodigo(String codigo, Integer excluirId) throws SQLException;     // RN01
int insertar(ProductoDTO p) throws SQLException;
boolean actualizar(ProductoDTO p) throws SQLException;   // NO cambia el estado
boolean darDeBaja(int id) throws SQLException;           // UPDATE ... SET estado = 'BAJA'  (baja lógica, nunca DELETE)
List<ProductoDTO> listarStockBajo() throws SQLException; // activos con stock <= stock_minimo
int contarActivos() throws SQLException;

// Transaccional (recibe la conexión de la Fachada):
boolean descontarStock(Connection cn, int idProducto, int cantidad) throws SQLException;
```
`descontarStock` usa una sola sentencia que **valida y descuenta a la vez** (segura si dos vendedores venden al mismo tiempo):
```sql
UPDATE producto SET stock = stock - ?
WHERE id_producto = ? AND estado = 'ACTIVO' AND stock >= ?
```
Devuelve `true` si `executeUpdate() == 1`. Si devuelve `false` → no había stock suficiente (RN06).

### `ClienteDAO`
```java
List<ClienteDTO> listar() throws SQLException;          // ORDER BY id_cliente (CLIENTES VARIOS primero)
Optional<ClienteDTO> buscarPorId(int id) throws SQLException;
```

### `VentaDAO`
```java
int insertar(Connection cn, VentaDTO v) throws SQLException;                       // numero_comprobante NULL; devuelve id generado
void asignarComprobante(Connection cn, int idVenta, String numero) throws SQLException;
void insertarDetalle(Connection cn, int idVenta, DetalleVentaDTO d) throws SQLException;
List<VentaDTO> listar(LocalDate desde, LocalDate hasta) throws SQLException;       // sin detalles; JOIN cliente y usuario; ORDER BY fecha DESC
Optional<VentaDTO> buscarPorIdConDetalle(int idVenta) throws SQLException;        // cabecera + lista de detalles (JOIN producto)
int contarVentasDelDia() throws SQLException;                                     // DATE(fecha) = CURDATE() AND estado='CONFIRMADA'
BigDecimal montoVentasDelDia() throws SQLException;                               // COALESCE(SUM(total),0)
```
Para `listar`: `WHERE DATE(v.fecha) BETWEEN ? AND ?`.

---

## 11. Capa `facade`

Las Fachadas son la **única puerta** de los Servlets hacia el modelo. Validan reglas de negocio y lanzan
`ReglaNegocioException` (con código RN y mensaje en español) cuando algo no se cumple. Convierten `SQLException`
en `RuntimeException` con mensaje "Error al acceder a la base de datos" (y registran el detalle con `java.util.logging`).

### `ReglaNegocioException`
```java
public class ReglaNegocioException extends Exception {
    private final String codigo;   // "RN06"
    public ReglaNegocioException(String codigo, String mensaje) { super(mensaje); this.codigo = codigo; }
    public String getCodigo() { return codigo; }
}
```

### `AutenticacionFacade`
```java
UsuarioDTO iniciarSesion(String username, String password) throws ReglaNegocioException;
```
- Campos vacíos → `ReglaNegocioException("AUT", "Ingrese usuario y contraseña.")`
- Calcula `PasswordUtil.sha256(password)` y llama a `UsuarioDAO.buscarPorCredenciales`.
- Si no existe → `ReglaNegocioException("AUT", "Usuario o contraseña incorrectos.")` (mismo mensaje para ambos casos, por seguridad).

### `InventarioFacade`
```java
// Categorías
List<CategoriaDTO> listarCategorias();
List<CategoriaDTO> listarCategoriasActivas();
CategoriaDTO obtenerCategoria(int id) throws ReglaNegocioException;
void guardarCategoria(CategoriaDTO c) throws ReglaNegocioException;  // id 0 = registrar, si no = actualizar
void cambiarEstadoCategoria(int id, String estado) throws ReglaNegocioException;

// Productos
List<ProductoDTO> listarProductos(String filtro);                   // todos (incluye BAJA, para el administrador)
ProductoDTO obtenerProducto(int id) throws ReglaNegocioException;
void guardarProducto(ProductoDTO p) throws ReglaNegocioException;   // id 0 = registrar, si no = actualizar
void darDeBajaProducto(int id) throws ReglaNegocioException;

// Panel de inicio (usa ProductoDAO y VentaDAO: la fachada unifica dos subsistemas)
ResumenInicioDTO obtenerResumenInicio();
```
Validaciones de `guardarProducto` (en este orden, cada una con su código):

| Código | Validación | Mensaje |
|---|---|---|
| RN02 | código, nombre, categoría, precio de compra, precio de venta y stock no vacíos | "Complete todos los campos obligatorios." |
| RN01 | `existeCodigo(codigo, idActual)` | "Ya existe un producto con el código X." |
| RN11 | precio de compra > 0 y precio de venta > 0 | "Los precios deben ser mayores que cero." |
| RN03 | stock ≥ 0 y stock mínimo ≥ 0 | "El stock no puede ser negativo." |
| — | categoría existe y está ACTIVA | "Seleccione una categoría válida." |
| (aviso) | precio de venta < precio de compra | No bloquea: el Servlet muestra advertencia "El precio de venta es menor que el de compra." |

Categoría: nombre obligatorio y único (`existeNombre`) → "Ya existe una categoría con ese nombre."

### `VentaFacade`
Constructor: `VentaFacade(BigDecimal tasaIgv, String serieComprobante)` (los valores vienen del `web.xml`).
```java
List<ProductoDTO> buscarProductosParaVenta(String filtro);       // solo ACTIVO y stock > 0 (RN10)
List<ClienteDTO> listarClientes();
void agregarAlCarrito(CarritoDTO carrito, int idProducto, int cantidad) throws ReglaNegocioException;
void quitarDelCarrito(CarritoDTO carrito, int idProducto);
void calcularTotales(CarritoDTO carrito);                         // RN07
VentaDTO confirmarVenta(CarritoDTO carrito, int idCliente, UsuarioDTO vendedor) throws ReglaNegocioException;
List<VentaDTO> listarVentas(LocalDate desde, LocalDate hasta);
VentaDTO obtenerVenta(int idVenta) throws ReglaNegocioException;
```

`agregarAlCarrito`:
1. `cantidad <= 0` → RN12 "La cantidad debe ser mayor que cero."
2. Producto no existe o estado BAJA → RN10 "El producto no está disponible para la venta."
3. Si ya está en el carrito, se **suma** la cantidad. Si `cantidadTotal > stock` → RN06 "Stock insuficiente: solo hay N unidades de X."
4. Guarda `precioUnitario = precioVenta` del momento, recalcula subtotal del ítem y llama a `calcularTotales`.

`calcularTotales` (RN07): `total = Σ subtotales`; `subtotal = total.divide(BigDecimal.ONE.add(tasaIgv), 2, RoundingMode.HALF_UP)` (indicar la escala evita la `ArithmeticException` de divisiones infinitas); `igv = total.subtract(subtotal)`.

`confirmarVenta` — **transacción JDBC** (RN05, RN06, RN08, RN13, RN14):
```
1. Si carrito vacío → RN13 "La venta debe tener al menos un producto."
2. calcularTotales(carrito)
3. cn = ConexionBD.getInstancia().getConexion();  cn.setAutoCommit(false);
4. idVenta = ventaDAO.insertar(cn, venta)                    // cabecera
5. numero = serie + "-" + String.format("%08d", idVenta)     // B001-00000002
   ventaDAO.asignarComprobante(cn, idVenta, numero)
6. por cada ítem:
     si !productoDAO.descontarStock(cn, idProducto, cantidad) → lanzar RN06 (provoca rollback)
     ventaDAO.insertarDetalle(cn, idVenta, item)
7. cn.commit()
   catch (cualquier error) → cn.rollback()  // RN14: el stock solo baja si TODO salió bien
   finally → cn.setAutoCommit(true); cn.close()
8. Devuelve la venta registrada (con id y número). El Servlet vacía el carrito.
```

> Nota: si una venta falla después del paso 4, el `rollback` deshace todo, pero MySQL no reutiliza ese
> `AUTO_INCREMENT`; el siguiente comprobante puede saltar un número. Es el comportamiento normal de InnoDB.

---

## 12. Capa `controller` (Servlets) y mapa de URLs

Convención: **un Servlet por módulo**, que despacha según el parámetro `accion`. GET muestra pantallas;
POST cambia datos y siempre termina en **redirect** (PRG) con un mensaje flash en sesión.

Mensajes flash (atributos de sesión que la JSP muestra una vez y borra con `<c:remove>`):
`mensajeExito`, `mensajeError`, `mensajeAviso`.
Errores de validación de formulario: atributo de **request** `error` + se reenvía (forward) el formulario con los datos escritos.

Clase de apoyo `ParametroUtil`: `texto(req, nombre)` (trim, null si vacío), `entero(req, nombre, porDefecto)`,
`decimal(req, nombre)` (BigDecimal o null), `fecha(req, nombre, porDefecto)`.

| URL | Método | `accion` | Qué hace | Vista / destino | Roles |
|---|---|---|---|---|---|
| `/login` | GET | — | Muestra login (si ya hay sesión → redirect `/inicio`) | `login.jsp` | Público |
| `/login` | POST | — | `username`, `password` → `AutenticacionFacade` → guarda `usuarioLogueado` en sesión | redirect `/inicio` o forward `login.jsp` con `error` | Público |
| `/logout` | GET | — | `session.invalidate()` | redirect `/login?salida=1` | Todos |
| `/inicio` | GET | — | `resumen` = `obtenerResumenInicio()` | `inicio.jsp` | Todos |
| `/categorias` | GET | `listar` (def.) | `categorias` en request | `categoria/listar.jsp` | Admin, Encargado |
| `/categorias` | GET | `nuevo` / `editar&id=` | `categoria` en request | `categoria/formulario.jsp` | Admin, Encargado |
| `/categorias` | POST | `guardar` | registra o actualiza | redirect `/categorias` | Admin, Encargado |
| `/categorias` | POST | `cambiarEstado&id=&estado=` | activa/desactiva | redirect `/categorias` | Admin, Encargado |
| `/productos` | GET | `listar` (def.) `&q=` | `productos`, `q` en request | `producto/listar.jsp` | Todos (Vendedor solo lectura) |
| `/productos` | GET | `nuevo` / `editar&id=` | `producto`, `categorias` en request | `producto/formulario.jsp` | Admin, Encargado |
| `/productos` | POST | `guardar` | registra o actualiza | redirect `/productos` | Admin, Encargado |
| `/productos` | POST | `baja&id=` | baja lógica | redirect `/productos` | Admin, Encargado |
| `/ventas` | GET | `nueva` (def.) `&q=` | `resultados` (búsqueda), `clientes`, carrito en sesión | `venta/nueva.jsp` | Admin, Vendedor |
| `/ventas` | POST | `agregar` (`idProducto`, `cantidad`) | agrega al carrito | redirect `/ventas?q=...` | Admin, Vendedor |
| `/ventas` | POST | `quitar` (`idProducto`) | quita del carrito | redirect `/ventas` | Admin, Vendedor |
| `/ventas` | POST | `cancelar` | vacía el carrito | redirect `/ventas` | Admin, Vendedor |
| `/ventas` | POST | `confirmar` (`idCliente`) | `confirmarVenta(...)` | redirect `/ventas?accion=comprobante&id=N` | Admin, Vendedor |
| `/ventas` | GET | `listar` (`desde`, `hasta`; por defecto hoy) | `ventas` en request | `venta/listar.jsp` | Admin, Vendedor |
| `/ventas` | GET | `comprobante&id=` | `venta` (con detalles) | `venta/comprobante.jsp` | Admin, Vendedor |

**Servlet Parameters (init-param) — ejemplo obligatorio para la exposición:**
`ProductoServlet` declara `@WebServlet(urlPatterns = "/productos", initParams = @WebInitParam(name = "stockMinimoPorDefecto", value = "5"))`;
en `init()` lo lee con `getInitParameter("stockMinimoPorDefecto")` y lo usa como valor inicial del campo
"stock mínimo" al crear un producto nuevo.

`VentaServlet.init()`: crea `new VentaFacade(tasaIgv, serieComprobante)` con los **atributos de aplicación** del listener.

El carrito se obtiene con un método privado `obtenerCarrito(HttpSession)` que lo crea si no existe
(atributo de sesión `carrito`).

---

## 13. Filtros y control de acceso por rol

### `CodificacionFilter`
`request.setCharacterEncoding("UTF-8")` y `response.setCharacterEncoding("UTF-8")` → tildes y ñ correctas.

### `AutenticacionFilter`
1. Rutas públicas (pasan sin sesión): `/login`, `/assets/*`, `/favicon.ico`.
2. Si no hay `usuarioLogueado` en sesión → `redirect /login`.
3. Autorización por prefijo de ruta:

| Ruta | Roles permitidos |
|---|---|
| `/categorias` | ADMINISTRADOR, ENCARGADO_INVENTARIO |
| `/ventas` | ADMINISTRADOR, VENDEDOR |
| `/productos` | Todos para `GET listar`; `nuevo`, `editar`, `guardar`, `baja` solo ADMINISTRADOR y ENCARGADO_INVENTARIO |
| `/inicio`, `/logout` | Todos |

4. Sin permiso → `response.sendError(403)` → muestra `error/403.jsp` ("No tiene permiso para acceder a esta opción").

Constantes de roles en `util/Roles.java`: `ADMINISTRADOR`, `ENCARGADO_INVENTARIO`, `VENDEDOR` (iguales a `rol.nombre`).

---

## 14. Vistas JSP (JSTL + EL)

- Cabecera de cada JSP:
  ```jsp
  <%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c"   uri="jakarta.tags.core" %>
  <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
  <%@ taglib prefix="fn"  uri="jakarta.tags.functions" %>
  ```
  (En JSTL 3.0 / Jakarta EE 10 las URI son `jakarta.tags.*`, ya no `http://java.sun.com/jsp/jstl/...`.)
- **Prohibidos los scriptlets.** Todo con EL (`${...}`) y etiquetas JSTL.
- Rutas siempre con `${pageContext.request.contextPath}` (p. ej. `href="${pageContext.request.contextPath}/productos"`).
- Estilo: **Bootstrap 5.3** + **Bootstrap Icons** por CDN, más `assets/css/estilos.css` con los colores del proyecto
  (azul marino `#1E2761`, ámbar `#F4A300`, fondo `#F3F6FC`) — los mismos de la presentación.
- Fragmentos comunes con `<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>`:
  - `encabezado.jspf`: `<head>`, barra superior con `${applicationScope.nombreEmpresa}` y `${sessionScope.usuarioLogueado.nombreCompleto}` (`${sessionScope.usuarioLogueado.nombreRol}`).
  - `menu.jspf`: opciones según rol con `<c:if>` (Inicio, Productos, Categorías, Nueva venta, Ventas, Salir).
  - `mensajes.jspf`: alertas Bootstrap para `mensajeExito` / `mensajeError` / `mensajeAviso` y luego `<c:remove var="mensajeExito" scope="session"/>`.
  - `pie.jspf`: pie con el nombre del curso y año.

| Vista | Contenido | JSTL/EL que se luce |
|---|---|---|
| `login.jsp` | Formulario usuario/clave, mensaje `error`, mensaje "Sesión cerrada" si `param.salida` | `${error}`, `<c:if test="${not empty param.salida}">` |
| `inicio.jsp` | 4 tarjetas (productos activos, stock bajo, ventas hoy, monto hoy) + tabla de stock bajo | `<fmt:formatNumber>`, `<c:forEach>`, `<c:choose>` |
| `categoria/listar.jsp` | Tabla, badge de estado, botones editar/activar/desactivar | `<c:forEach>`, `<c:choose>` |
| `categoria/formulario.jsp` | Nombre, descripción; título "Nueva" o "Editar" según `categoria.idCategoria` | `<c:out>`, operador ternario EL |
| `producto/listar.jsp` | Buscador (`q`), tabla con código, nombre, categoría, precio, stock; fila resaltada si `p.stockBajo`; badge BAJA; botones solo si el usuario no es vendedor | `${p.stockBajo ? 'table-warning' : ''}`, `<c:if test="${not sessionScope.usuarioLogueado.vendedor}">` |
| `producto/formulario.jsp` | Todos los campos; `<select>` de categorías activas con la actual seleccionada | `<c:forEach>` + `${cat.idCategoria == producto.idCategoria ? 'selected' : ''}` |
| `venta/nueva.jsp` | Izquierda: buscador y resultados con campo cantidad + botón Agregar. Derecha: carrito (tabla, quitar), subtotal/IGV/total, `<select>` de cliente, botones Confirmar y Cancelar | `${sessionScope.carrito.items}`, `<fmt:formatNumber>` |
| `venta/listar.jsp` | Filtro desde/hasta, tabla de ventas, enlace al comprobante, total del periodo | `<c:set>` acumulador o suma calculada en el Servlet |
| `venta/comprobante.jsp` | Boleta: empresa, RUC, número, fecha, cliente, vendedor, detalle, subtotal, IGV, total; botón Imprimir (`window.print()`) | `<fmt:formatDate>` no aplica a LocalDateTime → mostrar fecha formateada como String desde el DTO (`getFechaTexto()`) |
| `error/403|404|500.jsp` | Mensaje amigable + enlace a Inicio | — |

> `fmt:formatDate` no acepta `LocalDateTime`. Agregar en `VentaDTO` y `ProductoDTO` un getter `getFechaTexto()`
> que devuelva la fecha con `DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")`.

Formato de soles: `S/ <fmt:formatNumber value="${v.total}" minFractionDigits="2" maxFractionDigits="2"/>`.

---

## 15. Reglas de negocio → dónde se validan

| Regla (PC1) | Avance 2 | Dónde |
|---|---|---|
| RN01 Código único | ✅ | `InventarioFacade.guardarProducto` + `UNIQUE` en BD |
| RN02 Datos obligatorios | ✅ | `InventarioFacade.guardarProducto` + `required` en el formulario |
| RN03 Stock no negativo | ✅ | Fachada + `CHECK (stock >= 0)` + `descontarStock` con `stock >= ?` |
| RN04 Entrada de mercadería | ⏳ Avance 3 | Tablas `entrada`/`detalle_entrada` ya creadas |
| RN05 Salida por venta | ✅ | `VentaFacade.confirmarVenta` → `ProductoDAO.descontarStock` |
| RN06 Control de stock | ✅ | `agregarAlCarrito` (al agregar) y `descontarStock` (al confirmar) |
| RN07 Cálculo automático | ✅ | `VentaFacade.calcularTotales` |
| RN08 Actualización del inventario | ✅ | Misma transacción de `confirmarVenta` |
| RN09 Stock mínimo | ✅ | `ProductoDTO.isStockBajo()`, panel de inicio y fila resaltada en el listado |
| RN10 Producto dado de baja | ✅ | `buscarProductosParaVenta` y `agregarAlCarrito` |
| RN11 Precios válidos | ✅ | Fachada + `CHECK` en BD + `min="0.01"` en el formulario |
| RN12 Cantidad válida | ✅ | `agregarAlCarrito` + `CHECK (cantidad > 0)` |
| RN13 Venta con productos | ✅ | `confirmarVenta` |
| RN14 Confirmación de venta | ✅ | `commit` / `rollback` en `confirmarVenta` |
| RN15 Consulta por API REST | ⏳ Avance 3 | Recurso JAX-RS `GET /api/productos` (GlassFish ya incluye JAX-RS) |

---

## 16. Temas de la Unidad 2 → dónde aparecen en el código

| Tema del sílabo | Dónde mostrarlo en la exposición |
|---|---|
| **Servlets** | `controller/*Servlet` con `@WebServlet`, `doGet` / `doPost`, ciclo de vida `init()` en `VentaServlet` y `ProductoServlet` |
| **Servlet Parameters** | `request.getParameter(...)` en todos los Servlets; `init-param` `stockMinimoPorDefecto` en `ProductoServlet`; `context-param` (`igv.tasa`, `empresa.nombre`) en `web.xml` |
| **Attributes** | *request*: `productos`, `error`; *session*: `usuarioLogueado`, `carrito`, mensajes flash; *application*: `nombreEmpresa`, `tasaIgv` (desde `AppContextListener`) |
| **Java Server Pages** | Vistas en `/WEB-INF/views`, directivas `page`, `taglib` e `include` |
| **JSTL** | `c:forEach`, `c:if`, `c:choose`, `c:set`, `c:remove`, `c:out`, `fmt:formatNumber` |
| **Expression Language** | `${producto.nombre}`, `${sessionScope.carrito.total}`, `${applicationScope.nombreEmpresa}`, `${param.q}`, operadores `empty`, `not`, ternario |
| **MVC** | Servlet → Fachada → DAO → JSP |
| **DAO** | `dao/` + `dao/impl/` |
| **DTO** | `dto/` |
| **Façade** | `facade/` |
| **Pattern Driven Development** | Orden de construcción DTO → DAO → Fachada → Servlet → JSP en cada módulo |

---

## 17. Pruebas manuales (checklist para la demo)

| # | Prueba | Resultado esperado |
|---|---|---|
| 1 | Login con clave incorrecta | "Usuario o contraseña incorrectos." |
| 2 | Abrir `/productos` sin iniciar sesión | Redirige a `/login` |
| 3 | Login como `vendedor` y abrir `/categorias` | Página 403 |
| 4 | `vendedor` en Productos | Ve la lista pero sin botones Nuevo/Editar/Baja |
| 5 | Registrar producto con código `HM-001` | RN01 "Ya existe un producto con el código HM-001." |
| 6 | Registrar producto con precio 0 | RN11 |
| 7 | Registrar producto válido | Mensaje de éxito y aparece en la lista |
| 8 | Dar de baja un producto | Badge BAJA; ya no aparece en la búsqueda de ventas (RN10) |
| 9 | Inicio | Tarjeta de stock bajo con 3 productos (Amoladora, Foco LED, Pegamento PVC) |
| 10 | Venta: agregar 3 "Amoladora" (stock 2) | RN06 "Stock insuficiente: solo hay 2 unidades…" |
| 11 | Confirmar con carrito vacío | RN13 |
| 12 | Venta: Martillo ×2 + Brocha ×1 | Total 77.90 · Subtotal 66.02 · IGV 11.88; comprobante `B001-00000002` |
| 13 | Después de la venta, ver Productos | Martillo 25 → 23, Brocha 35 → 34 |
| 14 | Listado de ventas de hoy | Aparece la venta con su total |
| 15 | Escribir tildes y ñ en una categoría | Se guarda y muestra bien (filtro UTF-8) |

---

## 18. Lo que queda para el Avance 3

- Módulo de **proveedores** y **entradas de mercadería** (RN04) usando `entrada` / `detalle_entrada` con la misma transacción.
- **API REST** con JAX-RS (`GET /api/productos`, respuesta JSON) — RN15.
- Despliegue en **GlassFish 7.1** con *JDBC Connection Pool* y *DataSource* JNDI (reemplaza a `DriverManager`).
- Gestión de usuarios, anulación de ventas y reportes.
