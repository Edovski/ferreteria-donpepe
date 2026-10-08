<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Productos"/>
<c:set var="modulo" value="productos"/>
<c:set var="puedeEditar" value="${not sessionScope.usuarioLogueado.vendedor}"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h1 class="h3 titulo-pagina mb-0">Productos</h1>
        <c:if test="${puedeEditar}">
            <c:url var="urlNuevo" value="/productos">
                <c:param name="accion" value="nuevo"/>
            </c:url>
            <a href="${urlNuevo}" class="btn btn-acento"><i class="bi bi-plus-lg"></i> Nuevo producto</a>
        </c:if>
    </div>

    <%-- Buscador: GET para que la búsqueda quede en la URL (${param.q}) --%>
    <form action="${pageContext.request.contextPath}/productos" method="get" class="row g-2 mb-3">
        <div class="col-sm-8 col-md-6">
            <div class="input-group">
                <span class="input-group-text"><i class="bi bi-search"></i></span>
                <input type="search" name="q" class="form-control" placeholder="Buscar por código o nombre"
                       value="${fn:escapeXml(param.q)}" maxlength="120">
            </div>
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-primario">Buscar</button>
            <c:if test="${not empty q}">
                <a href="<c:url value='/productos'/>" class="btn btn-outline-secondary">Limpiar</a>
            </c:if>
        </div>
    </form>

    <p class="text-secondary mb-2">
        ${fn:length(productos)} productos encontrados
        <c:if test="${not empty q}"> para «<c:out value="${q}"/>»</c:if>
        <span class="ms-3"><span class="badge text-bg-warning">&nbsp;</span> stock en el mínimo o por debajo</span>
    </p>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                <tr>
                    <th>Código</th>
                    <th>Producto</th>
                    <th>Categoría</th>
                    <th class="text-end">Precio venta</th>
                    <th class="text-end">Stock</th>
                    <th>Estado</th>
                    <c:if test="${puedeEditar}"><th class="text-end">Acciones</th></c:if>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${productos}">
                    <tr class="${not p.activo ? 'text-secondary' : (p.stockBajo ? 'table-warning' : '')}">
                        <td class="fw-semibold"><c:out value="${p.codigo}"/></td>
                        <td>
                            <c:out value="${p.nombre}"/>
                            <c:if test="${not empty p.marca}">
                                <div class="small text-secondary"><c:out value="${p.marca}"/> · <c:out value="${p.unidadMedida}"/></div>
                            </c:if>
                        </td>
                        <td><c:out value="${p.nombreCategoria}"/></td>
                        <td class="text-end text-nowrap">
                            S/ <fmt:formatNumber value="${p.precioVenta}" minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td class="text-end text-nowrap">
                            ${p.stock}
                            <c:if test="${p.activo and p.stockBajo}">
                                <i class="bi bi-exclamation-triangle-fill text-warning"
                                   title="Stock mínimo: ${p.stockMinimo}"></i>
                            </c:if>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${p.activo}"><span class="badge text-bg-success">ACTIVO</span></c:when>
                                <c:otherwise><span class="badge text-bg-dark">BAJA</span></c:otherwise>
                            </c:choose>
                        </td>
                        <c:if test="${puedeEditar}">
                            <td class="text-end text-nowrap">
                                <c:url var="urlEditar" value="/productos">
                                    <c:param name="accion" value="editar"/>
                                    <c:param name="id" value="${p.idProducto}"/>
                                </c:url>
                                <a href="${urlEditar}" class="btn btn-sm btn-outline-primary">
                                    <i class="bi bi-pencil"></i> Editar</a>
                                <c:if test="${p.activo}">
                                    <form action="${pageContext.request.contextPath}/productos" method="post" class="d-inline"
                                          data-confirmar="¿Dar de baja el producto <c:out value='${p.codigo}'/> — <c:out value='${p.nombre}'/>? Ya no se podrá vender.">
                                        <input type="hidden" name="accion" value="baja">
                                        <input type="hidden" name="id" value="${p.idProducto}">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">
                                            <i class="bi bi-archive"></i> Dar de baja</button>
                                    </form>
                                </c:if>
                            </td>
                        </c:if>
                    </tr>
                </c:forEach>
                <c:if test="${empty productos}">
                    <tr><td colspan="7" class="text-center text-secondary py-4">No se encontraron productos.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
