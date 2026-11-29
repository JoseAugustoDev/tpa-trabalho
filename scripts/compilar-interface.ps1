param([string]$DiretorioJdk = $env:JAVA_HOME, [switch]$IncluirTestes)

$ErrorActionPreference = 'Stop'
$raizInterface = Split-Path -Parent $PSScriptRoot
$pastaFxInterface = Join-Path $raizInterface 'target\javafx'
$pastaClassesInterface = Join-Path $raizInterface 'target\interface-classes'
if ($DiretorioJdk) { $javacInterface = Join-Path $DiretorioJdk 'bin\javac.exe' }
else { $javacInterface = (Get-Command javac -CommandType Application).Source }
New-Item -ItemType Directory -Force -Path $pastaFxInterface,$pastaClassesInterface | Out-Null
foreach ($moduloInterface in @('base','graphics','controls')) {
    $nomeInterface = 'javafx-' + $moduloInterface + '-26.0.2-win.jar'
    $destinoInterface = Join-Path $pastaFxInterface $nomeInterface
    if (-not (Test-Path -LiteralPath $destinoInterface)) {
        $urlInterface = 'https://repo.maven.apache.org/maven2/org/openjfx/javafx-' + $moduloInterface + '/26.0.2/' + $nomeInterface
        Invoke-WebRequest -UseBasicParsing -Uri $urlInterface -OutFile ($destinoInterface + '.part')
        Move-Item -LiteralPath ($destinoInterface + '.part') -Destination $destinoInterface -Force
    }
}
$fontesInterface = @(Get-ChildItem -LiteralPath (Join-Path $raizInterface 'src\main\java') -Recurse -File -Filter '*.java')
if ($IncluirTestes -and (Test-Path -LiteralPath (Join-Path $raizInterface 'src\test\java'))) {
    $fontesInterface += @(Get-ChildItem -LiteralPath (Join-Path $raizInterface 'src\test\java') -Recurse -File -Filter '*.java')
}
& $javacInterface -encoding UTF-8 -source 26 -target 26 --module-path $pastaFxInterface --add-modules javafx.controls -d $pastaClassesInterface $fontesInterface.FullName
if ($LASTEXITCODE -ne 0) { throw 'Falha na compilacao da interface. Utilize o JDK 26.' }
Copy-Item -Path (Join-Path $raizInterface 'src\main\resources\*') -Destination $pastaClassesInterface -Recurse -Force
Write-Host 'Interface compilada.'
