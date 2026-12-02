package co.edu.liceo.biblioteca.controlador;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Cierra la sesión del usuario y vuelve al inicio de sesión.
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "CerrarSesionServlet", urlPatterns = "/cerrar-sesion")
public class CerrarSesionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        respuesta.sendRedirect(solicitud.getContextPath() + "/login");
    }
}
