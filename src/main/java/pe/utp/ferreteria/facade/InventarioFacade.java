package pe.utp.ferreteria.facade;

import java.util.List;
import pe.utp.ferreteria.dto.CategoriaDTO;
import pe.utp.ferreteria.util.ReglaNegocioException;

/**
 * Patrón FAÇADE (interfaz): punto único de los Servlets hacia el inventario (categorías; productos en la
 * Fase 5 y resumen del inicio en la Fase 7). La implementación está en facade.impl.InventarioFacadeImpl.
 */
public interface InventarioFacade {

    // ---- Categorías

    List<CategoriaDTO> listarCategorias();

    List<CategoriaDTO> listarCategoriasActivas();

    CategoriaDTO obtenerCategoria(int id) throws ReglaNegocioException;

    /** idCategoria 0 = registrar; si no = actualizar. */
    void guardarCategoria(CategoriaDTO c) throws ReglaNegocioException;

    /** ACTIVO / INACTIVO. */
    void cambiarEstadoCategoria(int id, String estado) throws ReglaNegocioException;
}
