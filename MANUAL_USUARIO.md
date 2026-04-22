# Manual de Usuario
## Sistema de Inscripciones – Telebachillerato Nuevo Ixcatlán
**Clave: 30ETH0473K | Playa Vicente, Veracruz**

---

## 1. Inicio de sesión

1. Abre el navegador y escribe: **http://localhost:8080**
2. Ingresa tu usuario y contraseña
3. Haz clic en **Iniciar sesión**

| Usuario | Contraseña |
|---|---|
| admin | teba2024 |
| secretaria | teba2024 |
| felipe | teba2024 |

---

## 2. Panel principal (Dashboard)

Al iniciar sesión verás el panel con:

- **Contador de inscripciones** por semestre
- **Lista de alumnos** registrados con búsqueda por nombre
- Botones para **Nueva Inscripción**, **Estadísticas** y **Criterios de Evaluación**

Desde cada alumno en la lista puedes:
- Ver su **detalle completo**
- Descargar su **PDF de inscripción**
- Acceder a su **captura de calificaciones**

---

## 3. Registrar una nueva inscripción

1. Haz clic en **Nueva Inscripción** en el panel principal
2. Llena los datos en cada sección:

### Datos del Plantel
- **Folio de Arancel**: escribe el folio general o los folios por semestre (1° al 6°)
- **Fecha**: fecha de la solicitud
- **Año Escolar**: ej. 2024-2025
- **Turno**: Matutino o Vespertino

> Si llenas el Folio de Arancel, el Semestre a Cursar no es obligatorio y viceversa.

### Datos del Solicitante
- Todos los campos de texto se guardan en **MAYÚSCULAS** automáticamente
- **CURP**: debe tener el formato oficial mexicano (18 caracteres). El sistema valida que sea un CURP real
- **Fecha de Nacimiento**: el alumno debe tener al menos **13 años**
- **Localidad**: selecciona de la lista o escribe manualmente
- **Municipio**: siempre es Playa Vicente (se llena automáticamente)

### Datos de Secundaria
- Selecciona el plantel de la lista o escribe uno diferente
- La localidad incluye opciones precargadas de las comunidades del municipio

### Datos de Telebachillerato
- **Plantel de Procedencia**: solo para reinscripción o traslado
- **Número de Control**: solo para reinscripción
- **Semestre a Cursar**: obligatorio si no se llenó el Folio de Arancel

### Datos de la Madre / Padre
- Todos los campos son opcionales
- **CURP**: si se llena, debe tener formato oficial
- **Fecha de Nacimiento**: debe tener al menos **27 años**
- **¿Es Tutora/Tutor?**: si marcas **Sí**, los datos de esa persona se copian automáticamente a la sección Tutor
- Solo uno puede ser tutor (madre O padre, no ambos)

### Datos del Tutor
- Si la madre o el padre es el tutor, esta sección se llena automáticamente
- Si el tutor es una persona diferente, llena esta sección manualmente
- Si no hay padre ni madre, llena solo esta sección

### Documentos, Becas y Discapacidades
- Marca los documentos que el alumno presentó
- Marca las becas que recibe (si aplica)
- Marca condiciones especiales (si aplica)

3. Haz clic en **Guardar y Generar PDF**
4. El PDF se descarga automáticamente y se guarda en la carpeta de Descargas

---

## 4. Ver detalle de un alumno

1. En el panel principal, haz clic en el nombre del alumno
2. Verás todos sus datos registrados
3. Desde aquí puedes:
   - **Guardar PDF**: descarga el PDF de inscripción
   - **Imprimir**: abre el PDF para imprimir directamente
   - **Calificaciones**: accede a la captura de calificaciones

---

## 5. Captura de calificaciones

1. Desde el detalle del alumno, haz clic en **Calificaciones**
2. Selecciona la **materia** y el **parcial** (1°, 2° o 3°)
3. Ingresa la calificación de cada criterio (0.0 a 10.0)
4. El sistema calcula automáticamente la calificación final según los porcentajes configurados
5. Haz clic en **Guardar calificación**

> La calificación final se calcula: (nota × porcentaje) de cada criterio sumados.

---

