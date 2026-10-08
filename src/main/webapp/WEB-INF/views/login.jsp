<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Iniciar sesión"/>
<%@ include file="/WEB-INF/views/comun/encabezado.jspf" %>
<main class="container flex-grow-1 d-flex align-items-center justify-content-center py-5">
    <div class="caja-login">
        <div class="card">
            <div class="card-header py-4">
                <img src="<c:url value='/assets/img/logo.svg'/>" alt="" width="64" height="64">
                <h1 class="h5 mt-3 mb-0">Sistema de Inventario y Ventas</h1>
            </div>
            <div class="card-body p-4">
                <c:if test="${not empty param.salida}">
                    <div class="alert alert-info"><i class="bi bi-info-circle"></i> Sesión cerrada correctamente.</div>
                </c:if>
                <%@ include file="/WEB-INF/views/comun/mensajes.jspf" %>

                <form action="${pageContext.request.contextPath}/login" method="post" class="needs-validation" novalidate>
                    <div class="mb-3">
                        <label for="username" class="form-label">Usuario</label>
                        <input type="text" id="username" name="username" class="form-control" maxlength="30"
                               value="<c:out value='${username}'/>" required autofocus autocomplete="username">
                        <div class="invalid-feedback">Ingrese su usuario.</div>
                    </div>
                    <div class="mb-4">
                        <label for="password" class="form-label">Contraseña</label>
                        <input type="password" id="password" name="password" class="form-control"
                               required autocomplete="current-password">
                        <div class="invalid-feedback">Ingrese su contraseña.</div>
                    </div>
                    <button type="submit" class="btn btn-primario w-100">
                        <i class="bi bi-box-arrow-in-right"></i> Ingresar
                    </button>
                </form>
            </div>
        </div>
    </div>
</main>
<%@ include file="/WEB-INF/views/comun/pie.jspf" %>
