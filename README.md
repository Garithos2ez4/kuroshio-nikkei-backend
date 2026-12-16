# Kuroshio Nikkei - Backend

API REST para la gestión de reservas, mesas, platos, horarios y usuarios del restaurante Kuroshio Nikkei.

## Requisitos

- Java JDK 21
- MySQL Server
- MySQL Workbench
- Git

El proyecto utiliza Spring Boot 4.1.2 e incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

## Instalación

Si ya tienes el repositorio, ejecuta `git status` y, con tus cambios locales guardados, `git pull --ff-only`. Si utilizas el ZIP, descomprímelo y abre PowerShell en la carpeta que contiene `pom.xml`. No es necesario volver a clonar el repositorio.

Como alternativa, para obtener el código desde GitHub:

```powershell
git clone https://github.com/Garithos2ez4/kuroshio-nikkei-backend.git
cd kuroshio-nikkei-backend
```

### 1. Base de datos

**Instalación nueva:** si no existe `nikkei_reservas_db` o está vacía, abrir y ejecutar `database/nikkei_reservas_db.sql` en MySQL Workbench. Es el único archivo SQL de instalación: crea las siete tablas y los datos de demostración. No volver a importarlo sobre una base con datos.

**Si ya trabajabas con el backend anterior:** no vuelvas a importar el archivo SQL ni borres la base. Detén el backend y realiza una copia de seguridad de la base completa (estructura y datos) desde MySQL Workbench. Comprueba primero el esquema (si usas otro nombre de base, selecciona el correspondiente):

```sql
USE nikkei_reservas_db;
SHOW COLUMNS FROM reservas LIKE 'bloque_activo';
SHOW INDEX FROM reservas WHERE Key_name IN ('uk_reserva_mesa_fecha_horario', 'uk_reserva_bloque_activo');
```

- Si existe `bloque_activo` de tipo `BIT(1)` anulable, el índice único `uk_reserva_bloque_activo` contiene las cuatro columnas `mesa_id`, `fecha_reserva`, `horario_id`, `bloque_activo` en ese orden y no existe el índice antiguo, no necesitas actualizar nada.
- Si no existe la columna ni el índice nuevo, y existe el índice único anterior `uk_reserva_mesa_fecha_horario` sobre `mesa_id`, `fecha_reserva`, `horario_id`, aplica la actualización indicada abajo.
- Si el esquema está parcialmente actualizado, faltan otras tablas o los índices son diferentes, no ejecutes el bloque completo. Revisa el esquema y la copia de seguridad antes de continuar.

#### Actualización de la versión anterior (solo una vez)

Con el backend detenido, la copia de seguridad preparada y el esquema antiguo confirmado, ejecuta cada sentencia en orden. Si alguna falla, detente y revisa el error antes de continuar. MySQL confirma implícitamente los cambios DDL; no es una operación que se pueda deshacer íntegramente con `ROLLBACK`.

```sql
ALTER TABLE reservas ADD COLUMN bloque_activo BIT(1) NULL DEFAULT b'1';

UPDATE reservas r
JOIN detalle_reservas d ON d.reserva_id = r.id
SET r.bloque_activo = NULL
WHERE d.estado = 'CANCELADA';

ALTER TABLE reservas ADD UNIQUE KEY uk_reserva_bloque_activo
    (mesa_id, fecha_reserva, horario_id, bloque_activo);

ALTER TABLE reservas DROP INDEX uk_reserva_mesa_fecha_horario;
```

El índice nuevo se crea antes de retirar el anterior para mantener la restricción y el soporte de la clave foránea de `mesa_id`. No se eliminan tablas, reservas, clientes ni usuarios. Las reservas canceladas liberan su horario mediante `NULL` en `bloque_activo`.

Repite las consultas `SHOW` anteriores y verifica que los registros siguen presentes. Puedes comprobar que no quedan bloques inconsistentes con:

```sql
SELECT r.id, d.estado, r.bloque_activo
FROM reservas r
LEFT JOIN detalle_reservas d ON d.reserva_id = r.id
WHERE d.reserva_id IS NULL
   OR (d.estado = 'CANCELADA' AND r.bloque_activo IS NOT NULL)
   OR (d.estado <> 'CANCELADA' AND (r.bloque_activo IS NULL OR r.bloque_activo <> b'1'));
```

