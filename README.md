# Backend ALBEDO en Windows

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
