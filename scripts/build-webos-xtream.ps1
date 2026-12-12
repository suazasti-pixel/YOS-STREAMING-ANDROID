<#
Builds the LG webOS package and a Windows installer without embedding local
provider accounts. Requires Node.js plus @webos-tools/cli and esbuild.
#>
[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$BuildRoot = Join-Path $Root "build"
$AppDir = Join-Path $BuildRoot "webos-lg-329-app"
$PackageDir = Join-Path $BuildRoot "webos-lg-329-package"
$InstallerDir = Join-Path $BuildRoot "yos-xtream-lg-installer"
$InstallerZip = Join-Path $BuildRoot "YOS-3.29-LG-Instalador-Windows.zip"
$NpmBin = Join-Path $env:APPDATA "npm"
$AresPackage = Join-Path $NpmBin "ares-package.cmd"
$Esbuild = Join-Path $NpmBin "esbuild.cmd"

foreach ($tool in @($AresPackage, $Esbuild)) {
    if (-not (Test-Path -LiteralPath $tool -PathType Leaf)) {
        throw "No encuentro $tool. Instala @webos-tools/cli y esbuild con npm."
    }
}

function Reset-BuildDirectory([string]$Path) {
    $fullPath = [IO.Path]::GetFullPath($Path)
    $fullBuildRoot = [IO.Path]::GetFullPath($BuildRoot).TrimEnd('\') + '\'
    if (-not $fullPath.StartsWith($fullBuildRoot, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Ruta de compilación fuera del proyecto: $fullPath"
    }
    if (Test-Path -LiteralPath $fullPath) {
        Remove-Item -LiteralPath $fullPath -Recurse -Force
    }
    New-Item -ItemType Directory -Path $fullPath -Force | Out-Null
}

New-Item -ItemType Directory -Path $BuildRoot -Force | Out-Null
Reset-BuildDirectory $AppDir
Reset-BuildDirectory $PackageDir
Reset-BuildDirectory $InstallerDir

# Copy only public source assets. Local preset-account files are intentionally
# excluded so an IPK cannot expose a provider account.
Copy-Item -Path (Join-Path $Root "xtream\src\main\assets\www\*") -Destination $AppDir -Recurse -Force
Copy-Item -LiteralPath (Join-Path $Root "webos-xtream\appinfo.json") -Destination (Join-Path $AppDir "appinfo.json") -Force
Copy-Item -LiteralPath (Join-Path $Root "webos\icon.png") -Destination (Join-Path $AppDir "icon.png") -Force
Copy-Item -LiteralPath (Join-Path $Root "webos\largeIcon.png") -Destination (Join-Path $AppDir "largeIcon.png") -Force
Copy-Item -LiteralPath (Join-Path $Root "webos-xtream\tv-lg.css") -Destination (Join-Path $AppDir "tv-lg.css") -Force
Copy-Item -LiteralPath (Join-Path $Root "webos-xtream\webos-bridge.js") -Destination (Join-Path $AppDir "webos-bridge.js") -Force

$WebOsCache = Join-Path $BuildRoot "webostvjs"
$WebOsFile = Join-Path $WebOsCache "webOSTV.js"
if (-not (Test-Path -LiteralPath $WebOsFile -PathType Leaf)) {
    New-Item -ItemType Directory -Path $WebOsCache -Force | Out-Null
    $zip = Join-Path $BuildRoot "webOSTVjs-1.2.13.zip"
    Invoke-WebRequest -Uri "https://webostv.developer.lge.com/assets/library/webOSTVjs-1.2.13.zip" -OutFile $zip
    Expand-Archive -LiteralPath $zip -DestinationPath $WebOsCache -Force
    $WebOsFile = (Get-ChildItem -LiteralPath $WebOsCache -Filter "webOSTV.js" -Recurse -File | Select-Object -First 1).FullName
}
if (-not $WebOsFile -or -not (Test-Path -LiteralPath $WebOsFile -PathType Leaf)) {
    throw "No se pudo obtener webOSTV.js desde LG."
}
Copy-Item -LiteralPath $WebOsFile -Destination (Join-Path $AppDir "webOSTV.js") -Force

$index = Join-Path $AppDir "index.html"
$html = [IO.File]::ReadAllText($index)
$styles = '<link rel="stylesheet" href="tv.css?v=329">' + [Environment]::NewLine + '  <link rel="stylesheet" href="tv-lg.css?v=329">'
$html = [regex]::Replace($html, '<link rel="stylesheet" href="tv\.css(?:\?[^"]*)?">', $styles, 1)
$html = [regex]::Replace($html, '(styles\.css|tv\.css)\?v=\d+', '$1?v=329')
$html = [regex]::Replace($html, 'app\.js\?v=\d+', 'app.js?v=329')
$scripts = '  <script src="webOSTV.js"></script>' + [Environment]::NewLine + '  <script src="webos-bridge.js"></script>' + [Environment]::NewLine + '  <script src="app.js?v=329"></script>'
$html = [regex]::Replace($html, '\s*<script src="app\.js(?:\?[^"]*)?"></script>', [Environment]::NewLine + $scripts, 1)
[IO.File]::WriteAllText($index, $html, [Text.UTF8Encoding]::new($false))

$appJs = Join-Path $AppDir "app.js"
$bridgeJs = Join-Path $AppDir "webos-bridge.js"
& $Esbuild $appJs "--target=chrome68" "--outfile=$appJs.tmp"
if ($LASTEXITCODE -ne 0) { throw "esbuild no pudo preparar app.js." }
Move-Item -LiteralPath "$appJs.tmp" -Destination $appJs -Force
& $Esbuild $bridgeJs "--target=chrome68" "--outfile=$bridgeJs.tmp"
if ($LASTEXITCODE -ne 0) { throw "esbuild no pudo preparar webos-bridge.js." }
Move-Item -LiteralPath "$bridgeJs.tmp" -Destination $bridgeJs -Force

$service = Join-Path $Root "webos-xtream\service\com.yos.streaming.xtreamtv.service"
& $AresPackage "-o" $PackageDir $AppDir $service
if ($LASTEXITCODE -ne 0) { throw "ares-package no pudo crear el IPK." }
$ipk = Get-ChildItem -LiteralPath $PackageDir -Filter "com.yos.streaming.xtreamtv_*.ipk" -File | Select-Object -First 1
if (-not $ipk) { throw "No se creó el IPK de YOS Xtream." }

Copy-Item -LiteralPath (Join-Path $Root "webos-xtream\installer\INSTALAR-YOS-XTREAM-LG.bat") -Destination $InstallerDir -Force
Copy-Item -LiteralPath (Join-Path $Root "webos-xtream\installer\instalar-yos-xtream-tv.ps1") -Destination $InstallerDir -Force
Copy-Item -LiteralPath (Join-Path $Root "webos-xtream\installer\LEEME.txt") -Destination $InstallerDir -Force
Copy-Item -LiteralPath $ipk.FullName -Destination $InstallerDir -Force
if (Test-Path -LiteralPath $InstallerZip) { Remove-Item -LiteralPath $InstallerZip -Force }
Compress-Archive -Path (Join-Path $InstallerDir "*") -DestinationPath $InstallerZip -Force

Write-Host "IPK: $($ipk.FullName)"
Write-Host "Instalador: $InstallerZip"
