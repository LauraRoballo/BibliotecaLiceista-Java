<%-- Gestión de Usuarios: INSERTAR. Mismo diseño de Registro.razor (RF-001: solo el administrador crea cuentas). --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Crear usuario</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/navbar.jspf" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />

<main>
<div class="login-page">
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-lg-8">

                <form method="post" action="${raiz}/admin/usuarios/crear" class="formRegistro">
                    <input type="hidden" name="tokenSeguridad" value="${sessionScope.tokenSeguridad}" />

                    <div class="card cardRegistro shadow">
                        <div class="card-body">

                            <img src="${raiz}/img/usuario.png" class="iconoPagina" alt="Usuario" />

                            <h2 class="text-center mb-4">Crear usuario</h2>

                            <div class="row g-3">

                                <!-- Nombre -->
                                <div class="col-md-6">
                                    <label for="nombre" class="form-label">Nombre</label>
                                    <input type="text" class="form-control" id="nombre" name="nombre" maxlength="100"
                                           value="${fn:escapeXml(usuario.nombre)}" placeholder="Ingrese su nombre" required />
                                </div>

                                <!-- Apellido -->
                                <div class="col-md-6">
                                    <label for="apellido" class="form-label">Apellido</label>
                                    <input type="text" class="form-control" id="apellido" name="apellido" maxlength="100"
                                           value="${fn:escapeXml(usuario.apellido)}" placeholder="Ingrese su apellido" required />
                                </div>

                                <!-- Teléfono -->
                                <div class="col-md-6">
                                    <label for="telefono" class="form-label">Teléfono</label>
                                    <input type="text" class="form-control" id="telefono" name="telefono" maxlength="20"
                                           value="${fn:escapeXml(usuario.telefono)}" placeholder="Ingrese su teléfono" />
                                </div>

                                <!-- Tipo -->
                                <div class="col-md-6">
                                    <label for="tipoUsuario" class="form-label">Tipo de usuario</label>
                                    <select class="form-select" id="tipoUsuario" name="idTipoUsuario">
                                        <option value="0">Seleccione...</option>
                                        <c:forEach var="tipoUsuario" items="${listaTiposUsuario}">
                                            <option value="${tipoUsuario.idTipoUsuario}"
                                                ${tipoUsuario.idTipoUsuario == usuario.idTipoUsuario ? 'selected' : ''}>
                                                <c:out value="${tipoUsuario.nombreTipo}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <!-- Correo -->
                                <div class="col-md-6">
                                    <label for="correoInstitucional" class="form-label">Correo institucional</label>
                                    <input type="email" class="form-control" id="correoInstitucional" name="correo" maxlength="150"
                                           value="${fn:escapeXml(usuario.correo)}" placeholder="Ingrese el correo institucional" required />
                                </div>

                                <!-- Contraseña -->
                                <div class="col-md-6">
                                    <label for="contrasenia" class="form-label">Contraseña</label>
                                    <input type="password" class="form-control" id="contrasenia" name="contrasenia"
                                           minlength="8" placeholder="Ingrese una contraseña" required />
                                </div>

                            </div>

                            <c:if test="${not empty listaErrores}">
                                <div class="alert alert-danger mt-3">
                                    <c:forEach var="error" items="${listaErrores}">
                                        <div><c:out value="${error}" /></div>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <div class="text-center mt-4">
                                <button class="btn botonPrincipal" type="submit">
                                    Crear usuario
                                </button>
                            </div>

                            <a href="${raiz}/admin/usuarios" class="linkBiblioteca">
                                Volver a Gestión de Usuarios
                            </a>

                        </div>
                    </div>
                </form>

            </div>
        </div>
    </div>
</div>
</main>

<%@ include file="/WEB-INF/jsp/comun/footer.jspf" %>
</body>
</html>
