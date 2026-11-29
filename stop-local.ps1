param(
    [string]$TomcatHome = 'C:\Program Files\Apache Software Foundation\Tomcat 11.0'
)

$ErrorActionPreference = 'Stop'
$runtime = Join-Path $PSScriptRoot 'local-runtime'
$env:CATALINA_HOME = $TomcatHome
$env:CATALINA_BASE = Join-Path $runtime 'tomcat-base'
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-26.0.2'

if (Test-Path $env:CATALINA_BASE) {
    & (Join-Path $TomcatHome 'bin\catalina.bat') stop
    $basePath = (Resolve-Path -LiteralPath $env:CATALINA_BASE).Path
    $ownedTomcat = Get-CimInstance Win32_Process | Where-Object {
        $_.Name -eq 'java.exe' -and $_.CommandLine.Contains("-Dcatalina.base=`"$basePath`"")
    }
    foreach ($process in $ownedTomcat) { Stop-Process -Id $process.ProcessId -Force -ErrorAction SilentlyContinue }
}

$mysqlAdmin = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqladmin.exe'
if (Test-Path $mysqlAdmin) {
    & $mysqlAdmin --protocol=TCP --host=127.0.0.1 --port=3307 -u root shutdown 2>$null
}
Write-Host 'Local ResearchOS services stopped.'
