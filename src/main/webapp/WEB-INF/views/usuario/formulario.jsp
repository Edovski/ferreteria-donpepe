<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="esNuevo" value="${usuario.idUsuario == 0}"/>
<c:set var="titulo" value="${esNuevo ? 'Nuevo usuario' : 'Editar usuario'}"/>
<c:set var="modulo" value="usuarios"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4" style="max-width: 760px;">
    <h1 class="h3 titulo-pagina mb-3">${titulo}</h1>
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <div class="card">
        <div class="card-body p-4">
            <form action="${pageContext.request.contextPath}/usuarios" method="post"
                  class="needs-validation" novalidate data-validar-clave>
                <input type="hidden" name="accion" value="guardar">
                <input type="hidden" name="idUsuario" value="${usuario.idUsuario}">

                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="nombres" class="form-label">Nombres *</label>
                        <input type="text" id="nombres" name="nombres" class="form-control" maxlength="80" required
                               value="<c:out value='${usuario.nombres}'/>">
                        <div class="invalid-feedback">Ingrese los nombres.</div>
                    </div>
                    <div class="col-md-6">
                        <label for="apellidos" class="form-label">Apellidos *</label>
                        <input type="text" id="apellidos" name="apellidos" class="form-control" maxlength="80" required
                               value="<c:out value='${usuario.apellidos}'/>">
                        <div class="invalid-feedback">Ingrese los apellidos.</div>
                    </div>
                    <div class="col-md-6">
                        <label for="username" class="form-label">Usuario (para iniciar sesión) *</label>
                        <input type="text" id="username" name="username" class="form-control" maxlength="30" required
                               autocomplete="off" value="<c:out value='${usuario.username}'/>">
                        <div class="invalid-feedback">Ingrese el nombre de usuario.</div>
                    </div>
                    <div class="col-md-6">
                        <label for="idRol" class="form-label">Rol *</label>
                        <select id="idRol" name="idRol" class="form-select" required>
                            <option value="">— Seleccione —</option>
                            <c:forEach var="rol" items="${roles}">
                                <option value="${rol.idRol}" ${rol.idRol == usuario.idRol ? 'selected' : ''}>
                                    <c:out value="${rol.nombre}"/> — <c:out value="${rol.descripcion}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <div class="invalid-feedback">Seleccione un rol.</div>
                    </div>

                    <div class="col-12">
                        <hr class="my-1">
                        <c:if test="${not esNuevo}">
                            <p class="small text-secondary mb-0 mt-2">
                                <i class="bi bi-info-circle"></i> Deje la contraseña vacía para no cambiarla.
                            </p>
                        </c:if>
                    </div>
                    <div class="col-md-6">
                        <label for="clave" class="form-label">Contraseña ${esNuevo ? '*' : ''}</label>
                        <input type="password" id="clave" name="clave" class="form-control" minlength="6"
                               autocomplete="new-password" ${esNuevo ? 'required' : ''}>
                        <div class="invalid-feedback">La contraseña debe tener al menos 6 caracteres.</div>
                    </div>
                    <div class="col-md-6">
                        <label for="claveRepetida" class="form-label">Repetir contraseña ${esNuevo ? '*' : ''}</label>
                        <input type="password" id="claveRepetida" name="claveRepetida" class="form-control"
                               autocomplete="new-password" ${esNuevo ? 'required' : ''}>
                        <div class="invalid-feedback">Las contraseñas no coinciden.</div>
                    </div>
                </div>

                <div class="d-flex gap-2 mt-4">
                    <button type="submit" class="btn btn-primario"><i class="bi bi-save"></i> Guardar</button>
                    <a href="<c:url value='/usuarios'/>" class="btn btn-outline-secondary">Cancelar</a>
                </div>
            </form>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