## 6. Criterios de evaluación

1. En el panel principal haz clic en **Estadísticas** → **Criterios de Evaluación**
2. Verás los criterios actuales con sus porcentajes:
   - Examen: 20%
   - Tareas: 40%
   - Asistencias: 20%
   - Actividad en clase: 20%
3. Puedes **editar** el nombre y porcentaje de cada criterio
4. Puedes **agregar** nuevos criterios
5. Puedes **activar/desactivar** criterios
6. La suma de todos los criterios activos **debe ser exactamente 100%**

---

## 7. Estadísticas y reportes Excel

1. Haz clic en **Estadísticas** en el panel principal
2. Verás gráficas de alumnos por semestre y lengua materna

### Descargar lista de asistencia
- Haz clic en **Excel Asistencia** del semestre y grupo deseado
- El archivo se descarga con 6 hojas (una por mes)
- Cada hoja tiene los alumnos, columnas por día y fórmulas de totales

### Descargar boleta de calificaciones
- Haz clic en **Boleta Excel** del semestre y grupo deseado
- El archivo incluye las calificaciones por parcial y promedio final

---

## 8. Dónde se guardan los archivos

Todos los archivos generados se guardan en:
```
C:\Users\[tu usuario]\Downloads\TEBA-Inscripciones\
```

Organizados por semestre y grupo:
```
TEBA-Inscripciones\
  ├── 1o\A\  → PDFs de 1° semestre grupo A
  ├── 2o\B\  → PDFs de 2° semestre grupo B
  └── Asistencia_1o_A.xlsx
```

---

## 9. Cerrar sesión

Haz clic en **Cerrar sesión** en la esquina superior derecha del panel.

---

## 10. Preguntas frecuentes

**¿Se pierden los datos si se cierra el programa?**
No. Los datos se guardan automáticamente en la base de datos cada vez que registras una inscripción.

**¿Se puede usar desde un celular?**
Sí. Desde cualquier dispositivo conectado a la misma red WiFi, abre el navegador y escribe `http://[IP de la PC]:8080`.

**¿Qué pasa si el PDF no se descarga?**
Verifica que la carpeta `Downloads\TEBA-Inscripciones` exista y tenga permisos de escritura. El sistema la crea automáticamente la primera vez.

**¿Cómo cambio la contraseña?**
Actualmente las contraseñas se cambian editando el archivo `SecurityConfig.java`. Contacta al administrador del sistema.

**¿Cómo hago respaldo de los datos?**
Copia la carpeta `data\` del proyecto a un USB o disco externo. Esa carpeta contiene toda la base de datos.

**El texto del PDF no cae en el recuadro correcto**
Consulta el archivo `COORDENADAS_PDF.md` y ajusta las coordenadas en `PdfService.java`. Reinicia el servidor después de cada cambio.

---

## 12. Uso en red — varias computadoras al mismo tiempo

El sistema puede usarse desde **múltiples PCs, laptops o celulares** al mismo tiempo sin instalar nada en los dispositivos clientes. Solo necesitas una PC que funcione como servidor.

### Cómo funciona

```
PC Principal (servidor)
TEBA Inscripciones.exe
        │
        ├──► Laptop 1  → http://192.168.X.X:8080
        ├──► Laptop 2  → http://192.168.X.X:8080
        ├──► Celular   → http://192.168.X.X:8080
        └──► Tablet    → http://192.168.X.X:8080
