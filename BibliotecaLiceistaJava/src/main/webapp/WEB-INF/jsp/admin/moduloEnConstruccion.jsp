<%-- Opciones del menú que se codifican en las siguientes evidencias --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title><c:out value="${nombreModulo}" /> · Administrador</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/panelInicio.jspf" %>

<div class="panel-titulo">
    <h2><i class="bi bi-tools"></i> <c:out value="${nombreModulo}" /></h2>
</div>

<div class="panel-card text-center">
    <p class="mb-1">Este módulo se encuentra en construcción.</p>
    <p class="text-muted mb-0">En esta evidencia están codificados los módulos de Gestión de Usuarios y Gestión de Libros.</p>
</div>

<%@ include file="/WEB-INF/jsp/comun/panelFin.jspf" %>
</body>
</html>
