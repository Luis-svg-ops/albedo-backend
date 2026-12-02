# Backend ALBEDO (Evaluación Parcial 3)

API REST de la tienda ALBEDO Outdoor, hecha con Spring Boot 4, Java 21, Spring Data JPA, PostgreSQL y Spring Security con JWT. La consume el frontend [`albedo-frontend`](https://github.com/Luis-svg-ops/albedo-frontend).

## Modelo de datos

`USUARIO` → `BOLETA` → `DETALLE_BOLETA` ← `PRODUCTO` ← `CATEGORIA`. Los roles se guardan en las tablas `roles` y `usuario_roles`. Las contraseñas se guardan cifradas con BCrypt.

## Roles y seguridad

- El registro público (`POST /api/v1/auth/register`) siempre asigna el rol **CLIENTE**.
- Login y registro devuelven los datos del usuario junto con un token JWT. Ese token se envía en `Authorization: Bearer <token>`.
- **Administrador:** acceso completo (productos, estado de boletas, usuarios y roles). No compra.
- **Vendedor:** solo lectura de productos y de todas las boletas con su detalle.
- **Cliente:** compra (`POST /api/v1/boletas`) y consulta solo sus boletas.

## Endpoints (`/api/v1`)

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/auth/register`, `/auth/login` | Público |
| GET | `/auth/me` | Autenticado |
| GET | `/productos`, `/productos/{id}`, `/categorias` | Público |
| POST, PATCH, DELETE | `/productos`, `/productos/{id}` | Admin |
| POST | `/boletas` | Cliente |
| GET | `/boletas/mias` | Cliente |
| GET | `/boletas` | Admin, Vendedor |
| GET | `/boletas/{id}` | Autenticado (el cliente solo ve las suyas) |
| PATCH | `/boletas/{id}/estado` | Admin |
| GET, POST | `/usuarios` | Admin |
| PATCH | `/usuarios/{id}/rol` | Admin |

Con el servidor iniciado, Swagger está en `http://localhost:18473/swagger-ui.html`. Para probar rutas privadas, usa el botón **Authorize** con el token del login.

Los errores devuelven `{ "codigo": "...", "mensaje": "..." }` con el código HTTP correspondiente (400, 401, 403, 404, 409).

CORS permite el origen del frontend en desarrollo, `http://localhost:5173`. Para cambiarlo, define `ALBEDO_CORS_ALLOWED_ORIGINS`.

# Ejecutar en Windows

Requiere Java 21+. Copia `.env.example` a `.env` y reemplaza `ALBEDO_DB_PASSWORD` por un valor aleatorio local. `.env` está excluido de Git.

## PostgreSQL con Docker

Con Docker Desktop iniciado:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\start.ps1 -Database docker
```

Compose usa PostgreSQL 17, el puerto host `5433` y un volumen nombrado persistente. Cambia `ALBEDO_DB_PORT` en `.env` si el puerto está ocupado. El comando usa un nombre de proyecto aislado y `--no-recreate`; no detiene ni reemplaza contenedores existentes.

## PostgreSQL instalado en Windows

Prepara una base y un usuario PostgreSQL para ALBEDO, configura esos datos en `.env` y establece `ALBEDO_DB_HOST` y `ALBEDO_DB_PORT` (normalmente `localhost` y `5432`). Inicia el servicio PostgreSQL y ejecuta:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\start.ps1 -Database local
```

El puerto Spring Boot es `18473`; cambia `ALBEDO_SERVER_PORT` para usar otro. La carga de productos permanece apagada salvo que se solicite explícitamente:

```powershell
powershell.exe -ExecutionPolicy Bypass -File .\scripts\start.ps1 -Database docker -SeedProducts
```

La carga inserta IDs faltantes y conserva los registros ya existentes.

## Administrador inicial

No hay cuenta ni contraseña predeterminada. Antes de un único arranque, define `ALBEDO_INIT_ADMIN_ENABLED=true`, correo, RUN, nombre y apellidos en variables de entorno. Escribe la contraseña en el prompt seguro de PowerShell; no la guardes en código ni la publiques:

```powershell
$env:ALBEDO_INIT_ADMIN_ENABLED = 'true'
$env:ALBEDO_INIT_ADMIN_EMAIL = Read-Host 'Correo administrador'
$env:ALBEDO_INIT_ADMIN_RUN = Read-Host 'RUN administrador'
$env:ALBEDO_INIT_ADMIN_NOMBRE = Read-Host 'Nombre'
$env:ALBEDO_INIT_ADMIN_APELLIDOS = Read-Host 'Apellidos'
$secure = Read-Host 'Contraseña inicial' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:ALBEDO_INIT_ADMIN_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
powershell.exe -ExecutionPolicy Bypass -File .\scripts\start.ps1 -Database docker
```

Al detener el servidor con Ctrl+C, desactiva el bootstrap y limpia los valores temporales:

```powershell
@('ALBEDO_INIT_ADMIN_ENABLED','ALBEDO_INIT_ADMIN_EMAIL','ALBEDO_INIT_ADMIN_RUN',
  'ALBEDO_INIT_ADMIN_NOMBRE','ALBEDO_INIT_ADMIN_APELLIDOS','ALBEDO_INIT_ADMIN_PASSWORD') |
  ForEach-Object { Remove-Item "Env:$_" -ErrorAction SilentlyContinue }
```

Una cuenta existente no se promueve ni sobrescribe. El alta inicial de productos se activa con `-SeedProducts`.
