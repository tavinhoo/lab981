#Requires -Version 7.2
[CmdletBinding()]
param(
    [switch]$Probe,
    [string]$Editor = "$PSScriptRoot/../../target/godot-tools/editor/Godot_v4.5.1-stable_win64_console.exe",
    [string]$Template = "$PSScriptRoot/../../target/godot-tools/windows_release_x86_64.exe",
    [string]$Destination = "$PSScriptRoot/../../target/induction-3d"
)
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path "$PSScriptRoot/../../godot/induction").Path
if ($Probe) {
    $project = (New-Item -ItemType Directory -Force "$PSScriptRoot/../../target/induction-probe").FullName
    Copy-Item "$source/*.*" $project -Force
    $main = "$project/main.gd"
    (Get-Content $main -Raw).Replace("peer.poll()", "measure()`n`tpeer.poll()") | Set-Content $main
    Get-Content "$PSScriptRoot/../../src/test/godot/probe.gd" | Add-Content $main
    $source = $project
    $Destination = "$PSScriptRoot/../../target/induction-results"
}
if ((& $Editor --version) -notmatch '^4\.5\.1\.stable' -or
    (Get-Content (Join-Path (Split-Path $Template) 'version.txt') -Raw).Trim() -ne '4.5.1.stable') {
    throw 'Use the Godot 4.5.1 stable editor and matching Windows x64 template.'
}
$folder = (New-Item -ItemType Directory -Path $Destination -Force).FullName
$pack = "$folder/Lab981Induction.pck"
& $Editor --headless --path $source --check-only --script res://main.gd
if ($LASTEXITCODE) { throw 'Induction script check failed.' }
& $Editor --headless --path $source --script res://notices.gd -- "$folder/Godot-NOTICES.txt"
if ($LASTEXITCODE -or !(Test-Path "$folder/Godot-NOTICES.txt")) { throw 'Godot notices failed.' }
& $Editor --headless --path $source --export-pack 'Windows Desktop' $pack
if ($LASTEXITCODE -or !(Test-Path $pack)) { throw 'Induction pack export failed.' }
Copy-Item $Template "$folder/Lab981Induction.exe" -Force
