[CmdletBinding()]
param(
    [ValidateSet('local', 'docker')]
    [string]$Database = 'local',

    [switch]$SeedProducts
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$dotenvPath = Join-Path $projectRoot '.env'
$composePath = Join-Path $projectRoot 'compose.yaml'
$mavenWrapper = Join-Path $projectRoot 'mvnw.cmd'
$requiredEnvironment = @(
    'COMPOSE_PROJECT_NAME', 'ALBEDO_DB_NAME', 'ALBEDO_DB_USERNAME', 'ALBEDO_DB_PASSWORD',
    'ALBEDO_DB_HOST', 'ALBEDO_DB_PORT', 'ALBEDO_SERVER_PORT', 'ALBEDO_INIT_PRODUCTS_ENABLED',
    'ALBEDO_INIT_ADMIN_ENABLED', 'ALBEDO_INIT_ADMIN_EMAIL', 'ALBEDO_INIT_ADMIN_RUN',
    'ALBEDO_INIT_ADMIN_NOMBRE', 'ALBEDO_INIT_ADMIN_APELLIDOS', 'ALBEDO_INIT_ADMIN_PASSWORD',
    'ALBEDO_JWT_SECRET', 'ALBEDO_JWT_EXPIRATION_MS', 'ALBEDO_CORS_ALLOWED_ORIGINS'
)
$previousEnvironment = @{}

foreach ($name in $requiredEnvironment) {
    $previousEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
}

function Import-ProjectEnvironment {
    param([string]$Path)

    foreach ($line in [IO.File]::ReadAllLines($Path)) {
        if ($line -match '^\s*(#|$)') { continue }
        if ($line -notmatch '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*?)\s*$') { continue }

        $name = $Matches[1]
        if ($name -notin $requiredEnvironment) { continue }
        $value = $Matches[2]
        if ($value.Length -ge 2 -and
            (($value.StartsWith('"') -and $value.EndsWith('"')) -or
             ($value.StartsWith("'") -and $value.EndsWith("'")))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name, 'Process')) -and
            -not [string]::IsNullOrWhiteSpace($value)) {
            [Environment]::SetEnvironmentVariable($name, $value, 'Process')
        }
    }
}

function Get-ValidatedPort {
    param([string]$Name, [int]$Default)

    $value = [Environment]::GetEnvironmentVariable($Name, 'Process')
    if ([string]::IsNullOrWhiteSpace($value)) { return $Default }
    $port = 0
    if (-not [int]::TryParse($value, [ref]$port) -or $port -lt 1 -or $port -gt 65535) {
        throw "$Name debe ser un puerto entre 1 y 65535."
    }
    return $port
}

