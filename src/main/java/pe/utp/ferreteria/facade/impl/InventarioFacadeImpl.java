package pe.utp.ferreteria.facade.impl;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.utp.ferreteria.dao.CategoriaDAO;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.facade.InventarioFacade;
import pe.utp.ferreteria.factory.DAOFactory;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (implementación): reglas de negocio del inventario. Obtiene sus DAO con DAOFactory
 * (Factory Method) y no conoce nada de jakarta.servlet.
 */
public class InventarioFacadeImpl implements InventarioFacade {

    private static final Logger LOG = Logger.getLogger(InventarioFacadeImpl.class.getName());

    private final CategoriaDAO categoriaDAO = DAOFactory.crearCategoriaDAO();

    // ---------------------------------------------------------------- Categorías

    @Override
    public List<CategoriaDTO> listarCategorias() {
        try {
            return categoriaDAO.listar();
        } catch (SQLException e) {
            throw errorBD("listar categorías", e);
        }
    }

    @Override
    public List<CategoriaDTO> listarCategoriasActivas() {
        try {
            return categoriaDAO.listarActivas();
        } catch (SQLException e) {
            throw errorBD("listar categorías activas", e);
        }
    }

    @Override
    public CategoriaDTO obtenerCategoria(int id) throws ReglaNegocioException {
        try {
            return categoriaDAO.buscarPorId(id)
                    .orElseThrow(() -> new ReglaNegocioException("CAT", "La categoría no existe."));
        } catch (SQLException e) {
            throw errorBD("buscar la categoría " + id, e);
        }
    }

    @Override
    public void guardarCategoria(CategoriaDTO c) throws ReglaNegocioException {
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new ReglaNegocioException("CAT", "Ingrese el nombre de la categoría.");
        }
        if (c.getNombre().length() > 60 || (c.getDescripcion() != null && c.getDescripcion().length() > 200)) {
            throw new ReglaNegocioException("CAT", "El nombre admite hasta 60 caracteres y la descripción hasta 200.");
        }
        boolean esNueva = c.getIdCategoria() == 0;
        try {
            if (categoriaDAO.existeNombre(c.getNombre(), esNueva ? null : c.getIdCategoria())) {
                throw new ReglaNegocioException("CAT", "Ya existe una categoría con ese nombre.");
            }
            if (esNueva) {
                c.setIdCategoria(categoriaDAO.insertar(c));
            } else {
                obtenerCategoria(c.getIdCategoria());   // comprueba que exista
                categoriaDAO.actualizar(c);
            }
        } catch (SQLException e) {
            throw errorBD("guardar la categoría " + c.getNombre(), e);
        }
    }

    @Override
    public void cambiarEstadoCategoria(int id, String estado) throws ReglaNegocioException {
        if (!"ACTIVO".equals(estado) && !"INACTIVO".equals(estado)) {
            throw new ReglaNegocioException("CAT", "Estado no válido.");
        }
        obtenerCategoria(id);
        try {
            categoriaDAO.cambiarEstado(id, estado);
        } catch (SQLException e) {
            throw errorBD("cambiar el estado de la categoría " + id, e);
        }
    }

    private static RuntimeException errorBD(String operacion, SQLException e) {
        LOG.log(Level.SEVERE, "Error al " + operacion, e);
        return new RuntimeException("Error al acceder a la base de datos", e);
    }
}
