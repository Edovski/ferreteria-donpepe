package pe.utp.ferreteria.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import pe.utp.ferreteria.dto.ProveedorDTO;
import pe.utp.ferreteria.facade.EntradaFacade;
import pe.utp.ferreteria.util.ReglaNegocioException;

/** Managed Bean de inventario/proveedores.xhtml: lista y formulario de proveedores en la misma página. */
@Named
@ViewScoped
public class ProveedorBean extends BeanBase {

    private static final long serialVersionUID = 1L;

    @Inject
    private EntradaFacade entradas;

    private List<ProveedorDTO> proveedores;
    private ProveedorDTO proveedor;

    @PostConstruct
    public void iniciar() {
        proveedores = entradas.listarProveedores();
        nuevo();
    }

    public void nuevo() {
        proveedor = new ProveedorDTO();
    }

    public void editar(ProveedorDTO p) {
        proveedor = new ProveedorDTO();
        proveedor.setIdProveedor(p.getIdProveedor());
        proveedor.setRuc(p.getRuc());
        proveedor.setRazonSocial(p.getRazonSocial());
        proveedor.setTelefono(p.getTelefono());
        proveedor.setEmail(p.getEmail());
        proveedor.setDireccion(p.getDireccion());
        proveedor.setEstado(p.getEstado());
    }

    public void guardar() {
        boolean esNuevo = proveedor.getIdProveedor() == 0;
        try {
            entradas.guardarProveedor(proveedor);
            exito(esNuevo ? "proveedor.registrado" : "proveedor.actualizado", proveedor.getRazonSocial());
            iniciar();
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        }
    }

    public void cambiarEstado(ProveedorDTO p) {
        try {
            entradas.cambiarEstadoProveedor(p.getIdProveedor(), p.isActivo() ? "INACTIVO" : "ACTIVO");
            exito(p.isActivo() ? "proveedor.desactivado" : "proveedor.activado", p.getRazonSocial());
            iniciar();
        } catch (ReglaNegocioException e) {
            error(e.getMessage());
        }
    }

    public boolean isEditando() {
        return proveedor != null && proveedor.getIdProveedor() != 0;
    }

    public List<ProveedorDTO> getProveedores() {
        return proveedores;
    }

    public ProveedorDTO getProveedor() {
        return proveedor;
    }
}
