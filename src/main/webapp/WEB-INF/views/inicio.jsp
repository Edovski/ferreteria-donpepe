<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Inicio"/>
<c:set var="modulo" value="inicio"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<%@ include file="/WEB-INF/views/comun/menu.jspf" %>
<main class="container py-4">
    <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

    <h1 class="h3 titulo-pagina">Bienvenido, <c:out value="${sessionScope.usuarioLogueado.nombres}"/></h1>
    <p class="text-secondary">
        Ingresó como <strong><c:out value="${sessionScope.usuarioLogueado.nombreRol}"/></strong>.
        Use el menú superior para trabajar con los módulos permitidos para su rol.
    </p>
    <%-- Fase 7: aquí van las 4 tarjetas de resumen y la tabla de productos con stock bajo. --%>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
