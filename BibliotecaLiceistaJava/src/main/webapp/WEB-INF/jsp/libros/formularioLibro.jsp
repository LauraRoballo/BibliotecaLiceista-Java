<%-- Gestión de Libros: INSERTAR y ACTUALIZAR con un solo formulario.
     Si el libro tiene id es edición; si no, es registro. Mismo diseño de Crear/Editar.cshtml. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="esEdicion" value="${libro.idLibro > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <title>${esEdicion ? 'Editar libro' : 'Registrar libro'} · Administrador</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/panelInicio.jspf" %>

<div class="panel-titulo">
    <h2><i class="bi bi-journal-bookmark"></i> ${esEdicion ? 'Editar libro' : 'Registrar libro'}</h2>
</div>

<div class="panel-card">
    <%-- Método POST: los datos viajan en el cuerpo de la petición, no en la URL --%>
    <form method="post" action="${raiz}/libros/${esEdicion ? 'editar' : 'crear'}">
        <input type="hidden" name="tokenSeguridad" value="${sessionScope.tokenSeguridad}" />
        <c:if test="${esEdicion}">
            <input type="hidden" name="idLibro" value="${libro.idLibro}" />
        </c:if>

        <c:if test="${not empty listaErrores}">
            <div class="text-danger mb-3">
                <c:forEach var="error" items="${listaErrores}">
                    <div><c:out value="${error}" /></div>
                </c:forEach>
            </div>
        </c:if>

        <div class="row g-3">
            <div class="col-md-8">
                <label for="titulo" class="form-label">Título *</label>
                <input type="text" id="titulo" name="titulo" class="form-control"
                       value="${fn:escapeXml(libro.titulo)}" maxlength="200" required />
            </div>

            <div class="col-md-4">
                <label for="isbn" class="form-label">ISBN</label>
                <input type="text" id="isbn" name="isbn" class="form-control" maxlength="20"
                       value="${fn:escapeXml(libro.isbn)}" />
            </div>

            <div class="col-md-4">
                <label for="idEditorial" class="form-label">Editorial *</label>
                <select id="idEditorial" name="idEditorial" class="form-select" required>
                    <option value="0">Seleccione...</option>
                    <c:forEach var="editorial" items="${listaEditoriales}">
                        <option value="${editorial.idEditorial}" ${editorial.idEditorial == libro.idEditorial ? 'selected' : ''}>
                            <c:out value="${editorial.nombreEditorial}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-4">
                <label for="idCategoria" class="form-label">Categoría *</label>
                <select id="idCategoria" name="idCategoria" class="form-select" required>
                    <option value="0">Seleccione...</option>
                    <c:forEach var="categoria" items="${listaCategorias}">
                        <option value="${categoria.idCategoria}" ${categoria.idCategoria == libro.idCategoria ? 'selected' : ''}>
                            <c:out value="${categoria.nombreCategoria}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-4">
                <label for="idEstadoLibro" class="form-label">Estado *</label>
                <select id="idEstadoLibro" name="idEstadoLibro" class="form-select" required>
                    <option value="0">Seleccione...</option>
                    <c:forEach var="estado" items="${listaEstados}">
                        <option value="${estado.idEstadoLibro}" ${estado.idEstadoLibro == libro.idEstadoLibro ? 'selected' : ''}>
                            <c:out value="${estado.nombreEstado}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="col-md-4">
                <label for="edicion" class="form-label">Edición</label>
                <input type="text" id="edicion" name="edicion" class="form-control" maxlength="50"
                       value="${fn:escapeXml(libro.edicion)}" />
            </div>

            <div class="col-md-4">
                <label for="anioPublicacion" class="form-label">Año de publicación</label>
                <input type="number" id="anioPublicacion" name="anioPublicacion" class="form-control"
                       value="${libro.anioPublicacion}" min="1000" max="2100" />
            </div>

            <div class="col-12">
                <label for="descripcion" class="form-label">Descripción</label>
                <textarea id="descripcion" name="descripcion" class="form-control" rows="3"><c:out value="${libro.descripcion}" /></textarea>
            </div>
        </div>

        <div class="mt-4">
            <button type="submit" class="btn botonPrincipal">
                <i class="bi bi-check-lg"></i> ${esEdicion ? 'Guardar cambios' : 'Guardar'}
            </button>
            <a href="${raiz}/libros" class="btn btn-outline-secondary">Cancelar</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/comun/panelFin.jspf" %>
</body>
</html>
