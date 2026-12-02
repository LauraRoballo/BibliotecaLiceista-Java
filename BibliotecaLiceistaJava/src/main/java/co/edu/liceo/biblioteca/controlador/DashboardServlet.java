package co.edu.liceo.biblioteca.controlador;

import co.edu.liceo.biblioteca.dao.LibroDAO;
import co.edu.liceo.biblioteca.dao.UsuarioDAO;
import co.edu.liceo.biblioteca.util.MensajesFlash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Dashboard del administrador: muestra el total de libros y de usuarios leídos de la base de datos.
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "DashboardServlet", urlPatterns = "/admin/dashboard")
public class DashboardServlet extends HttpServlet {

    private final LibroDAO libroDAO = new LibroDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        MensajesFlash.trasladarAPeticion(solicitud);
        try {
            solicitud.setAttribute("totalLibros", libroDAO.contar());
            solicitud.setAttribute("totalUsuarios", usuarioDAO.contar());
        } catch (SQLException error) {
            log("Error al consultar los totales del dashboard", error);
            solicitud.setAttribute("mensajeError", "No fue posible consultar la base de datos.");
        }
        solicitud.setAttribute("menuActivo", "dashboard");
        solicitud.getRequestDispatcher("/WEB-INF/jsp/admin/dashboard.jsp").forward(solicitud, respuesta);
    }
}
