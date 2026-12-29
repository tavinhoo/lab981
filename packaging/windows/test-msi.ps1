#Requires -Version 7.2
# Run only on an expendable Windows test profile with no previous Lab 981 installation.
param([Parameter(Mandatory)][string]$Msi)
$ErrorActionPreference = 'Stop'
$msiPath = (Resolve-Path -LiteralPath $Msi).Path
$leaf = Split-Path $msiPath -Leaf
$expected = (Get-Content -Raw -LiteralPath "$msiPath.sha256").TrimEnd()
$digest = (Get-FileHash -LiteralPath $msiPath -Algorithm SHA256).Hash
if ($expected -ne "$digest  $leaf") { throw 'MSI filename or SHA-256 mismatch.' }
$image = Join-Path $env:LOCALAPPDATA 'Lab 981'
$menu = Join-Path ([Environment]::GetFolderPath('Programs')) 'Lab 981'
if ((Test-Path $image) -or (Test-Path $menu)) { throw 'Existing Lab 981 installation or menu. Use a fresh test profile.' }
function Invoke-Installer($operation) {
    $log = "$msiPath.$operation.log"
    $options = "/$operation `"$msiPath`" /qn /norestart /L*v `"$log`""
    $process = Start-Process "$env:SystemRoot/System32/msiexec.exe" -ArgumentList $options -WindowStyle Hidden -Wait -PassThru
    if ($process.ExitCode) { throw "msiexec /$operation returned $($process.ExitCode). See $log" }
}
Invoke-Installer 'i'
try {
    $shortcut = (Resolve-Path "$menu/Lab 981.lnk").Path
    $target = (New-Object -ComObject WScript.Shell).CreateShortcut($shortcut).TargetPath
    if ($target -ne "$image\Lab 981.exe") { throw "Unexpected shortcut destination: $target" }
    & "$PSScriptRoot/test-launcher.ps1" -Image $image
} finally {
    Invoke-Installer 'x'
}
if ((Test-Path "$menu/Lab 981.lnk") -or (Test-Path "$image/Lab 981.exe")) { throw 'Uninstall left the shortcut or launcher behind.' }
Write-Host "$leaf verified: $((Get-Item $msiPath).Length) bytes, SHA256 $digest"
