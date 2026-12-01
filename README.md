# MpazPro Backend

API REST para la plataforma educativa MpazPro.

Proyecto academico - Duoc UC.
Desarrollo de Aplicaciones Moviles (DSY1105).

## Tecnologias

- Java 21
- Spring Boot 4
- Spring Security
- Spring Data JPA
- MySQL
- Maven
- JWT
- BCrypt
- Swagger / OpenAPI
- Lombok

## Arquitectura

```text
controller
    |
 service
    |
repository
    |
  MySQL
```

El proyecto utiliza DTO, entidades JPA, servicios de negocio,
repositorios y configuraciones de seguridad.

## Funcionalidades

- Autenticacion mediante JWT.
- Autorizacion por roles: ESTUDIANTE, DOCENTE y UTP.
- Administracion curricular.
- Gestion de materiales educativos.
- Carga de imagenes y audios.
- Revision, autorizacion y publicacion de materiales.
- Asignaciones de contenido.
- Actividades, desafios y evaluaciones.
- Registro de progreso e intentos.
- Informes pedagogicos.
- Historial de revisiones.

## Requisitos

- Java 21.
- MySQL Server.
- Puerto 8080 disponible.
- Conexion a Internet para descargar dependencias.

## Instalacion

```bash
git clone https://github.com/Ka0tick666/mpazpro-backend.git
cd mpazpro-backend
```

## Base de datos

Crear la base de datos en MySQL:

```sql
CREATE DATABASE IF NOT EXISTS mpazpro_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Hibernate crea y actualiza las tablas automaticamente.

## Variables de entorno

Ejecutar en PowerShell:

```powershell
$env:DB_USERNAME = "root"

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new(
    "",
    (Read-Host "Contrasena MySQL" -AsSecureString)
).Password

$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()

$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

$env:DEMO_ENABLED = "true"

$env:DEMO_PASSWORD = [System.Net.NetworkCredential]::new(
    "",
    (Read-Host "Contrasena usuarios demo" -AsSecureString)
).Password
```

La contrasena de demostracion debe tener al menos 8 caracteres.

## Ejecutar el backend

```powershell
.\mvnw.cmd spring-boot:run
```

## Documentacion API

Swagger:

http://localhost:8080/swagger-ui/index.html

Health Check:

http://localhost:8080/api/health

## Usuarios de demostracion

| Rol | Correo |
|---|---|
| Estudiante | estudiante@mpazpro.cl |
| Docente | docente@mpazpro.cl |
| UTP | utp@mpazpro.cl |

La contrasena inicial se define mediante DEMO_PASSWORD.

Los usuarios se crean automaticamente cuando el modo demo
esta habilitado y no existen previamente.

## Contenido inicial

- Lenguaje y Comunicacion.
- Matematica.
- Ciencias Naturales.
- Historia, Geografia y Ciencias Sociales.

El modo demo genera unidades, objetivos, materiales,
actividades, desafios y evaluaciones de ejemplo.

Los codigos curriculares DEMO son provisionales.

## Seguridad

- Contrasenas protegidas mediante BCrypt.
- Autenticacion JWT.
- Control de acceso por roles.
- Validacion de solicitudes.
- Restricciones de carga de archivos.
- Credenciales excluidas del repositorio.

## Compilacion

```powershell
.\mvnw.cmd clean compile
```

## Aplicacion Android

https://github.com/Ka0tick666/mpazpro-android

## Estado del proyecto

Compilacion exitosa y flujos principales probados en Swagger.

Los archivos cargados en uploads y los datos de MySQL
no se almacenan automaticamente en GitHub.

Proyecto academico con usuarios y datos ficticios.
