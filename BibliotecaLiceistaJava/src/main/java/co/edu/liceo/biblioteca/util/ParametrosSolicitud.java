package co.edu.liceo.biblioteca.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Lectura segura de los parámetros que llegan en la petición HTTP ({@code request.getParameter}).
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class ParametrosSolicitud {

    private ParametrosSolicitud() {
    }

    /** Devuelve el texto sin espacios al inicio y al final, o cadena vacía si no llegó. */
    public static String obtenerTexto(HttpServletRequest solicitud, String nombreParametro) {
        String valor = solicitud.getParameter(nombreParametro);
        return valor == null ? "" : valor.trim();
    }

    /** Devuelve el número entero, o {@code 0} si no llegó o no es un número. */
    public static int obtenerEntero(HttpServletRequest solicitud, String nombreParametro) {
        Integer valor = obtenerEnteroOpcional(solicitud, nombreParametro);
        return valor == null ? 0 : valor;
    }

    /** Devuelve el número entero, o {@code null} si el campo llegó vacío o no es un número. */
    public static Integer obtenerEnteroOpcional(HttpServletRequest solicitud, String nombreParametro) {
        String valor = obtenerTexto(solicitud, nombreParametro);
        if (valor.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException error) {
            return null;
        }
    }
}
