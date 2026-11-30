package pe.utp.ferreteria.facade.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.dao.EntradaDAO;
import pe.utp.ferreteria.dao.ProductoDAO;
import pe.utp.ferreteria.dao.ProveedorDAO;
import pe.utp.ferreteria.dto.DetalleEntradaDTO;
import pe.utp.ferreteria.dto.EntradaDTO;
import pe.utp.ferreteria.dto.ProductoDTO;
import pe.utp.ferreteria.dto.ProveedorDTO;
import pe.utp.ferreteria.dto.UsuarioDTO;
import pe.utp.ferreteria.facade.EntradaFacade;
import pe.utp.ferreteria.factory.DAOFactory;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (implementación) de proveedores y entradas de mercadería. Obtiene sus DAO con
 * DAOFactory (Factory Method) y no conoce nada de la capa web (ni Servlets, ni JSF, ni JAX-RS).
 */
public class EntradaFacadeImpl implements EntradaFacade {

    private static final Logger LOG = Logger.getLogger(EntradaFacadeImpl.class.getName());

    /** Máximo que cabe en DECIMAL(10,2). */
    private static final BigDecimal COSTO_MAXIMO = new BigDecimal("99999999.99");

    private final ProveedorDAO proveedorDAO = DAOFactory.crearProveedorDAO();
    private final ProductoDAO productoDAO = DAOFactory.crearProductoDAO();
    private final EntradaDAO entradaDAO = DAOFactory.crearEntradaDAO();

    // ---------------------------------------------------------------- Proveedores

    @Override
    public List<ProveedorDTO> listarProveedores() {
        try {
            return proveedorDAO.listar();
        } catch (SQLException e) {
            throw errorBD("listar proveedores", e);
        }
    }

    @Override
    public List<ProveedorDTO> listarProveedoresActivos() {
        try {
            return proveedorDAO.listarActivos();
        } catch (SQLException e) {
            throw errorBD("listar proveedores activos", e);
        }
    }

