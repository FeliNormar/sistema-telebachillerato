# Sistema de Inscripciones – Telebachillerato Nuevo Ixcatlán
**Clave: 30ETH0473K | Municipio: Playa Vicente, Veracruz**

---

## Requisitos del sistema

| Software | Versión mínima | Descarga |
|---|---|---|
| Java JDK | 21 | https://adoptium.net/ |
| Apache Maven | 3.9 | https://maven.apache.org/ |
| Navegador web | Cualquier moderno | Chrome, Edge, Firefox |

> La base de datos H2 está embebida — no se necesita instalar MySQL, PostgreSQL ni ningún servidor externo.

---

## Instalación y arranque (primera vez)

1. Descomprime el proyecto en cualquier carpeta, ej. `C:\sistema-teba\`
2. Haz doble clic en **`ejecutar.bat`**
3. La primera vez Maven descargará dependencias (requiere internet una sola vez, ~5 min)
4. Cuando aparezca `Started TebaApplication`, abre el navegador:
   - En esta PC: http://localhost:8080
   - Desde otra PC o celular en la misma red: `http://[IP_DE_ESTA_PC]:8080`

Para conocer tu IP local: abre CMD y escribe `ipconfig`, busca "Dirección IPv4".

---

## Arranques posteriores

Solo doble clic en `ejecutar.bat`. El servidor inicia en ~15 segundos.

---

## Credenciales de acceso

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `teba2024` | Administrador |
| `secretaria` | `teba2024` | Usuario |
| `felipe` | `teba2024` | Administrador |

Para cambiar contraseñas edita `src/main/java/com/teba/config/SecurityConfig.java`.

---

## Dónde se guardan los archivos generados

**PDFs de inscripción:**
```
[Carpeta del usuario]\Downloads\TEBA-Inscripciones\
  └── 1o\A\  → PDFs de 1° semestre grupo A
  └── 2o\B\  → PDFs de 2° semestre grupo B
  ...
```

**Listas de asistencia Excel:**
```
[Carpeta del usuario]\Downloads\TEBA-Inscripciones\
  └── Asistencia_[Semestre]o_[Grupo].xlsx
```

**Boletas de calificaciones Excel:**
```
[Carpeta del usuario]\Downloads\TEBA-Inscripciones\
  └── Boleta_[Semestre]o_[Grupo].xlsx
```

Para cambiar la ruta de descarga, edita `application.properties`:
```properties
teba.pdf.output-dir=C:/mi-carpeta/inscripciones
```

---

## Base de datos

Los datos se guardan automáticamente en `./data/teba_db.mv.db`.
**Haz respaldo de esa carpeta `data/` periódicamente.**

Para acceder a la consola de base de datos (diagnóstico):
1. Edita `application.properties` y descomenta: `spring.h2.console.enabled=true`
2. Reinicia el servidor
3. Abre http://localhost:8080/h2-console
4. JDBC URL: `jdbc:h2:file:./data/teba_db` | Usuario: `sa` | Contraseña: `teba2024`

---

## Estructura del proyecto

```
sistema-teba/
├── ejecutar.bat                        ← Doble clic para arrancar
├── pom.xml
├── data/                               ← Base de datos (respaldar)
│   └── teba_db.mv.db
└── src/main/
    ├── java/com/teba/
    │   ├── config/SecurityConfig.java  ← Usuarios y contraseñas
    │   ├── model/                      ← Entidades de base de datos
    │   ├── dto/InscripcionRequest.java ← Formulario web → entidad
    │   ├── service/
    │   │   ├── PdfService.java         ← Coordenadas PDF
    │   │   ├── ExcelService.java       ← Listas y boletas Excel
    │   │   └── CalificacionService.java
    │   └── controller/
    └── resources/
        ├── application.properties      ← Configuración del sistema
        └── templates/                  ← Páginas web (HTML)
```

---

## Ajuste de coordenadas PDF

Si el texto no cae exactamente en los campos del formulario oficial, edita
`src/main/java/com/teba/service/PdfService.java`.

Consulta el archivo `COORDENADAS_PDF.md` para ver el mapa completo de coordenadas.

Fórmula de conversión: `x_pt = mm × 2.8346` | `y_pt = 792 - mm × 2.8346`

---

## Notas para producción local

- El sistema corre completamente offline una vez instalado
- La base de datos persiste entre reinicios en la carpeta `data/`
- Se recomienda ejecutar en una PC dedicada conectada a la red local del plantel
- No exponer el puerto 8080 a internet sin configurar HTTPS y firewall
