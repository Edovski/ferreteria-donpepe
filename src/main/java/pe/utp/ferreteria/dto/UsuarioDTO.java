package pe.utp.ferreteria.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import pe.utp.ferreteria.util.Roles;

/**
 * Patrón DTO: transporta los datos de un usuario entre capas (DAO → Fachada → Servlet → JSP).
 * Se guarda en sesión como "usuarioLogueado", por eso es Serializable.
 * NUNCA lleva la contraseña ni su hash.
 */
public class UsuarioDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int idUsuario;
    private String nombres;
    private String apellidos;
    private String username;
    private int idRol;
    private String nombreRol;
    private String estado;
    private LocalDateTime fechaRegistro;

    public UsuarioDTO() {
    }

    // ---- Métodos de apoyo para EL: ${usuario.nombreCompleto}, ${usuario.administrador}, ...

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public boolean isAdministrador() {
        return Roles.ADMINISTRADOR.equals(nombreRol);
    }

    public boolean isEncargadoInventario() {
        return Roles.ENCARGADO_INVENTARIO.equals(nombreRol);
    }

    public boolean isVendedor() {
        return Roles.VENDEDOR.equals(nombreRol);
    }

    public boolean isActivo() {
        return "ACTIVO".equals(estado);
    }

    /** Fecha de registro como texto (fmt:formatDate no acepta LocalDateTime). */
    public String getFechaTexto() {
        return fechaRegistro == null ? "" : fechaRegistro.format(FORMATO_FECHA);
    }

    // ---- Getters y setters

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
