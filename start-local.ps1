param(
    [string]$TomcatHome = 'C:\Program Files\Apache Software Foundation\Tomcat 11.0',
    [string]$MySqlHome = 'C:\Program Files\MySQL\MySQL Server 8.0'
)

$ErrorActionPreference = 'Stop'
$runtime = Join-Path $PSScriptRoot 'local-runtime'
$dataDir = Join-Path $runtime 'mysql\data'
$tomcatBase = Join-Path $runtime 'tomcat-base'
$passwordFile = Join-Path $runtime 'mysql\app-password.txt'
$war = Join-Path $PSScriptRoot 'target\research-platform.war'
$deployedWar = Join-Path $tomcatBase 'webapps\research-platform.war'
$mysqld = Join-Path $MySqlHome 'bin\mysqld.exe'

if (-not (Test-Path $passwordFile)) { throw 'Local database is not bootstrapped in local-runtime. Start the current configured instance or run the setup instructions in README.md.' }
if (-not (Test-Path $dataDir)) { throw 'Local MySQL data directory is missing.' }
if (-not (Test-Path $mysqld)) { throw "MySQL was not found at $mysqld. Pass -MySqlHome if it is installed elsewhere." }

function Test-LocalPort([int]$Port) {
    $client = [System.Net.Sockets.TcpClient]::new()
    try { $task = $client.ConnectAsync('127.0.0.1', $Port); return $task.Wait(500) -and $client.Connected }
    catch { return $false }
    finally { $client.Dispose() }
}

if (-not (Test-LocalPort 3307)) {
    $mysqlArgs = @(
        '--no-defaults', "--basedir=`"$MySqlHome`"", "--datadir=`"$dataDir`"",
        '--port=3307', '--bind-address=127.0.0.1', '--mysqlx=0',
        "--log-error=`"$(Join-Path $runtime 'mysql\error.log')`"",
        "--pid-file=`"$(Join-Path $runtime 'mysql\mysqld.pid')`""
    )
    Start-Process -FilePath $mysqld -ArgumentList $mysqlArgs -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $runtime 'mysql\stdout.log') `
        -RedirectStandardError (Join-Path $runtime 'mysql\stderr.log') | Out-Null
    $ready = $false
    for ($i = 0; $i -lt 30; $i++) { if (Test-LocalPort 3307) { $ready = $true; break }; Start-Sleep -Seconds 1 }
    if (-not $ready) { throw 'The local MySQL instance did not start. Check local-runtime\mysql\error.log.' }
}

if (-not (Test-Path $war) -or (Get-ChildItem (Join-Path $PSScriptRoot 'src\main') -Recurse -File | Measure-Object LastWriteTime -Maximum).Maximum -gt (Get-Item $war).LastWriteTime) {
    Push-Location $PSScriptRoot
    try { mvn -B package; if ($LASTEXITCODE -ne 0) { throw 'Maven package failed.' } }
    finally { Pop-Location }
}

if (-not (Test-Path $deployedWar) -or (Get-Item $war).LastWriteTime -gt (Get-Item $deployedWar).LastWriteTime) {
    Copy-Item -LiteralPath $war -Destination $deployedWar -Force
}

$env:JAVA_HOME = 'C:\Program Files\Java\jdk-26.0.2'
$env:CATALINA_HOME = $TomcatHome
$env:CATALINA_BASE = $tomcatBase
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3307/ai_research_platform?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:DB_USER = 'ai_research_app'
$env:DB_PASSWORD = (Get-Content -LiteralPath $passwordFile -Raw).Trim()
$env:UPLOAD_DIRECTORY = Join-Path $runtime 'uploads'
$env:UPLOAD_MAX_BYTES = '52428800'

$url = 'http://localhost:8080/research-platform/'
if (-not (Test-LocalPort 8080)) {
    $catalina = Join-Path $TomcatHome 'bin\catalina.bat'
    Start-Process -FilePath $catalina -ArgumentList 'run' -WorkingDirectory $TomcatHome -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $runtime 'tomcat.stdout.log') `
        -RedirectStandardError (Join-Path $runtime 'tomcat.stderr.log') | Out-Null
    $ready = $false
    for ($i = 0; $i -lt 30; $i++) { if (Test-LocalPort 8080) { $ready = $true; break }; Start-Sleep -Seconds 1 }
    if (-not $ready) { throw 'Tomcat did not start. Check local-runtime\tomcat.stderr.log.' }
}

Write-Host "ResearchOS is running at $url"
Start-Process -FilePath $url
