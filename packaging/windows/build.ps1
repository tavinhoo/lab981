#Requires -Version 7.2
[CmdletBinding()]
param([switch]$UiSmoke, [switch]$Induction3D)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
if (!$IsWindows -or [Runtime.InteropServices.RuntimeInformation]::OSArchitecture -ne 'X64') {
    throw 'Run on Windows x64.'
}
$jdk = $env:JAVA_HOME
if (!(Test-Path "$jdk/bin/jpackage.exe") -or !(Select-String -Path "$jdk/release" -Pattern '^JAVA_VERSION="21\.' -Quiet) -or
    !(Select-String -Path "$jdk/release" -Pattern '^OS_ARCH="(x86_64|amd64)"' -Quiet)) {
    throw 'Set JAVA_HOME to a Windows x64 JDK 21 with jpackage.'
}
$originalPath = $env:PATH
$root = (Resolve-Path "$PSScriptRoot/../..").Path
$name = 'Lab 981'
$version = '0.1.0'
$beta = '0.1.0-beta.1'
$out = Join-Path $root 'target/windows-beta'
$upgradeId = 'f81d7c34-31b7-47a2-acb2-4fb1d71947ad'
if ($Induction3D) {
    $name = 'Lab 981 Induction'
    $upgradeId = 'afe64c7e-0fb2-4465-9606-b12dba6d3549'
    $out = Join-Path $root 'target/windows-induction'
    $beta += '-induction'
}
$work = Join-Path $out ([guid]::NewGuid().ToString('N'))
$stage = "$work/input"
$image = "$work/image/$name"
$icon = "$PSScriptRoot/lab-981.ico"
New-Item -ItemType Directory -Path $stage,"$work/image","$work/msi" -Force | Out-Null

function Invoke-Tool([string]$Tool, [string[]]$Arguments) {
    & $Tool @Arguments
    if ($LASTEXITCODE) { throw "$Tool exited with $LASTEXITCODE" }
}
function Get-ToolArchive($File, $Url, $Hash) {
    $zip = Join-Path $out "$File.zip"
    if (!(Test-Path $zip)) {
        Invoke-Tool curl.exe @('-fLsS','--retry','3','-o',"$work/$File.zip",$Url)
        if ((Get-FileHash "$work/$File.zip").Hash -ne $Hash) { throw "Unexpected $File checksum" }
        Move-Item "$work/$File.zip" $zip
    }
    if ((Get-FileHash $zip).Hash -ne $Hash) { throw "Unexpected $File checksum in $out" }
    Expand-Archive -LiteralPath $zip -DestinationPath "$work/$File"
}

Push-Location $root
try {
    $env:PATH = "$jdk\bin;$originalPath"
    # Only committed sources enter Maven. Never distribute untracked files or old target output.
    Invoke-Tool git @('archive','--format=zip',"-o","$work/source.zip",'HEAD','--','pom.xml','src','LICENSE')
    Expand-Archive "$work/source.zip" "$work/source"
    $pom = [xml](Get-Content -Raw "$work/source/pom.xml")
    if ($pom.project.properties.'javafx.version' -ne '21.0.5') { throw 'Review JavaFX JMOD version and hash.' }
    $main = ($pom.project.build.plugins.plugin | Where-Object artifactId -eq 'javafx-maven-plugin').configuration.mainClass
    $arguments = @('-B','-f',"$work/source/pom.xml",'verify')
    if ($UiSmoke) { $arguments += '-Dlab981.uiSmoke=true' }
    Invoke-Tool mvn.cmd $arguments
    $jar = Get-Item "$work/source/target/lab981-$($pom.project.version).jar"
    Copy-Item $jar.FullName "$stage/lab981.jar"
    Copy-Item "$work/source/LICENSE" "$stage/LICENSE.txt"
    if ($Induction3D) {
        Invoke-Tool git @('archive','--format=zip',"-o","$work/player.zip",'HEAD','--','godot/induction','packaging/windows/export-induction.ps1')
        Expand-Archive "$work/player.zip" "$work/player"
        & "$work/player/packaging/windows/export-induction.ps1" -Editor "$root/target/godot-tools/editor/Godot_v4.5.1-stable_win64_console.exe" -Template "$root/target/godot-tools/windows_release_x86_64.exe" -Destination "$stage/induction-3d"
    }
    Get-ToolArchive 'openjfx' 'https://download2.gluonhq.com/openjfx/21.0.5/openjfx-21.0.5_windows-x64_bin-jmods.zip' '693C04E2BF16AD26DC803D384500AAB7593921E6E3DC8AAAC3B10B0613FEAA1F'
    Get-ToolArchive 'wix' 'https://github.com/wixtoolset/wix3/releases/download/wix3141rtm/wix314-binaries.zip' '6AC824E1642D6F7277D0ED7EA09411A508F6116BA6FAE0AA5F2C7DAA2FF43D31'
    $env:PATH = "$work\wix;$env:PATH"
    Write-Host "WiX $((Get-Item "$work/wix/candle.exe").VersionInfo.FileVersion)"
    Invoke-Tool "$jdk/bin/jpackage.exe" @('--version')
    $metadata = @('--name',$name,'--vendor','Lab 981','--app-version',$version,'--icon',$icon)
    # Link native JavaFX modules and their legal directories into the runtime.
    Invoke-Tool "$jdk/bin/jpackage.exe" (@('--type','app-image','--input',$stage,'--dest',"$work/image",
        '--main-jar','lab981.jar','--main-class',$main,'--module-path',"$jdk/jmods;$work/openjfx/javafx-jmods-21.0.5",
        '--add-modules','javafx.controls,java.logging,jdk.localedata','--java-options','--add-modules=javafx.controls') + $metadata)
    & "$PSScriptRoot/test-launcher.ps1" -Image $image -Launcher $name
    Invoke-Tool "$jdk/bin/jpackage.exe" (@('--type','msi','--app-image',$image,'--dest',"$work/msi",
        '--win-menu','--win-menu-group',$name,'--win-per-user-install','--win-upgrade-uuid',$upgradeId) + $metadata)
    $msi = @(Get-ChildItem "$work/msi/*.msi")
    if ($msi.Count -ne 1) { throw 'Expected exactly one MSI.' }
    $file = "Lab-981-$beta-windows-x64.msi"
    $digest = (Get-FileHash $msi[0].FullName -Algorithm SHA256).Hash.ToLowerInvariant()
    Copy-Item $msi[0].FullName "$out/$file" -Force
    "$digest  $file" | Set-Content -Encoding ascii "$out/$file.sha256"
    if ((Get-FileHash "$out/$file").Hash -ne $digest) { throw 'Published file differs from tested output.' }
    Write-Host "$out/$file ($((Get-Item "$out/$file").Length) bytes) SHA256 $digest"
} finally {
    $env:PATH = $originalPath
    Pop-Location
}
