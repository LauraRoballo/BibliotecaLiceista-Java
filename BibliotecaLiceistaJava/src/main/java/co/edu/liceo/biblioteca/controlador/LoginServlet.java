package co.edu.liceo.biblioteca.controlador;

import co.edu.liceo.biblioteca.dao.UsuarioDAO;
import co.edu.liceo.biblioteca.modelo.Usuario;
import co.edu.liceo.biblioteca.util.CifradorContrasenia;
import co.edu.liceo.biblioteca.util.ParametrosSolicitud;
import co.edu.liceo.biblioteca.util.RolesUsuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Inicio de sesión (RF-003). Valida el correo institucional y la contraseña contra la base
 * de datos y redirige al panel que corresponde al rol del usuario.
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"", "/login"})
public class LoginServlet extends HttpServlet {

    public static final String ATRIBUTO_USUARIO_SESION = "usuarioSesion";

    private static final String VISTA_LOGIN = "/WEB-INF/jsp/login.jsp";
    private static final int MINUTOS_SESION = 8 * 60;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // GET /login → muestra el formulario
    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        solicitud.getRequestDispatcher(VISTA_LOGIN).forward(solicitud, respuesta);
    }

    // POST /login → valida las credenciales
    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String correo = ParametrosSolicitud.obtenerTexto(solicitud, "correo");
        String contrasenia = solicitud.getParameter("contrasenia");
        solicitud.setAttribute("correo", correo);

        if (correo.isEmpty() || contrasenia == null || contrasenia.isEmpty()) {
            solicitud.setAttribute("errorValidacion", "Ingrese el correo institucional y la contraseña.");
            solicitud.getRequestDispatcher(VISTA_LOGIN).forward(solicitud, respuesta);
            return;
        }

        try {
            Usuario usuario = usuarioDAO.consultarPorCorreo(correo);

            if (usuario == null || !CifradorContrasenia.verificar(contrasenia, usuario.getContrasenia())) {
                solicitud.setAttribute("credencialesIncorrectas", true);
                solicitud.getRequestDispatcher(VISTA_LOGIN).forward(solicitud, respuesta);
                return;
            }

            // Se cambia la sesión al autenticarse para evitar fijación de sesión
            HttpSession sesionAnterior = solicitud.getSession(false);
            if (sesionAnterior != null) {
                sesionAnterior.invalidate();
            }
            HttpSession sesion = solicitud.getSession(true);
            usuario.setContrasenia(null);                       // no se guarda el hash en la sesión
            sesion.setAttribute(ATRIBUTO_USUARIO_SESION, usuario);
            sesion.setMaxInactiveInterval(MINUTOS_SESION * 60);

            respuesta.sendRedirect(solicitud.getContextPath() + obtenerPanelPorRol(usuario.getNombreTipoUsuario()));
        } catch (SQLException error) {
            log("Error al iniciar sesión", error);
            solicitud.setAttribute("errorValidacion", "No fue posible conectarse con la base de datos.");
            solicitud.getRequestDispatcher(VISTA_LOGIN).forward(solicitud, respuesta);
        }
    }

    private String obtenerPanelPorRol(String nombreRol) {
        if (RolesUsuario.ADMINISTRADOR.equals(nombreRol)) {
            return "/admin/dashboard";
        }
        // Los paneles de Bibliotecario y Alumno/Docente se codifican en las siguientes evidencias
        return "/acceso-denegado";
    }
}
