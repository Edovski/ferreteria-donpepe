<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Inicio"/>
<c:set var="modulo" value="inicio"/>
<c:set var="usuario" value="${sessionScope.usuarioLogueado}"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <h1 class="h3 titulo-pagina mb-1">Bienvenido, <c:out value="${usuario.nombres}"/></h1>
    <p class="text-secondary">Resumen de hoy en <c:out value="${applicationScope.nombreEmpresa}"/>.</p>

    <%-- Las 4 tarjetas del panel (datos del ResumenInicioDTO en requestScope) --%>
    <div class="row g-3 mb-4">
        <div class="col-sm-6 col-lg-3">
            <div class="card tarjeta-resumen h-100">
                <div class="card-body d-flex justify-content-between align-items-center">
                    <div>
                        <div class="text-secondary small">Productos activos</div>
                        <div class="numero">${resumen.productosActivos}</div>
                    </div>
                    <i class="bi bi-box-seam icono"></i>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="card tarjeta-resumen h-100 ${resumen.productosStockBajo > 0 ? 'border-warning' : ''}">
                <div class="card-body d-flex justify-content-between align-items-center">
                    <div>
                        <div class="text-secondary small">Con stock bajo</div>
                        <div class="numero">${resumen.productosStockBajo}</div>
                    </div>
                    <i class="bi bi-exclamation-triangle icono"></i>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="card tarjeta-resumen h-100">
                <div class="card-body d-flex justify-content-between align-items-center">
                    <div>
                        <div class="text-secondary small">Ventas de hoy</div>
                        <div class="numero">${resumen.ventasHoy}</div>
                    </div>
                    <i class="bi bi-receipt icono"></i>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="card tarjeta-resumen h-100">
                <div class="card-body d-flex justify-content-between align-items-center">
                    <div>
                        <div class="text-secondary small">Monto vendido hoy</div>
                        <div class="numero text-nowrap" style="font-size: 1.6rem;">
                            S/ <fmt:formatNumber value="${resumen.montoVentasHoy}" minFractionDigits="2" maxFractionDigits="2"/>
                        </div>
                    </div>
                    <i class="bi bi-cash-coin icono"></i>
                </div>
            </div>
        </div>
    </div>

    <%-- RN09: productos en el stock mínimo o por debajo --%>
    <div class="card">
        <div class="card-header bg-white d-flex justify-content-between align-items-center">
            <span class="fw-semibold"><i class="bi bi-exclamation-triangle text-warning"></i> Productos con stock bajo</span>
            <c:if test="${not usuario.vendedor}">
                <a href="<c:url value='/inventario/productos.xhtml'/>" class="btn btn-sm btn-outline-primary">Ir a productos</a>
            </c:if>
        </div>
        <c:choose>
            <c:when test="${empty resumen.listaStockBajo}">
                <div class="card-body text-center text-secondary">
                    <i class="bi bi-check-circle text-success"></i> Todos los productos tienen stock suficiente.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                        <tr>
                            <th>Código</th>
                            <th>Producto</th>
                            <th>Categoría</th>
                            <th class="text-end">Stock</th>
                            <th class="text-end">Mínimo</th>
                            <th class="text-end">Falta reponer</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${resumen.listaStockBajo}">
                            <tr class="table-warning">
                                <td class="fw-semibold"><c:out value="${p.codigo}"/></td>
                                <td><c:out value="${p.nombre}"/></td>
                                <td><c:out value="${p.nombreCategoria}"/></td>
                                <td class="text-end fw-bold">${p.stock}</td>
                                <td class="text-end">${p.stockMinimo}</td>
                                <td class="text-end">${p.stockMinimo - p.stock + 1}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
