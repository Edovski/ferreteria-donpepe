<%-- Página de error 500: no usa los fragmentos comunes para que se muestre aunque falle otra parte. --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error del sistema</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css"
          integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.min.css"
          integrity="sha384-CK2SzKma4jA5H/MXDUU7i1TqZlCFaD4T01vtyDFvPlD97JQyS+IsSh1nI2EFbpyk" crossorigin="anonymous">
    <link rel="stylesheet" href="<c:url value='/assets/css/estilos.css'/>">
</head>
<body>
<main class="container py-5">
    <div class="pagina-error text-center">
        <i class="bi bi-exclamation-octagon"></i>
        <h1 class="h3 mt-3">Ocurrió un error en el sistema</h1>
        <p class="text-secondary">Intente nuevamente en unos momentos. Si el problema continúa, avise al administrador.</p>
        <a class="btn btn-primario" href="<c:url value='/inicio'/>"><i class="bi bi-house"></i> Ir al inicio</a>
    </div>
</main>
</body>
</html>
