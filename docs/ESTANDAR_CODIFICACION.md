# Estándar de codificación del proyecto 📐

Este documento define las reglas que sigue todo el código Java del proyecto **Biblioteca Liceísta**. Se basa en las convenciones de código de Java de Oracle (*Code Conventions for the Java Programming Language*) y en la *Google Java Style Guide*, adaptadas al español, que es el idioma del dominio del negocio.

## 1. Idioma

Todos los identificadores (paquetes, clases, métodos y variables) se escriben **en español**, sin tildes ni eñes, porque el compilador y algunas herramientas no las manejan bien en nombres de archivo. La ñ se reemplaza por *ni* (`contrasenia`, `anioPublicacion`).

## 2. Nombramiento de paquetes

| Regla | Ejemplo |
|---|---|
| Solo minúsculas, sin guiones ni guiones bajos | `co.edu.liceo.biblioteca` |
| Prefijo de dominio invertido de la institución | `co.edu.liceo` |
| Un subpaquete por capa de la arquitectura | `conexion`, `modelo`, `dao`, `controlador`, `filtro`, `util` |

Paquetes del proyecto:

| Paquete | Responsabilidad |
|---|---|
| `co.edu.liceo.biblioteca.conexion` | Conexión JDBC con SQL Server (`ConexionBD`) |
| `co.edu.liceo.biblioteca.modelo` | Clases que representan las tablas (`Usuario`, `Libro`...) |
| `co.edu.liceo.biblioteca.dao` | Acceso a datos: operaciones CRUD con JDBC |
| `co.edu.liceo.biblioteca.controlador` | Servlets que atienden las peticiones HTTP |
| `co.edu.liceo.biblioteca.filtro` | Filtros de seguridad (sesión y rol) |
| `co.edu.liceo.biblioteca.util` | Clases de apoyo (cifrado, parámetros, mensajes) |

## 3. Nombramiento de clases e interfaces

| Regla | Ejemplo |
|---|---|
| **UpperCamelCase** (PascalCase): cada palabra inicia en mayúscula | `TipoUsuario`, `EstadoLibro` |
| Sustantivos en singular | `Libro`, no `Libros` |
| Las clases de acceso a datos terminan en `DAO` | `LibroDAO`, `UsuarioDAO` |
| Los controladores terminan en `Servlet` | `LibroServlet`, `LoginServlet` |
| Los filtros empiezan por `Filtro` | `FiltroAutenticacion` |
| Las interfaces describen un contrato | `CrudDAO<T>` |
| El archivo `.java` se llama igual que la clase pública | `Libro.java` → `public class Libro` |

## 4. Nombramiento de métodos

| Regla | Ejemplo |
|---|---|
| **lowerCamelCase**: primera palabra en minúscula | `consultarPorId` |
| Empiezan con un **verbo en infinitivo** que dice lo que hacen | `insertar`, `consultarTodos`, `actualizar`, `eliminar` |
| Los métodos CRUD de todos los DAO usan los mismos nombres | definidos en la interfaz `CrudDAO<T>` |
| Métodos de acceso a atributos: `get` / `set` / `is` (convención JavaBeans, necesaria para que las JSP lean los datos con `${libro.titulo}`) | `getTitulo()`, `setTitulo(String titulo)` |
| Los métodos de los servlets que atienden HTTP conservan el nombre del API | `doGet`, `doPost` |

## 5. Nombramiento de variables y parámetros

| Regla | Ejemplo |
|---|---|
| **lowerCamelCase** | `idLibro`, `textoBusqueda` |
| Nombres completos y descriptivos; no se usan abreviaturas de una letra (excepto en lambdas muy cortas) | `conexion`, `sentencia`, `resultado` (no `con`, `ps`, `rs`) |
| Las listas empiezan con `lista` | `listaLibros`, `listaTiposUsuario` |
| Los valores booleanos se leen como pregunta | `esEdicion`, `anioEscrito` |
| Los identificadores de llaves primarias y foráneas empiezan con `id` | `idUsuario`, `idEditorial` |

## 6. Constantes

| Regla | Ejemplo |
|---|---|
| **UPPER_SNAKE_CASE** con `static final` | `SQL_INSERTAR`, `LARGO_MINIMO_CONTRASENIA` |
| Las sentencias SQL se declaran como constantes al inicio de cada DAO | `private static final String SQL_ELIMINAR = "DELETE FROM Libro WHERE IDLibro = ?";` |
| Sin "números mágicos": los límites se nombran | `ANIO_MINIMO = 1000` |

## 7. Archivos de la vista (JSP)

- Las páginas van dentro de `WEB-INF/jsp/` para que solo se puedan abrir a través de un servlet.
- Nombres en **lowerCamelCase**: `listaLibros.jsp`, `formularioLibro.jsp`, `registroUsuario.jsp`.
- Los fragmentos reutilizables tienen extensión `.jspf` y están en `WEB-INF/jsp/comun/`.
- No se escribe código Java (scriptlets) en las JSP: se usa **JSTL** (`<c:forEach>`, `<c:if>`) y **EL** (`${...}`).
- Todo texto que viene de la base de datos se escapa con `<c:out>` o `fn:escapeXml` para evitar XSS.

## 8. Reglas de acceso a datos (JDBC)

1. Toda conexión se obtiene con `ConexionBD.obtenerConexion()`; los datos de conexión están en `db.properties`, nunca escritos en el código.
2. Solo se usa `PreparedStatement` con parámetros `?`; nunca se concatenan valores del usuario en el SQL (previene inyección SQL).
3. `Connection`, `PreparedStatement` y `ResultSet` se cierran con **try-with-resources**.
4. Los DAO no capturan `SQLException`: la propagan al servlet, que decide qué mensaje mostrar.
5. Las contraseñas se guardan cifradas con PBKDF2 (`CifradorContrasenia`).

## 9. Formato

- Sangría de **4 espacios** (sin tabuladores); llaves al final de la línea (estilo K&R).
- Una clase pública por archivo; líneas de máximo 120 caracteres.
- Orden dentro de la clase: constantes → atributos → constructores → métodos públicos → métodos privados.
- Codificación de todos los archivos: **UTF-8**.

## 10. Comentarios

- Cada clase tiene un comentario **Javadoc** (`/** ... */`) que explica su responsabilidad y la etiqueta `@author`.
- Los métodos públicos que no son evidentes llevan Javadoc con `@param`, `@return` y `@throws`.
- Los bloques del CRUD se separan con comentarios de sección: `// ---------- INSERTAR (Create) ----------`.

## 11. Control de versiones (Git)

- Rama principal: `main`.
- Mensajes de commit en español con prefijo según el tipo de cambio (*Conventional Commits*):
  - `feat:` nueva funcionalidad → `feat: CRUD de libros con JDBC`
  - `fix:` corrección de un error
  - `docs:` documentación
  - `refactor:` cambio de código sin cambiar el comportamiento
- El archivo `.gitignore` excluye `target/`, archivos del IDE y credenciales locales.

## Referencias

Google. (s. f.). *Google Java style guide*. https://google.github.io/styleguide/javaguide.html

Oracle. (1999). *Code conventions for the Java programming language*. https://www.oracle.com/java/technologies/javase/codeconventions-contents.html
