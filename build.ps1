param([string]$Sdk=$env:ANDROID_HOME,[string]$Jdk=$env:JAVA_HOME,[string]$Output="$PSScriptRoot\Semana.apk",[switch]$SoloLocal)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:JAVA_HOME=$Jdk
$env:Path="$Jdk\bin;$env:Path"
$bt="$Sdk\build-tools\35.0.0"
$jar="$Sdk\platforms\android-35\android.jar"
function Invoke-BuildStep($exe,[string[]]$arguments) {
 & $exe @arguments
 if ($LASTEXITCODE -ne 0) {throw "$exe error $LASTEXITCODE"}
}
$b="obj-"+[guid]::NewGuid().ToString('N').Substring(0,7)
New-Item -ItemType Directory -Path "$b\bin" | Out-Null
Invoke-BuildStep "$bt\aapt2.exe" @('compile','--dir','res','-o',"$b\res.zip")
Invoke-BuildStep "$bt\aapt2.exe" @('link','-I',$jar,'--manifest','AndroidManifest.xml','-A','assets','-o',"$b\raw.apk","$b\res.zip")
Invoke-BuildStep "$Jdk\bin\javac.exe" @('-encoding','UTF-8','-source','8','-target','8','-classpath',$jar,'-d',"$b\bin",'java\Main.java','java\Compra.java','java\Versions.java','java\Tienda.java','java\Cesta.java','java\Match.java')
Invoke-BuildStep "$Jdk\bin\jar.exe" @('cf',"$b\code.jar",'-C',"$b\bin",'.')
Invoke-BuildStep "$bt\d8.bat" @('--min-api','26','--lib',$jar,'--output',$b,"$b\code.jar")
Invoke-BuildStep "$Jdk\bin\jar.exe" @('uf',"$b\raw.apk",'-C',$b,'classes.dex')
Invoke-BuildStep "$bt\zipalign.exe" @('-f','4',"$b\raw.apk","$b\app.apk")
if (!(Test-Path "local.jks")) {
 [IO.File]::WriteAllText("$PSScriptRoot\local.pass",[guid]::NewGuid().ToString('N'))
 Invoke-BuildStep "$Jdk\bin\keytool.exe" @('-genkeypair','-keystore','local.jks','-storepass:file','local.pass','-alias','mesa','-keyalg','RSA','-validity','10000','-dname','CN=Mesa Local')
}
Invoke-BuildStep "$bt\apksigner.bat" @('sign','--ks','local.jks','--ks-pass','file:local.pass','--out',$Output,"$b\app.apk")
Invoke-BuildStep "$bt\apksigner.bat" @('verify','--verbose',$Output)
Invoke-BuildStep "$bt\aapt.exe" @('dump','permissions',$Output)
if (!$SoloLocal -and (Test-Path .git)) {
 $cert=& "$bt\apksigner.bat" verify --print-certs $Output
 if ($LASTEXITCODE -ne 0) {throw 'Firma no valida'}
 if ($cert -match '516996b49349379fc90794f6fcc31d870df37795074b1a1b4d0cf92efee4e51e') {
  & "$PSScriptRoot\publicar.ps1" -Apk $Output
 }
}
