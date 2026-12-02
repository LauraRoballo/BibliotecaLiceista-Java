<%-- Página de error 404 --%>
<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>No encontrado</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/navbar.jspf" %>

<main>
    <p role="alert" class="text-center mt-5">
        Lo sentimos, no se encontró la página solicitada.
    </p>
    <p class="text-center">
        <a href="${pageContext.request.contextPath}/login" class="linkBiblioteca">Volver al inicio</a>
    </p>
</main>

<%@ include file="/WEB-INF/jsp/comun/footer.jspf" %>
</body>
</html>