```

Todos comparten la misma base de datos en tiempo real. No se necesita internet.

### Paso a paso

1. Conecta la PC principal a una red (WiFi del plantel, hotspot de celular, etc.)
2. Ejecuta `TEBA Inscripciones.exe` en la PC principal
3. Busca la IP de la PC principal:
   - Abre CMD (Windows + R → escribe `cmd` → Enter)
   - Escribe `ipconfig` y presiona Enter
   - Busca **"Dirección IPv4"** — será algo como `192.168.100.80`
4. En cada dispositivo cliente abre el navegador y escribe:
   ```
   http://192.168.100.80:8080
   ```
   (cambia la IP por la que encontraste en el paso 3)
5. Inicia sesión con usuario y contraseña normalmente

### Tipos de red compatibles

| Red | ¿Funciona? | Notas |
|---|---|---|
| WiFi del plantel | ✅ | Todos conectados al mismo router |
| Hotspot del celular | ✅ | La PC se conecta al hotspot; el cel ya está en esa red |
| WiFi con internet | ✅ | El internet no es necesario, solo la red local |
| WiFi sin internet | ✅ | Funciona igual |
| Cable de red (LAN) | ✅ | Más estable que WiFi |

### Importante

- La IP de la PC **cambia cada vez que cambias de red**. Siempre verifica la IP con `ipconfig` al conectarte a una red diferente.
- Si usas el **hotspot de tu celular**, la IP de la PC casi siempre es `192.168.43.X` — fácil de recordar.
- Los dispositivos clientes **no necesitan instalar nada** — solo tener un navegador (Chrome, Edge, Firefox, Safari).
- Los PDFs siempre se generan y guardan en la **PC principal** (el servidor), no en los clientes.

### Si los clientes no pueden conectarse

El firewall de Windows puede bloquear las conexiones externas. Para abrirlo:

1. Presiona `Windows + R`, escribe `wf.msc` y Enter
2. Clic en **"Reglas de entrada"** → **"Nueva regla..."**
3. Selecciona **Puerto** → Siguiente
4. TCP, puerto específico: **8080** → Siguiente
5. **Permitir la conexión** → Siguiente
6. Marca las tres opciones (Dominio, Privado, Público) → Siguiente
7. Nombre: `TEBA 8080` → Finalizar

Esto solo se hace **una vez** en la PC principal.

---

## 13. Capacidad y mantenimiento del sistema

### ¿Cuántos registros soporta?

El sistema usa la base de datos H2 en modo archivo, que soporta millones de registros sin problemas de rendimiento. Con el volumen normal de un Telebachillerato comunitario (50–200 alumnos por ciclo), el sistema puede operar durante décadas sin degradarse.

No hay límite práctico para el uso normal del plantel.

### Único mantenimiento requerido: respaldo periódico

No se requiere ningún mantenimiento técnico. Lo único recomendable es hacer respaldo del archivo de base de datos periódicamente para no perder información ante una falla de hardware.

**Cómo hacer el respaldo:**
1. Entra al sistema con usuario administrador
2. Ve a **Usuarios** (esquina superior derecha)
3. Haz clic en el botón dorado **💾 Respaldar BD**
4. Se descarga el archivo `teba_db_backup_YYYYMMDD_HHmm.mv.db`
5. Guárdalo en USB o Google Drive

**Frecuencia recomendada:** una vez por semana durante el periodo de inscripciones, una vez al mes en periodos normales.

**Para restaurar un respaldo:**
1. Cierra el sistema
2. Ve a la carpeta `TEBA-Inscripciones\data\`
3. Reemplaza el archivo `teba_db.mv.db` con el archivo del respaldo (renómbralo a `teba_db.mv.db`)
4. Vuelve a ejecutar el sistema

---

*Sistema desarrollado por Felipe Norberto Marcelino — Ing. en Sistemas Computacionales*
*© 2026 — Todos los derechos reservados.*

---

## 11. Solución de problemas

### El sistema no inicia (doble clic en ejecutar.bat y no pasa nada)

1. Verifica que Java esté instalado: abre CMD y escribe `java -version`
   - Si dice "no se reconoce el comando", descarga e instala Java 21 desde https://adoptium.net/
2. Verifica que Maven esté instalado: escribe `mvn -version` en CMD
   - Si no está, descarga Maven 3.9 desde https://maven.apache.org/
3. Asegúrate de que el puerto 8080 no esté ocupado por otro programa:
   - Abre CMD y escribe: `netstat -ano | findstr :8080`
   - Si aparece algo, cierra el programa que usa ese puerto o cambia el puerto en `application.properties`

---

### El navegador muestra "No se puede acceder a este sitio" o "ERR_CONNECTION_REFUSED"

El servidor no está corriendo. Solución:
1. Haz doble clic en `ejecutar.bat` y espera a ver el mensaje `Started TebaApplication`
2. Si el bat se cierra solo, ábrelo con clic derecho → "Ejecutar como administrador"
3. Revisa el archivo `teba-app.log` en la carpeta del proyecto para ver el error exacto

---

### La página carga pero muestra "Error 500 – Error interno del servidor"

Indica un error en el sistema. Pasos:
1. Abre el archivo `teba-app.log` en la carpeta del proyecto
2. Busca líneas que digan `ERROR` — ahí está la causa
3. Errores comunes:
   - **"Unable to acquire JDBC Connection"**: la base de datos está bloqueada. Cierra todas las ventanas del sistema, espera 10 segundos y vuelve a iniciar
   - **"PatternParseException"**: error en configuración de seguridad. Contacta al administrador
   - **"TemplateInputException"**: error en una página HTML. Contacta al administrador

---

### La base de datos está bloqueada (error "Database may be already in use")

Esto ocurre cuando el sistema se cerró de forma incorrecta y dejó el archivo `.lock` activo.
1. Cierra todas las ventanas del navegador con el sistema abierto
2. Abre el Administrador de tareas (Ctrl+Shift+Esc)
3. Busca procesos llamados `java.exe` y termínalos
4. Ve a la carpeta `data\` del proyecto y elimina el archivo `teba_db.lock.db` si existe
5. Vuelve a iniciar con `ejecutar.bat`

---

### El PDF se genera pero el texto no cae en los recuadros correctos

Las coordenadas del PDF pueden variar si se usa una versión diferente del formulario oficial.
1. Abre el archivo `COORDENADAS_PDF.md` para ver el mapa de coordenadas
2. Edita `src/main/java/com/teba/service/PdfService.java` y ajusta los valores `x()` e `y()`
3. Reinicia el servidor después de cada cambio
4. Genera un PDF de prueba para verificar

---

### El PDF no se descarga o no aparece en la carpeta de Descargas

1. Verifica que la carpeta `Downloads\TEBA-Inscripciones` exista — si no, créala manualmente
2. Verifica que el usuario de Windows tenga permisos de escritura en esa carpeta
3. Si el antivirus bloquea la descarga, agrega una excepción para la carpeta del proyecto
4. Revisa `teba-app.log` para ver si hay un error al guardar el archivo

---

### No puedo iniciar sesión (usuario o contraseña incorrectos)

1. Verifica que estás usando las credenciales correctas (ver sección 1 de este manual)
2. Las contraseñas distinguen mayúsculas y minúsculas
3. Si olvidaste la contraseña, edita `SecurityConfig.java` y cambia el valor dentro de `encoder.encode("teba2024")` por la nueva contraseña, luego reinicia el servidor

---

### Los datos de un alumno no aparecen después de guardar

1. Verifica que el formulario se envió correctamente (debe aparecer el alumno en el dashboard)
2. Si el formulario mostró errores en rojo, corrígelos y vuelve a guardar
3. Si el dashboard no muestra al alumno, recarga la página (F5)
4. Si persiste, revisa `teba-app.log` para ver si hubo un error al guardar

---

### El sistema va lento o tarda mucho en responder

1. Cierra otras aplicaciones pesadas en la PC (videos, juegos, etc.)
2. Reinicia el servidor: cierra la ventana del bat y vuelve a abrirlo
3. Si la base de datos creció mucho, considera hacer un respaldo y limpiar registros de prueba desde la consola H2

---

### Cómo hacer respaldo de emergencia

Ante cualquier falla grave, lo primero es respaldar los datos:
1. Cierra el servidor (cierra la ventana del bat)
2. Copia la carpeta `data\` completa a un USB o disco externo
3. Esa carpeta contiene toda la base de datos con todos los registros
4. Para restaurar, simplemente copia esa carpeta de vuelta al proyecto y reinicia

---

### Contacto para soporte técnico

Si ninguna de las soluciones anteriores resuelve el problema, documenta:
- El mensaje de error exacto que aparece en pantalla
- Las últimas líneas del archivo `teba-app.log`
- Qué acción estabas realizando cuando ocurrió el error

Con esa información el administrador del sistema podrá diagnosticar y resolver el problema.
