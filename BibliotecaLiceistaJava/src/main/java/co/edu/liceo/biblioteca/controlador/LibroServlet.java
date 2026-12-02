package co.edu.liceo.biblioteca.controlador;

import co.edu.liceo.biblioteca.dao.CatalogoDAO;
import co.edu.liceo.biblioteca.dao.LibroDAO;
import co.edu.liceo.biblioteca.modelo.Libro;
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

/**
 * Gestión de Libros (RF-004): CRUD completo sobre la tabla Libro.
 *
 * <table>
 *   <caption>Rutas atendidas</caption>
 *   <tr><td>GET  /libros</td><td>Consultar (con ?busqueda=)</td></tr>
 *   <tr><td>GET  /libros/crear</td><td>Formulario vacío</td></tr>
 *   <tr><td>POST /libros/crear</td><td>Insertar</td></tr>
 *   <tr><td>GET  /libros/editar?id=5</td><td>Formulario con los datos del libro</td></tr>
 *   <tr><td>POST /libros/editar</td><td>Actualizar</td></tr>
 *   <tr><td>POST /libros/eliminar</td><td>Eliminar</td></tr>
 * </table>
 *
 * @author Laura Daniela Roballo Herrera
 */
@WebServlet(name = "LibroServlet", urlPatterns = "/libros/*")
public class LibroServlet extends HttpServlet {

    private static final String VISTA_LISTA = "/WEB-INF/jsp/libros/listaLibros.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/jsp/libros/formularioLibro.jsp";
    private static final String RUTA_LISTA = "/libros";

    private static final int ANIO_MINIMO = 1000;
    private static final int ANIO_MAXIMO = 2100;
    private static final int LARGO_MAXIMO_TITULO = 200;

    private final LibroDAO libroDAO = new LibroDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = obtenerAccion(solicitud);
        try {
            switch (accion) {
                case "":
                    listarLibros(solicitud, respuesta);
                    break;
                case "crear":
                    mostrarFormulario(solicitud, respuesta, new Libro(), new ArrayList<>());
                    break;
                case "editar":
                    mostrarEdicion(solicitud, respuesta);
                    break;
                default:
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
                    insertarLibro(solicitud, respuesta);
                    break;
                case "editar":
                    actualizarLibro(solicitud, respuesta);
                    break;
                case "eliminar":
                    eliminarLibro(solicitud, respuesta);
                    break;
                default:
                    respuesta.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException error) {
            manejarErrorBaseDatos(solicitud, respuesta, error);
        }
    }

    // ---------- CONSULTAR ----------
    private void listarLibros(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        String textoBusqueda = ParametrosSolicitud.obtenerTexto(solicitud, "busqueda");
        List<Libro> listaLibros = textoBusqueda.isEmpty()
                ? libroDAO.consultarTodos()
                : libroDAO.consultarPorTituloOIsbn(textoBusqueda);

        MensajesFlash.trasladarAPeticion(solicitud);
        solicitud.setAttribute("listaLibros", listaLibros);
        solicitud.setAttribute("busqueda", textoBusqueda);
        solicitud.setAttribute("menuActivo", "libros");
        solicitud.getRequestDispatcher(VISTA_LISTA).forward(solicitud, respuesta);
    }