try {
    if (-not (Test-Path -LiteralPath $dotenvPath -PathType Leaf)) {
        throw 'Falta .env. Crea una copia de .env.example, define una contraseña local y vuelve a ejecutar.'
    }
    if (-not (Test-Path -LiteralPath $mavenWrapper -PathType Leaf) -or
        -not (Test-Path -LiteralPath (Join-Path $projectRoot '.mvn/wrapper/maven-wrapper.properties'))) {
        throw 'No se encontró el Maven Wrapper del proyecto.'
    }

    Import-ProjectEnvironment -Path $dotenvPath

    $javaCommand = Get-Command java -ErrorAction SilentlyContinue
    if (-not $javaCommand) { throw 'Java 21 o superior es requisito; java no está en PATH.' }
    $javaOutput = (& cmd.exe /d /c "java -version 2>&1" | Out-String)
    if ($javaOutput -notmatch 'version "(?:1\.)?(\d+)') { throw 'No se pudo determinar la versión de Java.' }
    if ([int]$Matches[1] -lt 21) { throw 'El backend requiere Java 21 o superior.' }

    if ([string]::IsNullOrWhiteSpace($env:ALBEDO_DB_PASSWORD) -or
        $env:ALBEDO_DB_PASSWORD -eq 'replace-with-a-long-random-local-value') {
        throw 'Define ALBEDO_DB_PASSWORD con un valor local aleatorio en .env.'
    }
    if ([string]::IsNullOrWhiteSpace($env:ALBEDO_JWT_SECRET) -or
        $env:ALBEDO_JWT_SECRET.Length -lt 32 -or
        $env:ALBEDO_JWT_SECRET -eq 'replace-with-a-random-secret-of-at-least-32-chars') {
        throw 'Define ALBEDO_JWT_SECRET en .env con un valor aleatorio de al menos 32 caracteres.'
    }
    if ($Database -eq 'docker' -and [string]::IsNullOrWhiteSpace($env:ALBEDO_DB_USERNAME)) {
        throw 'Define ALBEDO_DB_USERNAME en .env para PostgreSQL Docker.'
    }

    $dbPort = Get-ValidatedPort -Name 'ALBEDO_DB_PORT' -Default 5433
    $null = Get-ValidatedPort -Name 'ALBEDO_SERVER_PORT' -Default 18473
    $env:ALBEDO_INIT_PRODUCTS_ENABLED = if ($SeedProducts) { 'true' } else { 'false' }

    if ($Database -eq 'docker') {
        $dockerCommand = Get-Command docker -ErrorAction SilentlyContinue
        if (-not $dockerCommand) { throw 'Docker no está instalado; usa -Database local con PostgreSQL instalado.' }
        $dockerCheck = & docker info --format '{{.Server.Version}}' 2>$null
        if ($LASTEXITCODE -ne 0) { throw 'El motor Docker no está disponible para este usuario.' }
        $composeCheck = & docker compose version 2>$null
        if ($LASTEXITCODE -ne 0) { throw 'Se requiere Docker Compose v2; usa -Database local si Docker no está disponible.' }

        $projectName = $env:COMPOSE_PROJECT_NAME
        if ([string]::IsNullOrWhiteSpace($projectName) -or $projectName -notmatch '^[a-z0-9][a-z0-9_-]*$') {
            throw 'COMPOSE_PROJECT_NAME solo admite minúsculas, números, guion y guion bajo.'
        }

        Push-Location $projectRoot
        try {
            & docker compose --project-name $projectName --file $composePath up --detach --no-recreate postgres
            if ($LASTEXITCODE -ne 0) { throw 'Compose no pudo iniciar PostgreSQL; no se detuvo ni eliminó ningún contenedor.' }
        }
        finally { Pop-Location }
    }
    else {
        $dbHost = if ([string]::IsNullOrWhiteSpace($env:ALBEDO_DB_HOST)) { 'localhost' } else { $env:ALBEDO_DB_HOST }
        if (-not (Test-NetConnection -ComputerName $dbHost -Port $dbPort -InformationLevel Quiet -WarningAction SilentlyContinue)) {
            throw "No hay PostgreSQL accesible en $dbHost`:$dbPort. Instálalo e inicia la base antes de continuar."
        }
    }

    $ready = $false
    for ($attempt = 0; $attempt -lt 30; $attempt++) {
        if (Test-NetConnection -ComputerName $env:ALBEDO_DB_HOST -Port $dbPort -InformationLevel Quiet -WarningAction SilentlyContinue) {
            $ready = $true
            break
        }
        Start-Sleep -Seconds 1
    }
    if (-not $ready) { throw 'PostgreSQL no quedó accesible en el puerto configurado.' }

    Write-Host "Iniciando ALBEDO en puerto $($env:ALBEDO_SERVER_PORT). Carga inicial de productos: $($env:ALBEDO_INIT_PRODUCTS_ENABLED)."
    Push-Location $projectRoot
    try {
        & $mavenWrapper spring-boot:run
        if ($LASTEXITCODE -ne 0) { throw 'Spring Boot terminó con un error.' }
    }
    finally { Pop-Location }
}
catch {
    Write-Error $_.Exception.Message
    exit 1
}
finally {
    foreach ($name in $requiredEnvironment) {
        [Environment]::SetEnvironmentVariable($name, $previousEnvironment[$name], 'Process')
    }
}
