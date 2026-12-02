<%-- Gestión de Usuarios: CONSULTAR, ACTUALIZAR y ELIMINAR. Mismo diseño de Admin/Usuarios.razor. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Gestión de Usuarios · Administrador</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/panelInicio.jspf" %>

<div class="panel-titulo">
    <h2><i class="bi bi-people"></i> Gestión de Usuarios</h2>
    <a href="${raiz}/admin/usuarios/crear" class="btn botonPrincipal"><i class="bi bi-person-plus"></i> Registrar Usuario</a>
</div>

<%-- Tarjeta de edición: aparece al pulsar el lápiz de una fila (?editar=id) --%>
<c:if test="${not empty usuarioEditando}">
    <div class="panel-card mb-3">
        <h5>Editar usuario</h5>

        <c:forEach var="error" items="${listaErroresEdicion}">
            <div class="text-danger"><c:out value="${error}" /></div>
        </c:forEach>

        <%-- Método POST: actualizar modifica datos, por eso no viaja en la URL --%>
        <form method="post" action="${raiz}/admin/usuarios/editar">
            <input type="hidden" name="tokenSeguridad" value="${sessionScope.tokenSeguridad}" />
            <input type="hidden" name="idUsuario" value="${usuarioEditando.idUsuario}" />
            <div class="row g-3">
                <div class="col-md-6">
                    <label for="nombre" class="form-label">Nombre</label>
                    <input type="text" id="nombre" name="nombre" class="form-control" maxlength="100"
                           value="${fn:escapeXml(usuarioEditando.nombre)}" required />
                </div>
                <div class="col-md-6">
                    <label for="apellido" class="form-label">Apellido</label>
                    <input type="text" id="apellido" name="apellido" class="form-control" maxlength="100"
                           value="${fn:escapeXml(usuarioEditando.apellido)}" required />
                </div>
                <div class="col-md-6">
                    <label for="correo" class="form-label">Correo institucional</label>
                    <input type="email" id="correo" name="correo" class="form-control" maxlength="150"
                           value="${fn:escapeXml(usuarioEditando.correo)}" required />
                </div>
                <div class="col-md-6">
                    <label for="telefono" class="form-label">Teléfono</label>
                    <input type="text" id="telefono" name="telefono" class="form-control" maxlength="20"
                           value="${fn:escapeXml(usuarioEditando.telefono)}" />
                </div>
                <div class="col-md-6">
                    <label for="idTipoUsuario" class="form-label">Tipo de usuario</label>
                    <select id="idTipoUsuario" name="idTipoUsuario" class="form-select">
                        <c:forEach var="tipoUsuario" items="${listaTiposUsuario}">
                            <option value="${tipoUsuario.idTipoUsuario}"
                                ${tipoUsuario.idTipoUsuario == usuarioEditando.idTipoUsuario ? 'selected' : ''}>
                                <c:out value="${tipoUsuario.nombreTipo}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="mt-3">
                <button type="submit" class="btn botonPrincipal">Guardar cambios</button>
                <a href="${raiz}/admin/usuarios" class="btn btn-outline-secondary">Cancelar</a>
            </div>
        </form>
    </div>
</c:if>

<div class="panel-card">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <h5 class="mb-0">Usuarios registrados (${fn:length(listaUsuarios)})</h5>

        <%-- Método GET: el texto de búsqueda viaja en la URL → /admin/usuarios?busqueda=... --%>
        <form method="get" action="${raiz}/admin/usuarios" class="d-flex gap-2">
            <input type="search" name="busqueda" class="form-control panel-busqueda" style="margin-bottom:0;"
                   value="${fn:escapeXml(busqueda)}" placeholder="Buscar por nombre o correo..." />
            <button type="submit" class="btn btn-outline-secondary"><i class="bi bi-search"></i> Buscar</button>
            <c:if test="${not empty busqueda}">
                <a href="${raiz}/admin/usuarios" class="btn btn-outline-secondary">Limpiar</a>
            </c:if>
        </form>
    </div>
    <div class="table-responsive">
        <table class="table">
            <thead>
                <tr>
                    <th>Nombre</th>
                    <th>Correo institucional</th>
                    <th>Teléfono</th>
                    <th>Tipo de usuario</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="usuario" items="${listaUsuarios}">
                    <tr>
                        <td><c:out value="${usuario.nombreCompleto}" /></td>
                        <td><c:out value="${usuario.correo}" /></td>
                        <td><c:out value="${usuario.telefono}" /></td>
                        <td><c:out value="${usuario.nombreTipoUsuario}" /></td>
                        <td class="text-end text-nowrap">
                            <a href="${raiz}/admin/usuarios?editar=${usuario.idUsuario}" class="btn btn-sm btn-outline-secondary" title="Editar">
                                <i class="bi bi-pencil"></i>
                            </a>
                            <form method="post" action="${raiz}/admin/usuarios/eliminar" class="d-inline"
                                  onsubmit="return confirm('¿Desea eliminar este usuario?');">
                                <input type="hidden" name="tokenSeguridad" value="${sessionScope.tokenSeguridad}" />
                                <input type="hidden" name="idUsuario" value="${usuario.idUsuario}" />
                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Eliminar">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty listaUsuarios}">
                    <tr>
                        <td colspan="5" class="text-center text-muted">No hay usuarios para mostrar.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/comun/panelFin.jspf" %>
</body>
</html>