    private void mostrarEdicion(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Libro libro = libroDAO.consultarPorId(ParametrosSolicitud.obtenerEntero(solicitud, "id"));
        if (libro == null) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, "El libro no existe.");
            return;
        }
        mostrarFormulario(solicitud, respuesta, libro, new ArrayList<>());
    }

    // ---------- INSERTAR ----------
    private void insertarLibro(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Libro libro = leerFormulario(solicitud);
        List<String> listaErrores = validarLibro(solicitud, libro);

        if (!listaErrores.isEmpty()) {
            mostrarFormulario(solicitud, respuesta, libro, listaErrores);   // vuelve con los errores
            return;
        }

        libroDAO.insertar(libro);
        MensajesFlash.guardarExito(solicitud, "El libro \"" + libro.getTitulo() + "\" se registró correctamente.");
        respuesta.sendRedirect(solicitud.getContextPath() + RUTA_LISTA);
    }

    // ---------- ACTUALIZAR ----------
    private void actualizarLibro(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Libro libro = leerFormulario(solicitud);
        libro.setIdLibro(ParametrosSolicitud.obtenerEntero(solicitud, "idLibro"));
        List<String> listaErrores = validarLibro(solicitud, libro);

        if (!listaErrores.isEmpty()) {
            mostrarFormulario(solicitud, respuesta, libro, listaErrores);
            return;
        }

        if (libroDAO.actualizar(libro)) {
            MensajesFlash.guardarExito(solicitud, "El libro \"" + libro.getTitulo() + "\" se actualizó correctamente.");
        } else {
            MensajesFlash.guardarError(solicitud, "El libro que intenta actualizar ya no existe.");
        }
        respuesta.sendRedirect(solicitud.getContextPath() + RUTA_LISTA);
    }

    // ---------- ELIMINAR ----------
    private void eliminarLibro(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws SQLException, IOException {
        int idLibro = ParametrosSolicitud.obtenerEntero(solicitud, "idLibro");
        try {
            libroDAO.eliminar(idLibro);
            MensajesFlash.guardarExito(solicitud, "El libro se eliminó correctamente.");
        } catch (SQLException error) {
            if (!ErroresBaseDatos.esViolacionLlaveForanea(error)) {
                throw error;
            }
            MensajesFlash.guardarError(solicitud,
                    "No se puede eliminar el libro porque tiene ejemplares, autores o reservas registradas.");
        }
        respuesta.sendRedirect(solicitud.getContextPath() + RUTA_LISTA);
    }

    // ---------- MÉTODOS PRIVADOS DE APOYO ----------
    private void mostrarFormulario(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                   Libro libro, List<String> listaErrores)
            throws SQLException, ServletException, IOException {
        solicitud.setAttribute("libro", libro);
        solicitud.setAttribute("listaErrores", listaErrores);
        solicitud.setAttribute("listaEditoriales", catalogoDAO.consultarEditoriales());
        solicitud.setAttribute("listaCategorias", catalogoDAO.consultarCategorias());
        solicitud.setAttribute("listaEstados", catalogoDAO.consultarEstadosLibro());
        solicitud.setAttribute("menuActivo", "libros");
        solicitud.getRequestDispatcher(VISTA_FORMULARIO).forward(solicitud, respuesta);
    }

    private Libro leerFormulario(HttpServletRequest solicitud) {
        Libro libro = new Libro();
        libro.setTitulo(ParametrosSolicitud.obtenerTexto(solicitud, "titulo"));
        libro.setIsbn(ParametrosSolicitud.obtenerTexto(solicitud, "isbn"));
        libro.setEdicion(ParametrosSolicitud.obtenerTexto(solicitud, "edicion"));
        libro.setAnioPublicacion(ParametrosSolicitud.obtenerEnteroOpcional(solicitud, "anioPublicacion"));
        libro.setDescripcion(ParametrosSolicitud.obtenerTexto(solicitud, "descripcion"));
        libro.setIdEditorial(ParametrosSolicitud.obtenerEntero(solicitud, "idEditorial"));
        libro.setIdCategoria(ParametrosSolicitud.obtenerEntero(solicitud, "idCategoria"));
        libro.setIdEstadoLibro(ParametrosSolicitud.obtenerEntero(solicitud, "idEstadoLibro"));
        return libro;
    }

    private List<String> validarLibro(HttpServletRequest solicitud, Libro libro) {
        List<String> listaErrores = new ArrayList<>();
        if (libro.getTitulo().isEmpty()) {
            listaErrores.add("El título es obligatorio.");
        } else if (libro.getTitulo().length() > LARGO_MAXIMO_TITULO) {
            listaErrores.add("El título no puede superar " + LARGO_MAXIMO_TITULO + " caracteres.");
        }
        boolean anioEscrito = !ParametrosSolicitud.obtenerTexto(solicitud, "anioPublicacion").isEmpty();
        Integer anioPublicacion = libro.getAnioPublicacion();
        if ((anioEscrito && anioPublicacion == null)
                || (anioPublicacion != null && (anioPublicacion < ANIO_MINIMO || anioPublicacion > ANIO_MAXIMO))) {
            listaErrores.add("Ingrese un año válido.");
        }
        if (libro.getIdEditorial() <= 0) {
            listaErrores.add("Seleccione la editorial.");
        }
        if (libro.getIdCategoria() <= 0) {
            listaErrores.add("Seleccione la categoría.");
        }
        if (libro.getIdEstadoLibro() <= 0) {
            listaErrores.add("Seleccione el estado.");
        }
        return listaErrores;
    }

    private String obtenerAccion(HttpServletRequest solicitud) {
        String rutaAdicional = solicitud.getPathInfo();          // "/crear", "/editar", null...
        return rutaAdicional == null ? "" : rutaAdicional.replace("/", "");
    }

    private void manejarErrorBaseDatos(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                       SQLException error) throws IOException {
        log("Error de base de datos en Gestión de Libros", error);
        MensajesFlash.guardarError(solicitud, "Ocurrió un error con la base de datos: " + error.getMessage());
        respuesta.sendRedirect(solicitud.getContextPath() + "/admin/dashboard");
    }
}