    @Override
    public ProveedorDTO obtenerProveedor(int id) throws ReglaNegocioException {
        try {
            return proveedorDAO.buscarPorId(id)
                    .orElseThrow(() -> new ReglaNegocioException("PRV", "El proveedor no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar el proveedor " + id, e);
        }
    }

    @Override
    public void guardarProveedor(ProveedorDTO p) throws ReglaNegocioException {
        if (vacio(p.getRuc()) || vacio(p.getRazonSocial())) {
            throw new ReglaNegocioException("PRV", "Ingrese el RUC y la razón social del proveedor.");
        }
        p.setRuc(p.getRuc().trim());
        p.setRazonSocial(p.getRazonSocial().trim());
        p.setTelefono(nulo(p.getTelefono()));
        p.setEmail(nulo(p.getEmail()));
        p.setDireccion(nulo(p.getDireccion()));
        if (!p.getRuc().matches("(10|15|17|20)\\d{9}")) {
            throw new ReglaNegocioException("PRV", "El RUC debe tener 11 dígitos y empezar con 10, 15, 17 o 20.");
        }
        if (p.getRazonSocial().length() > 150 || largo(p.getTelefono()) > 15 || largo(p.getEmail()) > 100
                || largo(p.getDireccion()) > 200) {
            throw new ReglaNegocioException("PRV",
                    "Revise el largo de los campos: razón social 150, teléfono 15, correo 100 y dirección 200.");
        }
        if (p.getEmail() != null && !p.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ReglaNegocioException("PRV", "El correo electrónico no es válido.");
        }
        boolean esNuevo = p.getIdProveedor() == 0;
        try {
            if (proveedorDAO.existeRuc(p.getRuc(), esNuevo ? null : p.getIdProveedor())) {
                throw new ReglaNegocioException("PRV", "Ya existe un proveedor con el RUC " + p.getRuc() + ".");
            }
            if (esNuevo) {
                p.setIdProveedor(proveedorDAO.insertar(p));
                p.setEstado("ACTIVO");
            } else {
                obtenerProveedor(p.getIdProveedor());   // comprueba que exista
                proveedorDAO.actualizar(p);
            }
        } catch (SQLException e) {
            throw errorBD("guardar el proveedor " + p.getRuc(), e);
        }
    }

    @Override
    public void cambiarEstadoProveedor(int id, String estado) throws ReglaNegocioException {
        if (!"ACTIVO".equals(estado) && !"INACTIVO".equals(estado)) {
            throw new ReglaNegocioException("PRV", "Estado no válido.");
        }
        obtenerProveedor(id);
        try {
            proveedorDAO.cambiarEstado(id, estado);
        } catch (SQLException e) {
            throw errorBD("cambiar el estado del proveedor " + id, e);
        }
    }

    // ---------------------------------------------------------------- Entradas

    @Override
    public List<ProductoDTO> buscarProductosParaEntrada(String filtro) {
        try {
            return productoDAO.listar(filtro, true);
        } catch (SQLException e) {
            throw errorBD("buscar productos para la entrada", e);
        }
    }

    @Override
    public void agregarDetalle(EntradaDTO borrador, int idProducto, int cantidad, BigDecimal costoUnitario)
            throws ReglaNegocioException {
        // RN12: cantidad válida
        if (cantidad <= 0) {
            throw new ReglaNegocioException("RN12", "La cantidad debe ser mayor que cero.");
        }
        // RN11: costo válido
        if (costoUnitario == null || costoUnitario.signum() <= 0) {
            throw new ReglaNegocioException("RN11", "El costo unitario debe ser mayor que cero.");
        }
        costoUnitario = costoUnitario.setScale(2, RoundingMode.HALF_UP);
        if (costoUnitario.compareTo(COSTO_MAXIMO) > 0) {
            throw new ReglaNegocioException("RN11", "El costo unitario es demasiado grande.");
        }
        ProductoDTO producto;
        try {
            producto = productoDAO.buscarPorId(idProducto).orElse(null);
        } catch (SQLException e) {
            throw errorBD("buscar el producto " + idProducto, e);
        }
        // RN10: no se recibe mercadería de un producto dado de baja
        if (producto == null || !producto.isActivo()) {
            throw new ReglaNegocioException("RN10", "El producto no existe o está dado de baja.");
        }

        DetalleEntradaDTO detalle = borrador.buscarDetalle(idProducto);
        if (detalle == null) {
            detalle = new DetalleEntradaDTO();
            detalle.setIdProducto(producto.getIdProducto());
            detalle.setCodigoProducto(producto.getCodigo());
            detalle.setNombreProducto(producto.getNombre());
            borrador.getDetalles().add(detalle);
        }
        detalle.setCantidad(detalle.getCantidad() + cantidad);
        detalle.setCostoUnitario(costoUnitario);   // el último costo ingresado manda
        detalle.recalcularSubtotal();
        calcularTotal(borrador);
    }

    @Override
    public void quitarDetalle(EntradaDTO borrador, int idProducto) {
        borrador.getDetalles().removeIf(d -> d.getIdProducto() == idProducto);
        calcularTotal(borrador);
    }

    @Override
    public void calcularTotal(EntradaDTO borrador) {
        borrador.setTotal(borrador.getDetalles().stream()
                .map(DetalleEntradaDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public EntradaDTO registrarEntrada(EntradaDTO borrador, UsuarioDTO usuario) throws ReglaNegocioException {
        if (borrador == null || borrador.isVacia()) {
            throw new ReglaNegocioException("RN04", "La entrada debe tener al menos un producto.");
        }
        ProveedorDTO proveedor = obtenerProveedor(borrador.getIdProveedor());
        if (!proveedor.isActivo()) {
            throw new ReglaNegocioException("PRV", "El proveedor está inactivo.");
        }
        borrador.setNroDocumento(nulo(borrador.getNroDocumento()));
        if (largo(borrador.getNroDocumento()) > 20) {
            throw new ReglaNegocioException("RN04", "El número de guía o factura admite hasta 20 caracteres.");
        }
        borrador.setIdUsuario(usuario.getIdUsuario());
        calcularTotal(borrador);

        // ---- TRANSACCIÓN JDBC: todo o nada (como la venta, pero el stock SUBE)
        Connection cn = null;
        int idEntrada;
        try {
            cn = ConexionBD.getInstancia().getConexion();
            cn.setAutoCommit(false);

            idEntrada = entradaDAO.insertar(cn, borrador);                      // 1. cabecera
            for (DetalleEntradaDTO d : borrador.getDetalles()) {                // 2. por cada producto
                if (!productoDAO.aumentarStock(cn, d.getIdProducto(), d.getCantidad())) {
                    throw new ReglaNegocioException("RN10",
                            "El producto " + d.getCodigoProducto() + " fue dado de baja: no puede recibir mercadería.");
                }
                entradaDAO.insertarDetalle(cn, idEntrada, d);
            }
            cn.commit();                                                        // 3. confirma todo
        } catch (ReglaNegocioException | RuntimeException e) {
            deshacer(cn);
            throw e;
        } catch (SQLException e) {
            deshacer(cn);
            throw errorBD("registrar la entrada de mercadería", e);
        } finally {
            cerrar(cn);
        }
        return obtenerEntrada(idEntrada);
    }

    @Override
    public List<EntradaDTO> listarEntradas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            LocalDate temporal = desde;
            desde = hasta;
            hasta = temporal;
        }
        try {
            return entradaDAO.listar(desde, hasta);
        } catch (SQLException e) {
            throw errorBD("listar entradas", e);
        }
    }

    @Override
    public EntradaDTO obtenerEntrada(int idEntrada) throws ReglaNegocioException {
        try {
            return entradaDAO.buscarPorIdConDetalle(idEntrada)
                    .orElseThrow(() -> new ReglaNegocioException("ENT", "La entrada no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar la entrada " + idEntrada, e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    /** Texto recortado; null si viene vacío (así se guarda NULL en la BD). */
    private static String nulo(String texto) {
        return vacio(texto) ? null : texto.trim();
    }

    private static int largo(String texto) {
        return texto == null ? 0 : texto.length();
    }

    private void deshacer(Connection cn) {
        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "No se pudo hacer rollback de la entrada", e);
            }
        }
    }

    private void cerrar(Connection cn) {
        if (cn != null) {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "No se pudo cerrar la conexión", e);
            }
        }
    }

    private static RuntimeException errorBD(String operacion, SQLException e) {
        LOG.log(Level.SEVERE, "Error al " + operacion, e);
        return new RuntimeException("Error al acceder a la base de datos", e);
    }
}
