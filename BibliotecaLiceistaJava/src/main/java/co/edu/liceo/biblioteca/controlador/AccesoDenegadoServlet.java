package co.edu.liceo.biblioteca.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Página que se muestra cuando el rol del usuario no tiene permiso para la ruta solicitada.
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "AccesoDenegadoServlet", urlPatterns = "/acceso-denegado")
public class AccesoDenegadoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        solicitud.getRequestDispatcher("/WEB-INF/jsp/accesoDenegado.jsp").forward(solicitud, respuesta);
    }
}
