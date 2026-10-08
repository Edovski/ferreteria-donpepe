# Ferretería "Don Pepe" — Sistema Web de Inventario y Ventas

Proyecto del curso **Desarrollo Web Integrado** (UTP, sección 42877) — Avance del Proyecto Final 2.
Docente: Christiam Giovanni Calero Solano.

Integrantes: Ed Emanuel Álvarez Carrera · José Ricardo Céspedes Ramírez · Jubal Cruz Albino · Lizeth Crespín Díaz

## Qué hace

| Módulo | Funciones | Roles |
|---|---|---|
| Autenticación | Login (SHA-256), sesión, menú según rol, cerrar sesión | Todos |
| Inicio | Productos activos, productos con stock bajo, ventas y monto del día | Todos |
| Usuarios | Registrar, editar, activar/desactivar usuarios | Administrador |
| Categorías | Registrar, editar, activar/desactivar | Administrador, Encargado de inventario |
| Productos | Registrar, buscar, editar, dar de baja, alerta de stock mínimo | Administrador, Encargado (el Vendedor solo consulta) |
| Ventas | Carrito, IGV, confirmación transaccional que descuenta stock, boleta, listado | Administrador, Vendedor |

## Tecnologías

JDK 21 · Jakarta EE 10 (Servlet 6.0, JSP 3.1, EL 5.0, JSTL 3.0.2) · MySQL 8 (`mysql-connector-j` 26.7.0) · Maven ·
Apache Tomcat 10.1 (servidor elegido para el despliegue final: Eclipse GlassFish 7.1) · Bootstrap 5.3.8 · SweetAlert2 · Git/GitHub

**Patrones:** MVC, DAO, DTO, Façade (interfaz + implementación), Factory Method (`DAOFactory`) y Singleton (`ConexionBD`);
además Front Controller por módulo (`accion`) y Post/Redirect/Get.

## Requisitos

| Programa | Versión |
|---|---|
| JDK | 21 (Temurin u Oracle) |
| Apache Maven | 3.9 o superior |
| MySQL Server + Workbench | 8.x |
| Apache Tomcat | 10.1.x |
| VS Code | Con *Extension Pack for Java* (Microsoft) y *Community Server Connectors* (Red Hat) |

## Cómo ejecutarlo

### 1. Crear la base de datos
Abrir `database/ferreteria_donpepe.sql` en MySQL Workbench y ejecutarlo completo (rayo ⚡).
Comprobar con `SELECT COUNT(*) FROM ferreteria_donpepe.producto;` → **14**.

Desde la terminal también se puede (el parámetro evita problemas con las tildes):
```
mysql -u root -p --default-character-set=utf8mb4 < database/ferreteria_donpepe.sql
```
> Ejecutar el script de nuevo **borra y recrea** la base: sirve para dejarla limpia antes de la demo.

### 2. Configurar la conexión
Copiar `src/main/resources/db.properties.example` como `db.properties` (misma carpeta) y poner la clave de MySQL:
```properties
db.clave=TU_CLAVE_DE_MYSQL
```
`db.properties` **no se sube a GitHub** (está en `.gitignore`): cada integrante tiene el suyo.

### 3. Compilar
```
mvn clean package
```
Genera `target/ferreteria-donpepe.war`.

### 4. Desplegar en Tomcat 10.1 desde VS Code
1. Panel **SERVERS** → clic derecho en *Community Server Connector* → **Create New Server** → *No, use server on disk* →
   elegir la carpeta de Tomcat (por ejemplo `C:\Tools\apache-tomcat-10.1.60`).
2. Clic derecho en el servidor → **Add Deployment** → *File* → `target/ferreteria-donpepe.war`.
3. Clic derecho → **Start Server**.
4. Abrir **http://localhost:8080/ferreteria-donpepe/**

Después de cambiar código: `mvn clean package` y clic derecho en el servidor → **Publish Server (Full)**.

> Sin VS Code: copiar el `.war` a la carpeta `webapps` de Tomcat y ejecutar `bin\startup.bat`.

## Usuarios de prueba

| Usuario | Clave | Rol |
|---|---|---|
| admin | admin123 | Administrador |
| inventario | inv123 | Encargado de inventario |
| vendedor | vend123 | Vendedor |

## Estructura del código

```
src/main/java/pe/utp/ferreteria/
├── config/      ConexionBD (Singleton), AppContextListener
├── dto/         UsuarioDTO, RolDTO, CategoriaDTO, ProductoDTO, ClienteDTO, VentaDTO, DetalleVentaDTO, CarritoDTO, ResumenInicioDTO
├── dao/         interfaces DAO        └── impl/  implementaciones JDBC
├── factory/     DAOFactory (Factory Method)
├── facade/      interfaces Façade     └── impl/  implementaciones con las reglas de negocio
├── controller/  Servlets (un Servlet por módulo)
├── filter/      CodificacionFilter (UTF-8), AutenticacionFilter (sesión y rol)
└── util/        PasswordUtil, Roles, ReglaNegocioException, ParametroUtil
src/main/webapp/
├── assets/      css/estilos.css · js/app.js (SweetAlert y validaciones) · img/logo.svg
└── WEB-INF/     web.xml · views/ (JSP con JSTL y EL, sin scriptlets)
```

Flujo de una petición: **Navegador → Filtros → Servlet → Fachada → DAOFactory → DAO → MySQL**, y la respuesta vuelve
como **DTO → JSP**. Diagramas en `docs/img/`.

## Documentación

- `docs/ESPECIFICACION_TECNICA.md` — diseño completo del código, reglas de negocio, temas de la Unidad 2 y checklist de pruebas (sección 17)
- `docs/PLAN_DE_TRABAJO.md` — fases de desarrollo y flujo de Git (`main` ← `develop` ← `feature/*`)
