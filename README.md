# Ferretería "Don Pepe" — Sistema Web de Inventario y Ventas

Proyecto del curso **Desarrollo Web Integrado** (UTP, sección 42877) — Avance del Proyecto Final 2.
Docente: Christiam Giovanni Calero Solano.

Integrantes: Ed Emanuel Álvarez Carrera · José Ricardo Céspedes Ramírez · Jubal Cruz Albino · Lizeth Crespín Díaz

## Tecnologías
JDK 21 · Jakarta EE 10 (Servlet 6.0, JSP 3.1, EL 5.0, JSTL 3.0) · MySQL 8 · Maven · Apache Tomcat 10.1
(servidor elegido para el despliegue final: Eclipse GlassFish 7.1) · Bootstrap 5.3.8 · SweetAlert2 · Git/GitHub

Patrones: MVC, DAO, DTO, Façade, Factory Method (fábrica de DAO) y Singleton (conexión).

Módulos: autenticación, usuarios, categorías, productos, ventas y panel de inicio.

## Cómo ejecutarlo
1. Crear la base de datos: ejecutar `database/ferreteria_donpepe.sql` en MySQL 8.
2. Copiar `src/main/resources/db.properties.example` como `db.properties` y poner tu usuario y clave de MySQL.
3. `mvn clean package` → se genera `target/ferreteria-donpepe.war`.
4. Desplegar en Tomcat 10.1 desde VS Code con la extensión *Community Server Connectors* (panel *Servers* → *Add Deployment* → el `.war`).
5. Abrir `http://localhost:8080/ferreteria-donpepe/`

## Usuarios de prueba
| Usuario | Clave | Rol |
|---|---|---|
| admin | admin123 | Administrador |
| inventario | inv123 | Encargado de inventario |
| vendedor | vend123 | Vendedor |

## Documentación
- `docs/ESPECIFICACION_TECNICA.md` — diseño completo del código
- `docs/PLAN_DE_TRABAJO.md` — fases de desarrollo y flujo de Git
