# Manual Técnico
## Sistema de Inscripciones – Telebachillerato Nuevo Ixcatlán
**Clave: 30ETH0473K | Playa Vicente, Veracruz**

Desarrollado por: Felipe Norberto Marcelino
Ing. en Sistemas Computacionales
© 2026 — Todos los derechos reservados.

---

## 1. Descripción General

Sistema web de gestión escolar desarrollado para automatizar el proceso de inscripción de alumnos del Telebachillerato Comunitario. Permite el registro de datos personales, generación de documentos PDF oficiales, captura de calificaciones y exportación de reportes en Excel. Opera completamente en red local sin requerir conexión a internet.

---

## 2. Arquitectura del Sistema

El sistema sigue el patrón de arquitectura **MVC (Modelo-Vista-Controlador)** implementado sobre el framework Spring Boot.

```
Cliente (Navegador)
        |
        | HTTP
        v
+------------------+
|   Controladores  |  -- Reciben peticiones HTTP
|  (Controllers)   |
+------------------+
        |
        v
+------------------+
|    Servicios     |  -- Lógica de negocio
|   (Services)     |
+------------------+
        |
        v
+------------------+
|  Repositorios    |  -- Acceso a datos (JPA)
|  (Repositories)  |
+------------------+
        |
        v
+------------------+
|  Base de Datos   |  -- H2 embebida (archivo .mv.db)
|      (H2)        |
+------------------+
```

---

## 3. Tecnologías Utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 25 (JRE embebido) | Lenguaje principal del backend |
| Spring Boot | 3.2.5 | Framework web y de inyección de dependencias |
| Spring Security | 6.2.4 | Autenticación y autorización |
| Spring Data JPA | 3.2.5 | Capa de acceso a datos (ORM) |
| Hibernate | 6.4.4 | Implementación JPA |
| H2 Database | 2.x | Base de datos embebida en archivo |
| Thymeleaf | 3.x | Motor de plantillas HTML |
| Apache PDFBox | 3.0.2 | Generación y llenado de PDFs |
| Apache POI | 5.2.5 | Generación de archivos Excel (.xlsx) |
| HTML5 / CSS3 | — | Interfaz de usuario |
| JavaScript | ES6 | Interactividad del frontend |
| Chart.js | 4.4.0 | Gráficas estadísticas (embebido, sin CDN) |
| C# (.NET 4) | — | Launcher ejecutable (.exe) |
| Maven | 3.9 | Gestión de dependencias y compilación |

---

## 4. Estructura del Proyecto

```
sistema-teba/
├── pom.xml                          <- Dependencias Maven
├── empaquetar.bat                   <- Script para generar el instalador
├── INSTALACION.txt                  <- Guía de instalación
├── MANUAL_USUARIO.md                <- Manual de usuario
├── MANUAL_TECNICO.md                <- Este documento
├── COORDENADAS_PDF.md               <- Mapa de coordenadas del formulario PDF
│
├── launcher/
│   ├── TebaLauncher.cs              <- Código fuente del launcher .exe
│   ├── TEBA-launcher.exe            <- Ejecutable compilado
│   └── TEBA.ico                    <- Icono del sistema
│
├── data/
│   └── teba_db.mv.db               <- Base de datos H2 (RESPALDAR)
│
└── src/main/
    ├── java/com/teba/
    │   ├── TebaApplication.java     <- Punto de entrada Spring Boot
    │   ├── config/
    │   │   └── SecurityConfig.java  <- Configuración de seguridad
    │   ├── model/
    │   │   ├── Inscripcion.java     <- Entidad principal
    │   │   ├── DatosFamiliares.java <- Embeddable para padre/madre/tutor
    │   │   ├── Calificacion.java    <- Entidad de calificaciones
    │   │   ├── CriterioEvaluacion.java <- Criterios configurables
    │   │   └── Usuario.java         <- Entidad de usuarios del sistema
    │   ├── repository/
    │   │   ├── InscripcionRepository.java
    │   │   ├── CalificacionRepository.java
    │   │   ├── CriterioRepository.java
    │   │   └── UsuarioRepository.java
    │   ├── service/
    │   │   ├── InscripcionService.java  <- Lógica de inscripciones
    │   │   ├── PdfService.java          <- Generación de PDFs
    │   │   ├── ExcelService.java        <- Generación de Excel
    │   │   ├── CalificacionService.java <- Lógica de calificaciones
    │   │   └── UsuarioService.java      <- Gestión de usuarios
    │   ├── controller/
    │   │   ├── InscripcionController.java
    │   │   ├── CalificacionController.java
    │   │   └── UsuarioController.java
    │   └── dto/
    │       └── InscripcionRequest.java  <- DTO del formulario web
    │
    └── resources/
        ├── application.properties       <- Configuración del sistema
        ├── static/
        │   ├── css/teba.css             <- Estilos globales
        │   ├── js/teba.js               <- Scripts globales
        │   ├── js/chart.min.js          <- Chart.js embebido
        │   ├── favicon.ico              <- Icono del navegador
        │   └── images/                  <- Logos institucionales
        └── templates/
            ├── login.html
            ├── dashboard.html
            ├── inscripcion.html
            ├── detalle.html
            ├── boleta_captura.html
            ├── criterios.html
            ├── estadisticas.html
            ├── usuarios.html
            └── solicitud_template.pdf   <- Plantilla oficial TEBAEV
```

