<%-- Página de bienvenida: solo redirige al panel de inicio (como el index.jsp del laboratorio S8).
     Si no hay sesión, AutenticacionFilter lo enviará al login. --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:redirect url="/inicio"/>
