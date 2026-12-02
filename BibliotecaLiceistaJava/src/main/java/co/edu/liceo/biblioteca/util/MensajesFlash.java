package co.edu.liceo.biblioteca.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Mensajes que sobreviven a una redirección (patrón Post-Redirect-Get).
 * Se guardan en la sesión y se muestran una sola vez. Equivale a {@code TempData} de .NET.
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class MensajesFlash {

    private static final String CLAVE_EXITO = "mensajeExito";
    private static final String CLAVE_ERROR = "mensajeError";

    private MensajesFlash() {
    }

    public static void guardarExito(HttpServletRequest solicitud, String mensaje) {
        solicitud.getSession().setAttribute(CLAVE_EXITO, mensaje);
    }

    public static void guardarError(HttpServletRequest solicitud, String mensaje) {
        solicitud.getSession().setAttribute(CLAVE_ERROR, mensaje);
    }

    /** Pasa los mensajes de la sesión a la petición actual y los borra de la sesión. */
    public static void trasladarAPeticion(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion == null) {
            return;
        }
        moverAtributo(sesion, solicitud, CLAVE_EXITO);
        moverAtributo(sesion, solicitud, CLAVE_ERROR);
    }

    private static void moverAtributo(HttpSession sesion, HttpServletRequest solicitud, String clave) {
        Object valor = sesion.getAttribute(clave);
        if (valor != null) {
            solicitud.setAttribute(clave, valor);
            sesion.removeAttribute(clave);
        }
    }
}
