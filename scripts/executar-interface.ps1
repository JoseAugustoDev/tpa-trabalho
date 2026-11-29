param([string]$DiretorioJdk = $env:JAVA_HOME)

$ErrorActionPreference = 'Stop'
$raizInterface = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot 'compilar-interface.ps1') -DiretorioJdk $DiretorioJdk
if ($DiretorioJdk) { $javaInterface = Join-Path $DiretorioJdk 'bin\java.exe' }
else { $javaInterface = (Get-Command java -CommandType Application).Source }
Push-Location -LiteralPath $raizInterface
try {
    & $javaInterface --enable-native-access=javafx.graphics --module-path 'target/javafx' --add-modules javafx.controls -cp 'target/interface-classes' org.colecoes.apresentacao.MainFloresta
    if ($LASTEXITCODE -ne 0) { throw 'Falha ao executar a interface.' }
} finally { Pop-Location }
