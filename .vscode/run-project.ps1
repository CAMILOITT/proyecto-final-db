$ErrorActionPreference = "Stop"

$projectDir = Split-Path -Parent $PSScriptRoot
$java26 = "C:\Program Files\Java\jdk-26.0.2.1"
$java17 = "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot"
$javaHome = if (Test-Path (Join-Path $java26 "bin\javac.exe")) { $java26 } else { $java17 }
$sourceLevel = if ($javaHome -eq $java26) { "26" } else { "17" }
$javac = Join-Path $javaHome "bin\javac.exe"
$java = Join-Path $javaHome "bin\java.exe"
$classesDir = Join-Path $projectDir "build\classes"
$driver = Join-Path $projectDir "lib\postgresql-42.5.4.jar"
$sourceList = Join-Path $projectDir "build\codex-sources.txt"

if (!(Test-Path $javac)) {
    throw "No se encontró un JDK compatible para compilar el proyecto."
}

New-Item -ItemType Directory -Force -Path $classesDir | Out-Null
Get-ChildItem (Join-Path $projectDir "src") -Recurse -Filter "*.java" |
    Select-Object -ExpandProperty FullName |
    Set-Content -Encoding ascii $sourceList

& $javac -encoding UTF-8 -source $sourceLevel -target $sourceLevel -cp $driver -d $classesDir "@$sourceList"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& $java -cp "$classesDir;$driver" proyectofinal.ProyectoFinal