La consulta debe devolver cero filas. Si devuelve resultados, revisa los datos antes de iniciar el backend. Conserva la copia de seguridad hasta verificar la aplicación.

El backend utiliza `spring.jpa.hibernate.ddl-auto=validate`: Hibernate comprueba el esquema en lugar de modificarlo automáticamente. No es necesario cambiarlo a `update`.

### 2. Configuración

Desde la raíz del repositorio, crear el archivo de configuración local si aún no existe:

```powershell
if (-not (Test-Path nikkei-local.properties)) {
    Copy-Item nikkei-local.properties.example nikkei-local.properties
}
```

Abrir el archivo con `notepad nikkei-local.properties` y completar las credenciales de tu MySQL (si ya tienes este archivo, conserva tus valores):

```properties
DB_USERNAME=root
DB_PASSWORD=TU_CONTRASEÑA
```

La conexión utiliza `localhost:3306`. Si el servidor usa otro puerto, dirección o nombre de base, configurar `DB_URL` en el mismo archivo. También puedes utilizar las variables de entorno `DB_USERNAME`, `DB_PASSWORD` y `DB_URL` si ya las tienes configuradas. `nikkei-local.properties` está excluido de Git; no compartas contraseñas.

### 3. Ejecución

Comprobar que `JAVA_HOME` apunta al directorio del JDK 21. Si no está configurado, indicar la ruta de instalación de Java en PowerShell:

```powershell
$env:JAVA_HOME = 'C:\ruta\al\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Iniciar el backend:

```powershell
.\mvnw.cmd spring-boot:run
```

También se puede abrir `pom.xml` en IntelliJ IDEA, seleccionar el JDK 21 y ejecutar `NikkeiReservasApplication.java` con la raíz del repositorio como directorio de trabajo.

La API estará disponible en `http://localhost:8080/api`. El origen permitido para Angular es `http://localhost:4200`.

Si no se configura `JWT_SECRET`, se genera una clave temporal al iniciar el servidor. Las sesiones dejan de ser válidas al reiniciar. Para conservar las sesiones al reiniciar, puedes generar una clave local aleatoria en PowerShell (no la compartas):

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
[Convert]::ToBase64String($bytes)
```

Copia el resultado como `JWT_SECRET=...` en `nikkei-local.properties`. Es opcional para el desarrollo local.

## Datos de demostración

El SQL de instalación ya contiene datos de prueba. En una base existente se conservan los datos y credenciales actuales. La ejecución normal no activa `DataSeeder`, evitando repoblar las tablas vaciadas por el equipo. El perfil `demo` queda disponible exclusivamente para una base de demostración con el esquema correcto (preferiblemente sin registros):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

No actives `demo` sobre una base con datos que deseas conservar sin modificaciones. No crea el esquema: este debe existir antes de iniciar.

## Usuarios de prueba

Estas credenciales corresponden a los datos de demostración; si ya cambiaste las contraseñas en tu base local, utiliza las tuyas.

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | admin@kuroshio.pe | admin123 |
| Anfitrión | anfitrion@kuroshio.pe | nikkei123 |

## Probar la API

En otra terminal de PowerShell:

```powershell
$sesion = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/auth/login' -ContentType 'application/json' -Body '{"email":"admin@kuroshio.pe","password":"admin123"}'
$headers = @{ Authorization = "Bearer $($sesion.token)" }
Invoke-RestMethod -Uri 'http://localhost:8080/api/mesas' -Headers $headers
```

La última petición debe devolver las mesas registradas en MySQL. Si usas una base previa, adapta las credenciales de ejemplo a un usuario existente. Para comprobar el cambio de reservas, registra una reserva de prueba, cancélala y registra otra para la misma mesa, fecha y horario; no debe permitirse una segunda reserva activa simultánea.

## Pruebas

```powershell
.\mvnw.cmd clean verify
```

Este comando ejecuta las pruebas y verifica la compilación y el empaquetado del backend. Las pruebas utilizan H2 y no requieren iniciar MySQL. Los resultados de las pruebas unitarias se encuentran en `target/surefire-reports/`. Un resultado exitoso no sustituye la comprobación integral con MySQL y Angular.

## Frontend

El frontend del proyecto está desarrollado en Angular y se encuentra disponible en el siguiente repositorio:

[Ver repositorio del frontend](https://github.com/nw-start/kuroshio-nikkei-frontend)
