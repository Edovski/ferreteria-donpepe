<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Categorías"/>
<c:set var="modulo" value="categorias"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div>
            <h1 class="h3 titulo-pagina mb-0">Categorías</h1>
            <span class="text-secondary">${fn:length(categorias)} categorías registradas</span>
        </div>
        <c:url var="urlNueva" value="/categorias">
            <c:param name="accion" value="nuevo"/>
        </c:url>
        <a href="${urlNueva}" class="btn btn-acento"><i class="bi bi-plus-lg"></i> Nueva categoría</a>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                <tr>
                    <th>Nombre</th>
                    <th>Descripción</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="cat" items="${categorias}">
                    <tr class="${cat.activa ? '' : 'text-secondary'}">
                        <td class="fw-semibold"><c:out value="${cat.nombre}"/></td>
                        <td><c:out value="${empty cat.descripcion ? '—' : cat.descripcion}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${cat.activa}">
                                    <span class="badge text-bg-success">${fn:toUpperCase(cat.estado)}</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge text-bg-secondary">${fn:toUpperCase(cat.estado)}</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td class="text-end text-nowrap">
                            <c:url var="urlEditar" value="/categorias">
                                <c:param name="accion" value="editar"/>
                                <c:param name="id" value="${cat.idCategoria}"/>
                            </c:url>
                            <a href="${urlEditar}" class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-pencil"></i> Editar</a>

                            <form action="${pageContext.request.contextPath}/categorias" method="post" class="d-inline"
                                  data-confirmar="¿${cat.activa ? 'Desactivar' : 'Activar'} la categoría <c:out value='${cat.nombre}'/>?">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <input type="hidden" name="id" value="${cat.idCategoria}">
                                <input type="hidden" name="estado" value="${cat.activa ? 'INACTIVO' : 'ACTIVO'}">
                                <c:choose>
                                    <c:when test="${cat.activa}">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">
                                            <i class="bi bi-eye-slash"></i> Desactivar</button>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="submit" class="btn btn-sm btn-outline-success">
                                            <i class="bi bi-eye"></i> Activar</button>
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
    <p class="small text-secondary mt-2">
        <i class="bi bi-info-circle"></i> Una categoría inactiva no aparece al registrar productos nuevos.
    </p>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
