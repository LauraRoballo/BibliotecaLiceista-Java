<%-- Página para roles sin permiso (equivale a AccesoDenegado.razor) --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Acceso denegado</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/navbar.jspf" %>

<main>
    <div class="container my-5 text-center">
        <h2>Acceso denegado</h2>
        <p class="textoAuth">Su rol no tiene permiso para ver esta página.</p>
        <a href="${pageContext.request.contextPath}/cerrar-sesion" class="linkBiblioteca">Volver al inicio de sesión</a>
    </div>
</main>

<%@ include file="/WEB-INF/jsp/comun/footer.jspf" %>
</body>
</html>
