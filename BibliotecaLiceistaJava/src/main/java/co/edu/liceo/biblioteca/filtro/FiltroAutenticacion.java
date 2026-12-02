package co.edu.liceo.biblioteca.filtro;

import co.edu.liceo.biblioteca.controlador.LoginServlet;
import co.edu.liceo.biblioteca.modelo.Usuario;
import co.edu.liceo.biblioteca.util.RolesUsuario;
import co.edu.liceo.biblioteca.util.TokenSeguridad;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Protege las rutas del panel de administrador: exige sesión iniciada y rol Administrador.
 * Equivale a {@code [Authorize(Roles = "Administrador")]} del proyecto anterior.
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebFilter(filterName = "FiltroAutenticacion", urlPatterns = {"/admin/*", "/libros/*"})
public class FiltroAutenticacion extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        HttpSession sesion = solicitud.getSession(false);
        Usuario usuarioSesion = sesion == null
                ? null
                : (Usuario) sesion.getAttribute(LoginServlet.ATRIBUTO_USUARIO_SESION);

        if (usuarioSesion == null) {
            respuesta.sendRedirect(solicitud.getContextPath() + "/login");
            return;
        }
        if (!RolesUsuario.ADMINISTRADOR.equals(usuarioSesion.getNombreTipoUsuario())) {
            respuesta.sendRedirect(solicitud.getContextPath() + "/acceso-denegado");
            return;
        }

        // Evita que el navegador muestre páginas del panel desde la caché después de cerrar sesión
        respuesta.setHeader("Cache-Control", "no-store");
        TokenSeguridad.obtenerOCrear(sesion);
        cadena.doFilter(solicitud, respuesta);
    }
}
