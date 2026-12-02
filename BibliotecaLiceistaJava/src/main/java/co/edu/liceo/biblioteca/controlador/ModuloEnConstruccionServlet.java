package co.edu.liceo.biblioteca.controlador;

import co.edu.liceo.biblioteca.util.ParametrosSolicitud;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * Opciones del menú que se codifican en evidencias posteriores (préstamos, devoluciones,
 * reservas, reportes...). Muestra una página informativa dentro del mismo panel.
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "ModuloEnConstruccionServlet", urlPatterns = "/admin/modulo")
public class ModuloEnConstruccionServlet extends HttpServlet {

    private static final Map<String, String> NOMBRES_MODULOS = Map.of(
            "prestamos", "Préstamos",
            "devoluciones", "Devoluciones",
            "reservas", "Reservas",
            "reportes", "Reportes y Estadísticas",
            "notificaciones", "Notificaciones",
            "configuracion", "Configuración",
            "perfil", "Perfil");

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String claveModulo = ParametrosSolicitud.obtenerTexto(solicitud, "nombre");
        if (!NOMBRES_MODULOS.containsKey(claveModulo)) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        solicitud.setAttribute("menuActivo", claveModulo);
        solicitud.setAttribute("nombreModulo", NOMBRES_MODULOS.get(claveModulo));
        solicitud.getRequestDispatcher("/WEB-INF/jsp/admin/moduloEnConstruccion.jsp").forward(solicitud, respuesta);
    }
}