---

## 5. Modelo de Datos

### Entidad: Inscripcion
Tabla principal. Almacena todos los datos del alumno.

| Campo | Tipo | Descripción |
|---|---|---|
| id | Long (PK) | Identificador autoincremental |
| nombrePlantel | String | Nombre del plantel |
| clavePlantel | String | Clave oficial (30ETH0473K) |
| nombres | String | Nombres del alumno |
| primerApellido | String | Primer apellido |
| segundoApellido | String | Segundo apellido |
| curp | String | CURP (18 caracteres) |
| fechaNacimiento | LocalDate | Fecha de nacimiento |
| sexo | String | MASC / FEM |
| semestreACursar | Integer | 1 al 6 |
| grupo | String | A, B, C... |
| tipoAlumnoTele | String | REGULAR / IRREGULAR / REPETIDOR |
| datosMadre | DatosFamiliares | Embebido |
| datosPadre | DatosFamiliares | Embebido |
| datosTutor | DatosFamiliares | Embebido |
| fechaRegistro | LocalDateTime | Timestamp automático |
| registradoPor | String | Usuario que registró |

### Entidad: DatosFamiliares (Embeddable)
Reutilizada para madre, padre y tutor con prefijos de columna distintos.

| Campo | Tipo |
|---|---|
| nombre | String |
| curp | String |
| fechaNacimiento | LocalDate |
| sexo | String |
| esTutor | Boolean |
| estadoCivil | String |
| domicilio | String |
| ocupacion | String |
| nivelEstudios | String |
| sabeLeerEscribir | Boolean |

### Entidad: Calificacion
| Campo | Tipo | Descripción |
|---|---|---|
| id | Long (PK) | |
| inscripcion | Inscripcion (FK) | Alumno |
| materia | String | Nombre de la materia |
| parcial | Integer | 1, 2 o 3 |
| valoresCriterios | String | JSON con valores por criterio |
| calificacionFinal | Double | Calculada automáticamente |
| capturadoPor | String | Usuario que capturó |

### Entidad: CriterioEvaluacion
| Campo | Tipo | Descripción |
|---|---|---|
| id | Long (PK) | |
| nombre | String | Ej. "Examen", "Tareas" |
| porcentaje | Integer | Peso en la calificación final |
| orden | Integer | Orden de visualización |
| activo | Boolean | Si se usa en el cálculo |

