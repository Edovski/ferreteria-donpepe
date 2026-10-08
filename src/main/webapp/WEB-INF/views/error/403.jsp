<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Acceso denegado"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-5">
    <div class="pagina-error text-center">
        <i class="bi bi-shield-lock"></i>
        <h1 class="h3 mt-3">No tiene permiso para acceder a esta opción</h1>
        <p class="text-secondary">Su rol no permite usar este módulo. Si cree que es un error, consulte al administrador.</p>
        <a class="btn btn-primario" href="<c:url value='/inicio'/>"><i class="bi bi-house"></i> Ir al inicio</a>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
