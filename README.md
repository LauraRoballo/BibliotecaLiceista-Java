# 📚 Sistema de Gestión Bibliotecaria - Liceo Femenino Mercedes Nariño

**Evidencia:** GA7-220501096-AA2-EV01 - Codificación de módulos del software
**Aprendiz:** Laura Daniela Roballo Herrera
**Programa:** Análisis y Desarrollo de Software - SENA

Plataforma para administrar los recursos bibliográficos del Colegio Liceo Femenino Mercedes Nariño. En esta evidencia se codifican los módulos de **Gestión de Usuarios** y **Gestión de Libros** del panel de Administrador, con conexión a la base de datos por medio de **JDBC**.

## Tecnologías

| Elemento | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Aplicación web | Jakarta Servlets 6.0 + JSP + JSTL 3.0 |
| Servidor | Apache Tomcat 10.1 |
| Acceso a datos | **JDBC** (`java.sql`: `DriverManager`, `Connection`, `PreparedStatement`, `ResultSet`) |
| Driver | Microsoft JDBC Driver for SQL Server (`mssql-jdbc`) |
| Base de datos | SQL Server |
| Construcción y dependencias | Apache Maven |
| Interfaz | Bootstrap 5.3 + hojas de estilo propias (mismo diseño de los prototipos) |
| Versionamiento | Git + GitHub |

## Arquitectura (MVC + DAO)

```
BibliotecaLiceistaJava/
├── pom.xml                                  Dependencias Maven
└── src/main/
    ├── java/co/edu/liceo/biblioteca/
    │   ├── conexion/   ConexionBD            Conexión JDBC (lee db.properties)
    │   │               PruebaConexionBD      Prueba de conexión por consola
    │   ├── modelo/     Usuario, Libro, TipoUsuario, Editorial, Categoria, EstadoLibro
    │   ├── dao/        CrudDAO<T>            Interfaz con las operaciones CRUD
    │   │               UsuarioDAO, LibroDAO  CRUD con PreparedStatement
    │   │               CatalogoDAO           Listas desplegables
    │   ├── controlador/ LoginServlet, UsuarioServlet, LibroServlet, DashboardServlet...
    │   ├── filtro/     FiltroAutenticacion   Exige sesión y rol Administrador
    │   └── util/       CifradorContrasenia, TokenSeguridad, MensajesFlash...
    ├── resources/db.properties               Datos de conexión
    └── webapp/
        ├── css/ img/ js/                     Diseño de la interfaz
        └── WEB-INF/
            ├── web.xml
            └── jsp/  login, admin/, usuarios/, libros/, comun/
```

- **Modelo:** clases JavaBean que representan las tablas del diagrama de clases.
- **Vista:** páginas JSP con JSTL (sin código Java dentro de la página).
- **Controlador:** servlets que reciben la petición, llaman al DAO y envían los datos a la JSP.
- **DAO:** única capa que habla con la base de datos, siempre por JDBC.

## Funcionalidades CRUD implementadas

| Operación | Gestión de Usuarios (`/admin/usuarios`) | Gestión de Libros (`/libros`) |
|---|---|---|
| **Insertar** | `UsuarioDAO.insertar` - formulario "Crear usuario" (contraseña cifrada) | `LibroDAO.insertar` - formulario "Registrar libro" |
| **Consultar** | `consultarTodos`, `consultarPorId`, `consultarPorCorreo`, búsqueda por nombre o correo | `consultarTodos`, `consultarPorId`, búsqueda por título o ISBN |
| **Actualizar** | `UsuarioDAO.actualizar` - tarjeta "Editar usuario" | `LibroDAO.actualizar` - formulario "Editar libro" |
| **Eliminar** | `UsuarioDAO.eliminar` - con confirmación y control de llave foránea | `LibroDAO.eliminar` - con confirmación y control de llave foránea |

Además: inicio de sesión contra la tabla `Usuario` (RF-003), cierre de sesión, filtro de seguridad por rol, protección CSRF en los formularios POST y dashboard con los totales leídos de la base de datos.

## Estándar de codificación

Ver [docs/ESTANDAR_CODIFICACION.md](./docs/ESTANDAR_CODIFICACION.md): nombramiento de paquetes, clases, métodos, variables y constantes, reglas de JDBC y de Git.

## Cómo ejecutar el proyecto

### Requisitos
- JDK 17 o superior
- Apache Maven 3.9 (o un IDE que lo incluya: NetBeans, IntelliJ IDEA, Eclipse)
- Apache Tomcat 10.1
- SQL Server (Express sirve) y SQL Server Management Studio

### Pasos
1. **Base de datos.** Abrir `docs/base_datos/BibliotecaLiceista.sql` en SQL Server Management Studio y ejecutarlo. Crea las tablas que falten, datos de ejemplo, el usuario `biblioteca_app` y un administrador inicial:
   - Correo: `admin@liceofemenino.edu.co`
   - Contraseña: `Admin123*`
2. **Habilitar TCP/IP.** En *SQL Server Configuration Manager* → *Protocolos de SQLEXPRESS* → habilitar **TCP/IP** e iniciar el servicio **SQL Server Browser**. Reiniciar el servicio de SQL Server. JDBC solo se conecta por TCP/IP.
3. **Configurar la conexión.** Revisar `src/main/resources/db.properties` (servidor, usuario y contraseña).
4. **Probar la conexión JDBC.** Ejecutar la clase `PruebaConexionBD` (clic derecho → *Run File*). Debe mostrar `Conexión JDBC exitosa.`
5. **Compilar:** `mvn clean package` → genera `target/BibliotecaLiceista.war`.
6. **Desplegar:** copiar el `.war` en la carpeta `webapps` de Tomcat (o ejecutar el proyecto desde el IDE con Tomcat configurado).
7. Abrir `http://localhost:8080/BibliotecaLiceista/` e iniciar sesión.

## Documentación

* [Análisis de requerimientos](./docs/analisis/)
* [Diseño y diagramas](./docs/diseno/diseño.md)
* [Estándar de codificación](./docs/ESTANDAR_CODIFICACION.md)
* [Script de base de datos](./docs/base_datos/BibliotecaLiceista.sql)

## Estado del proyecto

Fase de construcción. Codificados: conexión JDBC, inicio y cierre de sesión, Dashboard, Gestión de Usuarios y Gestión de Libros. Los módulos de préstamos, devoluciones, reservas, reportes y notificaciones aparecen en el menú y se codifican en las siguientes evidencias.