### Entidad: Usuario
| Campo | Tipo | Descripción |
|---|---|---|
| id | Long (PK) | |
| username | String (unique) | Login |
| password | String | BCrypt hash |
| rol | String | ADMIN / USER |
| nombreCompleto | String | Nombre real |
| cargo | String | Docente, Director, etc. |
| activo | Boolean | Puede iniciar sesión |

---

## 6. Seguridad

### Autenticación
- Spring Security con formulario de login en `/login`
- Contraseñas almacenadas con hash BCrypt (factor 10)
- Sesión HTTP con CSRF protection activado

### Autorización
- `ROLE_ADMIN`: acceso completo incluyendo gestión de usuarios (`/usuarios/**`)
- `ROLE_USER`: acceso a inscripciones, calificaciones y reportes
- Recursos estáticos (`/css/**`, `/js/**`, `/images/**`) públicos

### Usuario Maestro
Existe un usuario de recuperación hardcodeado en `UsuarioService.java` que no se almacena en la base de datos y no puede ser modificado, eliminado ni desactivado desde la interfaz. Proporciona acceso de emergencia al sistema.

### Configuración de seguridad
Archivo: `src/main/java/com/teba/config/SecurityConfig.java`

---

## 7. Generación de PDFs

El servicio `PdfService.java` toma la plantilla oficial `solicitud_template.pdf` y superpone los datos del alumno usando coordenadas calibradas.

### Sistema de coordenadas
- Origen: esquina inferior izquierda (estándar PDFBox)
- Tamaño de página: US Letter (612 × 792 puntos)
- Conversión desde milímetros:
  - `x_pt = x_mm × 2.8346`
  - `y_pt = 792 - (y_mm × 2.8346)`

### Ajuste de coordenadas
Si se cambia la plantilla PDF y el texto no cae en los campos correctos:
1. Consultar `COORDENADAS_PDF.md` para el mapa completo
2. Editar los métodos `escribirPagina1()` y `escribirPagina2()` en `PdfService.java`
3. Usar el endpoint de calibración: `GET /calibrar/1` y `GET /calibrar/2`
   (genera el PDF con cuadrícula de referencia superpuesta)
4. Recompilar y reiniciar el servidor

### Ruta de salida de PDFs
Configurable en `application.properties`:
```
teba.pdf.output-dir=${user.home}/Downloads/TEBA-Inscripciones
```

---

## 8. Generación de Excel

El servicio `ExcelService.java` genera dos tipos de archivos:

