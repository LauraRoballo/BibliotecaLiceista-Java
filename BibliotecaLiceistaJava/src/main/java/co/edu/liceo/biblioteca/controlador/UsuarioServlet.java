package co.edu.liceo.biblioteca.controlador;

import co.edu.liceo.biblioteca.dao.CatalogoDAO;
import co.edu.liceo.biblioteca.dao.UsuarioDAO;
import co.edu.liceo.biblioteca.modelo.Usuario;
import co.edu.liceo.biblioteca.util.ErroresBaseDatos;
import co.edu.liceo.biblioteca.util.MensajesFlash;
import co.edu.liceo.biblioteca.util.ParametrosSolicitud;
import co.edu.liceo.biblioteca.util.TokenSeguridad;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Gestión de Usuarios del administrador (RF-001 y RF-008): CRUD completo sobre la tabla Usuario.
 *
 * <table>
 *   <caption>Rutas atendidas</caption>
 *   <tr><td>GET  /admin/usuarios</td><td>Consultar (con ?busqueda= y ?editar=id)</td></tr>
 *   <tr><td>GET  /admin/usuarios/crear</td><td>Formulario de registro</td></tr>
 *   <tr><td>POST /admin/usuarios/crear</td><td>Insertar</td></tr>
 *   <tr><td>POST /admin/usuarios/editar</td><td>Actualizar</td></tr>
 *   <tr><td>POST /admin/usuarios/eliminar</td><td>Eliminar</td></tr>
 * </table>
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "UsuarioServlet", urlPatterns = "/admin/usuarios/*")
public class UsuarioServlet extends HttpServlet {

    private static final String VISTA_LISTA = "/WEB-INF/jsp/usuarios/listaUsuarios.jsp";
    private static final String VISTA_REGISTRO = "/WEB-INF/jsp/usuarios/registroUsuario.jsp";
    private static final String RUTA_LISTA = "/admin/usuarios";

    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final int LARGO_MINIMO_CONTRASENIA = 8;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = obtenerAccion(solicitud);
        try {
            if ("crear".equals(accion)) {
                mostrarRegistro(solicitud, respuesta, new Usuario(), new ArrayList<>());
            } else if (accion.isEmpty()) {
                listarUsuarios(solicitud, respuesta);
            } else {
                respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException error) {
            manejarErrorBaseDatos(solicitud, respuesta, error);
        }
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!TokenSeguridad.esValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario vencido. Recargue la página.");
            return;
        }

        String accion = obtenerAccion(solicitud);
        try {
            switch (accion) {
                case "crear":
                    insertarUsuario(solicitud, respuesta);
                    break;
                case "editar":
                    actualizarUsuario(solicitud, respuesta);
                    break;
                case "eliminar":
                    eliminarUsuario(solicitud, respuesta);
                    break;
                default:
                    respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException error) {
            manejarErrorBaseDatos(solicitud, respuesta, error);
        }
    }

    // ---------- CONSULTAR ----------
    private void listarUsuarios(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        String textoBusqueda = ParametrosSolicitud.obtenerTexto(solicitud, "busqueda");
        List<Usuario> listaUsuarios = textoBusqueda.isEmpty()
                ? usuarioDAO.consultarTodos()
                : usuarioDAO.consultarPorNombreOCorreo(textoBusqueda);

        // ?editar=5 abre la tarjeta de edición con los datos del usuario 5
        int idUsuarioEditar = ParametrosSolicitud.obtenerEntero(solicitud, "editar");
        if (idUsuarioEditar > 0 && solicitud.getAttribute("usuarioEditando") == null) {
            solicitud.setAttribute("usuarioEditando", usuarioDAO.consultarPorId(idUsuarioEditar));
        }

        MensajesFlash.trasladarAPeticion(solicitud);
        solicitud.setAttribute("listaUsuarios", listaUsuarios);
        solicitud.setAttribute("listaTiposUsuario", catalogoDAO.consultarTiposUsuario());
        solicitud.setAttribute("busqueda", textoBusqueda);
        solicitud.setAttribute("menuActivo", "usuarios");
        solicitud.getRequestDispatcher(VISTA_LISTA).forward(solicitud, respuesta);
    }

    // ---------- INSERTAR ----------
    private void insertarUsuario(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Usuario nuevoUsuario = leerFormulario(solicitud);
        nuevoUsuario.setContrasenia(solicitud.getParameter("contrasenia"));

        List<String> listaErrores = validarUsuario(nuevoUsuario);
        String contrasenia = nuevoUsuario.getContrasenia();
        if (contrasenia == null || contrasenia.length() < LARGO_MINIMO_CONTRASENIA) {
            listaErrores.add("La contraseña debe tener al menos " + LARGO_MINIMO_CONTRASENIA + " caracteres.");
        }
        if (listaErrores.isEmpty() && usuarioDAO.consultarPorCorreo(nuevoUsuario.getCorreo()) != null) {
            listaErrores.add("Ya existe un usuario registrado con ese correo.");
        }

        if (!listaErrores.isEmpty()) {
            nuevoUsuario.setContrasenia(null);      // la contraseña no se devuelve al formulario
            mostrarRegistro(solicitud, respuesta, nuevoUsuario, listaErrores);
            return;
        }

        usuarioDAO.insertar(nuevoUsuario);
        MensajesFlash.guardarExito(solicitud,
                "El usuario " + nuevoUsuario.getNombreCompleto() + " se registró correctamente.");
        respuesta.sendRedirect(solicitud.getContextPath() + RUTA_LISTA);
    }

