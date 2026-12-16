# Kuroshio Nikkei - Backend

API REST para la gestión de reservas, mesas, platos, horarios y usuarios del restaurante Kuroshio Nikkei.

## Requisitos

- Java JDK 21
- MySQL Server
- MySQL Workbench
- Git

El proyecto utiliza Spring Boot 4.1.2 e incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

## Instalación

Si se utiliza el ZIP del proyecto, descomprimirlo y abrir PowerShell en `nikkei-reservas/backend-spring` (la carpeta que contiene `pom.xml`). No es necesario clonar otro repositorio.

Como alternativa, para obtener el código desde GitHub:

```powershell
git clone https://github.com/Garithos2ez4/kuroshio-nikkei-backend.git
cd kuroshio-nikkei-backend
```

### 1. Base de datos

En MySQL Workbench, abrir y ejecutar únicamente `database/nikkei_reservas_db.sql` desde la carpeta del backend (`nikkei-reservas/backend-spring/database/nikkei_reservas_db.sql` dentro del ZIP). Este script crea la base de datos completa, sus tablas, restricciones, índices y datos iniciales de demostración. Ya incluye la columna `bloque_activo` y el índice `uk_reserva_bloque_activo`.

Ejecutarlo una sola vez sobre una base nueva o vacía, sin tablas existentes. Si ya existe una base de una versión anterior, realizar una copia de seguridad antes de preparar una instalación limpia. No ejecutar el script sobre una base con tablas o datos que se deseen conservar.

### 2. Configuración

Desde la raíz del repositorio, crear el archivo de configuración local si aún no existe:

```powershell
if (-not (Test-Path nikkei-local.properties)) {
    Copy-Item nikkei-local.properties.example nikkei-local.properties
}
```

Editar `nikkei-local.properties` con las credenciales de MySQL:

```properties
DB_USERNAME=root
DB_PASSWORD=TU_CONTRASEÑA
```

La conexión utiliza `localhost:3306`. Si el servidor usa otro puerto o dirección, configurar `DB_URL` en el mismo archivo. No subir este archivo a Git.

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

Si no se configura `JWT_SECRET`, se genera una clave temporal al iniciar el servidor. Las sesiones dejan de ser válidas al reiniciar. Para utilizar una clave permanente, configurar `JWT_SECRET` con un valor aleatorio de al menos 32 bytes en `nikkei-local.properties`.

## Usuarios de prueba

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

La última petición debe devolver las mesas registradas en MySQL.

## Pruebas

```powershell
.\mvnw.cmd clean verify
```

Este comando ejecuta las pruebas y verifica la compilación y el empaquetado del backend. Las pruebas utilizan H2 y no requieren iniciar MySQL. Los resultados de las pruebas unitarias se encuentran en `target/surefire-reports/`. Un resultado exitoso no sustituye la comprobación integral con MySQL y Angular.

## Frontend

El frontend del proyecto está desarrollado en Angular y se encuentra disponible en el siguiente repositorio:

[Ver repositorio del frontend](https://github.com/nw-start/kuroshio-nikkei-frontend)
