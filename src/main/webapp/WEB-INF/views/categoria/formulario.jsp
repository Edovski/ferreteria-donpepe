<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${categoria.idCategoria == 0 ? 'Nueva categoría' : 'Editar categoría'}"/>
<c:set var="modulo" value="categorias"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4" style="max-width: 640px;">
    <h1 class="h3 titulo-pagina mb-3">${titulo}</h1>
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <div class="card">
        <div class="card-body p-4">
            <form action="${pageContext.request.contextPath}/categorias" method="post" class="needs-validation" novalidate>
                <input type="hidden" name="accion" value="guardar">
                <input type="hidden" name="idCategoria" value="${categoria.idCategoria}">

                <div class="mb-3">
                    <label for="nombre" class="form-label">Nombre *</label>
                    <input type="text" id="nombre" name="nombre" class="form-control" maxlength="60" required
                           value="<c:out value='${categoria.nombre}'/>">
                    <div class="invalid-feedback">Ingrese el nombre de la categoría.</div>
                </div>
                <div class="mb-3">
                    <label for="descripcion" class="form-label">Descripción</label>
                    <textarea id="descripcion" name="descripcion" class="form-control" rows="3"
                              maxlength="200"><c:out value="${categoria.descripcion}"/></textarea>
                    <div class="form-text">Opcional. Hasta 200 caracteres.</div>
                </div>

                <div class="d-flex gap-2 mt-4">
                    <button type="submit" class="btn btn-primario"><i class="bi bi-save"></i> Guardar</button>
                    <a href="<c:url value='/categorias'/>" class="btn btn-outline-secondary">Cancelar</a>
                </div>
            </form>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
