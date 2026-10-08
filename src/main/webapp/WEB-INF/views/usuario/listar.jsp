<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Usuarios"/>
<c:set var="modulo" value="usuarios"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div>
            <h1 class="h3 titulo-pagina mb-0">Usuarios</h1>
            <span class="text-secondary">${fn:length(usuarios)} usuarios registrados</span>
        </div>
        <c:url var="urlNuevo" value="/usuarios">
            <c:param name="accion" value="nuevo"/>
        </c:url>
        <a href="${urlNuevo}" class="btn btn-acento"><i class="bi bi-person-plus"></i> Nuevo usuario</a>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                <tr>
                    <th>Nombre completo</th>
                    <th>Usuario</th>
                    <th>Rol</th>
                    <th>Estado</th>
                    <th>Registrado</th>
                    <th class="text-end">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="u" items="${usuarios}">
                    <c:set var="esYo" value="${u.idUsuario == sessionScope.usuarioLogueado.idUsuario}"/>
                    <tr class="${u.activo ? '' : 'text-secondary'}">
                        <td>
                            <c:out value="${u.nombreCompleto}"/>
                            <c:if test="${esYo}"><span class="badge text-bg-light border">usted</span></c:if>
                        </td>
                        <td><c:out value="${u.username}"/></td>
                        <td><c:out value="${fn:replace(u.nombreRol, '_', ' ')}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${u.activo}"><span class="badge text-bg-success">ACTIVO</span></c:when>
                                <c:otherwise><span class="badge text-bg-secondary">INACTIVO</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>${u.fechaTexto}</td>
                        <td class="text-end text-nowrap">
                            <c:url var="urlEditar" value="/usuarios">
                                <c:param name="accion" value="editar"/>
                                <c:param name="id" value="${u.idUsuario}"/>
                            </c:url>
                            <a href="${urlEditar}" class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-pencil"></i> Editar</a>

                            <c:set var="nuevoEstado" value="${u.activo ? 'INACTIVO' : 'ACTIVO'}"/>
                            <form action="${pageContext.request.contextPath}/usuarios" method="post" class="d-inline"
                                  data-confirmar="¿${u.activo ? 'Desactivar' : 'Activar'} al usuario <c:out value='${u.username}'/>?">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <input type="hidden" name="id" value="${u.idUsuario}">
                                <input type="hidden" name="estado" value="${nuevoEstado}">
                                <c:choose>
                                    <c:when test="${u.activo}">
                                        <button type="submit" class="btn btn-sm btn-outline-danger" ${esYo ? 'disabled title="No puede desactivarse a sí mismo"' : ''}>
                                            <i class="bi bi-person-slash"></i> Desactivar</button>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="submit" class="btn btn-sm btn-outline-success">
                                            <i class="bi bi-person-check"></i> Activar</button>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
