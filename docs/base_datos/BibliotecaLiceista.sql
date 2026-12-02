/* ==========================================================================
   Sistema de Gestión Bibliotecaria - Liceo Femenino Mercedes Nariño
   Script de las tablas que usan los módulos de esta evidencia
   (Gestión de Usuarios y Gestión de Libros). Motor: SQL Server.

   Si la base de datos BibliotecaLiceista ya existe (la del proyecto .NET),
   NO es necesario ejecutar este script: la versión Java usa las mismas tablas.
   El script solo crea lo que falte (IF NOT EXISTS).
   ========================================================================== */

IF DB_ID('BibliotecaLiceista') IS NULL
    CREATE DATABASE BibliotecaLiceista;
GO

USE BibliotecaLiceista;
GO

/* ---------- Tablas de apoyo ---------- */
IF OBJECT_ID('TipoUsuario') IS NULL
CREATE TABLE TipoUsuario (
    IDTipoUsuario INT IDENTITY(1,1) PRIMARY KEY,
    NombreTipo    NVARCHAR(50)  NOT NULL UNIQUE,
    MaxLibros     INT           NOT NULL DEFAULT 0
);

IF OBJECT_ID('Editorial') IS NULL
CREATE TABLE Editorial (
    IDEditorial     INT IDENTITY(1,1) PRIMARY KEY,
    NombreEditorial NVARCHAR(100) NOT NULL
);

IF OBJECT_ID('Categoria') IS NULL
CREATE TABLE Categoria (
    IDCategoria     INT IDENTITY(1,1) PRIMARY KEY,
    NombreCategoria NVARCHAR(100) NOT NULL,
    Descripcion     NVARCHAR(255) NULL
);

IF OBJECT_ID('EstadoLibro') IS NULL
CREATE TABLE EstadoLibro (
    IDEstadoLibro INT IDENTITY(1,1) PRIMARY KEY,
    NombreEstado  NVARCHAR(50)  NOT NULL,
    Descripcion   NVARCHAR(255) NULL
);
GO

/* ---------- Tablas principales ---------- */
IF OBJECT_ID('Usuario') IS NULL
CREATE TABLE Usuario (
    IDUsuario     INT IDENTITY(1,1) PRIMARY KEY,
    Nombre        NVARCHAR(100) NOT NULL,
    Apellido      NVARCHAR(100) NOT NULL,
    Correo        NVARCHAR(150) NOT NULL UNIQUE,
    Telefono      NVARCHAR(20)  NULL,
    FechaRegistro DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    IDTipoUsuario INT           NOT NULL REFERENCES TipoUsuario(IDTipoUsuario),
    Contrasenia   NVARCHAR(255) NOT NULL          -- valor cifrado con PBKDF2, nunca texto plano
);

IF OBJECT_ID('Libro') IS NULL
CREATE TABLE Libro (
    IDLibro         INT IDENTITY(1,1) PRIMARY KEY,
    Titulo          NVARCHAR(200) NOT NULL,
    ISBN            NVARCHAR(20)  NULL,
    Edicion         NVARCHAR(50)  NULL,
    AnioPublicacion INT           NULL,
    Descripcion     NVARCHAR(MAX) NULL,
    IDEditorial     INT NOT NULL REFERENCES Editorial(IDEditorial),
    IDCategoria     INT NOT NULL REFERENCES Categoria(IDCategoria),
    IDEstadoLibro   INT NOT NULL REFERENCES EstadoLibro(IDEstadoLibro)
);
GO

/* ---------- Datos iniciales ---------- */
IF NOT EXISTS (SELECT 1 FROM TipoUsuario)
INSERT INTO TipoUsuario (NombreTipo, MaxLibros) VALUES
    ('Administrador', 0), ('Bibliotecario', 0), ('Alumno', 2), ('Docente', 5);

IF NOT EXISTS (SELECT 1 FROM EstadoLibro)
INSERT INTO EstadoLibro (NombreEstado, Descripcion) VALUES
    ('Disponible', 'El libro puede prestarse'),
    ('Prestado', 'Todos los ejemplares están prestados'),
    ('Reservado', 'Tiene reservas pendientes'),
    ('En reparación', 'Fuera de circulación temporalmente');

IF NOT EXISTS (SELECT 1 FROM Editorial)
INSERT INTO Editorial (NombreEditorial) VALUES
    ('Norma'), ('Santillana'), ('Planeta'), ('Penguin Random House');

IF NOT EXISTS (SELECT 1 FROM Categoria)
INSERT INTO Categoria (NombreCategoria, Descripcion) VALUES
    ('Literatura', 'Novela, cuento y poesía'),
    ('Ciencias', 'Biología, química y física'),
    ('Matemáticas', NULL),
    ('Historia', NULL);

/* Administrador inicial para la primera prueba.
   Correo: admin@liceofemenino.edu.co   Contraseña: Admin123*
   (cámbiela después de iniciar sesión por primera vez) */
IF NOT EXISTS (SELECT 1 FROM Usuario WHERE Correo = 'admin@liceofemenino.edu.co')
INSERT INTO Usuario (Nombre, Apellido, Correo, Telefono, IDTipoUsuario, Contrasenia)
SELECT 'Administrador', 'Biblioteca', 'admin@liceofemenino.edu.co', NULL, IDTipoUsuario,
       'AQAAAAIAAYagAAAAEMtqZ2wUNakJhM4rryPHzPKBDj/jjoor6cO+6d7ZkBNQBhkPJZ9uUq71WLwtJpcX2w=='
FROM TipoUsuario WHERE NombreTipo = 'Administrador';
GO

/* Usuario de SQL Server que usa la aplicación (debe coincidir con db.properties).
   Requiere que el servidor tenga habilitada la "Autenticación de SQL Server y Windows". */
USE master;
GO
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'biblioteca_app')
    CREATE LOGIN biblioteca_app WITH PASSWORD = 'CambiarEstaClave123*', CHECK_POLICY = OFF;
GO
USE BibliotecaLiceista;
GO
IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'biblioteca_app')
BEGIN
    CREATE USER biblioteca_app FOR LOGIN biblioteca_app;
    ALTER ROLE db_datareader ADD MEMBER biblioteca_app;
    ALTER ROLE db_datawriter ADD MEMBER biblioteca_app;
END
GO
