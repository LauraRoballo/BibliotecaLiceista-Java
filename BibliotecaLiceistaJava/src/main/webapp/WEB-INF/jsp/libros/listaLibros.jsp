<%-- Gestión de Libros: CONSULTAR y ELIMINAR. Mismo diseño de Views/Libros/Index.cshtml. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Gestión de Libros · Administrador</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/panelInicio.jspf" %>

<div class="panel-titulo">
    <h2><i class="bi bi-journal-bookmark"></i> Gestión de Libros</h2>
    <a href="${raiz}/libros/crear" class="btn botonPrincipal"><i class="bi bi-plus-lg"></i> Registrar Libro</a>
</div>

<div class="panel-card">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <h5 class="mb-0">Catálogo (${fn:length(listaLibros)})</h5>

        <%-- Método GET: el texto viaja en la URL → /libros?busqueda=... --%>
        <form method="get" action="${raiz}/libros" class="d-flex gap-2">
            <input type="search" name="busqueda" class="form-control panel-busqueda" style="margin-bottom:0;"
                   value="${fn:escapeXml(busqueda)}" placeholder="Buscar por título o ISBN..." />
            <button type="submit" class="btn btn-outline-secondary"><i class="bi bi-search"></i> Buscar</button>
            <c:if test="${not empty busqueda}">
                <a href="${raiz}/libros" class="btn btn-outline-secondary">Limpiar</a>
            </c:if>
        </form>
    </div>

    <div class="table-responsive">
        <table class="table">
            <thead>
                <tr>
                    <th>Título</th>
                    <th>ISBN</th>
                    <th>Editorial</th>
                    <th>Categoría</th>
                    <th>Año</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="libro" items="${listaLibros}">
                    <tr>
                        <td><c:out value="${libro.titulo}" /></td>
                        <td><c:out value="${libro.isbn}" /></td>
                        <td><c:out value="${libro.nombreEditorial}" /></td>
                        <td><c:out value="${libro.nombreCategoria}" /></td>
                        <td><c:out value="${libro.anioPublicacion}" /></td>
                        <td><span class="badge bg-secondary"><c:out value="${libro.nombreEstadoLibro}" /></span></td>
                        <td class="text-end text-nowrap">
                            <a href="${raiz}/libros/editar?id=${libro.idLibro}" class="btn btn-sm btn-outline-secondary" title="Editar">
                                <i class="bi bi-pencil"></i>
                            </a>

                            <%-- Método POST: eliminar modifica datos, por eso no se hace con GET --%>
                            <form method="post" action="${raiz}/libros/eliminar" class="d-inline"
                                  onsubmit="return confirm('¿Desea eliminar este libro?');">
                                <input type="hidden" name="tokenSeguridad" value="${sessionScope.tokenSeguridad}" />
                                <input type="hidden" name="idLibro" value="${libro.idLibro}" />
                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Eliminar">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty listaLibros}">
                    <tr>
                        <td colspan="7" class="text-center text-muted">
                            <c:choose>
                                <c:when test="${empty busqueda}">No hay libros registrados.</c:when>
                                <c:otherwise>No se encontraron libros para "<c:out value='${busqueda}' />".</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/comun/panelFin.jspf" %>
</body>
</html>
