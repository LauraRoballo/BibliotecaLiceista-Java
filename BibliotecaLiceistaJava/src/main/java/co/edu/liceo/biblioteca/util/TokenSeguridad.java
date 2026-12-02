package co.edu.liceo.biblioteca.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Token anti-falsificación (CSRF) para los formularios POST.
 *
 * <p>Se genera un valor aleatorio por sesión; cada formulario lo envía en el campo oculto
 * {@code tokenSeguridad} y el servlet lo compara antes de insertar, actualizar o eliminar.
 * Equivale a {@code @Html.AntiForgeryToken()} del proyecto anterior.</p>
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class TokenSeguridad {

    public static final String NOMBRE_ATRIBUTO = "tokenSeguridad";

    private static final SecureRandom GENERADOR_ALEATORIO = new SecureRandom();

    private TokenSeguridad() {
    }

    /** Crea el token de la sesión si todavía no existe y lo devuelve. */
    public static String obtenerOCrear(HttpSession sesion) {
        String token = (String) sesion.getAttribute(NOMBRE_ATRIBUTO);
        if (token == null) {
            byte[] bytesAleatorios = new byte[32];
            GENERADOR_ALEATORIO.nextBytes(bytesAleatorios);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytesAleatorios);
            sesion.setAttribute(NOMBRE_ATRIBUTO, token);
        }
        return token;
    }

    /** Verifica que el token enviado en el formulario sea el mismo de la sesión. */
    public static boolean esValido(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion == null) {
            return false;
        }
        String tokenSesion = (String) sesion.getAttribute(NOMBRE_ATRIBUTO);
        String tokenFormulario = solicitud.getParameter(NOMBRE_ATRIBUTO);
        if (tokenSesion == null || tokenFormulario == null) {
            return false;
        }
        return MessageDigest.isEqual(
                tokenSesion.getBytes(StandardCharsets.UTF_8),
                tokenFormulario.getBytes(StandardCharsets.UTF_8));
    }
}
