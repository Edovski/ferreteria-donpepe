<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Ventas"/>
<c:set var="modulo" value="ventas"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>
    <h1 class="h3 titulo-pagina mb-3">Ventas</h1>

    <form action="${pageContext.request.contextPath}/ventas" method="get" class="row g-2 align-items-end mb-3">
        <input type="hidden" name="accion" value="listar">
        <div class="col-auto">
            <label for="desde" class="form-label small mb-1">Desde</label>
            <input type="date" id="desde" name="desde" class="form-control" value="${desde}">
        </div>
        <div class="col-auto">
            <label for="hasta" class="form-label small mb-1">Hasta</label>
            <input type="date" id="hasta" name="hasta" class="form-control" value="${hasta}">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-primario"><i class="bi bi-funnel"></i> Filtrar</button>
        </div>
    </form>

    <%-- Acumulador en pageScope: el cuarto alcance de EL (semana 6). Empieza en 0 y suma cada venta. --%>
    <c:set var="totalPeriodo" value="${0}" scope="page"/>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                <tr>
                    <th>Comprobante</th>
                    <th>Fecha</th>
                    <th>Cliente</th>
                    <th>Vendedor</th>
                    <th class="text-end">Total</th>
                    <th>Estado</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="v" items="${ventas}">
                    <c:if test="${v.estado == 'CONFIRMADA'}">
                        <c:set var="totalPeriodo" value="${pageScope.totalPeriodo + v.total}" scope="page"/>
                    </c:if>
                    <tr>
                        <td class="fw-semibold"><c:out value="${v.numeroComprobante}"/></td>
                        <td>${v.fechaTexto}</td>
                        <td><c:out value="${v.nombreCliente}"/></td>
                        <td><c:out value="${v.nombreVendedor}"/></td>
                        <td class="text-end text-nowrap">S/ <fmt:formatNumber value="${v.total}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><span class="badge ${v.estado == 'CONFIRMADA' ? 'text-bg-success' : 'text-bg-secondary'}">${v.estado}</span></td>
                        <td class="text-end">
                            <c:url var="urlComprobante" value="/ventas">
                                <c:param name="accion" value="comprobante"/>
                                <c:param name="id" value="${v.idVenta}"/>
                            </c:url>
                            <a href="${urlComprobante}" class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-receipt"></i> Ver</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty ventas}">
                    <tr><td colspan="7" class="text-center text-secondary py-4">No hay ventas en este periodo.</td></tr>
                </c:if>
                </tbody>
                <tfoot>
                <tr class="table-light">
                    <td colspan="4" class="fw-semibold">${fn:length(ventas)} ventas en el periodo</td>
                    <td class="text-end fw-bold text-nowrap">S/ <fmt:formatNumber value="${pageScope.totalPeriodo}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td colspan="2"></td>
                </tr>
                </tfoot>
            </table>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
