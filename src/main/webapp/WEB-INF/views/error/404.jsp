<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Página no encontrada"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-5">
    <div class="pagina-error text-center">
        <i class="bi bi-signpost-split"></i>
        <h1 class="h3 mt-3">La página que busca no existe</h1>
        <p class="text-secondary">Revise la dirección o vuelva al inicio.</p>
        <a class="btn btn-primario" href="<c:url value='/inicio'/>"><i class="bi bi-house"></i> Ir al inicio</a>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