    // ---------- ACTUALIZAR ----------
    private void actualizarUsuario(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Usuario usuarioEditado = leerFormulario(solicitud);
        usuarioEditado.setIdUsuario(ParametrosSolicitud.obtenerEntero(solicitud, "idUsuario"));

        List<String> listaErrores = validarUsuario(usuarioEditado);
        if (listaErrores.isEmpty()) {
            Usuario usuarioMismoCorreo = usuarioDAO.consultarPorCorreo(usuarioEditado.getCorreo());
            if (usuarioMismoCorreo != null && usuarioMismoCorreo.getIdUsuario() != usuarioEditado.getIdUsuario()) {
                listaErrores.add("Ya existe otro usuario registrado con ese correo.");
            }
        }

        if (!listaErrores.isEmpty()) {
            solicitud.setAttribute("usuarioEditando", usuarioEditado);
            solicitud.setAttribute("listaErroresEdicion", listaErrores);
            listarUsuarios(solicitud, respuesta);
            return;
        }

        if (usuarioDAO.actualizar(usuarioEditado)) {
            MensajesFlash.guardarExito(solicitud, "Usuario actualizado correctamente.");
        } else {
            MensajesFlash.guardarError(solicitud, "El usuario que intenta actualizar ya no existe.");
        }
        respuesta.sendRedirect(solicitud.getContextPath() + RUTA_LISTA);
    }

    // ---------- ELIMINAR ----------
    private void eliminarUsuario(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, IOException {
        int idUsuario = ParametrosSolicitud.obtenerEntero(solicitud, "idUsuario");
        Usuario usuarioSesion = (Usuario) solicitud.getSession().getAttribute(LoginServlet.ATRIBUTO_USUARIO_SESION);

        if (usuarioSesion != null && usuarioSesion.getIdUsuario() == idUsuario) {
            MensajesFlash.guardarError(solicitud, "No puede eliminar su propia cuenta mientras tiene la sesión abierta.");
        } else {
            try {
                usuarioDAO.eliminar(idUsuario);
                MensajesFlash.guardarExito(solicitud, "Usuario eliminado correctamente.");
            } catch (SQLException error) {
                if (!ErroresBaseDatos.esViolacionLlaveForanea(error)) {
                    throw error;
                }
                MensajesFlash.guardarError(solicitud,
                        "No se puede eliminar: el usuario tiene préstamos, reservas o notificaciones registradas.");
            }
        }
        respuesta.sendRedirect(solicitud.getContextPath() + RUTA_LISTA);
    }

    // ---------- MÉTODOS PRIVADOS DE APOYO ----------
    private void mostrarRegistro(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                 Usuario usuario, List<String> listaErrores)
            throws SQLException, ServletException, IOException {
        solicitud.setAttribute("usuario", usuario);
        solicitud.setAttribute("listaErrores", listaErrores);
        solicitud.setAttribute("listaTiposUsuario", catalogoDAO.consultarTiposUsuario());
        solicitud.getRequestDispatcher(VISTA_REGISTRO).forward(solicitud, respuesta);
    }

    private Usuario leerFormulario(HttpServletRequest solicitud) {
        Usuario usuario = new Usuario();
        usuario.setNombre(ParametrosSolicitud.obtenerTexto(solicitud, "nombre"));
        usuario.setApellido(ParametrosSolicitud.obtenerTexto(solicitud, "apellido"));
        usuario.setCorreo(ParametrosSolicitud.obtenerTexto(solicitud, "correo").toLowerCase());
        usuario.setTelefono(ParametrosSolicitud.obtenerTexto(solicitud, "telefono"));
        usuario.setIdTipoUsuario(ParametrosSolicitud.obtenerEntero(solicitud, "idTipoUsuario"));
        return usuario;
    }

    private List<String> validarUsuario(Usuario usuario) {
        List<String> listaErrores = new ArrayList<>();
        if (usuario.getNombre().isEmpty()) {
            listaErrores.add("El nombre es obligatorio.");
        }
        if (usuario.getApellido().isEmpty()) {
            listaErrores.add("El apellido es obligatorio.");
        }
        if (!PATRON_CORREO.matcher(usuario.getCorreo()).matches()) {
            listaErrores.add("Ingrese un correo institucional válido.");
        }
        if (usuario.getIdTipoUsuario() <= 0) {
            listaErrores.add("Seleccione el tipo de usuario.");
        }
        return listaErrores;
    }

    private String obtenerAccion(HttpServletRequest solicitud) {
        String rutaAdicional = solicitud.getPathInfo();          // "/crear", "/editar", null...
        return rutaAdicional == null ? "" : rutaAdicional.replace("/", "");
    }

    private void manejarErrorBaseDatos(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                       SQLException error) throws IOException {
        log("Error de base de datos en Gestión de Usuarios", error);
        MensajesFlash.guardarError(solicitud, "Ocurrió un error con la base de datos: " + error.getMessage());
        respuesta.sendRedirect(solicitud.getContextPath() + "/admin/dashboard");
    }
}
