param([Parameter(Mandatory=$true)][string]$Apk)
$ErrorActionPreference='Stop'
function Invoke-MesaGit {
 $result=& git @args
 if ($LASTEXITCODE -ne 0) {throw "Git no pudo completar $($args[0]). Revisa la conexion y el acceso al repositorio."}
 return $result
}
$repo=Invoke-MesaGit remote get-url --push origin
if ($repo -notmatch '^(https://github\.com/|git@github\.com:)xclanderx/Menu-Semanal(\.git)?$') {return}
if ((Invoke-MesaGit branch --show-current) -ne 'main' -or (Invoke-MesaGit status --porcelain)) {
 Write-Warning 'Solo compilacion local. Para publicar, usa main sin cambios pendientes.'
 return
}
$manifest=[xml](Get-Content -Raw AndroidManifest.xml)
$v=$manifest.manifest.GetAttribute('versionName','http://schemas.android.com/apk/res/android')
if ($v -notmatch '^\d+(\.\d+){1,3}$') {throw 'versionName no numerico'}
$refs=Invoke-MesaGit ls-remote origin refs/heads/main "refs/heads/publicar/v$v" 'refs/tags/v*'
foreach ($ref in $refs) {
 if ($ref -match 'refs/tags/v(\d+(?:\.\d+){1,3})$' -and [version]$Matches[1] -ge [version]$v) {
  Write-Host "No hay una nueva version que publicar (v$v)."
  return
 }
}
if ($refs -match 'refs/heads/publicar/') {throw 'Esta version ya tiene una rama de entrega. Revisa Actions.'}
$head=Invoke-MesaGit rev-parse HEAD
if (!($refs -match "^$head\s+refs/heads/main$")) {throw 'Sincroniza main antes de publicar.'}
$oldIndex=$env:GIT_INDEX_FILE
$tempIndex=Join-Path $PWD ('.git/mesa-'+[guid]::NewGuid().ToString('N'))
try {
 $env:GIT_INDEX_FILE=$tempIndex
 Invoke-MesaGit read-tree HEAD
 $blob=Invoke-MesaGit hash-object -w --no-filters -- $Apk
 Invoke-MesaGit update-index --add --cacheinfo "100644,$blob,Mesa-semanal.apk"
 $tree=Invoke-MesaGit write-tree
 $commit=Invoke-MesaGit -c user.name=Mesa -c user.email=xclanderx@users.noreply.github.com commit-tree $tree -p $head -m "Publicar Mesa semanal v$v"
} finally {
 $env:GIT_INDEX_FILE=$oldIndex
 if (Test-Path -LiteralPath $tempIndex) {Remove-Item -LiteralPath $tempIndex}
}
Invoke-MesaGit push origin ("{0}:refs/heads/publicar/v{1}" -f $commit,$v)
Write-Host "APK enviado. Comprueba el resultado en https://github.com/xclanderx/Menu-Semanal/actions"
