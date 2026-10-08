<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Nueva venta"/>
<c:set var="modulo" value="nuevaVenta"/>
<c:set var="carrito" value="${sessionScope.carrito}"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container-xl py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>
    <h1 class="h3 titulo-pagina mb-3">Nueva venta</h1>

    <div class="row g-4">
        <%-- ============ IZQUIERDA: buscar y agregar productos ============ --%>
        <div class="col-lg-7">
            <div class="card h-100">
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/ventas" method="get" class="input-group mb-3">
                        <span class="input-group-text"><i class="bi bi-search"></i></span>
                        <input type="search" name="q" class="form-control" placeholder="Buscar producto por código o nombre"
                               value="${fn:escapeXml(param.q)}" maxlength="120" autofocus>
                        <button type="submit" class="btn btn-primario">Buscar</button>
                    </form>
                    <p class="small text-secondary mb-2">${fn:length(resultados)} productos disponibles (activos y con stock)</p>

                    <div class="table-responsive" style="max-height: 520px;">
                        <table class="table table-sm table-hover align-middle mb-0">
                            <thead>
                            <tr>
                                <th>Producto</th>
                                <th class="text-end">Precio</th>
                                <th class="text-end">Stock</th>
                                <th style="width: 170px;">Cantidad</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="p" items="${resultados}">
                                <tr>
                                    <td>
                                        <span class="fw-semibold"><c:out value="${p.codigo}"/></span>
                                        <c:out value="${p.nombre}"/>
                                    </td>
                                    <td class="text-end text-nowrap">S/ <fmt:formatNumber value="${p.precioVenta}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                    <td class="text-end">${p.stock}</td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/ventas" method="post"
                                              class="input-group input-group-sm needs-validation" novalidate>
                                            <input type="hidden" name="accion" value="agregar">
                                            <input type="hidden" name="idProducto" value="${p.idProducto}">
                                            <input type="hidden" name="q" value="${fn:escapeXml(param.q)}">
                                            <input type="number" name="cantidad" class="form-control" value="1"
                                                   min="1" step="1" required aria-label="Cantidad">
                                            <button type="submit" class="btn btn-acento" title="Agregar al carrito">
                                                <i class="bi bi-cart-plus"></i></button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty resultados}">
                                <tr><td colspan="4" class="text-center text-secondary py-4">No hay productos disponibles con esa búsqueda.</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <%-- ============ DERECHA: carrito (atributo de sesión) ============ --%>
        <div class="col-lg-5">
            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <span class="fw-semibold"><i class="bi bi-cart3"></i> Carrito</span>
                    <span class="badge text-bg-secondary">${carrito.cantidadItems} productos</span>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${carrito.vacio}">
                            <p class="text-secondary text-center my-4">El carrito está vacío.<br>Busque un producto y pulse
                                <i class="bi bi-cart-plus"></i>.</p>
                        </c:when>
                        <c:otherwise>
                            <table class="table table-sm align-middle">
                                <thead>
                                <tr>
                                    <th>Producto</th>
                                    <th class="text-end">Cant.</th>
                                    <th class="text-end">Subtotal</th>
                                    <th></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${carrito.items}">
                                    <tr>
                                        <td>
                                            <c:out value="${item.nombreProducto}"/>
                                            <div class="small text-secondary">S/ <fmt:formatNumber value="${item.precioUnitario}" minFractionDigits="2" maxFractionDigits="2"/> c/u</div>
                                        </td>
                                        <td class="text-end">${item.cantidad}</td>
                                        <td class="text-end text-nowrap">S/ <fmt:formatNumber value="${item.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                        <td class="text-end">
                                            <form action="${pageContext.request.contextPath}/ventas" method="post">
                                                <input type="hidden" name="accion" value="quitar">
                                                <input type="hidden" name="idProducto" value="${item.idProducto}">
                                                <button type="submit" class="btn btn-sm btn-link text-danger p-0" title="Quitar">
                                                    <i class="bi bi-x-circle"></i></button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </c:otherwise>
                    </c:choose>

                    <%-- RN07: totales calculados por VentaFacade.calcularTotales (precios con IGV incluido) --%>
                    <dl class="row mb-0">
                        <dt class="col-7 fw-normal text-secondary">Op. gravada (sin IGV)</dt>
                        <dd class="col-5 text-end mb-1">S/ <fmt:formatNumber value="${carrito.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></dd>
                        <dt class="col-7 fw-normal text-secondary">IGV (<fmt:formatNumber value="${applicationScope.tasaIgv}" type="percent"/>)</dt>
                        <dd class="col-5 text-end mb-1">S/ <fmt:formatNumber value="${carrito.igv}" minFractionDigits="2" maxFractionDigits="2"/></dd>
                        <dt class="col-7 fs-5">Total</dt>
                        <dd class="col-5 text-end fs-5 fw-bold mb-0">S/ <fmt:formatNumber value="${carrito.total}" minFractionDigits="2" maxFractionDigits="2"/></dd>
                    </dl>
                </div>
                <div class="card-footer bg-white">
                    <form action="${pageContext.request.contextPath}/ventas" method="post"
                          data-confirmar="¿Confirmar la venta por S/ <fmt:formatNumber value='${carrito.total}' minFractionDigits='2' maxFractionDigits='2'/>? Se descontará el stock.">
                        <input type="hidden" name="accion" value="confirmar">
                        <label for="idCliente" class="form-label small mb-1">Cliente</label>
                        <select id="idCliente" name="idCliente" class="form-select mb-3">
                            <c:forEach var="cli" items="${clientes}">
                                <option value="${cli.idCliente}">
                                    <c:out value="${cli.nombre}"/><c:if test="${cli.tipoDocumento != 'OTRO'}"> — <c:out value="${cli.documento}"/></c:if>
                                </option>
                            </c:forEach>
                        </select>
                        <button type="submit" class="btn btn-acento w-100 btn-lg">
                            <i class="bi bi-check2-circle"></i> Confirmar venta</button>
                    </form>
                    <c:if test="${not carrito.vacio}">
                        <form action="${pageContext.request.contextPath}/ventas" method="post" class="mt-2"
                              data-confirmar="¿Cancelar la venta? Se vaciará el carrito.">
                            <input type="hidden" name="accion" value="cancelar">
                            <button type="submit" class="btn btn-outline-secondary w-100">
                                <i class="bi bi-trash"></i> Cancelar venta</button>
                        </form>
                    </c:if>
                </div>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
