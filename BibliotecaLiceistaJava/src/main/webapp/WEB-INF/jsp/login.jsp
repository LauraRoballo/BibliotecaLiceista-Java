<%-- Inicio de sesión (RF-003). Mismo diseño de Login.razor. --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Login</title>
    <%@ include file="/WEB-INF/jsp/comun/cabeceraHtml.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/navbar.jspf" %>

<main>
    <div class="login-page">

        <!-- Inicio de sesión -->
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-md-5">
                    <div class="card cardLogin shadow">
                        <div class="card-body">
                            <h2 class="card-title">Iniciar sesión</h2>

                            <form method="post" action="${pageContext.request.contextPath}/login" class="login" novalidate>

                                <label for="correoInstitucional">Correo institucional:</label>
                                <input class="form-control" type="email" id="correoInstitucional" name="correo"
                                       value="<c:out value='${correo}' />" placeholder="Ingrese su correo institucional" required />

                                <label for="contrasenia">Contraseña:</label>
                                <input class="form-control" type="password" id="contrasenia" name="contrasenia"
                                       placeholder="Ingrese su contraseña" required />

                                <c:if test="${not empty errorValidacion}">
                                    <p class="text-danger"><c:out value="${errorValidacion}" /></p>
                                </c:if>

                                <div class="text-center">
                                    <button class="btn botonPrincipal" type="submit">
                                        Iniciar sesión
                                    </button>
                                </div>
                            </form>

                            <a href="#" class="linkBiblioteca">
                                ¿Olvidó su contraseña?
                            </a>
                            <a href="#" class="linkBiblioteca">
                                Información de la biblioteca
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>

    </div>

    <c:if test="${credencialesIncorrectas}">
        <!-- Alerta de credenciales incorrectas -->
        <div class="alertaBiblioteca" id="alertaError">

            <div class="alertaIcono">
                <img src="${pageContext.request.contextPath}/img/exclamacion.png" alt="Error" />
            </div>

            <div class="alertaMensaje">
                <h5>Credenciales incorrectas</h5>
                <p>
                    El correo institucional o la contraseña son incorrectos.
                    Inténtelo nuevamente.
                </p>
            </div>

            <button class="btn-close" onclick="cerrarAlerta()"></button>

        </div>
    </c:if>
</main>

<%@ include file="/WEB-INF/jsp/comun/footer.jspf" %>
</body>
</html>
