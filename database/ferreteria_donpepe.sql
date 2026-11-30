-- =====================================================================
--  Sistema Web de Gestión de Inventario y Control de Ventas
--  Ferretería "Don Pepe"
--  Script de creación de base de datos — MySQL 8
--  Curso: Desarrollo Web Integrado (UTP) — Proyecto Final
-- =====================================================================
--  Cómo ejecutarlo:
--    mysql -u root -p < ferreteria_donpepe.sql
--  o abrirlo en MySQL Workbench y ejecutar todo (rayo).
--
--  Usuarios de prueba (contraseña guardada con SHA-256):
--    admin      / admin123   -> ADMINISTRADOR
--    inventario / inv123     -> ENCARGADO_INVENTARIO
--    vendedor   / vend123    -> VENDEDOR
-- =====================================================================

DROP DATABASE IF EXISTS ferreteria_donpepe;
CREATE DATABASE ferreteria_donpepe
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE ferreteria_donpepe;

-- ---------------------------------------------------------------------
-- 1. SEGURIDAD: roles y usuarios
-- ---------------------------------------------------------------------
CREATE TABLE rol (
  id_rol      INT          NOT NULL AUTO_INCREMENT,
  nombre      VARCHAR(30)  NOT NULL,
  descripcion VARCHAR(150) NULL,
  CONSTRAINT pk_rol PRIMARY KEY (id_rol),
  CONSTRAINT uq_rol_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE usuario (
  id_usuario     INT          NOT NULL AUTO_INCREMENT,
  nombres        VARCHAR(80)  NOT NULL,
  apellidos      VARCHAR(80)  NOT NULL,
  username       VARCHAR(30)  NOT NULL,
  password_hash  CHAR(64)     NOT NULL,           -- SHA-256 en hexadecimal
  id_rol         INT          NOT NULL,
  estado         ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
  fecha_registro DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
  CONSTRAINT uq_usuario_username UNIQUE (username),
  CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 2. INVENTARIO: categorías, productos, proveedores y entradas
-- ---------------------------------------------------------------------
CREATE TABLE categoria (
  id_categoria INT          NOT NULL AUTO_INCREMENT,
  nombre       VARCHAR(60)  NOT NULL,
  descripcion  VARCHAR(200) NULL,
  estado       ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
  CONSTRAINT pk_categoria PRIMARY KEY (id_categoria),
  CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE producto (
  id_producto    INT           NOT NULL AUTO_INCREMENT,
  codigo         VARCHAR(20)   NOT NULL,                       -- RN01
  nombre         VARCHAR(120)  NOT NULL,
  id_categoria   INT           NOT NULL,
  marca          VARCHAR(60)   NULL,
  unidad_medida  VARCHAR(20)   NOT NULL DEFAULT 'UNIDAD',
  precio_compra  DECIMAL(10,2) NOT NULL,                       -- RN11
  precio_venta   DECIMAL(10,2) NOT NULL,                       -- RN11 (incluye IGV)
  stock          INT           NOT NULL DEFAULT 0,             -- RN03
  stock_minimo   INT           NOT NULL DEFAULT 5,             -- RN09
  estado         ENUM('ACTIVO','BAJA') NOT NULL DEFAULT 'ACTIVO', -- RN10
  fecha_registro DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_producto PRIMARY KEY (id_producto),
  CONSTRAINT uq_producto_codigo UNIQUE (codigo),
  CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
  CONSTRAINT ck_producto_precio_compra CHECK (precio_compra > 0),
  CONSTRAINT ck_producto_precio_venta  CHECK (precio_venta > 0),
  CONSTRAINT ck_producto_stock         CHECK (stock >= 0),
  CONSTRAINT ck_producto_stock_minimo  CHECK (stock_minimo >= 0)
) ENGINE = InnoDB;

CREATE INDEX ix_producto_nombre ON producto (nombre);

CREATE TABLE proveedor (
  id_proveedor INT          NOT NULL AUTO_INCREMENT,
  ruc          CHAR(11)     NOT NULL,
  razon_social VARCHAR(150) NOT NULL,
  telefono     VARCHAR(15)  NULL,
  email        VARCHAR(100) NULL,
  direccion    VARCHAR(200) NULL,
  estado       ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
  CONSTRAINT pk_proveedor PRIMARY KEY (id_proveedor),
  CONSTRAINT uq_proveedor_ruc UNIQUE (ruc)
) ENGINE = InnoDB;

-- Entradas de mercadería (RN04): módulo JSF inventario/entradas.xhtml; aumentan el stock
CREATE TABLE entrada (
  id_entrada     INT           NOT NULL AUTO_INCREMENT,
  id_proveedor   INT           NOT NULL,
  id_usuario     INT           NOT NULL,
  nro_documento  VARCHAR(20)   NULL,          -- guía o factura del proveedor
  fecha          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  total          DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT pk_entrada PRIMARY KEY (id_entrada),
  CONSTRAINT fk_entrada_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor (id_proveedor),
  CONSTRAINT fk_entrada_usuario   FOREIGN KEY (id_usuario)   REFERENCES usuario (id_usuario)
) ENGINE = InnoDB;

CREATE TABLE detalle_entrada (
  id_detalle_entrada INT           NOT NULL AUTO_INCREMENT,
  id_entrada         INT           NOT NULL,
  id_producto        INT           NOT NULL,
  cantidad           INT           NOT NULL,
  costo_unitario     DECIMAL(10,2) NOT NULL,
  subtotal           DECIMAL(12,2) NOT NULL,
  CONSTRAINT pk_detalle_entrada PRIMARY KEY (id_detalle_entrada),
  CONSTRAINT fk_det_entrada_entrada  FOREIGN KEY (id_entrada)  REFERENCES entrada (id_entrada),
  CONSTRAINT fk_det_entrada_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
  CONSTRAINT ck_det_entrada_cantidad CHECK (cantidad > 0),      -- RN12
  CONSTRAINT ck_det_entrada_costo    CHECK (costo_unitario > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 3. VENTAS: clientes, ventas y su detalle
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
  id_cliente       INT          NOT NULL AUTO_INCREMENT,
  tipo_documento   ENUM('DNI','RUC','OTRO') NOT NULL DEFAULT 'DNI',
  numero_documento VARCHAR(11)  NOT NULL,
  nombre           VARCHAR(150) NOT NULL,
  telefono         VARCHAR(15)  NULL,
  CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
  CONSTRAINT uq_cliente_documento UNIQUE (numero_documento)
) ENGINE = InnoDB;

CREATE TABLE venta (
  id_venta           INT           NOT NULL AUTO_INCREMENT,
  numero_comprobante VARCHAR(15)   NULL,      -- B001-00000001 (se asigna al confirmar)
  id_cliente         INT           NOT NULL,
  id_usuario         INT           NOT NULL,  -- vendedor que registró la venta
  fecha              DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  subtotal           DECIMAL(12,2) NOT NULL,  -- valor de venta sin IGV   (RN07)
  igv                DECIMAL(12,2) NOT NULL,  -- 18 %                      (RN07)
  total              DECIMAL(12,2) NOT NULL,  -- importe total con IGV     (RN07)
  estado             ENUM('CONFIRMADA','ANULADA') NOT NULL DEFAULT 'CONFIRMADA',
  CONSTRAINT pk_venta PRIMARY KEY (id_venta),
  CONSTRAINT uq_venta_comprobante UNIQUE (numero_comprobante),
  CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
  CONSTRAINT fk_venta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
  CONSTRAINT ck_venta_total CHECK (total > 0)
) ENGINE = InnoDB;

CREATE INDEX ix_venta_fecha ON venta (fecha);

CREATE TABLE detalle_venta (
  id_detalle_venta INT           NOT NULL AUTO_INCREMENT,
  id_venta         INT           NOT NULL,
  id_producto      INT           NOT NULL,
  cantidad         INT           NOT NULL,
  precio_unitario  DECIMAL(10,2) NOT NULL,   -- precio de venta al momento de vender
  subtotal         DECIMAL(12,2) NOT NULL,   -- cantidad * precio_unitario
  CONSTRAINT pk_detalle_venta PRIMARY KEY (id_detalle_venta),
  CONSTRAINT fk_det_venta_venta    FOREIGN KEY (id_venta)    REFERENCES venta (id_venta),
  CONSTRAINT fk_det_venta_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
  CONSTRAINT ck_det_venta_cantidad CHECK (cantidad > 0),         -- RN12
  CONSTRAINT ck_det_venta_precio   CHECK (precio_unitario > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 4. VISTA de apoyo: productos con stock bajo (RN09)
-- ---------------------------------------------------------------------
CREATE VIEW v_productos_stock_bajo AS
SELECT p.id_producto, p.codigo, p.nombre, c.nombre AS categoria,
       p.stock, p.stock_minimo
FROM producto p
JOIN categoria c ON c.id_categoria = p.id_categoria
WHERE p.estado = 'ACTIVO'
  AND p.stock <= p.stock_minimo;

-- ---------------------------------------------------------------------
-- 5. DATOS INICIALES Y DE PRUEBA
-- ---------------------------------------------------------------------
INSERT INTO rol (nombre, descripcion) VALUES
 ('ADMINISTRADOR',        'Acceso total al sistema'),
 ('ENCARGADO_INVENTARIO', 'Gestiona productos, categorías y stock'),
 ('VENDEDOR',             'Registra ventas y consulta productos');

INSERT INTO usuario (nombres, apellidos, username, password_hash, id_rol) VALUES
 ('José',  'Pérez Ramos',  'admin',      SHA2('admin123', 256), 1),
 ('María', 'Quispe Rojas', 'inventario', SHA2('inv123',   256), 2),
 ('Luis',  'Torres Vega',  'vendedor',   SHA2('vend123',  256), 3);

INSERT INTO categoria (nombre, descripcion) VALUES
 ('Herramientas manuales',   'Martillos, alicates, destornilladores, llaves'),
 ('Herramientas eléctricas', 'Taladros, amoladoras, sierras'),
 ('Electricidad',            'Cables, tomacorrientes, interruptores, focos'),
 ('Gasfitería',              'Tubos, codos, llaves de paso, pegamento PVC'),
 ('Pinturas',                'Pinturas, brochas, rodillos, thinner'),
 ('Fijaciones',              'Clavos, tornillos, pernos, tarugos');

INSERT INTO producto (codigo, nombre, id_categoria, marca, unidad_medida,
                      precio_compra, precio_venta, stock, stock_minimo) VALUES
 ('HM-001', 'Martillo de uña 16 oz',               1, 'Stanley',  'UNIDAD',  22.50,  35.00, 25, 5),
 ('HM-002', 'Alicate universal 8"',                1, 'Truper',   'UNIDAD',  14.00,  22.90, 18, 5),
 ('HM-003', 'Juego de destornilladores 6 piezas',  1, 'Truper',   'JUEGO',   18.00,  29.90, 12, 4),
 ('HE-001', 'Taladro percutor 650 W',              2, 'Bosch',    'UNIDAD', 189.00, 279.00,  6, 2),
 ('HE-002', 'Amoladora angular 4 1/2"',            2, 'DeWalt',   'UNIDAD', 210.00, 319.00,  2, 2),
 ('EL-001', 'Cable THW 14 AWG (rollo 100 m)',      3, 'Indeco',   'ROLLO',  145.00, 189.00, 10, 3),
 ('EL-002', 'Tomacorriente doble con línea a tierra', 3, 'Bticino', 'UNIDAD', 6.50, 11.50, 40, 10),
 ('EL-003', 'Foco LED 12 W luz blanca',            3, 'Philips',  'UNIDAD',   5.20,   9.90,  8, 10),
 ('GA-001', 'Tubo PVC 1/2" x 5 m',                 4, 'Pavco',    'UNIDAD',   7.80,  12.50, 30, 8),
 ('GA-002', 'Pegamento PVC 1/4 gal',               4, 'Oatey',    'UNIDAD',  16.00,  25.00,  3, 4),
 ('PI-001', 'Pintura látex blanco 1 gal',          5, 'CPP',      'GALON',   32.00,  48.90, 15, 5),
 ('PI-002', 'Brocha 3"',                           5, 'Tumi',     'UNIDAD',   4.50,   7.90, 35, 8),
 ('FI-001', 'Clavos de 2" (kg)',                   6, 'Prodac',   'KG',       6.00,   9.50, 50, 10),
 ('FI-002', 'Tornillo autorroscante 1" (ciento)',  6, 'Fixser',   'CIENTO',   8.00,  13.00, 22, 6);

INSERT INTO proveedor (ruc, razon_social, telefono, email, direccion) VALUES
 ('20100047218', 'Distribuidora Ferretera Lima S.A.C.', '014567890', 'ventas@dferreteralima.pe', 'Av. Argentina 1450, Lima'),
 ('20512345678', 'Importaciones El Constructor E.I.R.L.', '017654321', 'contacto@elconstructor.pe', 'Jr. Paruro 820, Lima');

-- Cliente genérico para ventas rápidas con boleta sin datos
INSERT INTO cliente (tipo_documento, numero_documento, nombre) VALUES
 ('OTRO', '00000000', 'CLIENTES VARIOS'),
 ('DNI',  '45678912', 'Carlos Mendoza Huamán'),
 ('RUC',  '20601234567', 'Constructora Los Andes S.A.C.');

-- Una venta de ejemplo (los precios incluyen IGV: subtotal = total / 1.18)
-- 35.00 + 22.90 + 11.50 = 69.40 -> subtotal 58.81, IGV 10.59
INSERT INTO venta (numero_comprobante, id_cliente, id_usuario, subtotal, igv, total)
VALUES ('B001-00000001', 2, 3, 58.81, 10.59, 69.40);

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES
 (1, 1, 1, 35.00, 35.00),   -- Martillo de uña 16 oz
 (1, 2, 1, 22.90, 22.90),   -- Alicate universal 8"
 (1, 7, 1, 11.50, 11.50);   -- Tomacorriente doble

-- (El stock cargado arriba ya considera esta venta de ejemplo.)

-- Fin del script
