<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${producto.idProducto == 0 ? 'Nuevo producto' : 'Editar producto'}"/>
<c:set var="modulo" value="productos"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4" style="max-width: 860px;">
    <h1 class="h3 titulo-pagina mb-3">${titulo}</h1>
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <div class="card">
        <div class="card-body p-4">
            <form action="${pageContext.request.contextPath}/productos" method="post" class="needs-validation" novalidate>
                <input type="hidden" name="accion" value="guardar">
                <input type="hidden" name="idProducto" value="${producto.idProducto}">

                <div class="row g-3">
                    <div class="col-md-4">
                        <label for="codigo" class="form-label">Código *</label>
                        <input type="text" id="codigo" name="codigo" class="form-control text-uppercase" maxlength="20"
                               required placeholder="HM-004" value="<c:out value='${producto.codigo}'/>">
                        <div class="invalid-feedback">Ingrese el código.</div>
                    </div>
                    <div class="col-md-8">
                        <label for="nombre" class="form-label">Nombre *</label>
                        <input type="text" id="nombre" name="nombre" class="form-control" maxlength="120" required
                               value="<c:out value='${producto.nombre}'/>">
                        <div class="invalid-feedback">Ingrese el nombre.</div>
                    </div>

                    <div class="col-md-4">
                        <label for="idCategoria" class="form-label">Categoría *</label>
                        <select id="idCategoria" name="idCategoria" class="form-select" required>
                            <option value="">— Seleccione —</option>
                            <c:forEach var="cat" items="${categorias}">
                                <option value="${cat.idCategoria}" ${cat.idCategoria == producto.idCategoria ? 'selected' : ''}>
                                    <c:out value="${cat.nombre}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <div class="invalid-feedback">Seleccione una categoría.</div>
                    </div>
                    <div class="col-md-4">
                        <label for="marca" class="form-label">Marca</label>
                        <input type="text" id="marca" name="marca" class="form-control" maxlength="60"
                               value="<c:out value='${producto.marca}'/>">
                    </div>
                    <div class="col-md-4">
                        <label for="unidadMedida" class="form-label">Unidad de medida *</label>
                        <input type="text" id="unidadMedida" name="unidadMedida" class="form-control text-uppercase"
                               maxlength="20" required list="unidades" value="<c:out value='${producto.unidadMedida}'/>">
                        <datalist id="unidades">
                            <option value="UNIDAD"></option><option value="JUEGO"></option><option value="ROLLO"></option>
                            <option value="GALON"></option><option value="KG"></option><option value="CIENTO"></option>
                            <option value="METRO"></option><option value="CAJA"></option>
                        </datalist>
                        <div class="invalid-feedback">Ingrese la unidad de medida.</div>
                    </div>

                    <div class="col-md-3">
                        <label for="precioCompra" class="form-label">Precio de compra (S/) *</label>
                        <input type="number" id="precioCompra" name="precioCompra" class="form-control"
                               min="0.01" max="99999999.99" step="0.01" required value="${producto.precioCompra}">
                        <div class="invalid-feedback">Debe ser mayor que cero.</div>
                    </div>
                    <div class="col-md-3">
                        <label for="precioVenta" class="form-label">Precio de venta (S/) *</label>
                        <input type="number" id="precioVenta" name="precioVenta" class="form-control"
                               min="0.01" max="99999999.99" step="0.01" required value="${producto.precioVenta}">
                        <div class="invalid-feedback">Debe ser mayor que cero.</div>
                        <div class="form-text text-warning-emphasis d-none" data-aviso-precio>
                            <i class="bi bi-exclamation-triangle"></i> Es menor que el precio de compra.
                        </div>
                    </div>
                    <div class="col-md-3">
                        <label for="stock" class="form-label">Stock *</label>
                        <input type="number" id="stock" name="stock" class="form-control" min="0" step="1" required
                               value="${producto.stock}">
                        <div class="invalid-feedback">No puede ser negativo.</div>
                    </div>
                    <div class="col-md-3">
                        <label for="stockMinimo" class="form-label">Stock mínimo *</label>
                        <input type="number" id="stockMinimo" name="stockMinimo" class="form-control" min="0" step="1"
                               required value="${producto.stockMinimo}">
                        <div class="invalid-feedback">No puede ser negativo.</div>
                    </div>
                </div>
                <p class="small text-secondary mt-3 mb-0">
                    <i class="bi bi-info-circle"></i> El precio de venta incluye IGV. Cuando el stock llegue al mínimo,
                    el producto se resaltará en la lista y en el panel de inicio.
                </p>

                <div class="d-flex gap-2 mt-4">
                    <button type="submit" class="btn btn-primario"><i class="bi bi-save"></i> Guardar</button>
                    <a href="<c:url value='/productos'/>" class="btn btn-outline-secondary">Cancelar</a>
                </div>
            </form>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
