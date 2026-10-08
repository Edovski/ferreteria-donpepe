<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Comprobante ${venta.numeroComprobante}"/>
<c:set var="modulo" value="ventas"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4" style="max-width: 760px;">
    <div class="no-imprimir"><%@ include file="/WEB-INF/views/comun/mensajes.jspf" %></div>

    <div class="card">
        <div class="card-body p-4">
            <%-- Cabecera: datos de la empresa (applicationScope, desde web.xml) y número del comprobante --%>
            <div class="d-flex justify-content-between align-items-start border-bottom pb-3 mb-3">
                <div>
                    <h1 class="h4 titulo-pagina mb-1"><c:out value="${applicationScope.nombreEmpresa}"/></h1>
                    <div class="text-secondary">RUC <c:out value="${applicationScope.rucEmpresa}"/></div>
                </div>
                <div class="text-center border rounded px-3 py-2">
                    <div class="small fw-semibold">BOLETA DE VENTA</div>
                    <div class="fs-5 fw-bold"><c:out value="${venta.numeroComprobante}"/></div>
                </div>
            </div>

            <div class="row small mb-3">
                <div class="col-sm-6">
                    <div><span class="text-secondary">Fecha:</span> ${venta.fechaTexto}</div>
                    <div><span class="text-secondary">Vendedor:</span> <c:out value="${venta.nombreVendedor}"/></div>
                </div>
                <div class="col-sm-6">
                    <div><span class="text-secondary">Cliente:</span> <c:out value="${venta.nombreCliente}"/></div>
                    <div><span class="text-secondary">Documento:</span> <c:out value="${venta.documentoCliente}"/></div>
                </div>
            </div>

            <table class="table table-sm align-middle">
                <thead>
                <tr>
                    <th>Código</th>
                    <th>Descripción</th>
                    <th class="text-end">Cant.</th>
                    <th class="text-end">P. unit.</th>
                    <th class="text-end">Importe</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="d" items="${venta.detalles}">
                    <tr>
                        <td><c:out value="${d.codigoProducto}"/></td>
                        <td><c:out value="${d.nombreProducto}"/></td>
                        <td class="text-end">${d.cantidad}</td>
                        <td class="text-end"><fmt:formatNumber value="${d.precioUnitario}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td class="text-end"><fmt:formatNumber value="${d.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <div class="row justify-content-end">
                <div class="col-sm-6">
                    <dl class="row mb-0">
                        <dt class="col-7 fw-normal text-secondary">Op. gravada</dt>
                        <dd class="col-5 text-end mb-1">S/ <fmt:formatNumber value="${venta.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></dd>
                        <dt class="col-7 fw-normal text-secondary">IGV (<fmt:formatNumber value="${applicationScope.tasaIgv}" type="percent"/>)</dt>
                        <dd class="col-5 text-end mb-1">S/ <fmt:formatNumber value="${venta.igv}" minFractionDigits="2" maxFractionDigits="2"/></dd>
                        <dt class="col-7 fs-5">Total</dt>
                        <dd class="col-5 text-end fs-5 fw-bold mb-0">S/ <fmt:formatNumber value="${venta.total}" minFractionDigits="2" maxFractionDigits="2"/></dd>
                    </dl>
                </div>
            </div>
            <p class="small text-secondary text-center mt-4 mb-0">Gracias por su compra.</p>
        </div>
    </div>

    <div class="d-flex gap-2 mt-3 no-imprimir">
        <button type="button" class="btn btn-primario" data-imprimir><i class="bi bi-printer"></i> Imprimir</button>
        <a href="<c:url value='/ventas'/>" class="btn btn-acento"><i class="bi bi-cart-plus"></i> Nueva venta</a>
        <c:url var="urlVentas" value="/ventas"><c:param name="accion" value="listar"/></c:url>
        <a href="${urlVentas}" class="btn btn-outline-secondary">Ver ventas</a>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