### Lista de Asistencia
- Una hoja por mes (6 meses = 6 hojas)
- Columnas: número, nombre, semestre, grupo, días hábiles del mes
- Fórmulas automáticas de totales y porcentaje de asistencia
- Colores institucionales: guinda (#7a1535) y dorado (#c4973a)

### Boleta de Calificaciones
- Una hoja por grupo
- Columnas: nombre, calificaciones por parcial (P1, P2, P3, promedio) por materia
- Criterios de evaluación configurables

---

## 9. Configuración del Sistema

Archivo: `src/main/resources/application.properties`

```properties
# Servidor
server.address=0.0.0.0    # 0.0.0.0 = red local | 127.0.0.1 = solo esta PC
server.port=8080

# Base de datos
spring.datasource.url=jdbc:h2:file:./data/teba_db;AUTO_SERVER=TRUE
spring.datasource.username=sa
spring.datasource.password=teba2024

# PDF
teba.pdf.output-dir=${user.home}/Downloads/TEBA-Inscripciones

# Logging
logging.file.name=teba-app.log
```

El parámetro `AUTO_SERVER=TRUE` permite que múltiples procesos accedan a la misma BD simultáneamente (necesario para acceso en red).

---

## 10. Compilación y Empaquetado

### Requisitos de desarrollo
- JDK 21 o superior
- Apache Maven 3.9+

### Compilar el proyecto
```
mvn compile
```

### Generar el JAR ejecutable
```
mvn package -DskipTests
```
Genera: `target/sistema-inscripciones-1.0.0.jar`

### Generar el instalador completo
Ejecutar `empaquetar.bat` — genera automáticamente:
1. El JAR con todas las dependencias
2. El JRE embebido con `jlink` (módulos mínimos necesarios)
3. El launcher `.exe` con icono del TEBA
4. El ZIP distribuible `TEBA-Inscripciones-vX.zip`

### Módulos JRE incluidos
```
java.base, java.desktop, java.instrument, java.logging,
java.management, java.naming, java.net.http,
java.security.jgss, java.sql, java.xml,
jdk.crypto.ec, jdk.unsupported, jdk.management
```

---

## 11. Endpoints Principales

| Método | URL | Descripción | Rol |
|---|---|---|---|
| GET | `/login` | Página de login | Público |
| GET | `/dashboard` | Panel principal | USER |
| GET | `/inscripcion/nueva` | Formulario de inscripción | USER |
| POST | `/inscripcion/nueva` | Guardar inscripción | USER |
| GET | `/inscripcion/{id}` | Detalle del alumno | USER |
| GET | `/inscripcion/{id}/pdf` | Descargar PDF | USER |
| GET | `/estadisticas` | Estadísticas y reportes | USER |
| GET | `/excel/asistencia/{sem}` | Excel asistencia por semestre | USER |
| GET | `/excel/asistencia/{sem}/{grupo}` | Excel asistencia por grupo | USER |
| GET | `/boleta/excel/{sem}/{grupo}` | Boleta Excel | USER |
| GET | `/calificaciones/{id}` | Captura de calificaciones | USER |
| POST | `/calificaciones/{id}/guardar` | Guardar calificación | USER |
| GET | `/criterios` | Gestión de criterios | USER |
| GET | `/usuarios` | Gestión de usuarios | ADMIN |
| GET | `/usuarios/backup/bd` | Descargar respaldo BD | ADMIN |
| GET | `/calibrar/{pagina}` | PDF de calibración | USER |

---

## 12. Mantenimiento y Soporte

### Respaldo de base de datos
La base de datos completa está en un solo archivo:
```
[carpeta-instalacion]/data/teba_db.mv.db
```
Copiar este archivo es suficiente para respaldar todos los datos.

### Restaurar respaldo
1. Detener el sistema (cerrar el proceso javaw.exe)
2. Reemplazar `data/teba_db.mv.db` con el archivo de respaldo
3. Reiniciar el sistema

### Logs del sistema
El archivo `teba-app.log` en la carpeta de instalación registra:
- Arranques y paradas del servidor
- Errores de la aplicación
- PDFs generados (ruta y nombre)
- Errores de acceso a base de datos

### Cambiar contraseñas de usuarios
Desde la interfaz web: Usuarios → botón "Contraseña"
El sistema valida la contraseña actual antes de permitir el cambio.

### Agregar nuevos usuarios
Desde la interfaz web: Usuarios → "Nuevo usuario"
Roles disponibles: ADMIN (acceso completo) o USER (acceso estándar)

### Cambiar puerto del servidor
Editar `application.properties`:
```
server.port=9090
```
Recompilar y regenerar el instalador.

---

## 13. Capacidad y Rendimiento

- Base de datos H2 en modo archivo soporta millones de registros
- Para el volumen de un Telebachillerato comunitario (50-200 alumnos/ciclo) el sistema puede operar durante décadas sin degradación
- No se requiere mantenimiento de base de datos
- El único mantenimiento recomendado es el respaldo periódico del archivo `.mv.db`

---

## 14. Limitaciones Conocidas

- No incluye HTTPS (adecuado para red local, no recomendado para exposición a internet)
- Los PDFs se generan y guardan únicamente en la PC donde corre el servidor
- La base de datos H2 no es recomendable para más de 10 conexiones simultáneas (suficiente para uso escolar)
- El launcher `.exe` requiere .NET Framework 4 (incluido en Windows 10/11)

---

*Documento técnico del Sistema de Inscripciones TEBA*
*Desarrollado por Felipe Norberto Marcelino — Ing. en Sistemas Computacionales*
*© 2026 — Todos los derechos reservados.*
