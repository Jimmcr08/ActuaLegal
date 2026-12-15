$ErrorActionPreference = 'Stop'
if (!(Get-Command javac -ErrorAction SilentlyContinue)) { throw 'Instala JDK 21 y reinicia VS Code.' }
$pruebas = Join-Path $env:TEMP ("actua-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $pruebas | Out-Null
Push-Location $PSScriptRoot
try {
    if (!(Test-Path 'ActuaLegalAplicacion/Main.java')) { throw 'Coloca pruebas.ps1 junto a la carpeta ActuaLegalAplicacion.' }
    $junit = Join-Path $pruebas 'junit.jar'
    $bin = Join-Path $pruebas 'bin'
    Invoke-WebRequest -UseBasicParsing -Uri 'https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar' -OutFile $junit
    if ((Get-FileHash $junit -Algorithm SHA256).Hash -ne 'b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc') { throw 'Descarga de JUnit incorrecta.' }
    $archivos = @(Get-ChildItem -Path ActuaLegalAplicacion,tests -Filter '*.java' -File -Recurse | ForEach-Object { $_.FullName })
    javac -encoding UTF-8 --release 21 -Xlint:all -Werror -cp $junit -d $bin $archivos
    if ($LASTEXITCODE -ne 0) { throw 'Error al compilar. Comprueba la version con javac -version.' }
    java "-Djava.awt.headless=true" -jar $junit execute --class-path $bin --scan-class-path --fail-if-no-tests --disable-ansi-colors
    if ($LASTEXITCODE -ne 0) { throw 'Revisa las pruebas fallidas.' }
} finally {
    Pop-Location
    Remove-Item -LiteralPath $pruebas -Recurse -Force
}

